#!/usr/bin/env python3
"""Memoire commune aux conversations paralleles : aspirer, trier, promouvoir.

Ce depot est travaille par plusieurs conversations en meme temps. Le wiki est
partage (il est dans git), mais rien n'y entre tant que personne ne lit les
autres conversations. Ce script lit leurs messages utilisateur via l'API Cloud,
en extrait les phrases qui ressemblent a une preference ou une decision, et les
depose dans une boite de candidats. Rien n'entre dans le wiki sans promotion
explicite : une phrase isolee n'est pas un fait.

    python3 tools/conv_memory.py --conv <ID> [--conv <ID>]
    python3 tools/conv_memory.py --from-peek            # dumps locaux, sans reseau
    python3 tools/conv_memory.py --list
    python3 tools/conv_memory.py --promote 3 --scope user --title "..."
    python3 tools/conv_memory.py --drain
    python3 tools/conv_memory.py --selftest
"""
from __future__ import annotations

import argparse
import datetime as dt
import glob
import json
import os
import re
import sys
import urllib.error
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
INBOX = os.path.join(ROOT, ".openhands", "memory", "inbox_conv.jsonl")
PEEK = os.path.join(ROOT, "tools", ".conv_peek")
BASE = "https://app.all-hands.dev/api/v1"

PATTERNS = [
    r"\bje (?:veux|prefere|préfère|souhaite|demande)\b",
    r"\b(?:toujours|jamais|desormais|désormais)\b",
    r"\bne (?:pas|plus|jamais)\b",
    r"\bil faut\b", r"\bon (?:doit|veut)\b",
    r"\b(?:decision|décision|regle|règle|consigne|principe)\b",
    r"\b(?:always|never|must|don't|do not|prefer|from now on|decision|rule)\b",
]
RX = re.compile("|".join(PATTERNS), re.I)


def candidates(text: str, limit: int = 4) -> list[str]:
    out = []
    for sent in re.split(r"(?<=[.!?])\s+|\n+", text):
        s = " ".join(sent.split()).strip()
        if 15 <= len(s) <= 300 and RX.search(s):
            if s not in out:
                out.append(s)
        if len(out) >= limit:
            break
    return out


def _walk(node, found):
    if isinstance(node, dict):
        src = str(node.get("source", "")).lower()
        role = str(node.get("role", "")).lower()
        if src in ("user", "human") or role == "user":
            for k in ("message", "text", "content", "llm_message"):
                v = node.get(k)
                if isinstance(v, str) and v.strip():
                    found.append(v)
                elif isinstance(v, list):
                    for part in v:
                        if isinstance(part, dict) and isinstance(part.get("text"), str):
                            found.append(part["text"])
                elif isinstance(v, dict):
                    _walk(v, found)
        for v in node.values():
            _walk(v, found)
    elif isinstance(node, list):
        for v in node:
            _walk(v, found)


def user_texts(events) -> list[str]:
    found = []
    _walk(events, found)
    seen, out = set(), []
    for t in found:
        t = " ".join(t.split())
        if t and t not in seen:
            seen.add(t)
            out.append(t)
    return out


def fetch_events(conv: str, pages: int = 4) -> list:
    key = os.environ.get("OPENHANDS_API_KEY", "")
    if not key:
        raise SystemExit("OPENHANDS_API_KEY absent : utiliser --from-peek")
    events = []
    page = 0
    # L'API rend {"items": [...], "next_page_id": N} ; page_id est un curseur,
    # pas un numero de page : avancer de 1 en 1 saute des evenements.
    for _ in range(pages):
        url = "%s/conversation/%s/events/search?limit=100&page_id=%d" % (BASE, conv, page)
        req = urllib.request.Request(url, headers={"Authorization": "Bearer " + key,
                                                   "User-Agent": "eartraining-conv-memory"})
        try:
            with urllib.request.urlopen(req, timeout=40) as r:
                data = json.loads(r.read().decode("utf-8"))
        except urllib.error.HTTPError as exc:
            raise SystemExit("API %s sur %s" % (exc.code, conv))
        if isinstance(data, list):
            batch, nxt = data, None
        else:
            batch = data.get("items") or data.get("events") or data.get("data") or []
            nxt = data.get("next_page_id")
        if not batch:
            break
        events.extend(batch)
        if nxt is None:
            break
        page = int(nxt)
    return events


def add(conv: str, text: str, path: str = INBOX) -> bool:
    rows = _rows(path)
    if any(r["text"] == text for r in rows):
        return False
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "a", encoding="utf-8") as f:
        f.write(json.dumps({"ts": dt.datetime.now().isoformat(timespec="seconds"),
                            "conv": conv, "text": text}, ensure_ascii=False) + "\n")
    return True


def _rows(path: str = INBOX) -> list[dict]:
    if not os.path.isfile(path):
        return []
    out = []
    for line in open(path, encoding="utf-8", errors="ignore"):
        try:
            out.append(json.loads(line))
        except Exception:
            pass
    return out


def drain(path: str = INBOX) -> int:
    rows = _rows(path)
    if rows:
        open(path, "w", encoding="utf-8").close()
    return len(rows)


def promote(n: int, scope: str, title: str = "", path: str = INBOX) -> int:
    rows = _rows(path)
    if not (1 <= n <= len(rows)):
        print("index hors bornes (1..%d)" % len(rows))
        return 1
    r = rows[n - 1]
    import memory_wiki as W
    t = title or ("Consigne de la conversation %s" % r["conv"][:8])
    W.add(scope, t, r["text"], "conversation %s, %s" % (r["conv"], r["ts"]),
          "null", "medium", "conversation")
    print("promu -> " + t)
    rows.pop(n - 1)
    open(path, "w", encoding="utf-8").write(
        "".join(json.dumps(x, ensure_ascii=False) + "\n" for x in rows))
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

    ev = [{"source": "user", "message": "Je veux que l'UI soit en anglais. Autre chose."},
          {"source": "assistant", "message": "Compris."},
          {"source": "user", "content": [{"text": "Ne jamais lancer de release sans accord."}]}]
    texts = user_texts(ev)
    check("extrait les messages utilisateur seulement", len(texts) == 2)
    c = candidates("Je veux que l'UI soit en anglais. Il fait beau.")
    check("garde la consigne, jette le reste", c == ["Je veux que l'UI soit en anglais."])
    check("detecte l'anglais", candidates("Always push after each commit.") != [])
    tmp = os.path.join(ROOT, ".cache", "conv-selftest.jsonl")
    if os.path.exists(tmp):
        os.remove(tmp)
    check("ajout", add("c1", "toujours pousser", tmp))
    check("dedup", not add("c1", "toujours pousser", tmp))
    check("drain", drain(tmp) == 1 and _rows(tmp) == [])
    print("selftest conv_memory : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--conv", action="append", default=[])
    ap.add_argument("--pages", type=int, default=8)
    ap.add_argument("--from-peek", action="store_true")
    ap.add_argument("--count", action="store_true")
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--drain", action="store_true")
    ap.add_argument("--promote", type=int, default=0)
    ap.add_argument("--scope", default="user")
    ap.add_argument("--title", default="")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if a.drain:
        print("boite conversations : %d candidat(s) retire(s)" % drain())
        return 0
    if a.promote:
        return promote(a.promote, a.scope, a.title)
    rows = _rows()
    if a.count:
        print(len(rows))
        return 0
    if a.list:
        for i, r in enumerate(rows, 1):
            print("%2d  %s  %s" % (i, r["conv"][:8], r["text"][:120]))
        print("boite conversations : %d candidat(s)" % len(rows))
        return 0
    added = 0
    convs = list(a.conv)
    if a.from_peek:
        for p in glob.glob(os.path.join(PEEK, "*.json")):
            convs.append(os.path.basename(p).split(".")[0])
    for conv in convs:
        if a.from_peek and not a.conv:
            try:
                data = json.load(open(os.path.join(PEEK, conv + ".json"), encoding="utf-8"))
            except Exception:
                continue
        else:
            data = fetch_events(conv, a.pages)
        for text in user_texts(data):
            for cand in candidates(text):
                if add(conv, cand):
                    added += 1
        print("  %s : %d candidat(s)" % (conv[:8], added))
    print("candidats ajoutes : %d ; total %d" % (added, len(_rows())))
    return 0


if __name__ == "__main__":
    sys.exit(main())
