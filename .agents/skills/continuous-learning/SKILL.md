---
name: continuous-learning
generic: true
description: Extract, qualify, store and reuse lessons from task outcomes without overgeneralizing or corrupting user/project memory. Use after meaningful corrections, repeated workflows, failures, explicit preferences or successful experiments.
triggers: learning, lesson, memory, feedback, improve, adapt, retrospective, correction, preference, leçon, apprendre, apprentissage, mémoriser, retour utilisateur, erreur répétée
paths: .openhands/memory/, AGENTS.md, docs/
---

# Continuous Learning

## Objective
Convert experience into future decision quality. Do not store every event; store only information that can improve future work and has a clear scope.

## Record types
- **User preference:** durable cross-task preference explicitly stated or repeatedly supported.
- **Project fact/decision:** architecture, convention, constraint or choice scoped to one project.
- **Method:** repeatable workflow that worked in defined conditions.
- **Lesson:** a failure/surprise with cause, correction and prevention.
- **Task note:** temporary state; expires when the task ends.

Never mix these record types.

## Lesson schema
```yaml
id:
observation:
context:
evidence:
root_cause:
correction:
prevention:
applies_when:
does_not_apply_when:
confidence: low | medium | high
status: candidate | observed | validated | superseded | rejected
source:
created:
last_reviewed:
counterexamples: []
```

## Promotion rules
- One ambiguous reaction → candidate only.
- One clear explicit instruction → apply within the stated scope; do not automatically globalize.
- Repeated consistent behavior across independent tasks → stronger preference evidence.
- Reproduced technical failure with root cause and regression test → validated project lesson.
- Conflicting evidence → retain the conflict and narrow scope; do not average it away.
- Superseded lessons remain traceable and must not silently continue to govern.

## Learning loop
1. Observe outcome and feedback.
2. Compare expected and actual result.
3. Find root cause, not just symptom.
4. Check whether the cause is local, project-specific or general.
5. Draft lesson with applicability and counterexample.
6. Search for duplicates/conflicts.
7. Store in the correct authorized location.
8. Reuse next time and check whether it still applies.
9. Re-evaluate after counterexamples.

## Project lesson storage

For NewKeys project-scoped lessons, use `.openhands/memory/lessons/README.md` and copy `.openhands/memory/lessons/LESSON_TEMPLATE.md`. Write one file per meaningful lesson; do not append raw conversation transcripts. Re-read the file after writing and check scope, evidence, status and privacy.

## Memory safety
Do not store secrets, credentials, sensitive personal attributes or unnecessary identifiers. Do not infer sensitive traits. Do not claim a memory was persisted unless the storage operation actually succeeded. User instructions to forget or avoid a topic take precedence; do not repeat the information.

## Success criterion
A lesson is useful only if it changes a future action or prevents a repeated error. More memory is not automatically better memory.

## Executable in this repo

- Record, recall, promote: `python3 tools/lessons.py add|find|promote`.
- Close the loop: `python3 tools/retro.py` writes `.openhands/memory/retro/AAAA-MM-JJ.md`;
  `--due` exits 1 when a retrospective is owed. `session_start` surfaces it.
- An orchestration failure without a command and its output is refused
  (`tools/orchestrate.py --fail`), so a "lesson" cannot be an assertion.
