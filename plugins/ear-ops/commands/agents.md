---
description: Show the agent roster with its boundaries, and check that every agent is installed in the runtime
disable-model-invocation: true
---

1. Source of truth is the repository, not the installed copy:

```bash
ls plugins/*/agents/
ls plugins/*/commands/
python3 tools/skill_select.py --list | tail -3
bash tools/agents_restore.sh
```

2. Boundary table — an agent is dispatched by its difference, not by its name:

| Agent | Owns | Not for |
|---|---|---|
| `designer` | producing the design: structure, tokens, dp/sp, states, Compose API | judging a design, brand direction |
| `architect` | where code lives, state owner, data flow, step-by-step compiling plan | screen structure, reviewing a diff |
| `ux-architect` | user goals, navigation, task flows, interaction contracts | code placement, visual values |
| `art-director` | brand direction, palettes, typographic voice | a single component's spec |
| `creative-modeler` | novel visual exploration with kit primitives | shipping the final spec |
| `design-critic` | independent judgement of a rendered design | producing the design |
| `visual-researcher` | sourcing references and precedents | deciding for the project |
| `accessibility-auditor` | WCAG 2.2 AA audit and remediation | general code review |
| `code-reviewer` | five-axis review of a diff | designing or placing features |
| `security-auditor` | threat model, secrets, injection surfaces | performance |
| `test-engineer` | proving behaviour with tests and captures | writing features |

3. Verify the runtime actually has them: the installed plugin is refreshed every session
by `tools/agents_restore.sh` (it copies, it does not skip an existing directory).
If the roster above and the runtime disagree, the restore did not run — say so.

4. When two agents could take a task, pick the one that owns the *deliverable* (spec vs
plan vs verdict), and name the other as reviewer.
