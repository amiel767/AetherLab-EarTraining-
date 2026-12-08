#!/usr/bin/env python3
"""Teste la recherche design sur les 366 entrees des deux kits.

La regle du depot dit : chercher dans le kit avant de dessiner. Encore faut-il que
la recherche trouve l'entree. Ici chaque entree M001..M228 / S001..S138 genere une
requete a partir de son propre libelle, et on verifie que son identifiant sort dans
le top 3. Un lookup qui ne se trouve pas lui-meme ne servira jamais a personne.

    python3 tools/design_stress.py --bench
    python3 tools/design_stress.py --misses
    python3 tools/design_stress.py --selftest
"""
from __future__ import annotations

import argparse
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import design_lookup as D  # noqa: E402

RX = re.compile(r"\*\*([MS]\d{3})\*\*\s*(.*)")


def entries() -> list[tuple[str, str]]:
    out = []
    for _, path in D.INDEXES:
        if not os.path.exists(path):
            continue
        for line in open(path, encoding="utf-8", errors="ignore"):
            m = RX.search(line)
            if m:
                out.append((m.group(1), m.group(2).strip()))
    return out


def evaluate(limit: int = 6) -> list[dict]:
    rows = []
    for ident, text in entries():
        q = re.sub(r"[—–|].*$", "", text)[:120]
        toks = D._tokens(q)
        res = D.search_indexes(toks, limit=limit)
        ids = [r[1] for r in res]
        rank = ids.index(ident) + 1 if ident in ids else 0
        rows.append({"id": ident, "q": q, "rank": rank, "top": ids[0] if ids else "-"})
    return rows


def bench(rows: list[dict]) -> int:
    n = len(rows)
    if not n:
        print("aucune entree : index introuvable")
        return 1
    h1 = sum(1 for r in rows if r["rank"] == 1)
    h3 = sum(1 for r in rows if 1 <= r["rank"] <= 3)
    print("design : %d entrees | hit@1 %d%% | hit@3 %d%%"
          % (n, round(100 * h1 / n), round(100 * h3 / n)))
    return 0 if h3 / n >= 0.90 else 1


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

    m = RX.search("- **M048** KnobGlass — knob verre : disque translucide")
    check("parse id + libelle", m and m.group(1) == "M048" and "KnobGlass" in m.group(2))
    check("tokens du libelle", {"knob", "glass"} <= D._tokens("KnobGlass knob"))
    rows = evaluate(limit=6)
    check("les deux kits sont lus", len(rows) >= 300)
    print("selftest design_stress : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--bench", action="store_true")
    ap.add_argument("--misses", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    rows = evaluate()
    if a.misses:
        try:
            for r in rows:
                if r["rank"] != 1:
                    print("  rang %s  %-6s %-42s -> %s"
                          % (r["rank"] or "-", r["id"], r["q"][:42], r["top"]))
        except BrokenPipeError:
            pass
        return 0
    return bench(rows)


if __name__ == "__main__":
    sys.exit(main())
