# Taste Skill 2.5.1 — resource catalog

Upstream source: https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill  
Version inspected: `2.5.1`, release commit `b900a8075fd7a2449bd6f414a2ae79657e95363c`.

This is an annotated map of upstream resources. Links point to the original files; they are not copied into this repository unless explicitly listed in `README.md`.

## 1. Data libraries retained locally

| Resource | Local copy | Use |
|---|---|---|
| Palette dataset | `palettes.json` | Candidate color relationships and palette reasoning |
| Typography dataset | `type.json` | Type-family, weight, width, mood and pairing metadata |

## 2. Visual asset families

| Upstream family | What it contains | EarTraining treatment |
|---|---|---|
| [layout](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/layout) | Hero composition recipes, layout CSS/JS and layout checks | Study composition logic; rebuild in Compose or the target stack. Do not import website viewport or section-height rules. |
| [ui](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/ui) | HTML/CSS product-interface fragments and feature-card examples | Use as communication patterns for showing real product behavior; implement native components. |
| [diagrams](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/diagrams) | Node/line, hub, lane and pulse diagram compositions | High-value reference for signal flow, audio routing, processing chains and system relationships. Rebuild with native drawing/Compose primitives. |
| [components](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/components) | Reusable CSS visual treatments and small creative effects | Inspect the underlying geometry and visual principle; port selectively, never copy CSS into Android. |
| [motion](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/motion) | Hover, press, entrance, focus and reduced-motion behavior | Transfer timing, state clarity, focus and reduced-motion principles; map to platform interactions. |
| [moments](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/moments) | Narrative/scroll-based visual sequences | Treat as storytelling and sequencing references; scroll-pinning is web-specific. |
| [backgrounds](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/backgrounds) | CSS background treatments and selectors | Visual inspiration only; assess contrast, rendering cost and product fit. |
| [effects](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/effects) | Shader/WebGL grounds and visual effects | Algorithmic inspiration only. Check GPU cost, thermal impact and platform support before any native port. |
| [objects](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/objects) | Procedural product-render specifications, part types and materials | Useful modeling references; do not assume the web renderer or part schema is directly reusable. |
| [scenes](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/scenes) | Large WebGL/scroll scenes | Mostly web-only. Extract composition or spatial ideas, not implementation. |
| [photos](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/photos) | Curated photographs and source/credit metadata | Do not redistribute or bundle without checking each image's individual license and credit requirements. |
| [icons](https://github.com/Leonxlnx/taste-skill/tree/main/skills/taste-skill/assets/icons) | Brand/product icons and SVG assets | Do not copy brand marks by default. Verify source and trademark/redistribution terms. |

## 3. Reference documents

| Reference | Transferable value | Caveat |
|---|---|---|
| [sections.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/sections.md) | One idea per section, composition variety, visual evidence, avoiding repeated layouts | Section counts and viewport rhythm are website rules |
| [sections-library.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/sections-library.md) | Pattern vocabulary and composition alternatives | HTML/CSS recipes require native translation |
| [layout-v4.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/layout-v4.md) | Hierarchy, content density, fold awareness and layout inspection | Exact heights, edges and breakpoints are web-specific |
| [system.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/system.md) | Semantic tokens, interaction states and system consistency | Token values are not EarTraining tokens |
| [cards.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/cards.md) | Card hierarchy, real content, visual density and avoiding nested boxes | Card styles are not universal UI primitives |
| [diagrams.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/diagrams.md) | Explaining systems with nodes, lanes and directed relationships | Port geometry and labels to actual domain semantics |
| [motion.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/motion.md) | Purposeful motion, interaction feedback and reduced motion | Hover patterns are not touch interactions |
| [moments.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/moments.md) | Visual narrative and staged attention | Scroll scenes are not a default for app screens |
| [effects-creative.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/effects-creative.md) | Creative visual techniques and effect composition | Validate rendering cost and accessibility |
| [effects-usage.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/effects-usage.md) | Effect budgets and restraint | WebGL-specific constraints do not directly transfer |
| [perf.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/perf.md) | Performance budgets and real-device/browser checks | Translate metrics to Android frame time, memory, GPU and battery |
| [gate.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/gate.md) | Explicit quality gates, bounded rounds, waivers and evidence | Implement gates using EarTraining' own build/test/capture tools |
| [photos.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/photos.md) | Asset provenance, source credits and image selection | Each photo's license remains independent |
| [icons.md](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/references/icons.md) | Real icon selection and local asset handling | Brand/icon rights and platform conventions still apply |

## 4. Scripts worth studying

| Script | Useful mechanism | Portability |
|---|---|---|
| [consistency.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/consistency.mjs) | Browser-based checks over several viewport sizes with PASS/WARN/FAIL results | High-level QA pattern portable; browser implementation is web-specific |
| [gate.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/gate.mjs) | Finish gate, bounded correction rounds, explicit waivers | Gate model portable; hook integration is runtime-specific |
| [perf.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/perf.mjs) | Performance checks and budgets | Translate to Android profiling and frame metrics |
| [shoot.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/shoot.mjs) | Repeatable screenshot capture | Translate to existing emulator/Robolectric capture workflows |
| [start.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/start.mjs) | Palette/type selection and token output | Selection logic can inform a EarTraining reference browser |
| [copy-lint.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/copy-lint.mjs) | Detects generic and repetitive marketing copy | Only relevant to text/content quality, not UI architecture |
| [photos.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/photos.mjs) | Finds and credits visual assets | Useful provenance model; source APIs and licensing need separate review |
| [icons.mjs](https://github.com/Leonxlnx/taste-skill/blob/main/skills/taste-skill/scripts/icons.mjs) | Resolves icons locally | Useful pipeline concept; verify sources and rights |

## 5. Recommended priority for EarTraining

1. **Adopt the inspection discipline:** actual captures, target-size matrices, state walkthroughs and explicit PASS/WARN/FAIL.
2. **Adapt diagram compositions:** especially signal chains, audio routing, buses, effects and processing relationships.
3. **Adapt composition vocabulary:** vary density and hierarchy based on the task instead of repeating cards and panels.
4. **Adapt motion principles:** clear state transitions, restrained duration, focus visibility and reduced-motion support.
5. **Study effects and object modeling selectively:** only after a concrete use case and a measured rendering budget.

This catalog is a discovery index, not a claim that upstream assets have been locally vendored or runtime-tested.
