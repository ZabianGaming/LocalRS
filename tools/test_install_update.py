import importlib.util
import json
import sys
import tempfile
import unittest
import zipfile
from argparse import Namespace
from pathlib import Path
from unittest.mock import Mock, patch

import release_update


spec = importlib.util.spec_from_file_location("install_update", Path(__file__).with_name("install-update.py"))
installer = importlib.util.module_from_spec(spec)
spec.loader.exec_module(installer)


class InstallUpdateTests(unittest.TestCase):
    def setUp(self):
        temporary = tempfile.TemporaryDirectory()
        self.addCleanup(temporary.cleanup)
        self.fixture = Path(temporary.name)
        self.root = self.fixture / "Local RS"
        self.state = self.root / ".localrs-update"
        self.state.mkdir(parents=True)
        self.files = {
            "client.jar": b"original client",
            "world/world-server.jar": b"world server",
            "run.bat": b"original launcher",
            "world/data/items.json": b"original item definitions",
            "world/data/removed.json": b"removed shipped file",
        }
        self.base = self.archive("v0.19.0", self.files)
        modified = {**self.files, "client.jar": b"updated client",
                    "world/data/items.json": b"updated item definitions"}
        del modified["world/data/removed.json"]
        target = self.archive("v0.19.1", modified)
        self.args = Namespace(
            legacy_manifest=self.build("v0.19.0", self.base),
            manifest=self.build("v0.19.1", target),
            assets=self.fixture / "v0.19.1",
        )
        for path, data in {
            **self.files,
            "world/data/worldConfig.json": b"custom port",
            "world/plugins/private.kts": b"custom plugin",
            "cache/preferences.dat": b"user preferences",
            "saves/client-preferences/preferences.dat": b"graphics profile",
            "saves/client-preferences/preferences2.dat": b"graphics setup completed",
            "saves/players/one.json": b"save one",
            "saves/players/two.json": b"save two",
        }.items():
            file = self.root / path
            file.parent.mkdir(parents=True, exist_ok=True)
            file.write_bytes(data)

    def archive(self, version, files):
        path = self.fixture / release_update.archive_name(version)
        with zipfile.ZipFile(path, "w") as archive:
            for name, data in files.items():
                archive.writestr(f"LocalRS/{name}", data)
        return path

    def build(self, version, archive):
        output = self.fixture / version
        release_update.build(Namespace(
            version=version, commit="a" * 40, archive=archive,
            base=self.base, out=output, payload_out=output, previous_manifest=None,
        ))
        return output / "localrs-update-windows-x64.json"

    def apply(self):
        installer.apply(self.args, self.root, self.state, installer.read_active(self.state))

    def test_activation_preserves_saves_and_copies_settings(self):
        def probe(candidate, snapshot, _):
            self.assertIsNone(installer.read_active(self.state)["active"])
            for path in ("world/data/worldConfig.json", "world/plugins/private.kts", "cache/preferences.dat"):
                self.assertEqual((candidate / path).read_bytes(), (self.root / path).read_bytes())
            self.assertEqual((snapshot / "players/one.json").read_bytes(), b"save one")
            self.assertEqual((snapshot / "client-preferences/preferences.dat").read_bytes(), b"graphics profile")
            self.assertEqual((snapshot / "client-preferences/preferences2.dat").read_bytes(), b"graphics setup completed")
            (snapshot / "players/one.json").write_bytes(b"test write")
            (snapshot / "client-preferences/preferences.dat").write_bytes(b"probe settings")
            (candidate / "world/data/worldConfig.json").write_bytes(b"probe configuration rewrite")

        with patch.object(installer, "probe_version", side_effect=probe):
            self.apply()
        active = installer.read_active(self.state)
        candidate = installer.version_directory(self.root, self.state, active["active"])
        self.assertEqual((candidate / "client.jar").read_bytes(), b"updated client")
        self.assertEqual((candidate / "world/data/worldConfig.json").read_bytes(), b"custom port")
        self.assertFalse((candidate / "world/data/removed.json").exists())
        self.assertEqual((self.root / "client.jar").read_bytes(), b"original client")
        self.assertEqual((self.root / "saves/players/one.json").read_bytes(), b"save one")
        self.assertEqual((self.root / "saves/players/two.json").read_bytes(), b"save two")
        self.assertEqual((self.root / "saves/client-preferences/preferences.dat").read_bytes(), b"graphics profile")
        with patch.object(sys, "argv", ["install-update.py", "rollback", "--install", str(self.root)]):
            self.assertEqual(installer.main(), 0)
        self.assertEqual(installer.read_active(self.state),
                         {"active": None, "previous": active["active"]})
        self.assertEqual((self.root / "saves/players/one.json").read_bytes(), b"save one")
        self.assertEqual((self.root / "saves/client-preferences/preferences2.dat").read_bytes(), b"graphics setup completed")

    def test_failed_startup_or_bad_payload_does_not_activate(self):
        with patch.object(installer, "probe_version", side_effect=ValueError("startup failed")):
            with self.assertRaisesRegex(ValueError, "startup failed"):
                self.apply()
        self.assertIsNone(installer.read_active(self.state)["active"])
        client = next(entry for entry in json.loads(self.args.manifest.read_text())["files"]
                      if entry["path"] == "client.jar")
        (self.args.assets / client["payload"]["asset"]).write_bytes(b"v" * client["bytes"])
        with self.assertRaisesRegex(ValueError, "Checksum mismatch"):
            self.apply()
        self.assertIsNone(installer.read_active(self.state)["active"])
        self.assertEqual((self.root / "saves/players/one.json").read_bytes(), b"save one")

    def test_changed_local_data_conflict_keeps_original(self):
        world_data = self.root / "world/data/items.json"
        world_data.write_bytes(b"custom items")
        with self.assertRaisesRegex(ValueError, "overlap"):
            self.apply()
        self.assertEqual(world_data.read_bytes(), b"custom items")
        self.assertIsNone(installer.read_active(self.state)["active"])

    def test_another_process_holds_installation_lock(self):
        with installer.lock_installation(self.state):
            with self.assertRaisesRegex(ValueError, "already running"):
                with installer.lock_installation(self.state):
                    self.fail("Second lock acquired")

    def test_packaged_launcher_uses_embedded_baseline_and_forwards_arguments(self):
        path = self.root / installer.INSTALLED_MANIFEST
        manifest = json.loads(self.args.legacy_manifest.read_text())
        del manifest["fullArchive"]
        path.write_text(json.dumps(manifest), encoding="utf-8")
        self.assertEqual(installer.installed_manifest(self.root, None), path)
        self.assertEqual(release_update.read_manifest(path, installed=True)["version"], "v0.19.0")
        self.assertEqual(installer.game_options(["--", "25"]), (("-Dlocalrs.xpRate=25",), ()))
        self.assertEqual(installer.game_options(["--", "--join", "100.64.0.12", "43595"]),
                         ((), ("--join", "100.64.0.12", "43595")))

    def test_launch_restores_previous_version_when_new_title_fails(self):
        version = "v0.19.1-" + "0" * 32
        candidate = self.state / "versions" / version
        candidate.mkdir(parents=True)
        (candidate / ".release-manifest.json").write_bytes(self.args.manifest.read_bytes())
        launches = []

        def launch(command, *_):
            launches.append(command)
            properties = dict(arg[2:].split("=", 1) for arg in command if arg.startswith("-D"))
            for name in ("singlePlayer", "cache.path", "save.path", "xpRate",
                         "updater.python", "updater.script", "updater.session",
                         "updater.notice", "updater.progress"):
                self.assertEqual(properties[f"darkan.{name}"], properties[f"localrs.{name}"])
            self.assertEqual(properties["darkan.xpRate"], "25")
            if len(launches) == 1:
                property_name = "-Ddarkan.updater.session="
                session = Path(next(arg.removeprefix(property_name) for arg in command
                                    if arg.startswith(property_name)))
                (session / installer.MANIFEST).write_bytes(self.args.manifest.read_bytes())
                (session / "ready").write_text("v0.19.1")
                return installer.RESTART_FOR_UPDATE
            if len(launches) == 2:
                return 1
            return 0

        def activate(*_):
            installer.write_active(self.state, {"active": version, "previous": None})

        with (
            patch.object(installer, "wait_for_client", side_effect=launch),
            patch.object(installer, "apply", side_effect=activate),
        ):
            result = installer.launch_game(
                Namespace(smoke_test=False, installed_manifest=self.args.legacy_manifest, update_fixture=None,
                          game_args=("--", "25")),
                self.root, self.state, installer.read_active(self.state),
            )
        self.assertEqual(result, 0)
        self.assertEqual(len(launches), 3)
        self.assertIsNone(installer.read_active(self.state)["active"])
        self.assertIn("previous version was restored", " ".join(launches[-1]))

    def test_progress_opens_for_restart_and_closes_at_new_title(self):
        session = self.fixture / "old-session"
        session.mkdir()
        (session / "restart-requested").touch()
        progress = Mock(visible=True)
        with patch.object(installer.subprocess, "Popen") as process:
            process.return_value.wait.return_value = installer.RESTART_FOR_UPDATE
            self.assertEqual(installer.wait_for_client(["java"], self.root, session, progress),
                             installer.RESTART_FOR_UPDATE)
        progress.open.assert_called_once_with(["java"], session)
        progress.close.assert_not_called()

        session = self.fixture / "new-session"
        session.mkdir()
        (session / "title-ready").touch()
        with patch.object(installer.subprocess, "Popen") as process:
            process.return_value.wait.return_value = 0
            self.assertEqual(installer.wait_for_client(["java"], self.root, session, progress), 0)
        progress.close.assert_called_once()


if __name__ == "__main__":
    unittest.main()
