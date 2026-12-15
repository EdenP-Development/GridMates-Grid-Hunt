"""Reproduce GH-V68 vegetation staging from the committed, pinned source."""
import argparse
import hashlib
import io
import json
from pathlib import Path, PurePosixPath
import zipfile
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ARCHIVE = ROOT / "artwork/transport/GH-V68-vegetation-candidates.zip"
PINS = ROOT / "docs/vision/GH_V68_VEGETATION_PINS.json"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def prepare(output):
    pins = json.loads(PINS.read_text())
    require(ARCHIVE.stat().st_size == pins["archive_bytes"], "Archive size")
    require(digest(ARCHIVE.read_bytes()) == pins["archive_sha256"], "Archive hash")
    expected = {p["name"]: p for p in pins["candidates"]}
    require(len(expected) == len(pins["candidates"]) == 9, "Pin inventory")
    prepared = {}
    with zipfile.ZipFile(ARCHIVE) as archive:
        entries = archive.infolist()
        require(len(entries) <= 20, "Too many archive entries")
        require(sum(e.file_size for e in entries) <= 8 * 1024 * 1024, "Expanded size")
        seen = set()
        metadata = []
        for entry in entries:
            path = PurePosixPath(entry.filename)
            require(not path.is_absolute() and ".." not in path.parts and "\\" not in entry.filename, "Unsafe path")
            if entry.is_dir():
                continue
            require(path.name not in seen, "Duplicate basename")
            seen.add(path.name)
            require(entry.file_size <= 1024 * 1024, "Member size")
            data = archive.read(entry)
            if path.name not in expected:
                require(path.suffix.lower() == ".json", "Unexpected member: " + path.name)
                require(len(data) <= 65536, "Metadata size")
                metadata.append((path.name, json.loads(data)))
                continue
            pin = expected[path.name]
            require(digest(data) == pin["sha256"], "Member hash: " + path.name)
            with Image.open(io.BytesIO(data)) as image:
                require(image.format == "PNG" and image.size == (512, 512), "Image format")
                image.load()
                alpha = image.convert("RGBA").getchannel("A")
                bounds = alpha.getbbox()
                require(bounds and list(bounds) == pin["alpha_bounds"], "Alpha bounds")
                require(list(alpha.getextrema()) == [0, 255], "Alpha range")
                require(min(bounds[0], bounds[1], 512-bounds[2], 512-bounds[3]) >= 32, "Transparent gutter")
                # Preserve exact validated bytes, no resampling or cropping.
                prepared["gh_veg_" + path.name] = data
        require(len(prepared) == 9 and len(metadata) == 1, "Incomplete inventory")
    output.mkdir(parents=True, exist_ok=True)
    require(not any(output.iterdir()), "Use an empty staging directory")
    for name, data in sorted(prepared.items()):
        (output / name).write_bytes(data)
    (output / "receipt.json").write_text(json.dumps({
        "archive_sha256": pins["archive_sha256"],
        "sprites": [{"file": name, "sha256": digest(data)} for name, data in sorted(prepared.items())],
        "source_metadata": metadata,
        "runtime_integrated": False
    }, indent=2) + "\n")
    print("Verified and staged", len(prepared), "vegetation sprites")
    print("Source manifest:", json.dumps(metadata)[:12000])


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", type=Path, required=True)
    prepare(parser.parse_args().output)
