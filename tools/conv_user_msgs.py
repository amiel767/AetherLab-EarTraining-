"""Liste les messages UTILISATEUR d'une conversation Cloud (lecture ponctuelle demandee).

    python3 tools/conv_user_msgs.py <CID> [--tail N]

Le flux brut n'est jamais imprime : on n'affiche que (timestamp, texte). Les pages
sont parcourues en incrementant `page_id` jusqu'a une page vide.
"""
import json
import os
import sys
import urllib.request

CID = sys.argv[1]
TAIL = int(sys.argv[sys.argv.index("--tail") + 1]) if "--tail" in sys.argv else 10
KEY = os.environ["OPENHANDS_API_KEY"]

import concurrent.futures as cf


def fetch(page):
    url = f"https://app.all-hands.dev/api/v1/conversation/{CID}/events/search?limit=100&page_id={page}"
    req = urllib.request.Request(url, headers={"Authorization": f"Bearer {KEY}"})
    try:
        with urllib.request.urlopen(req, timeout=45) as r:
            return page, json.load(r).get("items", [])
    except Exception:
        return page, []


msgs = []
with cf.ThreadPoolExecutor(max_workers=10) as ex:
    for page, items in ex.map(fetch, range(1, 10000, 100)):
        for it in items:
            if it.get("source") == "user":
                lm = it.get("llm_message") or {}
                c = lm.get("content") or []
                if isinstance(c, list):
                    txt = " ".join(p.get("text", "") for p in c if isinstance(p, dict))
                    if txt.strip():
                        msgs.append((it.get("timestamp", ""), txt.strip()))
msgs.sort()

for ts, t in msgs[-TAIL:]:
    print(f"[{ts}] {t}")
