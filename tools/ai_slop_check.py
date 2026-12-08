#!/usr/bin/env python3
"""Heuristic 'AI-generic UI' detector on a rendered PNG.

Measures real signals on the pixels and prints them raw so the reading is auditable:
  colorfulness (Hasler-Süsstrunk) : low = dull / lifeless
  column symmetry                 : corr(colProfile, reversed) high = template 3-pane
  flatness                        : share of near-zero gradient = flat, no depth
  accent share                    : accent-coloured pixel ratio
Score 0..100, higher = more generic.

    python3 tools/ai_slop_check.py IMAGE [--accent RRGGBB]
"""
import sys

import numpy as np
from PIL import Image


def rgb(h):
    h = h.lstrip('#')
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], dtype=np.float32) / 255.0


def lum(a):
    return 0.2126 * a[..., 0] + 0.7152 * a[..., 1] + 0.0722 * a[..., 2]


def colorfulness(a):
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    rg = r - g
    yb = 0.5 * (r + g) - b
    return float(np.sqrt(rg.std() ** 2 + yb.std() ** 2) + 0.3 * np.sqrt(rg.mean() ** 2 + yb.mean() ** 2))


def main():
    args = [x for x in sys.argv[1:] if not x.startswith('--')]
    acc_hex = '8FB2E8'
    if '--accent' in sys.argv:
        acc_hex = sys.argv[sys.argv.index('--accent') + 1]
    if not args:
        print('usage: ai_slop_check.py IMAGE [--accent RRGGBB]')
        return 2
    im = Image.open(args[0]).convert('RGB')
    im = im.resize((320, max(1, int(im.height * 320 / im.width))), Image.BILINEAR)
    a = np.asarray(im).astype(np.float32) / 255.0

    l = lum(a)
    prof = l.mean(axis=0)
    sym = float(np.corrcoef(prof, prof[::-1])[0, 1]) if prof.std() > 1e-6 else 0.0
    gy, gx = np.gradient(l)
    g = np.sqrt(gx * gx + gy * gy)
    flat = float((g < 0.01).mean())
    cf = colorfulness(a)
    acc = rgb(acc_hex)
    acc_ratio = float((np.abs(a - acc).mean(axis=2) < 0.10).mean())

    score = 0
    flags = []
    if cf < 12:
        score += 30
        flags.append(f'low colorfulness ({cf:.1f})')
    elif cf < 20:
        score += 15
        flags.append(f'low colorfulness ({cf:.1f})')
    if sym > 0.85:
        score += 25
        flags.append(f'symmetric columns (corr {sym:.2f})')
    elif sym > 0.70:
        score += 10
        flags.append(f'mostly symmetric (corr {sym:.2f})')
    if flat > 0.60:
        score += 25
        flags.append(f'flat surfaces ({flat*100:.0f}% near-zero gradient)')
    elif flat > 0.45:
        score += 10
        flags.append(f'fairly flat ({flat*100:.0f}%)')
    if acc_ratio > 0.05:
        score += 20
        flags.append(f'accent overuse ({acc_ratio*100:.1f}%)')

    score = min(100, score)
    print(f'image       : {args[0]}')
    print(f'colorfulness: {cf:.1f}')
    print(f'symmetry    : {sym:.2f}')
    print(f'flatness    : {flat*100:.0f}%')
    print(f'accent      : {acc_ratio*100:.1f}%')
    print(f'GENERIC     : {score}/100')
    if flags:
        for f in flags:
            print(f'  - {f}')
    else:
        print('  - no generic tell above threshold')
    return 0


if __name__ == '__main__':
    sys.exit(main())
