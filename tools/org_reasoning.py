#!/usr/bin/env python3
"""Turn on visible reasoning for every new conversation of this org.

The personal `/api/v1/settings/profiles` path normalises a profile: a bare
model id is rewritten to `openhands/...` and `litellm_extra_body` is dropped.
The **org** settings path (`PATCH /api/organizations/{org}/settings`) keeps
both. With the bare model and an explicit `reasoning` body, the proxy returns
real reasoning items, and `reasoning_summary: detailed` makes them long. The
SDK stores them in the assistant message as `responses_reasoning_item`.

Usage:
    python3 tools/org_reasoning.py --check
    python3 tools/org_reasoning.py --apply
    python3 tools/org_reasoning.py --rollback
    python3 tools/org_reasoning.py --selftest

Key: $OPENHANDS_API_KEY, else ~/.oh_key (a Cloud API key, not an LLM key).
"""

from __future__ import annotations

import argparse
import json
import os
import sys
import urllib.error
import urllib.request
from pathlib import Path

APP = "https://app.all-hands.dev"


def cloud_key(path: str | None = None) -> str:
    if path:
        return Path(path).read_text().strip()
    key = os.environ.get("OPENHANDS_API_KEY")
    if key:
        return key
    fallback = Path.home() / ".oh_key"
    if fallback.is_file():
        return fallback.read_text().strip()
    raise SystemExit("no cloud key: set OPENHANDS_API_KEY or --key-file")


def call(method: str, url: str, key: str, body: dict | None = None):
    req = urllib.request.Request(
        url,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"Authorization": f"Bearer {key}", "Content-Type": "application/json"},
        method=method,
    )
    with urllib.request.urlopen(req, timeout=90) as r:
        return json.load(r)


ORG_CACHE = Path(__file__).resolve().parent.parent / ".cache/org_reasoning/org.txt"


def org_id(key: str, explicit: str | None) -> str:
    if explicit:
        return explicit
    try:
        cached = ORG_CACHE.read_text().strip()
        if cached:
            return cached
    except OSError:
        pass
    me = call("GET", f"{APP}/api/v1/users/me", key)
    oid = me.get("org_id")
    if not oid:
        raise SystemExit("no org_id on /users/me; pass --org")
    try:
        ORG_CACHE.parent.mkdir(parents=True, exist_ok=True)
        ORG_CACHE.write_text(oid)
    except OSError:
        pass
    return oid


def llm_of(settings: dict) -> dict:
    return (settings.get("agent_settings") or {}).get("llm") or {}


def apply_payload() -> dict:
    return {
        "agent_settings_diff": {
            "llm": {
                "api_mode": "responses",
                "reasoning_effort": "xhigh",
                "reasoning_summary": "detailed",
                "litellm_extra_body": {"reasoning": {"effort": "xhigh"}},
            }
        }
    }


def rollback_payload() -> dict:
    return {
        "agent_settings_diff": {
            "llm": {"reasoning_summary": None, "litellm_extra_body": None}
        }
    }


def is_applied(llm: dict) -> bool:
    extra = llm.get("litellm_extra_body") or {}
    return (
        llm.get("api_mode") == "responses"
        and str(llm.get("reasoning_effort") or "").lower() in ("high", "xhigh")
        and str(llm.get("reasoning_summary") or "").lower() in ("auto", "detailed")
        and bool((extra.get("reasoning") or {}).get("effort"))
    )


def ensure(key: str | None, org: str | None) -> str:
    """Re-assert the settings; never raise, never block a session start."""
    try:
        k = cloud_key(key)
        url = f"{APP}/api/organizations/{org_id(k, org)}/settings"
        llm = llm_of(call("GET", url, k))
        if is_applied(llm):
            return "reasoning: ok"
        llm = llm_of(call("PATCH", url, k, apply_payload()))
        return "reasoning: reapplied" if is_applied(llm) else "reasoning: drift"
    except SystemExit:
        return "reasoning: no cloud key"
    except Exception as exc:  # network, 4xx: report one word, keep going
        return f"reasoning: unchecked ({type(exc).__name__})"


def show(settings: dict) -> None:
    llm = llm_of(settings)
    print(f"model            {llm.get('model')}")
    print(f"api_mode         {llm.get('api_mode')}")
    print(f"reasoning_effort {llm.get('reasoning_effort')}")
    print(f"reasoning_summary {llm.get('reasoning_summary')}")
    print(f"litellm_extra_body {json.dumps(llm.get('litellm_extra_body'))}")


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--apply", action="store_true")
    ap.add_argument("--rollback", action="store_true")
    ap.add_argument("--ensure", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    ap.add_argument("--org")
    ap.add_argument("--key-file")
    args = ap.parse_args()

    if args.selftest:
        p = apply_payload()["agent_settings_diff"]["llm"]
        assert p["litellm_extra_body"] == {"reasoning": {"effort": "xhigh"}}
        assert p["reasoning_summary"] == "detailed" and p["api_mode"] == "responses"
        r = rollback_payload()["agent_settings_diff"]["llm"]
        assert r["litellm_extra_body"] is None and r["reasoning_summary"] is None
        assert llm_of({"agent_settings": {"llm": {"model": "m"}}}) == {"model": "m"}
        good = {"api_mode": "responses", "reasoning_effort": "xhigh",
                "reasoning_summary": "detailed",
                "litellm_extra_body": {"reasoning": {"effort": "xhigh"}}}
        assert is_applied(good)
        assert not is_applied({**good, "litellm_extra_body": {}})
        assert not is_applied({**good, "reasoning_summary": None})
        assert not is_applied({**good, "api_mode": "chat"})
        assert not is_applied({**good, "reasoning_effort": "none"})
        print("selftest 8/8")
        return 0

    if args.ensure:
        print(ensure(args.key_file, args.org))
        return 0

    key = cloud_key(args.key_file)
    url = f"{APP}/api/organizations/{org_id(key, args.org)}/settings"
    if args.apply:
        show(call("PATCH", url, key, apply_payload()))
    elif args.rollback:
        show(call("PATCH", url, key, rollback_payload()))
    else:
        show(call("GET", url, key))
    return 0


if __name__ == "__main__":
    sys.exit(main())
