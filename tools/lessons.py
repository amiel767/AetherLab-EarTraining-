#!/usr/bin/env python3
"""Registre de lecons executable : ecriture, deduplication, rappel.

Le schema de `.openhands/memory/lessons/LESSON_TEMPLATE.md` existait sans
aucun chemin d'ecriture ni de lecture : la boucle d'apprentissage etait un
document. Ce script la rend executable :

    python3 tools/lessons.py add --title "..." --observation "..." \
        --root-cause "..." --correction "..." --prevention "..." \
        --applies-when "..." --evidence "..."
    python3 tools/lessons.py find "corrige le drone qui clippe"
    python3 tools/lessons.py list
    python3 tools/lessons.py stats
    python3 tools/lessons.py promote <id> --to validated
    python3 tools/lessons.py --selftest

Le rappel reutilise le tokenizer de `tools/skill_select.py` pour que la
selection d'un skill et celle d'une lecon parlent le meme langage.
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import os
import re
import shutil
import sys
import tempfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from skill_select import tokens  # noqa: E402  (tokenizer partage)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STORE = os.path.join(ROOT, ".openhands", "memory", "lessons")
STATUSES = ("candidate", "observed", "validated", "superseded", "rejected")
CONF = ("low", "medium", "high")
SCOPES = ("project", "user", "method", "task")


def slug(text: str) -> str:
    s = re.sub(r"[^a-z0-9]+", "-", text.lower().strip())
    return s.strip("-")[:60] or "lesson"


def fingerprint(title: str, scope: str) -> str:
    return hashlib.sha1(f"{scope}|{slug(title)}".encode()).hexdigest()[:12]


def render(meta: dict, body: dict) -> str:
    fm = "\n".join(f"{k}: {v}" for k, v in meta.items())
    parts = [f"# Lesson: {meta['title']}", "", "```yaml", fm, "```", ""]
    for head, key in (
        ("Observation", "observation"),
        ("Context", "context"),
        ("Evidence", "evidence"),
        ("Root cause", "root_cause"),
        ("Correction", "correction"),
        ("Prevention", "prevention"),
        ("Applies when", "applies_when"),
        ("Does not apply when", "not_applies_when"),
        ("Confidence rationale", "confidence_rationale"),
    ):
        val = body.get(key) or "unknown"
        parts += [f"## {head}", val, ""]
    return "\n".join(parts)


FM = re.compile(r"```yaml\n(.*?)\n```", re.S)


def parse(path: str) -> dict:
    raw = open(path, encoding="utf-8").read()
    m = FM.search(raw)
    meta = {}
    if m:
        for line in m.group(1).splitlines():
            if ":" in line:
                k, v = line.split(":", 1)
                meta[k.strip()] = v.strip()
    meta["_body"] = raw
    sections = {}
    for head, key in (
        ("Observation", "observation"), ("Evidence", "evidence"),
        ("Root cause", "root_cause"), ("Correction", "correction"),
        ("Prevention", "prevention"), ("Applies when", "applies_when"),
        ("Does not apply when", "not_applies_when"),
    ):
        mm = re.search(rf"## {head}\n(.*?)(?=\n## |\Z)", raw, re.S)
        sections[key] = mm.group(1).strip() if mm else ""
    meta["_sections"] = sections
    return meta


def load(store: str = STORE) -> list[dict]:
    if not os.path.isdir(store):
        return []
    out = []
    for name in sorted(os.listdir(store)):
        if not name.endswith(".md") or name in ("README.md", "LESSON_TEMPLATE.md"):
            continue
        item = parse(os.path.join(store, name))
        item["_file"] = name
        out.append(item)
    return out


def score_lesson(les: dict, task_tokens: set[str]) -> tuple[float, list[str]]:
    s = les["_sections"]
    fields = ((les.get("title", ""), 6), (s.get("applies_when", ""), 4),
              (s.get("prevention", ""), 2), (s.get("observation", ""), 2),
              (s.get("root_cause", ""), 1))
    total = 0.0
    hits: list[str] = []
    for text, weight in fields:
        common = task_tokens & tokens(text or "")
        if common:
            total += weight * min(len(common), 3)
            hits.extend(sorted(common))
    if les.get("status") == "validated":
        total *= 1.3
    elif les.get("status") == "rejected":
        total *= 0.2
    return total, sorted(set(hits))


def find(task: str, store: str = STORE, top: int = 3) -> list[tuple[float, dict, list[str]]]:
    tt = tokens(task)
    scored = [(sc, les, hits) for les in load(store)
              for sc, hits in [score_lesson(les, tt)] if sc > 0]
    scored.sort(key=lambda x: -x[0])
    return scored[:top]


def add(args, store: str = STORE) -> int:
    os.makedirs(store, exist_ok=True)
    fp = fingerprint(args.title, args.scope)
    for les in load(store):
        if les.get("fingerprint") == fp:
            print(f"doublon refuse : {les['_file']} (meme titre+scope)")
            print("pour reviser : python3 tools/lessons.py review "
                  f"{les['id']}")
            return 0
    today = dt.date.today().isoformat()
    lid = f"{today}-{slug(args.title)}"
    meta = {
        "id": lid, "title": args.title, "fingerprint": fp,
        "status": args.status, "confidence": args.confidence,
        "scope": args.scope, "source": args.source, "created": today,
        "last_reviewed": today, "supersedes": "null",
        "superseded_by": "null",
    }
    body = {
        "observation": args.observation, "context": args.context,
        "evidence": args.evidence, "root_cause": args.root_cause,
        "correction": args.correction, "prevention": args.prevention,
        "applies_when": args.applies_when,
        "not_applies_when": args.not_applies_when,
        "confidence_rationale": args.confidence_rationale,
    }
    path = os.path.join(store, lid + ".md")
    if os.path.exists(path):
        path = os.path.join(store, f"{lid}-{fp[:6]}.md")
    with open(path, "w", encoding="utf-8") as f:
        f.write(render(meta, body))
    print(f"lecon ecrite : {os.path.relpath(path, ROOT)}")
    print(f"rappel possible : python3 tools/lessons.py find \"<tache>\"")
    return 0


RECALLS = os.path.join(ROOT, ".openhands", "memory", "recalls.tsv")


def recalls(store: str = STORE) -> dict:
    """Compte les rappels par lecon (journal ecrit par hook_context.py)."""
    out = {}
    try:
        for line in open(RECALLS, encoding="utf-8"):
            parts = line.rstrip("\n").split("\t")
            if len(parts) == 2 and parts[1]:
                out[parts[1]] = out.get(parts[1], 0) + 1
    except FileNotFoundError:
        pass
    return out


def promote_by_recall(threshold: int = 3, store: str = STORE) -> int:
    """candidate -> observed apres N rappels : le registre gradue par usage reel."""
    cnt, n = recalls(store), 0
    for les in load(store):
        if les.get("status") == "candidate" and cnt.get(les.get("id", ""), 0) >= threshold:
            set_status(les["id"], "observed", store)
            n += 1
    return n


def set_status(lid: str, to: str, store: str = STORE) -> int:
    needle = slug(lid)
    for les in load(store):
        hay = les.get("id", "") + " " + les["_file"]
        if needle and needle in slug(hay):
            path = os.path.join(store, les["_file"])
            raw = open(path, encoding="utf-8").read()
            today = dt.date.today().isoformat()
            raw = re.sub(r"^status: .*$", f"status: {to}", raw, count=1, flags=re.M)
            raw = re.sub(r"^last_reviewed: .*$", f"last_reviewed: {today}",
                         raw, count=1, flags=re.M)
            open(path, "w", encoding="utf-8").write(raw)
            print(f"{les['_file']} -> {to}")
            return 0
    print(f"introuvable : {lid}")
    return 1


def selftest() -> int:
    tmp = tempfile.mkdtemp(prefix="lessons-selftest-")
    fails = []

    class A:
        pass

    a = A()
    a.title = "Drone qui clippe a la crete de jeu"
    a.scope, a.status, a.confidence = "project", "candidate", "medium"
    a.source, a.context, a.evidence = "selftest", "selftest", "selftest"
    a.observation = "Le drone clippe sur un accord dense."
    a.root_cause = "tanh applique a chaque echantillon."
    a.correction = "Limiteur a genou, lineaire sous 0.8."
    a.prevention = "Mesurer la crete reelle avant de poser un tanh."
    a.applies_when = "Un moteur audio sature sur une crete de jeu normale."
    a.not_applies_when, a.confidence_rationale = "unknown", "unknown"

    add(a, store=tmp)
    with open(os.devnull, "w") as devnull:
        keep, sys.stdout = sys.stdout, devnull
        try:
            add(a, store=tmp)          # doublon
            set_status("Drone", "validated", store=tmp)
            res = find("le drone clippe, corrige la crete", store=tmp)
        finally:
            sys.stdout = keep

    if len(load(tmp)) != 1:
        fails.append("dedup : la lecon doublon a ete ecrite")
    if not res:
        fails.append("rappel : aucune lecon retrouvee")
    elif "drone" not in os.path.basename(res[0][1]["_file"]).lower():
        fails.append("rappel : mauvaise lecon en tete")
    if res and res[0][1].get("status") != "validated":
        fails.append("cycle : le statut n'a pas ete promu")
    empty = find("chiffrement des cles ssh", store=tmp)
    if empty:
        fails.append("precision : une tache hors sujet a rappele une lecon")

    shutil.rmtree(tmp, ignore_errors=True)
    if fails:
        for f in fails:
            print(f"ECHEC {f}")
        return 1
    print("selftest lecons : 4/4 ok (ecriture, dedup, promotion, rappel+precision)")
    return 0


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__,
                                 formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--selftest", action="store_true")
    sub = ap.add_subparsers(dest="cmd")

    a = sub.add_parser("add")
    a.add_argument("--title", required=True)
    a.add_argument("--observation", required=True)
    a.add_argument("--root-cause", default="unknown")
    a.add_argument("--correction", default="unknown")
    a.add_argument("--prevention", default="unknown")
    a.add_argument("--applies-when", default="unknown")
    a.add_argument("--not-applies-when", default="unknown")
    a.add_argument("--evidence", default="unknown")
    a.add_argument("--context", default="unknown")
    a.add_argument("--confidence-rationale", default="unknown")
    a.add_argument("--confidence", choices=CONF, default="medium")
    a.add_argument("--status", choices=STATUSES, default="candidate")
    a.add_argument("--scope", choices=SCOPES, default="project")
    a.add_argument("--source", default="session")

    f = sub.add_parser("find")
    f.add_argument("task")
    f.add_argument("--top", type=int, default=3)

    sub.add_parser("list")
    sp = sub.add_parser("promote-recall")
    sp.add_argument("--threshold", type=int, default=3)
    sub.add_parser("stats")

    p = sub.add_parser("promote")
    p.add_argument("id")
    p.add_argument("--to", choices=STATUSES, default="validated")

    args = ap.parse_args()
    if args.selftest:
        return selftest()
    if args.cmd == "add":
        return add(args)
    if args.cmd == "find":
        res = find(args.task, top=args.top)
        if not res:
            print("aucune lecon applicable")
            return 0
        for sc, les, hits in res:
            print(f"{sc:5.1f}  {les.get('id')}  [{les.get('status')}, "
                  f"{les.get('confidence')}]  {les.get('title')}")
            if hits:
                print(f"       mots : {', '.join(hits[:6])}")
        return 0
    if args.cmd == "list":
        for les in load():
            print(f"{les.get('id'):60s} {les.get('status'):10s} {les.get('confidence')}")
        return 0
    if args.cmd == "promote-recall":
        n = promote_by_recall(args.threshold)
        print(f"{n} lecon(s) promue(s) candidate -> observed (>= {args.threshold} rappels)")
        return 0
    if args.cmd == "stats":
        les = load()
        if not les:
            print("0 lecon")
            return 0
        by = {}
        for x in les:
            by[x.get("status", "?")] = by.get(x.get("status", "?"), 0) + 1
        print(f"{len(les)} lecon(s) : " + ", ".join(f"{k}={v}" for k, v in sorted(by.items())))
        return 0
    if args.cmd == "promote":
        return set_status(args.id, args.to)
    ap.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
