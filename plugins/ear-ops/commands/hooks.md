---
description: Audit the hooks — what is registered, what each one costs, what it actually produced
disable-model-invocation: true
---

A hook that costs milliseconds on every tool call and produces nothing is decoration.
Measure both sides.

1. What is registered:

```bash
jq . .openhands/hooks.json
```

2. What it cost and whether it fired:

```bash
tail -20 .openhands/hooks.log
```

3. Cost of each hook, measured on this machine (never estimate):

```bash
time bash .openhands/hooks/session_start.sh >/dev/null
echo '{"message":"capture de l ecran Training"}' | (time bash .openhands/hooks/skill_hint.sh >/dev/null)
echo '{"tool_name":"firecrawl_firecrawl_search"}' | (time bash .openhands/hooks/tool_ledger.sh)
echo '{"tool_name":"terminal"}' | (time bash .openhands/hooks/tool_ledger.sh)
```

4. Verdict rules, in order:

- A hook above 200 ms on a per-message or per-tool event is a defect: it must test a fact,
  not run a suite.
- A hook whose output is never read by anything (no ledger, no gate, no injected context)
  must be deleted, not "kept in case".
- A `post_tool_use` hook must exit early on the tools that dominate traffic
  (`terminal`, `file_editor`): the current one matches with a shell `case`, no `jq`, no python.
- Blocking hooks only on a verifiable fact (git index, ledger row), never on an intention.

5. Report: table of `hook | event | measured ms | what it produced today`, then either
"keep" with the reason or "delete" with the diff.
