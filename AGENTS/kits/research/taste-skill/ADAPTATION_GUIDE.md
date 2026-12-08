# Taste Skill — adaptation guide

## What the data contains

- `palettes.json`: curated palette records with semantic color roles, tags, trade/category fit, explanatory notes and reference identifiers.
- `type.json`: type-system records with display/text/mono families, weight and width ranges, tracking, mood and use-case metadata.

## How EarTraining should use it

1. Treat each record as a candidate visual hypothesis, not as a ready-made theme.
2. Extract semantic relationships (background, surface, primary text, muted text, accent, accent contrast) rather than copying raw hex values into components.
3. Compare candidates against the existing product identity, dark/light behavior, instrument readability, contrast and actual display conditions.
4. Map a selected palette to existing semantic design tokens. Never create local one-off colors across components.
5. Treat font names as metadata only. Check font license, Android support, language coverage, available weights, file size and packaging before adding a font binary.
6. For instrument UI, prioritize legibility at operating distance, numeric alignment, control differentiation, focus/selection visibility and stable density.
7. Record the selected source record ID and why it fits. Keep the rejected candidates available for future comparison.

## Adaptable principles from Taste Skill

- A page or screen should communicate one clear idea at a time.
- Visual composition should vary with the information and task; repeated card grids are not a substitute for hierarchy.
- Show the actual product or interface when it explains the value better than abstract decoration.
- Every visual element should have a semantic or experiential purpose.
- Motion should clarify state or guide attention, not merely animate because it can.
- Inspect real rendered output at target sizes; source code and static assumptions are insufficient.
- Quality checks should report explicit pass, warning and failure states, and correction loops should be bounded.

## Non-portable rules

Do not import the website's exact viewport, section-height, page-edge, hero, CTA, footer, Google Fonts or WebGL rules into Android Compose. Translate the underlying principle only when it remains valid in the target context.


See [RESOURCE_CATALOG.md](RESOURCE_CATALOG.md) for the complete upstream asset, reference and script map, with portability notes.
