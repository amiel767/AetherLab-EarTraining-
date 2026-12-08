#!/usr/bin/env python3
"""Geometrie CALCULEE d'une maquette JSX/HTML -> table dp/sp pour Compose.

Le probleme resolu : une capture est une impression, pas une specification. Un
agent qui « regarde » une image estime les coordonnees a plusieurs dizaines de px
et ne peut pas savoir qu'il se trompe. Ce script sort les nombres reels du DOM
(getBoundingClientRect + getComputedStyle) dans le meme Chromium headless que
tools/sheets_render.py, puis les convertit en dp/sp avec un facteur calcule.

  python3 tools/html_geom.py measure app/assets/MixerPreview.jsx --target-dp 851
  python3 tools/html_geom.py measure X.jsx --json /tmp/geom.json --top 30

Sortie : un JSON (geometrie complete) + un tableau borne sur le terminal.
Aucune valeur affichee n'est estimee : tout vient du navigateur.
"""
from __future__ import annotations

import argparse
import html as _html
import json
import os
import re
import subprocess
import sys
import tempfile

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(REPO, "tools"))
import sheets_render as sr  # noqa: E402  (meme pipeline Chromium que les captures)

GEOM_JS = r"""
(function(){
  function ready(){
    var r=document.querySelector('#root');
    return r && r.children.length>0;
  }
  function collect(){
    var out=[], nodes=document.querySelectorAll('#root *');
    for (var i=0;i<nodes.length;i++){
      var e=nodes[i], r=e.getBoundingClientRect();
      if (r.width<1 || r.height<1) continue;
      var cs=getComputedStyle(e);
      if (cs.display==='none' || cs.visibility==='hidden' || parseFloat(cs.opacity)===0) continue;
      out.push({
        tag:e.tagName.toLowerCase(),
        cls:(e.getAttribute('class')||'').slice(0,80),
        text:(e.childElementCount===0?(e.textContent||'').trim():'').slice(0,60),
        x:+r.x.toFixed(2), y:+r.y.toFixed(2),
        w:+r.width.toFixed(2), h:+r.height.toFixed(2),
        font:+parseFloat(cs.fontSize).toFixed(2),
        weight:cs.fontWeight, color:cs.color, bg:cs.backgroundColor,
        radius:cs.borderRadius, shadow:(cs.boxShadow||'').slice(0,90),
        op:cs.opacity
      });
    }
    var pre=document.createElement('pre');
    pre.id='__geom';
    pre.textContent=JSON.stringify(out);
    document.body.appendChild(pre);
  }
  var tries=0, t=setInterval(function(){
    if (ready() || ++tries>80){ clearInterval(t); setTimeout(collect, 700); }
  },100);
})();
"""


def page_html(src: str, w: int, h: int, fill: str | None, css: str | None) -> str:
    """Page de mesure : le gabarit du depot + le script de geometrie.

    `strip_imports` vit dans sheets_render (une seule source de verite : les
    `import` du JSX doivent disparaitre, sinon Babel refuse de compiler).
    """
    cfg = {"wait": 2500, "settle": 600, "clicks": [], "hover": None,
           "active": None, "focus": None}
    extra = open(css, encoding="utf-8").read() if css else ""
    page = sr.build_page(src, w=w, h=h, fill=fill, extra_css=extra,
                         open_editor=False, cfg=cfg, freeze=True, no_anim=True,
                         title="geom")
    return page.replace("</body>", f"<script>{GEOM_JS}</script></body>", 1)


def measure(src: str, w: int, h: int, fill: str | None, css: str | None) -> list[dict]:
    fd, path = tempfile.mkstemp(suffix=".html")
    try:
        with os.fdopen(fd, "w", encoding="utf-8") as f:
            f.write(page_html(src, w, h, fill, css))
        dom = sr.run_chromium(path, w, h, 1, 8000, dump_dom=True)
    finally:
        os.unlink(path)
    m = re.search(r'<pre id="__geom">(.*?)</pre>', dom, re.S)
    if not m:
        raise SystemExit("geometrie vide : la maquette n'a pas monte "
                         "(verifier vendor/react.js et la console Chromium)")
    return json.loads(_html.unescape(m.group(1)))


def convert(rows: list[dict], target_dp: float, design_w: int) -> float:
    """Facteur calcule depuis la largeur REELLE de la cible, jamais code en dur."""
    f = target_dp / design_w
    for r in rows:
        r["dp"] = {k: round(r[k] * f, 1) for k in ("x", "y", "w", "h")}
        r["sp"] = round(r["font"] * f, 1)
    return f


def table(rows: list[dict], top: int) -> None:
    sel = sorted(rows, key=lambda r: r["w"] * r["h"], reverse=True)[:top]
    print(f"{'element':34} {'x':>6} {'y':>6} {'w x h':>13} {'font':>5} "
          f"{'dp x/y/w/h':>22} {'sp':>5}")
    for r in sel:
        name = (r["tag"] + ("." + r["cls"].split()[0] if r["cls"] else ""))[:34]
        d = r["dp"]
        print(f"{name:34} {r['x']:6.1f} {r['y']:6.1f} "
              f"{r['w']:5.1f}x{r['h']:<7.1f} {r['font']:5.1f} "
              f"{d['x']:5.1f}/{d['y']:5.1f}/{d['w']:5.1f}/{d['h']:<5.1f} {r['sp']:5.1f}")


def main() -> None:
    # `measure` est le verbe documente ; il est optionnel (sous-commande unique).
    if len(sys.argv) > 1 and sys.argv[1] == "measure":
        del sys.argv[1]
    p = argparse.ArgumentParser(description=__doc__,
                                formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("src", help="maquette JSX (ou HTML)")
    p.add_argument("--w", type=int, default=891, help="largeur du canvas de design")
    p.add_argument("--h", type=int, default=411, help="hauteur du canvas de design")
    p.add_argument("--fill", default=None, help="selecteur force a remplir le canvas")
    p.add_argument("--css", default=None, help="CSS additionnel")
    p.add_argument("--target-dp", type=float, default=851.0,
                   help="largeur REELLE de la cible en dp (851 = Pixel 6 paysage)")
    p.add_argument("--json", default=None, help="ecrit la geometrie complete ici")
    p.add_argument("--top", type=int, default=20, help="lignes affichees")
    a = p.parse_args()

    rows = measure(a.src, a.w, a.h, a.fill, a.css)
    f = convert(rows, a.target_dp, a.w)
    print(f"{len(rows)} elements | canvas {a.w}x{a.h} px -> cible {a.target_dp:g} dp "
          f"| facteur {f:.4f} dp/px")
    table(rows, a.top)
    if a.json:
        with open(a.json, "w", encoding="utf-8") as fh:
            json.dump({"factor": f, "canvas": [a.w, a.h],
                       "target_dp": a.target_dp, "elements": rows}, fh, indent=1)
        print(f"json -> {a.json}")


if __name__ == "__main__":
    main()
