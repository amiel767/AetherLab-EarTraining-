# ear-ops — instrumentation of the agent toolchain

Commands that turn "the agent should use its tools" into a measurable fact.

| Command | What it answers |
|---|---|
| `/usage` | Which skills ran, which are dormant, and which two to rotate in |
| `/mcp` | Which MCP servers exist, what each is for, what was used today |
| `/agents` | The agent roster with boundaries, and whether the runtime has it |
| `/hooks` | What each hook costs and what it produced |

## Why this plugin exists

Measured on 2026-11-27: the usage ledger (`.openhands/skills.log`) was **gitignored**, so
every sandbox wipe erased the history and `skill_select.py --audit` always answered
"0 used, 126 never chosen". The imbalance the user reported was real but unmeasurable.

Fixes shipped with this plugin:

- `.openhands/skills_usage.tsv` — tracked ledger (`tools/skill_ledger.py`).
- `.openhands/tools_usage.tsv` — tracked MCP usage, written by the `post_tool_use` hook
  (`tools/tool_usage.py`), early-exit on `terminal`/`file_editor`.
- `tools/hook_context.py` — one process instead of three for `user_prompt_submit`, and it
  injects the **rotation** (dormant-but-relevant skills) and the tool mandate.
- `tools/skill_gate.py` — the commit gate now reads the **tracked** ledger, not a cache.

## No skills here

The skills live in `.agents/skills/` and the agents in `ear-toolkit`. Bundling them
twice would register duplicate names and dilute the lexical selector.

## Install

`bash tools/agents_restore.sh` copies every `plugins/*/` into `~/.agents/plugins/` on each
session, so a new agent or command is visible to the runtime without a manual step.
