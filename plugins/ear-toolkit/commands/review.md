---
description: Conduct a five-axis code review — correctness, readability, architecture, security, performance
disable-model-invocation: true
---

Invoke the code-review-and-quality skill.

Review the current changes (staged or recent commits) across all five axes:

1. **Correctness** — Does it match the spec? Edge cases handled? Tests adequate?
2. **Readability** — Clear names? Straightforward logic? Well-organized?
3. **Architecture** — Follows existing patterns? Clean boundaries? Right abstraction level?
4. **Security** — Input validated? Secrets safe? Auth checked? (Use security-and-hardening skill)
5. **Performance** — No N+1 queries? No unbounded ops? (Use performance-optimization skill)

Categorize findings as Critical, Required, Optional, or Nit.
Output a structured review with specific file:line references and fix recommendations.


## Superpowers-derived review protocol

Review in two passes: (1) compare the diff to the approved spec and acceptance criteria; (2) assess correctness, simplicity, architecture, security, performance and regressions. Findings must include location, impact, evidence and a concrete correction. Distinguish blockers from optional improvements. Review feedback is not an instruction to obey blindly: verify it against this repository, accept and test valid points, or rebut invalid points with code/test evidence.
