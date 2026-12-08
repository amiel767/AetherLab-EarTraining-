#!/usr/bin/env python3
"""Registre d'usage des skills, suivi par git.

Cause racine mesuree le 2026-11-27 : `.openhands/skills.log` est ignore par git
(`.gitignore:91`). L'historique d'usage mourait donc a chaque wipe du sandbox, et
`skill_select.py --audit` repondait toujours « 0 utilise, 126 jamais choisis ».
L'utilisateur constate que quelques skills tournent et que les autres dorment :
ce constat n'etait pas mesurable, il est maintenant chiffre.

Source de verite : `.openhands/skills_usage.tsv` (suivi par git).
Format : date ISO \\t skill \\t kind \\t tache (80 car.).
"""
import argparse
import os
import sys
import tempfile
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LEDGER = os.path.join(ROOT, ".openhands", "skills_usage.tsv")
HEADER = "# date\tskill\tkind\ttask\n"


def _read():
    rows = []
    if not os.path.exists(LEDGER):
        return rows
    for line in open(LEDGER, encoding="utf-8", errors="ignore"):
        if line.startswith("#") or not line.strip():
            continue
        parts = line.rstrip("\n").split("\t")
        if len(parts) >= 3:
            rows.append({"date": parts[0], "skill": parts[1], "kind": parts[2],
                         "task": parts[3] if len(parts) > 3 else ""})
    return rows


def used(path=LEDGER):
    return {r["skill"] for r in _read()}


def record(task, skill, kind="skill"):
    os.makedirs(os.path.dirname(LEDGER), exist_ok=True)
    new = not os.path.exists(LEDGER)
    with open(LEDGER, "a", encoding="utf-8") as f:
        if new:
            f.write(HEADER)
        f.write("%s\t%s\t%s\t%s\n" % (time.strftime("%Y-%m-%dT%H:%M"), skill, kind,
                                      (task or "").replace("\t", " ").replace("\n", " ")[:80]))
    return True


def _skills():
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import skill_select as S
    return S, S.load_skills()


def report():
    S, skills = _skills()
    u = used()
    sk = [s for s in skills if s["kind"] == "skill"]
    rows = _read()
    print("registre : %d lignes, %d skills distincts utilises sur %d"
          % (len(rows), len(u & ({s["name"] for s in sk} | {s["dir"] for s in sk})), len(sk)))
    counts = {}
    for r in rows:
        counts[r["skill"]] = counts.get(r["skill"], 0) + 1
    top = sorted(counts.items(), key=lambda kv: -kv[1])[:10]
    if top:
        print("les plus utilises : " + ", ".join("%s x%d" % (k, v) for k, v in top))
    dormant = [s["dir"] for s in sk if s["dir"] not in u and s["name"] not in u
               and str(s.get("generic", "")).strip().lower() not in ("true", "yes", "1")]
    print("jamais utilises : %d" % len(dormant))
    return 0


def never_relevant(text, limit=2):
    """Skills jamais utilises ET pertinents pour la tache courante : c'est le
    mecanisme de rotation qui manquait. Sortie vide si aucun."""
    S, skills = _skills()
    u = used()
    tt = S.tokens(text)
    gen = {s["dir"] for s in skills
           if str(s.get("generic", "")).strip().lower() in ("true", "yes", "1")}
    scored = []
    for s in skills:
        if s["kind"] != "skill" or s["dir"] in gen:
            continue
        if s["dir"] in u or s["name"] in u:
            continue
        sc, hits, _i = S.score_skill(s, tt)
        if sc > 0:
            scored.append((sc, s["dir"], hits[:4]))
    scored.sort(key=lambda r: -r[0])
    return scored[:limit]


def selftest():
    global LEDGER
    keep = LEDGER
    tmp = tempfile.mkdtemp()
    LEDGER = os.path.join(tmp, "u.tsv")
    try:
        assert used() == set()
        record("tache A", "alpha", "skill")
        record("tache B", "beta", "agent")
        assert used() == {"alpha", "beta"}, used()
        assert record("tache C", "alpha"), "record refuse"
        n = len(_read())
        assert n == 3, n
        # Propriete, pas un nom : la rotation EXCLUT les skills deja utilises, donc
        # asserter un nom precis cassait le test des que ce skill entrait au registre
        # (mesure du 2026-11-27).
        r = never_relevant("capture de l ecran Mixer avec Roborazzi", 2)
        u = used()
        assert r, "rotation vide sur une tache riche"
        assert all(name not in u for _sc, name, _h in r), r
        assert not never_relevant("zzzz", 2), "faux positif sur un texte vide"
        print("selftest 5/5 ok (ecriture, dedup d'usage, lecture, rotation, faux positif)")
        return 0
    finally:
        LEDGER = keep


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--record", action="store_true")
    ap.add_argument("--task", default="")
    ap.add_argument("--skill", default="")
    ap.add_argument("--kind", default="skill")
    ap.add_argument("--report", action="store_true")
    ap.add_argument("--used", action="store_true")
    ap.add_argument("--never-relevant", action="store_true")
    ap.add_argument("--text", default="")
    ap.add_argument("--limit", type=int, default=2)
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if a.record:
        if not a.skill:
            print("--skill requis", file=sys.stderr)
            return 2
        record(a.task, a.skill, a.kind)
        print("registre : %s" % a.skill)
        return 0
    if a.used:
        for n in sorted(used()):
            print(n)
        return 0
    if a.never_relevant:
        for sc, name, hits in never_relevant(a.text, a.limit):
            print("%.1f\t%s\t%s" % (sc, name, ",".join(hits)))
        return 0
    return report()


if __name__ == "__main__":
    sys.exit(main())
