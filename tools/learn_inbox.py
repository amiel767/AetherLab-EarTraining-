#!/usr/bin/env python3
"""Boite de reception des echecs : ce qui n'a pas marche attend une lecon.

Le hook `post_tool_use` (`tool_ledger.sh`) y depose chaque commande qui sort en
code non nul. Sans cette boite, un echec ne laisse qu'une trace dans le
transcript, que personne ne relit : l'agent ne peut pas apprendre de ses propres
erreurs. `tools/retro.py` compte la dette, `tools/lessons.py` la transforme.

Format : TSV `date ISO \\t exit \\t commande (200 car.) \\t sortie (200 car.)`.

    python3 tools/learn_inbox.py --count
    python3 tools/learn_inbox.py --list --limit 10
    python3 tools/learn_inbox.py --drain          # marque tout comme traite
    python3 tools/learn_inbox.py --selftest
"""
from __future__ import annotations

import argparse
import datetime as dt
import os
import shutil
import sys
import tempfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
INBOX = os.path.join(ROOT, ".openhands", "memory", "inbox.tsv")
DONE = os.path.join(ROOT, ".openhands", "memory", "inbox.done.tsv")


def _rows(path: str = INBOX) -> list[dict]:
    rows = []
    if not os.path.isfile(path):
        return rows
    for line in open(path, encoding="utf-8", errors="ignore"):
        p = line.rstrip("\n").split("\t")
        if len(p) >= 3:
            rows.append({"ts": p[0], "exit": p[1], "command": p[2],
                         "error": p[3] if len(p) > 3 else ""})
    return rows


def add(exit_code: str, command: str, error: str = "", path: str = INBOX) -> bool:
    command = " ".join(command.split())[:200]
    error = " ".join(error.split())[-200:]
    rows = _rows(path)
    if rows and rows[-1]["command"] == command and rows[-1]["exit"] == str(exit_code):
        return False
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "a", encoding="utf-8") as f:
        f.write("%s\t%s\t%s\t%s\n" % (dt.datetime.now().isoformat(timespec="seconds"),
                                      exit_code, command, error))
    return True


def drain(path: str = INBOX, done: str = DONE) -> int:
    n = len(_rows(path))
    if n == 0:
        return 0
    os.makedirs(os.path.dirname(done), exist_ok=True)
    with open(done, "a", encoding="utf-8") as f:
        with open(path, encoding="utf-8", errors="ignore") as src:
            f.write(src.read())
    open(path, "w", encoding="utf-8").close()
    return n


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

    tmp = tempfile.mkdtemp(prefix="inbox-selftest-")
    try:
        p = os.path.join(tmp, "inbox.tsv")
        check("ajout", add("2", "python3 tools/x.py", "Traceback ...", p))
        check("dedup de la meme erreur", not add("2", "python3 tools/x.py", "Traceback ...", p))
        check("comptage", len(_rows(p)) == 1)
        check("drain vide la boite", drain(p, os.path.join(tmp, "done.tsv")) == 1
              and len(_rows(p)) == 0)
    finally:
        shutil.rmtree(tmp, ignore_errors=True)
    print("selftest inbox : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--add", action="store_true")
    ap.add_argument("--exit", default="1")
    ap.add_argument("--command", default="")
    ap.add_argument("--error", default="")
    ap.add_argument("--count", action="store_true")
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--limit", type=int, default=20)
    ap.add_argument("--drain", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if a.add:
        add(a.exit, a.command, a.error)
        return 0
    if a.drain:
        print("inbox : %d echec(s) marque(s) traite(s)" % drain())
        return 0
    rows = _rows()
    if a.count:
        print(len(rows))
        return 0
    if a.list:
        for r in rows[max(0, len(rows) - a.limit):]:
            print("%s  exit=%s  %s" % (r["ts"], r["exit"], r["command"]))
        print("inbox : %d echec(s)" % len(rows))
        return 0
    print("inbox : %d echec(s) ; --list, --drain, --count" % len(rows))
    return 0


if __name__ == "__main__":
    sys.exit(main())
