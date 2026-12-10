# Game UI research — Duolingo and music-training competitors

## Why this document exists

The product direction is a musical ear-training **game**, not a settings panel with
audio. The reference is Duolingo's path, HUD, feedback and celebration language,
adapted to the AetherLab dark navy theme. This note records what was inspected,
what was borrowed, and what was deliberately rejected.

## Duolingo — package inspected

- Package: `com.duolingo`
- Version: `6.108.3` (`versionCode 2514`)
- Download: `duolingo.xapk`, 213 MB, from APKPure's CDN
  (`https://data.winudf.com/.../duolingo.xapk`; APKMirror blocked by Cloudflare).
- Base APK: `com.duolingo.apk`, 168 MB.
- Resource dump: `aapt2 dump resources` from Android SDK build-tools 36.0.0.
- Evidence images: `docs/research/duolingo/` and `docs/research/duolingo/path/`.

### Path screen

`res/layout/layout_new_path.xml` is the path container. Its level item is
`res/layout/view_path_level_oval.xml`; related resources include
`view_path_level_chest`, `view_path_level_star`, `view_path_level_trophy` and
`xpBoostPathTooltipAnimationSize`.

The visual grammar, confirmed by the screenshots:

1. A **winding vertical path**, not a list or a grid.
2. Round nodes with three states: completed (filled, check), current (larger,
   coloured ring, star), locked (dark, low contrast).
3. A **tooltip anchored to the current node** ("START", "+10 XP"), not to the
   top of the page.
4. A segmented or continuous path line whose completed portion is coloured.
5. Units have their own colour identity; a chest and a trophy punctuate the
   unit.
6. Very short labels under nodes; the path carries the navigation, not a card
   per lesson.

### Lesson screen and HUD

The lesson HUD uses a top row of hearts and a segmented progress bar. Feedback
is a large coloured block with a mascot, a one-word verdict ("Perfect!"),
a one-line explanation and a reward chip. The result screen repeats the mascot,
the score, the accuracy and a primary "continue" action.

### Music course

The music course is not a generic quiz. Its layouts include:

- `fragment_music_key_play`
- `fragment_music_animated_staff`
- `fragment_music_staff_play`
- `fragment_music_pitch_arrange`
- `fragment_music_rhythm_tap_l_r`
- `fragment_music_match`
- `fragment_music_memory_listen_repeat`
- `fragment_music_song_practice`

That confirms the pattern kept here: **listen, see the keyboard/staff, act**.
The app is a music game, so the piano and the note map belong inside the answer
flow.

### Palette extracted from the APK

| Token | Value |
| --- | --- |
| `Green4` | `#58CC02` |
| `Green5` | `#2CA900` |
| `Green6` | `#1F7302` |
| `Purple4` | `#CE82FF` |
| `Purple5` | `#A568CC` |
| `Pink4` | `#FF86D0` |
| `Orange4` | `#FF9600` |
| `Blue3` | `#84D8FF` |

These are reference values only. AetherLab keeps its own navy/soft-blue palette;
the borrowed part is the **3D lip, node states, segmented progress, reward
language**, not Duolingo's green.

## Other music apps

- **Yousician** — gamified path by level, streak and practice goals. Useful for
  the idea that a music skill is a journey, not a single test.
- **ToneSeed** — circle of fifths, keyboard and interval exercises on one home
  screen. Direct inspiration for the interactive harmony map.
- **Perfect Ear** — interval cards, piano and clean answer feedback. Useful for
  answer-card readability.
- **Simply Piano** — falling notes and immediate play feedback. Rejected here:
  it requires a real-time note detector and would fight the ear-first brief.

Evidence: `docs/research/other/` (`yousician_path.webp`,
`toneseed_home.webp`, `toneseed_circle.webp`, `toneseed_interval.webp`,
`perfectear_interval.webp`, `contact_sheet.png`).

## What was implemented in AetherLab

### Home = a game map

- `GameHud`: streak, XP, hearts, level.
- `AetherMascot` in a hero card with unit name, one-line promise and a daily
  goal ring.
- `LessonPath`: five nodes on a winding curve; completed, current and locked
  states; a `START` pill beside the current node; trophy boss node.
- `CircleOfFifths`: 12 major keys, relative minors, key signature, selected and
  target highlighting, tap to hear the root.
- `PianoKeyboard`: two octaves, real black/white geometry, root and target
  highlighted, tap to play, note labels on the home version.

### Training = a music lesson

- HUD with hearts, XP and a segmented progress bar.
- A listening well with waveform and a replay button.
- A compact circle of fifths plus a two-octave piano that highlight the root and
  the target of the current exercise.
- Four chunky answer cards (A–D) with semitone counts; correct answer turns
  sage, wrong answer turns rose.
- Mascot feedback: "Perfect!" or "Not quite", with the correct interval and its
  size in semitones.
- Result screen: "Perfect lesson!", score, total XP, accuracy, hearts, per-answer
  dots, "Train again" and "Back to Home".

### Deliberately rejected

- Copying Duolingo's exact green palette.
- A generic "Start Training" landing page.
- A plain list of lessons.
- A staff notation renderer in the first pass: the piano plus the circle of
  fifths already make the screen musical, and a staff would add fragile layout
  without improving the ear-first loop.

## Sources

- Duolingo on Google Play:
  `https://play.google.com/store/apps/details?id=com.duolingo`
- Duolingo Music announcement:
  `https://blog.duolingo.com/duolingo-music-course/`
- Yousician: `https://yousician.com/`
- ToneSeed: `https://toneseed.app/`
- Perfect Ear: `https://www.perfectear.app/`
- Simply Piano: `https://www.joytunes.com/simply-piano`

## Creative UI v2 integration (2026-12-09)

Source archive: `EarTraining_Creative_UI_v2.zip`, five files:
`Color.kt`, `AetherMascot.kt`, `LiquidBubbleBottomBar.kt`, `HomeScreen.kt`,
`TrainingScreen.kt`.

Adopted:

- **LiquidBubbleBottomBar** — 64 dp dock, concave notch, 46 dp active bubble,
  spring 0.68 / 0.88. Kept the test contract `bottom_bar`, `tab_capsule`,
  `tab_<Tab>` and switched tab targets to `selectable` so selected state is
  exposed to accessibility.
- **Mascot choreography** — five body forms: `BlobAura`, `SoulFluid`,
  `CatCurious`, `Rocker`, `SleepyNeon`; mood drives aura, tilt and bounce.
  The Rocker body gets a rim stroke so the obsidian silhouette stays visible on
  the dark result screen.
- **Home** — studio header + daily ring, tappable morphing mascot, and a
  `Journey / Harmony Map / Keys` pill switcher. Tabs carry
  `home_tab_<TAB>` test tags.
- **Training** — ear-first answer pills without A/B/C/D letters; circle and
  piano are revealed only after the answer, with a mascot feedback card and a
  single primary `Next` action.
- **Palette v2** — deeper canvas `#0D0F14`, surfaces `#151821 / #1C202B /
  #252A38`, teal `#38B2A5`, amber `#E59A3C`, sage `#6FCF97`, danger `#E06C53`.
  The paper palette remains available.

Integration fixes applied after import:

- Added the teal and mascot-only fields to the existing `EarColorPalette`
  instead of replacing the file, so `AetherPaperLightPalette` and the theme
  entry point keep compiling.
- Shortened Home copy to `Continue`, `Tap Aether` and `Play` so the hero fits
  at 360 dp.
- Selected bottom label uses 9 sp and `maxLines = 1` so `Assessments` fits at
  360 dp.
- Updated `HomeTrainingCaptureTest` for the new tab switcher and the
  `Feel the distance.` training headline.
