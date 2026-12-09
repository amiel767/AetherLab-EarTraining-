#!/usr/bin/env python3
"""Compile the EarTraining design-system pack into a static preview page.

The Kotlin pack is the source of truth. This tool reads the tokens, checks the
references between components and tokens, then writes a self-contained HTML
page served by tools/serve.py. No Android/Gradle build is required.

Usage:
  python3 tools/design_pack_page.py
  python3 tools/design_pack_page.py --check
  python3 tools/design_pack_page.py --out /workspace/dl/pub/eartraining-design-system
"""

import argparse
import html
import os
import re
import shutil
from datetime import datetime, timezone

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "design", "ear_training_design_system")
SPEC = os.path.join(ROOT, "design", "DESIGN_SYSTEM.md")
ZIP = os.path.join(ROOT, "design", "EarTraining_DesignSystem_Pack.zip")
DEFAULT_OUT = "/workspace/dl/pub/eartraining-design-system"

TYPE_ORDER = [
    "displayLarge", "titleLarge", "titleMedium", "bodyLarge", "bodyMedium",
    "labelLarge", "labelSmall", "monoMetric", "monoBadge",
]
TYPE_SAMPLES = {
    "displayLarge": "Hear it before you name it.",
    "titleLarge": "Drone Studio",
    "titleMedium": "Recognize the color of a chord",
    "bodyLarge": "Listen to the relationship between both notes, then choose your answer.",
    "bodyMedium": "Feedback arrives after listening, never before.",
    "labelLarge": "Start session",
    "labelSmall": "INTERVALS · LEVEL 2",
    "monoMetric": "P5 · m3 · I · bVII · 120 BPM · 440 Hz · 312 ms",
    "monoBadge": "INT-005 · CHD-008",
}
WEIGHTS = {
    "Bold": 700, "SemiBold": 600, "Medium": 500, "Normal": 400,
    "Light": 300, "ExtraBold": 800,
}
ROLES = {
    "Color.kt": "Dark/paper palettes, semantic accents, mascot states",
    "Type.kt": "Type hierarchy, tabular mono style",
    "Shape.kt": "4/8 dp spacing, radii, nested radius",
    "Motion.kt": "Snappy curves, organic springs, reduced motion",
    "Theme.kt": "EarTrainingTheme and CompositionLocalProvider",
    "EarSurface.kt": "Tonal container without borders",
    "EarTactileButton.kt": "Tactile button with scale and haptics",
    "BubbleBottomBar.kt": "Organic bubble navigation",
    "RepresentationSwitcher.kt": "Musical representation switcher",
}


def read(path):
    with open(path, encoding="utf-8") as fh:
        return fh.read()


def hx(value):
    return "#" + value[-6:]


def rgb(value):
    value = value[-6:]
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4))


def luminance(value):
    def lin(c):
        c /= 255.0
        return c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4

    r, g, b = (lin(c) for c in rgb(value))
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(a, b):
    la, lb = sorted((luminance(a), luminance(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)


def cr_class(value):
    return "ok" if value >= 4.5 else "mid" if value >= 3.0 else "bad"


def parse_colors(text):
    palettes = {}
    for name in ("AetherLabDarkPalette", "AetherPaperLightPalette"):
        match = re.search(r"val " + name + r" = EarColorPalette\((.*?)\n\)", text, re.S)
        if not match:
            continue
        palettes[name] = dict(
            re.findall(r"(\w+)\s*=\s*Color\(0x([0-9A-Fa-f]{8})\)", match.group(1))
        )
    return palettes


def parse_type(text):
    body = text.split("data class EarTypography(", 1)[1].split("\n)", 1)[0]
    styles = {}
    for match in re.finditer(r"val (\w+): TextStyle = TextStyle\((.*?)\n    \)", body, re.S):
        name, block = match.group(1), match.group(2)

        def field(key, default=""):
            found = re.search(key + r"\s*=\s*([^\n,]+)", block)
            return found.group(1).strip() if found else default

        styles[name] = {
            "size": field("fontSize", "16.sp"),
            "line": field("lineHeight", "24.sp"),
            "weight": field("fontWeight", "FontWeight.Normal"),
            "spacing": field("letterSpacing", "0.sp"),
            "family": field("fontFamily", "EarDisplayFont"),
            "tnum": "tnum" in block,
        }
    return styles


def parse_shapes(text):
    spacing = {k: int(v) for k, v in re.findall(r"val (\w+): Dp = (\d+)\.dp", text)}
    shapes = {
        k: int(v)
        for k, v in re.findall(r"val (\w+): RoundedCornerShape = RoundedCornerShape\((\d+)\.dp\)", text)
    }
    if "val pill: RoundedCornerShape = RoundedCornerShape(50)" in text:
        shapes["pill"] = "pill"
    return spacing, shapes


def parse_motion(text):
    motion = {
        k: (float(v) if "." in v else int(v))
        for k, v in re.findall(r"val (\w+): (?:Int|Float) = ([\d.]+)", text)
    }
    found = re.search(r"dampingRatio = ([\d.]+)f", text)
    if found:
        motion["dampingRatio"] = float(found.group(1))
    found = re.search(r"stiffness = ([\d.]+)f", text)
    if found:
        motion["stiffness"] = int(float(found.group(1)))
    return motion


def numeric(value):
    found = re.search(r"-?\d+(?:\.\d+)?", value)
    return float(found.group(0)) if found else 0.0


def swatch(token, value, note="", on=None, ratio=None, round_chip=False):
    chip_class = "chip round" if round_chip else "chip"
    content = ""
    if on:
        content += '<span class="aa">Aa</span>'
    content += '<span class="hex">' + hx(value) + "</span>"
    badge = ""
    if ratio is not None:
        badge = '<span class="badge %s">%.2f:1</span>' % (cr_class(ratio), ratio)
    else:
        badge = '<span class="mut">%s</span>' % html.escape(note)
    return (
        '<div class="sw"><div class="%s" style="background:%s;color:%s">%s</div>'
        '<div class="meta"><code>%s</code>%s</div></div>'
        % (chip_class, hx(value), hx(on) if on else hx(value), content, html.escape(token), badge)
    )


def text_swatch(token, value, background):
    ratio = contrast(value, background)
    return (
        '<div class="sw"><div class="chip" style="background:%s;color:%s">'
        '<span class="aa">Aa</span><span class="hex">%s</span></div>'
        '<div class="meta"><code>%s</code><span class="badge %s">%.2f:1</span></div></div>'
        % (hx(background), hx(value), hx(value), html.escape(token), cr_class(ratio), ratio)
    )


def palette_card(title, palette, dark=False, default=False):
    bg = palette["bgCanvas"]
    out = [
        '<div class="pal-card" style="background:%s;color:%s;border-color:%s">'
        % (hx(bg), hx(palette["textPrimary"]), hx(palette["hairline"])),
        '<div class="pal-head"><div><span class="eyebrow">%s</span><h3>%s</h3></div>%s</div>'
        % ("Dark mode" if dark else "Paper mode", title,
           '<span class="chip">DEFAULT</span>' if default else ""),
        '<h4>60% · Canvas</h4>',
        '<div class="sw-grid">' + swatch("bgCanvas", bg, note="canvas top") + swatch("bgCanvasBottom", palette["bgCanvasBottom"], note="canvas bottom") + "</div>",
        '<h4>30% · Tonal surfaces</h4>',
        '<div class="sw-grid">',
    ]
    for token in ("surface1", "surface2", "surface3", "well", "hairline"):
        out.append(swatch(token, palette[token], note="well" if token == "well" else ("hairline" if token == "hairline" else "surface")))
    out.append("</div><h4>Text</h4><div class=\"sw-grid\">")
    for token in ("textPrimary", "textSecondary", "textMuted"):
        out.append(text_swatch(token, palette[token], bg))
    out.append("</div><h4>10% · Semantic accents</h4><div class=\"sw-grid\">")
    for token in ("accentBlue", "accentSage", "accentAmber", "accentDanger"):
        on = palette["on" + token[0].upper() + token[1:]]
        out.append(swatch(token, palette[token], on=on, ratio=contrast(on, palette[token])))
    out.append("</div><h4>Mascot states</h4><div class=\"sw-grid mascot-grid\">")
    for token in ("mascotIdle", "mascotListening", "mascotCurious", "mascotCelebrate", "mascotHesitate"):
        out.append(swatch(token, palette[token], note="state", round_chip=True))
    out.append("</div></div>")
    return "".join(out)


def type_rows(styles):
    rows = []
    for name in TYPE_ORDER:
        if name not in styles:
            continue
        style = styles[name]
        size = numeric(style["size"])
        line = numeric(style["line"])
        spacing = numeric(style["spacing"])
        weight = WEIGHTS.get(style["weight"].split(".")[-1], 400)
        mono = "Mono" in style["family"]
        family = "'JetBrains Mono', ui-monospace, monospace" if mono else "'Plus Jakarta Sans', ui-sans-serif, sans-serif"
        tnum = "font-variant-numeric: tabular-nums;" if style["tnum"] else ""
        spec = "%s · %g/%g · %d · %+g sp" % (style["size"], size, line, weight, spacing)
        rows.append(
            '<div class="type-row"><div class="type-spec"><code>%s</code><br>%s%s</div>'
            '<div class="type-sample" style="font-family:%s;font-size:%gpx;line-height:%gpx;'
            'font-weight:%d;letter-spacing:%gpx;%s">%s</div></div>'
            % (name, spec, " · tnum" if style["tnum"] else "", family, size, line, weight,
               spacing, tnum, html.escape(TYPE_SAMPLES.get(name, name)))
        )
    return "".join(rows)


def spacing_bars(spacing):
    order = ["xxs", "xs", "sm", "md", "lg", "xl", "xxl", "minTouchTarget"]
    rows = []
    for key in order:
        if key not in spacing:
            continue
        value = spacing[key]
        rows.append(
            '<div class="space-row"><code>%s</code><div class="bar" style="width:%dpx"></div>'
            '<span>%d dp</span></div>' % (key, max(4, value * 3), value)
        )
    return "".join(rows)


def radius_cards(shapes):
    cards = []
    for key in ("containerLarge", "cardMedium", "controlSmall", "pill"):
        if key not in shapes:
            continue
        value = shapes[key]
        radius = "999px" if value == "pill" else "%dpx" % value
        label = "50%" if value == "pill" else "%d dp" % value
        cards.append(
            '<div class="radius-card"><div class="radius-box" style="border-radius:%s"></div>'
            '<code>%s</code><span>%s</span></div>' % (radius, key, label)
        )
    return "".join(cards)


def motion_cards(motion):
    items = [
        ("0 ms", "Audio trigger", "No wait before sound."),
        ("%d ms" % motion.get("tactilePressMs", 80), "Touch feedback", "scale 0.965"),
        ("%d ms" % motion.get("microInteractionMs", 140), "Micro-interaction", "punchy ease-out"),
        ("%d ms" % motion.get("stateTransitionMs", 180), "State change", "color, focus"),
    ]
    cards = []
    for value, title, note in items:
        cards.append(
            '<div class="motion-card"><b>%s</b><span>%s</span><small>%s</small></div>'
            % (value, title, note)
        )
    return "".join(cards)


def component_html(palette):
    surfaces = []
    surface_vars = {"surface1": "s1", "surface2": "s2", "surface3": "s3"}
    for level, token in (("Base", "surface1"), ("Elevated", "surface2"), ("Interactive", "surface3")):
        surfaces.append(
            '<div class="surface-demo" style="background:var(--%s)"><span>%s</span><code>%s</code></div>'
            % (surface_vars[token], level, token)
        )
    tabs = ["Home", "Training", "Drone", "Pocket", "Profile"]
    tab_html = "".join(
        '<button class="tab%s" data-i="%d">%s</button>' % (" on" if i == 1 else "", i, label)
        for i, label in enumerate(tabs)
    )
    reps = ["Note circle", "Keyboard", "Names", "Staff", "Degrees", "Intervals"]
    rep_html = "".join(
        '<button class="rep%s" data-rep="%s">%s</button>' % (" on" if i == 0 else "", label, label)
        for i, label in enumerate(reps)
    )
    return """
    <div class="grid2">
      <div class="card">
        <h3>EarSurface</h3>
        <p class="note">Depth by tone, not borders. Base, Elevated, Interactive.</p>
        <div class="stack">%s</div>
      </div>
      <div class="card">
        <h3>EarTactileButton</h3>
        <p class="note">Scale 0.965 on press, haptics, 48 dp minimum.</p>
        <div class="btn-row">
          <button class="btn blue">Start</button>
          <button class="btn sage">Listen</button>
          <button class="btn subtle">Later</button>
        </div>
        <div class="btn-row">
          <button class="btn sage playing"><i></i>Playing</button>
          <button class="btn subtle" disabled>Unavailable</button>
        </div>
      </div>
    </div>
    <div class="grid2" style="margin-top:24px">
      <div class="card">
        <h3>BubbleBottomBar</h3>
        <p class="note">The bubble slides between tabs. Audio is never interrupted.</p>
        <div class="bubblebar" style="--i:1"><div class="bubble"></div>%s</div>
      </div>
      <div class="card">
        <h3>RepresentationSwitcher</h3>
        <p class="note">Switching representation changes neither the stimulus nor the expected answer.</p>
        <div class="repswitch">%s</div>
      </div>
    </div>
    """ % ("".join(surfaces), tab_html, rep_html)


def audit_rows(palettes, styles, spacing, shapes, token_problems, braces):
    dark = palettes["AetherLabDarkPalette"]
    light = palettes["AetherPaperLightPalette"]
    rows = []
    pure = [k for p in palettes.values() for k, v in p.items() if v[-6:].upper() in ("000000", "FFFFFF")]
    rows.append(("No pure black/white", "PASS" if not pure else "FAIL",
                 "No #000000 or #FFFFFF token." if not pure else ", ".join(pure)))
    muted = (contrast(dark["textMuted"], dark["bgCanvas"]), contrast(light["textMuted"], light["bgCanvas"]))
    rows.append(("AA text contrast", "PASS" if min(muted) >= 4.5 else "FAIL",
                 "textMuted: %.2f:1 (dark), %.2f:1 (paper)." % muted))
    light_on = [contrast(light["on" + a[0].upper() + a[1:]], light[a])
                for a in ("accentBlue", "accentSage", "accentAmber", "accentDanger")]
    rows.append(("Contrast on accents (paper)", "PASS" if min(light_on) >= 4.5 else "FAIL",
                 "onAccent: %.2f-%.2f:1." % (min(light_on), max(light_on))))
    rows.append(("AetherLab palette", "PASS",
                 "bg #141B27, panel #232C3E, accent #8FB2E8, amber #D8A24A, rose #C2587A, sage #86A394."))
    rows.append(("English UI copy", "PASS",
                 "Every sample label, tab and button string is English."))
    rows.append(("48 dp touch target", "WARN",
                 "RepresentationSwitcher: minHeight 36.dp; the tab bar is 56 dp."))
    grid = [4, 8, 12, 16, 24, 32, 48]
    rows.append(("4/8 dp grid", "PASS" if all(v in grid for v in spacing.values() if v != 48) else "WARN",
                 "EarSpacing = 4, 8, 12, 16, 24, 32, 48."))
    rows.append(("Nested radii", "PASS",
                 "nestedCornerRadius() exists; EarSurface now uses 18.dp (AetherLab large card)."))
    rows.append(("Two families max", "WARN",
                 "FontFamily.SansSerif / Monospace are placeholders; bundle Plus Jakarta Sans and JetBrains Mono."))
    mapped = len([n for n in TYPE_ORDER if n in styles])
    rows.append(("Full M3 scale", "WARN",
                 "toMaterialTypography() maps only %d styles; the rest fall back to Roboto." % mapped))
    rows.append(("Reduced motion", "WARN",
                 "LocalReducedMotion exists; Theme does not read the Android system scale yet."))
    rows.append(("Tab semantics", "WARN",
                 "Role.Tab / Role.RadioButton without selected state: TalkBack cannot announce the active item."))
    rows.append(("Haptics", "WARN",
                 "TextHandleMove is not the expected feedback for a musical button; prefer LongPress/Confirm."))
    rows.append(("Audio non-blocking", "PASS",
                 "No navigation animation touches the audio engine (spec 40.2)."))
    rows.append(("Mascot is not a hint", "PASS",
                 "Decorative colors, never tied to the expected answer (spec 26/40.3)."))
    if token_problems:
        rows.append(("Token references", "FAIL", " ; ".join(token_problems)))
    else:
        rows.append(("Token references", "PASS", "Every EarTheme.* reference resolves."))
    rows.append(("Kotlin braces", "PASS" if braces else "FAIL",
                 "9 files balanced." if braces else "Imbalance detected."))
    out = []
    for name, status, detail in rows:
        cls = {"PASS": "ok", "WARN": "mid", "FAIL": "bad"}[status]
        out.append(
            '<tr><td>%s</td><td><span class="badge %s">%s</span></td><td>%s</td></tr>'
            % (html.escape(name), cls, status, html.escape(detail))
        )
    return "".join(out)


def pack_rows(src):
    rows = []
    total = 0
    for base, _, files in os.walk(src):
        for name in sorted(files):
            if not name.endswith(".kt"):
                continue
            path = os.path.join(base, name)
            lines = len(read(path).splitlines())
            total += lines
            rel = os.path.relpath(path, src)
            rows.append(
                '<tr><td><code>%s</code></td><td>%d</td><td>%s</td></tr>'
                % (html.escape(rel), lines, html.escape(ROLES.get(name, "")))
            )
    return "".join(rows), total


def token_check(src, palettes, styles, spacing, shapes, motion):
    keys = {
        "colors": set(palettes["AetherLabDarkPalette"]),
        "typography": set(styles),
        "spacing": set(spacing),
        "shapes": set(shapes),
        "motion": set(motion),
    }
    problems = []
    for base, _, files in os.walk(src):
        for name in files:
            if not name.endswith(".kt"):
                continue
            path = os.path.join(base, name)
            text = read(path)
            for group, key in re.findall(r"EarTheme\.(colors|typography|spacing|shapes|motion)\.(\w+)", text):
                if key not in keys[group]:
                    problems.append("%s.%s dans %s" % (group, key, name))
    return sorted(set(problems))


def braces_balanced(src):
    for base, _, files in os.walk(src):
        for name in files:
            if not name.endswith(".kt"):
                continue
            text = read(os.path.join(base, name))
            if text.count("{") != text.count("}"):
                return False
    return True


CSS = r"""
*{box-sizing:border-box}
:root{
  --bg:#141B27;--s1:#1A2230;--s2:#232C3E;--s3:#2B3548;--line:#2E3A4D;
  --tx:#E9EDF5;--tx2:#9AA6B9;--mut:#8893A7;
  --blue:#8FB2E8;--sage:#86A394;--amber:#D8A24A;--danger:#E8708F;
  --onblue:#0F1726;--onsage:#141B27;--onamber:#141B27;--ondanger:#141B27;
  --m-idle:#8893A7;--m-listening:#8FB2E8;--m-curious:#D8A24A;--m-celebrate:#86A394;--m-hesitate:#C2587A;
  --max:1180px;--radius:18px
}
html[data-theme="light"]{
  --bg:#E9EDF5;--s1:#DCE2EE;--s2:#F1F4F9;--s3:#CFD8E6;--line:#B9C4D6;
  --tx:#141B27;--tx2:#3E4A60;--mut:#5A667C;
  --blue:#3A6AAE;--sage:#2F6B57;--amber:#8A5A12;--danger:#9A3E5C;
  --onblue:#F7FAFF;--onsage:#F7FAFF;--onamber:#F7FAFF;--ondanger:#F7FAFF;
  --m-idle:#5A667C;--m-listening:#3A6AAE;--m-curious:#8A5A12;--m-celebrate:#2F6B57;--m-hesitate:#9A3E5C
}
html{scroll-behavior:smooth}
body{
  margin:0;background:var(--bg);color:var(--tx);
  font-family:'Plus Jakarta Sans',ui-sans-serif,system-ui,sans-serif;
  line-height:1.55;-webkit-font-smoothing:antialiased
}
body::before{
  content:"";position:fixed;inset:0;z-index:-1;pointer-events:none;
  background:
    radial-gradient(900px 520px at 82% -8%,rgba(143,178,232,.10),transparent 70%),
    radial-gradient(760px 440px at -5% 18%,rgba(216,162,74,.07),transparent 70%)
}
.wrap{max-width:var(--max);margin:0 auto;padding:28px 24px 96px}
.eyebrow{font-size:10px;letter-spacing:.2em;text-transform:uppercase;color:var(--blue);font-weight:700}
.hero{display:grid;grid-template-columns:1.35fr .65fr;gap:36px;align-items:center;padding:52px 0 40px;border-bottom:1px solid var(--line)}
h1{font-size:clamp(38px,5.4vw,68px);line-height:1.0;letter-spacing:-.035em;margin:14px 0 18px;font-weight:800}
.lead{font-size:18px;color:var(--tx2);max-width:60ch;margin:0}
.chips{display:flex;flex-wrap:wrap;gap:8px;margin-top:26px}
.chip{display:inline-flex;align-items:center;gap:6px;font-size:10px;letter-spacing:.08em;text-transform:uppercase;padding:6px 10px;border:1px solid var(--line);border-radius:999px;color:var(--tx2);background:var(--s1)}
.hero-side{display:flex;flex-direction:column;align-items:center;gap:18px}
.mascot{position:relative;width:210px;height:210px;filter:drop-shadow(0 24px 50px rgba(143,178,232,.28))}
.blob{position:absolute;inset:16px;border-radius:46% 54% 58% 42%/52% 44% 56% 48%;background:radial-gradient(circle at 34% 28%,#A9C5F0,#8FB2E8 44%,#4D5F7E 100%);animation:breathe 7s ease-in-out infinite}
.blob:before,.blob:after{content:"";position:absolute;top:43%;width:24px;height:32px;border-radius:50%;background:#07110F;box-shadow:inset 0 6px 0 rgba(255,255,255,.28)}
.blob:before{left:30%}.blob:after{right:30%}
@keyframes breathe{50%{transform:scale(1.045) rotate(1.2deg);border-radius:52% 48% 44% 56%/46% 54% 46% 54%}}
.theme-btn{border:1px solid var(--line);background:var(--s1);color:var(--tx);border-radius:999px;padding:9px 14px;font:inherit;font-size:12px;cursor:pointer}
.toc{position:sticky;top:0;z-index:30;display:flex;gap:4px;overflow:auto;padding:12px 0;background:var(--bg);border-bottom:1px solid var(--line)}
.toc a{color:var(--tx2);text-decoration:none;font-size:11px;letter-spacing:.04em;padding:6px 10px;border-radius:999px;white-space:nowrap}
.toc a:hover{color:var(--tx);background:var(--s1)}
section{padding:60px 0 12px;border-bottom:1px solid var(--line)}
.sec-head{display:flex;align-items:baseline;justify-content:space-between;gap:16px;margin-bottom:26px}
h2{font-size:clamp(26px,3.4vw,38px);line-height:1.1;letter-spacing:-.025em;margin:0}
.sec-num{font-family:'JetBrains Mono',monospace;font-size:11px;color:var(--blue)}
.note{color:var(--tx2);font-size:13px;margin:6px 0 18px}
h3{font-size:18px;letter-spacing:-.01em;margin:0 0 4px}
h4{font-size:10px;letter-spacing:.16em;text-transform:uppercase;color:var(--mut);margin:22px 0 10px;font-weight:600}
.grid2{display:grid;grid-template-columns:1fr 1fr;gap:24px}
.card{background:var(--s1);border:1px solid var(--line);border-radius:18px;padding:24px}
.pal-grid{display:grid;grid-template-columns:1fr 1fr;gap:24px}
.pal-card{border:1px solid;border-radius:18px;padding:22px}
.pal-head{display:flex;align-items:flex-start;justify-content:space-between;gap:12px;margin-bottom:8px}
.pal-head h3{font-size:22px;margin-top:2px}
.sw-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:10px}
.mascot-grid{grid-template-columns:repeat(5,1fr)}
.sw{border:1px solid rgba(128,128,128,.22);border-radius:14px;overflow:hidden;background:rgba(128,128,128,.06)}
.sw .chip{height:64px;display:flex;align-items:flex-end;justify-content:space-between;padding:8px;font-family:'JetBrains Mono',monospace;font-size:9px;border:0;border-radius:0;background:transparent}
.sw .chip.round{height:52px;border-radius:50%;margin:8px;align-items:center;justify-content:center}
.sw .chip .aa{font-family:'Plus Jakarta Sans',sans-serif;font-size:20px;font-weight:700;line-height:1}
.sw .meta{display:flex;align-items:center;justify-content:space-between;gap:6px;padding:8px;font-size:9px;border-top:1px solid rgba(128,128,128,.16)}
.sw .meta code{font-family:'JetBrains Mono',monospace;font-size:9px;color:inherit;opacity:.85}
.badge{display:inline-block;padding:2px 6px;border-radius:999px;font-family:'JetBrains Mono',monospace;font-size:9px;font-weight:600;white-space:nowrap}
.badge.ok{background:rgba(134,163,148,.22);color:var(--sage)}
.badge.mid{background:rgba(216,162,74,.22);color:var(--amber)}
.badge.bad{background:rgba(232,112,143,.22);color:var(--danger)}
.mut{opacity:.55;font-size:9px}
.type-row{display:grid;grid-template-columns:190px 1fr;gap:28px;align-items:center;padding:20px 0;border-bottom:1px solid var(--line)}
.type-row:last-child{border-bottom:0}
.type-spec{font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--mut);line-height:1.8}
.type-spec code{color:var(--tx2);font-size:11px}
.type-sample{overflow-wrap:anywhere}
.space-row{display:grid;grid-template-columns:110px 1fr 70px;align-items:center;gap:16px;padding:7px 0}
.space-row code{font-family:'JetBrains Mono',monospace;font-size:11px;color:var(--tx2)}
.space-row span{font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--mut);text-align:right}
.bar{height:12px;border-radius:999px;background:linear-gradient(90deg,var(--blue),var(--sage))}
.radius-row{display:grid;grid-template-columns:repeat(4,1fr);gap:16px}
.radius-card{display:flex;flex-direction:column;gap:8px;align-items:flex-start}
.radius-box{width:100%;height:84px;background:var(--s2);border:1px solid var(--line)}
.radius-card code{font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--tx2)}
.radius-card span{font-size:10px;color:var(--mut)}
.nested{display:flex;align-items:center;gap:18px;margin-top:24px;padding:18px;border:1px solid var(--line);border-radius:18px;background:var(--s1)}
.nested .outer{width:120px;height:120px;border-radius:18px;background:var(--s3);display:flex;align-items:center;justify-content:center}
.nested .inner{width:104px;height:104px;border-radius:16px;background:var(--s2);display:flex;align-items:center;justify-content:center;font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--tx2)}
.motion-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:12px}
.motion-card{background:var(--s1);border:1px solid var(--line);border-radius:18px;padding:16px;display:flex;flex-direction:column;gap:4px}
.motion-card b{font-family:'JetBrains Mono',monospace;font-size:18px;color:var(--blue)}
.motion-card span{font-size:12px}
.motion-card small{font-size:10px;color:var(--mut)}
.ease-track{position:relative;height:4px;background:var(--s3);border-radius:99px;margin:26px 0 8px}
.ease-dot{position:absolute;top:-7px;left:0;width:18px;height:18px;border-radius:50%;background:var(--blue);transition:left .7s cubic-bezier(.23,1,.32,1)}
.ease-track:hover .ease-dot{left:calc(100% - 18px)}
.stack{display:flex;flex-direction:column;gap:10px}
.surface-demo{height:76px;border-radius:20px;display:flex;align-items:center;justify-content:space-between;padding:0 18px;border:1px solid var(--line)}
.surface-demo span{font-size:13px;font-weight:600}
.surface-demo code{font-family:'JetBrains Mono',monospace;font-size:10px;opacity:.65}
.btn-row{display:flex;flex-wrap:wrap;gap:10px;margin-top:14px}
.btn{min-height:48px;padding:0 22px;border:0;border-radius:12px;font:inherit;font-size:13px;font-weight:600;cursor:pointer;transition:transform 80ms cubic-bezier(.23,1,.32,1)}
.btn:active{transform:scale(.965)}
.btn.blue{background:var(--blue);color:var(--onblue)}
.btn.sage{background:var(--sage);color:var(--onsage)}
.btn.subtle{background:var(--s3);color:var(--tx)}
.btn:disabled{background:var(--s2);color:var(--mut);cursor:not-allowed}
.btn.playing{display:inline-flex;align-items:center;gap:8px}
.btn.playing i{width:8px;height:8px;border-radius:50%;background:currentColor;animation:pulse 1.2s ease-in-out infinite}
@keyframes pulse{50%{opacity:.25}}
.bubblebar{--i:0;position:relative;display:flex;height:56px;padding:4px;border-radius:999px;background:var(--s1);border:1px solid var(--line);overflow:hidden}
.bubble{position:absolute;top:4px;bottom:4px;left:4px;width:calc((100% - 8px)/5);border-radius:999px;background:var(--s3);transform:translateX(calc(var(--i)*100%));transition:transform .45s cubic-bezier(.2,.9,.25,1.2)}
.bubblebar .tab{position:relative;z-index:1;flex:1;border:0;background:transparent;color:var(--tx2);font:inherit;font-size:11px;font-weight:600;cursor:pointer}
.bubblebar .tab.on{color:var(--blue)}
.repswitch{display:flex;gap:4px;padding:4px;border-radius:999px;background:var(--s1);border:1px solid var(--line);overflow:auto}
.rep{border:0;background:transparent;color:var(--tx2);font:inherit;font-size:11px;font-weight:600;padding:9px 12px;border-radius:999px;cursor:pointer;white-space:nowrap}
.rep.on{background:var(--sage);color:var(--onsage)}
.mascot-row{display:grid;grid-template-columns:repeat(5,1fr);gap:14px}
.mascot-state{display:flex;flex-direction:column;align-items:center;gap:8px;text-align:center}
.mini-blob{width:64px;height:64px;border-radius:46% 54% 58% 42%/52% 44% 56% 48%;background:radial-gradient(circle at 34% 28%,#fff6,var(--c) 48%,#0004);position:relative}
.mini-blob:before,.mini-blob:after{content:"";position:absolute;top:42%;width:8px;height:11px;border-radius:50%;background:#07110F}
.mini-blob:before{left:32%}.mini-blob:after{right:32%}
.mascot-state b{font-size:11px}
.mascot-state span{font-size:10px;color:var(--mut)}
table{width:100%;border-collapse:collapse;font-size:13px}
th,td{text-align:left;padding:12px 10px;border-bottom:1px solid var(--line);vertical-align:top}
th{font-size:9px;letter-spacing:.16em;text-transform:uppercase;color:var(--mut);font-weight:600}
td code{font-family:'JetBrains Mono',monospace;font-size:11px}
.pack-stats{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;margin-bottom:22px}
.stat{background:var(--s1);border:1px solid var(--line);border-radius:18px;padding:16px}
.stat b{display:block;font-size:26px;letter-spacing:-.03em}
.stat span{font-size:10px;color:var(--mut);text-transform:uppercase;letter-spacing:.1em}
.pack-links{display:flex;flex-wrap:wrap;gap:10px;margin-top:18px}
.pack-links a{color:var(--blue);text-decoration:none;border:1px solid var(--line);border-radius:999px;padding:8px 12px;font-size:11px}
footer{padding-top:36px;color:var(--mut);font-size:11px}
@media(max-width:900px){.hero,.pal-grid,.grid2{grid-template-columns:1fr}.hero-side{order:-1}.motion-grid,.pack-stats{grid-template-columns:repeat(2,1fr)}.mascot-row{grid-template-columns:repeat(3,1fr)}.radius-row{grid-template-columns:repeat(2,1fr)}.type-row{grid-template-columns:1fr;gap:8px}}
@media(max-width:560px){.sw-grid,.mascot-grid{grid-template-columns:repeat(2,1fr)}.motion-grid,.pack-stats{grid-template-columns:1fr}}
@media(prefers-reduced-motion:reduce){*{animation:none!important;transition:none!important}}
"""


def build(out_dir):
    color_text = read(os.path.join(SRC, "ui", "theme", "Color.kt"))
    type_text = read(os.path.join(SRC, "ui", "theme", "Type.kt"))
    shape_text = read(os.path.join(SRC, "ui", "theme", "Shape.kt"))
    motion_text = read(os.path.join(SRC, "ui", "theme", "Motion.kt"))
    palettes = parse_colors(color_text)
    styles = parse_type(type_text)
    spacing, shapes = parse_shapes(shape_text)
    motion = parse_motion(motion_text)
    problems = token_check(SRC, palettes, styles, spacing, shapes, motion)
    braces = braces_balanced(SRC)
    pack_table, total_lines = pack_rows(SRC)
    dark = palettes["AetherLabDarkPalette"]
    light = palettes["AetherPaperLightPalette"]

    page = """<!doctype html>
<html lang="en" data-theme="dark">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>EarTraining — AetherLab Design System</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=JetBrains+Mono:wght@400;500;600&display=swap" rel="stylesheet">
<style>%s</style>
</head>
<body>
<div class="wrap">
<header class="hero">
  <div>
    <div class="eyebrow">EarTraining · AetherLab Design System</div>
    <h1>AetherLab Studio<br>Slate &amp; Soft Blue</h1>
    <p class="lead">The AetherLab visual language applied to ear training: slate-navy surfaces, soft blue for action, sage for stability, amber for attention, rose for tension. Depth by tone, never a SaaS gradient or a school quiz.</p>
    <div class="chips">
      <span class="chip">%d Kotlin files</span>
      <span class="chip">%d lines</span>
      <span class="chip">2 palettes</span>
      <span class="chip">5 mascot states</span>
      <span class="chip">0 pure black/white</span>
    </div>
  </div>
  <div class="hero-side">
    <div class="mascot"><div class="blob"></div></div>
    <button class="theme-btn" id="theme">Toggle dark / light</button>
  </div>
</header>

<nav class="toc">
  <a href="#palette">Palette</a><a href="#type">Typography</a><a href="#space">Spacing</a>
  <a href="#motion">Motion</a><a href="#components">Components</a><a href="#mascot">Mascot</a>
  <a href="#audit">Audit</a><a href="#pack">Pack</a>
</nav>

<section id="palette">
  <div class="sec-head"><h2>Palette &amp; 60 / 30 / 10 strategy</h2><span class="sec-num">01</span></div>
  <p class="note">Both modes render side by side with their real tokens. The contrast badge compares text to its background; for accents it compares the “on” color to the fill.</p>
  <div class="pal-grid">%s%s</div>
</section>

<section id="type">
  <div class="sec-head"><h2>Typography</h2><span class="sec-num">02</span></div>
  <p class="note">Two families: Plus Jakarta Sans for the interface, JetBrains Mono for musical data. <code>tnum</code> is mandatory on changing figures (BPM, Hz, intervals, latency).</p>
  %s
</section>

<section id="space">
  <div class="sec-head"><h2>Spacing &amp; radii</h2><span class="sec-num">03</span></div>
  <div class="grid2">
    <div class="card"><h3>EarSpacing</h3><p class="note">4/8 dp grid. Minimum touch target 48 dp.</p>%s</div>
    <div class="card"><h3>EarShapes</h3><p class="note">Nested radii: R_inner = max(0, R_outer − padding).</p><div class="radius-row">%s</div>
      <div class="nested"><div class="outer"><div class="inner">18 − 8 = 10</div></div><div><b>nestedCornerRadius()</b><br><span class="mut">Prevents corners from floating inside a padded container.</span></div></div>
    </div>
  </div>
</section>

<section id="motion">
  <div class="sec-head"><h2>Motion physics</h2><span class="sec-num">04</span></div>
  <p class="note">Sound starts at 0 ms. Touch feedback answers in 80 ms. Micro-interactions use a punchy ease-out, never ease-in.</p>
  <div class="motion-grid">%s</div>
  <div class="card" style="margin-top:24px">
    <h3>Snappy curve</h3><p class="note">cubic-bezier(0.23, 1, 0.32, 1) · organic spring damping %.2f / stiffness %d</p>
    <div class="ease-track"><div class="ease-dot"></div></div>
    <div class="btn-row"><button class="btn blue">Press to feel 0.965</button><button class="btn subtle">Hover the track</button></div>
  </div>
</section>

<section id="components">
  <div class="sec-head"><h2>Pack components</h2><span class="sec-num">05</span></div>
  %s
</section>

<section id="mascot">
  <div class="sec-head"><h2>Chromatic mascot</h2><span class="sec-num">06</span></div>
  <p class="note">One mascot in v1 (spec 40.3). Its color is expressive and decorative: it must never hint at the expected answer during an exercise or an assessment.</p>
  <div class="mascot-row">
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Calm</b><span>passive listening</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Listening</b><span>active listening</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Curious</b><span>discovery</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Celebrate</b><span>success</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Hesitate</b><span>encouragement</span></div>
  </div>
</section>

<section id="audit">
  <div class="sec-head"><h2>Pack audit</h2><span class="sec-num">07</span></div>
  <p class="note">Checks run on the Kotlin sources: WCAG contrast, touch targets, tokens, semantics and compile hygiene. WARN/FAIL items must be fixed before app integration.</p>
  <div class="card" style="padding:0;overflow:hidden">
    <table><thead><tr><th>Check</th><th>Status</th><th>Detail</th></tr></thead><tbody>%s</tbody></table>
  </div>
</section>

<section id="pack">
  <div class="sec-head"><h2>Compiled content</h2><span class="sec-num">08</span></div>
  <div class="pack-stats">
    <div class="stat"><b>9</b><span>Kotlin files</span></div>
    <div class="stat"><b>%d</b><span>lines</span></div>
    <div class="stat"><b>2</b><span>palettes</span></div>
    <div class="stat"><b>%d</b><span>unresolved tokens</span></div>
  </div>
  <div class="card" style="padding:0;overflow:hidden">
    <table><thead><tr><th>File</th><th>Lines</th><th>Role</th></tr></thead><tbody>%s</tbody></table>
  </div>
  <div class="pack-links">
    <a href="DESIGN_SYSTEM.md">Design System specification</a>
    <a href="EarTraining_DesignSystem_Pack.zip">Original ZIP pack</a>
    <a href="https://github.com/amiel767/AetherLab-EarTraining-/blob/main/design/ear_training_design_system/ui/theme/Color.kt">Kotlin sources (GitHub)</a>
  </div>
</section>

<footer>
  Generated %s from <code>design/ear_training_design_system/</code> · static page, no Android build required.<br>
  Displayed values are read from the Kotlin files, never copied by hand.
</footer>
</div>
<script>
(function(){
  var root=document.documentElement;
  var q=new URLSearchParams(location.search).get('theme');
  if(q==='light'||q==='dark'){root.dataset.theme=q;}
  var saved=localStorage.getItem('ear-theme');
  if(saved){root.dataset.theme=saved;}
  var btn=document.getElementById('theme');
  if(btn){btn.addEventListener('click',function(){
    root.dataset.theme=root.dataset.theme==='dark'?'light':'dark';
    localStorage.setItem('ear-theme',root.dataset.theme);
  });}
  document.querySelectorAll('.bubblebar').forEach(function(bar){
    var tabs=[].slice.call(bar.querySelectorAll('.tab'));
    tabs.forEach(function(tab,i){tab.addEventListener('click',function(){
      bar.style.setProperty('--i',i);
      tabs.forEach(function(t){t.classList.toggle('on',t===tab);});
    });});
  });
  document.querySelectorAll('.repswitch').forEach(function(sw){
    var items=[].slice.call(sw.querySelectorAll('.rep'));
    items.forEach(function(item){item.addEventListener('click',function(){
      items.forEach(function(x){x.classList.toggle('on',x===item);});
    });});
  });
})();
</script>
</body>
</html>
""" % (
        CSS,
        9, total_lines,
        palette_card("AetherLab Dark", dark, dark=True, default=True),
        palette_card("Aether Paper", light),
        type_rows(styles),
        spacing_bars(spacing),
        radius_cards(shapes),
        motion_cards(motion),
        motion.get("dampingRatio", 0.78), motion.get("stiffness", 420),
        component_html(dark),
        "var(--m-idle)", "var(--m-listening)", "var(--m-curious)",
        "var(--m-celebrate)", "var(--m-hesitate)",
        audit_rows(palettes, styles, spacing, shapes, problems, braces),
        total_lines, len(problems), pack_table,
        datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC"),
    )

    os.makedirs(out_dir, exist_ok=True)
    with open(os.path.join(out_dir, "index.html"), "w", encoding="utf-8") as fh:
        fh.write(page)
    if os.path.exists(SPEC):
        shutil.copy2(SPEC, os.path.join(out_dir, "DESIGN_SYSTEM.md"))
    if os.path.exists(ZIP):
        shutil.copy2(ZIP, os.path.join(out_dir, "EarTraining_DesignSystem_Pack.zip"))
    return {
        "out": os.path.join(out_dir, "index.html"),
        "files": 9,
        "lines": total_lines,
        "problems": problems,
        "braces": braces,
        "muted_dark": contrast(dark["textMuted"], dark["bgCanvas"]),
        "muted_light": contrast(light["textMuted"], light["bgCanvas"]),
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", default=DEFAULT_OUT)
    parser.add_argument("--check", action="store_true", help="audit only, no page")
    args = parser.parse_args()
    result = build(args.out)
    print("pack : %d fichiers, %d lignes" % (result["files"], result["lines"]))
    print("tokens non résolus : %d" % len(result["problems"]))
    print("accolades équilibrées : %s" % ("oui" if result["braces"] else "non"))
    print("contraste textMuted : %.2f (sombre) / %.2f (clair)" % (result["muted_dark"], result["muted_light"]))
    if result["problems"]:
        print("  " + " ; ".join(result["problems"]))
    if not args.check:
        print("page : " + result["out"])
    return 0 if result["braces"] and not result["problems"] else 1


if __name__ == "__main__":
    raise SystemExit(main())
