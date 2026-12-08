---
description: Turn what this session just taught into a lesson and, if durable, a dated wiki page
disable-model-invocation: true
---

The lesson must change a future action. If it only describes what happened, it is a
transcript line, not a lesson.

1. What failed or surprised us? Get the exact command and its output:

```bash
python3 tools/learn_inbox.py --list --limit 10
```

2. Write the lesson with the five fields that make it reusable. `--evidence` is the
command and its real output, never a summary:

```bash
python3 tools/lessons.py add \
  --title "<one line, a rule>" \
  --observation "<what happened, with the numbers>" \
  --root-cause "<the mechanism, not the symptom>" \
  --correction "<the change that fixed it>" \
  --prevention "<the check that catches it next time>" \
  --applies-when "<the situation where it fires>" \
  --evidence "<command> -> <output>"
```

3. If it is a durable fact about the user or the project, add a dated wiki page
(never overwrite an existing one, supersede it):

```bash
python3 tools/memory_wiki.py add --scope user|project|decision \
  --title "<fact>" --body "<what is true, and since when>" \
  --evidence "<source or command>" --confidence high
```

4. Close the inbox entry so the debt count stays honest:

```bash
python3 tools/learn_inbox.py --drain
python3 tools/memory_wiki.py lint
```

Report the lesson path and the one line of `lint` that proves memory is clean.
