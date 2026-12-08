#!/usr/bin/env python3
"""Signaux d'ecriture artificielle (FR/EN) — un signal, pas un detecteur.

Humanizer (blader/humanizer) liste 26 tics qui reviennent dans un texte genere :
« il est important de noter », « ce n'est pas X, c'est Y », le tricolon, les
adjectifs promotionnels, les conclusions qui repetent l'introduction. Le depot
n'avait aucun controle de prose : `tools/ai_slop_check.py` mesure une IMAGE.

Garde-fou explicite : un tiret cadratin n'est pas une preuve d'IA, une phrase
bien construite non plus. Ce script ne bannit rien ; il rend la relecture
mesurable. `--strict` existe pour un document qu'on veut retravailler, jamais
pour bloquer un commit.

    python3 tools/prose_slop.py docs/journal/2026-12-02.md
    python3 tools/prose_slop.py --text "..." --strict
    python3 tools/prose_slop.py --selftest
"""
from __future__ import annotations

import argparse
import re
import sys

# (cle, libelle, regex, poids). Les regex sont volontairement etroites : mieux
# vaut rater un tic que signaler une phrase correcte.
PATTERNS = [
    ("important", "« il est important de noter »", r"\b(il est important de (noter|souligner)|il convient de (noter|souligner)|it('| i)s important to note|it is worth noting)\b", 2),
    ("world", "« dans un monde ou »", r"\b(dans un monde o[uù]|in a world where|in today('|’)s (fast-paced|digital) world)\b", 2),
    ("notx", "« ce n'est pas X, c'est Y »", r"\b(ce n('|’)est pas|il ne s('|’)agit pas de)\b[^.!?\n]{2,80}\b(c('|’)est|mais)\b", 2),
    ("notonly", "« non seulement ... mais aussi »", r"\b(non seulement)\b[^.!?\n]{2,80}\b(mais (aussi|encore))\b|\bnot only\b[^.!?\n]{2,80}\bbut also\b", 2),
    ("summary", "conclusion qui repete (« en resume »)", r"\b(en r[eé]sum[eé]|pour r[eé]sumer|en conclusion|in conclusion|to sum up|in summary)\b", 1),
    ("polite", "formule de service (« n'hesitez pas a »)", r"\b(n('|’)h[eé]sitez pas [aà]|j('|’)esp[eè]re que (cela|cela vous)|i hope this helps|feel free to)\b", 2),
    ("permet", "« permet de » en chaine", r"\b(permet(tent)? de|allows? you to|enables? you to)\b", 1),
    ("buzz", "adjectif promotionnel creux", r"\b(robuste?s?|scalable|seamless|holistique|synergi\w+|r[eé]volutionnaire|cutting-edge|state-of-the-art|world-class|best-in-class)\b", 1),
    ("emph", "adjectif emphatique inutile", r"\b(vraiment|extr[eê]mement|incroyablement|absolument|genuinely|remarkably|incredibly)\b", 1),
    ("hedge", "formule vague qui sonne autoritaire", r"\b(il est essentiel de|il est crucial de|il est primordial de|it is essential to|it is crucial to)\b", 2),
]

EM_DASH = re.compile(r"—")
TRICOLON_FR = re.compile(r"\b\w+, \w+ et \w+\b")
TRICOLON_EN = re.compile(r"\b\w+, \w+,? and \w+\b")


def analyse(text: str) -> dict:
    words = max(1, len(re.findall(r"\b\w+\b", text)))
    hits = []
    score = 0.0
    for key, label, pat, w in PATTERNS:
        n = len(re.findall(pat, text, re.I))
        if n:
            hits.append({"key": key, "label": label, "count": n})
            score += w * n
    em = len(EM_DASH.findall(text))
    tri = len(TRICOLON_FR.findall(text)) + len(TRICOLON_EN.findall(text))
    if em:
        hits.append({"key": "emdash", "label": "tirets cadratins", "count": em})
        score += max(0, em - 2) * 0.5
    if tri >= 3:
        hits.append({"key": "tricolon", "label": "listes de trois elements", "count": tri})
        score += (tri - 2) * 0.5
    per_k = score * 1000.0 / words
    return {"words": words, "hits": hits, "score": round(score, 1),
            "per_1000": round(per_k, 2), "em_dash_per_1000": round(em * 1000.0 / words, 2)}


def selftest() -> int:
    ok = fail = 0

    def check(label, cond):
        nonlocal ok, fail
        if cond:
            ok += 1
            print("  ok    " + label)
        else:
            fail += 1
            print("  FAIL  " + label)

    bad = ("Il est important de noter que ce n'est pas un bug, c'est une fonctionnalite. "
           "Dans un monde où les agents travaillent vite, cette solution robuste et scalable "
           "permet de mieux collaborer. En résumé, n'hésitez pas à l'utiliser — c'est vraiment "
           "essentiel — et cela reste très simple — pour tous.")
    good = ("Le cache renvoie la mauvaise region : la note rejouee sort transposee. "
            "Le correctif decale la region utile en fin de tableau. Mesure : A4 passe de "
            "+307 cents a 0 cent.")
    rb, rg = analyse(bad), analyse(good)
    check("texte artificiel : plusieurs signaux", len(rb["hits"]) >= 4 and rb["per_1000"] > 4)
    check("texte sobre : presque rien", rg["per_1000"] < 1)
    check("tiret cadratin compte", rb["em_dash_per_1000"] > 0)
    check("strict echouerait sur le mauvais texte", rb["per_1000"] >= 4)
    check("strict passe sur le bon", rg["per_1000"] < 4)
    print("selftest prose_slop : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("path", nargs="?")
    ap.add_argument("--text", default="")
    ap.add_argument("--strict", action="store_true")
    ap.add_argument("--threshold", type=float, default=4.0)
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    text = a.text
    if a.path:
        text += "\n" + open(a.path, encoding="utf-8", errors="ignore").read()
    if not text.strip():
        print("rien a lire : <fichier> ou --text '<texte>'")
        return 2
    r = analyse(text)
    for h in r["hits"]:
        print("  %-10s x%-3d %s" % (h["key"], h["count"], h["label"]))
    print("prose : %d signaux, %.1f/1000 mots (seuil %.1f)" %
          (len(r["hits"]), r["per_1000"], a.threshold))
    if a.strict and r["per_1000"] >= a.threshold:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
