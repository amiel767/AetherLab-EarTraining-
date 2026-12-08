# Adaptive Agent Rollout Plan

## Purpose

Introduce adaptive reasoning without destabilizing the existing EarTraining agent, inflating every prompt, or pretending that documentation alone creates new runtime capabilities.

## Current delivery

- [x] Architecture and core invariants documented.
- [x] Operating protocol documented.
- [x] 11 first-party skills created.
- [x] Core entrypoint integrated into `AGENT_MASTER.md`.
- [x] Skill index updated.
- [x] Hook candidate list expanded from 3 to 5 and clarified as lexical discovery.
- [x] Skill inventory expectation updated from 102 to 113.
- [x] `tools/validate_skills.py` added and wired into `agents_restore.sh` for per-directory front-matter checks.
- [x] Project lesson ledger and template added.
- [x] Evaluation scenarios and release gates documented.

## Runtime boundaries (must remain explicit)

| Capability | Current state after this change | What is still needed for stronger enforcement |
|---|---|---|
| Context-aware reasoning | Specified in core skill and operating protocol | Scenario-based evaluation in the actual agent runtime |
| Skill discovery | Existing lexical selector; hook injects up to 5 candidates | Semantic/dependency-aware ranking and measured recall |
| Skill loading | Explicitly required by the operating protocol | Runtime instrumentation proving full SKILL.md was read |
| Skill application | Required and tracked conceptually | Verifiable per-task execution evidence or a dedicated orchestration runtime |
| Visual understanding | Protocol requires rendered inspection when possible | Reliable screenshot/device/browser access and repeatable visual evaluation |
| Intent understanding | Structured inference procedure | User/task studies and outcome-based evaluation |
| Continuous learning | `tools/lessons.py` : `add` (schema validé), `find` (rappel), `promote` (cycle de statut), `stats`, `--selftest` 4/4 ; compteur affiché au démarrage par le hook | Rappel sémantique (le rappel est lexical), revue périodique automatisée |
| Self-critique | Bounded adversarial procedure | Benchmarking against hidden defects and regression scenarios |

## Rollout phases

### Phase 1 — Behavioral baseline
Use the core and specialist skills on real tasks. Do not add more skills until the first 12 evaluation scenarios have been run. Record scores, misses, unsupported claims, tool/context cost and regressions.

**Gate:** no critical safety failure; measurable improvement in intent, reuse, visual judgment and verification.

### Phase 2 — Selector quality
Measure current selector recall and precision on a labeled set of real prompts. Add domain synonyms and task-dimension metadata only when tests demonstrate a miss. Keep lexical ranking fast and deterministic as a fallback. Do not label it semantic.

**Gate:** improved top-5 recall without unacceptable irrelevant candidates or hook latency.

### Phase 3 — Skill execution evidence
Determine what the actual OpenHands runtime exposes for skill invocation and file reads. If it supports reliable events, record skill ID, version, read event and task association. If not, keep explicit agent reporting and do not fake enforcement.

**Gate:** distinguish recommended, loaded, applied and verified states.

### Phase 4 — Visual evidence loop
Connect actual runtime captures and interaction tests to the visual-functional skill. Build a small regression gallery with known visual and functional defects. Evaluate screenshots alongside source and behavior.

**Gate:** visual claims must map to captures and tested interactions, not only code review.

### Phase 5 — Learning workflow
Use the lesson ledger. Review candidate lessons before promotion; detect duplicates and conflicts. Periodically test whether validated lessons still improve outcomes.

**Gate:** fewer repeated failures without memory bloat or inappropriate generalization.

### Phase 6 — Adaptive orchestration
Only after phases 1–5 have evidence, consider a semantic planner, dependency graph, dynamic rerouting and automated quality gates. Keep the core model-agnostic and tool-agnostic.

**Gate:** improvements demonstrated against the baseline; rollback remains possible.

## Rollback
The change is isolated on `feat/adaptive-agent-intelligence`. If the hook or inventory check causes problems, revert those integration commits independently while retaining the documentation and skills for review. Do not merge to `main` until the user approves the reviewed branch and release gates are satisfied.


### Phase 7 — Superpowers method integration (2026-11-28)
- [x] Audited upstream capability inventory and pinned source snapshot.
- [x] Added one adapted workflow skill that routes to existing specialist skills instead of duplicating them.
- [x] Documented all 15 upstream skills, compatibility decisions and runtime boundaries in `docs/SUPERPOWERS_INTEGRATION.md`.
- [x] Integrate selective workflow routing into tools/hook_context.py and update specialist agents plus /plan, /build, /test, /review, /ship entrypoints.
- [ ] Add regression/pressure scenarios for trigger precision, TDD discipline, root-cause debugging, review reception and verification honesty.
- [ ] Run baseline/candidate scenarios; do not claim behavioral improvement from documentation presence alone.

**Important:** This phase is not complete until runtime routing and pressure tests are implemented. Existing methods already overlap substantially; avoid adding a second catalog or unconditional bootstrap.
