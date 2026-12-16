---
name: svg-to-android-vector
triggers: vector android svg svg2vector drawable tintable wire match canva convert over hands hand drawn
description: Convert SVG icons to Android VectorDrawable XML with tools/svg2vector.py, then wire them into Compose with a tintable drawable. Use when someone hands over .svg files for an Android UI, when an icon must match a mockup exactly, or when a hand-drawn Canvas icon should be replaced by a real asset.
---

# SVG → Android VectorDrawable

## Why a converter and not a redraw

A hand-redrawn icon is an approximation. The SVG already carries the exact
geometry, so the only work is **translation**: viewBox, shapes, inheritance,
transforms. Redrawing loses the proportions and costs more steps than running
the script.

## Acceptance points

1. `python3 tools/svg2vector.py in.svg out.xml` writes a file with **every**
   source shape, including `strokeColor` (a conversion that silently drops
   strokes looks like an empty drawable).
2. `:app:compileDebugKotlin` reports `BUILD SUCCESSFUL` — a malformed
   `pathData` fails at AAPT, not at runtime.
3. A Roborazzi capture shows the icon at its real size.
4. The drawable is tintable: stroke/fill is `#FFFFFF`, never a hard-coded accent.

## What the converter handles

| SVG | VectorDrawable |
|---|---|
| `viewBox="minX minY w h"` | `viewportWidth/Height` + `<group translateX="-minX" translateY="-minY">` |
| `path` | `pathData` unchanged |
| `rect` (with `rx`/`ry`) | rounded path (arcs) |
| `circle`, `ellipse` | two-arc path |
| `line`, `polyline`, `polygon` | path |
| `transform="rotate(a cx cy)"` | `<group android:rotation pivotX pivotY>` |
| `fill`/`stroke` on `<svg>` or `<g>` | inherited down the tree |
| `currentColor` | `#FFFFFF`, tinted later from Compose |
| `fill="none"` | omitted (transparent by default) |

`<metadata>` (C2PA, editor blobs) is skipped: it is provenance, not geometry.

## Visual weight is normalised, not copied

Sources rarely share a stroke weight: a 540-unit drawing with `stroke-width="16"`
is 3 % of its box, a 24-unit icon with `1.7` is 7 %. Left alone, the first reads
as a hairline next to the second. The converter scales the **widest** source
stroke to `--stroke-ratio` (default `0.06` of the viewport) and applies the same
factor to the others, so a mixed set looks like one family.

## Procedure

```bash
python3 tools/svg2vector.py app/assets/piano-keys.svg \
    app/src/main/res/drawable/ic_inst_piano_keys.xml --size 20
```

Then, in Compose:

```kotlin
Image(
    painter = painterResource(R.drawable.ic_inst_piano_keys),
    contentDescription = null,
    modifier = Modifier.size(u * 17),
    colorFilter = ColorFilter.tint(if (selected) Accent else Mute),
)
```

## Mapping future instruments without touching the mapper

Resolve the icon **by enum name**, not by a `when (this)` that must be edited
when the enum grows:

```kotlin
fun AeInstrument.slIcon(): Int = when (name) {
    "SAX" -> R.drawable.ic_inst_saxophone
    "BRASS" -> R.drawable.ic_inst_horn   // appears the day the entry exists
    else -> R.drawable.ic_sound_source_sounds
}
```

A `when (this)` with all entries enumerated fails to compile the moment a new
constant is added; a name-keyed `when` with an `else` absorbs it.

## Traps

- **Dropping root attributes.** `stroke`/`stroke-width` usually live on `<svg>`,
  not on each `<path>`. Start the inheritance dict from the root element.
- **Forgetting the viewBox offset.** `viewBox="165 415 420 420"` needs
  `translateX="-165" translateY="-415"`, otherwise the icon is drawn off-canvas
  and the drawable looks blank.
- **A rotated ellipse cannot be written as axis-aligned arcs.** Keep the
  rotation in a `<group>`.
- **`android:width/height` are the intrinsic size**, not the rendered size; the
  Compose `Modifier.size()` wins.
