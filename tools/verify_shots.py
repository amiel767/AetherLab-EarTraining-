#!/usr/bin/env python3
"""Prouver qu'une capture a CHANGE, sans vision.

Deux images identiques = aucun etat nouveau. L'outil compare deux PNG et donne
la zone qui differe (`ImageChops.difference().getbbox()`), puis sort en code 1
si rien ne change : un test de capture peut alors echouer pour la bonne raison.

Usage:
    python3 tools/verify_shots.py avant.png apres.png [--label "etat"]
"""
import os
import sys

try:
    from PIL import Image, ImageChops
except ImportError:
    sys.exit("Pillow absent : pip install pillow")


def compare(a, b):
    ia, ib = Image.open(a).convert("RGB"), Image.open(b).convert("RGB")
    if ia.size != ib.size:
        return None, "tailles differentes %s vs %s" % (ia.size, ib.size)
    bbox = ImageChops.difference(ia, ib).getbbox()
    return bbox, None


def main() -> int:
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    if len(args) < 2:
        print(__doc__.strip())
        return 2
    a, b = args[0], args[1]
    label = ""
    if "--label" in sys.argv:
        label = sys.argv[sys.argv.index("--label") + 1]
    for p in (a, b):
        if not os.path.exists(p):
            print("capture absente : " + p)
            return 2
    bbox, err = compare(a, b)
    if err:
        print(err)
        return 1
    if bbox is None:
        print("%s : aucune difference (les deux captures sont identiques)" % (label or "capture"))
        return 1
    print("%s : diff bbox=%s" % (label or "capture", bbox))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
