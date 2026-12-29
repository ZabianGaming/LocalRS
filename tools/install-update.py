#!/usr/bin/env python3
"""Exercise the Windows update transaction with locally verified release assets."""

import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import uuid
import zipfile
from contextlib import ExitStack, contextmanager
from pathlib import Path

from release_update import (
    INSTALLED_MANIFEST, TAG, identity, installed_matches, is_link, read_manifest, validate_path,
    version_parts, zip_members,
)
from title_update import MANIFEST, RESTART_FOR_UPDATE


VERSION_DIR = re.compile(rf"({TAG})-[0-9a-f]{{32}}")


def checked_path(root, relative):
    validate_path(relative)
    path = root
    for segment in relative.split("/"):
        path /= segment
        if is_link(path):
            raise ValueError(f"Linked update path: {relative}")
    return path


@contextmanager
def lock_installation(state_dir):
    state_dir.mkdir(exist_ok=True)
    with checked_path(state_dir, "lock").open("a+b") as lock:
        try:
            if os.name == "nt":
                import msvcrt
                lock.seek(0)
                msvcrt.locking(lock.fileno(), msvcrt.LK_NBLCK, 1)
            else:
                import fcntl
                fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        except OSError as error:
            raise ValueError("LocalRS is already running or an update is in progress.") from error
        yield


def read_active(state_dir):
    pointer = checked_path(state_dir, "active.json")
    if not pointer.exists():
        return {"active": None, "previous": None}
    record = json.loads(pointer.read_text(encoding="utf-8"))
    for key in ("active", "previous"):
        if record[key] is not None and not VERSION_DIR.fullmatch(record[key]):
            raise ValueError("Invalid installed version record.")
    return record


def write_active(state_dir, record):
    pointer = checked_path(state_dir, "active.json")
    with tempfile.NamedTemporaryFile(
        mode="w", encoding="utf-8", dir=state_dir, delete=False
    ) as output:
        temporary = Path(output.name)
        json.dump(record, output)
        output.flush()
        os.fsync(output.fileno())
    try:
        os.replace(temporary, pointer)
    finally:
        temporary.unlink(missing_ok=True)


def version_directory(root, state_dir, version):
    return checked_path(state_dir, f"versions/{version}") if version else root


def local_files(root, relative):
    folder = checked_path(root, relative)
    if not folder.exists():
        return
    if folder.is_file():
        yield relative, folder
        return
    def fail_scan(error):
        raise error

    for directory, folders, files in os.walk(folder, onerror=fail_scan, followlinks=False):
        for entry in folders + files:
            path = Path(directory) / entry
            if is_link(path):
                raise ValueError(f"Linked local file or directory: {path.relative_to(root)}")
        for entry in files:
            path = Path(directory) / entry
            yield path.relative_to(root).as_posix(), path


def local_overrides(current, old_manifest, new_manifest):
    previous = {entry["path"]: entry for entry in old_manifest["files"]}
    target = {entry["path"]: entry for entry in new_manifest["files"]}
    overrides = dict(local_files(current, "world/plugins"))
    for path in ("world/worldConfig.json", "random.dat", "cache/random.dat", "cache/uid.dat"):
        overrides.update(local_files(current, path))
    for path in checked_path(current, "cache").glob("preferences*.dat"):
        overrides.update(local_files(current, path.relative_to(current).as_posix()))
    for path, source in local_files(current, "world/data"):
        old = previous.get(path)
        if old and installed_matches(current, old):
            continue
        if path in target:
            if installed_matches(current, target[path]):
                continue
            if not old or old["sha256"] != target[path]["sha256"]:
                raise ValueError(f"Release and local changes overlap at {path}. Resolve the override first.")
        overrides[path] = source
    return overrides


def verify_asset(path, file):
    if path.stat().st_size != file["bytes"]:
        raise ValueError(f"Wrong size for {path.name}.")
    with path.open("rb") as stream:
        if identity(stream) != file["sha256"]:
            raise ValueError(f"Checksum mismatch for {path.name}.")


def copy_file(source, target):
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(source, target)


def stage_files(current, candidate, downloads, manifest):
    with ExitStack() as stack:
        archive = None
        members = {}
        for entry in manifest["files"]:
            path = entry["path"]
            target = checked_path(candidate, path)
            if installed_matches(current, entry):
                copy_file(checked_path(current, path), target)
            else:
                payload = entry.get("payload")
                asset = checked_path(downloads, payload["asset"]) if payload else None
                if asset and asset.exists():
                    copy_file(asset, target)
                else:
                    if archive is None:
                        full = manifest["fullArchive"]
                        source = checked_path(downloads, full["asset"])
                        verify_asset(source, full)
                        archive = stack.enter_context(zipfile.ZipFile(source))
                        members = zip_members(archive)
                    target.parent.mkdir(parents=True, exist_ok=True)
                    with archive.open(members[path]) as stream, target.open("xb") as output:
                        shutil.copyfileobj(stream, output)
            verify_asset(target, entry)


def java_command(version, saves, *options, jvm_options=()):
    java = checked_path(version, "runtime/bin/java.exe")
    cache = checked_path(version, "cache")
    client = checked_path(version, "client.jar")
    server = checked_path(version, "world/world-server.jar")
    properties = (
        "-Dlocalrs.singlePlayer=true",
        f"-Dlocalrs.cache.path={cache}",
        f"-Dlocalrs.save.path={saves}",
        *jvm_options,
    )
    # Either version may launch after an update or rollback.
    legacy_properties = [option.replace("-Dlocalrs.", "-Ddarkan.", 1)
                         for option in properties if option.startswith("-Dlocalrs.")]
    return [
        str(java), "-Xmx3g", "--enable-native-access=ALL-UNNAMED", "-Dio.netty.noUnsafe=true",
        *legacy_properties, *properties,
        "-cp", os.pathsep.join((str(server), str(client))),
        "com.rs.SinglePlayerLauncher", *options,
    ]


def probe_version(candidate, saves, log):
    with log.open("ab") as output:
        result = subprocess.run(java_command(candidate, saves, "--verify-update"),
                                cwd=checked_path(candidate, "world"), timeout=120,
                                stdout=output, stderr=subprocess.STDOUT)
    if result.returncode:
        raise ValueError(f"Candidate failed its startup check. See {log}.")


def apply(args, root, state_dir, record, report=print):
    active = record["active"]
    current = version_directory(root, state_dir, active)
    manifest_path = installed_manifest(current, None if active else args.legacy_manifest)
    if manifest_path is None:
        raise ValueError("First installation requires the current release's manifest via --legacy-manifest.")
    previous = read_manifest(manifest_path, installed=True)
    manifest = read_manifest(args.manifest)
    if version_parts(previous["version"]) > version_parts(manifest["version"]):
        raise ValueError("The requested release is older than the active release.")
    overrides = local_overrides(current, previous, manifest)
    saves = list(local_files(root, "saves"))
    required = sum(entry["bytes"] for entry in manifest["files"]) + sum(
        file.stat().st_size for file in [*overrides.values(), *(file for _, file in saves)]
    )
    if shutil.disk_usage(state_dir).free < required:
        raise ValueError("Insufficient space to stage the update and verify a copy of the saves.")

    versions = checked_path(state_dir, "versions")
    versions.mkdir(exist_ok=True)
    new_id = f"{manifest['version']}-{uuid.uuid4().hex}"
    final = version_directory(root, state_dir, new_id)
    with tempfile.TemporaryDirectory(prefix="stage-", dir=state_dir) as temporary:
        staging = Path(temporary)
        candidate = staging / "candidate"
        report("Preparing and verifying game files...")
        stage_files(current, candidate, args.assets.resolve(strict=True), manifest)
        for path, source in overrides.items():
            copy_file(source, checked_path(candidate, path))
        snapshot = staging / "saves"
        snapshot.mkdir()
        for path, source in saves:
            copy_file(source, checked_path(staging, path))
        checked_path(candidate, INSTALLED_MANIFEST).write_text(
            json.dumps(manifest, indent=2) + "\n", encoding="utf-8"
        )
        report("Checking the updated world...")
        probe_version(candidate, snapshot, checked_path(state_dir, "verify.log"))
        # World startup can rewrite its configuration while probing.
        for path, source in overrides.items():
            copy_file(source, checked_path(candidate, path))
        candidate.rename(final)
    write_active(state_dir, {"active": new_id, "previous": active})
    print(f"Activated {manifest['version']}. Original saves are at {root / 'saves'}.")


class UpdateProgress:
    def __init__(self):
        self.process = None

    @property
    def visible(self):
        return self.process is not None and self.process.poll() is None

    def open(self, command, session):
        if self.visible:
            return
        classpath = command[command.index("-cp") + 1]
        try:
            self.process = subprocess.Popen(
                [command[0], "-cp", classpath, "com.rs.StartupWindow", str(session / "progress-ready")],
                stdin=subprocess.PIPE, text=True, encoding="utf-8",
                creationflags=subprocess.CREATE_NO_WINDOW if os.name == "nt" else 0,
            )
        except OSError as error:
            print(f"Could not show update progress: {error}", flush=True)

    def report(self, message):
        print(message, flush=True)
        if self.visible:
            try:
                self.process.stdin.write(message + "\n")
                self.process.stdin.flush()
            except OSError:
                self.close()

    def close(self):
        if self.process is not None:
            process, self.process = self.process, None
            try:
                process.stdin.close()
                process.wait(timeout=2)
            except OSError:
                process.kill()
                process.wait()
            except subprocess.TimeoutExpired:
                process.kill()
                process.wait()


def wait_for_client(command, world, session, progress):
    game = subprocess.Popen(command, cwd=world)
    restart_requested = False
    while True:
        if (session / "restart-requested").is_file():
            if not restart_requested:
                progress.open(command, session)
                restart_requested = True
        elif progress.visible and (session / "title-ready").is_file():
            progress.close()
        try:
            return game.wait(timeout=0.1)
        except subprocess.TimeoutExpired:
            continue


def launch_game(args, root, state_dir, record):
    progress = UpdateProgress()
    try:
        return supervise_game(args, root, state_dir, record, progress)
    finally:
        progress.close()


def installed_manifest(version, override):
    path = checked_path(version, INSTALLED_MANIFEST)
    return override or (path if path.is_file() else None)


def game_options(arguments):
    if arguments and arguments[0] == "--":
        arguments = arguments[1:]
    if not arguments or arguments == ["--smoke-test"]:
        return (), tuple(arguments)
    if ((arguments[0] == "--host" and len(arguments) == 2)
            or (arguments[0] == "--join" and len(arguments) in (2, 3))):
        return (), tuple(arguments)
    if len(arguments) == 1 and re.fullmatch(r"[0-9]+", arguments[0]) and int(arguments[0]) > 0:
        return (f"-Dlocalrs.xpRate={arguments[0]}",), ()
    raise ValueError("Use run.bat [xp rate], --host <friend IPv4>, or --join <host IPv4> [port].")


def supervise_game(args, root, state_dir, record, progress):
    saves = checked_path(root, "saves")
    notice = ""
    last_working = None
    extra_jvm, game_args = game_options(getattr(args, "game_args", ()))
    smoke = args.smoke_test or game_args == ("--smoke-test",)
    while True:
        version = version_directory(root, state_dir, record["active"])
        world = checked_path(version, "world")
        if smoke:
            return subprocess.call(java_command(version, saves, "--smoke-test"), cwd=world)
        installed = installed_manifest(version, None if record["active"] else args.installed_manifest)
        if installed is None:
            return subprocess.call(java_command(version, saves, *game_args, jvm_options=extra_jvm), cwd=world)
        installed = installed.resolve(strict=True)
        read_manifest(installed, installed=True)
        with tempfile.TemporaryDirectory(prefix="title-", dir=state_dir) as directory:
            session = Path(directory)
            (session / "session.json").write_text(json.dumps({
                "installed_manifest": str(installed),
                "active": str(version),
                "fixture": str(args.update_fixture.resolve(strict=True)) if args.update_fixture else None,
            }), encoding="utf-8")
            bundled_python = checked_path(version, "updater/python.exe")
            bundled_script = checked_path(version, "updater/title_update.py")
            options = (*extra_jvm,
                f"-Dlocalrs.updater.python={bundled_python if bundled_python.is_file() else sys.executable}",
                f"-Dlocalrs.updater.script={bundled_script if bundled_script.is_file() else Path(__file__).with_name('title_update.py').resolve()}",
                f"-Dlocalrs.updater.session={session}",
                f"-Dlocalrs.updater.notice={notice}",
                f"-Dlocalrs.updater.progress={str(progress.visible).lower()}",
            )
            if progress.visible:
                progress.report("Opening the title screen...")
            try:
                code = wait_for_client(java_command(version, saves, *game_args, jvm_options=options),
                                       world, session, progress)
            except OSError:
                if last_working is None:
                    raise
                code = 1
            game_args = ()
            if last_working is not None and not (session / "title-ready").is_file():
                write_active(state_dir, last_working)
                record = last_working
                last_working = None
                if code == 0:
                    return code
                notice = "The updated title screen could not open. The previous version was restored."
                progress.report("Restoring the previous version...")
                continue
            last_working = None
            if code != RESTART_FOR_UPDATE:
                return code
            try:
                target = session / MANIFEST
                if (session / "ready").read_text(encoding="ascii") != read_manifest(target)["version"]:
                    raise ValueError("No verified update is ready to install.")
                apply(argparse.Namespace(manifest=target, legacy_manifest=installed,
                                         assets=session / "assets"), root, state_dir, record, progress.report)
            except (KeyError, TypeError, OSError, ValueError, subprocess.SubprocessError, zipfile.BadZipFile) as error:
                print(f"LocalRS update: {error}", flush=True)
                notice = "Update could not be installed. The previous version is still available."
                progress.report("Update failed. Opening the previous version...")
            else:
                last_working = record
                notice = "Update installed."
            record = read_active(state_dir)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    stages = parser.add_subparsers(dest="stage", required=True)
    install = stages.add_parser("apply")
    install.add_argument("--manifest", type=Path, required=True)
    install.add_argument("--legacy-manifest", type=Path)
    install.add_argument("--assets", type=Path, required=True)
    launch = stages.add_parser("launch")
    launch.add_argument("--smoke-test", action="store_true")
    launch.add_argument("--installed-manifest", type=Path)
    launch.add_argument("--update-fixture", type=Path)
    launch.add_argument("game_args", nargs=argparse.REMAINDER)
    rollback = stages.add_parser("rollback")
    for command in (install, launch, rollback):
        command.add_argument("--install", type=Path, required=True)
    args = parser.parse_args()
    try:
        root = args.install.resolve(strict=True)
        state_dir = checked_path(root, ".localrs-update")
        with lock_installation(state_dir):
            record = read_active(state_dir)
            if args.stage == "apply":
                apply(args, root, state_dir, record)
            elif args.stage == "rollback":
                if record["active"] is None and record["previous"] is None:
                    raise ValueError("No previous installation is available.")
                previous = version_directory(root, state_dir, record["previous"])
                if not checked_path(previous, "client.jar").is_file():
                    raise ValueError("Previous client JAR is missing.")
                write_active(state_dir, {"active": record["previous"], "previous": record["active"]})
                print("Switched installations. The shared saves folder is unchanged.")
            else:
                return launch_game(args, root, state_dir, record)
    except (KeyError, TypeError, OSError, ValueError, subprocess.SubprocessError, zipfile.BadZipFile) as error:
        parser.exit(1, f"LocalRS update: {error}\n")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
