---
name: html-to-compose-fidelity
triggers: maquette mockup jsx html compose traduis traduire porte portage fidelite fidelity pixel dp sp conversion composant composants ecart
description: >
  Translate an HTML/CSS/JSX mockup into Jetpack Compose without inventing values.
  Use when porting a design (mockup, screenshot, JSX, HTML prototype) to Compose,
  when a translation "looks close but is off", when the user says a port is not
  faithful, or when asked to measure the gap between a web mockup and a Compose
  screen. Produces a measured table (px -> dp/sp), a per-element delta report,
  and an explicit list of what cannot be reproduced.
---

# HTML/CSS -> Compose fidelity

A translation is not faithful because it compiles. It is faithful when the
numbers match. Any value you did not measure is **assumed**, and the report must
say so.

## Why translations fail (read before writing code)

1. **CSS and Compose are different layout models, not two syntaxes.** The gaps
   are systematic, not accidental (table below).
2. **The mockup has a scale factor.** A JSX canvas of 891x411 px is *not* 891x411
   dp. On a 851 dp-wide phone the factor is 851/891 = **0.955**; on a 1280 dp
   tablet it is **1.44**. A hardcoded factor is wrong on every other device.
3. **A screenshot is an impression, not a spec.** Reading pixel positions from an
   image gives tens of px of error with no way to detect it. Use the DOM's
   computed geometry instead.
4. **"Faithful" is not measurable until you define it.** Without numbers there is
   no failure, so the translation always "passes".

## The loop (do not skip step 4)

```bash
# 1. measured geometry of the mockup (px, from the real browser)
python3 tools/html_geom.py measure app/assets/TrainingPreview.jsx \
        --target-dp 851 --json /tmp/geom.json --top 25

# 2. write Compose from that table (dp/sp columns, not from the CSS text)

# 3. render the Compose screen
./gradlew :app:recordRoborazziDebug --tests "…CaptureTest"

# 4. compare, and report the deltas that remain
python3 tools/shots_manifest.py app/src/test/screenshots/<dir>
```

Step 4 is the one that is always skipped. `shots_manifest.py` gives the OCR,
the luminance map and the region that changed (`getbbox()`); a state that did not
land shows up as two identical md5, readable without eyes.

## Conversion rules

| CSS | Compose | Rule |
|---|---|---|
| `px` (design canvas) | `dp` | `designPx * (targetDpWidth / canvasWidth)`, factor **computed** |
| `font-size: 14.5px` | `14.5.sp` | same factor, but never below 11 sp |
| `em` spacing | `dp` | `em * fontSize * factor` |
| `line-height: 1.4` | `lineHeight` | `1.4 * fontSize` in **sp**, not px |
| `letter-spacing: 0.02em` | `letterSpacing` | in **sp**: `0.02 * fontSize` |
| `border-radius: 50%` | `CircleShape` | not a dp radius |
| `%` width in flex | `weight()` | weight splits **free** space, not total width |
| `margin` on siblings | `Arrangement.spacedBy` | CSS collapses margins, Compose never does |
| `z-index` | draw order | `Modifier.zIndex` only works inside a layout that honours it |

## Not reproducible — declare it, do not fake it

- `box-shadow` **spread** (4th length): Compose `shadow(elevation)` has none.
  Approximate with a `drawBehind` + `BlurMaskFilter`, or state the loss.
- `backdrop-filter: blur()`: needs API 31 (`RenderEffect`). Below that, a
  subsampled bitmap (see `AeGlassPanel` in this repo) or drop the blur.
- `mix-blend-mode`, `clip-path`, `filter: hue-rotate()`: no direct equivalent.
- Text metrics: CSS aligns on baseline + leading; Compose positions the line
  from the font. Same `fontSize` != same block height. Measure the line box.

## Report format (mandatory)

```
Measured: 34 elements, factor 0.9551 (891 px -> 851 dp)
Converted: 31/34 from the geometry table
Assumed:   3 — shadow spread (2), backdrop blur (1)
Deltas:    max 2 px (fader rail), 1 sp (label)
```

A report without the `Assumed` line is incomplete: it hides the approximations
that will be read later as bugs.

## Pitfalls measured in this repo

- **Babel 8 breaks the JSX renderer**: it emits `import` statements (automatic
  runtime) into a classic `<script>`. Pin `@babel/standalone@7`.
- The JSX starts with `import { useState } from "react";` — the template already
  provides the hooks; strip every `import` before compiling.
- A Material `Slider` is ~48 dp tall; a CSS `input[type=range]` is 16 px. Without
  `Modifier.height(16.dp)` the whole card shifts by ~30 px.
- `--fill` neutralises the mockup's own `transform: scale()`. Without it the
  capture shows a scaled-down canvas.

## Measured method — read `MEASURED.md`

Seven rules come from a measured port (Iron Grip compressor) and each cost a pass.
The three that matter most:

1. **A static texture is RENDERED from the mockup CSS**, not rebuilt with `Brush`.
   Pseudo-elements (`::after` specular) come for free with the markup.
2. **`conic-gradient` × `mask: conic-gradient` fuse into ONE `sweepGradient`**, and
   every stop's alpha comes from the **mask**, never from the colour. A colour-only
   stop (e.g. `acc 88%`) still carries `mask(0.88) = 0.5`; writing `1.0` there makes
   the band hold full strength then drop in 24° instead of fading over 48°.
3. **Measure a PROFILE, not a mean.** The knob averaged 6.5/255 while its arc fade
   was wrong. On anything whose value varies along an axis, sample along that axis.

The report is a command, not prose:

    python3 tools/fxcomp/diff.py     # per-zone table + angular profile + report.json

Full detail, including what cannot be reproduced (`backdrop-filter`, synthesised
fonts), is in `MEASURED.md` next to this file.
