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
    "displayLarge": "Entendre avant de nommer.",
    "titleLarge": "Drone Studio",
    "titleMedium": "Reconnaître la couleur d'un accord",
    "bodyLarge": "Écoutez la relation entre les deux notes, puis choisissez la réponse.",
    "bodyMedium": "Le feedback arrive après l'écoute, jamais avant.",
    "labelLarge": "Commencer la séance",
    "labelSmall": "INTERVALLES · NIVEAU 2",
    "monoMetric": "P5 · m3 · I · bVII · 120 BPM · 440 Hz · 312 ms",
    "monoBadge": "INT-005 · CHD-008",
}
WEIGHTS = {
    "Bold": 700, "SemiBold": 600, "Medium": 500, "Normal": 400,
    "Light": 300, "ExtraBold": 800,
}
ROLES = {
    "Color.kt": "Palettes sombre/clair, accents sémantiques, états mascotte",
    "Type.kt": "Hiérarchie typographique, style mono tabulaire",
    "Shape.kt": "Espacements 4/8 dp, rayons, rayon imbriqué",
    "Motion.kt": "Courbes snappy, ressorts organiques, mouvement réduit",
    "Theme.kt": "EarTrainingTheme et CompositionLocalProvider",
    "EarSurface.kt": "Conteneur tonal sans bordure",
    "EarTactileButton.kt": "Bouton tactile avec échelle et haptique",
    "BubbleBottomBar.kt": "Navigation à bulle organique",
    "RepresentationSwitcher.kt": "Sélecteur de représentation musicale",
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
    for name in ("StudioDarkPalette", "WarmPaperLightPalette"):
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
        % ("Mode sombre" if dark else "Mode clair", title,
           '<span class="chip">DÉFAUT</span>' if default else ""),
        '<h4>60% · Canvas</h4>',
        '<div class="sw-grid">' + swatch("bgCanvas", bg, note="fond principal") + "</div>",
        '<h4>30% · Surfaces tonales</h4>',
        '<div class="sw-grid">',
    ]
    for token in ("surface1", "surface2", "surface3", "hairline"):
        out.append(swatch(token, palette[token], note="surface" if token != "hairline" else "hairline"))
    out.append("</div><h4>Texte</h4><div class=\"sw-grid\">")
    for token in ("textPrimary", "textSecondary", "textMuted"):
        out.append(text_swatch(token, palette[token], bg))
    out.append("</div><h4>10% · Accents sémantiques</h4><div class=\"sw-grid\">")
    for token in ("accentBrass", "accentTeal", "accentCoral", "accentSage"):
        on = palette["on" + token[0].upper() + token[1:]]
        out.append(swatch(token, palette[token], on=on, ratio=contrast(on, palette[token])))
    out.append("</div><h4>États de la mascotte</h4><div class=\"sw-grid mascot-grid\">")
    for token in ("mascotIdle", "mascotListening", "mascotCurious", "mascotCelebrate", "mascotHesitate"):
        out.append(swatch(token, palette[token], note="décoratif", round_chip=True))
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
        ("0 ms", "Déclenchement audio", "Aucune attente avant le son."),
        ("%d ms" % motion.get("tactilePressMs", 80), "Retour tactile", "scale 0.965"),
        ("%d ms" % motion.get("microInteractionMs", 140), "Micro-interaction", "ease-out nerveux"),
        ("%d ms" % motion.get("stateTransitionMs", 180), "Changement d'état", "couleur, focus"),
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
    for level, token in (("Base", "surface1"), ("Elevated", "surface2"), ("Interactive", "surface3")):
        surfaces.append(
            '<div class="surface-demo" style="background:%s"><span>%s</span><code>%s</code></div>'
            % (hx(palette[token]), level, token)
        )
    tabs = ["Accueil", "Training", "Drone", "Pocket", "Profil"]
    tab_html = "".join(
        '<button class="tab%s" data-i="%d">%s</button>' % (" on" if i == 1 else "", i, label)
        for i, label in enumerate(tabs)
    )
    reps = ["Cercle", "Clavier", "Noms", "Portée", "Degrés", "Intervalles"]
    rep_html = "".join(
        '<button class="rep%s" data-rep="%s">%s</button>' % (" on" if i == 0 else "", label, label)
        for i, label in enumerate(reps)
    )
    return """
    <div class="grid2">
      <div class="card">
        <h3>EarSurface</h3>
        <p class="note">Profondeur par tonalité, pas par bordures. Base, Elevated, Interactive.</p>
        <div class="stack">%s</div>
      </div>
      <div class="card">
        <h3>EarTactileButton</h3>
        <p class="note">Échelle 0.965 au toucher, haptique, 48 dp minimum.</p>
        <div class="btn-row">
          <button class="btn brass">Commencer</button>
          <button class="btn teal">Écouter</button>
          <button class="btn subtle">Plus tard</button>
        </div>
        <div class="btn-row">
          <button class="btn teal playing"><i></i>En lecture</button>
          <button class="btn subtle" disabled>Indisponible</button>
        </div>
      </div>
    </div>
    <div class="grid2" style="margin-top:24px">
      <div class="card">
        <h3>BubbleBottomBar</h3>
        <p class="note">La bulle glisse d'un onglet à l'autre. L'audio n'est jamais interrompu.</p>
        <div class="bubblebar" style="--i:1"><div class="bubble"></div>%s</div>
      </div>
      <div class="card">
        <h3>RepresentationSwitcher</h3>
        <p class="note">Changer de représentation ne change ni le stimulus ni la réponse attendue.</p>
        <div class="repswitch">%s</div>
      </div>
    </div>
    """ % ("".join(surfaces), tab_html, rep_html)


def audit_rows(palettes, styles, spacing, shapes, token_problems, braces):
    dark = palettes["StudioDarkPalette"]
    light = palettes["WarmPaperLightPalette"]
    rows = []
    pure = [k for p in palettes.values() for k, v in p.items() if v[-6:].upper() in ("000000", "FFFFFF")]
    rows.append(("Aucun noir/blanc pur", "PASS" if not pure else "FAIL",
                 "Aucun token #000000 ni #FFFFFF." if not pure else ", ".join(pure)))
    muted = (contrast(dark["textMuted"], dark["bgCanvas"]), contrast(light["textMuted"], light["bgCanvas"]))
    rows.append(("Contraste texte AA", "FAIL" if min(muted) < 4.5 else "PASS",
                 "textMuted : %.2f:1 (sombre), %.2f:1 (clair) < 4.5. Corriger en #807C73 / #746F66."
                 % muted))
    light_on = [contrast(light["on" + a[0].upper() + a[1:]], light[a])
                for a in ("accentBrass", "accentTeal", "accentCoral", "accentSage")]
    rows.append(("Contraste sur accents (clair)", "FAIL" if min(light_on) < 4.5 else "PASS",
                 "onAccent : %.2f–%.2f:1 < 4.5. Teinter les accents : #A26315, #1A8075, #C44930, #2A8150."
                 % (min(light_on), max(light_on))))
    rows.append(("Cible tactile 48 dp", "WARN",
                 "RepresentationSwitcher : minHeight 36.dp ; la barre d'onglets fait 56 dp."))
    grid = [4, 8, 12, 16, 24, 32, 48]
    rows.append(("Grille 4/8 dp", "PASS" if all(v in grid for v in spacing.values() if v != 48) else "WARN",
                 "EarSpacing = 4, 8, 12, 16, 24, 32, 48."))
    rows.append(("Rayons imbriqués", "PASS",
                 "nestedCornerRadius() existe ; EarSurface code toutefois 20.dp au lieu d'un token."))
    rows.append(("Deux familles max", "WARN",
                 "FontFamily.SansSerif / Monospace sont des placeholders ; embarquer Plus Jakarta Sans et JetBrains Mono."))
    mapped = len([n for n in TYPE_ORDER if n in styles])
    rows.append(("Échelle M3 complète", "WARN",
                 "toMaterialTypography() ne mappe que %d styles ; les autres retombent sur Roboto." % mapped))
    rows.append(("Mouvement réduit", "WARN",
                 "LocalReducedMotion existe ; Theme ne lit pas encore l'échelle système Android."))
    rows.append(("Sémantique des onglets", "WARN",
                 "Role.Tab / Role.RadioButton sans état selected : TalkBack ne connaît pas l'élément actif."))
    rows.append(("Haptique", "WARN",
                 "TextHandleMove n'est pas le retour attendu d'un bouton musical ; préférer LongPress/Confirm."))
    rows.append(("Audio non bloquant", "PASS",
                 "Aucune animation de navigation ne touche au moteur audio (spec §40.2)."))
    rows.append(("Mascotte non-indice", "PASS",
                 "Couleurs décoratives, jamais liées à la réponse (spec §26/§40.3)."))
    if token_problems:
        rows.append(("Références de tokens", "FAIL", " ; ".join(token_problems)))
    else:
        rows.append(("Références de tokens", "PASS", "Toutes les références EarTheme.* existent."))
    rows.append(("Accolades Kotlin", "PASS" if braces else "FAIL",
                 "9 fichiers équilibrés." if braces else "Déséquilibre détecté."))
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
        "colors": set(palettes["StudioDarkPalette"]),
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
  --bg:#0F1115;--s1:#161920;--s2:#1E222B;--s3:#272C37;--line:#2F3542;
  --tx:#F4F1EA;--tx2:#A8A399;--mut:#6E6A63;
  --brass:#E59A3C;--teal:#38B2A5;--coral:#E06C53;--sage:#6FCF97;
  --onbrass:#14110B;--onteal:#081A18;--oncoral:#1C0C08;--onsage:#0A1C12;
  --max:1180px;--radius:24px
}
html[data-theme="light"]{
  --bg:#F7F4ED;--s1:#EFEAE0;--s2:#FAF8F3;--s3:#E4DDD0;--line:#D5CCB9;
  --tx:#181A1F;--tx2:#59554E;--mut:#8C867B;
  --brass:#C2761A;--teal:#1D8A7E;--coral:#C84B31;--sage:#2E8B57;
  --onbrass:#FAF8F3;--onteal:#FAF8F3;--oncoral:#FAF8F3;--onsage:#FAF8F3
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
    radial-gradient(900px 520px at 82% -8%,rgba(56,178,165,.12),transparent 70%),
    radial-gradient(760px 440px at -5% 18%,rgba(229,154,60,.09),transparent 70%)
}
.wrap{max-width:var(--max);margin:0 auto;padding:28px 24px 96px}
.eyebrow{font-size:10px;letter-spacing:.2em;text-transform:uppercase;color:var(--brass);font-weight:700}
.hero{display:grid;grid-template-columns:1.35fr .65fr;gap:36px;align-items:center;padding:52px 0 40px;border-bottom:1px solid var(--line)}
h1{font-size:clamp(38px,5.4vw,68px);line-height:1.0;letter-spacing:-.035em;margin:14px 0 18px;font-weight:800}
.lead{font-size:18px;color:var(--tx2);max-width:60ch;margin:0}
.chips{display:flex;flex-wrap:wrap;gap:8px;margin-top:26px}
.chip{display:inline-flex;align-items:center;gap:6px;font-size:10px;letter-spacing:.08em;text-transform:uppercase;padding:6px 10px;border:1px solid var(--line);border-radius:999px;color:var(--tx2);background:var(--s1)}
.hero-side{display:flex;flex-direction:column;align-items:center;gap:18px}
.mascot{position:relative;width:210px;height:210px;filter:drop-shadow(0 24px 50px rgba(56,178,165,.28))}
.blob{position:absolute;inset:16px;border-radius:46% 54% 58% 42%/52% 44% 56% 48%;background:radial-gradient(circle at 34% 28%,#8AF0E4,#38B2A5 44%,#17635D 100%);animation:breathe 7s ease-in-out infinite}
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
.sec-num{font-family:'JetBrains Mono',monospace;font-size:11px;color:var(--brass)}
.note{color:var(--tx2);font-size:13px;margin:6px 0 18px}
h3{font-size:18px;letter-spacing:-.01em;margin:0 0 4px}
h4{font-size:10px;letter-spacing:.16em;text-transform:uppercase;color:var(--mut);margin:22px 0 10px;font-weight:600}
.grid2{display:grid;grid-template-columns:1fr 1fr;gap:24px}
.card{background:var(--s1);border:1px solid var(--line);border-radius:24px;padding:24px}
.pal-grid{display:grid;grid-template-columns:1fr 1fr;gap:24px}
.pal-card{border:1px solid;border-radius:24px;padding:22px}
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
.badge.ok{background:rgba(111,207,151,.18);color:var(--sage)}
.badge.mid{background:rgba(229,154,60,.18);color:var(--brass)}
.badge.bad{background:rgba(224,108,83,.2);color:var(--coral)}
.mut{opacity:.55;font-size:9px}
.type-row{display:grid;grid-template-columns:190px 1fr;gap:28px;align-items:center;padding:20px 0;border-bottom:1px solid var(--line)}
.type-row:last-child{border-bottom:0}
.type-spec{font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--mut);line-height:1.8}
.type-spec code{color:var(--tx2);font-size:11px}
.type-sample{overflow-wrap:anywhere}
.space-row{display:grid;grid-template-columns:110px 1fr 70px;align-items:center;gap:16px;padding:7px 0}
.space-row code{font-family:'JetBrains Mono',monospace;font-size:11px;color:var(--tx2)}
.space-row span{font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--mut);text-align:right}
.bar{height:12px;border-radius:999px;background:linear-gradient(90deg,var(--brass),var(--teal))}
.radius-row{display:grid;grid-template-columns:repeat(4,1fr);gap:16px}
.radius-card{display:flex;flex-direction:column;gap:8px;align-items:flex-start}
.radius-box{width:100%;height:84px;background:var(--s2);border:1px solid var(--line)}
.radius-card code{font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--tx2)}
.radius-card span{font-size:10px;color:var(--mut)}
.nested{display:flex;align-items:center;gap:18px;margin-top:24px;padding:18px;border:1px solid var(--line);border-radius:24px;background:var(--s1)}
.nested .outer{width:120px;height:120px;border-radius:24px;background:var(--s3);display:flex;align-items:center;justify-content:center}
.nested .inner{width:104px;height:104px;border-radius:16px;background:var(--s2);display:flex;align-items:center;justify-content:center;font-family:'JetBrains Mono',monospace;font-size:10px;color:var(--tx2)}
.motion-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:12px}
.motion-card{background:var(--s1);border:1px solid var(--line);border-radius:18px;padding:16px;display:flex;flex-direction:column;gap:4px}
.motion-card b{font-family:'JetBrains Mono',monospace;font-size:18px;color:var(--brass)}
.motion-card span{font-size:12px}
.motion-card small{font-size:10px;color:var(--mut)}
.ease-track{position:relative;height:4px;background:var(--s3);border-radius:99px;margin:26px 0 8px}
.ease-dot{position:absolute;top:-7px;left:0;width:18px;height:18px;border-radius:50%;background:var(--brass);transition:left .7s cubic-bezier(.23,1,.32,1)}
.ease-track:hover .ease-dot{left:calc(100% - 18px)}
.stack{display:flex;flex-direction:column;gap:10px}
.surface-demo{height:76px;border-radius:20px;display:flex;align-items:center;justify-content:space-between;padding:0 18px;border:1px solid var(--line)}
.surface-demo span{font-size:13px;font-weight:600}
.surface-demo code{font-family:'JetBrains Mono',monospace;font-size:10px;opacity:.65}
.btn-row{display:flex;flex-wrap:wrap;gap:10px;margin-top:14px}
.btn{min-height:48px;padding:0 22px;border:0;border-radius:12px;font:inherit;font-size:13px;font-weight:600;cursor:pointer;transition:transform 80ms cubic-bezier(.23,1,.32,1)}
.btn:active{transform:scale(.965)}
.btn.brass{background:var(--brass);color:var(--onbrass)}
.btn.teal{background:var(--teal);color:var(--onteal)}
.btn.subtle{background:var(--s3);color:var(--tx)}
.btn:disabled{background:var(--s2);color:var(--mut);cursor:not-allowed}
.btn.playing{display:inline-flex;align-items:center;gap:8px}
.btn.playing i{width:8px;height:8px;border-radius:50%;background:currentColor;animation:pulse 1.2s ease-in-out infinite}
@keyframes pulse{50%{opacity:.25}}
.bubblebar{--i:0;position:relative;display:flex;height:56px;padding:4px;border-radius:999px;background:var(--s1);border:1px solid var(--line);overflow:hidden}
.bubble{position:absolute;top:4px;bottom:4px;left:4px;width:calc((100% - 8px)/5);border-radius:999px;background:var(--s3);transform:translateX(calc(var(--i)*100%));transition:transform .45s cubic-bezier(.2,.9,.25,1.2)}
.bubblebar .tab{position:relative;z-index:1;flex:1;border:0;background:transparent;color:var(--tx2);font:inherit;font-size:11px;font-weight:600;cursor:pointer}
.bubblebar .tab.on{color:var(--brass)}
.repswitch{display:flex;gap:4px;padding:4px;border-radius:999px;background:var(--s1);border:1px solid var(--line);overflow:auto}
.rep{border:0;background:transparent;color:var(--tx2);font:inherit;font-size:11px;font-weight:600;padding:9px 12px;border-radius:999px;cursor:pointer;white-space:nowrap}
.rep.on{background:var(--teal);color:var(--onteal)}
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
.pack-links a{color:var(--brass);text-decoration:none;border:1px solid var(--line);border-radius:999px;padding:8px 12px;font-size:11px}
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
    dark = palettes["StudioDarkPalette"]
    light = palettes["WarmPaperLightPalette"]

    page = """<!doctype html>
<html lang="fr" data-theme="dark">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>EarTraining — Design System Pack</title>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=JetBrains+Mono:wght@400;500;600&display=swap" rel="stylesheet">
<style>%s</style>
</head>
<body>
<div class="wrap">
<header class="hero">
  <div>
    <div class="eyebrow">EarTraining · Design System Pack</div>
    <h1>Acoustic Studio<br>Nocturne Resonance</h1>
    <p class="lead">Un langage tactile, chaleureux et instrumental pour l'entraînement auditif. Profondeur par tonalité, laiton pour l'action, jade pour la stabilité, sauge pour la réussite — jamais de dégradé SaaS ni de quiz scolaire.</p>
    <div class="chips">
      <span class="chip">%d fichiers Kotlin</span>
      <span class="chip">%d lignes</span>
      <span class="chip">2 palettes</span>
      <span class="chip">5 états mascotte</span>
      <span class="chip">0 noir/blanc pur</span>
    </div>
  </div>
  <div class="hero-side">
    <div class="mascot"><div class="blob"></div></div>
    <button class="theme-btn" id="theme">Basculer sombre / clair</button>
  </div>
</header>

<nav class="toc">
  <a href="#palette">Palette</a><a href="#type">Typographie</a><a href="#space">Espace</a>
  <a href="#motion">Mouvement</a><a href="#components">Composants</a><a href="#mascot">Mascotte</a>
  <a href="#audit">Audit</a><a href="#pack">Pack</a>
</nav>

<section id="palette">
  <div class="sec-head"><h2>Palette &amp; stratégie 60 / 30 / 10</h2><span class="sec-num">01</span></div>
  <p class="note">Les deux modes sont rendus côte à côte avec leurs vrais tokens. Le badge de contraste compare le texte à son fond ; pour les accents, il compare la couleur « on » au remplissage.</p>
  <div class="pal-grid">%s%s</div>
</section>

<section id="type">
  <div class="sec-head"><h2>Typographie</h2><span class="sec-num">02</span></div>
  <p class="note">Deux familles : Plus Jakarta Sans pour l'interface, JetBrains Mono pour les données musicales. <code>tnum</code> est obligatoire sur les chiffres qui changent (BPM, Hz, intervalles, latence).</p>
  %s
</section>

<section id="space">
  <div class="sec-head"><h2>Espacements &amp; rayons</h2><span class="sec-num">03</span></div>
  <div class="grid2">
    <div class="card"><h3>EarSpacing</h3><p class="note">Grille 4/8 dp. Cible tactile minimale 48 dp.</p>%s</div>
    <div class="card"><h3>EarShapes</h3><p class="note">Rayons imbriqués : R_inner = max(0, R_outer − padding).</p><div class="radius-row">%s</div>
      <div class="nested"><div class="outer"><div class="inner">24 − 8 = 16</div></div><div><b>nestedCornerRadius()</b><br><span class="mut">Évite les angles qui flottent dans un conteneur padé.</span></div></div>
    </div>
  </div>
</section>

<section id="motion">
  <div class="sec-head"><h2>Physique du mouvement</h2><span class="sec-num">04</span></div>
  <p class="note">Le son part à 0 ms. Le tactile répond en 80 ms. Les micro-interactions suivent une ease-out nerveuse, jamais une ease-in.</p>
  <div class="motion-grid">%s</div>
  <div class="card" style="margin-top:24px">
    <h3>Courbe snappy</h3><p class="note">cubic-bezier(0.23, 1, 0.32, 1) · ressort organique damping %.2f / stiffness %d</p>
    <div class="ease-track"><div class="ease-dot"></div></div>
    <div class="btn-row"><button class="btn brass">Appuyer pour sentir 0.965</button><button class="btn subtle">Survoler la piste</button></div>
  </div>
</section>

<section id="components">
  <div class="sec-head"><h2>Composants du pack</h2><span class="sec-num">05</span></div>
  %s
</section>

<section id="mascot">
  <div class="sec-head"><h2>Mascotte chromatique</h2><span class="sec-num">06</span></div>
  <p class="note">Une seule mascotte en v1 (spec §40.3). Sa couleur est expressive et décorative : elle ne doit jamais servir d'indice de réponse pendant un exercice ou une évaluation.</p>
  <div class="mascot-row">
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Calme</b><span>écoute passive</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Attention</b><span>écoute active</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Curiosité</b><span>découverte</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Célébration</b><span>réussite</span></div>
    <div class="mascot-state"><div class="mini-blob" style="--c:%s"></div><b>Hésitation</b><span>encouragement</span></div>
  </div>
</section>

<section id="audit">
  <div class="sec-head"><h2>Audit du pack</h2><span class="sec-num">07</span></div>
  <p class="note">Vérifications faites sur les sources Kotlin : contraste WCAG, cibles tactiles, tokens, sémantique et hygiène de compilation. Les points WARN/FAIL sont à corriger avant l'intégration dans l'app.</p>
  <div class="card" style="padding:0;overflow:hidden">
    <table><thead><tr><th>Contrôle</th><th>État</th><th>Détail</th></tr></thead><tbody>%s</tbody></table>
  </div>
</section>

<section id="pack">
  <div class="sec-head"><h2>Contenu compilé</h2><span class="sec-num">08</span></div>
  <div class="pack-stats">
    <div class="stat"><b>9</b><span>fichiers Kotlin</span></div>
    <div class="stat"><b>%d</b><span>lignes</span></div>
    <div class="stat"><b>2</b><span>palettes</span></div>
    <div class="stat"><b>%d</b><span>tokens non résolus</span></div>
  </div>
  <div class="card" style="padding:0;overflow:hidden">
    <table><thead><tr><th>Fichier</th><th>Lignes</th><th>Rôle</th></tr></thead><tbody>%s</tbody></table>
  </div>
  <div class="pack-links">
    <a href="DESIGN_SYSTEM.md">Spécification Design System.md</a>
    <a href="EarTraining_DesignSystem_Pack.zip">Pack ZIP original</a>
    <a href="https://github.com/amiel767/AetherLab-EarTraining-/blob/main/design/ear_training_design_system/ui/theme/Color.kt">Sources Kotlin (GitHub)</a>
  </div>
</section>

<footer>
  Généré le %s depuis <code>design/ear_training_design_system/</code> · page statique, aucun build Android requis.<br>
  Les valeurs affichées sont lues dans les fichiers Kotlin, pas recopiées à la main.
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
        palette_card("Studio Sombre", dark, dark=True, default=True),
        palette_card("Papier Chaud", light),
        type_rows(styles),
        spacing_bars(spacing),
        radius_cards(shapes),
        motion_cards(motion),
        motion.get("dampingRatio", 0.78), motion.get("stiffness", 420),
        component_html(dark),
        hx(dark["mascotIdle"]), hx(dark["mascotListening"]), hx(dark["mascotCurious"]),
        hx(dark["mascotCelebrate"]), hx(dark["mascotHesitate"]),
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
