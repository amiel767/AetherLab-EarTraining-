#!/usr/bin/env python3
"""SVG -> Android VectorDrawable.

Handles the shapes an icon set actually uses: path, rect (with rx), circle,
ellipse, line, polyline, polygon, nested <g> with inherited fill/stroke, and
`transform="rotate(a cx cy)"` (emitted as a <group> so the geometry stays exact).

`currentColor` becomes white so the drawable can be tinted from Compose.

Usage:
    python3 tools/svg2vector.py in.svg out.xml [--size 20] [--stroke-ratio 0.06]
"""
import argparse
import re
import xml.etree.ElementTree as ET

NS = "{http://www.w3.org/2000/svg}"
ATTRS = ("fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin")


def num(v, default=0.0):
    if v is None:
        return default
    m = re.match(r"-?[\d.]+", str(v))
    return float(m.group(0)) if m else default


def color(v):
    if v is None or v in ("none", "transparent"):
        return None
    if v == "currentColor":
        return "#FFFFFF"
    return v


def rounded_rect(x, y, w, h, rx, ry=None):
    ry = rx if ry is None else ry
    if rx <= 0 and ry <= 0:
        return f"M{x},{y}H{x + w}V{y + h}H{x}Z"
    return (
        f"M{x + rx},{y}H{x + w - rx}A{rx},{ry} 0 0 1 {x + w},{y + ry}"
        f"V{y + h - ry}A{rx},{ry} 0 0 1 {x + w - rx},{y + h}"
        f"H{x + rx}A{rx},{ry} 0 0 1 {x},{y + h - ry}"
        f"V{y + ry}A{rx},{ry} 0 0 1 {x + rx},{y}Z"
    )


def ellipse_path(cx, cy, rx, ry):
    return (
        f"M{cx - rx},{cy}a{rx},{ry} 0 1,0 {2 * rx},0"
        f"a{rx},{ry} 0 1,0 {-2 * rx},0Z"
    )


def style_of(el, inherited):
    st = dict(inherited)
    for a in ATTRS:
        if a in el.attrib:
            st[a] = el.attrib[a]
    return st


def paths_of(el, inherited, out):
    st = style_of(el, inherited)
    tag = el.tag.replace(NS, "")
    if tag == "g":
        for child in el:
            paths_of(child, st, out)
        return
    d = None
    if tag == "path":
        d = el.attrib.get("d")
    elif tag == "rect":
        d = rounded_rect(
            num(el.attrib.get("x")), num(el.attrib.get("y")),
            num(el.attrib.get("width")), num(el.attrib.get("height")),
            num(el.attrib.get("rx")), num(el.attrib.get("ry")) if el.attrib.get("ry") else None,
        )
    elif tag == "circle":
        r = num(el.attrib.get("r"))
        d = ellipse_path(num(el.attrib.get("cx")), num(el.attrib.get("cy")), r, r)
    elif tag == "ellipse":
        d = ellipse_path(num(el.attrib.get("cx")), num(el.attrib.get("cy")),
                         num(el.attrib.get("rx")), num(el.attrib.get("ry")))
    elif tag == "line":
        d = f"M{num(el.attrib.get('x1'))},{num(el.attrib.get('y1'))}L{num(el.attrib.get('x2'))},{num(el.attrib.get('y2'))}"
    elif tag in ("polyline", "polygon"):
        pts = [p for p in re.split(r"[ ,]+", el.attrib.get("points", "").strip()) if p]
        pairs = list(zip(pts[0::2], pts[1::2]))
        if pairs:
            d = "M" + "L".join(f"{x},{y}" for x, y in pairs) + ("Z" if tag == "polygon" else "")
    if not d:
        return

    fill = color(st.get("fill", "none"))
    stroke = color(st.get("stroke"))
    transform = el.attrib.get("transform", "")
    rot = re.match(r"rotate\(\s*(-?[\d.]+)[\s,]+(-?[\d.]+)[\s,]+(-?[\d.]+)", transform)

    attrs = {"pathData": d}
    if fill:
        attrs["fillColor"] = fill
    if stroke:
        attrs["strokeColor"] = stroke
        if "stroke-width" in st:
            attrs["strokeWidth"] = str(num(st["stroke-width"]))
        if st.get("stroke-linecap"):
            attrs["strokeLineCap"] = st["stroke-linecap"]
        if st.get("stroke-linejoin"):
            attrs["strokeLineJoin"] = st["stroke-linejoin"]
    out.append((attrs, rot.groups() if rot else None))


def build(svg_path, size, stroke_ratio):
    root = ET.parse(svg_path).getroot()
    vb = [float(v) for v in re.split(r"[ ,]+", root.attrib["viewBox"].strip())]
    minx, miny, w, h = vb
    raw = []
    base = {a: root.attrib[a] for a in ATTRS if a in root.attrib}
    for child in root:
        if child.tag.replace(NS, "") in ("metadata", "title", "desc", "defs"):
            continue
        paths_of(child, base, raw)

    # One visual weight for the whole set: the widest source stroke is normalised
    # to stroke_ratio * viewport, so a 540-unit drawing and a 100-unit drawing
    # read the same at 20 dp.
    widths = [float(a["strokeWidth"]) for a, _ in raw if "strokeWidth" in a]
    scale = (stroke_ratio * max(w, h)) / max(widths) if widths else 1.0

    lines = [
        '<?xml version="1.0" encoding="utf-8"?>',
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        f'    android:width="{size}dp"',
        f'    android:height="{size}dp"',
        f'    android:viewportWidth="{w:g}"',
        f'    android:viewportHeight="{h:g}">',
        f'    <group android:translateX="{-minx:g}" android:translateY="{-miny:g}">',
    ]
    for attrs, rot in raw:
        pad = "        "
        if rot:
            lines.append(f'{pad}<group android:rotation="{rot[0]}" '
                         f'android:pivotX="{rot[1]}" android:pivotY="{rot[2]}">')
            pad = "            "
        lines.append(f"{pad}<path")
        for k, v in attrs.items():
            if k == "strokeWidth":
                v = f"{float(v) * scale:.2f}"
            lines.append(f'{pad}    android:{k}="{v}"')
        lines.append(f"{pad}    />")
        if rot:
            lines.append("        </group>")
    lines.append("    </group>")
    lines.append("</vector>")
    return "\n".join(lines) + "\n"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("src")
    ap.add_argument("dst")
    ap.add_argument("--size", type=int, default=20)
    ap.add_argument("--stroke-ratio", type=float, default=0.06)
    a = ap.parse_args()
    xml = build(a.src, a.size, a.stroke_ratio)
    open(a.dst, "w").write(xml)
    print(f"{a.dst}  {len(xml.splitlines())} lignes")


if __name__ == "__main__":
    main()
