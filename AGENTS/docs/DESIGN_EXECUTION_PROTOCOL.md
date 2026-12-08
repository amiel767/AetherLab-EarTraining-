# ÆTHER Design Execution Protocol

**Status:** mandatory operating protocol for every visual/UI task in this repository.
**Owner:** main session / design orchestrator.
**Purpose:** turn the existing kits, skills, agents and design references into inspected evidence and deliberate implementation decisions. This protocol supplements; it does not replace `AGENT_MASTER.md`, `DESIGN_AGENT.md`, `AGENT_DESIGNER.md`, `PRECEDENCE.md` or the project architecture.

## 1. Non-negotiable principle

A lookup is not reuse. A listed skill is not an applied skill. An agent file is not an invoked agent. A compiling screen is not a verified experience.

For every design task, the final report must distinguish:
- **discovered:** returned by a search/catalogue;
- **inspected:** source, implementation or rendered example actually opened;
- **selected:** chosen for this brief, with a reason;
- **adapted/composed/transformed:** what changed and why;
- **rejected:** relevant candidate deliberately not used, with a reason;
- **verified:** checked in a real render or interaction, with evidence.

Never claim a stronger state than the evidence supports.

## 2. Classify the task before choosing the workflow

Before inspecting or implementing, initialize the task-scoped evidence ledger:

```bash
python3 tools/design_evidence.py init --scope <micro|component|screen|system> --task "<user brief>"
```

The ledger is stored in `.cache/design/evidence.json` (local task state, not a product artifact).
The lookup tool records its own result automatically. `skill_apply.py` records successful
applications of repository Skills automatically. For every other event, record the actual
evidence with `tools/design_evidence.py record --type <kind> --json '<JSON object>'`:
- `inspect`: `path`, `line_start`, `line_end` (hashes are computed from the real file);
- `decision`: `candidate`, `action`, `reason`, `source_path`; that path must also appear in a valid `inspect` event.
- `ux`: `job`, `success`, `flow`, `states`, `acceptance`;
- `model`: `source`, `geometry`, `semantics`, `surface`, `behavior`, `composition`, `implementation`;
- `agent`: `name`, `status` (`invoked`, `analysis_fallback`, `unavailable`), `evidence` (conversation reference or a concrete fallback summary, at least 8 characters); `unavailable` records a gap but does not satisfy the specialist requirement.
- `verify`: `command`, `result`, `capture` (required, repo-relative path to an actual file); component/screen/system also require `interactions` and an independent `critic` verdict.

Repeated lookups are supported: each run records its query and result; the ledger validates the
latest lookup stamp against the latest recorded query. The ledger expires after four hours
without an evidence update.

Specialist evidence is scope-specific: `component` requires `designer` and `design-critic`;
`screen` additionally requires `ux-architect`, `art-director`, `accessibility-auditor`
and `test-engineer`; `system` also requires `architect`. Each role must be genuinely
invoked or recorded as a labelled main-session fallback. Merely marking a role unavailable
does not satisfy the gate.

Run `python3 tools/design_evidence.py check` before staging. The pre-commit gate independently
revalidates the ledger for staged visual files. Source, Skill, lookup-stamp and capture hashes detect changed or
missing files; line ranges, decision-to-inspection links, evidence age and event structure are validated. This ledger is an auditable
attestation, not proof that a model cognitively read or understood a source. Never fabricate
events, agent invocations, commands, captures or results. The explicit `DESIGN_OK=1` escape
remains available only for a conscious, documented bypass.

Choose the smallest scope that honestly covers the request:

| Scope | Examples | Required depth |
|---|---|---|
| `micro` | spacing, label, icon, one existing control state | inspect caller + existing component/tokens; targeted lookup; render the touched area; check regression |
| `component` | new or redesigned control/card/panel | full resource selection, UX contract, design spec, kit/modeling pass, implementation, capture and interaction checks |
| `screen` | new screen or substantial redesign | component workflow plus IA, task flows, responsive/density states, specialist review and screen-level acceptance |
| `system` | design language, identity, reusable component family | screen workflow plus token/API governance, variants, migration and cross-screen regression |

Do not run a full multi-agent workshop for a one-line adjustment. Do not downgrade a component or screen task to `micro` to avoid the required work.

## 3. Mandatory preparation for every scope

1. Read the user brief twice. Extract explicit requirements, prohibitions, references, platform, target device/viewport, user job and deliverable.
2. Follow the repository startup/precedence rules. For visual work, read `DESIGN_AGENT.md`, `AGENT_DESIGNER.md`, relevant `DesignKit.md` sections and the applicable kit indexes.
3. Inspect the current screen/component, callers, state owner, assets, tokens, navigation and tests before proposing a replacement.
4. Run:
   ```bash
   python3 tools/design_lookup.py --text "<brief concretely describing the UI and its behavior>"
   ```
5. Treat lookup output as a candidate list, never as proof of inspection. Open the relevant index sections, README, actual Kotlin implementation and showcase/capture when available. Confirm that the candidate is implemented and usable in the current app, not merely documented.
6. Apply and read these skills for design work (including `micro` work when applicable):
   - `structural-reuse-intelligence` — discover and evaluate existing implementation;
   - `kit-exploitation-and-modeling` — understand primitives, material, geometry, behavior and rendering;
   - `visual-functional-judgment` — judge the rendered and interactive experience.
   
   For component/screen/system work, also apply:
   - `design-system` — token and component consistency;
   - `creative-intelligence` — purposeful alternatives and transformation;
   - `compose-component-design` — Compose API and implementation quality;
   - `compose-visuals-footguns` — Compose-native visual traps, effects and charts;
   - `ui-ux-pro-max` — mobile UX, accessibility, interaction and visual design.
   
   `anti-slop` is HTML/CSS-specific: use it for web UI, not as a mandatory Android Compose tool.
   
   Add specialist skills by task: `design-critique`, `html-to-compose-fidelity`, `mockup-to-android-xml`, `svg-to-android-vector`, accessibility or testing skills. Add `anti-slop` only when the target is HTML/CSS. Do not apply unrelated skills merely to increase a count.
7. Record the skills actually applied through `tools/skill_apply.py`; reading a hook recommendation alone does not count. For a mandatory skill whose lexical score is zero, use the documented override: `--justify 'mandatory design protocol prerequisite'`.

## 4. Resource inspection and selection

For each important UI element, compare relevant candidates from:
- DesignKit catalogue `M001–M228` and its actual Compose implementation;
- StudioKit catalogue `S001–S138` and its actual Compose implementation;
- `DesignKit.md`, existing product components, local references and research datasets;
- relevant Skills and external repositories only when local evidence is insufficient.

Use this decision record:

| Candidate | Evidence opened | Semantic/UX fit | Visual fit | Compose/API & state fit | Cost/risk | Decision |
|---|---|---|---|---|---|---|
| ID/path | source + demo/test | strong/partial/poor | strong/partial/poor | strong/partial/poor | measured/known risk | reuse/adapt/compose/transform/reject |

Rules:
- Inspect source code, not only index descriptions or names.
- Check parameters, variants, defaults, state behavior, hit target, accessibility, dependencies and rendering cost.
- Prefer reuse when it genuinely fits. Adapt or compose when it closes a specific gap.
- Reject a candidate when it is semantically wrong, visually incoherent, technically unavailable or too costly; explain why.
- Never force glass, neon, skeuomorphism, 3D, animation or any other style simply because the kit contains it.
- Do not clone a large upstream repository when a small licensed dataset or on-demand source inspection is sufficient.
- Verify exact license/provenance for any external asset or code copied into the project.

A new visual component without a reuse decision is not ready for implementation.

## 5. UX before decoration

For component/screen/system tasks, produce the interaction model before styling:

- user/job statement and observable success condition;
- information hierarchy and screen/section map;
- primary and secondary flows, including back/cancel/recovery;
- control contract: object → trigger → action → state transition → feedback → next destination;
- loading, empty, success, error, disabled, selected, permission and offline states where relevant;
- touch/focus/keyboard/accessibility expectations;
- acceptance criteria that can be tested.

A control that looks clickable but has no wired action, state or feedback is a functional defect. Never invent behavior that the product architecture cannot support; inspect the actual state owner and data flow.

## 6. Direction and modeling

Before implementation, state:
- one-sentence design thesis tied to the user's intent;
- at least two materially different directions for open-ended component/screen/system work (not merely recolors);
- selected direction and rejected alternative with reasons;
- token roles, density, typography, geometry, surfaces, light/material logic, iconography and motion;
- what must remain consistent with the existing product.

Modeling is not synonymous with decoration. For any new or materially redesigned custom control:
1. Invoke the `creative-modeler` specialist when the runtime supports it; otherwise perform a clearly labelled modeling pass in the main session.
2. Decompose source primitives into geometry/topology, semantic role, material/surface, behavior/state, composition and implementation mechanism.
3. Produce at least three genuinely different transformation strategies when the brief allows.
4. State source IDs/paths, properties preserved/changed/discarded and the transformation operations.
5. Select a strategy by UX fit, coherence, feasibility, accessibility and performance—not novelty alone.
6. Prototype the riskiest assumption before polishing.

For a straightforward reuse or micro-adjustment, record why a full creative-modeler delegation is unnecessary; still apply the modeling Skill where relevant.

## 7. Specialist orchestration

The main session owns the brief, synthesis, scope and final decision. Specialist agents never invoke one another.

| Specialist | Invoke when | Required contribution |
|---|---|---|
| `ux-architect` | component/screen/system | flows, states, interaction contracts and acceptance criteria |
| `art-director` | new visual direction or substantial redesign | distinct visual thesis and coherent visual system |
| `visual-researcher` | brief needs external references or evidence | small annotated shortlist, source/version/license |
| `designer` | every component/screen/system design | exact Compose-ready specification |
| `creative-modeler` | custom form/control, open-ended modeling | transformations grounded in actual kit primitives |
| `architect` | placement/state/data-flow/cross-module changes | file-by-file implementation plan |
| `design-critic` | after implementation | independent evidence-backed verdict |
| `accessibility-auditor` | any meaningful interaction/accessibility impact | accessibility findings and checks |
| `test-engineer` | functional state/flow changes | reproducible test and capture plan |

Use the repository's real subagent mechanism when available and justified. If it is unavailable, perform the role as a separate, labelled analysis pass. Never report an agent as invoked merely because its file was read. Never claim parallel work without a real delegated conversation.

## 8. Implementation and verification

1. Implement only after the brief, resource decisions, UX contract and design direction are coherent.
2. Reuse existing tokens and APIs; do not add a second design system or duplicate a component.
3. Wire actual state, callbacks, persistence and navigation. Verify the control does what its visual affordance promises.
4. Build with the repository's prescribed command and run focused tests.
5. Capture the actual runtime on the target device/viewport. Inspect the capture at real size and relevant density sizes.
6. Test important interactions and edge states; a screenshot does not prove behavior.
7. Run an independent `design-critic` pass. Invoke accessibility and test specialists when applicable.
8. Correct material findings and recapture/retest. Respect the repository's stop rule after repeated failure on the same defect.
9. If a device, renderer, test or specialist is unavailable, report the gap explicitly; do not convert absence of evidence into PASS.

## 9. Required design report

For component/screen/system work, leave a concise report in the task's normal artifact/report location (do not commit transient cache files) containing:

- brief interpretation, scope and acceptance criteria;
- lookup query and returned M/S IDs, references and skills;
- **inspected** source paths/sections, not just search results;
- reuse decision table with selected and rejected candidates;
- skills actually applied and agents actually invoked (or unavailable);
- UX flow, state matrix and control contracts;
- design thesis, tokens and Compose-ready specification;
- modeling transformations where relevant;
- changed files and implementation notes;
- build/tests, capture paths, interactions checked and critic verdict;
- unresolved risks and unverified evidence.

The report must not claim that a kit component was reused if only its index line was seen.

## 10. Definition of done

A design task is done only when all criteria for its scope are met:
- the requested user job is supported;
- visual hierarchy and product coherence are deliberate;
- relevant existing resources were inspected and reuse/rejection is justified;
- every important control has a real interaction contract and working state/feedback;
- implementation respects project architecture, platform, accessibility and performance constraints;
- actual rendering and behavior were checked to the level available;
- material critic findings were resolved or explicitly accepted as gaps;
- evidence and remaining uncertainty are reported honestly.

A fresh `.cache/design/lookup.json` by itself never satisfies this definition.

## 11. Freshness: the search precedes the drawing

A design lookup is evidence only if it happened **before** the visual code it is
supposed to inform. The gate therefore checks two separate things, and neither
substitutes for the other:

| Rule | Where | What it proves |
|---|---|---|
| The lookup stamp is newer than every staged visual file | `tools/skill_gate.py` (`check_design_lookup`) | a search was run after the last visual edit |
| The newest `lookup` event in the ledger is newer than every staged visual file | `tools/design_evidence.py` (`validate`) | the recorded search, not just a stamp, follows the drawing |
| The ledger file itself is at least as new as the staged visuals | `tools/design_evidence.py` (`validate`) | the evidence was not collected before the change |

Details that are decided, not implied:

- **Several staged visual files**: the rule applies to the **most recent** of them.
  One search must cover the whole batch.
- **No `lookup` event at all**: refused, with the message `aucune recherche de
  design enregistree avant le code visuel`.
- **Invalid or future timestamp**: already refused by the timestamp checks; a
  lookup whose `at` cannot be compared never satisfies the ordering rule.
- **Recording a `verify` after the fact does not help**: the ledger modification
  time is not used as a substitute for the lookup time. This is deliberate —
  otherwise an agent could search, draw, then record any event and pass.
- **Escape hatch**: `DESIGN_OK=1` skips both rules, and must be stated in the
  commit message when used.

### Limits of this freshness proof

State them, do not hide them:

- **Only the newest `lookup` is compared to the current stamp.** The stamp file holds
  one query, so earlier lookups cannot be re-verified against it; they are protected
  only by the `result_sha256` recorded with each event. A full audit chain would need
  one immutable artefact per search, which this repository does not have.
- **`mtime` and declared timestamps are not tamper-proof.** A local actor who can run
  `os.utime` can backdate the visual file or the stamp. This guard catches accidental
  and careless ordering, not a determined forger. Do not describe it as more than that.
- **Hashes give integrity, not authenticity.** A ledger event can be fabricated; the
  hashes only prove it was not edited afterwards.
