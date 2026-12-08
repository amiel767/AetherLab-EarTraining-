#!/usr/bin/env python3
"""Mesure le poids du contexte injecte : ce que l'agent lit avant de travailler.

Le rapport technique de DeepSeek V4.1 Flash est explicite : a effort maximal, les
echafaudages les plus fins gagnent (DSH Minimal 72,6 contre Claude Code 69,8 sur
DeepSWE v1.1 ; « nous n'ajoutons aucun prompt systeme experimental »). Un depot qui
injecte 50 000 tokens de consignes avant le premier mot de l'utilisateur dilue
l'attention et coute a chaque tour. Ce script rend ce poids mesurable et opposable.

    python3 tools/scaffold_audit.py
    python3 tools/scaffold_audit.py --json
    python3 tools/scaffold_audit.py --no-hooks      # sans executer les hooks
    python3 tools/scaffold_audit.py --selftest

Estimation : 1 token ~ 4 octets de francais/anglais melange. C'est un ordre de
grandeur, pas un tokenizer ; il sert a comparer avant/apres, pas a facturer.
"""
from __future__ import annotations

import argparse
import glob
import json
import os
import re
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TOK = 4
BUDGET_REPO = 16_000      # fichiers du depot + hook de session
BUDGET_TURN = 700         # injection par message
BUDGET_CATALOG = 15_000   # catalogue de skills/plugins (plateforme)


def toks(n: int) -> int:
    return n // TOK


def _desc(path: str) -> str:
    try:
        t = open(path, encoding="utf-8", errors="ignore").read()
    except OSError:
        return ""
    m = re.search(r"^description:\s*(.*)$", t, re.M)
    return m.group(1) if m else ""


def inventory(root: str = ROOT) -> list[dict]:
    rows = []
    for name in ("AGENTS.md", ".openhands/memory/MEMORY.md", "docs/GLOSSARY.md"):
        p = os.path.join(root, name)
        if os.path.isfile(p):
            rows.append({"item": name, "bytes": os.path.getsize(p), "kind": "fichier"})
    cat = sum(len(_desc(p)) for p in glob.glob(os.path.join(root, ".agents/skills/*/SKILL.md")))
    rows.append({"item": "catalogue skills (descriptions)", "bytes": cat, "kind": "systeme"})
    plug = 0
    for pat in ("plugins/*/agents/*.md", "plugins/*/commands/*.md"):
        for p in glob.glob(os.path.join(root, pat)):
            plug += len(_desc(p))
    rows.append({"item": "catalogue plugins (descriptions)", "bytes": plug, "kind": "systeme"})
    return rows


def hooks(root: str = ROOT) -> list[dict]:
    out = []
    for label, script, payload, kind in (
        ("hook session_start", ".openhands/hooks/session_start.sh", "{}", "session"),
        ("hook skill_hint", ".openhands/hooks/skill_hint.sh",
         '{"prompt":"corrige le son du drone"}', "tour"),
    ):
        p = os.path.join(root, script)
        if not os.path.isfile(p):
            continue
        try:
            r = subprocess.run(["bash", p], input=payload, capture_output=True,
                               text=True, timeout=20, cwd=root)
            out.append({"item": label, "bytes": len(r.stdout), "kind": kind})
        except Exception:
            pass
    return out


def report(rows: list[dict]) -> tuple[list[str], bool]:
    repo = sum(r["bytes"] for r in rows
               if r["kind"] in ("fichier", "session") and not r["item"].startswith("catalogue"))
    turn = sum(r["bytes"] for r in rows if r["kind"] == "tour")
    cat = sum(r["bytes"] for r in rows if r["item"].startswith("catalogue"))
    lines = ["%-34s %9s %8s  %s" % ("poste", "octets", "~tokens", "type")]
    for r in sorted(rows, key=lambda x: -x["bytes"]):
        lines.append("%-34s %9d %8d  %s" % (r["item"], r["bytes"], toks(r["bytes"]), r["kind"]))
    lines.append("%-34s %9d %8d  depot (budget %d)" % ("TOTAL depot", repo, toks(repo), BUDGET_REPO))
    lines.append("%-34s %9d %8d  plateforme (budget %d)" % ("TOTAL catalogue", cat, toks(cat), BUDGET_CATALOG))
    lines.append("%-34s %9d %8d  par tour" % ("TOTAL par tour", turn, toks(turn)))
    over = []
    if toks(repo) > BUDGET_REPO:
        over.append("depot %d > %d tokens" % (toks(repo), BUDGET_REPO))
    if toks(turn) > BUDGET_TURN:
        over.append("par tour %d > %d tokens" % (toks(turn), BUDGET_TURN))
    if toks(cat) > BUDGET_CATALOG:
        over.append("catalogue %d > %d tokens" % (toks(cat), BUDGET_CATALOG))
    lines.append("verdict : " + ("OK" if not over else "DEPASSE — " + " ; ".join(over)))
    return lines, not over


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

    check("4 octets = 1 token", toks(4000) == 1000)
    rows = [{"item": "a", "bytes": 8000, "kind": "fichier"},
            {"item": "b", "bytes": 200, "kind": "tour"}]
    lines, okv = report(rows)
    check("somme depot", any("TOTAL depot" in l and "8000" in l for l in lines))
    check("verdict OK sous budget", okv)
    rows = [{"item": "a", "bytes": 400_000, "kind": "fichier"}]
    lines, okv = report(rows)
    check("verdict DEPASSE au-dela", not okv and "DEPASSE" in lines[-1])
    print("selftest scaffold_audit : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--no-hooks", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    rows = inventory()
    if not a.no_hooks:
        rows += hooks()
    if a.json:
        repo = sum(r["bytes"] for r in rows
                   if r["kind"] in ("fichier", "session") and not r["item"].startswith("catalogue"))
        turn = sum(r["bytes"] for r in rows if r["kind"] == "tour")
        print(json.dumps({"repo_tokens": toks(repo), "turn_tokens": toks(turn),
                          "rows": rows}, ensure_ascii=False))
        return 0
    lines, ok = report(rows)
    print("\n".join(lines))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
