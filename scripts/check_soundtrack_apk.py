"""Independent soundtrack APK gate; never extracts or publishes audio."""
import argparse
import hashlib
import json
import pathlib
import re
import zipfile

def verify(apk, manifest, source_only=False):
    data = json.loads(pathlib.Path(manifest).read_text(encoding="utf-8"))
    expected = {f"tabletop_{i:02d}.m4a" for i in range(1, 7)}
    tracks = data["tracks"]
    pins = {t["file"]: t["sha256"] for t in tracks}
    if (data["schema"] != 1 or data["apkDirectory"] != "assets/soundtrack/"
            or len(tracks) != 6 or set(pins) != expected
            or not all(re.fullmatch(r"[0-9a-f]{64}", h) for h in pins.values())):
        raise ValueError("Invalid soundtrack manifest")
    prefix = data["apkDirectory"]
    with zipfile.ZipFile(apk) as z:
        entries = [e for e in z.infolist() if e.filename.startswith(prefix) and not e.is_dir()]
        if source_only:
            if entries:
                raise ValueError("Private soundtrack in source-only APK")
            return
        if len(entries) != 6 or {e.filename for e in entries} != {prefix + n for n in expected}:
            raise ValueError("Missing, duplicate or unexpected soundtrack assets")
        for entry in entries:
            if entry.compress_type != zipfile.ZIP_STORED:
                raise ValueError("Compressed soundtrack: " + entry.filename)
            with z.open(entry) as stream:
                digest = hashlib.file_digest(stream, "sha256").hexdigest()
            if digest != pins[entry.filename[len(prefix):]]:
                raise ValueError("Soundtrack checksum mismatch: " + entry.filename)

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=pathlib.Path)
    parser.add_argument("--manifest", type=pathlib.Path, default=pathlib.Path(__file__).resolve().parents[1] / "distribution/tabletop-soundtrack-v1.json")
    parser.add_argument("--source-only", action="store_true")
    args = parser.parse_args()
    verify(args.apk, args.manifest, args.source_only)
    print("PASS: source-only APK contains no soundtrack" if args.source_only else "PASS: six exact uncompressed soundtrack assets")
