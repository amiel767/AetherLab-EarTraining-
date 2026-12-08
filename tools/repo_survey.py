#!/usr/bin/env python3
"""Sillonne des depots GitHub connus et sort une fiche comparable, sur disque.

Le but n'est pas de resumer un README : c'est de repondre, pour chaque projet, a
« qu'est-ce qu'il fait sur la memoire, l'apprentissage et le contexte ? » avec des
chiffres (etoiles, licence, taille, signaux dans le README) et les dossiers reels.
Tout est ecrit dans un fichier ; le terminal n'affiche que la synthese.

    python3 tools/repo_survey.py --repos mem0ai/mem0,letta-ai/letta --out design/research/x.md
    python3 tools/repo_survey.py --selftest
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import re
import sys
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
API = "https://api.github.com"
DEFAULT = ",".join([
    "mem0ai/mem0",
    "letta-ai/letta",
    "langchain-ai/langgraph",
    "microsoft/autogen",
    "crewAIInc/crewAI",
    "openai/openai-agents-python",
    "All-Hands-AI/OpenHands",
    "stanfordnlp/dspy",
])
SIGNALS = ["memory", "remember", "preference", "personaliz", "learn", "reflect",
           "context", "retrieval", "embedding", "profile", "feedback", "session"]


def _get(url: str, accept: str = "application/vnd.github+json", cap: int = 2_000_000) -> bytes:
    req = urllib.request.Request(url, headers={
        "Authorization": "Bearer " + os.environ.get("GITHUB_TOKEN", ""),
        "User-Agent": "eartraining-repo-survey",
        "Accept": accept,
    })
    try:
        with urllib.request.urlopen(req, timeout=40) as r:
            return r.read(cap)
    except urllib.error.HTTPError as exc:
        raise SystemExit("GitHub %s : %s" % (exc.code, url))


def api(path: str) -> dict:
    return json.loads(_get(API + path).decode("utf-8"))


def signals(text: str) -> dict:
    low = text.lower()
    return {k: low.count(k) for k in SIGNALS if low.count(k)}


def top_dirs(entries: list[dict], limit: int = 8) -> list[str]:
    dirs = [e["name"] for e in entries if e.get("type") == "dir"]
    return sorted(dirs)[:limit]


def fetch(repo: str) -> dict:
    meta = api("/repos/" + repo)
    try:
        readme = _get("https://raw.githubusercontent.com/%s/%s/README.md"
                      % (repo, meta.get("default_branch", "main")), "text/plain", 400_000).decode(
                          "utf-8", "ignore")
    except SystemExit:
        readme = ""
    try:
        entries = api("/repos/%s/contents/" % repo)
        if not isinstance(entries, list):
            entries = []
    except SystemExit:
        entries = []
    return {
        "repo": repo,
        "stars": meta.get("stargazers_count"),
        "license": (meta.get("license") or {}).get("spdx_id") or "?",
        "size_kb": meta.get("size"),
        "pushed": (meta.get("pushed_at") or "")[:10],
        "lang": meta.get("language") or "?",
        "dirs": top_dirs(entries),
        "signals": signals(readme),
        "readme": re.sub(r"\s+", " ", readme)[:700],
    }


def render(rows: list[dict], out: str) -> str:
    today = dt.date.today().isoformat()
    lines = ["# Projets d'agents : memoire, apprentissage, contexte (" + today + ")", "",
             "Genere par `python3 tools/repo_survey.py`. Les signaux comptent les occurrences",
             "dans le README : ce sont des indices, pas une mesure d'architecture.", "",
             "| depot | etoiles | licence | taille | langage | dernier push | signaux |",
             "|---|---|---|---|---|---|---|"]
    for r in rows:
        sig = ", ".join("%s %d" % kv for kv in sorted(r["signals"].items(), key=lambda kv: -kv[1])[:5])
        lines.append("| `%s` | %s | %s | %s Ko | %s | %s | %s |"
                     % (r["repo"], r["stars"], r["license"], r["size_kb"], r["lang"], r["pushed"], sig))
    lines.append("")
    for r in rows:
        lines += ["## " + r["repo"], "",
                  "- etoiles : %s ; licence : %s ; %s Ko ; %s ; push %s"
                  % (r["stars"], r["license"], r["size_kb"], r["lang"], r["pushed"]),
                  "- dossiers : " + (", ".join(r["dirs"]) or "?"),
                  "- signaux : " + (", ".join("%s=%d" % kv for kv in sorted(r["signals"].items(),
                                                                             key=lambda kv: -kv[1])) or "aucun"),
                  "- extrait README : " + (r["readme"][:500] or "(vide)"), ""]
    text = "\n".join(lines) + "\n"
    os.makedirs(os.path.dirname(out) or ".", exist_ok=True)
    open(out, "w", encoding="utf-8").write(text)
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

    s = signals("Memory and memory retrieval, user preference, learn from feedback.")
    check("compte les signaux", s.get("memory") == 2 and s.get("preference") == 1)
    check("ignore les mots absents", "embedding" not in s)
    d = top_dirs([{"name": "b", "type": "dir"}, {"name": "a", "type": "dir"},
                  {"name": "f", "type": "file"}])
    check("dossiers tries, fichiers exclus", d == ["a", "b"])
    tmp = os.path.join(ROOT, ".cache", "survey-selftest.md")
    render([{"repo": "o/r", "stars": 1, "license": "MIT", "size_kb": 2, "pushed": "2026-01-01",
             "lang": "Python", "dirs": ["src"], "signals": {"memory": 3}, "readme": "hi"}], tmp)
    txt = open(tmp, encoding="utf-8").read()
    check("rendu contient le depot et la licence", "o/r" in txt and "MIT" in txt)
    os.remove(tmp)
    print("selftest repo_survey : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--repos", default=DEFAULT)
    ap.add_argument("--out", default="design/research/agent-projects.md")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    rows = []
    for repo in [x.strip() for x in a.repos.split(",") if x.strip()]:
        try:
            rows.append(fetch(repo))
            print("  ok  %-38s %s etoiles" % (repo, rows[-1]["stars"]))
        except SystemExit as exc:
            print("  ko  %-38s %s" % (repo, exc))
    out = os.path.join(ROOT, a.out)
    print("fiche -> " + os.path.relpath(render(rows, out), ROOT) + " (%d depots)" % len(rows))
    return 0 if rows else 1


if __name__ == "__main__":
    sys.exit(main())
