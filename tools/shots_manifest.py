#!/usr/bin/env python3
"""Build a text manifest for a folder of screenshots.

An agent cannot look at a PNG. It can read text. This writes, for every image,
the facts that make a capture checkable without vision:

  * size in bytes, pixel dimensions, md5 (proves two files differ),
  * the OCR text actually found in the image (proves which screen it is),
  * a luminance ASCII thumbnail (proves the layout is not blank / not the
    wrong screen shape).

    python3 tools/shots_manifest.py tools/kml_shots
    python3 tools/shots_manifest.py tools/kml_shots --out tools/kml_shots/SHOTS.txt

The manifest is committed next to the images, so `cat SHOTS.txt` answers
"what is in these pictures" in a diff-friendly, reviewable form.
"""
import argparse
import hashlib
import os
import subprocess
import sys

RAMP = " .:-=+*#%@"


def md5(path):
    h = hashlib.md5()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def ocr(path):
    try:
        out = subprocess.run(
            ["tesseract", path, "-", "--psm", "6"],
            capture_output=True, text=True, timeout=120,
        )
    except FileNotFoundError:
        return ["(tesseract not installed — OCR skipped)"]
    lines = [ln.strip() for ln in out.stdout.splitlines()]
    return [ln for ln in lines if ln]


def ascii_map(path, cols=78, rows=22):
    from PIL import Image
    im = Image.open(path).convert("L").resize((cols, rows))
    px = list(im.get_flattened_data()) if hasattr(im, "get_flattened_data") else list(im.getdata())
    out = []
    for r in range(rows):
        row = px[r * cols:(r + 1) * cols]
        out.append("".join(RAMP[min(len(RAMP) - 1, v * len(RAMP) // 256)] for v in row))
    return out


def diff_bbox(a, b):
    """Bounding box of the pixels that differ between two images, or None."""
    from PIL import Image, ImageChops
    ia = Image.open(a).convert("RGB")
    ib = Image.open(b).convert("RGB")
    if ia.size != ib.size:
        return "sizes differ"
    return ImageChops.difference(ia, ib).getbbox()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("folder")
    ap.add_argument("--out", default=None)
    ap.add_argument("--no-ascii", action="store_true")
    args = ap.parse_args()

    folder = args.folder
    out_path = args.out or os.path.join(folder, "SHOTS.txt")
    names = sorted(n for n in os.listdir(folder) if n.lower().endswith((".png", ".jpg", ".jpeg")))
    if not names:
        sys.exit(f"no images in {folder}")

    from PIL import Image

    blocks = [
        "# Screenshot manifest — generated, do not edit",
        "#",
        "# Every capture is described by text so an agent can verify it without",
        "# seeing the pixels: md5 proves files differ, OCR proves which screen,",
        "# the ASCII map proves the layout is not blank.",
        f"# Regenerate: python3 tools/shots_manifest.py {folder}",
        "",
        f"{len(names)} images",
        "",
    ]

    for name in names:
        path = os.path.join(folder, name)
        w, h = Image.open(path).size
        blocks.append(f"## {name}")
        blocks.append(f"   bytes   : {os.path.getsize(path)}")
        blocks.append(f"   pixels  : {w}x{h}")
        blocks.append(f"   md5     : {md5(path)}")
        text = ocr(path)
        blocks.append(f"   ocr     : {len(text)} lines")
        for ln in text[:14]:
            blocks.append(f"             | {ln[:110]}")
        if not args.no_ascii:
            blocks.append("   ascii   :")
            for ln in ascii_map(path):
                blocks.append(f"             {ln}")
        blocks.append("")

    # Proof that the captures are genuinely different states, not the same frame
    # written ten times: each image is compared with the previous one and the
    # changed rectangle is reported. A no-op tap shows up as "none".
    blocks.append("## state changes (each image vs the previous one)")
    prev = None
    for name in names:
        path = os.path.join(folder, name)
        if prev is not None:
            bbox = diff_bbox(prev, path)
            blocks.append(f"   {os.path.basename(prev)[:34]:36s} -> {name[:34]:36s} {bbox}")
        prev = path
    blocks.append("")

    body = "\n".join(blocks) + "\n"
    with open(out_path, "w", encoding="utf-8") as f:
        f.write(body)
    print(f"{out_path}  ({len(body)} octets, {len(names)} images)")


if __name__ == "__main__":
    main()
