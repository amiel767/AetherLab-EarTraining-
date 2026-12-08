#!/usr/bin/env python3
"""Retrospective executable : la boucle d'apprentissage se ferme par un comptage.

Matt Pocock nomme `retro` le skill qui ameliore l'ENVIRONNEMENT de l'agent, pas le
produit. Ici la retro ne raconte pas la session : elle compte ce qui a echoue, ce
qui a ete appris, ce qui dort encore, et sort un code non nul quand une retro est
due. Sans ce comptage, `lessons.py` ecrit des lecons que personne ne relit et les
skills dormants restent invisibles.

    python3 tools/retro.py                 # ecrit .openhands/memory/retro/AAAA-MM-JJ.md
    python3 tools/retro.py --due           # une ligne, exit 1 si une retro est due
    python3 tools/retro.py --json
    python3 tools/retro.py --selftest
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import re
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import lessons as L  # noqa: E402

ROOT = os.path.dirname(HERE)
MEM = os.path.join(ROOT, ".openhands", "memory")
LESSONS = os.path.join(MEM, "lessons")
RETRO = os.path.join(MEM, "retro")
PLANS = os.path.join(ROOT, ".cache", "orchestrator")
SKILLS = os.path.join(ROOT, ".agents", "skills")
LEDGER = os.path.join(ROOT, ".openhands", "skills_usage.tsv")
INBOX = os.path.join(ROOT, ".openhands", "memory", "inbox.tsv")

# Delais au-dela desquels le silence devient une dette mesurable.
RETRO_EVERY_DAYS = 7
CANDIDATE_STALE_DAYS = 14


def _mtime_days(path: str) -> float:
    return (dt.datetime.now().timestamp() - os.path.getmtime(path)) / 86400.0


def last_retro(retro_dir: str = RETRO) -> tuple[str | None, float | None]:
    if not os.path.isdir(retro_dir):
        return None, None
    files = sorted(f for f in os.listdir(retro_dir) if f.endswith(".md"))
    if not files:
        return None, None
    p = os.path.join(retro_dir, files[-1])
    return files[-1][:-3], _mtime_days(p)


def plan_rows(plans_dir: str = PLANS) -> list[dict]:
    """Echecs et etapes non prouvees, tous plans confondus."""
    rows = []
    if not os.path.isdir(plans_dir):
        return rows
    for name in sorted(os.listdir(plans_dir)):
        p = os.path.join(plans_dir, name, "plan.json")
        if not os.path.isfile(p):
            continue
        try:
            plan = json.load(open(p, encoding="utf-8"))
        except Exception:
            continue
        for s in plan.get("steps", []):
            if s.get("failed") or (s.get("dispatched") and not s.get("applied")):
                rows.append({
                    "task": plan.get("task", "")[:70],
                    "step": s.get("n"),
                    "dimension": s.get("dimension"),
                    "failed": bool(s.get("failed")),
                    "reason": s.get("failure_reason", ""),
                    "applied": bool(s.get("applied")),
                })
    return rows


def skill_triggers(skills_dir: str = SKILLS) -> tuple[int, list[str]]:
    """Un skill sans `triggers` est presque invisible du routeur lexical."""
    total, missing = 0, []
    if not os.path.isdir(skills_dir):
        return 0, []
    for d in sorted(os.listdir(skills_dir)):
        f = os.path.join(skills_dir, d, "SKILL.md")
        if not os.path.isfile(f):
            continue
        total += 1
        head = open(f, encoding="utf-8", errors="ignore").read(3000)
        if not re.search(r"^triggers\s*:", head, re.M):
            missing.append(d)
    return total, missing


def ledger_rows(path: str = LEDGER) -> list[dict]:
    rows = []
    if not os.path.isfile(path):
        return rows
    for line in open(path, encoding="utf-8", errors="ignore"):
        if line.startswith("#") or not line.strip():
            continue
        p = line.rstrip("\n").split("\t")
        if len(p) >= 3:
            rows.append({"date": p[0], "skill": p[1], "kind": p[2],
                         "task": p[3] if len(p) > 3 else ""})
    return rows


def _age_days(iso: str) -> float:
    try:
        return (dt.datetime.now() - dt.datetime.fromisoformat(iso)).total_seconds() / 86400.0
    except Exception:
        return 0.0


def collect(lessons_dir: str = LESSONS, plans_dir: str = PLANS,
            skills_dir: str = SKILLS, ledger: str = LEDGER,
            retro_dir: str = RETRO, full: bool = True) -> dict:
    ls = L.load(lessons_dir)
    by_status: dict[str, int] = {}
    for x in ls:
        by_status[x.get("status", "candidate")] = by_status.get(x.get("status", "candidate"), 0) + 1
    stale = [x for x in ls
             if x.get("status") in ("candidate", "observed")
             and _age_days(x.get("created", "")) >= CANDIDATE_STALE_DAYS]
    plans = plan_rows(plans_dir)
    # `full=False` : le chemin `--due` du hook de session ne doit pas lire 132
    # SKILL.md (mesure : 857 ms de session_start, dont ~500 ms ici).
    total_skills, missing_trig = skill_triggers(skills_dir) if full else (0, [])
    rows = ledger_rows(ledger)
    name, age = last_retro(retro_dir)
    used = {r["skill"] for r in rows}
    dormant = [s for s in os.listdir(skills_dir)
               if os.path.isfile(os.path.join(skills_dir, s, "SKILL.md")) and s not in used] \
        if (full and os.path.isdir(skills_dir)) else []

    inbox = inbox_rows()
    reasons: list[str] = []
    if name is None:
        reasons.append("aucune retro ecrite")
    elif age is not None and age >= RETRO_EVERY_DAYS:
        reasons.append("derniere retro il y a %dj" % int(age))
    if stale:
        reasons.append("%d lecon(s) candidate(s) > %dj" % (len(stale), CANDIDATE_STALE_DAYS))
    if plans:
        reasons.append("%d etape(s) non prouvee(s)" % len(plans))
    if len(inbox) >= 3:
        reasons.append("%d echec(s) non transforme(s) en lecon" % len(inbox))

    return {
        "last_retro": name, "last_retro_age_days": None if age is None else round(age, 1),
        "lessons_total": len(ls), "lessons_by_status": by_status,
        "lessons_stale": [x.get("title") or x["_file"] for x in stale],
        "plan_rows": plans,
        "skills_total": total_skills, "skills_missing_triggers": missing_trig,
        "skills_used": len(used & set(os.listdir(skills_dir))),
        "skills_dormant": len(dormant),
        "applications": len(rows),
        "inbox": inbox[:20], "inbox_count": len(inbox),
        "due": bool(reasons), "due_reasons": reasons,
    }


def inbox_rows(path: str = INBOX) -> list[dict]:
    rows = []
    if not os.path.isfile(path):
        return rows
    for line in open(path, encoding="utf-8", errors="ignore"):
        p = line.rstrip("\n").split("\t")
        if len(p) >= 3:
            rows.append({"ts": p[0], "exit": p[1], "command": p[2],
                         "error": p[3] if len(p) > 3 else ""})
    return rows


def render_report(d: dict) -> str:
    today = dt.date.today().isoformat()
    lines = [f"# Retro {today}", ""]
    if d["due_reasons"]:
        lines.append("**Due :** " + " ; ".join(d["due_reasons"]))
    else:
        lines.append("**Rien de du.**")
    lines += ["", "## Apprentissage", ""]
    lines.append("- lecons : %d (%s)" % (
        d["lessons_total"],
        ", ".join("%s %d" % kv for kv in sorted(d["lessons_by_status"].items())) or "aucune"))
    lines.append("- registre : %d applications, %d/%d skills utilises, %d dormants"
                 % (d["applications"], d["skills_used"], d["skills_total"], d["skills_dormant"]))
    lines.append("- skills sans triggers (invisibles du routeur) : %d/%d"
                 % (len(d["skills_missing_triggers"]), d["skills_total"]))
    lines.append("- boite d'echecs : %d entree(s)" % d.get("inbox_count", 0))
    lines += ["", "## Dette", ""]
    if d["lessons_stale"]:
        lines.append("- lecons a promouvoir ou rejeter : " + ", ".join(d["lessons_stale"][:10]))
    if d["plan_rows"]:
        for r in d["plan_rows"][:10]:
            lines.append("- etape %s (%s) %s : %s" % (
                r["step"], r["dimension"], "echouee" if r["failed"] else "sans preuve",
                r["reason"] or r["task"]))
    if d.get("inbox"):
        for r in d["inbox"][:8]:
            lines.append("- echec exit=%s : %s" % (r["exit"], r["command"][:120]))
    if d["skills_missing_triggers"]:
        lines.append("- ajouter des triggers a : " + ", ".join(d["skills_missing_triggers"][:12]))
    lines += ["", "## Prochaines actions", ""]
    acts = []
    if d["lessons_stale"]:
        acts.append("promouvoir/rejeter les lecons candidates : `python3 tools/lessons.py promote <id> --to validated`")
    if d["plan_rows"]:
        acts.append("fermer les etapes non prouvees : `python3 tools/orchestrate.py --status`")
    if d.get("inbox_count"):
        acts.append("transformer les echecs en lecons : `python3 tools/learn_inbox.py --list`, "
                    "puis `python3 tools/lessons.py add ...`, puis `--drain`")
    if d["skills_missing_triggers"]:
        acts.append("rendre les skills dormants visibles : ajouter `triggers:` a leur frontmatter")
    if d["skills_dormant"]:
        acts.append("rotation : `python3 tools/skill_ledger.py --never-relevant --text '<tache>'`")
    acts.append("mesurer le routeur : `python3 tools/router_stress.py --bench`")
    lines += ["- " + a for a in acts]
    return "\n".join(lines) + "\n"


def write_report(d: dict, retro_dir: str = RETRO) -> str:
    os.makedirs(retro_dir, exist_ok=True)
    p = os.path.join(retro_dir, dt.date.today().isoformat() + ".md")
    with open(p, "w", encoding="utf-8") as f:
        f.write(render_report(d))
    return p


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

    tmp = tempfile.mkdtemp(prefix="retro-selftest-")
    les = os.path.join(tmp, "lessons")
    plans = os.path.join(tmp, "plans")
    skills = os.path.join(tmp, "skills")
    retro = os.path.join(tmp, "retro")
    for p in (les, os.path.join(plans, "2026-01-01-abc"), skills, retro):
        os.makedirs(p, exist_ok=True)
    os.makedirs(os.path.join(skills, "a"), exist_ok=True)
    os.makedirs(os.path.join(skills, "b"), exist_ok=True)
    open(os.path.join(skills, "a", "SKILL.md"), "w").write("---\nname: a\n---\n")
    open(os.path.join(skills, "b", "SKILL.md"), "w").write("---\nname: b\ntriggers: x\n---\n")
    open(os.path.join(les, "2026-01-01-old.md"), "w").write(
        "# Lesson: Old\n\n```yaml\nid: old\ntitle: Old\nstatus: candidate\n"
        "created: 2026-01-01\n```\n\n## Observation\nx\n")
    json.dump({"task": "t", "steps": [{"n": 1, "dimension": "audit", "dispatched": True,
                                      "applied": False, "failed": True, "failure_reason": "boom"}]},
              open(os.path.join(plans, "2026-01-01-abc", "plan.json"), "w"))
    d = collect(les, plans, skills, os.path.join(tmp, "none.tsv"), retro)
    check("aucune retro -> due", d["due"] and "aucune retro" in " ".join(d["due_reasons"]))
    check("echec de plan compte", len(d["plan_rows"]) == 1 and d["plan_rows"][0]["failed"])
    check("lecon candidate perimee", len(d["lessons_stale"]) == 1)
    check("trigger manquant detecte", d["skills_missing_triggers"] == ["a"])
    p = write_report(d, retro)
    txt = open(p, encoding="utf-8").read()
    check("rapport ecrit et datte", os.path.isfile(p) and "# Retro " in txt)
    open(os.path.join(retro, "2099-01-01.md"), "w").write("# Retro\n")
    d2 = collect(les, plans, skills, os.path.join(tmp, "none.tsv"), retro)
    check("retro recente ne supprime pas la dette", d2["due"])
    print("selftest retro : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--due", action="store_true")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    d = collect(full=not a.due)
    if a.due:
        if d["due"]:
            print("retro due (%s)" % " ; ".join(d["due_reasons"]))
            return 1
        return 0
    if a.json:
        print(json.dumps(d, ensure_ascii=False, indent=2))
        return 0
    p = write_report(d)
    print("%s -> %s" % ("retro due" if d["due"] else "retro a jour", os.path.relpath(p, ROOT)))
    if d["due"]:
        print("  " + " ; ".join(d["due_reasons"]))
    return 0


if __name__ == "__main__":
    sys.exit(main())
