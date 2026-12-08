---
description: Show what the agent knows about this user and this project, query the wiki, and lint the memory
disable-model-invocation: true
---

Answer from the store, not from memory of the conversation.

1. Core memory (user preferences, high confidence, always injected at session start):

```bash
python3 tools/memory_wiki.py core
```

2. Recall for the current question:

```bash
python3 tools/memory_wiki.py query "<the question or the task>" --budget 600
```

3. Health of the memory: pages, missing evidence, broken supersedes links, stale
claims (project/decision older than 90 days), duplicate titles:

```bash
python3 tools/memory_wiki.py lint
```

4. Shared memory from parallel conversations:

```bash
python3 tools/conv_memory.py --list
```

5. Learning debt:

```bash
python3 tools/learn_inbox.py --count
python3 tools/retro.py --due
```

6. Recall quality (does a question find its page?):

```bash
python3 tools/memory_eval.py --bench
```

7. What the skills chain has actually used:

```bash
python3 tools/skill_ledger.py --report
```

Summarise in at most 8 lines: what is known about the user, what is known about the
project that bears on the current task, and what is wrong with the memory. If a page
looks stale, say which claim you would re-check and how.
