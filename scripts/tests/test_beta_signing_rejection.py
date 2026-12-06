"""Exercise real signing entrypoint rejection before any credential use."""
import os
import pathlib
import subprocess
import tempfile
import unittest
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[2]
SCRIPT = ROOT / "scripts/sign_verified_beta.sh"

class BetaSigningRejectionTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = pathlib.Path(self.tmp.name)
        self.apk = self.root / "source-only.apk"
        with zipfile.ZipFile(self.apk, "w") as z:
            z.writestr("AndroidManifest.xml", b"synthetic")
        self.output = self.root / "signed.apk"
        self.env = dict(os.environ)
        for key in ("KEYSTORE_BASE64", "KEYSTORE_PASSWORD"):
            self.env.pop(key, None)
        self.env["ANDROID_HOME"] = str(self.root / "no-sdk")

    def run_signer(self, *args):
        return subprocess.run(["bash", str(SCRIPT), *map(str, args)],
                              cwd=ROOT, env=self.env, text=True,
                              stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                              timeout=15)

    def test_shell_syntax(self):
        result = subprocess.run(["bash", "-n", str(SCRIPT)], capture_output=True)
        self.assertEqual(result.returncode, 0, result.stderr)

    def test_requires_arguments(self):
        result = self.run_signer()
        self.assertEqual(result.returncode, 2)
        self.assertIn("Usage:", result.stdout)

    def test_rejects_old_version(self):
        result = self.run_signer(self.apk, self.output, 10302)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Invalid or non-increasing beta version", result.stdout)
        self.assertFalse(self.output.exists())

    def test_rejects_non_numeric_version(self):
        result = self.run_signer(self.apk, self.output, "not-a-version")
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Invalid or non-increasing beta version", result.stdout)
        self.assertFalse(self.output.exists())

    def test_preserves_existing_output(self):
        self.output.write_bytes(b"existing artifact")
        result = self.run_signer(self.apk, self.output, 10303)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Refusing to overwrite", result.stdout)
        self.assertEqual(self.output.read_bytes(), b"existing artifact")

    def test_source_only_rejected_before_sdk_or_keys(self):
        result = self.run_signer(self.apk, self.output, 10303)
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Missing, duplicate or unexpected soundtrack assets", result.stdout)
        self.assertFalse(self.output.exists())

if __name__ == "__main__":
    unittest.main()
