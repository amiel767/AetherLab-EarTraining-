---
name: deepseek-flash-operating
triggers: deepseek, v4.1, flash, reasoning, thinking, reasoning_content, empty response, finish_reason, tool calling, scaffold, context
description: Operating rules for driving DeepSeek V4.1 Flash (deepseek-flash) as an agent model. Use when a reply comes back empty, when tool calls fail or loop, when deciding a reasoning budget, when a prompt scaffold grows heavy, or when tuning sampling. Grounds each rule in the model card, the API docs or the tech report rather than R1-era folklore.
---

# DeepSeek V4.1 Flash, as an agent model

Everything below is from the model card, the API docs, the vLLM recipe and the
tech report (September 2026), not from V3/R1 habits.

## The five facts that change behaviour

1. **Thin scaffolds win.** At maximum effort, same checkpoint: DSH Minimal 72.6 vs
   Claude Code 69.8 on DeepSWE v1.1; Terminal-Bench 2.1 90.6 vs 88.0. The minimal
   scaffold's whole system prompt is one sentence. The tech report says scaffold
   choice matters as much as the effort tier once a task is near saturation.
   Consequence here: keep the always-on payload small and load detail on demand.
   Measure it with `python3 tools/scaffold_audit.py`.

2. **Thinking is on by default.** `reasoning_effort` is a 1-100 budget; the hosted
   API maps `low=50`, `high=75` (default), `max=100`. In thinking mode
   `temperature`, `top_p`, `presence_penalty` and `frequency_penalty` are ignored.
   Non-thinking defaults: `temperature=1.0`, `top_p=0.95`.

3. **A small `max_tokens` reads as a broken model.** The trace spends the budget,
   then `content` is empty with `finish_reason=length`. Give room, or set
   `thinking: {"type": "disabled"}` / `reasoning_effort="none"` for routine work.
   Diagnosis: empty content + `finish_reason=length` is a budget bug, not a model bug.

4. **With `tools`, replay `reasoning_content`.** Every earlier assistant message in
   a tool-carrying conversation must carry its `reasoning_content` back, including
   turns without a tool call, or the API returns 400. Without `tools`, earlier
   reasoning is ignored and need not be sent.

5. **V4 is not R1.** The old advice "no system prompt, no few-shot" is not restated
   anywhere in V4 docs; the V4 encoding places the system prompt right after BOS and
   the API examples use an ordinary system prompt. Treat that folklore as obsolete.

## First, check the reasoning is actually running

A reasoning model can be served with thinking off. Measured on OpenHands Cloud
(2026-12-02): conversation `9c93aa40` used `openhands/deepseek-v4.1-flash` with
`reasoning_effort=high` and `extended_thinking_budget=200000`, and its metrics
reported **`reasoning_tokens: 0`** over 251,889,576 prompt tokens. Verified at source level: `chat_options.py` emits a `thinking` block only when
`thinking_mode == "manual"`, and `model_features.py` gives DeepSeek no manual or
adaptive entry. So **no thinking block is ever requested** for this model, while
`reasoning_effort` may still be sent (LiteLLM reports support). 12 conversations
all show `reasoning_tokens=0`. Caveat: that field is proxy-reported, so 0 can
mean "not reported"; the source-level fact is the one that holds.

```bash
python3 tools/model_probe.py --conv <ID> --require-reasoning   # exit 1 if 0
```

If it exits 1, the "weak logic" is a configuration problem, not a capability
problem. Fix the model choice or the request body (`thinking: {"type":
"enabled"}`) before tuning prompts.

### Enabling it is a platform-side change

From inside a conversation you cannot force it: the short-lived key from
`OH_LLM_API_KEY_REFRESH_URL` lists the allowed models (`/v1/models` -> 2 ids) but
every `/v1/chat/completions` call returns 403 `Request rejected by proxy policy`,
with or without a `thinking` field (4 body variants tested, 2026-12-02). Levers,
in order: (1) the platform classifies the id as extended-thinking; (2) pick a
model whose SDK entry sets `thinking_mode` manual; (3) a custom model with your
own DeepSeek key and `thinking: {"type": "enabled"}`. Without native thinking, the
only fallback is an explicit scratchpad step in the prompt.

## Tool loops

- Describe when **not** to use a tool (negative constraints). It measurably cuts
  wrong-tool picks.
- Use `enum` for closed sets; keep `required` minimal.
- Bound the loop (`max_turns`, consecutive identical calls -> stop).
- Validate arguments before executing; return the error string as the tool result.
- Truncate or summarise large tool outputs before appending them to context.

## Budgets

| Task | Effort | Notes |
|---|---|---|
| rename, extract, format | `none` / `low` | no trace, fast |
| normal coding / review | `high` | default |
| architecture, hard debug, design | `max` | give `max_tokens` room |

## When it looks weak

Before blaming the model, check in this order:

1. `python3 tools/scaffold_audit.py` — is the scaffold over budget?
2. `python3 tools/memory_stress.py --bench` — does the right fact even reach the prompt?
3. `python3 tools/design_stress.py --bench` — does the kit lookup find the entry?
4. `python3 tools/router_stress.py --bench` — is the right skill being selected?
5. `finish_reason` and `content` emptiness — budget, not capability.

## Sources

- Model card: 552B MoE, 1M context, 384K output, effort 1-100.
- API: `deepseek-flash`, `thinking`, `reasoning_effort`, `reasoning_content` replay.
- Tech report Table 4 and appendix B (scaffold comparison).
- vLLM recipe: sampling and the empty-content trap.
