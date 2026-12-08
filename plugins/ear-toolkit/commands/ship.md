---
description: Run the pre-delivery review using independent specialist subagents, then synthesize a go/no-go recommendation with verification evidence and rollback plan
disable-model-invocation: true
---

Invoke the shipping-and-launch skill and the superpowers-workflow method.

`/ship` is a review and readiness workflow. It does **not** deploy, merge, push, publish or delete anything. A GO verdict is a recommendation, not authorization to perform an external side effect.

## Phase 0 — Establish the exact candidate

1. Read the approved spec/plan and acceptance criteria.
2. Run `git status --short`, identify the current branch and base, and inspect the diff/commit range.
3. Confirm the review scope and ensure unrelated user changes are not included.
4. Identify the repository's real build/test commands from `AGENTS.md` and applicable skills. For this Android/Compose repository, do not substitute web-only checks such as Core Web Vitals.
5. If the branch, base or change scope is unclear, stop and clarify before review.

## Phase A — Independent specialist review

Prefer read-only subagent reviews with bounded scopes:

1. **code-reviewer** — spec compliance, correctness, simplicity, architecture and performance.
2. **security-auditor** — trust boundaries, input validation, secrets, permissions and dependency/security risks.
3. **test-engineer** — test quality, regression coverage, edge cases and missing decisive tests.
4. Add **accessibility-auditor** for UI changes; add **design-critic** for visual/runtime work.

For OpenHands, the repository-native subagent mechanism is `tools/subagent.py`, not Claude Code's Agent tool:

- Check availability/capacity with `python3 tools/subagent.py --check` when the required API key is available.
- Dispatch a self-contained prompt using `python3 tools/subagent.py --ask '<bounded review prompt>' --repo amiel767/AetherLab-EarTraining- --branch '<current-branch>' --wait 600`.
- Name the required environment key in the command when the runtime requires explicit secret injection: `OPENHANDS_API_KEY` (or the configured `OPENHANDS_CLOUD_API_KEY`). Never print its value.
- Respect the five-active-conversation ceiling. Each conversation provisions a separate sandbox and may incur cost; do not fan out casually.
- Parallelize only when the runtime can launch concurrent calls safely and the active-conversation budget permits it. Otherwise run reviewers sequentially and report that they were sequential. Never claim parallel execution when it did not occur.
- If delegation is unavailable, perform the review in the current session or report the missing review dimension. Never fabricate subagent reports.

Every reviewer receives the same approved brief and exact base/head refs, but a distinct review responsibility. Reviewers are read-only: they must not modify the branch.

## Phase B — Synthesize and verify

1. Separate **spec compliance** from **implementation quality**.
2. Deduplicate findings and classify them:
   - **Critical** — security, data loss, broken core behavior or violated hard invariant.
   - **Required** — acceptance criterion unmet or decisive verification missing.
   - **Optional** — useful improvement that does not block delivery.
   - **Nit** — cosmetic or stylistic.
3. A blocking finding must include exact file/line, violated criterion/invariant, evidence, impact and a concrete correction. Preferences and speculation are not blockers.
4. Verify reviewer claims against the actual branch. Accept correct feedback; rebut incorrect feedback with code/test evidence.
5. Run fresh focused tests, regression tests and build checks. Read the exit codes and relevant output. A subagent's report is not a substitute for verification.
6. For visual work, inspect actual captures and interaction behavior; compilation alone is not a visual or UX pass.
7. Record checks not run and why. Do not turn missing evidence into a green status.

## Phase C — Decision and rollback

Return:

```markdown
## Delivery Decision: GO | NO-GO | GO WITH GAPS

### Blockers
- [Finding + file:line + criterion + evidence]

### Optional improvements
- [Finding + rationale]

### Verification
- [Command] — [exit code and observed result]
- Not run: [check + reason]

### Specialist reports
- [Persona, actual execution mode, conversation/report reference, findings]

### Remaining risks
- [Risk + mitigation]

### Rollback
- Trigger conditions
- Exact rollback/recovery steps
- Data or migration caveats
```

## Rules

- Never trust a report without checking the underlying diff and evidence.
- Never soften a material defect to reach GO.
- Do not block on speculative or out-of-scope perfection.
- A Critical finding defaults to NO-GO unless the user explicitly accepts the risk.
- A missing specialist or unavailable runtime must be reported honestly.
- Do not merge, push, publish, deploy, discard or delete branches/worktrees without explicit authorization.
- Before claiming completion, run the relevant fresh verification and state exactly what was and was not checked.
