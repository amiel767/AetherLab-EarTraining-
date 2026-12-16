---
name: mockup-to-android-xml
triggers: maquette mockup xml constraintlayout drawable layout res views android ecran traduis traduire
description: >
  Translate an HTML/CSS/JSX mockup into Android View XML — ConstraintLayout
  layouts, shape drawables, colors.xml / dimens.xml / strings.xml / styles.xml —
  using measured values instead of guesses. Use when the target is a res/layout
  file, a drawable, a style, a selector, or a Views-based screen; when asked to
  convert the AetherDesignKit xml-res sources; or when a brief says "en XML",
  "ConstraintLayout", "layout", "drawable". Do NOT use for Compose screens:
  this repository's app is Compose, and html-to-compose-fidelity covers that.
---

# Mockup -> Android XML

The translation is faithful when the numbers match. Every value you did not
measure is an assumption, and the report must name it.

## Step 0 — Decide that XML is the right target

- `app/src/main/java/` is **Compose**. Do not introduce a View layout there
  without an explicit request: the two systems do not mix per screen.
- `design/AetherDesignKit/xml-res/` holds 122 XML sources that are **not wired**
  into `res/`. That directory is a legitimate XML target.
- A legacy `res/layout` screen, or a brief that names XML, is a legitimate target.

If the target is Compose, stop and use `html-to-compose-fidelity` instead.

## Step 1 — Measure, never read the CSS by eye

```bash
python3 tools/html_geom.py measure app/assets/MixerPreview.jsx \
        --target-dp 851 --json /tmp/geom.json --top 30
```

The output is a table `element | x y w h | font | dp x/y/w/h | sp`. The factor is
**computed** (`851 / 891 = 0.9551`); it is 1.44 on a 1280 dp tablet. A `px -> dp
1:1` conversion is only right by coincidence.

## Step 2 — Convert in this order (the order matters)

| # | CSS | XML | Rule |
|---|---|---|---|
| a | `width: 240px` | `android:layout_width="229dp"` | `dp = px * factor`, rounded to the nearest integer |
| b | `padding: 12px`, `margin-left` | `android:padding="11dp"` | same factor; CSS margins do **not** collapse in Android |
| c | `#1E2530` | `colors.xml` → `panel_700` | named by role, never `#hex` in a layout |
| d | `font-size: 14.5px`, `letter-spacing: .02em` | `android:textSize="14sp"`, `android:letterSpacing="0.02"` | sp for text, `em` stays `em` (no unit) |
| e | `border-radius: 12px` | `bg_card.xml` shape drawable | one drawable per state, not a color in the layout |
| f | `box-shadow: 0 4px 12px` | `android:elevation="4dp"` | elevation takes one integer; the blur is lost |
| g | flex row / grid | `ConstraintLayout` chains, `layout_constraintHorizontal_bias` | `layout_weight` does not exist in ConstraintLayout |
| h | `display: none` | `android:visibility="gone"` | `invisible` keeps the space, `gone` does not |

## Step 3 — What XML cannot express (declare it, do not fake it)

| CSS | Reality | What to do |
|---|---|---|
| `box-shadow` **spread** (4th length) | `elevation` has none | `layer-list` with inset, or state the loss |
| `backdrop-filter: blur()` | needs API 31 `RenderEffect` | pre-blurred bitmap, or drop the blur |
| `mix-blend-mode`, `clip-path`, `filter:` | no equivalent | flatten in the asset, or state the loss |
| `:hover` | touch devices have no hover | state lists: `pressed`, `focused`, `selected` |
| CSS transitions on layout params | no animation of constraints in XML | `TransitionManager` + `beginDelayedTransition` in code |
| `%` height inside a scroll | needs `layout_constraintHeight_percent` | 0dp + percent, and the parent must be constrained |
| Text metrics | CSS aligns on baseline + leading | Android positions the line from the font: same `textSize` != same block height |

## Step 4 — Naming (repository conventions, do not invent others)

| Kind | Pattern | Example |
|---|---|---|
| View id | `<type>_<role>` snake_case | `tv_title`, `rv_items`, `cl_root`, `sb_volume` |
| Color | `<role>_<variant>` | `primary_500`, `on_primary`, `panel_700` |
| Dimension | `<usage>_<size>` | `space_8`, `corner_radius_card`, `text_body` |
| String | `<screen>_<element>` | `settings_title`, `mixer_mute` |
| Drawable | `bg_<element>_<state>` | `bg_card_normal`, `bg_card_pressed` |
| Style | `<Screen><Element>` | `SettingsRowLabel` |

## Step 5 — Hard rules

- **No `LinearLayout` deeper than 2 levels**; beyond that, `ConstraintLayout`.
- **No hardcoded string**: every visible text goes to `strings.xml`, in **English**
  (the app UI is English; French only in comments and docs).
- **No `#hex` in a layout**: colors live in `colors.xml` with only the entries used.
- **No `wrap_content` where the mockup is fixed**, and no `match_parent` where the
  mockup is a fraction: use `0dp` + constraints.
- `tools:layout_editor_absoluteX/Y` is a design-time leftover: never commit it.

## Step 6 — Verify

1. It compiles: `./gradlew :app:compileDebugKotlin` (or `assembleDebug` when the
   layout is wired into a screen).
2. It inflates and looks right — a layout that compiles can still be empty:

```kotlin
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w851dp-h393dp-440dpi", sdk = [36])   // never omit: portrait otherwise
class XmlLayoutCaptureTest {
    @Test fun inflateAndCapture() {
        // patron deja utilise dans ce depot : ExampleRobolectricTest (buildActivity)
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val view = LayoutInflater.from(activity).inflate(R.layout.cl_root, null, false)
        activity.setContentView(view)
        view.captureRoboImage("src/test/screenshots/xml/cl_root.png")
    }
}
```

`captureRoboImage` est une extension sur `View` (Roborazzi). Si `ComponentActivity`
   n'est pas declaree dans le manifeste de test, reutiliser l'activite deja utilisee par
   `ExampleRobolectricTest`.

3. Compare against the geometry table: a measured `w=229dp` that renders 240dp is
   a bug, not a rounding.
4. `python3 tools/shots_manifest.py <dir>` for the md5 and the changed region.

## Report (mandatory)

```
Target:    res/layout/cl_root.xml (why XML, not Compose)
Measured:  34 elements, factor 0.9551 (891 px -> 851 dp)
Converted: 31/34 from the geometry table
Assumed:   3 — shadow spread (2), backdrop blur (1)
Deltas:    max 2 dp (fader rail), 1 sp (label)
Open:      anything not converted, or converted without a measurement
```

A report without `Assumed` and `Open` hides the approximations that will later be
read as bugs.
