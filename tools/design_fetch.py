#!/usr/bin/env python3
"""Aspire une selection de fichiers d'un depot de design, sans cloner le depot.

Un depot de design utile (Apple HIG, jeux d'icones, design systems) pese souvent
plusieurs centaines de Mo, alors qu'on en lit dix pages. Ce script interroge
l'API GitHub, filtre les chemins, telecharge sous plafond de taille, et ecrit un
MANIFESTE qui cite la licence et le commit exact : une reference sans licence ni
sha n'est pas citable.

    python3 tools/design_fetch.py --repo dickwu/apple-design-skill \
        --path references/hig --match "design-principles|accessibility|layout|typography|color|liquid-glass" \
        --dest design/ref/apple-hig

    python3 tools/design_fetch.py --repo owner/name --path icons --ext .svg --max-files 5 --list
    python3 tools/design_fetch.py --selftest
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import os
import re
import sys
import tempfile
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
API = "https://api.github.com"
RAW = "https://raw.githubusercontent.com"
EXTS = (".md", ".json", ".svg", ".txt", ".css", ".kt", ".xml")
MAX_FILE = 400_000
MAX_TOTAL = 4_000_000


def _get(url: str, accept: str = "application/vnd.github+json", cap: int = 1_000_000) -> bytes:
    req = urllib.request.Request(url, headers={
        "Authorization": "Bearer " + os.environ.get("GITHUB_TOKEN", ""),
        "User-Agent": "eartraining-design-fetch",
        "Accept": accept,
    })
    try:
        with urllib.request.urlopen(req, timeout=40) as r:
            data = r.read(cap + 1)
    except urllib.error.HTTPError as exc:
        raise SystemExit("GitHub %s : %s" % (exc.code, url))
    if len(data) > cap:
        raise SystemExit("fichier trop gros (> %d o) : %s" % (cap, url))
    return data


def api(path: str) -> dict:
    return json.loads(_get(API + path).decode("utf-8"))


def select_paths(tree: list[dict], prefix: str = "", pattern: str = "",
                 exts: tuple = EXTS, max_files: int = 20) -> list[dict]:
    rx = re.compile(pattern) if pattern else None
    out = []
    for node in tree:
        if node.get("type") != "blob":
            continue
        path = node.get("path", "")
        if prefix and not path.startswith(prefix.rstrip("/") + "/") and path != prefix:
            continue
        if not path.lower().endswith(exts):
            continue
        if rx and not rx.search(path):
            continue
        out.append({"path": path, "size": int(node.get("size") or 0)})
    out.sort(key=lambda n: n["path"])
    return out[:max_files]


def safe_rel(path: str) -> str:
    rel = path.replace("\\", "/").lstrip("/")
    if ".." in rel.split("/"):
        raise SystemExit("chemin refuse : " + path)
    return rel


def manifest(repo: str, license_name: str, sha: str, branch: str, files: list[dict]) -> str:
    total = sum(f["size"] for f in files)
    lines = ["# " + repo, "",
             "- licence : " + (license_name or "a verifier"),
             "- commit : `" + sha + "` (branche `" + branch + "`)",
             "- aspire le : " + dt.date.today().isoformat(),
             "- fichiers : %d, %.1f Ko" % (len(files), total / 1024.0), "",
             "| fichier | octets | source |", "|---|---|---|"]
    for f in files:
        lines.append("| `%s` | %d | https://github.com/%s/blob/%s/%s |"
                     % (f["path"], f["size"], repo, sha, f["path"]))
    lines += ["", "Regenerer : `python3 tools/design_fetch.py --repo %s --path %s`."
              % (repo, os.path.dirname(files[0]["path"]) if files else ".")]
    return "\n".join(lines) + "\n"


def run(repo: str, prefix: str, pattern: str, dest: str, ext: str,
        max_files: int, force: bool, list_only: bool) -> int:
    meta = api("/repos/" + repo)
    branch = meta.get("default_branch", "main")
    lic = (meta.get("license") or {}).get("spdx_id") or ""
    sha = api("/repos/%s/git/ref/heads/%s" % (repo, branch))["object"]["sha"]
    tree = api("/repos/%s/git/trees/%s?recursive=1" % (repo, sha)).get("tree", [])
    exts = (ext,) if ext else EXTS
    picked = select_paths(tree, prefix, pattern, exts, max_files)
    if not picked:
        print("aucun fichier ne correspond")
        return 1
    if list_only:
        for f in picked:
            print("  %8d  %s" % (f["size"], f["path"]))
        print("%d fichier(s), %.1f Ko" % (len(picked), sum(f["size"] for f in picked) / 1024.0))
        return 0
    dest = dest or os.path.join("design", "ref", repo.split("/")[-1])
    os.makedirs(dest, exist_ok=True)
    written, total = [], 0
    for f in picked:
        rel = safe_rel(f["path"])
        out = os.path.join(dest, rel)
        if os.path.exists(out) and not force:
            written.append(f)
            continue
        if f["size"] > MAX_FILE:
            print("  saute (trop gros) : " + rel)
            continue
        if total + f["size"] > MAX_TOTAL:
            print("  plafond total atteint")
            break
        data = _get("%s/%s/%s/%s" % (RAW, repo, sha, rel), accept="text/plain", cap=MAX_FILE)
        os.makedirs(os.path.dirname(out), exist_ok=True)
        open(out, "wb").write(data)
        written.append(f)
        total += len(data)
    os.makedirs(dest, exist_ok=True)
    open(os.path.join(dest, "MANIFEST.md"), "w", encoding="utf-8").write(
        manifest(repo, lic, sha, branch, written))
    print("%s : %d fichier(s), %.1f Ko -> %s" % (repo, len(written), total / 1024.0,
                                                 os.path.relpath(dest, ROOT)))
    print("manifeste : " + os.path.relpath(os.path.join(dest, "MANIFEST.md"), ROOT))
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

    tree = [
        {"path": "references/hig/color.md", "type": "blob", "size": 1200},
        {"path": "references/hig/layout.md", "type": "blob", "size": 900},
        {"path": "references/hig/buttons.md", "type": "blob", "size": 800},
        {"path": "references/hig/logo.png", "type": "blob", "size": 9000},
        {"path": "README.md", "type": "blob", "size": 400},
        {"path": "references/hig", "type": "tree", "size": 0},
    ]
    sel = select_paths(tree, "references/hig", "", EXTS, 10)
    check("filtre prefixe + extension", [x["path"] for x in sel] == [
        "references/hig/buttons.md", "references/hig/color.md", "references/hig/layout.md"])
    sel = select_paths(tree, "references/hig", "color|layout", EXTS, 1)
    check("filtre motif + plafond", len(sel) == 1 and sel[0]["path"].endswith("color.md"))
    check("refuse la traversee", _raises(lambda: safe_rel("../etc/passwd")))
    m = manifest("o/r", "MIT", "abc123", "main", [{"path": "a/b.md", "size": 10}])
    check("manifeste cite licence + sha", "MIT" in m and "abc123" in m and "a/b.md" in m)
    print("selftest design_fetch : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def _raises(fn) -> bool:
    try:
        fn()
    except SystemExit:
        return True
    return False


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default="")
    ap.add_argument("--path", default="")
    ap.add_argument("--match", default="")
    ap.add_argument("--ext", default="")
    ap.add_argument("--dest", default="")
    ap.add_argument("--max-files", type=int, default=20)
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--force", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if not a.repo:
        ap.print_help()
        return 2
    return run(a.repo, a.path, a.match, a.dest, a.ext, a.max_files, a.force, a.list)


if __name__ == "__main__":
    sys.exit(main())
