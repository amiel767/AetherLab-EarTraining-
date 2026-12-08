"""Extrait les messages UTILISATEUR d'une conversation et les journalise.
Sortie bornee : n'imprime que le compte et les 3 derniers.

    python3 tools/eco_journal.py <CONV_ID> [--conv-only]
"""
import json
import os
import sys
import urllib.request

CID = sys.argv[1]
JOURNAL = os.path.expanduser("~/.openhands/memory/USER_MESSAGES_JOURNAL.md")
os.makedirs(os.path.dirname(JOURNAL), exist_ok=True)
KEY = os.environ.get("OPENHANDS_API_KEY", "")

msgs = []
page = 1
while True:
    url = (f"https://app.all-hands.dev/api/v1/conversation/{CID}/events/search"
           f"?limit=100&page_id={page}")
    req = urllib.request.Request(url, headers={"Authorization": f"Bearer {KEY}"})
    try:
        data = json.load(urllib.request.urlopen(req, timeout=60))
    except Exception as e:
        print(f"arret page {page}: {e}")
        break
    items = data.get("items", []) if isinstance(data, dict) else data
    if not items:
        break
    for ev in items:
        if ev.get("kind") == "MessageEvent" and ev.get("source") == "user":
            txt = (ev.get("llm_message") or {}).get("content") or ev.get("message", "")
            if isinstance(txt, list):
                txt = " ".join(c.get("text", "") for c in txt if isinstance(c, dict))
            ts = ev.get("timestamp", "")
            if txt.strip():
                msgs.append((ts, txt.strip()))
    nxt = data.get("next_page_id") if isinstance(data, dict) else None
    if not nxt:
        break
    page = int(nxt)
    if page > 500:
        break

msgs.sort(key=lambda m: m[0])
print(f"{len(msgs)} messages utilisateur")

header = "# Journal des messages utilisateur (CETTE conversation)\n\n"
if not os.path.exists(JOURNAL):
    with open(JOURNAL, "w") as f:
        f.write(header)
with open(JOURNAL, "a") as f:
    f.write(f"\n## Conversation {CID} — {len(msgs)} messages\n\n")
    for ts, t in msgs:
        f.write(f"- `{ts}` {t}\n")

for ts, t in msgs[-3:]:
    print(f"  {ts}  {t[:90]}")
