#!/usr/bin/env python3
"""Report mean and stddev of a PNG so a blank capture is caught.

    python3 check_blank.py shot.png

A stddev below ~10 on every channel means the image is essentially uniform
(blank). Requires Pillow.
"""
import sys

from PIL import Image, ImageStat


def main() -> None:
    if len(sys.argv) < 2:
        print("usage: check_blank.py <image>")
        raise SystemExit(2)
    im = Image.open(sys.argv[1]).convert("RGB")
    st = ImageStat.Stat(im)
    mean = [round(x) for x in st.mean]
    std = [round(x) for x in st.stddev]
    blank = all(s < 10 for s in std)
    print(f"{sys.argv[1]}  {im.size[0]}x{im.size[1]}  mean={mean} stddev={std}")
    print("BLANK" if blank else "content")


if __name__ == "__main__":
    main()
