---
name: research-intelligence
generic: true
description: Conduct broad, structured and evidence-driven research; discover primary sources, compare methods, inspect implementations, track uncertainty and extract reusable knowledge. Use for unfamiliar, current, contested or high-impact topics.
triggers: research, deep research, search, investigate, sources, benchmark, compare, study, documentation, latest, recherche, approfondie, sources, comparer, étudier, veille, apprendre
paths: .agents/skills/deep-research/, docs/, tools/
---

# Research Intelligence

## Research contract
Before searching, define:
- decision/question the research must support;
- subquestions and scope;
- freshness/version requirements;
- evidence standard;
- expected deliverable;
- stopping condition.

## Discovery
Break the topic into independent subquestions. Search broadly enough to find competing approaches, not merely confirm the first idea.

Prioritize:
1. primary documentation and specifications;
2. original papers, benchmarks and datasets;
3. source code, tests and issue discussions;
4. credible engineering reports and practitioner experience;
5. community discussion for real-world friction, labeled as anecdotal.

## Evaluation
For each source, record:
- author/issuer and date;
- version and applicability;
- primary/secondary/anecdotal type;
- method and sample limitations;
- claims supported;
- contradictions and dependencies.

Open the source before relying on it. Recency matters for current APIs, versions and product capabilities. For high-impact claims, seek independent corroboration. A large result count is not proof of coverage.

## Synthesis
Separate:
- verified facts;
- source claims;
- cross-source synthesis;
- hypotheses;
- recommendation and rationale;
- unresolved questions.

Compare alternatives on capabilities, limitations, cost, complexity, safety and integration effort. Include negative evidence and failed approaches when available.

## Learning
Extract reusable methods only after checking source credibility and applicability to the project. Store source URLs, dates, versions and scope. Do not turn an experimental technique into a project rule without validation.

## EarTraining research
Use the repository's `deep-research` skill and tooling where applicable, but verify the actual runtime and network capabilities. Do not repeat its known limitations as universal facts without rechecking. For implementation, inspect upstream source/docs for exact APIs and version compatibility.

## Stop condition
Stop when the decision is supported by sufficient independent evidence, remaining uncertainties are explicit, and additional search is unlikely to change the recommendation. Report coverage and blind spots; never claim exhaustive research without a defined, completed coverage method.