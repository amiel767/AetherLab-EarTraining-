---
name: structural-reuse-intelligence
generic: true
description: Discover, evaluate and reuse existing code, components, patterns, assets, data, tests, tools and design-kit resources. Use before creating replacements or when coherence with existing work matters.
triggers: reuse, existing component, existing code, kit, library, architecture, pattern, consistency, composition, refactor, reuse, réutiliser, existant, composant, bibliothèque, kit, cohérence, architecture
paths: app/src/, design/, tools/, .agents/skills/, AGENTS.md
---

# Structural & Reuse Intelligence

## Principle
Search before creating, but never reuse blindly. An existing artifact is a candidate, not an obligation.

## Discovery
1. Search exact symbols, file paths, indexes, references and usages.
2. Inspect implementation, not just names or catalog descriptions.
3. Inspect runtime/demo/test evidence when available.
4. Check ownership, state model, dependencies, lifecycle, accessibility and performance constraints.
5. Compare related implementations to understand the project's actual conventions.
6. Identify whether the artifact is current, deprecated, experimental or only illustrative.

## Fit matrix
Score each candidate qualitatively (strong / partial / poor):
- semantic fit: does it represent the same concept?
- functional fit: does it support the required behavior and states?
- visual fit: does it fit the intended visual language and hierarchy?
- technical fit: compatible APIs, dependencies, lifecycle and platform?
- quality: tested, maintained, accessible and performant?
- adaptation cost: how much change is needed?
- regression risk: what else depends on it?

## Choose deliberately
- **Reuse:** all critical dimensions fit.
- **Adapt:** existing core is sound and bounded changes close the gap.
- **Compose:** multiple assets form a coherent new result.
- **Transform:** preserve useful underlying properties while changing purpose or form.
- **Replace:** existing candidate is unsuitable, broken, or costlier to repair than replace.

Explain non-reuse when a prominent existing asset was expected to be considered. Avoid duplicate implementations and parallel design systems.

## NewKeys kit protocol
For AetherDesignKit:
- inspect `design/AetherDesignKit/INDEX.md` and README;
- identify candidate M-codes and read the corresponding implementation;
- check the showcase/capture when available;
- understand modifier behavior, variants, state, API and rendering cost.

For AetherStudioKit:
- inspect `design/AetherStudioKit/INDEX.md` and README;
- identify candidate S-codes and source;
- understand InstrumentIdentity propagation, windows, lists, meters, download states and 3D capabilities;
- note documented discrepancies and implementation limitations.

The kits are complementary. Reuse matching components, combine them when coherent, and justify custom work when no candidate meets the requirements. Their catalogs are not a visual mandate. Do not choose glass merely because a glass variant exists.

## Verification
After reuse/adaptation, verify API compatibility, actual runtime behavior, visual consistency and regressions. Record the exact asset IDs/paths reused and any adaptation. A matching name alone is not evidence of correct reuse.