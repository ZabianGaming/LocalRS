import contextlib
import hashlib
import io
import json
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import release_update
import title_update


class TitleUpdateTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.root = Path(temporary.name)
        self.installed = self.root / "installed"
        self.session = self.root / "session"
        self.fixture = self.root / "release"
        for path in (self.installed, self.session, self.fixture):
            path.mkdir()
        names = sorted(release_update.REQUIRED)
        entries = []
        for name in names:
            path = self.installed / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(b"old bytes")
            entries.append({"path": name, "sha256": hashlib.sha256(b"old bytes").hexdigest(), "bytes": 9})
        self.installed_manifest = self.installed / title_update.MANIFEST
        self.installed_manifest.write_text(json.dumps(self.manifest("v0.19.0", entries)))
        self.content = b"new client"
        digest = hashlib.sha256(self.content).hexdigest()
        self.asset = f"localrs-{digest}.bin"
        entries[0] = {"path": "client.jar", "sha256": digest, "bytes": len(self.content),
                      "payload": {"release": "v0.19.1", "asset": self.asset}}
        self.target = self.fixture / title_update.MANIFEST
        self.target.write_text(json.dumps(self.manifest("v0.19.1", entries)))
        (self.fixture / self.asset).write_bytes(self.content)
        self.settings = {"installed_manifest": str(self.installed_manifest), "active": str(self.installed)}

    @staticmethod
    def manifest(version, entries):
        return {"schemaVersion": 1, "minimumBootstrapVersion": 1,
                "platform": "windows-x64", "version": version, "commit": "a" * 40,
                "fullArchive": {"asset": release_update.archive_name(version), "bytes": 1024, "sha256": "b" * 64},
                "files": entries}

    def test_ui_check_and_download_prepares_only_changed_asset(self):
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            title_update.check(self.session, self.settings, self.fixture)
            title_update.download(self.session, self.fixture)
        self.assertIn("OFFER\tv0.19.0\tv0.19.1\t10\t", output.getvalue())
        self.assertIn("PROGRESS\t100", output.getvalue())
        self.assertEqual((self.session / "ready").read_text(), "v0.19.1")
        self.assertEqual((self.session / "assets" / self.asset).read_bytes(), self.content)
        self.assertEqual((self.installed / "client.jar").read_bytes(), b"old bytes")
        with patch.object(title_update, "open_asset", side_effect=AssertionError("downloaded twice")):
            with contextlib.redirect_stdout(io.StringIO()):
                title_update.download(self.session, self.fixture)

    def test_corrupt_download_never_marks_restart_ready(self):
        with contextlib.redirect_stdout(io.StringIO()):
            title_update.check(self.session, self.settings, self.fixture)
            (self.fixture / self.asset).write_bytes(b"bad client")
            with self.assertRaisesRegex(title_update.UserError, "verification"):
                title_update.download(self.session, self.fixture)
        self.assertFalse((self.session / "ready").exists())
        self.assertFalse((self.session / "assets" / self.asset).exists())

    def test_downloads_payloads_from_their_updates_release(self):
        manifest = json.loads(self.target.read_text())
        manifest["files"][0]["payload"]["release"] = "updates-v0.19.1"
        self.target.write_text(json.dumps(manifest))
        with contextlib.redirect_stdout(io.StringIO()):
            title_update.check(self.session, self.settings, self.fixture)
        urls = []

        def github(url):
            urls.append(url)
            return io.BytesIO(self.content)

        with patch.object(title_update, "github_open", side_effect=github):
            with contextlib.redirect_stdout(io.StringIO()):
                title_update.download(self.session, None)
        self.assertEqual(urls, [f"https://github.com/{title_update.REPOSITORY}/releases/download/"
                                f"updates-v0.19.1/{self.asset}"])
        self.assertEqual((self.session / "assets" / self.asset).read_bytes(), self.content)

    def test_github_manifest_digest_is_checked(self):
        manifest = self.target.read_bytes()
        release = {"tag_name": "v0.19.1", "body": "- <em>Release notes</em>",
                   "assets": [{"name": title_update.MANIFEST,
                               "digest": f"sha256:{hashlib.sha256(manifest).hexdigest()}"}]}
        with patch.object(title_update, "github_open",
                          side_effect=[io.BytesIO(json.dumps(release).encode()), io.BytesIO(manifest)]):
            target, notes = title_update.latest_manifest(self.session, None)
        self.assertEqual(target["version"], "v0.19.1")
        self.assertNotIn("<", notes)
        with patch.object(title_update, "github_open",
                          side_effect=[io.BytesIO(json.dumps(release).encode()), io.BytesIO(b"wrong")]):
            with self.assertRaisesRegex(title_update.UserError, "checksum"):
                title_update.latest_manifest(self.session, None)


if __name__ == "__main__":
    unittest.main()
