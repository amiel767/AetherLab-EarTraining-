---
name: preview-isolated-module
triggers: module preview isolated robolectric shot emulator branch page commits over compiled captured hands interactive
description: This skill should be used when the user asks to "compile the new PR", "capture the new commits", "preview a module", "show a preview in the economical format", "build an emulator visualization", or hands over a PR/branch that ships an isolated Android module (like keyboard-mapping-lab) that must be compiled, captured, and delivered as an interactive page. Also use for "keyboard-mapping-lab-preview" and any "preview" of a standalone Compose screen.
---

# Preview an isolated Android module (compile → capture → emulator page)

The repository ships several isolated preview modules (for example
`keyboard-mapping-lab/` from PR #10) that are **separate Gradle projects** under
the repo root, not part of the production `:app`. A preview request means:
compile the module, produce a real render capture, and deliver an **interactive
HTML page that emulates the screen** — all in the economical delivery format
(compressed WebP, a generated page served by `tools/serve.py`).

## Acceptance points (list these before coding)

1. The module's `:app:assembleDebug` reports `BUILD SUCCESSFUL`.
2. A real render capture exists (Roborazzi PNG) and is not blank.
3. An interactive HTML page renders the screen and its core interactions work.
4. The page is served on port 12000 and the URL is delivered.
5. Everything is committed and pushed to `main`, no GitHub workflow started.

## Step 1 — Locate the module and its PR

```bash
cd /workspace/project/NewKeys-
git fetch origin --prune
# list PRs; the head ref names the module branch
curl -s "https://api.github.com/repos/amiel767/NewKeys-/pulls?state=open" \
  -H "Authorization: Bearer $GITHUB_TOKEN" \
  | python3 -c "import sys,json;[print(p['number'],p['title'],p['head']['ref']) for p in json.load(sys.stdin)]"
```

Fetch the PR **by SHA** (`git fetch origin <sha>`). `FETCH_HEAD` is overwritten by
other fetches, so pin the SHA into a worktree:

```bash
git worktree add /workspace/<name>-pr <sha>
```

Work in the worktree; the module is its own Gradle project with its own
`settings.gradle.kts`.

## Step 2 — Compile the module

The sandbox is re-provisioned between sessions: a JDK may be missing. Install it
once (Debian trixie ships `openjdk-21-jdk`, **not** `-headless`):

```bash
sudo -n apt-get update -qq && sudo -n apt-get install -y -qq openjdk-21-jdk unzip zip
```

Then build from the repo root of the worktree:

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export ANDROID_HOME=/workspace/android-sdk ANDROID_SDK_ROOT=/workspace/android-sdk
echo "sdk.dir=/workspace/android-sdk" > local.properties
./gradlew -p keyboard-mapping-lab :app:assembleDebug --no-daemon --max-workers=2
```

A draft PR often **does not compile**. Read the Kotlin error and apply the minimal
fix. Known trap: `BoxWithConstraints` exposes `maxWidth`/`maxHeight` through a
`@LayoutScopeMarker` scope, so the values are **not reachable inside a nested
`forEach`/lambda**. Capture them into locals right after the scope opens:

```kotlin
BoxWithConstraints(...) {
    val maxW = maxWidth          // capture once, then use maxW in nested lambdas
    ...
    Row(Modifier.padding(horizontal = maxW * insets[row]))
}
```

Rebuild until `BUILD SUCCESSFUL`.

## Step 3 — Capture a real render (Roborazzi)

The module has no tests. Add the Roborazzi plugin and test deps to
`<module>/build.gradle.kts` (versions from `gradle/libs.versions.toml`:
robolectric 4.16.1, roborazzi 1.59.0), plus `testOptions { unitTests { isIncludeAndroidResources = true } }`.

Write a capture test under
`<module>/app/src/test/java/.../XxxCaptureTest.kt`:

- `@RunWith(RobolectricTestRunner::class)`, `@GraphicsMode(NATIVE)`
- `@Config(qualifiers = "w851dp-h393dp-440dpi", sdk = [36])` — landscape, matches the device.
- Set `rule.mainClock.autoAdvance = false`, then `advanceTimeBy(1200)` before
  `captureRoboImage(...)` — the screen has infinite animations that raise
  `AppNotIdleException` otherwise.
- Never run `recordRoborazziDebug` unfiltered in this repo (other modules contain
  an infinite loop test). Always pass `--tests`.

```bash
./gradlew -p keyboard-mapping-lab :app:recordRoborazziDebug \
  --tests "com.aetherkeys.keyboardmappinglab.KeyboardMappingCaptureTest" \
  --no-daemon --max-workers=2
```

The PNG lands in `<module>/app/build/outputs/roborazzi/`. Confirm it is not blank
by checking pixel stddev (≥ ~10 per channel), then re-encode to WebP with Pillow.

## Step 4 — Build the interactive emulator page

Port the Compose screen to a **self-contained** HTML/CSS/JS page (no CDN) with a
generator script under `tools/<name>_emulator.py` (repo rule: pages are written by
generators, never edited by hand). Output to `/workspace/dl/pub/<name>/index.html`.

Replicate faithfully: the colour palette object, the section rail, the action
browser (grouped list, LISTEN state), the drawn keybed (row insets, per-key tint
by section), the inspector, and the conflict dialog. Wire the same behaviour:
click a function → LISTEN → press a physical key (or click a key cap) → assign;
conflict → Replace/Cancel; MUSICAL mode plays notes; MASTER suspends.

Embed the Roborazzi capture as a `<details>` proof block so the page shows both
the emulator and the real render.

## Step 5 — Serve and verify

```bash
python3 tools/serve.py &            # port 12000, Cache-Control: no-store
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:12000/<name>/
```

Verify in the browser: the screen renders, and an assignment round-trip works
(click a function, click a key, the badge appears). Deliver the URL
`https://work-1-...prod-runtime.all-hands.dev/<name>/`.

## Step 6 — Commit and push

```bash
git add tools/<name>_emulator.py <module fixes> <capture test>
git commit -m "[Preview] <module> compile + capture + emulator — Compile: OK" \
  -m "Co-authored-by: openhands <openhands@all-hands.dev>"
git push origin HEAD:main
```

`release.yml` is `workflow_dispatch` only, so a push starts nothing. Never launch
a workflow or release without explicit approval.

## Additional Resources

### Scripts
- **`scripts/check_blank.py`** — report mean/stddev of a PNG to detect a blank capture.

### Reference Files
- **`references/module-layout.md`** — the keyboard-mapping-lab module structure and its screen symbols.
