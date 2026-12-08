---
description: Report which skills and MCP tools were actually used, which are dormant, and rotate two dormant skills in
disable-model-invocation: true
---

The point is a number, not an impression: "a few skills run, the others sleep" is measurable.

1. Skills ledger (tracked by git, survives sandbox wipes):

```bash
python3 tools/skill_ledger.py --report
```

2. Tool/MCP usage today:

```bash
python3 tools/tool_usage.py --summary
```

3. Dormant but relevant to the current task (this is the rotation):

```bash
python3 tools/skill_ledger.py --never-relevant --text "<current task>" --limit 5
```

4. Apply at least two of them for real: read the `SKILL.md`, follow its procedure, then

```bash
python3 tools/skill_apply.py --text "<current task>" --skill <name>
```

Report: skills used / total, tools used today, the two skills rotated in and what they
changed in the work. If a skill was opened and produced nothing, say so — that is a
finding about the skill, not a failure to hide.
