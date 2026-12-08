#!/usr/bin/env python3
"""Affiche le raisonnement enregistre pour une conversation OpenHands.

L'UI web rend `ActionEvent.thought` ; le CoT natif de deepseek est stocke dans
`ActionEvent.responses_reasoning_item.content` (non rendu par l'UI). Cet outil
relit les deux : `thought` (texte visible que l'agent a ecrit avant l'action) et,
avec --raw, le raisonnement natif complet.

    python3 tools/reasoning_show.py [CONV] [-n 8] [--raw] [--json]
    python3 tools/reasoning_show.py --selftest

CONV par defaut : dernier segment 32-hex du cwd, sinon $THINK_CONV.
Cle : $OPENHANDS_API_KEY, sinon ~/.oh_key.
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
import urllib.request
from pathlib import Path

BASE = "https://app.all-hands.dev/api/v1"


def cloud_key() -> str:
    key = os.environ.get("OPENHANDS_API_KEY")
    if key:
        return key
    fallback = Path.home() / ".oh_key"
    if fallback.is_file():
        return fallback.read_text().strip()
    raise SystemExit("no cloud key: set OPENHANDS_API_KEY or ~/.oh_key")


def conversation_id(explicit: str | None) -> str:
    if explicit:
        return explicit
    env = os.environ.get("THINK_CONV")
    if env:
        return env
    for candidate in (Path.cwd(), *Path.cwd().parents):
        if re.fullmatch(r"[0-9a-f]{32}", candidate.name):
            return candidate.name
    raise SystemExit("conversation id: pass CONV or set THINK_CONV")


def _get(path: str, key: str) -> dict:
    req = urllib.request.Request(
        BASE + path, headers={"Authorization": "Bearer " + key, "Accept": "application/json"}
    )
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)


def fetch_events(conv: str, key: str, max_pages: int = 12) -> list[dict]:
    items: list[dict] = []
    page = None
    for _ in range(max_pages):
        q = f"/conversation/{conv}/events/search?limit=100"
        if page:
            q += f"&page_id={page}"
        d = _get(q, key)
        items.extend(d.get("items") or [])
        page = d.get("next_page_id")
        if not page:
            break
    return items


def _text(value) -> str:
    if not value:
        return ""
    if isinstance(value, str):
        return value.strip()
    if isinstance(value, list):
        return "\n".join(t for t in (_text(x) for x in value) if t).strip()
    if isinstance(value, dict):
        return (value.get("text") or _text(value.get("content")) or "").strip()
    return str(value).strip()


def extract(action: dict) -> dict:
    item = action.get("responses_reasoning_item") or {}
    return {
        "ts": (action.get("timestamp") or "")[:19],
        "tool": action.get("tool_name") or "",
        "command": _text((action.get("action") or {}).get("command"))[:120],
        "thought": _text(action.get("thought")) or _text(action.get("reasoning_content")),
        "raw": _text(item.get("content")),
    }


def selftest() -> int:
    a = {
        "timestamp": "2026-12-03T19:34:07",
        "tool_name": "terminal",
        "action": {"command": "ls"},
        "thought": [{"type": "text", "text": "je pense"}],
        "responses_reasoning_item": {"content": ["raw1", "raw2"]},
    }
    r = extract(a)
    assert r["thought"] == "je pense", r
    assert r["raw"] == "raw1\nraw2", r
    assert extract({"thought": [], "reasoning_content": "r"})["thought"] == "r"
    print("selftest 3/3")
    return 0


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("conv", nargs="?")
    ap.add_argument("-n", type=int, default=8, help="dernieres N actions (defaut 8)")
    ap.add_argument("--raw", action="store_true", help="inclure le CoT natif complet")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    args = ap.parse_args()

    if args.selftest:
        return selftest()

    conv = conversation_id(args.conv)
    events = fetch_events(conv, cloud_key())
    acts = [extract(e) for e in events if e.get("kind") == "ActionEvent"]
    acts = [a for a in acts if a["thought"] or a["raw"] or a["tool"]][-max(1, args.n):]

    if args.json:
        print(json.dumps(acts, ensure_ascii=False, indent=1))
        return 0

    print(f"conversation {conv} : {len(acts)} action(s)")
    for a in acts:
        print(f"\n[{a['ts']}] {a['tool']}  {a['command']}")
        if a["thought"]:
            print("  thought  : " + a["thought"].replace("\n", " "))
        if args.raw and a["raw"]:
            print("  reasoning: " + a["raw"].replace("\n", " ")[:3000])
    return 0


if __name__ == "__main__":
    sys.exit(main())
