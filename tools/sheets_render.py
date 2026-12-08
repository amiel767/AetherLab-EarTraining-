#!/usr/bin/env python3
"""Boucle de controle visuel des maquettes Sheets (JSX -> capture -> critique).

Le probleme resolu : un JSX qui compile n'est pas un JSX valide. Il faut pouvoir
RENDRE, OBSERVER, COMPARER et CRITIQUER avant de valider. Ce depot n'avait pas de
navigateur pilotable avec capture ; ce script l'apporte.

Chromium headless (present dans le sandbox) execute le JSX dans le conteneur
Android paysage **891 x 411** et produit :

  * une capture PNG exacte (`shot`) — le rendu reel, pas une approximation ;
  * une mesure geometrique objective (`measure`) : debordements du canvas et du
    parent, cibles tactiles trop petites, ombres/contours/typos, alignements
    presque rates. C'est ce qui permet de dire « ombre incoherente » sans
    regarder a l'oeil ;
  * une comparaison cote a cote + difference (`compare`), contre une reference
    ou la version precedente ;
  * une galerie d'evolution versionnee (`gallery`) pour ne pas perdre les bonnes
    decisions de design entre deux passes.

Commandes
---------
  shot SRC [options]      rend le JSX, mesure, compare a la version precedente,
                          enregistre la version dans la galerie.
  measure SRC [options]   mesure seule (JSON sur disque + rapport borne).
  compare A B [--out]     cote a cote + difference de deux PNG.
  gallery                 ecrit la page d'evolution (WebP + index.html).
  push                    pousse les captures sur la branche dediee `Images`.
  doctor                  verifie l'environnement (chromium, vendor React/Babel).

Images (branche dediee)
-----------------------
Les captures ne vont JAMAIS sur `main` : elles vivent sur la branche **Images**.
`push` monte un worktree isole, y copie `tools/sheets_shots/` et pousse la
branche sans quitter la branche de travail. `tools/sheets_shots/` est ignore par
git sur main (seul le code de l'outil y est suivi).
Le worktree doit rester **hors de `/workspace/dl/pub`** (servi en HTTP) : un
worktree est un checkout complet, il porte `AGENTS/telegram.env`. `push` refuse
tout chemin sous `/workspace/dl/pub`.

Interactions (pilotage du navigateur)
-------------------------------------
  --click SEL     clique (SEL = selecteur CSS, ou `text:Valider` pour le texte)
  --hover SEL     force l'etat :hover (regles CSS clonees en classe __hover)
  --active SEL    force l'etat :active
  --focus SEL     force l'etat :focus
  --open-editor   ouvre l'editeur SheetsHomePreview au chargement
  --wait MS       attente avant interaction (defaut 2500)
  --settle MS     attente apres chaque interaction (defaut 600)

Conteneur
---------
  --w 891 --h 411 --scale 2   canvas exact (Android paysage), capture x2
  --fill SEL                  force l'element a remplir le canvas (ex.
                              .sheets-landscape-device, qui sinon est centre)
  --css FILE                  CSS additionnel
  --animate                   ne pas figer les transitions (defaut : figees,
                              pour des captures deterministes)
  --no-anim                   supprime aussi les animations

Economie : la sortie terminal est bornee (rapport court) ; le JSON complet va
sur disque. Les PNG vivent sous `tools/sheets_shots/` (suivi par git) ; la
galerie publiee sous `/workspace/dl/pub/sheets-gallery/`.
"""
from __future__ import annotations

import argparse
import datetime as _dt
import glob
import json
import os
import re
import shutil
import subprocess
import sys
import time
import urllib.request

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sheets_live  # noqa: E402  (build() reutilise pour assembler la page)

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.path.dirname(HERE)
SHOTS_DIR = os.path.join(HERE, "sheets_shots")
PUB_GALLERY = "/workspace/dl/pub/sheets-gallery"

CHROMIUM_CANDIDATES = ("chromium", "chromium-browser", "google-chrome",
                       "google-chrome-stable", "chrome")


def chromium() -> str:
    for name in CHROMIUM_CANDIDATES:
        p = shutil.which(name)
        if p:
            return p
    raise SystemExit("chromium introuvable : installer chromium (apt install chromium)")


# --------------------------------------------------------------------------- #
# Page : JSX assemble + conteneur force + pilote de mesure
# --------------------------------------------------------------------------- #

def canvas_css(w: int, h: int, fill: str | None, freeze: bool, no_anim: bool) -> str:
    parts = [
        f"html,body,#root{{margin:0!important;padding:0!important;"
        f"width:{w}px!important;height:{h}px!important;overflow:hidden!important;"
        f"background:#0b111a}}",
        # Le JSX PaperDock centre son device dans une scene : on neutralise la scene
        # pour que le device occupe exactement le canvas.
        f".sheets-lab-stage{{width:{w}px!important;height:{h}px!important;"
        f"min-height:0!important;padding:0!important;display:block!important;"
        f"place-items:stretch!important;background:transparent!important}}",
    ]
    if fill:
        parts.append(
            f"{fill}{{position:fixed!important;inset:0!important;"
            f"width:{w}px!important;height:{h}px!important;max-width:none!important;"
            f"min-height:0!important;aspect-ratio:auto!important;"
            f"transform:none!important;transform-origin:top left!important;"
            f"border-radius:0!important;box-shadow:none!important;margin:0!important;"
            f"z-index:1!important}}"
        )
    if freeze:
        parts.append("*,*::before,*::after{transition-duration:1ms!important;"
                     "transition-delay:0ms!important}")
    if no_anim:
        parts.append("*,*::before,*::after{animation:none!important}")
    return "\n".join(parts)


DRIVER_JS = r"""
(function () {
  var CFG = /*CFG*/;
  function sleep(ms) { return new Promise(function (r) { setTimeout(r, ms); }); }
  function pick(s) {
    if (!s) return null;
    if (s.indexOf("text:") === 0) {
      var t = s.slice(5).trim().toLowerCase();
      var cand = document.querySelectorAll("button,a,[role=button],div,span,label");
      for (var i = 0; i < cand.length; i++) {
        if ((cand[i].textContent || "").trim().toLowerCase() === t) return cand[i];
      }
      return null;
    }
    return document.querySelector(s);
  }
  // Evenements pointeur reels : beaucoup de maquettes (dock, faders, claviers)
  // reagissent a pointerdown/up, pas a click(). On rejoue la sequence complete.
  function pev(e, type, x, y) {
    var r = e.getBoundingClientRect();
    var cx = (x === undefined) ? r.left + r.width / 2 : x;
    var cy = (y === undefined) ? r.top + r.height / 2 : y;
    var opts = { bubbles: true, cancelable: true, composed: true, pointerId: 1,
                 pointerType: "mouse", isPrimary: true, button: 0, buttons: 1,
                 clientX: cx, clientY: cy };
    try { e.dispatchEvent(new PointerEvent(type, opts)); }
    catch (err) { e.dispatchEvent(new MouseEvent(type.replace("pointer", "mouse"), opts)); }
  }
  function tap(e) {
    pev(e, "pointerdown");
    if (e.setPointerCapture) { try { e.setPointerCapture(1); } catch (err) {} }
    pev(e, "pointerup");
    pev(e, "click");
  }
  function drag(e, dx, dy) {
    var r = e.getBoundingClientRect();
    var x0 = r.left + r.width / 2, y0 = r.top + r.height / 2;
    pev(e, "pointerdown", x0, y0);
    if (e.setPointerCapture) { try { e.setPointerCapture(1); } catch (err) {} }
    var steps = 6;
    for (var i = 1; i <= steps; i++) {
      pev(e, "pointermove", x0 + dx * i / steps, y0 + dy * i / steps);
    }
    pev(e, "pointerup", x0 + dx, y0 + dy);
  }
  // Clone :hover/:active/:focus en classes .__hover/.__active/.__focus pour
  // forcer un etat tactile sans souris. On recopie la regle dans une feuille
  // SEPAREE (appendChild) : insertRule dans la feuille inline de React serait
  // perdu des que le composant se re-rend (React reecrit le textContent du style).
  function mirrorPseudo() {
    var map = { ":hover": "__hover", ":active": "__active",
                ":focus-visible": "__focus", ":focus": "__focus" };
    var css = [];
    function visit(rules) {
      for (var i = 0; i < rules.length; i++) {
        var r = rules[i];
        if (r.selectorText && r.style && r.style.cssText) {
          var sel = r.selectorText, changed = false;
          for (var ps in map) {
            if (sel.indexOf(ps) !== -1) { sel = sel.split(ps).join("." + map[ps]); changed = true; }
          }
          if (changed) css.push(sel + "{" + r.style.cssText + "}");
        } else if (r.cssRules) {
          visit(r.cssRules);  // @media imbrique
        }
      }
    }
    var sheets = document.styleSheets;
    for (var i = 0; i < sheets.length; i++) {
      var rules = null;
      try { rules = sheets[i].cssRules; } catch (e) { continue; }
      if (rules) visit(rules);
    }
    if (css.length) {
      var s = document.createElement("style");
      s.id = "__pseudo";
      s.textContent = css.join("\n");
      document.head.appendChild(s);
    }
  }

  window.__sheets_measure = function () {
    var W = CFG.cw, H = CFG.ch;
    var out = { canvas: { w: W, h: H }, nodes: [], overflow: [], outsideParent: [],
                smallTargets: [], shadows: {}, borders: {}, fonts: {} };
    var all = document.querySelectorAll("body *"), n = 0;
    function path(e) {
      if (!e || !e.tagName) return "";
      var s = e.tagName.toLowerCase();
      if (e.id) s += "#" + e.id;
      if (e.className && typeof e.className === "string") {
        var c = e.className.trim().split(/\s+/).slice(0, 3).filter(Boolean);
        if (c.length) s += "." + c.join(".");
      }
      return s;
    }
    for (var i = 0; i < all.length; i++) {
      var e = all[i], tag = e.tagName.toLowerCase();
      if (tag === "script" || tag === "style" || tag === "link" || tag === "meta") continue;
      var r = e.getBoundingClientRect();
      if (r.width < 3 || r.height < 3) continue;
      if (n >= 3000) break;
      n++;
      var cs = getComputedStyle(e);
      var rec = {
        p: path(e), pe: path(e.parentElement),
        x: Math.round(r.x), y: Math.round(r.y),
        w: Math.round(r.width), h: Math.round(r.height),
        z: cs.zIndex, pos: cs.position, ov: cs.overflow,
        sh: cs.boxShadow, rad: cs.borderRadius,
        bd: cs.borderTopWidth + " " + cs.borderTopStyle + " " + cs.borderTopColor,
        ol: cs.outlineWidth + " " + cs.outlineStyle + " " + cs.outlineColor,
        bg: cs.backgroundImage !== "none" ? "grad/" + cs.backgroundColor : cs.backgroundColor,
        fz: cs.fontSize, ff: (cs.fontFamily || "").split(",")[0].replace(/["']/g, ""),
        txt: e.childElementCount === 0 ? (e.textContent || "").trim().slice(0, 40) : ""
      };
      out.nodes.push(rec);
      if (rec.sh && rec.sh !== "none") out.shadows[rec.sh] = (out.shadows[rec.sh] || 0) + 1;
      if (parseFloat(cs.borderTopWidth) > 0 || parseFloat(cs.borderLeftWidth) > 0) {
        out.borders[rec.bd] = (out.borders[rec.bd] || 0) + 1;
      }
      out.fonts[rec.fz + " " + rec.ff] = (out.fonts[rec.fz + " " + rec.ff] || 0) + 1;
      if (r.left < -0.5 || r.top < -0.5 || r.right > W + 0.5 || r.bottom > H + 0.5) {
        out.overflow.push({ p: rec.p, x: rec.x, y: rec.y, w: rec.w, h: rec.h,
                            right: Math.round(r.right), bottom: Math.round(r.bottom) });
      }
      var pe = e.parentElement;
      if (pe && cs.position !== "fixed") {
        var pr = pe.getBoundingClientRect();
        var dx = Math.max(0, Math.round(pr.left - r.left), Math.round(r.right - pr.right));
        var dy = Math.max(0, Math.round(pr.top - r.top), Math.round(r.bottom - pr.bottom));
        if ((dx > 1 || dy > 1) && cs.position !== "absolute") {
          out.outsideParent.push({ p: rec.p, dx: dx, dy: dy, parent: rec.pe });
        }
      }
      var clickable = (tag === "button" || tag === "a" ||
                       e.getAttribute("role") === "button" || cs.cursor === "pointer");
      if (clickable && (r.width < 44 || r.height < 44)) {
        out.smallTargets.push({ p: rec.p, w: Math.round(r.width), h: Math.round(r.height), txt: rec.txt });
      }
    }
    function top(map, k) {
      return Object.keys(map).map(function (v) { return { v: v, c: map[v] }; })
        .sort(function (a, b) { return b.c - a.c; }).slice(0, k);
    }
    out.shadowList = top(out.shadows, 40);
    out.borderList = top(out.borders, 30);
    out.fontList = top(out.fonts, 30);
    out.counts = { nodes: out.nodes.length, overflow: out.overflow.length,
                   outsideParent: out.outsideParent.length,
                   smallTargets: out.smallTargets.length,
                   shadows: Object.keys(out.shadows).length,
                   borders: Object.keys(out.borders).length,
                   fonts: Object.keys(out.fonts).length };
    return out;
  };

  (async function () {
    await sleep(CFG.wait);
    mirrorPseudo();
    var clicks = CFG.clicks || [];
    for (var i = 0; i < clicks.length; i++) {
      var spec = clicks[i];
      var e = pick(spec.sel);
      if (e) {
        if (spec.drag) { drag(e, spec.drag[0], spec.drag[1]); }
        else { if (spec.hover) e.classList.add("__hover"); tap(e); }
      }
      await sleep(spec.after || CFG.settle);
    }
    if (CFG.hover) { var h = pick(CFG.hover); if (h) h.classList.add("__hover"); }
    if (CFG.active) { var a = pick(CFG.active); if (a) a.classList.add("__active"); }
    if (CFG.focus) { var f = pick(CFG.focus); if (f) { try { f.focus(); } catch (e) {} f.classList.add("__focus"); } }
    if (CFG.hover || CFG.active || CFG.focus) await sleep(CFG.settle);
    try {
      var data = window.__sheets_measure();
      var pre = document.createElement("pre");
      pre.id = "__sheets_measure";
      pre.textContent = JSON.stringify(data);
      pre.style.display = "none";
      document.body.appendChild(pre);
    } catch (err) {}
    document.documentElement.setAttribute("data-sheets-ready", "1");
  })();
})();
"""


VENDOR_DIR = "/workspace/dl/pub/vendor"

# Epingles volontairement : Babel 8 emet des `import` que le `<script>` classique
# refuse (voir AGENTS.md). Ne pas suivre la derniere version.
VENDOR_URLS = {
    "react.js": "https://unpkg.com/react@18/umd/react.production.min.js",
    "react-dom.js": "https://unpkg.com/react-dom@18/umd/react-dom.production.min.js",
    "babel.js": "https://unpkg.com/@babel/standalone@7.26.4/babel.min.js",
}


def ensure_vendor() -> None:
    """Recupere les UMD manquants (~3 Mo) au premier rendu seulement.

    Le hook de session les telechargeait a chaque ouverture de conversation ;
    babel.js pese 2,98 Mo pour un besoin qui n'existe que si l'on rend un JSX.
    """
    missing = [n for n in VENDOR_URLS
               if not (os.path.isfile(os.path.join(VENDOR_DIR, n))
                       and os.path.getsize(os.path.join(VENDOR_DIR, n)) > 0)]
    if not missing:
        return
    os.makedirs(VENDOR_DIR, exist_ok=True)
    print(f"[vendor] telechargement {', '.join(missing)} -> {VENDOR_DIR}")
    for name in missing:
        dst = os.path.join(VENDOR_DIR, name)
        try:
            urllib.request.urlretrieve(VENDOR_URLS[name], dst)
        except OSError as exc:
            raise SystemExit(f"[vendor] echec {name} : {exc}")
        if os.path.getsize(dst) == 0:
            os.remove(dst)
            raise SystemExit(f"[vendor] {name} vide apres telechargement (reseau ?)")


# Noms fournis par le preamble de sheets_live : les redeclarer en `var` dans le
# meme scope est une SyntaxError (const puis var).
_PREAMBLE_NAMES = {"useState", "useEffect", "useMemo", "useRef", "useCallback",
                   "useReducer", "useLayoutEffect", "useContext", "Fragment",
                   "createElement", "createPortal"}


def strip_imports(src: str) -> tuple[str, list[str]]:
    """Retire les `import` du JSX et retourne le CSS voisin a inliner.

    Babel refuse tout `import` dans un `<script>` classique : laisser la ligne
    `import { useState } from "react";` donne « Cannot use import statement
    outside a module » et React ne monte jamais. Les noms importes de React sont
    re-declares en `var` pour couvrir ceux que le preamble omet (createContext).
    """
    jsx = open(src, encoding="utf-8").read()
    src_dir = os.path.dirname(os.path.abspath(src))
    parts = []
    for rel in re.findall(r'^\s*import\s+["\'](.+?\.css)["\']\s*;', jsx, flags=re.M):
        path = os.path.join(src_dir, rel)
        if os.path.isfile(path):
            parts.append(open(path, encoding="utf-8").read())
        else:
            print(f"[page] avertissement : CSS introuvable {path}")
    names: list[str] = []

    def _take(m: re.Match) -> str:
        names.extend(n.strip() for n in m.group(1).split(",") if n.strip())
        return ""

    jsx = re.sub(r'^\s*import\s*\{([^}]*)\}\s*from\s*["\']react["\']\s*;?\s*$',
                 _take, jsx, flags=re.M)
    jsx = re.sub(r'^\s*import\s+.*?;?\s*$', '', jsx, flags=re.M)
    extra = [n for n in dict.fromkeys(names) if n not in _PREAMBLE_NAMES]
    if extra:
        jsx = "var {%s} = React;\n" % ", ".join(extra) + jsx
    return jsx, parts


def assert_rendered(meas: dict | None, src: str) -> dict:
    """Echoue BRUYAMMENT sur un rendu vide.

    Une page qui n'a pas monte produisait un rapport vert (« 0 debordement ») :
    c'est le pire des resultats, il se lit comme une validation.
    """
    if not meas:
        raise SystemExit(f"mesure vide pour {src} : la maquette n'a pas monte.\n"
                         f"  verifier vendor/ (react, react-dom, @babel/standalone@7)")
    nodes = (meas.get("counts") or {}).get("nodes") or 0
    if nodes <= 3:
        raise SystemExit(
            f"rendu quasi vide ({nodes} noeuds) pour {src} : la maquette n'a pas monte.\n"
            f"  causes usuelles : import non transpile, Babel 8 (emets des imports ESM),\n"
            f"  vendor absent de {VENDOR_DIR}")
    return meas


def build_page(src: str, *, w: int, h: int, fill: str | None, extra_css: str,
               open_editor: bool, cfg: dict, freeze: bool, no_anim: bool,
               title: str = "Sheets — rendu") -> str:
    jsx, css_parts = strip_imports(src)
    ensure_vendor()
    html = sheets_live.build(jsx, title, auto_open=open_editor, css="\n".join(css_parts))
    # La page est ecrite sous tools/sheets_shots/ : `vendor/react.js` (relatif) ne
    # resout plus. On pointe les UMD en absolu, sinon React ne monte pas et la page
    # ne montre que l'ecran de chargement.
    for lib in ("react.js", "react-dom.js", "babel.js"):
        html = html.replace(f'src="vendor/{lib}"', f'src="file://{VENDOR_DIR}/{lib}"')
    css = canvas_css(w, h, fill, freeze, no_anim) + ("\n" + extra_css if extra_css else "")
    html = html.replace("</head>", f'<style id="__canvas">\n{css}\n</style></head>', 1)
    cfg = dict(cfg, cw=w, ch=h)
    drv = DRIVER_JS.replace("/*CFG*/", json.dumps(cfg))
    html = html.replace("</body>", f"<script>\n{drv}\n</script></body>", 1)
    return html


def budget_ms(wait: int, settle: int, n_clicks: int) -> int:
    return wait + settle * (n_clicks + 1) + 2000


def run_chromium(page_path: str, w: int, h: int, scale: int, budget: int,
                 png: str | None = None, dump_dom: bool = False) -> str:
    cmd = [chromium(), "--headless=new", "--no-sandbox", "--disable-gpu",
           "--hide-scrollbars", "--allow-file-access-from-files", f"--force-device-scale-factor={scale}",
           f"--window-size={w},{h}", f"--virtual-time-budget={budget}",
           "--run-all-compositor-stages-before-draw"]
    if png:
        cmd.append(f"--screenshot={png}")
    if dump_dom:
        cmd.append("--dump-dom")
    cmd.append("file://" + os.path.abspath(page_path))
    res = subprocess.run(cmd, capture_output=True, text=True, timeout=120)
    if res.returncode != 0 and not (png and os.path.exists(png)):
        sys.stderr.write(res.stderr[-800:] + "\n")
        raise SystemExit(f"chromium a echoue (code {res.returncode})")
    return res.stdout


def parse_measure(dom: str) -> dict | None:
    m = re.search(r'<pre id="__sheets_measure"[^>]*>(.*?)</pre>', dom, re.S)
    if not m:
        return None
    import html as _html
    try:
        return json.loads(_html.unescape(m.group(1)))
    except Exception:
        return None


# --------------------------------------------------------------------------- #
# Rapport de critique (borne)
# --------------------------------------------------------------------------- #

def critique(meas: dict, top: int = 8) -> list[str]:
    c = meas.get("counts", {})
    lines = [f"  canvas {meas['canvas']['w']}x{meas['canvas']['h']} | "
             f"noeuds {c.get('nodes')} | ombres distinctes {c.get('shadows')} | "
             f"contours {c.get('borders')} | typos {c.get('fonts')}"]
    ov = meas.get("overflow", [])
    lines.append(f"  DEBORDEMENTS canvas : {len(ov)}" + ("  <-- A CORRIGER" if ov else "  (aucun)"))
    for o in ov[:top]:
        lines.append(f"    - {o['p']}  x={o['x']} y={o['y']} w={o['w']} h={o['h']} "
                     f"-> right={o['right']} bottom={o['bottom']}")
    op = meas.get("outsideParent", [])
    lines.append(f"  DEBORDEMENTS hors parent : {len(op)}" + ("  <-- verifier" if op else "  (aucun)"))
    for o in op[:top]:
        lines.append(f"    - {o['p']} (dx={o['dx']} dy={o['dy']}) parent={o['parent']}")
    st = meas.get("smallTargets", [])
    lines.append(f"  CIBLES TACTILES < 44px : {len(st)}" + ("  <-- verifier" if st else "  (aucune)"))
    for s in st[:top]:
        lines.append(f"    - {s['p']} {s['w']}x{s['h']}  «{s['txt']}»")
    sh = meas.get("shadowList", [])
    if sh:
        lines.append(f"  OMBRES (top {min(6, len(sh))}/{c.get('shadows')}) :")
        for s in sh[:6]:
            lines.append(f"    x{s['c']:>3}  {s['v'][:90]}")
    bd = meas.get("borderList", [])
    if bd:
        lines.append(f"  CONTOURS (top {min(4, len(bd))}/{c.get('borders')}) :")
        for b in bd[:4]:
            lines.append(f"    x{b['c']:>3}  {b['v'][:80]}")
    # alignements presque rates : enfants de meme rangee, bords gauches differents de 1..4 px
    nodes = meas.get("nodes", [])
    by_parent: dict[str, list[dict]] = {}
    for nd in nodes:
        by_parent.setdefault(nd.get("pe", ""), []).append(nd)
    near = []
    for par, kids in by_parent.items():
        for i in range(len(kids)):
            for j in range(i + 1, len(kids)):
                a, b = kids[i], kids[j]
                if abs(a["y"] - b["y"]) <= 2 and 1 <= abs(a["x"] - b["x"]) <= 4:
                    near.append((a, b))
    near = near[:top]
    lines.append(f"  ALIGNEMENTS presque rates (1-4 px) : {len(near)}" + ("  <-- verifier" if near else "  (aucun)"))
    for a, b in near:
        lines.append(f"    - {a['p']} x={a['x']}  vs  {b['p']} x={b['x']}")
    return lines


# --------------------------------------------------------------------------- #
# Comparaison d'images
# --------------------------------------------------------------------------- #

def compare(a: str, b: str, out: str, amp: int = 4) -> dict:
    from PIL import Image, ImageChops, ImageDraw
    ia, ib = Image.open(a).convert("RGB"), Image.open(b).convert("RGB")
    if ia.size != ib.size:
        ib = ib.resize(ia.size)
    diff = ImageChops.difference(ia, ib)
    bbox = diff.getbbox()
    px = list(diff.getdata())
    n = len(px)
    changed = sum(1 for p in px if max(p) > 8)
    mean = sum(sum(p) for p in px) / (n * 3) if n else 0.0
    mx = max((max(p) for p in px), default=0)
    amp_img = diff.point(lambda v: min(255, v * amp))
    gap, pad = 12, 0
    W = ia.width * 2 + gap
    canvas = Image.new("RGB", (W, ia.height), (13, 15, 19))
    canvas.paste(ia, (0, 0))
    canvas.paste(ib, (ia.width + gap, 0))
    d = ImageDraw.Draw(canvas)
    d.line([(ia.width + gap // 2, 0), (ia.width + gap // 2, ia.height)], fill=(242, 184, 74), width=2)
    canvas.save(out)
    amp_out = os.path.splitext(out)[0] + ".diff.png"
    amp_img.save(amp_out)
    return {"size": ia.size, "changed_px": changed, "changed_pct": round(100.0 * changed / n, 3),
            "mean": round(mean, 3), "max": mx, "diff_bbox": bbox, "diff_png": amp_out}


# --------------------------------------------------------------------------- #
# Commandes
# --------------------------------------------------------------------------- #

def _common(p: argparse.ArgumentParser) -> None:
    p.add_argument("--w", type=int, default=891)
    p.add_argument("--h", type=int, default=411)
    p.add_argument("--scale", type=int, default=2)
    p.add_argument("--wait", type=int, default=2500)
    p.add_argument("--settle", type=int, default=600)
    p.add_argument("--fill", default=None, help="selecteur force a remplir le canvas")
    p.add_argument("--css", default=None, help="fichier CSS additionnel")
    p.add_argument("--open-editor", action="store_true")
    p.add_argument("--click", action="append", default=[], metavar="SEL")
    p.add_argument("--drag", action="append", default=[], metavar="SEL:DX,DY",
                   help="glisser un element (rejoue pointerdown/move/up)")
    p.add_argument("--hover", default=None)
    p.add_argument("--active", default=None)
    p.add_argument("--focus", default=None)
    p.add_argument("--animate", action="store_true", help="ne pas figer les transitions")
    p.add_argument("--no-anim", action="store_true", help="supprimer les animations")


def _cfg_from(args) -> dict:
    clicks = [{"sel": s} for s in args.click]
    for spec in args.drag:
        sel, _, coords = spec.partition(":")
        dx, _, dy = coords.partition(",")
        clicks.append({"sel": sel, "drag": [float(dx or 0), float(dy or 0)]})
    return {"wait": args.wait, "settle": args.settle, "clicks": clicks,
            "hover": args.hover, "active": args.active, "focus": args.focus}


def _extra_css(args) -> str:
    if args.css:
        return open(args.css, encoding="utf-8").read()
    return ""


def cmd_shot(args) -> None:
    os.makedirs(SHOTS_DIR, exist_ok=True)
    html = build_page(args.src, w=args.w, h=args.h, fill=args.fill,
                      extra_css=_extra_css(args), open_editor=args.open_editor,
                      cfg=_cfg_from(args), freeze=not args.animate, no_anim=args.no_anim)
    label = args.label or os.path.splitext(os.path.basename(args.src))[0]
    ts = _dt.datetime.now().strftime("%Y%m%d-%H%M%S")
    slug = re.sub(r"[^a-z0-9]+", "-", label.lower()).strip("-")
    base = f"{slug}__{ts}"
    page = os.path.join(SHOTS_DIR, base + ".html")
    png = args.out or os.path.join(SHOTS_DIR, base + ".png")
    open(page, "w", encoding="utf-8").write(html)
    bud = budget_ms(args.wait, args.settle, len(args.click))
    print(f"[shot] {chromium().split('/')[-1]} headless  canvas {args.w}x{args.h} @{args.scale}x  "
          f"budget {bud} ms")
    run_chromium(page, args.w, args.h, args.scale, bud, png=png)
    from PIL import Image
    im = Image.open(png)
    print(f"[shot] PNG -> {png}  ({im.size[0]}x{im.size[1]}, {os.path.getsize(png)//1024} Ko)")

    meta = {"label": label, "ts": ts, "src": os.path.relpath(args.src, REPO),
            "w": args.w, "h": args.h, "scale": args.scale, "png": os.path.basename(png),
            "page": os.path.basename(page), "fill": args.fill,
            "open_editor": args.open_editor, "clicks": args.click,
            "hover": args.hover, "active": args.active, "focus": args.focus}
    try:
        sha = subprocess.run(["git", "-C", REPO, "rev-parse", "--short", "HEAD"],
                             capture_output=True, text=True).stdout.strip()
        meta["sha"] = sha
    except Exception:
        pass

    if not args.no_measure:
        dom = run_chromium(page, args.w, args.h, args.scale, bud, dump_dom=True)
        meas = assert_rendered(parse_measure(dom), args.src)
        if meas:
            json_path = os.path.join(SHOTS_DIR, base + ".measure.json")
            json.dump(meas, open(json_path, "w", encoding="utf-8"), indent=1)
            meta["measure"] = meas.get("counts", {})
            print(f"[mesure] {json_path}")
            for line in critique(meas):
                print(line)
        else:
            print("[mesure] pas de donnees (le JSX a-t-il rendu ?)")

    # comparaison : --ref, sinon la version precedente du meme label
    ref = args.ref
    if not ref and not args.no_compare:
        prev = sorted(glob.glob(os.path.join(SHOTS_DIR, f"{slug}__*.png")))
        prev = [p for p in prev if os.path.abspath(p) != os.path.abspath(png)]
        if prev:
            ref = prev[-1]
    if ref and os.path.exists(ref):
        cmp_out = os.path.join(SHOTS_DIR, base + ".cmp.png")
        stats = compare(ref, png, cmp_out)
        meta["ref"] = os.path.basename(ref)
        meta["cmp"] = os.path.basename(cmp_out)
        meta["diff"] = os.path.basename(stats["diff_png"])
        meta["diff_pct"] = stats["changed_pct"]
        print(f"[compare] vs {os.path.basename(ref)} : {stats['changed_pct']}% pixels differents "
              f"(max {stats['max']}, bbox {stats['diff_bbox']})")
        print(f"[compare] cote a cote -> {cmp_out}")

    json.dump(meta, open(os.path.join(SHOTS_DIR, base + ".json"), "w", encoding="utf-8"),
              indent=1, ensure_ascii=False)
    print(f"[meta] {base}.json")
    if args.keep_html is False:
        os.remove(page)
    print(f"[galerie] lancer : python3 tools/sheets_render.py gallery")


def cmd_measure(args) -> None:
    html = build_page(args.src, w=args.w, h=args.h, fill=args.fill,
                      extra_css=_extra_css(args), open_editor=args.open_editor,
                      cfg=_cfg_from(args), freeze=not args.animate, no_anim=args.no_anim)
    tmp = os.path.join(SHOTS_DIR, "_measure.html")
    os.makedirs(SHOTS_DIR, exist_ok=True)
    open(tmp, "w", encoding="utf-8").write(html)
    bud = budget_ms(args.wait, args.settle, len(args.click))
    dom = run_chromium(tmp, args.w, args.h, args.scale, bud, dump_dom=True)
    meas = assert_rendered(parse_measure(dom), args.src)
    out = args.out or os.path.join(SHOTS_DIR, "_measure.json")
    json.dump(meas, open(out, "w", encoding="utf-8"), indent=1)
    print(f"[mesure] {out}")
    for line in critique(meas):
        print(line)


def cmd_compare(args) -> None:
    out = args.out or os.path.join(SHOTS_DIR, "compare.png")
    os.makedirs(SHOTS_DIR, exist_ok=True)
    stats = compare(args.a, args.b, out, amp=args.amp)
    print(f"[compare] {os.path.basename(args.a)} | {os.path.basename(args.b)}")
    print(f"  taille {stats['size']} | {stats['changed_pct']}% pixels differents "
          f"(mean {stats['mean']}, max {stats['max']})")
    print(f"  cote a cote -> {out}")
    print(f"  difference  -> {stats['diff_png']}")


def cmd_gallery(args) -> None:
    from PIL import Image
    os.makedirs(PUB_GALLERY, exist_ok=True)
    # repartir propre : sinon les .webp d'une passe precedente (noms perimes)
    # restent servis et une page ciblee laisse trainer les images d'avant.
    for stale in glob.glob(os.path.join(PUB_GALLERY, "*.webp")) + \
                 glob.glob(os.path.join(PUB_GALLERY, "*.png")):
        os.remove(stale)
    metas = []
    for jf in glob.glob(os.path.join(SHOTS_DIR, "*.json")):
        if jf.endswith(".measure.json") or os.path.basename(jf).startswith("_"):
            continue
        try:
            metas.append(json.load(open(jf, encoding="utf-8")))
        except Exception:
            pass
    metas.sort(key=lambda m: m.get("ts", ""))
    for m in metas:
        base_stem = os.path.splitext(m["png"])[0]
        for key, suf in (("png", ""), ("cmp", "-cmp"), ("diff", "-diff")):
            name = m.get(key)
            if not name:
                continue
            src = os.path.join(SHOTS_DIR, name)
            if not os.path.exists(src):
                continue
            out = os.path.join(PUB_GALLERY, base_stem + suf + ".webp")
            im = Image.open(src).convert("RGB")
            w = 640
            im = im.resize((w, max(1, round(im.height * w / im.width))))
            im.save(out, "WEBP", quality=82)
    # page
    rows = []
    prev_png = None
    for m in metas:
        slug = os.path.splitext(m["png"])[0]
        thumb = slug + ".webp"
        full = slug + ".png"
        # copie PNG pleine pour l'agrandissement (taille raisonnable en 891x411)
        shutil.copy(os.path.join(SHOTS_DIR, m["png"]), os.path.join(PUB_GALLERY, full))
        badges = []
        if m.get("sha"):
            badges.append(f"<code>{m['sha']}</code>")
        badges.append(f"{m['w']}x{m['h']}")
        if m.get("diff_pct") is not None:
            badges.append(f"diff {m['diff_pct']}%")
        if m.get("measure"):
            mc = m["measure"]
            if mc.get("overflow"):
                badges.append(f"<b class='bad'>{mc['overflow']} debord.</b>")
            else:
                badges.append("<b class='ok'>0 debord.</b>")
        cmp_link = ""
        if m.get("cmp"):
            cmp_link = f'<a href="{slug}-cmp.webp" target="_blank">cote a cote</a>'
        diff_link = ""
        if m.get("diff"):
            diff_link = f'<a href="{slug}-diff.webp" target="_blank">difference</a>'
        rows.append(f"""<figure class="v">
  <a href="{full}" target="_blank"><img loading="lazy" src="{thumb}" alt="{m['label']}"></a>
  <figcaption>
    <div class="h"><b>{m['label']}</b><span class="ts">{m.get('ts','')}</span></div>
    <div class="b">{' '.join(badges)}</div>
    <div class="src">{m.get('src','')}</div>
    <div class="l">{cmp_link} {diff_link}</div>
  </figcaption>
</figure>""")
    page = """<!doctype html><html lang="fr"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Sheets — galerie d'evolution</title>
<style>
 :root{--bg:#0d0f13;--panel:#161a21;--line:#2b313c;--ink:#e8ecf2;--dim:#8b95a5;--gold:#f2b84a}
 *{box-sizing:border-box}
 body{margin:0;background:radial-gradient(1200px 700px at 20% -10%,#1a1f28,#0d0f13 60%);
      color:var(--ink);font:15px/1.6 ui-sans-serif,system-ui,Segoe UI,Roboto,sans-serif}
 .wrap{max-width:1180px;margin:0 auto;padding:40px 22px 80px}
 h1{font-size:26px;margin:0 0 4px} h1 b{color:var(--gold)}
 p.sub{color:var(--dim);margin:0 0 26px}
 .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(340px,1fr));gap:18px}
 figure.v{margin:0;background:linear-gradient(180deg,#1e232c,#161a21);border:1px solid var(--line);
          border-radius:14px;overflow:hidden}
 figure.v img{display:block;width:100%;height:auto;background:#0b111a}
 figcaption{padding:12px 14px}
 .h{display:flex;justify-content:space-between;gap:10px;align-items:baseline}
 .h b{font-size:15px} .ts{color:var(--dim);font-size:12px}
 .b{margin:6px 0 4px;display:flex;flex-wrap:wrap;gap:6px;font-size:12px}
 .b code{background:#0b111a;border:1px solid var(--line);border-radius:6px;padding:1px 6px;color:#f2b84a}
 .b .ok{color:#7fd48a} .b .bad{color:#e88}
 .src{color:var(--dim);font-size:12px;word-break:break-all}
 .l{margin-top:6px;font-size:12.5px} .l a{color:var(--gold);text-decoration:none;margin-right:12px}
 .foot{color:var(--dim);font-size:12.5px;margin-top:26px}
</style></head><body>
<div class="wrap">
<h1>Sheets — <b>galerie d'evolution</b></h1>
<p class="sub">Chaque capture est un rendu Chromium reel du JSX, canvas Android 891x411.
Une version = une ligne, avec son commit, ses debordements mesures et sa difference
contre la precedente. Rien ne se valide sans passer par ici.</p>
<div class="grid">
__ROWS__
</div>
<p class="foot">Genere par <code>tools/sheets_render.py gallery</code>. PNG sources :
<code>tools/sheets_shots/</code>. Servi par <code>tools/serve.py</code>.</p>
</div></body></html>
"""
    open(os.path.join(PUB_GALLERY, "index.html"), "w", encoding="utf-8").write(
        page.replace("__ROWS__", "\n".join(rows) if rows else "<p>Aucune capture.</p>"))
    print(f"[galerie] {len(metas)} versions -> {PUB_GALLERY}/index.html")


def cmd_doctor(args) -> None:
    print(f"chromium : {chromium()}")
    for name in VENDOR_URLS:
        p = os.path.join(VENDOR_DIR, name)
        state = f"OK {os.path.getsize(p) // 1024} Ko" if os.path.exists(p) else "absent"
        print(f"  {name} : {state}")
    print("  -> les absents sont telecharges au 1er rendu (~3 Mo)")
    print(f"shots    : {SHOTS_DIR}")
    print(f"galerie  : {PUB_GALLERY}")


# --------------------------------------------------------------------------
# push : les artefacts visuels vivent sur une branche DEDIEE ("Images"),
# jamais sur main. Un worktree isole evite de quitter la branche de travail
# et garde les captures hors de l'historique de main.
# --------------------------------------------------------------------------
def _git(args, cwd=REPO, check=True):
    r = subprocess.run(["git"] + args, cwd=cwd, capture_output=True, text=True)
    if check and r.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)} : {r.stderr.strip() or r.stdout.strip()}")
    return r


def _has_remote_branch(branch: str) -> bool:
    return _git(["rev-parse", "--verify", "--quiet", f"refs/remotes/origin/{branch}"],
                check=False).returncode == 0


def cmd_push(args) -> None:
    branch = args.branch
    wt = os.path.abspath(args.worktree)
    # GARDE-FOU : un worktree = un checkout COMPLET du depot, donc il porte des
    # fichiers sensibles non suivis (AGENTS/telegram.env). Sous /workspace/dl/pub
    # (servi en HTTP) il les exposerait publiquement.
    served = os.path.abspath("/workspace/dl/pub")
    if wt == served or wt.startswith(served + os.sep):
        raise SystemExit(f"[push] refuse : le worktree {wt} est dans {served}, "
                         f"qui est servi en HTTP (exposerait les fichiers sensibles). "
                         f"Choisir un chemin hors de /workspace/dl/pub.")
    files = sorted(glob.glob(os.path.join(SHOTS_DIR, "*.png")) +
                   glob.glob(os.path.join(SHOTS_DIR, "*.json")) +
                   glob.glob(os.path.join(SHOTS_DIR, "*.html")))
    files = [f for f in files if not os.path.basename(f).startswith("_")]
    if not files:
        print(f"[push] rien a pousser : {SHOTS_DIR} est vide")
        return
    _git(["fetch", "origin", "--quiet"])
    # worktree deja monte ?
    listed = _git(["worktree", "list", "--porcelain"]).stdout
    mounted = os.path.abspath(wt) in [os.path.abspath(p.split()[1]) for p in listed.splitlines()
                                      if p.startswith("worktree ")]
    if not mounted:
        if os.path.exists(wt):
            raise RuntimeError(f"{wt} existe mais n'est pas un worktree git ; le retirer d'abord")
        os.makedirs(os.path.dirname(wt), exist_ok=True)
        if _has_remote_branch(branch):
            _git(["worktree", "add", "-B", branch, wt, f"origin/{branch}"])
        else:
            _git(["worktree", "add", "-b", branch, wt, "HEAD"])
    # `Images` doit valoir EXACTEMENT main + captures : on repart de origin/main
    # (pas de merge — la branche porterait sinon d'anciennes copies des sources et
    # entrerait en conflit a chaque commit de main).
    _git(["fetch", "origin", "main:refs/remotes/origin/main"], cwd=wt, check=False)
    _git(["reset", "--hard", "origin/main"], cwd=wt)
    # copie des artefacts dans le worktree
    dest = os.path.join(wt, "tools", "sheets_shots")
    os.makedirs(dest, exist_ok=True)
    for f in files:
        shutil.copy2(f, os.path.join(dest, os.path.basename(f)))
    # la branche Images herite du .gitignore de main : forcer l'ajout
    _git(["add", "-f", "tools/sheets_shots"], cwd=wt)
    staged = _git(["diff", "--cached", "--name-only"], cwd=wt).stdout.strip()
    n_png = len([s for s in staged.splitlines() if s.endswith(".png")]) if staged else 0
    if staged:
        msg = args.message or f"[Images] captures Sheets ({len(staged.splitlines())} nouveaux, {n_png} PNG)"
        _git(["commit", "-q", "-m", msg], cwd=wt)
    # pousser si la branche a avance (nouveaux artefacts OU fusion de main).
    # `git push` ne cree pas le ref de suivi origin/<branche> : on le rafraichit
    # avec un refspec explicite, sinon `rev-list origin/<branche>..HEAD` echoue et
    # on conclut a tort « a jour ».
    _git(["fetch", "origin", f"{branch}:refs/remotes/origin/{branch}"], cwd=wt, check=False)
    ahead = _git(["rev-list", "--count", f"origin/{branch}..HEAD"], cwd=wt,
                 check=False).stdout.strip()
    if ahead.isdigit() and int(ahead) == 0:
        print(f"[push] branche {branch} deja a jour ({len(files)} artefacts, rien de nouveau)")
        return
    _git(["push", "--force", "origin", branch], cwd=wt)
    if staged:
        print(f"[push] branche {branch} <- {len(staged.splitlines())} nouveaux ({n_png} PNG) : {wt}")
    else:
        n = ahead if ahead.isdigit() else "?"
        print(f"[push] branche {branch} synchronisee avec main ({n} commit) : {wt}")


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__,
                                 formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="cmd", required=True)

    s = sub.add_parser("shot", help="rend + mesure + compare + enregistre")
    s.add_argument("src")
    s.add_argument("--out", default=None)
    s.add_argument("--label", default=None)
    s.add_argument("--ref", default=None, help="PNG de reference pour la comparaison")
    s.add_argument("--no-measure", action="store_true")
    s.add_argument("--no-compare", action="store_true")
    s.add_argument("--keep-html", dest="keep_html", action="store_true", default=True)
    _common(s)
    s.set_defaults(func=cmd_shot)

    m = sub.add_parser("measure", help="mesure geometrique seule")
    m.add_argument("src")
    m.add_argument("--out", default=None)
    _common(m)
    m.set_defaults(func=cmd_measure)

    c = sub.add_parser("compare", help="cote a cote + difference de deux PNG")
    c.add_argument("a")
    c.add_argument("b")
    c.add_argument("--out", default=None)
    c.add_argument("--amp", type=int, default=4)
    c.set_defaults(func=cmd_compare)

    g = sub.add_parser("gallery", help="ecrit la page d'evolution")
    g.set_defaults(func=cmd_gallery)

    pu = sub.add_parser("push", help="pousse les captures sur la branche dediee Images")
    pu.add_argument("--branch", default="Images")
    pu.add_argument("--worktree", default="/workspace/worktrees/EarTraining-Images",
                    help="doit rester HORS de /workspace/dl/pub (servi en HTTP)")
    pu.add_argument("--message", default=None)
    pu.set_defaults(func=cmd_push)

    d = sub.add_parser("doctor", help="verifie l'environnement")
    d.set_defaults(func=cmd_doctor)

    args = ap.parse_args()
    args.func(args)


if __name__ == "__main__":
    main()
