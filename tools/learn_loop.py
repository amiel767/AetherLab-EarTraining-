#!/usr/bin/env python3
"""Un seul point d'entree pour l'apprentissage : etat, prochaines actions, dette.

Les outils existent (inbox, wiki, retro, conversations) mais chacun regarde son
coin. Ce script les agrege en une ligne d'etat et trois actions ordonnees. Il
sort en code 1 s'il reste de la dette, pour etre utilisable en cron :

    0 3 * * * cd /workspace/.../EarTraining && python3 tools/learn_loop.py --once

`--once` n'ecrit rien dans le wiki : il ne fait que mesurer et proposer. La
curation reste une decision (memory-curator, /learn), pas une automatisation
silencieuse.

    python3 tools/learn_loop.py --once
    python3 tools/learn_loop.py --json
    python3 tools/learn_loop.py --selftest
"""
from __future__ import annotations

import argparse
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import conv_memory  # noqa: E402
import learn_inbox  # noqa: E402
import memory_wiki  # noqa: E402

ROOT = os.path.dirname(HERE)


def status() -> dict:
    wiki = memory_wiki.lint()
    pages = memory_wiki._pages()
    return {
        "inbox": len(learn_inbox._rows()),
        "conv": len(conv_memory._rows()),
        "wiki_pages": len(pages),
        "no_evidence": len(wiki["no_evidence"]),
        "broken_ref": len(wiki["broken_ref"]),
        "stale": len(wiki["stale"]),
    }


def actions(s: dict) -> list[str]:
    out = []
    if s["conv"]:
        out.append("lire les consignes des conversations paralleles : "
                   "`python3 tools/conv_memory.py --list` puis `--promote N --scope user`")
    if s["inbox"]:
        out.append("vider la boite d'echecs : `python3 tools/learn_inbox.py --list`, "
                   "une lecon par cause, puis `--drain`")
    if s["no_evidence"] or s["broken_ref"]:
        out.append("reparer le wiki : `python3 tools/memory_wiki.py lint` "
                   "(%d sans preuve, %d reference cassee)" % (s["no_evidence"], s["broken_ref"]))
    if s["stale"]:
        out.append("revalider %d page(s) perimee(s) de plus de 90 jours" % s["stale"])
    if not out:
        out.append("rien a faire : boites vides, wiki propre")
    return out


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

    clean = {"inbox": 0, "conv": 0, "wiki_pages": 15, "no_evidence": 0, "broken_ref": 0, "stale": 0}
    dirty = dict(clean, inbox=2, conv=1)
    check("etat propre -> aucune action", actions(clean) == ["rien a faire : boites vides, wiki propre"])
    a = actions(dirty)
    check("deux dettes -> deux actions", len(a) == 2 and "conversations" in a[0] and "echecs" in a[1])
    check("wiki casse prioritaire apres les boites", "wiki" in actions(dict(dirty, no_evidence=1))[-1])
    print("selftest learn_loop : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--once", action="store_true")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    s = status()
    if a.json:
        print(json.dumps(s, ensure_ascii=False))
    else:
        print("etat : inbox %(inbox)d | conversations %(conv)d | wiki %(wiki_pages)d pages "
              "(%(no_evidence)d sans preuve, %(stale)d perimees)" % s)
        for i, act in enumerate(actions(s), 1):
            print("%d. %s" % (i, act))
    return 1 if (s["inbox"] or s["conv"] or s["no_evidence"] or s["broken_ref"] or s["stale"]) else 0


if __name__ == "__main__":
    sys.exit(main())
