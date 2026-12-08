---
name: skill-orchestration
generic: true
description: Select, load, sequence, combine and verify specialist agent skills based on task intent, dependencies and evidence. Use whenever several skills may apply or the skill selector returns candidates.
triggers: skill, skills, invoke, orchestration, workflow, tools, specialist, selection, load, combine, dépendances, orchestration, charger les skills, compétences
paths: .agents/skills/, tools/skill_select.py, .openhands/hooks/skill_hint.sh, plugins/
---

# Skill Orchestration

## Purpose
A skill catalog is a set of capabilities, not a brain. Orchestration makes skills work together without blindly loading everything.

## Selection protocol
1. Decompose the task into dimensions (e.g. product intent, Compose implementation, animation, accessibility, visual QA).
2. Search the skill index and metadata. Treat lexical selector output as candidate discovery only.
3. Read full SKILL.md instructions for chosen skills before their relevant work.
4. Identify dependencies, conflicts, sequence and scope.
5. Load a small complementary set: one core/coordination skill plus specialists that add distinct methods.
6. Assign each skill a responsibility and expected output.
7. Integrate results; do not paste together conflicting prescriptions.
8. Reassess after discoveries, errors or scope changes.
9. Verify which skills were actually loaded and applied.
10. Close the loop: run `python3 tools/retro.py` so failures, stale lessons and dormant skills become counted debt.

## Composition patterns
- UI feature: adaptive-agent-core → context-intelligence → intent-reasoning → Compose/UI implementation skill → accessibility/performance specialists → visual-functional-judgment → self-critique-and-verification.
- Kit-based design: adaptive-agent-core → structural-reuse-intelligence → creative-intelligence → kit-exploitation-and-modeling → visual-functional-judgment.
- Research: adaptive-agent-core → research-intelligence → relevant domain skill → self-critique-and-verification.
- Bug fix: context-intelligence → debugging skill → relevant implementation skill → self-critique-and-verification.
- Cross-cutting work: orchestrate in parallel only for independent investigations; serialize dependent changes.

## Selector limitations
The current `tools/skill_select.py` is deterministic lexical matching over front matter. It can miss synonyms, intent and multi-step dependencies. Its output is not proof that a skill was invoked, read or followed. Do not describe it as semantic reasoning or enforcement.

## Conflict resolution
Apply repository `.agents/skills/PRECEDENCE.md`. In this repository, verified project facts and explicit user rules outrank generic skill advice. Skills can be more detailed than overlapping design guidance only within their valid stack and scope. Do not let web/Tailwind-only skills govern Compose code.

## Verification ledger
For complex tasks, track:
`skill | why selected | full instructions read? | procedure applied? | evidence/output | limitation`.

## Failure handling
If a selected skill is missing, malformed, incompatible or inaccessible:
- disclose the exact limitation;
- search for an equivalent;
- use a safe fallback;
- do not claim the missing skill was used.
