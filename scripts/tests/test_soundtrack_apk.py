import hashlib
import json
import pathlib
import sys
import tempfile
import unittest
import warnings
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
from check_soundtrack_apk import verify

class SoundtrackApkTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = pathlib.Path(self.tmp.name)
        self.apk = self.root / "fixture.apk"
        self.manifest = self.root / "manifest.json"
        self.tracks = [(f"assets/soundtrack/tabletop_{i:02d}.m4a",
                        f"synthetic fixture {i}".encode()) for i in range(1, 7)]
        self.data = {"schema": 1, "apkDirectory": "assets/soundtrack/",
                     "tracks": [{"file": n.rsplit("/", 1)[-1],
                                 "sha256": hashlib.sha256(v).hexdigest()}
                                for n, v in self.tracks]}
        self.manifest.write_text(json.dumps(self.data), encoding="utf-8")

    def fixture(self, entries, compression=zipfile.ZIP_STORED):
        with warnings.catch_warnings():
            warnings.simplefilter("ignore", UserWarning)
            with zipfile.ZipFile(self.apk, "w", compression=compression) as z:
                z.writestr("AndroidManifest.xml", b"synthetic")
                for name, content in entries:
                    z.writestr(name, content)

    def test_exact_six(self):
        self.fixture(self.tracks)
        verify(self.apk, self.manifest)

    def test_missing_track(self):
        self.fixture(self.tracks[:-1])
        with self.assertRaisesRegex(ValueError, "Missing, duplicate or unexpected"):
            verify(self.apk, self.manifest)

    def test_duplicate_track(self):
        self.fixture(self.tracks + self.tracks[:1])
        with self.assertRaisesRegex(ValueError, "Missing, duplicate or unexpected"):
            verify(self.apk, self.manifest)

    def test_unexpected_track(self):
        self.fixture(self.tracks + [("assets/soundtrack/extra.m4a", b"extra")])
        with self.assertRaisesRegex(ValueError, "Missing, duplicate or unexpected"):
            verify(self.apk, self.manifest)

    def test_modified_track(self):
        self.fixture([(self.tracks[0][0], b"modified")] + self.tracks[1:])
        with self.assertRaisesRegex(ValueError, "checksum mismatch"):
            verify(self.apk, self.manifest)

    def test_compressed_track(self):
        self.fixture(self.tracks, zipfile.ZIP_DEFLATED)
        with self.assertRaisesRegex(ValueError, "Compressed soundtrack"):
            verify(self.apk, self.manifest)

    def test_source_only_empty(self):
        self.fixture([])
        verify(self.apk, self.manifest, source_only=True)

    def test_source_only_rejects_audio(self):
        self.fixture(self.tracks[:1])
        with self.assertRaisesRegex(ValueError, "Private soundtrack"):
            verify(self.apk, self.manifest, source_only=True)

    def test_manifest_duplicate(self):
        self.data["tracks"].append(self.data["tracks"][0])
        self.manifest.write_text(json.dumps(self.data), encoding="utf-8")
        self.fixture(self.tracks)
        with self.assertRaisesRegex(ValueError, "Invalid soundtrack manifest"):
            verify(self.apk, self.manifest)

if __name__ == "__main__":
    unittest.main()
