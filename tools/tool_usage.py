#!/usr/bin/env python3
"""Usage reel des outils/MCP, suivi par git (`.openhands/tools_usage.tsv`).

L'utilisateur demande que l'agent ne puisse plus travailler « sechement » sans
utiliser les outils disponibles. Une regle ecrite ne se verifie pas ; un registre
si. Le hook `post_tool_use` n'ecrit qu'un outil de la liste MCP/outils lourds
(les appels `terminal`/`file_editor` ne sont pas enregistres : ils ne disent rien
de l'exploration), donc le cout reste un test de chaine bash, sans jq.

    python3 tools/tool_usage.py --record firecrawl_search
    python3 tools/tool_usage.py --summary          # ce que la session a utilise
    python3 tools/tool_usage.py --selftest
"""
import argparse
import os
import sys
import tempfile
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LEDGER = os.path.join(ROOT, ".openhands", "tools_usage.tsv")
HEADER = "# date\ttool\n"
TRACKED = ("firecrawl", "tavily", "deepwiki", "cloudflare", "playwright", "browser",
           "revyl", "ramus_android", "memory", "sequential_thinking", "task_tracker")


def _rows():
    if not os.path.exists(LEDGER):
        return []
    return [l.rstrip("\n").split("\t") for l in open(LEDGER, encoding="utf-8", errors="ignore")
            if l.strip() and not l.startswith("#")]


def record(tool):
    os.makedirs(os.path.dirname(LEDGER), exist_ok=True)
    new = not os.path.exists(LEDGER)
    with open(LEDGER, "a", encoding="utf-8") as f:
        if new:
            f.write(HEADER)
        f.write("%s\t%s\n" % (time.strftime("%Y-%m-%dT%H:%M"), tool))


def summary(today_only=True):
    rows = _rows()
    today = time.strftime("%Y-%m-%d")
    if today_only:
        rows = [r for r in rows if r[0].startswith(today)]
    counts = {}
    for r in rows:
        if len(r) > 1:
            counts[r[1]] = counts.get(r[1], 0) + 1
    return counts


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--record", default="")
    ap.add_argument("--summary", action="store_true")
    ap.add_argument("--all", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        global LEDGER
        keep = LEDGER
        LEDGER = os.path.join(tempfile.mkdtemp(), "t.tsv")
        try:
            assert summary() == {}
            record("firecrawl_search")
            record("memory_search_nodes")
            record("firecrawl_search")
            c = summary()
            assert c == {"firecrawl_search": 2, "memory_search_nodes": 1}, c
            print("selftest 3/3 ok (ecriture, agregat, comptage)")
            return 0
        finally:
            LEDGER = keep
    if a.record:
        record(a.record)
        return 0
    c = summary(today_only=not a.all)
    if not c:
        print("aucun outil MCP enregistre aujourd'hui")
        return 0
    for k, v in sorted(c.items(), key=lambda kv: -kv[1]):
        print("%-24s %d" % (k, v))
    return 0


if __name__ == "__main__":
    sys.exit(main())
