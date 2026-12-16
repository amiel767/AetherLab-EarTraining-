---
name: superpowers-workflow
triggers: brainstorm brainstorming spec specification plan planning execute implementation implement subagent delegate parallel tdd test red green debugging diagnose root cause review reviewer feedback verify verification complete commit merge branch worktree skill authoring workflow
description: Coordinates disciplined software work using the adapted Superpowers methods and ÆTHERLAB's existing specialist skills. Use before non-trivial feature work, multi-step implementation, debugging, delegation, review, branch completion or skill authoring.
paths: AGENT_MASTER.md, AGENTS.md, .agents/skills/, plugins/aether-toolkit/, tools/orchestrate.py, tools/skill_select.py, .openhands/hooks/
---

# Superpowers Workflow — ÆTHERLAB adaptation

**Upstream:** [obra/superpowers](https://github.com/obra/superpowers), MIT, source snapshot `22f0b463e7a5e579904dd6211a520321035526f7` (2026-11-28). This is an adaptation, not a claim that the upstream plugin is installed. The project-specific method below is authoritative for this repository.

## Purpose

Apply the useful Superpowers engineering disciplines through the existing ÆTHERLAB architecture. Do not create a parallel skill catalog, duplicate the same method under new names, or follow a generic workflow when it conflicts with a verified project rule.

## Routing matrix

| Situation | Required method | Existing ÆTHERLAB skill / asset |
|---|---|---|
| New feature, creative or ambiguous work | Brainstorm intent, constraints, alternatives and acceptance criteria before implementation | `idea-refine`, `interview-me`, `spec-driven-development`, this skill |
| Multi-step task with requirements | Read-only plan, dependency graph, small independently verifiable tasks | `planning-and-task-breakdown`, `architect`, `tools/orchestrate.py` |
| Implementation | Thin vertical slices, one concern at a time, no unrelated cleanup | `incremental-implementation` |
| Behavior or logic change | RED → GREEN → REFACTOR; observe the failing test before fixing | `test-driven-development` |
| Bug, failed test/build, unexpected output | Root-cause investigation before changing code | `debugging-and-error-recovery` |
| Independent workstreams | Parallel subagents only when scopes and write sets do not overlap | `tools/subagent.py`, specialist agents |
| Each completed task / significant change | Spec-compliance review, then quality review; resolve blockers before next task | `code-review-and-quality`, `code-reviewer`, `test-engineer` |
| Review feedback received | Verify each claim against code, tests and constraints; accept or rebut with evidence | `code-review-and-quality`, pair-to-pair protocol |
| Before claiming completion | Fresh verification, inspect exit code/output, check requirements and diff | `verification-before-completion` principles in this skill; `skill_gate.py`, `design_evidence.py` |
| Branch completion | Verify, report choices; never merge/push/publish/delete without authorization | `git-workflow-and-versioning`, `/ship` |
| Create or edit a skill/agent method | Test behavior under pressure before and after changing the instructions | `agent-development`, `tools/validate_skills.py`, evaluation scenarios |
| Workflow failure / ignored plan / repeated work | Diagnose transcript and event evidence; distinguish observed cause from hypothesis | `.openhands/memory/`, usage ledgers, this skill |

## Operating sequence

### 1. Frame the task

Before acting, identify:
- outcome and user intent;
- explicit requirements, non-goals and scope boundary;
- observable acceptance criteria;
- known project constraints and reusable assets;
- material unknowns, risks and reversibility.

For a small, fully specified change, state the approach and proceed. For a non-trivial or materially ambiguous change, use brainstorming: inspect existing context first, present genuinely different approaches only when a real choice exists, write a concise design/spec, and obtain approval before implementation. Do not ask questions whose answers are already in the repository or conversation.

### 2. Inspect before planning

Read the applicable mandatory agent documents. Inspect the exact files, call sites, tests, symbols, existing components, skills and kits. For code, use `python3 tools/where.py`; for UI, read `DESIGN_AGENT.md`, `AGENT_DESIGNER.md`, the relevant DesignKit sections and inspect M001–M228 / S001–S138 before inventing a replacement.

Record facts separately from assumptions. Never treat a selector suggestion, agent report or file name as proof that an asset is suitable.

### 3. Plan proportionally

Use `planning-and-task-breakdown` for multi-step work. A useful task has:
- exact files and interfaces;
- dependency order;
- one independently checkable outcome;
- a focused test or measurement and expected result;
- risks and rollback implications.

Prefer vertical slices and tackle the riskiest unknown early. Do not write a heavyweight plan for a trivial one-file edit. Keep the plan in the repository's established task/document location; do not introduce a competing plans directory without a project decision.

### 4. Isolate and delegate safely

Use a feature branch for non-trivial changes. Detect existing sandbox/worktree isolation before creating another. Do not assume this OpenHands runtime supports native git worktrees; check first. If unavailable, use the current isolated branch/workspace rather than creating phantom workspace state.

Delegate only independent work. Each subagent receives a self-contained brief: goal, exact scope, constraints, files it may touch, evidence required and output format. Avoid concurrent writes to shared files. The coordinator integrates results, checks conflicts and independently verifies claims. Use `python3 tools/subagent.py --ask '<bounded task>'` only when that tool is available in the runtime.

### 5. Implement with evidence

For behavior changes, use TDD:
1. Write a test for the required behavior or bug reproduction.
2. Run it and record the actual RED failure.
3. Implement the smallest correct change.
4. Run the focused test and observe GREEN.
5. Refactor only while tests remain green.
6. Run relevant regression checks.

For a bug, do not propose a fix before reproducing/localizing it and tracing the failing data path. State one hypothesis at a time and test it with the smallest discriminating experiment. After repeated failed hypotheses, question the architecture rather than stacking patches.

Do not force TDD onto pure documentation or static metadata changes with no behavioral effect. Test the documentation/skill behavior with structural validation or pressure scenarios instead.

### 6. Review in two distinct passes

**Spec compliance:** compare the diff against the approved brief and acceptance criteria. Identify missing, extra or contradictory behavior.

**Code/design quality:** assess correctness, architecture, simplicity, security, performance, accessibility and regressions. Review tests themselves: they must assert meaningful behavior and fail when the defect is reintroduced.

A finding is blocking only when it demonstrates a violated acceptance criterion, invariant, safety/security requirement or missing decisive verification. Each finding must include location, impact, evidence and a concrete correction. Distinguish blockers from improvements and preferences. Do not invent defects or prolong review after the criteria are satisfied.

When receiving feedback, inspect it before accepting it. Correct feedback is implemented and verified; incorrect feedback is rebutted with concrete code/test evidence. The pair-to-pair contract in `docs/agents/AGENTS_SPACE.md` remains in force.

### 7. Verify before claiming completion

For every completion claim:
- identify the exact command or observable that proves it;
- run it on the current candidate tree;
- inspect full relevant output and exit status;
- verify the original failure/behavior, not just a nearby test;
- check the diff and acceptance criteria;
- label unavailable checks as NOT RUN / NOT VERIFIED.

A green test does not prove a build, runtime, visual, accessibility or UX pass. For visual work, use actual captures and interaction evidence. For Design Evidence Gate tasks, maintain the task-scoped ledger and freshness rules.

### 8. Finish without unauthorized side effects

Report the verified state, remaining gaps and branch/commit. Offer integration choices when appropriate. Do not merge, push to a shared branch, publish, discard, delete branches/worktrees or overwrite user data unless explicitly authorized. Preserve work when the user has not chosen an integration action.

## Skill authoring is TDD

Before adding or materially changing a skill:
1. Define triggering examples and pressure scenarios.
2. Run the baseline agent behavior without the proposed instruction; record concrete misses.
3. Write the smallest instruction that addresses those misses.
4. Re-run the same scenarios and compare behavior.
5. Validate frontmatter, paths, references and scripts.
6. Keep the skill only if it improves compliance without unacceptable false triggers, verbosity or regressions.

A skill name being present is not evidence of use. Keep the four states distinct: suggested, loaded, applied, verified. Do not fabricate runtime read events that OpenHands does not expose.

## Diagnose workflow failures from evidence

When the user asks why an agent ignored a plan, repeated work, selected the wrong skill, produced a poor result or consumed excessive time:
1. Scope the incident to a session, task and observable symptom. Ask only for missing information that changes the diagnosis.
2. Read available OpenHands session/transcript and event records without modifying them. Check .openhands/skills_usage.tsv, .openhands/tools_usage.tsv, task ledgers, git diff and relevant lesson records.
3. Build a timeline: prompt → hook guidance → skill suggestion/application evidence → tool calls → file changes → tests → final claim.
4. Separate facts with exact path/line or event evidence from hypotheses. Distinguish skill suggested, loaded, applied and verified.
5. Classify the failure: intent/spec gap, context omission, selector miss, skill not loaded, procedure not followed, tool unavailable, implementation defect, weak test, false completion claim, or coordination conflict.
6. Identify the earliest point where the workflow diverged. Prefer one causal explanation over a list of symptoms.
7. Recommend the smallest corrective change and a regression scenario. Do not rewrite the whole agent system from one incident.
8. If transcripts or runtime events are inaccessible, state that limitation; do not invent a session trace or pretend to inspect a past run.

## Efficiency and stop conditions

- Use the smallest workflow that protects the task; do not run every ceremony on every request.
- Reuse existing ÆTHERLAB skills and agents. Load only complementary specialists.
- Stop refinement after three meaningful passes or when further changes are subjective/non-material.
- Escalate destructive, external, security-sensitive, costly or irreversible actions.
- If a tool or capability is unavailable, say so and use a safe fallback; never simulate a subagent or worktree.

## Completion report

Return: outcome; key decisions; files/agents/skills changed; verification commands and actual results; unresolved risks; branch/commit/PR state. Separate verified evidence from reported evidence and assumptions.


## Supporting techniques adapted from upstream references

### Backward root-cause tracing

When a failure appears deep in a call chain, start at the observed bad value or exception and trace backward through callers and transformations until reaching the earliest incorrect input or state transition. At each boundary, record the value entering, the value leaving and the invariant expected there. Fix the origin, not the last visible symptom. Prefer a minimal trace or test over speculative instrumentation.

### Defense in depth

Enforce critical invariants at the narrowest authoritative boundary and re-check them at downstream trust boundaries where data can be mutated, deserialized or reintroduced. A UI check is not a substitute for domain validation; a pre-commit gate is not a substitute for runtime validation. Keep repeated checks purposeful and document which boundary owns the invariant.

### Condition-based waiting

For asynchronous tests and workflows, wait for the observable condition or event that signals completion. Do not replace deterministic synchronization with arbitrary sleeps or ever-longer timeouts. Include a bounded timeout with diagnostic state so a genuine hang fails visibly.

### Test quality and anti-patterns

- Assert externally observable behavior and meaningful state changes, not that a mock was called.
- A regression test must fail when the original defect is reintroduced; inspect the assertion and, where feasible, prove this with a mutation or controlled revert.
- Keep tests isolated and deterministic; understand dependency side effects before mocking.
- Avoid broad snapshots unless the snapshot is reviewed as an intentional contract.
- Do not weaken assertions or widen tolerances merely to make a flaky test green; identify the source of nondeterminism.

### Subagent review package

Every delegated task should return: exact files changed; requirement-to-change mapping; tests run with command, exit code and relevant output; tests not run and why; known risks; commit or diff reference. Reviewers receive the approved brief, task plan, base/head refs and verification evidence, not a vague request to 'check the code'.

