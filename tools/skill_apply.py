#!/usr/bin/env python3
"""Enregistre le skill retenu pour la tache courante et imprime sa procedure.

Le selecteur recommande ; ce script engage. Il ecrit une decision datee
(`.cache/skills/decision.json`) et sort la checklist du skill, bornee a 24 lignes,
pour que l'agent applique une procedure au lieu de citer un nom.

    python3 tools/skill_apply.py --text "capture de l ecran Mixer" --skill sandbox-capture-workflow
    python3 tools/skill_apply.py --status
    python3 tools/skill_apply.py --clear

Le hook git `pre-commit` (`python3 tools/skill_gate.py --commit`) refuse un `git commit` sans decision
recente : un skill choisi puis oublie est exactement le decoratif qu'on veut eviter.
"""
import argparse
import json
import os
import re
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import skill_select as S  # noqa: E402

DECISION = os.path.join(S.ROOT, ".cache", "skills", "decision.json")
LOG = os.path.join(S.ROOT, ".openhands", "skills.log")
MAX_AGE = 7200  # 120 min. Mesure 2026-12-06 sur 57 intervalles de commit : mediane 7 min,
                # p90 73 min, 7 % au-dela de 90 (une session de 4 h se bloquait). 120 couvre
                # le p90 avec marge sans autoriser une decision d'une autre journee.


RUNTIME_SKILL_DIRS = (
    os.path.expanduser("~/.openhands/cache/skills/public-skills/skills"),
    os.path.expanduser("~/.agents/skills"),
)


def runtime_skill(name):
    """Skills fournis par le RUNTIME (pas par le depot) : le selecteur les voit, pas le
    registre git. Sans ce repli, un skill reellement utilise etait declare « inconnu »
    et l'application ne laissait aucune trace (mesure du 2026-11-27, `openhands-api`)."""
    for base in RUNTIME_SKILL_DIRS:
        f = os.path.join(base, name, "SKILL.md")
        if not os.path.isfile(f):
            continue
        fm = S.front_matter(f) or {}
        return {"name": fm.get("name") or name, "dir": name, "kind": "skill",
                "file": f, "description": fm.get("description", ""),
                "triggers": fm.get("triggers", ""), "paths": fm.get("paths", ""),
                "generic": fm.get("generic", "")}
    return None


def resolve(skills, wanted):
    w = wanted.strip().lstrip("/").lower()
    exact = [s for s in skills if s["name"].lower() == w or s["dir"].lower() == w]
    if exact:
        return exact[0]
    loose = [s for s in skills if w in s["name"].lower() or w in s["dir"].lower()]
    return loose[0] if loose else None


def procedure(skill, limit=24):
    """Etapes et titres du skill : la procedure reelle, pas le resume."""
    path = skill.get("file") or ""
    if not path or not os.path.isfile(path):
        return ["(fichier introuvable : appliquer le skill depuis .agents/skills)"]
    steps = []
    for line in open(path, encoding="utf-8", errors="ignore"):
        s = line.rstrip()
        if re.match(r"^#{2,3} ", s):
            steps.append(s.lstrip("# "))
        elif re.match(r"^\s{0,2}\d+\.\s+\S", s):
            steps.append(s.strip())
        if len(steps) >= limit:
            break
    return steps or ["(aucune etape numerotee : lire le skill en entier)"]


def status():
    if not os.path.exists(DECISION):
        print("aucune decision enregistree")
        return 1
    d = json.load(open(DECISION, encoding="utf-8"))
    age = int(time.time() - d.get("ts", 0))
    state = "valide" if age <= MAX_AGE else f"expiree ({age // 60} min)"
    print(f"decision {state} : {d.get('skill')} ({d.get('kind')}) — {d.get('task', '')[:70]}")
    return 0 if age <= MAX_AGE else 1


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--text", default="")
    ap.add_argument("--skill", default="")
    ap.add_argument("--status", action="store_true")
    ap.add_argument("--clear", action="store_true")
    ap.add_argument("--justify", default=None, help="pourquoi ce skill malgre un score nul")
    a = ap.parse_args()

    if a.clear:
        if os.path.exists(DECISION):
            os.remove(DECISION)
        print("decision effacee")
        return 0
    if a.status:
        return status()
    if not a.skill:
        ap.error("--skill requis (voir tools/skill_select.py --text \"...\")")

    skills = S.load_skills()
    sk = resolve(skills, a.skill)
    if sk is None:
        sk = runtime_skill(a.skill)
    if sk is None:
        print(f"skill inconnu : {a.skill}", file=sys.stderr)
        print("  (ni dans .agents/skills/, ni dans les skills fournis par le runtime)", file=sys.stderr)
        return 2

    # Le gate ne verifiait QUE l'existence d'une decision : `--skill design-critique`
    # sur « supprime un fichier de hook » passait, donc un commit pouvait etre
    # « autorise » par une ceremonie. Un skill dont le score lexical est nul n'a
    # aucun rapport avec la tache : refus, sauf justification explicite.
    justify = getattr(a, "justify", None)
    if a.text and not justify:
        sc, _h, _i = S.score_skill(sk, S.tokens(a.text))
        if sc <= 0:
            near = [e["name"] for _s, e in S.rank(skills, a.text, top=3)] if hasattr(S, "rank") else []
            print(f"refus : '{sk['name']}' ne partage aucun terme avec la tache.")
            if near:
                print(f"  candidats reels : {', '.join(near)}")
            print('  pour passer outre : --justify "pourquoi ce skill malgre tout"')
            return 3

    steps = procedure(sk)
    os.makedirs(os.path.dirname(DECISION), exist_ok=True)
    json.dump({"ts": time.time(), "task": a.text, "skill": sk["name"],
               "kind": sk["kind"], "path": sk.get("file", ""), "steps": steps[:6],
               "justify": justify},
              open(DECISION, "w", encoding="utf-8"), ensure_ascii=False)
    os.makedirs(os.path.dirname(LOG), exist_ok=True)
    with open(LOG, "a", encoding="utf-8") as f:
        f.write(f"{time.strftime('%Y-%m-%dT%H:%M')}\t{a.text[:80]}\t{sk['name']}\t{sk['kind']}\n")
    # Registre SUIVI par git : `.openhands/skills.log` est ignore, donc l'usage
    # mourait a chaque wipe et « 126 jamais choisis » etait toujours vrai.
    try:
        import skill_ledger
        skill_ledger.record(a.text, sk["name"], sk["kind"])
    except Exception as exc:  # le registre ne doit jamais bloquer une application
        print(f"registre d'usage indisponible : {exc}", file=sys.stderr)

    # Si une tache design est active, l'application effective du skill alimente
    # automatiquement son dossier de preuves. Un nom simplement recommande ne suffit pas.
    try:
        import design_evidence as DE
        if os.path.isfile(DE.DEFAULT_PATH):
            rel = os.path.relpath(sk.get("file", ""), DE.ROOT)
            DE.add_event("skill", {"name": sk["name"], "applied": True, "path": rel},
                         root=DE.ROOT)
    except Exception as exc:  # l'application du skill reste possible, le gate échouera fermé
        print(f"preuve design skill non enregistree : {exc}", file=sys.stderr)

    print(f"skill retenu : {sk['name']} [{sk['kind']}]")
    print(f"fichier      : {os.path.relpath(sk.get('file', ''), S.ROOT)}")
    print("procedure :")
    for s in steps:
        print(f"  - {s[:150]}")
    print(f"checklist enregistree ; `git commit` exige une decision de moins de {MAX_AGE // 60} min.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
