---
name: intent-reasoning
generic: true
description: Infer the practical user goal behind requests and interface elements, map actions to outcomes, and distinguish observed behavior from intended behavior. Use for ambiguous requirements, UX decisions, buttons, menus, navigation and workflows.
triggers: intent, user goal, user journey, button, click, action, destination, navigation, workflow, affordance, usability, pourquoi, intention, bouton, clic, destination, parcours, expérience utilisateur
paths: DESIGN_AGENT.md, AGENT_DESIGNER.md, app/src/, design/
---

# Intent Reasoning

## Core question
Do not ask only "What is this element?" Ask "What is the user trying to accomplish here, in this situation, and what should happen next?"

## Intent frame
For a request or UI element, identify:
- actor and context;
- trigger or need;
- object/task being acted on;
- expected action;
- expected state change or result;
- confirmation/feedback;
- next useful destination;
- failure, cancellation and recovery path;
- success condition from the user's perspective.

A compact statement:
> The user is trying to [job] in [situation]. They use [control/workflow] to [action]. Success means [observable outcome].

## The button protocol
For every meaningful button:
1. Inspect label, icon, placement, surrounding content and hierarchy.
2. Find the actual click handler and trace the call chain.
3. Identify state changes, navigation destinations, persistence and side effects.
4. Compare the implemented behavior with the likely user job.
5. Check loading, disabled, success, error, confirmation and repeat-click behavior.
6. Check whether the destination preserves context and gives the user a clear next step.
7. Compare similar controls elsewhere in the project.
8. Recommend a change only when evidence shows a mismatch or friction.

Never infer a destination from a label alone. "Manage", "Open", "Apply" and icon-only controls are context-dependent.

## Evidence classes
- **Observed:** visible label, current layout, source code, handler, actual runtime result.
- **Inferred:** likely goal or expected outcome derived from context.
- **Confirmed:** user explicitly states intended behavior or an authoritative specification defines it.

Do not present inferred intent as confirmed. If alternatives imply materially different behavior, ask one concise question. Otherwise choose the strongest hypothesis and make it explicit.

## UX reasoning
Judge discoverability, clarity, feedback, effort, error prevention, reversibility, accessibility and continuity. Do not equate familiar convention with correct behavior. A convention is a hypothesis to test against the product's users and workflow.

## Acceptance test
Write behavior as:
`Given [context], when [trigger], then [state/result], with [feedback], and next [destination]`.

If you cannot fill in the result or destination from evidence, mark it unresolved rather than inventing it.