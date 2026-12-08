#!/usr/bin/env python3
"""Teste le rappel de la memoire a grande echelle, sans reseau ni LLM.

15 questions ecrites a la main ne prouvent pas une memoire. Ici chaque page du
wiki genere une soixantaine de variantes (titre, question FR/EN, mots du corps,
troncature, faute de frappe) : ~1000 requetes deterministes par passe, rejouables
apres chaque changement.

    python3 tools/memory_stress.py --bench
    python3 tools/memory_stress.py --by-page
    python3 tools/memory_stress.py --selftest
"""
from __future__ import annotations

import argparse
import os
import random
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import memory_wiki as W  # noqa: E402

TEMPLATES = [
    "{t}",
    "c'est quoi {t} ?",
    "quelle est la regle sur {t} ?",
    "je dois faire quoi pour {t} ?",
    "comment marche {t} ?",
    "how does {t} work?",
    "what is the rule about {t}?",
    "explique {t}",
    "ou est documente {t} ?",
    "rappel : {t}",
    "resume {t}",
    "{t} ?",
]


def _typo(word: str) -> str:
    if len(word) < 5:
        return word
    i = len(word) // 2
    return word[:i] + word[i + 1] + word[i] + word[i + 2:]


def variants(page: dict, rng: random.Random) -> list[str]:
    title = page["title"]
    words = title.split()
    out = [tpl.format(t=title) for tpl in TEMPLATES]
    if len(words) >= 4:
        keep = words[:2] + words[-1:]
        out.append(" ".join(keep))
    body_words = [w for w in W.tokens(page["body"]) if len(w) >= 5]
    if body_words:
        out.append(" ".join(body_words[:6]))
        for _ in range(3):
            out.append(" ".join(rng.sample(body_words, min(5, len(body_words)))))
        for w in body_words[:4]:
            out.append(" ".join(body_words[:2] + [_typo(w)]))
        out.append(" ".join(body_words[:2] + body_words[-2:]))
    seen, uniq = set(), []
    for q in out:
        q = " ".join(q.split())
        if q and q.lower() not in seen:
            seen.add(q.lower())
            uniq.append(q)
    return uniq


def evaluate(root: str = W.WIKI, seeds: int = 1) -> list[dict]:
    rows = []
    for page in W._pages(root):
        if page.get("status", "active") != "active":
            continue
        qs, seen = [], set()
        for seed in range(seeds):
            for q in variants(page, random.Random(seed)):
                if q.lower() not in seen:
                    seen.add(q.lower())
                    qs.append(q)
        for q in qs:
            ranked = W.rank(q, root, top=3)
            ids = [p["id"] for _, p in ranked]
            r = next((i + 1 for i, pid in enumerate(ids) if pid == page["id"]), 0)
            rows.append({"page": page["id"], "q": q, "rank": r})
    return rows


def bench(rows: list[dict]) -> int:
    n = len(rows)
    if not n:
        print("aucune page : rien a tester")
        return 1
    h1 = sum(1 for r in rows if r["rank"] == 1)
    h3 = sum(1 for r in rows if 1 <= r["rank"] <= 3)
    print("memoire (stress) : %d requetes | hit@1 %d%% | hit@3 %d%%"
          % (n, round(100 * h1 / n), round(100 * h3 / n)))
    return 0 if h3 / n >= 0.90 else 1


def by_page(rows: list[dict]) -> int:
    """Hit@3 par page : c'est ce que le hook injecte (3 pages max).

    Le hit@1 par page est trompeur : les variantes tirees de mots de corps
    generiques (« audio click utilisateur ») n'ont pas de reponse unique. Elles
    tombent quand meme dans le top 3, qui est ce qui est rendu a l'agent.
    """
    stats = {}
    for r in rows:
        s = stats.setdefault(r["page"], [0, 0])
        s[0] += 1
        s[1] += 1 if 1 <= r["rank"] <= 3 else 0
    worst = sorted(stats.items(), key=lambda kv: kv[1][1] / kv[1][0])[:8]
    for pid, (n, h3) in worst:
        print("  top3 %3d%%  %-58s (%d requetes)" % (round(100 * h3 / n), pid, n))
    return 0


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

    tmp = tempfile.mkdtemp(prefix="mem-stress-")
    W.add("project", "AudioSlots a 10 entrees", "audioSlots 0..9, tracks 0..7",
          "AGENTS.md", "abc", "high", "audio,slots", root=tmp)
    W.add("user", "Reponses en francais", "L'utilisateur ecrit en francais et attend du direct",
          "journal", "abc", "high", "langue", root=tmp)
    rows = evaluate(tmp)
    check("genere des requetes", len(rows) >= 20)
    check("hit@1 eleve", sum(1 for r in rows if r["rank"] == 1) / len(rows) >= 0.8)
    rng = random.Random(1)
    v = variants({"title": "AudioSlots a 10 entrees", "body": "audioSlots tracks"},
                 rng)
    check("variantes uniques", len(v) == len(set(x.lower() for x in v)))
    ty = _typo("configuration")
    check("typo : meme longueur, contenu change", len(ty) == len("configuration") and ty != "configuration")
    print("selftest memory_stress : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--bench", action="store_true")
    ap.add_argument("--by-page", action="store_true")
    ap.add_argument("--misses", action="store_true")
    ap.add_argument("--seeds", type=int, default=1)
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    rows = evaluate(seeds=a.seeds)
    if a.by_page:
        return by_page(rows)
    if a.misses:
        for r in rows:
            if r["rank"] != 1:
                print("  rang %s  %-52s -> %s" % (r["rank"] or "-", r["q"][:52], r["page"]))
        return 0
    return bench(rows)


if __name__ == "__main__":
    sys.exit(main())
