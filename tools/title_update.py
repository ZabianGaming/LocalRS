"""Check and download updates for the supervised Windows title screen."""

import hashlib
import json
import re
import shutil
import sys
from contextlib import contextmanager
from pathlib import Path
from urllib.parse import urlparse
from urllib.request import HTTPRedirectHandler, Request, build_opener

from release_update import DIGEST, PLATFORM, TAG, identity, matched, read_manifest, update_plan, version_parts


REPOSITORY = "ZabianGaming/LocalRS"
MANIFEST = f"localrs-update-{PLATFORM}.json"
RESTART_FOR_UPDATE = 42
CHUNK_BYTES = 256 * 1024


class UserError(Exception):
    pass


class GitHubRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        target = urlparse(newurl)
        if target.scheme != "https" or target.hostname not in {
            "api.github.com", "github.com", "release-assets.githubusercontent.com",
        }:
            raise UserError("GitHub redirected to an unsupported download host.")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def github_open(url):
    request = Request(url, headers={"User-Agent": "LocalRS-Updater"})
    return build_opener(GitHubRedirect()).open(request, timeout=15)


@contextmanager
def open_asset(fixture, release, asset):
    if fixture is not None:
        with (fixture / asset).open("rb") as stream:
            yield stream
        return
    with github_open(f"https://github.com/{REPOSITORY}/releases/download/{release}/{asset}") as stream:
        yield stream


def latest_manifest(session, fixture):
    manifest = session / MANIFEST
    if fixture is not None:
        data = (fixture / MANIFEST).read_bytes()
    else:
        with github_open(f"https://api.github.com/repos/{REPOSITORY}/releases/latest") as response:
            release = json.load(response)
        if not matched(release["tag_name"], TAG):
            raise UserError("The latest release does not have a supported version.")
        asset = next((a for a in release["assets"] if a["name"] == MANIFEST), None)
        if asset is None:
            raise UserError("The latest release has no in-game Windows update.")
        digest = asset.get("digest") or ""
        if not digest.startswith("sha256:") or not matched(digest[7:], DIGEST):
            raise UserError("The release manifest has no verified checksum.")
        with open_asset(None, release["tag_name"], MANIFEST) as stream:
            data = stream.read(8 * 1024 * 1024 + 1)
        if hashlib.sha256(data).hexdigest() != digest[7:]:
            raise UserError("The release manifest failed its checksum.")
    if len(data) > 8 * 1024 * 1024:
        raise UserError("The release manifest is too large.")
    manifest.write_bytes(data)
    target = read_manifest(manifest)
    if fixture is None and target["version"] != release["tag_name"]:
        raise UserError("The release version does not match its manifest.")
    lines = [] if fixture is not None else [
        re.sub(r"[^ -~]|[<>*_\x60]", "", line[2:])[:95]
        for line in (release.get("body") or "").splitlines() if line.startswith("- ")
    ]
    return target, " ".join(lines[:2])


def check(session, settings, fixture):
    (session / "ready").unlink(missing_ok=True)
    (session / "plan.json").unlink(missing_ok=True)
    current = read_manifest(Path(settings["installed_manifest"]), installed=True)["version"]
    target, notes = latest_manifest(session, fixture)
    if version_parts(target["version"]) <= version_parts(current):
        print(f"CURRENT\t{current}", flush=True)
        return
    plan = update_plan(target, Path(settings["active"]))
    (session / "plan.json").write_text(json.dumps(plan), encoding="utf-8")
    print(f"OFFER\t{current}\t{target['version']}\t{plan['downloadBytes']}\t{notes}", flush=True)


def download(session, fixture):
    manifest = read_manifest(session / MANIFEST)
    plan = json.loads((session / "plan.json").read_text(encoding="utf-8"))
    if plan["version"] != manifest["version"]:
        raise UserError("Check for updates again before downloading.")
    assets = session / "assets"
    assets.mkdir(exist_ok=True)
    total = plan["downloadBytes"]
    # Select references from the verified manifest, not from file names provided by the UI.
    allowed = {
        (entry["payload"]["release"], entry["payload"]["asset"], entry["sha256"], entry["bytes"])
        for entry in manifest["files"] if entry.get("payload")
    }
    full = manifest["fullArchive"]
    allowed.add((manifest["version"], full["asset"], full["sha256"], full["bytes"]))
    pending = []
    received = 0
    for asset in plan["downloads"]:
        release, name, digest, size = (asset[key] for key in ("release", "asset", "sha256", "bytes"))
        if (release, name, digest, size) not in allowed:
            raise UserError("The download plan contains an unexpected asset.")
        destination = assets / name
        if destination.is_file() and destination.stat().st_size == size:
            with destination.open("rb") as stream:
                if identity(stream) == digest:
                    received += size
                    continue
        pending.append((release, name, digest, size))
    if shutil.disk_usage(session).free < sum(size for _, _, _, size in pending):
        raise UserError("There is not enough free space for the download.")
    last_progress = -1
    for release, name, digest, size in pending:
        part = assets / f"{name}.part"
        checksum = hashlib.sha256()
        count = 0
        try:
            with open_asset(fixture, release, name) as source, part.open("wb") as output:
                while chunk := source.read(CHUNK_BYTES):
                    count += len(chunk)
                    if count > size:
                        raise UserError("A download exceeded its expected size.")
                    checksum.update(chunk)
                    output.write(chunk)
                    progress = (received + count) * 100 // max(1, total)
                    if progress != last_progress:
                        print(f"PROGRESS\t{progress}", flush=True)
                        last_progress = progress
            if count != size or checksum.hexdigest() != digest:
                raise UserError("A download failed verification. Please try again.")
            part.replace(assets / name)
            received += count
        finally:
            part.unlink(missing_ok=True)
    (session / "ready").write_text(plan["version"], encoding="ascii")
    print(f"READY\t{plan['version']}", flush=True)


def main():
    action, directory = sys.argv[1:]
    session = Path(directory)
    try:
        settings = json.loads((session / "session.json").read_text(encoding="utf-8"))
        fixture = Path(settings["fixture"]) if settings["fixture"] else None
        if action == "check":
            check(session, settings, fixture)
        elif action == "download":
            download(session, fixture)
    except UserError as error:
        print(f"ERROR\t{error}", flush=True)
    except (OSError, ValueError, KeyError, TypeError):
        print("ERROR\tCould not read the update. Check your connection and try again.", flush=True)


if __name__ == "__main__":
    main()
