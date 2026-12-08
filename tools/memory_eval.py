#!/usr/bin/env python3
"""Mesure la memoire : une question doit retrouver SA page, pas une voisine.

Un wiki qui contient la bonne reponse mais ne la rend pas au bon moment ne sert a
rien. Ce banc pose 15 questions telles qu'un utilisateur les ecrirait (fautes
comprises) et verifie le rang de la page attendue.

    python3 tools/memory_eval.py --bench
    python3 tools/memory_eval.py --misses
    python3 tools/memory_eval.py --selftest
"""
from __future__ import annotations

import argparse
import os
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import memory_wiki  # noqa: E402

# (question reelle, fragments acceptes dans l'id de page)
CASES = [
    ("dans quelle langue tu reponds ?", ("repons",)),
    ("est-ce que je peux lancer une release github ?", ("aucun-workflow",)),
    ("comment on journalise les messages utilisateur ?", ("journal-des-messages",)),
    ("apres une modif d'UI je livre quoi ?", ("toute-modification-d-ui",)),
    ("quelle plateforme ?", ("plateforme-android",)),
    ("c'est quoi feel before naming ?", ("feel-before-naming",)),
    ("la qualite audio c'est important ?", ("qualite-audio",)),
    ("l'app c'est que des qcm ?", ("pas-de-qcm",)),
    ("les xp c'est le but ?", ("xp-et-streaks",)),
    ("le depot sample-pack c'est eartraining ?", ("sample-pack",)),
    ("les mascottes parlent ?", ("trois-coachs",)),
    ("le pocket mode depend de l'ecran ?", ("pocket-mode",)),
    ("le plan fait foi ?", ("plan-reference",)),
    ("je peux changer de representation ?", ("representations",)),
]


def evaluate(root: str = memory_wiki.WIKI) -> list[dict]:
    out = []
    for q, frags in CASES:
        ranked = memory_wiki.rank(q, root, top=3)
        ids = [p["id"] for _, p in ranked]
        rank = next((i + 1 for i, pid in enumerate(ids) if any(f in pid for f in frags)), 0)
        out.append({"q": q, "rank": rank, "top": ids[0] if ids else "-"})
    return out


def bench(rows: list[dict]) -> int:
    n = len(rows)
    h1 = sum(1 for r in rows if r["rank"] == 1)
    h3 = sum(1 for r in rows if 1 <= r["rank"] <= 3)
    mrr = sum((1.0 / r["rank"]) for r in rows if r["rank"]) / n
    print("memoire : %d questions | hit@1 %d%% | hit@3 %d%% | MRR %.2f"
          % (n, round(100 * h1 / n), round(100 * h3 / n), mrr))
    return 0 if h3 / n >= 0.80 else 1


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

    tmp = tempfile.mkdtemp(prefix="mem-eval-")
    memory_wiki.add("project", "AudioSlots a 10 entrees", "audioSlots 0..9, tracks 0..7",
                    "AGENTS.md", "abc", "high", "audio", root=tmp)
    memory_wiki.add("user", "Reponses en francais", "L'utilisateur ecrit en francais",
                    "journal", "abc", "high", "langue", root=tmp)
    r = memory_wiki.rank("combien d'entrees a audioSlots", tmp, top=3)
    check("trouve la page audio", r and "audioslots" in r[0][1]["id"])
    r = memory_wiki.rank("dans quelle langue repondre", tmp, top=3)
    check("trouve la page langue", r and "francais" in r[0][1]["id"])
    check("question hors sujet -> rien", memory_wiki.rank("zzz qqq", tmp, top=3) == [])
    print("selftest memory_eval : %d/%d ok" % (ok, ok + fail))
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
        for r in rows:
            if not r["rank"] or r["rank"] > 1:
                print("  rang %s  %-55s -> %s" % (r["rank"] or "-", r["q"], r["top"]))
        return 0
    return bench(rows)


if __name__ == "__main__":
    sys.exit(main())
