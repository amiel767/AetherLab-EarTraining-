"""Lit les messages UTILISATEUR depuis le store local d'une conversation
(`/workspace/conversations/<cid>/events/`), les journalise hors du depot, et
n'imprime que le compte + les N derniers. Aucun reseau.

    python3 tools/user_msgs.py <CID> [N=6]
"""
import glob
import json
import os
import re
import sys

CID = sys.argv[1]
N = int(sys.argv[2]) if len(sys.argv) > 2 else 6
STORE = f"/workspace/conversations/{CID}/events"
JOURNAL = os.path.expanduser("~/.openhands/memory/USER_MESSAGES_JOURNAL.md")
os.makedirs(os.path.dirname(JOURNAL), exist_ok=True)

rows = []
for p in glob.glob(f"{STORE}/event-*.json"):
    seq = int(re.search(r"event-(\d+)-", p).group(1))
    try:
        ev = json.load(open(p))
    except Exception:
        continue
    if ev.get("kind") != "MessageEvent" or ev.get("source") != "user":
        continue
    c = (ev.get("llm_message") or {}).get("content")
    if isinstance(c, list):
        c = " ".join(x.get("text", "") for x in c if isinstance(x, dict))
    if c and c.strip():
        rows.append((seq, ev.get("timestamp", ""), c.strip()))

rows.sort()
print(f"{len(rows)} messages utilisateur")
with open(JOURNAL, "a") as f:
    f.write(f"\n## Conversation {CID} — {len(rows)} messages (store local)\n\n")
    for seq, ts, t in rows:
        one = t.replace("\n", " ")
        f.write(f"- `{ts}` {one}\n")

for seq, ts, t in rows[-N:]:
    print(f"  [{seq:5d}] {ts[:19]}  {t[:100].replace(chr(10),' ')}")
