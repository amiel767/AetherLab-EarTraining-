---
name: visual-functional-judgment
generic: true
description: Critically evaluate interfaces across intent, hierarchy, visual rendering, interaction behavior, accessibility and user experience. Use for UI design, redesign, screenshot review and component quality checks.
triggers: visual, screenshot, interface, UI, UX, layout, hierarchy, affordance, usability, interaction, design critique, visual QA, capture, interface, visuel, écran, rendu, ergonomie, critique, hiérarchie
paths: DESIGN_AGENT.md, AGENT_DESIGNER.md, DesignKit.md, AGENTS/kits/, app/src/
---

# Visual & Functional Judgment

## Rule
A correct source file is not proof of a good interface. A perfect grid is not proof of a usable experience. Judge the real rendered and interactive result whenever tools permit.

## Five inspection lenses
1. **Intent:** what is the user trying to do, and does the screen support that job?
2. **Structure:** information hierarchy, grouping, reading order, navigation, density and semantic roles.
3. **Visual:** contrast, typography, scale, spacing, alignment, proportions, shape, material, rhythm and consistency.
4. **Behavior:** click/tap result, state transitions, loading, disabled, empty, error, persistence, undo/cancel and repeated actions.
5. **Experience:** discoverability, cognitive load, effort, confidence, accessibility, touch/keyboard behavior and recovery.

## Inspection procedure
1. Read mandatory repository design instructions before visual work.
2. Identify viewport/device, platform, user task and constraints.
3. Inspect source hierarchy and state/interaction wiring.
4. Run the app/page or capture the actual output when possible.
5. Compare rendered result to the reference, project language and acceptance criteria.
6. Interact with important controls; do not infer behavior from appearance.
7. Inspect edge states and responsive/density changes.
8. List concrete defects with evidence, severity, cause and correction.
9. Re-capture/re-test after material changes.

## Critique format
For each finding:
- **Evidence:** exact screen region, state, source or reproduction.
- **Problem:** what fails and for whom.
- **Impact:** usability, comprehension, accessibility, coherence or reliability.
- **Cause:** root cause, not cosmetic symptom.
- **Correction:** specific change.
- **Verification:** how to prove the correction.

Prioritize blockers, high-impact issues, consistency and polish. Avoid vague feedback such as "make it cleaner" or "more modern".

## Anti-illusions
- Compilation does not prove runtime correctness.
- A screenshot does not prove interactions.
- Alignment does not prove hierarchy.
- Visual similarity does not prove semantic equivalence.
- A visually attractive control can still have a misleading affordance.
- A known design pattern can still be wrong for the user's context.
- If visual capture is unavailable, state that visual judgment remains unverified.

## Repository rules
Follow `DESIGN_AGENT.md`, `AGENT_DESIGNER.md`, applicable skills and the repository's precedence map. Inspect the relevant kit before creating a visual component. Keep visual fidelity requirements distinct from areas where creative exploration is permitted.