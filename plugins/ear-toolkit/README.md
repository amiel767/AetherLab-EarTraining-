# ear-toolkit — OpenHands / Claude Code plugin

Subagents, slash commands and checklists for this repository.

**It intentionally bundles no `skills/`.** The skills already live in
`.agents/skills/`; shipping them twice would register duplicate names.

## Contents

| Directory | What | Count |
|---|---|---|
| `agents/` | specialist agents (Claude/OpenHands agent format) | 11 |
| `commands/` | slash commands (`description` frontmatter + prompt body) | 10 |
| `references/` | checklists used by the commands | 7 |
| `.plugin/plugin.json` | manifest (OpenHands-native / Claude Code layout) | 1 |

Agents: `architect`, `art-director`, `code-reviewer`, `security-auditor`, `accessibility-auditor`, `test-engineer`, `designer`, `ux-architect`, `visual-researcher`, `creative-modeler`, `design-critic`.
Commands: `a11y`, `build`, `code-simplify`, `constraints`, `design`, `plan`, `review`, `ship`,
`spec`, `test`.

## Design workflow and reference resources\n\n- `/design` coordinates Art Direction, UX Architecture, Visual Research, Creative Modeling and independent Design Critic review.\n- `docs/DESIGN_AGENT_ECOSYSTEM.md` defines responsibilities, orchestration and boundaries.\n- `design/research/taste-skill/` contains the MIT-licensed Taste Skill palette and typography datasets plus adaptation notes.\n- The existing `accessibility-auditor` and `test-engineer` remain the dedicated accessibility and functional QA specialists.\n\n## Mapping to this repository

The commands are generic on purpose; they do not hardcode commands that `AGENTS.md`
owns. When one runs here, apply the repo rules:

| Command | Repo equivalent |
|---|---|
| `/build` | `./gradlew :app:compileDebugKotlin` then `:app:assembleDebug` |
| `/test` | `./gradlew :app:testDebugUnitTest --tests "<Class>"` (never unfiltered: `LiveUiLoop` hangs) |
| `/review` | `code-review-and-quality` skill + `.agents/skills/PRECEDENCE.md` |
| `/a11y` | `accessibility-engineering` skill (WCAG 2.2 AA) |
| `/ship` | build, commit `[EarTraining] … — Compile: OK`, push `main`, **never** a GitHub workflow |

## Deliberately omitted

- **`skills/`** — duplicated by `.agents/skills/`.
- **`hooks/hooks.json`** — a hook runs a shell command on every matching tool event.
  No command in this repo is safe and useful for that (the Gradle build takes minutes),
  so an empty hook set is better than a slow one.
- **`mcp.json`** — no MCP server is needed; the tools used here are shell, editor and
  the GitHub API.
- **`webperf` command / `web-performance-auditor` agent** — web-only, irrelevant to an
  Android app.

## Install

OpenHands discovers local plugins in `~/.agents/plugins` or `~/.openhands/plugins`
(read-only `Local` plugins), or per conversation through the `plugins` field of the
API / the launcher's plugin picker.

```bash
# durable in the repo; expose it to the current sandbox session:
bash tools/agents_restore.sh
```

That script counts the skills, checks this plugin and copies it to
`~/.agents/plugins/` when missing (a sandbox reset wipes `$HOME`).

`~` does not survive a sandbox reset — re-run `tools/agents_restore.sh` after a reset.
The repo copy is the source of truth.

## Provenance

`agents/`, `commands/` and `references/` come from
[addyosmani/agent-skills](https://github.com/addyosmani/agent-skills) (MIT, see
`LICENSE-UPSTREAM-MIT`). Two changes were applied:

1. `agent-skills:<name>` namespacing removed from command prompts (the skills are
   standalone here).
2. The web-only `webperf` command and `web-performance-auditor` agent dropped.


## Superpowers-derived methods

The superpowers-workflow skill is the single coordination layer for the adapted engineering disciplines from obra/superpowers. Existing skills remain canonical for planning, TDD, debugging, implementation and code review; specialist agents and slash commands apply the relevant workflow. Prompt routing is selective, not an unconditional hook ceremony. See docs/SUPERPOWERS_INTEGRATION.md for the full 15-skill mapping, pinned source snapshot, MIT license and compatibility decisions.
