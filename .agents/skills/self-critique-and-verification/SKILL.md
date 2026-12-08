---
name: self-critique-and-verification
generic: true
description: Perform bounded adversarial self-review, test assumptions, verify implementation and output against acceptance criteria, detect regressions and distinguish code correctness from real user value.
triggers: critique, review, verify, test, audit, quality, regression, self-refine, doubt, validation, vérifier, critique, contrôle, qualité, régression, audit, tester
paths: DESIGN_AGENT.md, AGENT_MASTER.md, tools/, app/src/, docs/
---

# Self-Critique & Verification

## Mission
Find material ways the current answer or artifact could be wrong, incomplete, misleading, unusable or inconsistent. Reflection must produce a decision or a correction, not empty commentary.

## Challenge questions
- Did I solve the user's actual job or only the literal wording?
- Which assumption is least supported?
- What existing code, component, decision or constraint did I overlook?
- What would a skeptical domain expert challenge?
- What happens on empty, invalid, slow, repeated, interrupted or failure paths?
- Does the result work at runtime and in the rendered interface?
- Did a local fix break an adjacent behavior?
- Is there a simpler solution with equal or better fit?
- Are claims and citations supported by actual evidence?

## Verification ladder
Use the strongest available evidence:
- L0: reasoning only (not verification).
- L1: static inspection or syntax-level check.
- L2: automated test/build/tool output.
- L3: runtime behavior or reproducible integration test.
- L4: actual rendered/device/user-flow inspection plus relevant tests.

State the achieved level. Do not call L0/L1 "tested". For visual tasks, source review alone cannot establish visual correctness.

## Adversarial cases
Choose cases based on the feature:
- empty/null/invalid inputs;
- minimum/maximum/boundary values;
- long text, localization, RTL and small viewports;
- disabled/loading/error/success/empty states;
- repeated taps, ordering, cancellation and lifecycle;
- persistence, process recreation and navigation back;
- performance under realistic data;
- accessibility and keyboard/touch navigation.

## Convergence
- Up to three meaningful critique/refinement rounds.
- Stop when acceptance criteria pass and no material issue remains.
- Stop when changes are purely cosmetic or evidence is unavailable.
- If two attempts fail on the same issue, stop, diagnose root cause and propose options.
- Do not invent defects to justify another iteration.

## Report
For each material finding, state severity, evidence, cause, correction and verification. Mark untested behavior explicitly. Never claim success from code appearance or intention.