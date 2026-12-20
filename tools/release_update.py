#!/usr/bin/env python3
"""Build a Windows release manifest or plan an update against an installed folder."""

import argparse
import hashlib
import json
import re
import shutil
import stat
import sys
import zipfile
from pathlib import Path


PLATFORM = "windows-x64"
SCHEMA_VERSION = 1
BOOTSTRAP_VERSION = 1
INSTALLED_MANIFEST = ".release-manifest.json"
TAG = r"v(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)"
DIGEST = r"[0-9a-f]{64}"
COMMIT = r"[0-9a-f]{40}"
# Payloads live on a pre-release per version, updates-vX.Y.Z, apart from the player-facing release.
# Releases up to v0.19.2 hosted them on the version release itself, and later manifests still
# carry those references forward.
UPDATES_PREFIX = "updates-"
PAYLOAD_RELEASE = rf"(?:{UPDATES_PREFIX})?{TAG}"
REQUIRED = {"client.jar", "world/world-server.jar", "run.bat"}
TOP_FILES = REQUIRED | {"README.md", "README-WINDOWS.txt", "LICENSE"}
PRIVATE_NAMES = {"worldconfig.json", "uid.dat", "random.dat"}
RESERVED = {"AUX", "CON", "NUL", "PRN"} | {
    f"{name}{number}" for name in ("COM", "LPT") for number in "123456789¹²³"
}


def archive_name(version):
    return f"Single-RS-2012-{version}-{PLATFORM}.zip"


def managed_path(path):
    segments = path.split("/")
    if segments[-1].lower() in PRIVATE_NAMES:
        return False
    if path.startswith("cache/"):
        # The client regenerates native DLLs from the main cache.
        return len(segments) == 2 and bool(
            re.fullmatch(r"main_file_cache\.(?:dat2|idx[0-9]+)", segments[-1])
        )
    return path in TOP_FILES or path.startswith(("world/data/", "runtime/", "updater/"))


def validate_path(path):
    for segment in path.split("/"):
        if (not segment or segment in {".", ".."} or segment[-1] in " ."
                or re.search(r'[<>:"\\|?*\x00-\x1f]', segment)
                or segment.split(".")[0].upper() in RESERVED):
            raise ValueError(f"Invalid Windows path: {path!r}")


def check_layout(paths):
    prefixes = {}
    files = set()
    directories = set()
    for path in paths:
        validate_path(path)
        segments = path.split("/")
        for index in range(1, len(segments) + 1):
            prefix = "/".join(segments[:index])
            canonical = prefix.casefold()
            if prefixes.setdefault(canonical, prefix) != prefix:
                raise ValueError(f"Case-colliding paths: {prefix!r}")
            if index == len(segments):
                if canonical in files or canonical in directories:
                    raise ValueError(f"Duplicate or overlapping file path: {path!r}")
                files.add(canonical)
            else:
                if canonical in files:
                    raise ValueError(f"File used as a directory: {prefix!r}")
                directories.add(canonical)


def zip_members(archive):
    files = []
    roots = set()
    for member in archive.infolist():
        top, _, path = member.filename.partition("/")
        roots.add(top)
        if not member.is_dir():
            files.append((path, member))
    if len(roots) != 1:
        raise ValueError("Expected one release archive root.")
    validate_path(next(iter(roots)))
    check_layout(path for path, _ in files)
    managed = {}
    for path, member in files:
        if not managed_path(path):
            continue
        if stat.S_IFMT(member.external_attr >> 16) not in (0, stat.S_IFREG):
            raise ValueError(f"Invalid managed ZIP entry: {path!r}")
        managed[path] = member
    if not REQUIRED <= managed.keys():
        raise ValueError("Archive is missing the Windows launcher or game JARs.")
    return managed


def identity(stream):
    return hashlib.file_digest(stream, "sha256").hexdigest()


def metadata(archive, member):
    with archive.open(member) as stream:
        return {"sha256": identity(stream), "bytes": member.file_size}


def matched(data, pattern):
    return isinstance(data, str) and re.fullmatch(pattern, data) is not None


def read_manifest(path, *, installed=False):
    manifest = json.loads(path.read_text(encoding="utf-8"))
    if (manifest["schemaVersion"] != SCHEMA_VERSION or manifest["platform"] != PLATFORM
            or manifest["minimumBootstrapVersion"] != BOOTSTRAP_VERSION):
        raise ValueError("Unsupported update manifest.")
    version = manifest["version"]
    if not matched(version, TAG) or not matched(manifest["commit"], COMMIT):
        raise ValueError("Invalid release version or commit.")
    if not installed or "fullArchive" in manifest:
        archive = manifest["fullArchive"]
        if (archive["asset"] != archive_name(version)
                or not matched(archive["sha256"], DIGEST)
                or type(archive["bytes"]) is not int or archive["bytes"] <= 0):
            raise ValueError("Invalid full archive reference.")
    entries = manifest["files"]
    check_layout(entry["path"] for entry in entries)
    if not REQUIRED <= {entry["path"] for entry in entries}:
        raise ValueError("Manifest is missing required files.")
    for entry in entries:
        if (not managed_path(entry["path"]) or not matched(entry["sha256"], DIGEST)
                or type(entry["bytes"]) is not int or entry["bytes"] < 0):
            raise ValueError(f"Invalid manifest entry: {entry['path']!r}")
        payload = entry.get("payload")
        if payload is not None and (
            not matched(payload["release"], PAYLOAD_RELEASE)
            or version_parts(payload["release"].removeprefix(UPDATES_PREFIX)) > version_parts(version)
            or payload["asset"] != f"localrs-{entry['sha256']}.bin"
        ):
            raise ValueError(f"Invalid payload: {entry['path']!r}")
    return manifest


def stamp(args):
    if not matched(args.version, TAG) or not matched(args.commit, COMMIT):
        raise ValueError("Expected a stable v<major>.<minor>.<patch> tag and a commit SHA.")
    if args.archive.name != archive_name(args.version):
        raise ValueError("Unexpected Windows release archive name.")
    with zipfile.ZipFile(args.archive, "a") as archive:
        members = zip_members(archive)
        if not {"updater/python.exe", "updater/install-update.py", "updater/title_update.py"} <= members.keys():
            raise ValueError("The packaged Windows updater is missing.")
        root, _, _ = members["run.bat"].filename.partition("/")
        name = f"{root}/{INSTALLED_MANIFEST}"
        if name in archive.namelist():
            raise ValueError("The archive already has an installed manifest.")
        manifest = {
            "schemaVersion": SCHEMA_VERSION,
            "minimumBootstrapVersion": BOOTSTRAP_VERSION,
            "platform": PLATFORM,
            "version": args.version,
            "commit": args.commit,
            "files": [{"path": path, **metadata(archive, member)} for path, member in sorted(members.items())],
        }
        archive.writestr(name, json.dumps(manifest, indent=2) + "\n")


def version_parts(version):
    return tuple(map(int, version[1:].split(".")))


def build(args):
    if not matched(args.version, TAG) or not matched(args.commit, COMMIT):
        raise ValueError("Expected a stable v<major>.<minor>.<patch> tag and a commit SHA.")
    if args.archive.name != archive_name(args.version):
        raise ValueError("Unexpected Windows release archive name.")

    previous = read_manifest(args.previous_manifest) if args.previous_manifest else None
    if previous and (previous["fullArchive"]["asset"] != args.base.name
                     or version_parts(previous["version"]) >= version_parts(args.version)):
        raise ValueError("The previous manifest must match the older base archive.")
    if previous:
        with args.base.open("rb") as stream:
            if identity(stream) != previous["fullArchive"]["sha256"]:
                raise ValueError("Base archive does not match the previous manifest checksum.")
    previous_payloads = {
        (entry["sha256"], entry["bytes"]): entry["payload"]
        for entry in previous["files"] if entry.get("payload")
    } if previous else {}

    entries = []
    args.out.mkdir(parents=True, exist_ok=True)
    args.payload_out.mkdir(parents=True, exist_ok=True)
    payload_release = f"{UPDATES_PREFIX}{args.version}"
    with zipfile.ZipFile(args.archive) as target, zipfile.ZipFile(args.base) as base:
        base_members = zip_members(base)
        for path, member in sorted(zip_members(target).items()):
            entry = {"path": path, **metadata(target, member)}
            entries.append(entry)
            key = (entry["sha256"], entry["bytes"])
            if key in previous_payloads:
                entry["payload"] = previous_payloads[key]
                continue
            old = base_members.get(path)
            if (old and old.file_size == member.file_size and old.CRC == member.CRC
                    and metadata(base, old)["sha256"] == entry["sha256"]):
                continue
            asset = f"localrs-{entry['sha256']}.bin"
            entry["payload"] = {"release": payload_release, "asset": asset}
            with target.open(member) as source, (args.payload_out / asset).open("xb") as output:
                shutil.copyfileobj(source, output)
            previous_payloads[key] = entry["payload"]

    with args.archive.open("rb") as stream:
        archive_digest = identity(stream)
    manifest = {
        "schemaVersion": SCHEMA_VERSION,
        "minimumBootstrapVersion": BOOTSTRAP_VERSION,
        "platform": PLATFORM,
        "version": args.version,
        "commit": args.commit,
        "fullArchive": {
            "asset": args.archive.name, "sha256": archive_digest,
            "bytes": args.archive.stat().st_size,
        },
        "files": entries,
    }
    path = args.out / f"localrs-update-{PLATFORM}.json"
    path.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {path} with {len(entries)} managed files.")


def installed_matches(root, entry):
    path = root
    for segment in entry["path"].split("/"):
        path /= segment
        if is_link(path):
            return False
    if not path.is_file() or path.stat().st_size != entry["bytes"]:
        return False
    with path.open("rb") as stream:
        return identity(stream) == entry["sha256"]


def is_link(path):
    if path.is_symlink():
        return True
    try:
        attributes = getattr(path.lstat(), "st_file_attributes", 0)
    except FileNotFoundError:
        return False
    return bool(attributes & stat.FILE_ATTRIBUTE_REPARSE_POINT)


def plan(args):
    manifest = read_manifest(args.manifest)
    if args.installed_version is not None and (
            not matched(args.installed_version, TAG)
            or version_parts(args.installed_version) > version_parts(manifest["version"])):
        raise ValueError("Expected an installed release at or below the target version.")
    if not args.install.is_dir():
        raise ValueError("Installation directory does not exist.")
    print(json.dumps(update_plan(manifest, args.install), indent=2))


def update_plan(manifest, installation):
    changed = [entry for entry in manifest["files"] if not installed_matches(installation, entry)]
    assets = {}
    if any(not entry.get("payload") for entry in changed):
        archive = manifest["fullArchive"]
        assets[archive["asset"]] = {"release": manifest["version"], **archive}
    else:
        for entry in changed:
            payload = entry["payload"]
            assets[payload["asset"]] = {
                **payload, "sha256": entry["sha256"], "bytes": entry["bytes"],
            }
    return {
        "version": manifest["version"],
        "changedFiles": [entry["path"] for entry in changed],
        "downloads": list(assets.values()),
        "downloadBytes": sum(asset["bytes"] for asset in assets.values()),
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    generator = commands.add_parser("build")
    for option in ("archive", "base", "out", "payload-out"):
        generator.add_argument(f"--{option}", type=Path, required=True)
    generator.add_argument("--version", required=True)
    generator.add_argument("--commit", required=True)
    generator.add_argument("--previous-manifest", type=Path)
    stamper = commands.add_parser("stamp")
    stamper.add_argument("--archive", type=Path, required=True)
    stamper.add_argument("--version", required=True)
    stamper.add_argument("--commit", required=True)
    planner = commands.add_parser("plan")
    planner.add_argument("--manifest", type=Path, required=True)
    planner.add_argument("--install", type=Path, required=True)
    planner.add_argument("--installed-version")
    args = parser.parse_args()
    try:
        {"build": build, "plan": plan, "stamp": stamp}[args.command](args)
    except (KeyError, AttributeError, TypeError, ValueError, OSError, zipfile.BadZipFile) as error:
        parser.exit(1, f"Update manifest: {error}\n")


if __name__ == "__main__":
    main()
