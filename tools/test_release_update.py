import hashlib
import json
import subprocess
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path


TOOL = Path(__file__).with_name("release-update.py")
COMMIT = "a" * 40


class ReleaseUpdateTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.install = self.root / "install"
        self.base_files = {
            "client.jar": b"old client",
            "world/world-server.jar": b"old world",
            "run.bat": b"@echo off\r\n",
            "runtime/bin/java.exe": b"java",
            "world/data/items/old.json": b"old data",
            "cache/preferences.dat": b"release defaults",
            "cache/jaggl.dll": b"generated native library",
            "world/data/worldConfig.json": b"release config",
            "saves/players/local.json": b"release data",
        }
        self.base = self.archive("v0.19.0", self.base_files)
        for path, data in self.base_files.items():
            destination = self.install / path
            destination.parent.mkdir(parents=True, exist_ok=True)
            destination.write_bytes(data)
        (self.install / "saves/players/local.json").write_bytes(b"player progress")
        (self.install / "cache/jaggl.dll").write_bytes(b"regenerated native library")

    def archive(self, version, files):
        name = f"Single-RS-2012-{version}-windows-x64"
        path = self.root / f"{name}.zip"
        with zipfile.ZipFile(path, "w") as archive:
            for member, data in files.items():
                archive.writestr(f"{name}/{member}", data)
        return path

    def invoke(self, *args, success=True):
        result = subprocess.run([sys.executable, "-B", str(TOOL), *map(str, args)],
                                capture_output=True, text=True)
        if success:
            self.assertEqual(result.returncode, 0, result.stderr)
        else:
            self.assertNotEqual(result.returncode, 0, result.stdout)
        return result

    def build(self, version, archive, base, *extra):
        output = self.root / version
        self.invoke("build", "--base", base, "--archive", archive, "--out", output,
                    "--payload-out", self.root / f"updates-{version}",
                    "--version", version, "--commit", COMMIT, *extra)
        path = output / "localrs-update-windows-x64.json"
        return path, json.loads(path.read_text())

    def plan(self, manifest):
        result = self.invoke("plan", "--manifest", manifest, "--install", self.install)
        return json.loads(result.stdout)

    def test_skip_versions_and_reconstruct_target(self):
        v1_files = {**self.base_files, "client.jar": b"new client"}
        v1 = self.archive("v0.19.1", v1_files)
        v1_manifest, _ = self.build("v0.19.1", v1, self.base)
        v1_plan = self.plan(v1_manifest)
        self.assertEqual(v1_plan["changedFiles"], ["client.jar"])
        self.assertEqual(v1_plan["downloadBytes"], len(b"new client"))

        v2_files = {**v1_files, "world/world-server.jar": b"new world"}
        del v2_files["world/data/items/old.json"]
        v2 = self.archive("v0.19.2", v2_files)
        v2_manifest, target = self.build("v0.19.2", v2, v1, "--previous-manifest", v1_manifest)
        plan = self.plan(v2_manifest)
        self.assertEqual(plan["changedFiles"], ["client.jar", "world/world-server.jar"])
        self.assertEqual(plan["downloadBytes"], len(b"new client") + len(b"new world"))
        self.assertEqual({asset["release"] for asset in plan["downloads"]},
                         {"updates-v0.19.1", "updates-v0.19.2"})
        self.assertEqual(len(list((self.root / "updates-v0.19.2").glob("*.bin"))), 1)
        self.assertEqual(list((self.root / "v0.19.2").glob("*.bin")), [])
        self.assertEqual(set(v2_files) - {entry["path"] for entry in target["files"]},
                         {"cache/preferences.dat", "cache/jaggl.dll", "world/data/worldConfig.json",
                          "saves/players/local.json"})
        for entry in target["files"]:
            payload = entry.get("payload")
            source = self.root / payload["release"] / payload["asset"] if payload else self.install / entry["path"]
            self.assertEqual(source.read_bytes(), v2_files[entry["path"]])
            self.assertEqual(hashlib.sha256(source.read_bytes()).hexdigest(), entry["sha256"])
        self.assertEqual((self.install / "saves/players/local.json").read_bytes(), b"player progress")
        self.assertTrue((self.install / "world/data/items/old.json").exists())

    def test_carries_payloads_hosted_on_older_version_releases(self):
        v1_files = {**self.base_files, "client.jar": b"new client"}
        v1 = self.archive("v0.19.1", v1_files)
        v1_manifest, legacy = self.build("v0.19.1", v1, self.base)
        # Releases up to v0.19.2 hosted their payloads on the version release itself.
        for entry in legacy["files"]:
            if entry.get("payload"):
                entry["payload"]["release"] = "v0.19.1"
        v1_manifest.write_text(json.dumps(legacy), encoding="utf-8")

        v2_files = {**v1_files, "world/world-server.jar": b"new world"}
        v2 = self.archive("v0.19.2", v2_files)
        v2_manifest, _ = self.build("v0.19.2", v2, v1, "--previous-manifest", v1_manifest)
        releases = {asset["asset"]: asset["release"] for asset in self.plan(v2_manifest)["downloads"]}
        client = f"localrs-{hashlib.sha256(b'new client').hexdigest()}.bin"
        world = f"localrs-{hashlib.sha256(b'new world').hexdigest()}.bin"
        self.assertEqual(releases, {client: "v0.19.1", world: "updates-v0.19.2"})

    def test_rejects_unexpected_payload_releases(self):
        target = self.archive("v0.19.1", {**self.base_files, "client.jar": b"new client"})
        path, manifest = self.build("v0.19.1", target, self.base)
        entry = next(entry for entry in manifest["files"] if entry.get("payload"))
        for release in ("updates-v0.19.2", "v0.19.2", "other-v0.19.1", "updates-0.19.1", "updates-"):
            with self.subTest(release=release):
                entry["payload"]["release"] = release
                path.write_text(json.dumps(manifest), encoding="utf-8")
                self.invoke("plan", "--manifest", path, "--install", self.install, success=False)

    def test_missing_base_file_uses_full_archive(self):
        target = self.archive("v0.19.1", {**self.base_files, "client.jar": b"new client"})
        manifest, _ = self.build("v0.19.1", target, self.base)
        (self.install / "runtime/bin/java.exe").unlink()
        plan = self.plan(manifest)
        self.assertEqual(plan["changedFiles"], ["client.jar", "runtime/bin/java.exe"])
        self.assertEqual(plan["downloadBytes"], target.stat().st_size)
        self.assertEqual([asset["asset"] for asset in plan["downloads"]], [target.name])

    def test_rejects_invalid_archive_paths(self):
        for path in ("world/data/../saves/override.json", "world/data/ITEMS/new.json"):
            with self.subTest(path=path):
                target = self.archive("v0.19.1", {**self.base_files, path: b"invalid"})
                self.invoke("build", "--base", self.base, "--archive", target, "--out", self.root / "out",
                            "--payload-out", self.root / "updates", "--version", "v0.19.1",
                            "--commit", COMMIT, success=False)

    def test_rejects_unsupported_manifest_and_older_target(self):
        target = self.archive("v0.19.1", self.base_files)
        path, manifest = self.build("v0.19.1", target, self.base)
        self.invoke("plan", "--manifest", path, "--install", self.install,
                    "--installed-version", "v0.19.10", success=False)
        self.invoke("plan", "--manifest", path, "--install", self.install,
                    "--installed-version", "v0.19.0")
        manifest["schemaVersion"] = 2
        path.write_text(json.dumps(manifest), encoding="utf-8")
        self.invoke("plan", "--manifest", path, "--install", self.install, success=False)

    def test_packaged_baseline_stamp_keeps_archive_digest_out_of_itself(self):
        target = self.archive("v0.19.1", {
            **self.base_files,
            "updater/python.exe": b"embedded Python",
            "updater/install-update.py": b"supervisor",
            "updater/title_update.py": b"update helper",
        })
        self.invoke("stamp", "--archive", target, "--version", "v0.19.1", "--commit", COMMIT)
        with zipfile.ZipFile(target) as archive:
            name = f"{target.stem}/.release-manifest.json"
            installed = json.loads(archive.read(name))
        self.assertNotIn("fullArchive", installed)
        self.assertIn("updater/python.exe", {entry["path"] for entry in installed["files"]})
        _, published = self.build("v0.19.1", target, self.base)
        self.assertEqual(published["fullArchive"]["sha256"], hashlib.sha256(target.read_bytes()).hexdigest())
        for file in published["files"]:
            self.assertNotEqual(file["path"], ".release-manifest.json")


if __name__ == "__main__":
    unittest.main()
