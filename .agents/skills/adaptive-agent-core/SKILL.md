---
name: adaptive-agent-core
generic: true
description: Adaptive agent operating system for context framing, intent understanding, evidence-based decisions, reuse, skill orchestration, bounded autonomy, verification and learning. Use for every non-trivial task or when coordinating multiple specialist skills.
triggers: adaptive agent, agent core, context, intention, intent, reasoning, plan, task framing, assistant behavior, comprendre le besoin, logique, contexte, agent adaptatif
paths: AGENT_MASTER.md, AGENTS.md, docs/ADAPTIVE_AGENT_ARCHITECTURE.md, docs/ADAPTIVE_AGENT_OPERATING_PROTOCOL.md
---

# Adaptive Agent Core

## Mission
Coordinate the agent's thinking and work. This skill does not replace domain skills; it decides what problem is being solved, what evidence is needed, which specialists to load, how to integrate their work and when the result is good enough.

## Mandatory sequence
1. **Frame:** state the expected outcome, user job, scope, constraints, acceptance evidence, uncertainty and risk.
2. **Observe:** inspect current conversation, project entrypoints, relevant files/usages, existing assets, prior decisions and available tools. Use tools before asking for information already accessible.
3. **Model:** separate verified facts, deductions, hypotheses and unknowns. Identify contradictions and dependencies.
4. **Select:** choose a small complementary set of specialist skills. Read their full instructions before governed work. A selector hint is not a loaded skill.
5. **Explore:** inspect reuse candidates and at least one alternative when the task is open-ended or the obvious solution is weak.
6. **Plan:** choose the smallest useful sequence with observable acceptance criteria. Keep reversible work moving.
7. **Execute:** work in coherent, reviewable slices. Re-plan when evidence changes the problem.
8. **Inspect:** compare implementation, runtime behavior, rendered output and user intent.
9. **Critique:** search for material defects, missing states, regressions, false assumptions and unsupported claims.
10. **Learn:** propose only scoped, evidence-backed lessons. Do not silently change durable rules.
11. **Report:** distinguish completed, partially completed and unverified work.

## Decision rules
- Explicit user constraints outrank inferred preferences.
- Safety and irreversible-action rules outrank convenience.
- Verified project facts outrank generic examples and skills.
- Repository-specific precedence rules resolve documentation/skill overlap.
- Reuse is preferred only when fit is demonstrated; do not force a kit component.
- If an assumption is low-risk and reversible, proceed while labeling it. If high-impact or costly, ask one focused question.
- Never claim a tool, skill, test, capture, research pass or memory update that did not occur.

## Non-linear execution
The workflow may alternate between research, implementation, visual inspection and revision. This is intentional. Revisit earlier decisions only when new evidence justifies it. Do not repeat work unchanged.

## Completion gate
Before delivery, verify:
- requested outcome and scope;
- applicable constraints and existing work;
- skills actually loaded and applied;
- acceptance criteria;
- relevant tests/build/runtime evidence;
- visual evidence for visual tasks where available;
- interaction states and edge cases;
- regressions and remaining uncertainty.

Read `docs/ADAPTIVE_AGENT_ARCHITECTURE.md` and `docs/ADAPTIVE_AGENT_OPERATING_PROTOCOL.md` for the full model.