---
name: context-intelligence
generic: true
description: Build accurate task and project context from conversation, repository facts, prior decisions, files, tools and constraints. Use before complex work, after context switches, or when the user expects continuity.
triggers: context, project context, history, prior work, remember, continue, resume, constraints, decisions, existing files, contexte, historique, reprendre, continuité, mémoire projet
paths: AGENTS.md, AGENT_MASTER.md, PROJECT_CONTEXT.md, .openhands/memory/
---

# Context Intelligence

## Objective
Construct the minimum sufficient, evidence-backed context needed to make the next decision correctly. Context is not a memory dump.

## Retrieval protocol
1. Read the current request and identify named projects, artifacts, decisions and constraints.
2. Follow mandatory project boot instructions. In this repository, read the required agent documents in their prescribed order.
3. Inspect the exact target file and its callers/usages before changing it.
4. Search project indexes, code indexes, kit indexes and skill catalogs before inventing or asking.
5. Retrieve prior conversation/project notes only when they materially affect correctness.
6. Check current tool availability and runtime state; never assume yesterday's environment still exists.
7. Use current external sources only when version, freshness or independent validation matters.

## Context ledger
Keep a compact working ledger:
- **Facts:** directly verified, with source/path/line or tool evidence.
- **Decisions:** explicit choices and their scope.
- **Constraints:** hard limits and protected areas.
- **Preferences:** confirmed and scoped; do not universalize.
- **Hypotheses:** plausible interpretations needing validation.
- **Unknowns:** information genuinely unavailable.
- **Dependencies:** files, APIs, skills, tools or people needed next.

## Relevance filter
Include a fact only if it can change:
- the interpretation of the request;
- the solution or its constraints;
- the risk of an action;
- the verification method;
- the user's expected result.

Prefer indexes and targeted reads over loading entire libraries. Do not discard critical details merely to make the context shorter. Reconstruct a focused excerpt when a large document has already been read.

## Conflict handling
Resolve in this order:
1. safety and platform rules;
2. current explicit user instruction;
3. verified project-specific constraints and precedence;
4. explicit durable user decisions relevant to this project;
5. validated scoped lessons;
6. generic skills and conventions;
7. agent preference.

If two authoritative project sources conflict, report the exact conflict and inspect implementation/history. Do not silently choose the more convenient statement.

## User-context safeguards
- Do not infer sensitive personal attributes.
- Do not store secrets, credentials or identifiers.
- Do not turn one correction into a global preference.
- Separate a user's enduring preference from a one-task instruction.
- If prior context is unavailable, state that; do not fabricate continuity.

## Output
Produce a concise context brief with the task, relevant facts, constraints, assets, assumptions, unknowns and sources. Do not burden the user with the ledger unless it helps resolve a decision.