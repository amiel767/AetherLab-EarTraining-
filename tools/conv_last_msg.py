#!/usr/bin/env python3
"""Dernier message d'une conversation Cloud, par pagination ciblee.

`page_id=1` est la page la PLUS ANCIENNE : lire les premieres pages montre le
debut. On saute donc a la fin en suivant `next_page_id` depuis une page haute,
puis on descend jusqu'a la derniere page non vide. Ne garde que le dernier
MessageEvent (agent ou user).

Usage:
    python3 tools/conv_last_msg.py <CID> [--user]
"""
import json
import os
import sys
import urllib.request

API = "https://app.all-hands.dev/api/v1/conversation"


def page(cid: str, pid: int, limit: int = 100) -> tuple[list[dict], int | None]:
    url = f"{API}/{cid}/events/search?limit={limit}&page_id={pid}"
    req = urllib.request.Request(url, headers={
        "Authorization": f"Bearer {os.environ['OPENHANDS_API_KEY']}",
        "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        body = json.loads(r.read().decode())
    if isinstance(body, list):
        return body, None
    return body.get("items", []), body.get("next_page_id")


def text_of(ev: dict) -> str:
    for key in ("llm_message", "message", "value"):
        node = ev.get(key)
        if isinstance(node, dict):
            c = node.get("content")
            if isinstance(c, str) and c.strip():
                return c.strip()
            if isinstance(c, list):
                parts = [b.get("text", "") for b in c if isinstance(b, dict)]
                joined = "\n".join(p for p in parts if p.strip())
                if joined.strip():
                    return joined.strip()
        if isinstance(node, str) and node.strip():
            return node.strip()
    return ""


def main() -> int:
    cid = sys.argv[1]
    want_user = "--user" in sys.argv
    # Saut vers la fin : on part haut et on recule si la page est vide.
    items, nxt = page(cid, 100000)
    if not items:
        lo, hi = 1, 100000
        last_items, last_next = [], None
        while lo <= hi:
            mid = (lo + hi) // 2
            it, nx = page(cid, mid)
            if it:
                last_items, last_next = it, nx
                lo = mid + 1
            else:
                hi = mid - 1
        items, nxt = last_items, last_next
    while nxt:
        it, nx = page(cid, nxt)
        if not it:
            break
        items, nxt = it, nx
    found = None
    for ev in items:
        kind = ev.get("kind") or ev.get("type") or ""
        src = (ev.get("source") or "").lower()
        if want_user and "user" not in src:
            continue
        if kind not in ("MessageEvent", "message"):
            continue
        t = text_of(ev)
        if t:
            found = (ev.get("timestamp", ""), src, t)
    if not found:
        print("aucun message dans la derniere page")
        return 1
    ts, src, t = found
    print(f"--- {src} {ts} ---")
    print(t)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
