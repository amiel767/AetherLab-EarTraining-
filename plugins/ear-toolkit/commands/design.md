---
description: Coordinate product design, art direction, UX, creative exploration and independent visual verification
disable-model-invocation: false
---

# /design — coordinated design workflow

The main session is the orchestrator and remains accountable for the final result. Specialist agents do not invoke one another.

**Operating contract:** read and follow `docs/DESIGN_EXECUTION_PROTOCOL.md` before every design task. It defines scope levels, mandatory resource inspection, skill application, modeling, specialist invocation, evidence and definition of done. This command is the orchestration entry point; the protocol is the source of truth for the detailed procedure.

## 1. Mandatory context and resource inspection

- Follow the repository startup order in `AGENTS.md`, beginning with `AGENT_MASTER.md`.
- Read `docs/DESIGN_EXECUTION_PROTOCOL.md`, `AGENT_DESIGNER.md`, `DESIGN_AGENT.md`, the relevant `DesignKit.md` sections, `design/SOURCES.md`, the applicable kit indexes and `docs/DESIGN_AGENT_ECOSYSTEM.md`.
- Classify the request as `micro`, `component`, `screen` or `system`. Do not downgrade scope to avoid required work.
- Initialize the evidence ledger before implementation:
  `python3 tools/design_evidence.py init --scope <scope> --task '<exact brief>'`.
- Inspect the current implementation, callers, state owner, assets, tokens, screenshots and tests before proposing a replacement.
- Record actual source inspections, resource decisions, UX/modeling notes, specialist invocation/fallback and verification using `tools/design_evidence.py record`; decisions must link to inspected paths.
- Record the actual capture file in the verification event; component/screen/system work must also include tested interactions and an independent critic verdict. Never invent an event, capture, command result or agent invocation to satisfy the gate.
- `design_lookup.py` and `skill_apply.py` append their real tool events automatically while a design ledger is active.
- Run `python3 tools/design_lookup.py --text '<specific UI and behavior from the brief>'`.
- **Do not stop at the lookup output.** Open the relevant index entries, README, actual Kotlin implementation, callers and showcase/captures where available. Confirm API, variants, state behavior, accessibility, dependencies and rendering cost.
- Record every important candidate as inspected and selected/adapted/composed/transformed/rejected. A catalogue hit is not proof of reuse.
- Do not design from memory when the repository contains a relevant implementation or reference.

## 2. Apply skills deliberately

For design work, apply and read:
- `structural-reuse-intelligence`;
- `kit-exploitation-and-modeling`;
- `visual-functional-judgment`.

For `component`, `screen` and `system` work, also apply:
- `design-system`;
- `creative-intelligence`;
- `compose-component-design`;
- `compose-visuals-footguns`;
- `ui-ux-pro-max`.

Use `anti-slop` only for HTML/CSS deliverables; its 73 DOM/CSS guards are not an Android Compose quality gate.

Add task-specific skills such as `design-critique`, `html-to-compose-fidelity`, `mockup-to-android-xml`, `svg-to-android-vector`, accessibility and testing skills when their domain applies.

Use `tools/skill_apply.py` to record actual application. A hook suggestion, skill name in a report or an unopened SKILL.md does not count as application. Generic Skills are not exempt from explicit application when this workflow requires them.

## 3. Specialist discovery and design specification

Use the specialist roles required by the scope:
- `component`: `designer` for the Compose-ready component contract and `design-critic` for independent review;
- `screen`: `ux-architect`, `art-director`, `designer`, `design-critic`, `accessibility-auditor` and `test-engineer`;
- `system`: all screen roles plus `architect`;
- `visual-researcher`: only when external references or asset research materially help.

For custom controls, materially new forms or open-ended modeling, also invoke `creative-modeler`. It must inspect real kit primitives and return transformation strategies, not merely visual adjectives. For architectural placement or state/data-flow changes, consult `architect`.

If the runtime cannot spawn subagents, perform separate, clearly labelled analysis passes in the main session. Never claim that an agent was spawned or a Skill applied when it was not.

Before coding:
- compare the specialist conclusions and resolve contradictions;
- define the UX contract before decoration;
- compare at least two materially different directions for open-ended work;
- record the selected direction and rejected alternative(s);
- define tokens, component structure, interaction states and testable acceptance criteria.

## 4. Modeling and implementation

- Modeling is not optional decoration. For a new or materially redesigned custom control, decompose the source into geometry, semantic role, material/surface, behavior/state, composition and implementation technique.
- Identify the kit source IDs and files, properties preserved/changed/discarded, transformation operations and the reason the result serves the user's intent.
- Produce at least three genuinely different transformation strategies when the brief permits; select by UX fit, coherence, feasibility, accessibility and performance.
- Reuse, adapt, compose, transform or reject only after checking the actual implementation and rendered behavior.
- The main session or explicitly assigned implementation agent implements the selected specification.
- Wire real state, callbacks, navigation, persistence and feedback. A control that only looks interactive is a defect.
- Keep changes scoped. Use existing tokens, architecture and platform conventions. Do not duplicate the kits or design system.
- Do not import Taste Skill's website-specific rules into Compose.

## 5. Independent verification

- Build and run the focused tests prescribed by the repository.
- Capture the actual runtime on the target device/viewport; inspect at real size and relevant density sizes.
- Exercise important controls and edge states. A screenshot does not prove behavior.
- Invoke `design-critic` after implementation, using actual captures and interaction evidence.
- Invoke `accessibility-auditor` and `test-engineer` for screen/system work and whenever component changes affect interaction, accessibility or functional behavior.
- Fix material findings and recapture/retest. Respect the repository's stop rule after repeated failure on the same defect.
- If a device, renderer, test or specialist is unavailable, report the gap. Do not convert missing evidence into PASS.

## 6. Report and definition of done

Report:
- scope and brief interpretation;
- lookup query, returned M/S IDs and local references;
- sources actually opened and inspected;
- resource decision matrix, including rejected candidates and reasons;
- Skills actually applied and agents actually invoked (or unavailable);
- UX flows, control contracts and state matrix;
- design thesis, tokens and Compose-ready specification;
- modeling transformations where relevant;
- files changed, build/tests, captures and interaction checks;
- critic verdict, regressions, risks and unverified gaps.

A design task is not done merely because `design_lookup.py` ran, the app compiled or a screenshot exists. It is done when the user job works, the visual system is coherent, controls behave correctly, relevant resources were genuinely inspected, and the available evidence supports the verdict.
