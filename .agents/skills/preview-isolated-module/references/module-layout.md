# keyboard-mapping-lab module — layout and symbols

The module from PR #10 (`feature/keyboard-mapping-lab-preview`, sha c1afe495).
Isolated Gradle project under `keyboard-mapping-lab/`; it does **not** touch the
production `:app` module.

```
keyboard-mapping-lab/
├── settings.gradle.kts          rootProject.name = "AetherKeysKeyboardMappingLab", include(":app")
├── build.gradle.kts             AGP 9.1.1, Kotlin compose plugin 2.2.10
├── gradle.properties            org.gradle.workers.max=2
└── app/
    ├── build.gradle.kts         compileSdk 36, minSdk 26, compose-bom 2024.09.00
    └── src/main/java/com/eartraining/<module>/
        ├── MainActivity.kt      setContent { KeyboardMappingScreen() } with darkColorScheme
        └── ui/KeyboardMappingScreen.kt   the whole screen (758 lines)
```

Build: `./gradlew -p keyboard-mapping-lab :app:assembleDebug` (needs JDK 21).
APK: `keyboard-mapping-lab/app/build/outputs/apk/debug/app-debug.apk` (~9.5 MB).

## Screen symbols (`ui/KeyboardMappingScreen.kt`)

| Symbol | Role |
|---|---|
| `KeyboardMappingScreen()` | top-level composable, holds all state |
| `object C` | palette (bg, panel, blue, amber, rose, sage, violet, ok…) |
| `enum Section` | HOME / TRAINING / ASSESSMENTS / LIBRARY / PROFILE |
| `enum Mode` | CONTROL / MUSICAL |
| `enum Trigger` | TAP / HOLD |
| `data class Action` | id, title, group, section, trigger, hint |
| `data class KeyCapSpec` | code, label, width |
| `actions` | 25 mappable functions across the 4 sections |
| `keyRows` | 6 rows of `KeyCapSpec` (full ANSI layout) |
| `notes` | letters A..K → C4..C5 (MUSICAL mode) |
| `Header` | title, CONTROL/MUSICAL segmented, PROFILE menu, MASTER switch |
| `SectionRail` | section list + engine switches + profile settings |
| `ActionBrowser` | grouped action list, LISTEN badge, assigned key badge |
| `KeyboardPanel` | keybed frame, listening bar, legend |
| `KeyCap` | one key: well, skirt, cap, LED, label |
| `Inspector` | selected function, LISTEN/UNLISTEN, Unmap, last event |
| `keyLabel(code)` | Android key code → display label |

## State and behaviour

- Default mappings: M=Mute, S=Solo, N=Next Snapshot, P=Prev Snapshot,
  ←/→=Prev/Next Patch, 1/2=Pad 1/2.
- `assign(actionId, code)` resolves a conflict into a `pending`/`conflictId` pair
  that drives the "Key already assigned" dialog.
- Listen timeout: 15 s (`LaunchedEffect(listeningId)`).
- Key handling is in `onPreviewKeyEvent`; HOLD actions add to `pressed` on DOWN
  and clear on UP.

## Interactive emulator

Generator: `tools/kml_emulator.py` → `/workspace/dl/pub/kml/index.html`.
It mirrors the palette and behaviour above; DOM key codes use the Web `KeyboardEvent.code`
values (`KeyA`, `Digit1`, `ArrowLeft`…) which map 1:1 to the Android key codes used
in the screen.
