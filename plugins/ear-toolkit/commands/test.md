---
description: Run TDD workflow — write failing tests, implement, verify. For bugs, use the Prove-It pattern.
disable-model-invocation: true
---

Invoke the test-driven-development skill.

For new features:
1. Write tests that describe the expected behavior (they should FAIL)
2. Implement the code to make them pass
3. Refactor while keeping tests green

For bug fixes (Prove-It pattern):
1. Write a test that reproduces the bug (must FAIL)
2. Confirm the test fails
3. Implement the fix
4. Confirm the test passes
5. Run the full test suite for regressions

For browser-related issues, also invoke browser-testing-with-devtools to verify with Chrome DevTools MCP.


## Superpowers-derived test discipline

Use RED → GREEN → REFACTOR for behavior changes and bug fixes. Confirm the new test fails for the expected reason before implementation, then confirm it passes after the smallest fix. For bugs, root-cause investigation precedes the test/fix cycle. Do not force TDD on static documentation-only changes; validate those structurally and with pressure scenarios where appropriate. Never report a test as passing without running it and reading its exit status.
