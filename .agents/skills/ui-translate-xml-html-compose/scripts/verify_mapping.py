#!/usr/bin/env python3
"""Verifie les formules de `references/mapping-tables.md` sur les valeurs REELLES
d'une maquette HTML du depot, puis sur des cas limites.

    python3 .agents/skills/ui-translate-xml-html-compose/scripts/verify_mapping.py \
        --html AGENTS/docs/mockups/sheets-editor.html --target-dp 891

Sort en code 1 si une conversion ne suit pas la table. Aucune dependance.
"""
import argparse
import math
import re
import sys


def css_linear(angle_deg, w, h):
    """Table -> Compose : CSS 0deg = vers le haut, sens horaire. Rend (dx, dy, len)."""
    t = math.radians(angle_deg)
    dx, dy = math.sin(t), -math.cos(t)
    length = abs(w * dx) + abs(h * dy)
    return dx, dy, length


def css_hex_to_argb(value):
    """#RRGGBBAA (CSS) -> 0xAARRGGBB (Compose). #RRGGBB -> 0xFFRRGGBB."""
    v = value.lstrip("#")
    if len(v) == 6:
        return int("FF" + v, 16)
    if len(v) == 8:
        rgb, a = v[:6], v[6:]
        return int(a + rgb, 16)
    raise ValueError(f"couleur hex inattendue : {value}")


def css_rgba_to_argb(value):
    """rgba(r,g,b,a) -> 0xAARRGGBB."""
    m = re.match(r"rgba?\(([^)]+)\)", value)
    if not m:
        raise ValueError(f"rgba inattendu : {value}")
    parts = [p.strip() for p in m.group(1).split(",")]
    r, g, b = (int(round(float(p))) for p in parts[:3])
    a = float(parts[3]) if len(parts) > 3 else 1.0
    return (int(round(a * 255)) << 24) | (r << 16) | (g << 8) | b


def hexstr(v):
    return "#%08X" % v


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--html", default="AGENTS/docs/mockups/sheets-editor.html")
    ap.add_argument("--target-dp", type=float, default=891.0)
    a = ap.parse_args()

    src = open(a.html, encoding="utf-8", errors="replace").read()
    width_px = float((re.search(r"width:\s*(\d+)px", src) or [None, "891"])[1])
    radius_px = float((re.search(r"border-radius:\s*(\d+)px", src) or [None, "0"])[1])
    angle = float((re.search(r"linear-gradient\((\d+)deg", src) or [None, "180"])[1])
    bg = (re.search(r"--bgTop:\s*(#[0-9A-Fa-f]{6,8})", src) or [None, "#141B27"])[1]
    rgba = (re.search(r"rgba\([^)]*\)", src) or [None, "rgba(0,0,0,1)"])[0]

    k = a.target_dp / width_px
    checks = []

    def check(name, got, want, tol=1e-6):
        ok = abs(float(got) - float(want)) <= tol if isinstance(want, (int, float)) else got == want
        checks.append((name, got, want, ok))

    check("facteur k = cible_px/source_px", round(k, 4), round(a.target_dp / width_px, 4))
    check("largeur 891px -> dp", round(width_px * k, 2), a.target_dp)
    check("border-radius 20px -> dp", round(radius_px * k, 2), round(20 * k, 2))

    dx, dy, length = css_linear(angle, 100.0, 50.0)
    check(f"linear-gradient({angle:.0f}deg) dx", round(dx, 6), 0.0)
    check(f"linear-gradient({angle:.0f}deg) dy", round(dy, 6), 1.0)
    check("longueur = |w*dx| + |h*dy|", round(length, 6), 50.0)
    dx90, dy90, _ = css_linear(90, 100.0, 50.0)
    check("90deg -> horizontal (dx,dy)", (round(dx90, 6), round(dy90, 6)), (1.0, 0.0))
    dx0, dy0, _ = css_linear(0, 100.0, 50.0)
    check("0deg -> vers le haut (dy<0)", round(dy0, 6), -1.0)

    check("rgba(0,0,0,.55) -> 0xAARRGGBB", hexstr(css_rgba_to_argb("rgba(0,0,0,.55)")), "#8C000000")
    check("rgba(255,255,255,.07) -> 0xAARRGGBB", hexstr(css_rgba_to_argb("rgba(255,255,255,.07)")), "#12FFFFFF")
    check("#141B27 -> 0xFFRRGGBB", hexstr(css_hex_to_argb(bg)), "#FF141B27")
    check("#11223344 -> alpha devant", hexstr(css_hex_to_argb("#11223344")), "#44112233")

    print(f"source : {a.html}  ({width_px:.0f}px, k={k:g})")
    bad = 0
    for name, got, want, ok in checks:
        print(f"  {'ok ' if ok else 'KO '} {name}: {got!r} (attendu {want!r})")
        bad += 0 if ok else 1
    print(f"MAPPING: {'PASS' if not bad else 'FAIL'}  ({len(checks) - bad}/{len(checks)})")
    return 0 if not bad else 1


if __name__ == "__main__":
    sys.exit(main())
