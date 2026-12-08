#!/usr/bin/env python3
"""Sous-agent LLM : deleguer une tache a une conversation OpenHands separee.

Pourquoi ce chemin et pas un appel `litellm` local : ce sandbox n'a **aucune** cle LLM
(`env` ne contient ni `LLM_API_KEY`, ni `OPENAI_API_KEY`, ni `ANTHROPIC_API_KEY`, et
`openhands`/`litellm`/`openai` ne sont pas installes). Il a en revanche
`OPENHANDS_API_KEY`, qui cree une conversation Cloud : **son** sandbox, **son** modele,
**son** contexte. C'est un vrai sous-agent LLM, provisionne par la plateforme.

    python3 tools/subagent.py --check
    python3 tools/subagent.py --ask 'Reponds exactement: SUBAGENT OK'
    python3 tools/subagent.py --ask 'Audite ce fichier...' --repo amiel767/AetherLab-EarTraining- --wait 600
    python3 tools/subagent.py --list
    python3 tools/subagent.py --follow <id> --msg 'question de suivi'   # discuter / contester
    python3 tools/subagent.py --stop <id>                               # stopper une tache
    python3 tools/subagent.py --selftest

Cout : une conversation = un sandbox (facture). L'outil refuse de demarrer au-dela de
`MAX_RUNNING` conversations actives et n'est jamais lance implicitement.
"""
import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.request

BASE = os.environ.get("OPENHANDS_BASE_URL", "https://app.all-hands.dev")
KEY = os.environ.get("OPENHANDS_CLOUD_API_KEY") or os.environ.get("OPENHANDS_API_KEY") or ""
MAX_RUNNING = 5


def api(path, method="GET", body=None, timeout=60):
    # La plateforme n'injecte un secret que si son NOM apparait dans la commande :
    # `python3 tools/subagent.py --check` seul part donc sans cle (401 mesure le
    # 2026-11-27). On echoue ici avec un message utile plutot qu'un 401 opaque.
    if not KEY:
        raise RuntimeError("OPENHANDS_API_KEY absent de l'environnement : relancer la "
                           "commande en nommant la cle (ex. OPENHANDS_API_KEY=$OPENHANDS_API_KEY …)")
    url = BASE.rstrip("/") + path
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Authorization", "Bearer " + KEY)
    req.add_header("Accept", "application/json")
    if data:
        req.add_header("Content-Type", "application/json")
    with urllib.request.urlopen(req, timeout=timeout) as r:
        raw = r.read().decode("utf-8", "replace")
    return json.loads(raw) if raw.strip() else {}


def _items(r):
    """Les endpoints V1 rendent tantot une liste, tantot {'items': [...]}, tantot l'objet."""
    if isinstance(r, list):
        return r
    if isinstance(r, dict):
        if isinstance(r.get("items"), list):
            return r["items"]
        return [r] if (r.get("id") or r.get("app_conversation_id")) else []
    return []


def running_count():
    items = _items(api("/api/v1/app-conversations/search?limit=50"))
    return sum(1 for i in items if i.get("execution_status") == "running"), len(items)


def text_of(message):
    """Un message d'evenement peut arriver sous plusieurs formes selon la version."""
    if isinstance(message, str):
        return message
    if isinstance(message, dict):
        content = message.get("content")
        if isinstance(content, str):
            return content
        if isinstance(content, list):
            return "\n".join(
                c.get("text", "") if isinstance(c, dict) else str(c) for c in content).strip()
    return ""


def all_events(conv_id, limit=100, max_pages=40):
    """Tous les evenements, en suivant `next_page_id`.

    `events/search` rend la PREMIERE page : sur une conversation longue, le message
    final est au-dela. Mesure 2026-12-07 : page 1 = 85 s d'une session de 30 min,
    `next_page_id`=100, et --read annoncait '(aucun message)'.
    """
    items, page = [], None
    for _ in range(max_pages):
        q = "/api/v1/conversation/%s/events/search?limit=%d" % (conv_id, limit)
        if page not in (None, "", 0):
            q += "&page_id=%s" % page
        r = api(q)
        items.extend(_items(r))
        page = r.get("next_page_id") if isinstance(r, dict) else None
        if page in (None, "", 0):
            break
    return items


def final_message(events):
    """Dernier message de l'assistant, quelle que soit la cle utilisee par la version."""
    for e in reversed(events or []):
        if e.get("source") not in ("assistant", "agent"):
            continue
        for key in ("message", "llm_message", "content", "text"):
            t = text_of(e.get(key))
            if t.strip():
                return t.strip()
    return ""


def start(prompt, repo=None, branch=None, title=None):
    body = {"initial_message": {"content": [{"type": "text", "text": prompt}]}}
    if repo:
        body["selected_repository"] = repo
    if branch:
        body["selected_branch"] = branch
    if title:
        body["title"] = title
    return api("/api/v1/app-conversations", "POST", body, timeout=120)


def wait_ready(start_task_id, timeout=300):
    t0 = time.time()
    while time.time() - t0 < timeout:
        for it in _items(api("/api/v1/app-conversations/start-tasks?ids=" + start_task_id)):
            if it.get("app_conversation_id"):
                return it["app_conversation_id"], it.get("status")
            if it.get("status") in ("ERROR", "FAILED", "CANCELLED"):
                raise RuntimeError("demarrage echoue : %s" % it.get("status"))
        time.sleep(5)
    raise TimeoutError("start-task pas prete apres %ds" % timeout)


def wait_finish(conv_id, wait=300, poll=10):
    """Attend la fin et rend (statut, dernier message)."""
    t0 = time.time()
    last = ""
    while True:
        rec = (_items(api("/api/v1/app-conversations?ids=" + conv_id)) or [{}])[0]
        status = rec.get("execution_status") or rec.get("sandbox_status") or "?"
        last = final_message(all_events(conv_id)) or last
        if status in ("finished", "stopped", "error", "failed") or time.time() - t0 > wait:
            return status, last
        time.sleep(poll)


def message_body(text, run=True):
    """Corps de POST /api/conversations/{id}/events (schema SendMessageRequest)."""
    return {"role": "user", "content": [{"type": "text", "text": text}], "run": run}


def agent_base(conversation_url):
    return conversation_url.rsplit("/api/conversations", 1)[0]


def agent_conn(conv_id):
    """Rend (base_url, session_api_key) du sandbox d'une conversation."""
    rec = (_items(api("/api/v1/app-conversations?ids=" + conv_id)) or [{}])[0]
    url = rec.get("conversation_url") or ""
    key = rec.get("session_api_key") or ""
    if not url or not key:
        raise RuntimeError("conversation %s sans conversation_url/session_api_key "
                           "(sandbox arrete ?)" % conv_id)
    return agent_base(url), key


def agent_api(base, key, path, method="GET", body=None, timeout=60):
    """Appel direct au sandbox (agent-server) : auth par X-Session-API-Key."""
    url = base.rstrip("/") + path
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("X-Session-API-Key", key)
    req.add_header("Accept", "application/json")
    if data:
        req.add_header("Content-Type", "application/json")
    with urllib.request.urlopen(req, timeout=timeout) as r:
        raw = r.read().decode("utf-8", "replace")
    return json.loads(raw) if raw.strip() else {}


def cmd_follow(a):
    """Discuter / contester : envoie un message dans la conversation et lit la reponse."""
    base, key = agent_conn(a.follow)
    agent_api(base, key, "/api/conversations/%s/events" % a.follow, "POST",
              message_body(a.msg, run=True), timeout=120)
    print("message envoye a %s" % a.follow)
    status, last = wait_finish(a.follow, a.wait)
    print("statut       : %s" % status)
    print("--- reponse du sous-agent ---")
    print(last or "(aucun message assistant)")
    return 0 if last else 1


def cmd_stop(conv_id):
    """Stopper une tache : interrompt l'execution, puis met le sandbox en pause."""
    base, key = agent_conn(conv_id)
    done = []
    for path in ("/api/conversations/%s/interrupt" % conv_id,
                 "/api/conversations/%s/pause" % conv_id):
        name = path.rsplit("/", 1)[-1]
        try:
            agent_api(base, key, path, "POST", timeout=60)
            done.append(name)
        except Exception as e:  # 409 si rien ne tourne : on le rapporte sans planter
            done.append("%s:%s" % (name, getattr(e, "code", str(e)[:40])))
    rec = (_items(api("/api/v1/app-conversations?ids=" + conv_id)) or [{}])[0]
    print("stop         : %s" % ", ".join(done))
    print("statut       : %s" % (rec.get("execution_status") or rec.get("sandbox_status") or "?"))
    return 0


def cmd_read(conv_id):
    rec = (_items(api("/api/v1/app-conversations?ids=" + conv_id)) or [{}])[0]
    print("statut : %s" % (rec.get("execution_status") or rec.get("sandbox_status") or "?"))
    print("titre  : %s" % (rec.get("title") or ""))
    print("ui     : %s/canvas/conversations/%s" % (BASE.rstrip("/"), conv_id))
    ev = all_events(conv_id)
    print("evenements : %d" % len(ev))
    msg = final_message(ev)
    print("--- dernier message assistant ---")
    print(msg or "(aucun)")
    return 0 if msg else 1


def cmd_check():
    me = api("/api/v1/users/me")
    run, total = running_count()
    print("auth         : ok (%s)" % ("cle presente" if KEY else "AUCUNE CLE"))
    print("compte       : %s" % (me.get("email") or me.get("id") or "?"))
    print("conversations: %d recentes, %d en cours (plafond %d)" % (total, run, MAX_RUNNING))
    return 0


def cmd_list():
    items = _items(api("/api/v1/app-conversations/search?limit=15"))
    for i in items:
        print("%-38s %-10s %s" % (i.get("id", "")[:36], i.get("execution_status", "?"),
                                  (i.get("title") or "")[:60]))
    return 0


def cmd_ask(a):
    if not KEY:
        print("Aucune cle OPENHANDS_API_KEY : delegation impossible.", file=sys.stderr)
        return 2
    run, _ = running_count()
    if run >= MAX_RUNNING:
        print("%d conversations actives (plafond %d) : attendre avant d'en lancer une."
              % (run, MAX_RUNNING), file=sys.stderr)
        return 3
    r = start(a.ask, a.repo, a.branch, a.title or a.ask[:60])
    cid = r.get("app_conversation_id")
    if not cid:
        cid, st = wait_ready(r.get("id") or r.get("start_task_id"), a.start_timeout)
        print("start-task   : %s -> %s" % (st, cid))
    else:
        print("conversation : %s" % cid)
    print("ui           : %s/canvas/conversations/%s" % (BASE.rstrip("/"), cid))
    status, last = wait_finish(cid, a.wait)
    print("statut       : %s" % status)
    print("--- reponse du sous-agent ---")
    print(last or "(aucun message assistant dans les evenements lus)")
    return 0 if last else 1


def selftest():
    ev = [
        {"source": "user", "message": {"content": [{"text": "question"}]}},
        {"source": "assistant", "message": {"content": [{"text": "premiere"}]}},
        {"source": "assistant", "llm_message": {"content": [{"type": "text", "text": "finale"}]}},
    ]
    assert final_message(ev) == "finale", final_message(ev)
    assert final_message([{"source": "assistant", "content": "brut"}]) == "brut"
    assert final_message([]) == ""
    assert text_of({"content": "x"}) == "x"
    assert message_body("x") == {"role": "user",
                                 "content": [{"type": "text", "text": "x"}], "run": True}
    assert message_body("x", run=False)["run"] is False
    assert agent_base("https://h/api/conversations/abc") == "https://h"
    print("selftest 7/7 ok (extraction multi-formes, dernier message, vide, texte brut, "
          "corps de message, base sandbox)")
    return 0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--ask")
    ap.add_argument("--repo")
    ap.add_argument("--branch")
    ap.add_argument("--title")
    ap.add_argument("--wait", type=int, default=300)
    ap.add_argument("--start-timeout", type=int, default=300)
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--read", metavar="CONV_ID")
    ap.add_argument("--follow", metavar="CONV_ID")
    ap.add_argument("--msg")
    ap.add_argument("--stop", metavar="CONV_ID")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if a.check:
        return cmd_check()
    if a.list:
        return cmd_list()
    if a.read:
        return cmd_read(a.read)
    if a.follow:
        if not a.msg:
            print("--follow exige --msg '<texte>'", file=sys.stderr)
            return 2
        return cmd_follow(a)
    if a.stop:
        return cmd_stop(a.stop)
    if a.ask:
        return cmd_ask(a)
    ap.print_help()
    return 2


if __name__ == "__main__":
    sys.exit(main())
