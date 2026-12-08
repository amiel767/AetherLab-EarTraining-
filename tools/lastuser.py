"""Messages utilisateur recents (dedupliques), du plus recent au plus ancien.

Usage: python3 tools/lastuser.py <CONV_ID> [n] [maxpage]
"""
import json
import os
import sys
import urllib.request

cid = sys.argv[1]
n = int(sys.argv[2]) if len(sys.argv) > 2 else 4
maxpage = int(sys.argv[3]) if len(sys.argv) > 3 else 5
key = os.environ.get("OPENHANDS_API_KEY", "")


def get(page_id):
    url = (f"https://app.all-hands.dev/api/v1/conversation/{cid}/events/search"
           f"?limit=100&page_id={page_id}")
    req = urllib.request.Request(url, headers={"Authorization": f"Bearer {key}"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.load(r)


def text(e):
    m = e.get("llm_message") or {}
    c = m.get("content")
    if isinstance(c, list):
        return " ".join(x.get("text", "") for x in c if isinstance(x, dict))
    return c or ""


out = []
for page in range(1, maxpage + 1):
    try:
        d = get(page)
    except Exception as e:
        print("stop page", page, e)
        break
    items = d if isinstance(d, list) else (d.get("events") or d.get("items") or [])
    for e in items:
        if (e.get("llm_message") or {}).get("role") != "user":
            continue
        t = text(e).strip()
        if t:
            out.append((e.get("timestamp"), t))

uniq = []
seen_txt = set()
for ts, t in out:
    if t in seen_txt:
        continue
    seen_txt.add(t)
    uniq.append((ts, t))

for ts, t in uniq[:n]:
    print("=" * 60)
    print(ts)
    print(t)
