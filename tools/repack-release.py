#!/usr/bin/env python3
"""Build a new release archive from a previous one with updated game JARs.

Release archives contain the game cache and a bundled Java runtime, which are
not stored in this repository. This takes a previous release archive, renames
its top folder to the new version, and updates these files:

  client.jar               the newly built client
  world/world-server.jar   the newly built world server
  run.bat / run.sh         current Windows and Linux launchers, where present
  README.md                the repository README
  README-<PLATFORM>.txt    gets docs/releases/platform-note.txt appended once
  cache/preferences.dat    (if present) graphics raised to the HD defaults

The two scripts now built into the server are removed from the base archive.
Other files keep their bytes, permissions, and symlinks.

Usage: repack-release.py OLD_ARCHIVE NEW_ARCHIVE CLIENT_JAR WORLD_JAR [--windows-python ZIP]
"""
import argparse
import hashlib
import io
import os
import re
import sys
import tarfile
import time
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WINDOWS_PYTHON_SHA256 = "9e35319bffedab8b36ad44d8f377cb4f1733bcec257a0b6d04d94f01486ddb38"

MIGRATED_PLUGINS = {
    "world/plugins/generic-dialogues/man-dialogue.plugin.kts",
    "world/plugins/xp-rate/xp-rate-command.plugin.kts",
}

# Byte offsets in a version-27 preferences.dat (see GamePreferences.encode()).
PREFS_HD = {1: 2,    # anti-aliasing: 4x multisample
            2: 1,    # bloom (also enables the post-processing pass)
            5: 2,    # render distance: high
            16: 0,   # maximum screen size: no limit
            20: 5,   # graphics toolkit: OpenGL HD
            22: 2}   # water: HD


def raise_prefs(data):
    if len(data) < 36 or data[0] != 27:
        return data
    out = bytearray(data)
    for offset, value in PREFS_HD.items():
        out[offset] = value
    return bytes(out)


def make_replacer(client_jar, world_jar):
    readme = open(os.path.join(ROOT, "README.md"), "rb").read()
    note = open(os.path.join(ROOT, "docs", "releases", "platform-note.txt"), "rb").read()
    jars = {
        "client.jar": open(client_jar, "rb").read(),
        "world/world-server.jar": open(world_jar, "rb").read(),
    }
    launchers = {}
    for launcher in ("run.bat", "run.sh"):
        with open(os.path.join(ROOT, launcher), "rb") as source:
            launchers[launcher] = source.read()
    # cmd.exe needs CRLF for batch labels, including in builds packaged on Linux.
    launchers["run.bat"] = launchers["run.bat"].replace(b"\r\n", b"\n").replace(b"\n", b"\r\n")
    launchers["run.sh"] = launchers["run.sh"].replace(b"\r\n", b"\n")

    def replace(rel, data):
        if rel in jars:
            replace.missing_jars.discard(rel)
            return jars[rel]
        if rel in launchers:
            return launchers[rel]
        if rel == "README.md":
            return readme
        if rel == "cache/preferences.dat":
            return raise_prefs(data)
        if re.fullmatch(r"README-[A-Z]+\.txt", rel):
            if note.strip() in data:
                return data
            return data.rstrip(b"\n") + b"\n\n" + note
        return None

    replace.missing_jars = set(jars)
    return replace


def split(name):
    top, _, rel = name.partition("/")
    return top, rel


def repack_tar(old, new, replace):
    replaced = []
    with tarfile.open(old) as src, tarfile.open(new, "w:gz", compresslevel=6) as dst:
        old_top = new_top = None
        for member in src:
            top, rel = split(member.name)
            if old_top is None:
                old_top = top
                new_top = os.path.basename(new).split(".tar")[0]
            if rel in MIGRATED_PLUGINS:
                continue
            data = src.extractfile(member).read() if member.isfile() else None
            member.name = new_top + member.name[len(old_top):]
            if member.islnk():
                member.linkname = new_top + member.linkname[len(old_top):]
            if data is not None:
                updated = replace(rel, data)
                if updated is not None and updated != data:
                    data = updated
                    member.size = len(data)
                    member.mtime = int(time.time())
                    replaced.append(rel)
                dst.addfile(member, io.BytesIO(data))
            else:
                dst.addfile(member)
    return replaced


def windows_updater_files(python_zip):
    with open(python_zip, "rb") as archive:
        if hashlib.file_digest(archive, "sha256").hexdigest() != WINDOWS_PYTHON_SHA256:
            raise ValueError("Windows CPython download does not match the pinned SHA-256.")
    with zipfile.ZipFile(python_zip) as archive:
        files = {f"updater/{entry.filename}": archive.read(entry) for entry in archive.infolist()
                 if not entry.is_dir()}
    for tool in ("install-update.py", "release_update.py", "title_update.py"):
        with open(os.path.join(ROOT, "tools", tool), "rb") as source:
            files[f"updater/{tool}"] = source.read()
    return files


def repack_zip(old, new, replace, updater_files=None):
    replaced = []
    new_top = os.path.basename(new)[: -len(".zip")]
    with zipfile.ZipFile(old) as src, zipfile.ZipFile(new, "w", zipfile.ZIP_DEFLATED, compresslevel=6) as dst:
        for info in src.infolist():
            top, rel = split(info.filename)
            if rel in MIGRATED_PLUGINS:
                continue
            if rel == ".release-manifest.json" or rel.startswith("updater/"):
                if updater_files is None:
                    raise ValueError("Repack updater-enabled Windows archives with --windows-python.")
                continue
            data = src.read(info)
            date_time = info.date_time
            if not info.is_dir():
                updated = replace(rel, data)
                if updated is not None and updated != data:
                    data = updated
                    date_time = time.localtime()[:6]
                    replaced.append(rel)
            out = zipfile.ZipInfo(new_top + info.filename[len(top):], date_time)
            out.external_attr = info.external_attr
            out.create_system = info.create_system
            out.compress_type = info.compress_type
            dst.writestr(out, data)
        for path, data in (updater_files or {}).items():
            dst.writestr(f"{new_top}/{path}", data)
    return replaced


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("old")
    parser.add_argument("new")
    parser.add_argument("client_jar")
    parser.add_argument("world_jar")
    parser.add_argument("--windows-python")
    args = parser.parse_args()
    old, new = args.old, args.new
    if args.windows_python and not new.endswith("-windows-x64.zip"):
        parser.error("--windows-python is for the Windows x64 release archive.")
    replace = make_replacer(args.client_jar, args.world_jar)
    if old.endswith(".tar.gz"):
        replaced = repack_tar(old, new, replace)
    elif old.endswith(".zip"):
        updater = windows_updater_files(args.windows_python) if args.windows_python else None
        replaced = repack_zip(old, new, replace, updater)
    else:
        sys.exit(f"Unsupported archive: {old}")
    if replace.missing_jars:
        sys.exit(f"{old} is missing required entries: {', '.join(sorted(replace.missing_jars))}")
    print(f"{os.path.basename(new)}: replaced {', '.join(sorted(replaced))}")


if __name__ == "__main__":
    main()
