#!/usr/bin/env python3
"""Lit la FIN d'une conversation OpenHands Cloud sans tirer tout le flux.

`eco.py` repagine depuis le debut (jusqu'a ~90 Mo) et declenche le rate-limit.
Ici on saute directement a un offset connu (`page_id` = decalage d'evenements) et
on ne lit que les derniers lots. Sortie filtree : un bloc par message.

Usage :
    python3 tools/conv_tail.py <cid> --from 14400        # a partir de l'offset
    python3 tools/conv_tail.py <cid> --from 14400 --user # messages utilisateur seuls
"""
from __future__ import annotations

import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.request

API = "https://app.all-hands.dev/api/v1/conversation"


def token() -> str:
    t = os.environ.get("OPENHANDS_API_KEY", "")
    if not t:
        sys.exit("OPENHANDS_API_KEY absent")
    return t


def fetch(cid: str, offset: int, limit: int = 100) -> tuple[list[dict], int | None]:
    hdr = {"Authorization": f"Bearer {token()}", "Accept": "application/json"}
    url = f"{API}/{cid}/events/search?limit={limit}&page_id={offset}"
    req = urllib.request.Request(url, headers=hdr)
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req, timeout=45) as r:
                body = json.loads(r.read().decode())
            items = body if isinstance(body, list) else body.get("items", body.get("events", []))
            nxt = body.get("next_page_id") if isinstance(body, dict) else None
            try:
                nxt = int(nxt)
            except (TypeError, ValueError):
                nxt = None
            return items, nxt
        except urllib.error.HTTPError as e:
            if e.code == 429:
                time.sleep(2.0 * (attempt + 1))
                continue
            if e.code in (401, 403):
                sys.exit(f"HTTP {e.code} : jeton refuse (expire ?)")
            raise
    return [], None


def blocks(x) -> str:
    if isinstance(x, str):
        return x
    if isinstance(x, list):
        return " ".join(blocks(i) for i in x)
    if isinstance(x, dict):
        for k in ("text", "content", "value"):
            if k in x:
                return blocks(x[k])
        return " ".join(blocks(v) for v in x.values())
    return str(x)


def msg_text(ev: dict) -> str:
    v = ev.get("llm_message")
    if isinstance(v, dict):
        if "content" in v:
            return blocks(v["content"]).strip()
        if "text" in v:
            return blocks(v["text"]).strip()
    return ""


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("cid")
    ap.add_argument("--from", dest="start", type=int, default=0)
    ap.add_argument("--user", action="store_true")
    ap.add_argument("--chars", type=int, default=4000)
    a = ap.parse_args()

    offset = a.start
    seen = 0
    last_agent = ""
    last_user = ""
    while True:
        items, nxt = fetch(a.cid, offset)
        if not items:
            break
        seen += len(items)
        for ev in items:
            src = ev.get("source")
            kind = str(ev.get("kind") or ev.get("event") or ev.get("type") or "")
            if "Message" in kind:
                t = msg_text(ev)
                if t:
                    if src == "user":
                        last_user = t
                        if a.user:
                            print(f"[USER] {t[:a.chars]}\n")
                    elif src == "agent":
                        last_agent = t
        if nxt is None or nxt <= offset:
            break
        offset = nxt
        if seen > 4000:
            break
    if not a.user:
        print(f"--- {seen} evenements lus depuis l'offset {a.start} ---")
        if last_user:
            print(f"\n[USER]\n{last_user[:a.chars]}")
        if last_agent:
            print(f"\n[AGENT]\n{last_agent[:a.chars]}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
