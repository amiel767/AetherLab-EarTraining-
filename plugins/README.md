# Plugins

Agent plugins for this repository, in the OpenHands / Claude Code layout
(`.plugin/plugin.json` at the package root).

| Plugin | Adds | Bundles skills? |
|---|---|---|
| `ear-toolkit/` | 11 subagents, 10 slash commands, 7 checklists | **no** — see `.agents/skills/` |
| `ear-learning/` | 1 subagent (memory-curator), 2 commands (`/learn`, `/memory`) | **no** |
| `ear-ops/` | 5 commands (hooks, mcp, agents, usage, delegate), 1 subagent (toolsmith) | **no** |

## Why no skills inside

OpenHands registers plugin skills and `.agents/skills/` skills in the same namespace.
Shipping the same skill twice would create duplicate names, and the loader would pick
one arbitrarily. The skills stay in `.agents/skills/`; plugins only carry the
components that directory cannot hold: **agents, commands, hooks, MCP servers**.

## Install / activate

Local plugins are discovered in `~/.agents/plugins` or `~/.openhands/plugins`
(read-only `Local` plugins), or attached per conversation through the API `plugins`
field / the launcher's plugin picker.

```bash
bash tools/agents_restore.sh     # compte les skills + (ré)installe le plugin
```

The home directory is wiped when the sandbox is re-provisioned: re-run that script
after a reset. The copy in this repository is the durable source.

## Reference

- Format: https://docs.openhands.dev/overview/plugins.md
- Portable Agent Plugins: https://docs.openhands.dev/overview/agent-plugins.md
