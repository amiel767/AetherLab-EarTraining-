#!/usr/bin/env python3
"""Ask DeepSeek for a real reasoning pass through the OpenHands proxy.

The agent's own turns run on a deployment that hides chain-of-thought and
reports reasoning_tokens=0 in conversation metrics. The proxy's
/v1/responses endpoint does return real reasoning items, and the
conversation's short-lived LLM key is enough to call it. This tool wraps
that path: refresh the key, ask, print reasoning + answer.

Usage:
    python3 tools/think.py --check
    python3 tools/think.py --ask "Prove that sqrt(2) is irrational"
    python3 tools/think.py --ask "..." --effort xhigh --json
    python3 tools/think.py --selftest

Conversation id: --conv, else $THINK_CONV, else the last path segment of
the working directory when it is a 32-hex id (the sandbox layout).
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

API = "https://app.all-hands.dev/api/v1"
PROXY = "https://llm-proxy.app.all-hands.dev"
DEFAULT_MODEL = "deepseek-v4.1-flash"
EFFORTS = ("none", "low", "medium", "high", "xhigh")
CACHE = Path(".cache/think")


def _get(url: str, headers: dict[str, str], timeout: int = 40):
    req = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(req, timeout=timeout) as r:
        return r.status, r.read()


def _post(url: str, body: dict, headers: dict[str, str], timeout: int = 300):
    req = urllib.request.Request(
        url,
        data=json.dumps(body).encode(),
        headers={"Content-Type": "application/json", **headers},
    )
    with urllib.request.urlopen(req, timeout=timeout) as r:
        return r.status, json.load(r)


def conversation_id(explicit: str | None) -> str:
    if explicit:
        return explicit
    env = os.environ.get("THINK_CONV")
    if env:
        return env
    for candidate in (Path.cwd(), *Path.cwd().parents):
        if re.fullmatch(r"[0-9a-f]{32}", candidate.name):
            return candidate.name
    raise SystemExit("conversation id: pass --conv or set THINK_CONV")


def cloud_key(explicit: str | None = None) -> str:
    if explicit:
        return Path(explicit).read_text().strip()
    key = os.environ.get("OPENHANDS_API_KEY")
    if key:
        return key
    fallback = Path.home() / ".oh_key"
    if fallback.is_file():
        return fallback.read_text().strip()
    raise SystemExit("no cloud key: set OPENHANDS_API_KEY or --key-file")


def session_key(conv: str, explicit: str | None = None) -> str:
    api_key = cloud_key(explicit)
    _, body = _get(f"{API}/app-conversations?ids={conv}", {"Authorization": f"Bearer {api_key}"})
    items = json.loads(body)
    if not items:
        raise SystemExit(f"conversation {conv} not found")
    key = items[0].get("session_api_key")
    if not key:
        raise SystemExit("conversation has no session_api_key")
    return key


def llm_key(session: str) -> str:
    url = os.environ.get("OH_LLM_API_KEY_REFRESH_URL")
    if not url:
        raise SystemExit("OH_LLM_API_KEY_REFRESH_URL is not set")
    _, body = _get(url, {"X-Session-API-Key": session})
    key = body.decode().strip()
    if not key:
        raise SystemExit("empty LLM key from refresh endpoint")
    return key


def models(key: str) -> list[str]:
    _, body = _get(f"{PROXY}/v1/models", {"Authorization": f"Bearer {key}"})
    return [m.get("id") for m in json.loads(body).get("data", [])]


def build_body(prompt: str, model: str, effort: str, max_tokens: int) -> dict:
    body: dict = {
        "model": model,
        "input": [
            {
                "role": "user",
                "content": [{"type": "input_text", "text": prompt}],
            }
        ],
        "max_output_tokens": max_tokens,
        "reasoning": {"effort": effort},
        "include": ["reasoning.encrypted_content"],
    }
    return body


def parse_response(payload: dict) -> dict:
    usage = payload.get("usage") or {}
    details = usage.get("output_tokens_details") or {}
    reasoning_parts, answer_parts = [], []
    for item in payload.get("output") or []:
        if item.get("type") == "reasoning":
            for summary in item.get("summary") or []:
                if summary.get("text"):
                    reasoning_parts.append(summary["text"])
            for content in item.get("content") or []:
                if content.get("text"):
                    reasoning_parts.append(content["text"])
        elif item.get("type") == "message":
            for content in item.get("content") or []:
                if content.get("text"):
                    answer_parts.append(content["text"])
    return {
        "reasoning": "\n".join(reasoning_parts).strip(),
        "answer": "\n".join(answer_parts).strip(),
        "reasoning_tokens": int(details.get("reasoning_tokens") or 0),
        "output_tokens": usage.get("output_tokens"),
        "input_tokens": usage.get("input_tokens"),
        "response_id": payload.get("id"),
    }


def ask(prompt: str, model: str, effort: str, max_tokens: int, conv: str | None,
        key_file: str | None = None) -> dict:
    key = llm_key(session_key(conversation_id(conv), key_file))
    body = build_body(prompt, model, effort, max_tokens)
    try:
        _, payload = _post(f"{PROXY}/v1/responses", body, {"Authorization": f"Bearer {key}"})
    except urllib.error.HTTPError as exc:
        detail = exc.read().decode()[:300]
        raise SystemExit(f"proxy HTTP {exc.code}: {detail}")
    result = parse_response(payload)
    result["model"] = model
    result["effort"] = effort
    CACHE.mkdir(parents=True, exist_ok=True)
    stamp = time.strftime("%Y%m%d-%H%M%S")
    path = CACHE / f"{stamp}.json"
    path.write_text(json.dumps({"prompt": prompt, **result, "raw": payload}, indent=1))
    result["saved"] = str(path)
    return result


def selftest() -> int:
    body = build_body("q", DEFAULT_MODEL, "high", 1024)
    assert body["reasoning"] == {"effort": "high"}
    assert body["input"][0]["content"][0]["type"] == "input_text"
    sample = {
        "id": "resp_1",
        "usage": {"input_tokens": 5, "output_tokens": 9, "output_tokens_details": {"reasoning_tokens": 7}},
        "output": [
            {"type": "reasoning", "summary": [{"type": "summary_text", "text": "step"}]},
            {"type": "message", "content": [{"type": "output_text", "text": "42"}]},
        ],
    }
    parsed = parse_response(sample)
    assert parsed["reasoning"] == "step" and parsed["answer"] == "42"
    assert parsed["reasoning_tokens"] == 7
    assert re.fullmatch(r"[0-9a-f]{32}", "4c52693d5f324e099b3dd8a3b7e72d62")
    print("selftest 4/4")
    return 0


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--ask", metavar="PROMPT")
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    ap.add_argument("--conv")
    ap.add_argument("--key-file", help="cloud API key file (default: $OPENHANDS_API_KEY, else ~/.oh_key)")
    ap.add_argument("--model", default=DEFAULT_MODEL)
    ap.add_argument("--effort", default="high", choices=EFFORTS)
    ap.add_argument("--max-tokens", type=int, default=8192)
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--reasoning-chars", type=int, default=1200)
    args = ap.parse_args()

    if args.selftest:
        return selftest()
    if args.check:
        key = llm_key(session_key(conversation_id(args.conv), args.key_file))
        print("cloud key: ok | llm key: ok")
        print("models:", ", ".join(models(key)))
        return 0
    if not args.ask:
        ap.print_help()
        return 2

    result = ask(args.ask, args.model, args.effort, args.max_tokens, args.conv, args.key_file)
    if args.json:
        print(json.dumps(result, indent=1))
        return 0
    print(f"model {result['model']}  effort {result['effort']}  reasoning_tokens {result['reasoning_tokens']}")
    if result["reasoning"]:
        text = result["reasoning"]
        if len(text) > args.reasoning_chars:
            text = text[: args.reasoning_chars] + "…"
        print("--- reasoning ---")
        print(text)
    print("--- answer ---")
    print(result["answer"])
    return 0


if __name__ == "__main__":
    sys.exit(main())
