#!/usr/bin/env python3
"""Zoom ASCII avec regle de colonnes. Usage:
    python3 tools/ascii_shot.py <png> x0 y0 x1 y1 [cols]
"""
import sys
from PIL import Image

f = sys.argv[1]
nums = [int(v) for v in sys.argv[2:]]
box = tuple(nums[:4]) if len(nums) >= 4 else None
cols = nums[4] if len(nums) >= 5 else 96

im = Image.open(f).convert("L")
if box:
    im = im.crop(box)
w, h = im.size
cols = max(8, min(cols, w))
rows = max(1, int(cols * h / w * 0.5))
small = im.resize((cols, rows))
ramp = " .:-=+*#%@"
px = small.load()
print("    " + "".join(str((i // 10) % 10) if i % 10 == 0 else " " for i in range(cols)))
for y in range(rows):
    print("%3d " % y + "".join(ramp[min(9, px[x, y] * 10 // 256)] for x in range(cols)))
