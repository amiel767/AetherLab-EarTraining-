# Project Learning Ledger

This directory stores **project-scoped, evidence-backed lessons** extracted from meaningful work. It is not a transcript and must not become a dumping ground for every user reaction.

## Rules
1. Create one Markdown file per lesson: `YYYY-MM-DD-short-slug.md`.
2. Start every lesson with the schema in `LESSON_TEMPLATE.md`.
3. A new lesson starts as `candidate`, unless the user explicitly confirms a scoped rule or a reproducible technical failure has been demonstrated.
4. Promote to `validated` only after repeated evidence, a discriminating test, or explicit confirmation appropriate to the lesson type.
5. State both where the lesson applies and where it does not apply.
6. Search existing lessons before creating a duplicate. If evidence conflicts, narrow the scope and document the counterexample.
7. Keep superseded lessons for traceability; mark them `superseded` and link the replacement.
8. Never store secrets, credentials, sensitive personal information or unnecessary identifiers.
9. Do not silently rewrite `AGENTS.md`, `AGENT_MASTER.md`, skills or project constraints because of one observation. Propose a rule change separately and preserve reviewability.

## Lesson lifecycle

`candidate → observed → validated → superseded | rejected`

- **candidate:** plausible lesson, insufficient evidence.
- **observed:** seen more than once or reproduced, but not yet generalized.
- **validated:** evidence and scope are strong enough for reuse.
- **superseded:** a newer or more accurate lesson replaces it.
- **rejected:** investigation disproved the initial interpretation.

## When to write
Write a lesson when a task reveals a reusable root cause, a repeated workflow that materially improves quality/cost, a confirmed user preference with clear scope, or a regression-prevention rule.

Do not write a lesson for routine success, a one-off cosmetic choice, an ambiguous reaction or a fact already documented authoritatively elsewhere.

## Required verification
After writing, re-read the lesson and check:
- scope is explicit;
- evidence is linked or described;
- cause is distinguished from symptom;
- confidence/status is honest;
- no sensitive data is included;
- no existing rule is silently contradicted.

The operating skill is `.agents/skills/continuous-learning/SKILL.md`.
