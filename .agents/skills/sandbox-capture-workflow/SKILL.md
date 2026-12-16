---
name: sandbox-capture-workflow
triggers: roborazzi robolectric sandbox screenshot shot workflow capture tiny drag whenever reset progres persists pres
description: >
  Mandatory workflow for any session that builds or translates Jetpack Compose UI
  AND needs screenshots, frame captures, Roborazzi renders, GIFs or visual
  verification of an animation or gesture (swipe, drag, download progress,
  press states). The sandbox resets at every restart and nothing persists, so
  this skill stops the usual time sinks: manual reinstalls, flaky gesture-driven
  captures, one-test-per-animation, recompiling after every tiny fix, and
  eyeballing every frame. Use it whenever the user mentions capture, screenshot,
  frames, GIF, Roborazzi, "render", "verify the animation", or asks to port an
  animated/gestural HTML mockup to Compose, even if they do not name this
  workflow. Read it BEFORE the first command.
---
## Device testing: Revyl, not Ramus

When the APK has to run on a real device, use the Revyl MCP server:
`revyl_start_device_session`, `revyl_install_app`, `revyl_screenshot`,
`revyl_device_instruction`, `revyl_device_validation`, `revyl_stop_device_session`.
`Ramus_android_*` is no longer used to test this app. Roborazzi stays the off-device path.
Never start a device session without an explicit request.


# Sandbox capture workflow

## The problem this skill solves

In past sessions, building the UI took a few minutes and **capturing it took
most of the session**: JDK and Pillow reinstalled by hand, imports and braces
fixed one run at a time, three separate capture tests recompiled repeatedly,
swipes simulated with real gestures that failed, frames inspected one by one by
eye. Building is the easy part. Protect the time around it.

## Ground rules

1. **The sandbox is amnesiac.** Assume nothing is installed. Never assume a
   previous session's state, files in `/tmp`, or installed packages.
2. **Check before you install.** Reinstall only what the check says is missing.
3. **Decide once, then execute.** Plan the whole capture (states, frames, test
   layout) before touching the code. No exploratory runs.
4. **One compile = one batch of fixes.** Never recompile to fix a single
   import, brace or typo. Read the whole file/diff, fix everything visible,
   then compile.
5. **Determinism over simulation.** A capture must produce the same image on
   every run, with no timing and no real input events.

## Step 0 — Environment (first command of the session, no diagnosis before it)

This repository already ships the check: it counts the skills, restores the
plugin, and reports a missing JDK / SDK / `local.properties`.

```bash
bash tools/agents_restore.sh
```

Expected: `skills 102/102 ok`, plugin restored, `env ok`. If it reports a
missing JDK/SDK, fix **only** what it lists. This repo builds with **JDK 21**,
not 17 (Debian trixie has no `openjdk-17-jdk-headless`), and Gradle reads
`JAVA_HOME`, not just `java` on the PATH. Details in `AGENTS.md`.

Pillow (GIF assembly) is not covered by that script:

```bash
python3 -c "import PIL; print('Pillow', PIL.__version__)" || \
  pip install pillow --break-system-packages -q
```

Rules:
- If it prints a failure, read the error, fix **that**, rerun.
  Do not start improvising other installs.
- Do not run `java -version`, `which`, `ls` "just to check" before this block.
  The block already checks.

## Step 1 — Plan the capture on paper (no command yet)

Write down, in your reasoning, before coding:

| Item | Decision |
|---|---|
| Animations/gestures to capture | e.g. download progress, swipe-to-delete |
| State parameters to expose | e.g. `downloadProgress: Float`, `swipeOffset: Dp`, `released: Boolean` |
| Frames per animation | 8 to 12, listed explicitly (see below) |
| Output folder | one folder per animation |

If any item is unknown, decide it yourself and state the assumption. Ask the
user only if a wrong guess would waste the whole run.

## Step 2 — Make the UI stateless (this is what makes captures cheap)

Split each animated component in two:

```kotlin
// Stateless: pure function of its parameters. This is what gets captured.
@Composable
fun PackRowContent(
    pack: PackUi,
    swipeOffset: Dp,        // drives position, pill, trash icon
    downloadProgress: Float, // 0f..1f
    modifier: Modifier = Modifier,
)

// Stateful wrapper: owns gestures/animation, delegates drawing.
@Composable
fun PackRow(pack: PackUi, onDelete: () -> Unit) {
    var offset by remember { mutableStateOf(0.dp) }
    // pointerInput / Animatable here
    PackRowContent(pack, offset, pack.progress)
}
```

Rules:
- Every visual aspect of the animation must be derivable from the parameters.
  If a frame needs a gesture to look right, the component is not stateless yet.
- Thresholds (e.g. a pill capped at 64u, a release threshold) are **named
  constants** shared by the wrapper and the capture, never copied numbers.
- Do the capture on the **stateless** composable only. The wrapper's gesture
  logic is tested separately, if at all, and is never part of a capture run.

## Step 3 — One parameterized capture test (never one test per animation)

**One `setContent` per test.** `ComposeContentTestRule.setContent` throws
`IllegalStateException: Cannot call setContent twice per test` — a helper that
calls it once per frame fails on frame 2. Drive the frames by mutating state:

```kotlin
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w851dp-h393dp-440dpi", sdk = [36])   // MANDATORY, see below
class AllFramesCaptureTest {
    @get:Rule val rule = createComposeRule()

    private data class Frame(val offset: Dp, val progress: Float)
    private val frame = mutableStateOf(Frame(0.dp, 1f))

    @Test fun captureAll() {
        rule.setContent {
            PackRowContent(samplePack, frame.value.offset, frame.value.progress)
        }
        listOf(0, 12, 24, 36, 48, 64, 64).forEachIndexed { i, dp ->
            rule.runOnIdle { frame.value = Frame(dp.dp, 1f) }
            rule.onRoot().captureRoboImage("src/test/screenshots/swipe/f%02d.png".format(i))
        }
        listOf(0f, .1f, .25f, .4f, .55f, .7f, .85f, 1f).forEachIndexed { i, p ->
            rule.runOnIdle { frame.value = Frame(0.dp, p) }
            rule.onRoot().captureRoboImage("src/test/screenshots/download/f%02d.png".format(i))
        }
    }
}
```

(Adapt names, runner and imports to the project. Keep the structure: one test,
one `setContent`, frames driven by state, one folder per animation, frame names
zero-padded so they sort correctly.)

Rules:
- **No simulated swipe, drag or click**, no `performTouchInput`, no `Thread.sleep`.
  If you catch yourself writing "tag the row, swipe it, capture", stop: expose
  the state instead.
- A transient state (pill after release, trash icon at threshold) is captured
  as an explicit parameter combination, not by timing.
- Delete stale frames of the folder before recording, so old frames never leak
  into the GIF.

### Animation frames: the one case that needs `mainClock`

For a static parameter frame, leave `autoAdvance` at its default. For a
composable that runs an infinite or timed animation, Robolectric never goes
idle and the test dies with `AppNotIdleException` (measured on the full
`MixerScreen`). Then, and only then:

```kotlin
rule.mainClock.autoAdvance = false
// ... one setContent ...
repeat(16) { f ->
    rule.mainClock.advanceTimeBy(if (f == 0) 16 else 90)
    rule.onRoot().captureRoboImage("…/anim_%02d.png".format(f))
}
```

That is the pattern of `AeCardsCaptureTest.ae_cards_cascade_frames()` in this
repo: one `setContent`, then a loop of captures.

### `@Config` is not optional

Robolectric defaults to **portrait**. Without
`@Config(qualifiers = "w851dp-h393dp-440dpi", sdk = [36])` the capture is a
different device, and every measurement taken from it is wrong — silently.
Adapt the qualifiers to the screen under test (cards use `w900dp-h760dp-440dpi`)
but never omit them.

## Step 4 — Compile once, run once, then prove the files exist

1. Re-read the files you wrote or edited, top to bottom: imports (deduplicated,
   including geometry/`dp` imports), braces, named parameters, missing
   `@Composable`.
2. Fix everything in one pass.
3. Run the capture task one time:

```bash
./gradlew :app:recordRoborazziDebug --tests "*AllFramesCaptureTest" -q
```

4. **`BUILD SUCCESSFUL` does not prove a PNG was written.** With the plain
   `testDebugUnitTest` task, images are produced only when
   `-Proborazzi.test.record=true` is passed — otherwise the build succeeds
   silently. Count the files and fail loudly:

```bash
ls app/src/test/screenshots/swipe/*.png | wc -l     # must equal the frame count
```

5. If it fails: extract the **actual** exception message (from the test XML
   report, not the Gradle summary), find the root cause, fix every related
   problem, then rerun. Never rerun without a changed hypothesis.

## Step 5 — Verify with numbers, look at very few frames

- Run `python3 tools/shots_manifest.py <dir>` (when it exists in the repo) for
  the md5, the changed region and the luminance map. Two frames with the same
  md5 mean a state did not land: fix the parameters, do not "look harder".
- Open **at most 2 frames per animation** by eye: the threshold frame and the
  last frame. The rest is covered by the manifest.
- Do not view every frame "to check". That is the slowest and least reliable
  step.

## Step 6 — GIF last, only from validated frames

```bash
python3 - <<'EOF'
import glob, sys
from PIL import Image

def make_gif(folder, out, ms=90, last_hold_ms=700):
    files = sorted(glob.glob(f"{folder}/f*.png"))
    if len(files) < 2:
        sys.exit(f"{folder}: need at least 2 frames, found {len(files)}")
    frames = [Image.open(f).convert("RGBA") for f in files]
    durations = [ms] * (len(frames) - 1) + [last_hold_ms]
    frames[0].save(out, save_all=True, append_images=frames[1:],
                   duration=durations, loop=0, disposal=2)
    print("GIF", out, len(frames), "frames")

make_gif("src/test/screenshots/swipe", "src/test/screenshots/swipe.gif")
make_gif("src/test/screenshots/download", "src/test/screenshots/download.gif")
EOF
```

Rules:
- Build the GIFs after the frames are validated, never in between runs.
- 8 to 12 frames per GIF, last frame held longer so the end state is readable.
- If a GIF is only for a documentation page, embed it once at the end, not at
  each iteration.

## Frame lists (defaults, override if the design says otherwise)

| Animation | Frames |
|---|---|
| Swipe to delete | rest, 25 %, 50 %, just before threshold, threshold, past threshold (capped), released/confirmed |
| Progress / download | 0 %, 10 %, 25 %, 40 %, 55 %, 70 %, 85 %, 100 %, plus the "done" state |
| Press / toggle | idle, pressed, active, disabled |

## Budget and stop conditions

- Target for a capture run: **under 15 commands** after Step 0.
- After 15 commands without a successful capture, **stop and report**:
  what you tried, the exact error, your best hypothesis. Do not keep looping.
- If the context is getting heavy, split the run: finish one animation
  completely (frames, validation, GIF), then start the next.
- If an "Agent error" or a timeout interrupts the run, resume from the last
  validated step, not from Step 0 of the plan.

## Anti-patterns (seen in real sessions, do not repeat)

- Reinstalling the JDK or Pillow by hand, then checking versions manually.
- Installing JDK 17 in this repository (it builds with 21).
- Compiling after every import or brace fix.
- Three capture tests (packs, download, swipe) compiled and run separately.
- Calling `setContent` once per frame (fails on frame 2: one per test only).
- Omitting `@Config(qualifiers = …)` and measuring a portrait render.
- Simulating a real swipe to get a frame, then debugging the gesture.
- Trusting `BUILD SUCCESSFUL` without counting the PNG files.
- Viewing each frame by eye to "make sure".
- Rebuilding the GIFs after every small tweak.
- Capping a value (e.g. the pill at 64u) in the capture only, not in the shared
  constant, so the app and the capture disagree.

## Final report (mandatory, short)

```
Setup:    OK (JDK 21, Pillow 11.x)
Captured: swipe 7 frames, download 8 frames (1 test, 1 run)
Verified: 15/15 PNG present, shots_manifest OK (no duplicate md5), 2 frames viewed
GIFs:     swipe.gif, download.gif
Runs:     compile+capture x2 (reasons: ...)
Open:     anything not captured or not verified, stated plainly
```

A report without the `Open` line is incomplete.
