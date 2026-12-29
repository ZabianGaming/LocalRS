import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path


@unittest.skipUnless(os.name == "nt", "Windows batch launcher")
class WindowsLauncherTests(unittest.TestCase):
    def test_source_checkout_uses_built_jars(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary) / "Local RS"
            root.mkdir()
            shutil.copyfile(Path(__file__).resolve().parents[1] / "run.bat", root / "run.bat")
            for name in (
                "world-server/build/libs/world-server-2.0.12-all.jar",
                "client/build/libs/client-1.0.1-all.jar",
                "game-cache/main_file_cache.dat2",
            ):
                path = root / name
                path.parent.mkdir(parents=True, exist_ok=True)
                path.touch()

            bin_dir = root / "test-bin"
            bin_dir.mkdir()
            (bin_dir / "java.cmd").write_text('@echo off\necho WORLD: %CD%\necho ARGS: %*\nexit /b 0\n')
            environment = os.environ.copy()
            environment.pop("JAVA_HOME", None)
            environment["PATH"] = str(bin_dir) + os.pathsep + environment["PATH"]
            for argument, expected in (("25", "-Dlocalrs.xpRate=25"), ("--smoke-test", "--smoke-test")):
                with self.subTest(argument=argument):
                    result = subprocess.run(
                        ["cmd.exe", "/d", "/c", r".\run.bat", argument],
                        cwd=root,
                        env=environment,
                        capture_output=True,
                        text=True,
                        timeout=15,
                    )
                    self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
                    self.assertIn(f"WORLD: {root / 'world-server'}".casefold(), result.stdout.casefold())
                    self.assertIn(str(root / "game-cache").casefold(), result.stdout.casefold())
                    self.assertIn("world-server-2.0.12-all.jar", result.stdout)
                    self.assertIn("client-1.0.1-all.jar", result.stdout)
                    self.assertIn(expected, result.stdout)
                    self.assertIn("com.rs.SinglePlayerLauncher", result.stdout)
            self.assertTrue((root / "saves").is_dir())

            legacy_cache = root / "darkan-cache"
            (root / "game-cache").rename(legacy_cache)
            result = subprocess.run(
                ["cmd.exe", "/d", "/c", r".\run.bat", "--smoke-test"],
                cwd=root,
                env=environment,
                capture_output=True,
                text=True,
                timeout=15,
            )
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            self.assertIn(f"-Dlocalrs.cache.path={legacy_cache}".casefold(),
                          result.stdout.replace('"', '').casefold())
