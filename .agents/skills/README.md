# Agent skills installed in this repository

**142 skills**, including 11 first-party adaptive-agent skills — nothing is left "to activate later".

Skills live in `.agents/skills/<name>/SKILL.md`. Only `name` and `description` are
loaded at session start (progressive disclosure); the body is read on demand.
Upstream licences are kept in `.agents/LICENSES/<repo>/`.

- Conflict rule between these skills and the repo documents: `PRECEDENCE.md`.
- Measured comparison with `DesignKit.md` / `DESIGN_AGENT.md`: `DESIGN-VS-SKILLS.md`.
- Vendored skills were all promoted on 2026-11-23; `vendor/` no longer exists.
- Subagents, slash commands and checklists live in `plugins/ear-toolkit/`
  (deliberately no `skills/` — they would duplicate this directory).

## Kotlin / Jetpack Compose — component & API design

| Skill | Source | Use for |
|---|---|---|
| `compose-component-design` | chrisbanes/skills | reusable component APIs, modifier parameter, slot APIs |
| `compose-state-and-effects` | chrisbanes/skills | state ownership, hoisting, `remember`, effect selection |
| `compose-animations` | chrisbanes/skills | enter/exit visibility, `animate*AsState`, motion |
| `compose-focus-navigation` | chrisbanes/skills | TV/keyboard/desktop focus, accessibility focus order |
| `kotlin-api-design` | chrisbanes/skills | member vs extension, factories, DSL shape |
| `kotlin-concurrency-and-flow` | chrisbanes/skills | scope ownership, `StateFlow`, structured concurrency |
| `kotlin-control-flow` | chrisbanes/skills | `when`, guard conditions, early return |
| `compose-expert` | aldefy/compose-skill | Compose guidance grounded in real androidx source |
| `compose-architecture` | Meet-Miyani/compose-skill | app/feature layering for Compose |
| `compose-feature` | Meet-Miyani/compose-skill | add a screen/sheet/dialog slice end to end |
| `compose-ui` | Meet-Miyani/compose-skill | screen-level UI composition |
| `compose-data` | Meet-Miyani/compose-skill | repository/state wiring for a Compose feature |

## Compose performance & stability

| Skill | Source | Use for |
|---|---|---|
| `compose-performance` | chrisbanes/skills | recomposition cost, skippability, phase reads |
| `understanding-stability-inference` | skydoves | why a type is unstable |
| `diagnosing-compose-stability` | skydoves | read compiler stability reports |
| `stabilizing-compose-types` | skydoves | `@Immutable`/`@Stable`, `stabilityConfigurationFiles` |
| `visualizing-recomposition-cascades` | skydoves | stability-analyzer plugin workflow |
| `debugging-recompositions` | skydoves | find who recomposes and why |
| `deferring-state-reads` | skydoves | push reads to draw/layout phase |
| `choosing-derivedstateof` | skydoves | `derivedStateOf` vs plain state |
| `avoiding-subcomposition-pitfalls` | skydoves | `SubcomposeLayout`, `BoxWithConstraints`, `Scaffold` |
| `optimizing-lazy-layouts` | skydoves | `Lazy*` jank, `key`, `animateItem` |
| `using-efficient-effects` | skydoves | `LaunchedEffect` vs `DisposableEffect` vs `SideEffect` |
| `collecting-flows-safely` | skydoves | `collectAsStateWithLifecycle` |
| `android-benchmark-comparison` | chrisbanes/skills | Macrobenchmark runs, ranking noise |
| `gradle-run` | chrisbanes/skills | choosing the right Gradle wrapper/invocation |

## Android platform & testing

| Skill | Source | Use for |
|---|---|---|
| `claude-android-ninja` | Drjacky | Android+Kotlin+Compose breadth (MVVM, Hilt, Room 3, Navigation3, migration) |
| `compose-ui-testing-patterns` | chrisbanes/skills | Compose UI tests, screenshot/baseline recording |
| `compose-screens-footguns` | maxrave-dev | navigation, insets, pagers, toolbars traps |
| `compose-visuals-footguns` | maxrave-dev | theme tokens, gradients, scrims, shadows traps |
| `state-and-background-footguns` | maxrave-dev | `StateFlow` conflation, `flatMapLatest`, job lifecycles |
| `data-layer-footguns` | maxrave-dev | Room/SQLite, DataStore, migrations |
| `media-playback-footguns` | maxrave-dev | Media3/ExoPlayer, audio focus, fades, DSP, queues |
| `kmp-architecture-footguns` | maxrave-dev | expect/actual, module splits, Koin/ViewModel traps |
| `desktop-and-build-footguns` | maxrave-dev | R8, packaging, native libs, deep links |
| `remote-api-footguns` | maxrave-dev | Ktor clients, defensive parsing |
| `webview-footguns` | maxrave-dev | WebView startup/renderer traps |
| `engineering-method-footguns` | maxrave-dev | run the discriminating experiment, read build logs bottom-up |
| `footgun-scan` | maxrave-dev | scan a diff for known footgun shapes |

## UI / UX & design

| Skill | Source | Use for |
|---|---|---|
| `ui-ux-pro-max` | nextlevelbuilder | searchable styles, palettes, font pairings, UX rules |
| `design` | nextlevelbuilder | brand identity, tokens, UI styling, logos |
| `design-system` | nextlevelbuilder | token architecture, component specs |
| `ui-styling` | nextlevelbuilder | shadcn/ui + Tailwind (web pages only) |
| `frontend-ui-engineering` | addyosmani | production UI: accessible, responsive |
| `accessibility-engineering` | addyosmani | WCAG 2.2 AA audit + remediation |

## Code review & engineering workflow

| Skill | Source | Use for |
|---|---|---|
| `code-review-and-quality` | addyosmani | multi-axis review before merge |
| `code-review-skill` | awesome-skills | per-language review guides (Kotlin, C/C++, Java…) |
| `code-simplification` | addyosmani | simplify without changing behaviour |
| `debugging-and-error-recovery` | addyosmani | root-cause debugging loop |
| `performance-optimization` | addyosmani | profile before optimising |
| `security-and-hardening` | addyosmani | audit input handlers, auth, secrets |
| `test-driven-development` | addyosmani | red-green-refactor |
| `incremental-implementation` | addyosmani | thin verifiable slices |
| `planning-and-task-breakdown` | addyosmani | spec → ordered tasks |
| `context-engineering` | addyosmani | agent context hygiene |
| `doubt-driven-development` | addyosmani | adversarial review of decisions |
| `run-project` | chrisbanes/skills | project board, next eligible item |
| `preview-isolated-module` | this repo | compile → capture → emulator page |
| `html-to-compose-fidelity` | ce depot | maquette JSX/HTML -> Compose **mesure** (`tools/html_geom.py`) : px->dp/sp, ecarts, approximations declarees |
| `sandbox-capture-workflow` | ce depot | capture Robolectric/Roborazzi sans boucles : etat stateless, 1 test, frames par parametres, preuve du nombre de PNG |
| `mockup-to-android-xml` | ce depot | maquette -> XML Views **mesure** (ConstraintLayout, drawables, colors/dimens/strings), non-equivalences declarees |
| `deep-research` | ce depot | recherche profonde 4 sources + crawl sitemap, pages sur disque, ~500 tokens lus au lieu de 17 000 |
| `audio-dsp-review` | kunitoki/sonic-skills (Unlicense) | securite temps reel, denormaux, allocation dans le callback |
| `audio-numerics-review` | kunitoki/sonic-skills (Unlicense) | numeriques flottants, accumulation, stabilite |
| `audio-artifacts-debug` | kunitoki/sonic-skills (Unlicense) | clics, zipper, aliasing, discontinuites |
| `audio-performance-debug` | kunitoki/sonic-skills (Unlicense) | cout CPU par bloc, voix, hot path |
| `audio-signal-flow-explainer` | kunitoki/sonic-skills (Unlicense) | cartographier une chaine de traitement |
| `anti-slop` | Gesso-Build/skills (MIT) | 73 garde-fous deterministes contre le rendu 'genere par IA' |
| `design-critique` | cuellarfr/design-skills (MIT) | critique UI heuristique, lois UX, accessibilite |
| `self-refine` | Thomaszhou22/self-refine-skill (MIT) | GENERATE -> CRITIQUE -> REFINE, auto-jugement borne |

## Compléments (2e passe, 2026-11-23)

**Compose — mesure, build, hot reload (skydoves, 15)**
`auditing-compose-performance`, `generating-baseline-profiles`,
`testing-compose-in-release-mode`, `tracing-recompositions-at-runtime`,
`using-stability-analyzer-ide-plugin`, `enforcing-stability-in-ci`,
`ordering-modifier-chains`, `migrating-to-modifier-node`,
`configuring-lazy-prefetch`, `configuring-r8-for-compose`,
`using-strong-skipping-correctly`, `setting-up-compose-hotswan`,
`understanding-hot-reload-limits`, `preserving-state-across-reloads`,
`iterating-with-ai-and-mcp`.

**Compose — projet et plateforme (Meet-Miyani, 3)**
`compose`, `compose-platform`, `compose-project`.

**Workflow d'ingénierie (chrisbanes, 9)**
`to-plan`, `implement-with-subagents`, `subagent-delegation`, `deliver-issue`,
`release-kotlin-library`, `changelog`, `grounded-writing`, `shepherd`,
`using-chrisbanes-skills`.

**Workflow d'ingénierie (addyosmani, 14)**
`idea-refine`, `interview-me`, `spec-driven-development`, `source-driven-development`,
`api-and-interface-design`, `constraint-driven-development`, `browser-testing-with-devtools`,
`ci-cd-and-automation`, `git-workflow-and-versioning`, `documentation-and-adrs`,
`deprecation-and-migration`, `observability-and-instrumentation`, `shipping-and-launch`,
`using-agent-skills`.

**Design hors UI d'app (nextlevelbuilder, 3)**
`brand`, `slides`, `banner-design` — identité de marque, présentations, bannières.
Ne pas les utiliser pour l'UI de l'app.

Catalogue upstream de la couche performance : `skydoves-compose-perf-INDEX.md`.

## UI precision pack (2026-12-06) — mesurer au lieu de deviner

Six skills importés d'un pack externe, **adaptés au dépôt et vérifiés sur une capture réelle**.
Le contrat commun : spec chiffrée → couches → rendu → diff pixel → verdict PASS/FAIL.

| Skill | Source | Use for |
|---|---|---|
| `ui-replicate-workflow` | pack ui-precision | protocole maître REPLICATE / COPY / ANALYZE / MODIFY (phases 0→6) |
| `ui-spec-extract` | pack ui-precision | image → `spec.json` (ratio, palette, profil, stries) via `extract_spec.py` |
| `ui-visual-diff` | pack ui-precision | rendu vs référence → PASS/FAIL chiffré, `--align N`, aperçu REF\|OUT\|ΔE |
| `compose-skeuo-recipes` | pack ui-precision | helpers `DrawScope` (cylindre, stries shader, reflet, LED) + `SkeuoKit.kt` compilé |
| `ui-translate-xml-html-compose` | pack ui-precision | tables px→dp, angles CSS/XML→Brush, ARGB, ombres + `verify_mapping.py` |
| `ui-modify-surgical` | pack ui-precision | diff minimal, un paramètre, avant/après, non-régression prouvée |

Preuves mesurées (2026-12-06) : molette pitch réelle `work/pitchwheel/` → **PASS**
(`ssim 0.866, ΔE 3.8, prof 0.90/0.94, arêtes 0.79`) ; tables de conversion 12/12 sur
`AGENTS/docs/mockups/sheets-editor.html` ; modification chirurgicale confinée (`ΔE 0.3` sur
`x_gauche`, 0.0 ailleurs). Kit compilé : `app/src/main/java/com/eartraining/skeuo/SkeuoKit.kt`.

## Notes for this repository

- These skills are **unverified third-party content**. The arbitration is in
  `PRECEDENCE.md`: repo facts win, but on a topic a skill and a design document both
  cover, **the skill wins**.
- Two upstream skills describe tooling this repo does not have (`ui-styling` assumes
  shadcn/Tailwind; `visualizing-recomposition-cascades` assumes the skydoves
  stability-analyzer plugin). Use them for principles, not for commands.
- `vercel-labs/agent-skills` was **not** imported: the repository ships no LICENSE,
  so its content cannot be redistributed here.
- The app UI is English-only; any example label copied from a skill into Kotlin must
  be translated and moved to `strings.xml` / Compose resources.


## Adaptive Agent Intelligence — first-party skills

These skills form a coordinated reasoning layer. They complement the existing 102 specialist skills; they do not replace them.

| Skill | Responsibility |
|---|---|
| `adaptive-agent-core` | Overall task framing, context-aware reasoning, coordination and completion gate |
| `context-intelligence` | Relevant user/project context, constraints, decisions and evidence |
| `intent-reasoning` | User jobs, button semantics, behavior and destination inference |
| `structural-reuse-intelligence` | Search, evaluate, reuse, adapt, compose or replace existing assets |
| `visual-functional-judgment` | Rendered UI, interaction, accessibility and experience critique |
| `creative-intelligence` | Purposeful divergent exploration and transformation |
| `kit-exploitation-and-modeling` | Deep use of kit primitives, materials, geometry and rendering techniques |
| `skill-orchestration` | Select, load, sequence, combine and verify specialist skills |
| `research-intelligence` | Broad source-driven research and qualified synthesis |
| `continuous-learning` | Scoped lessons, confidence, provenance and reuse |
| `self-critique-and-verification` | Bounded adversarial review and evidence-based validation |

Full operating specifications:
- `docs/ADAPTIVE_AGENT_ARCHITECTURE.md`
- `docs/ADAPTIVE_AGENT_OPERATING_PROTOCOL.md`
- `docs/ADAPTIVE_AGENT_EVALUATION.md`
- `docs/ADAPTIVE_AGENT_ROLLOUT.md`
- `.openhands/memory/lessons/README.md` and `LESSON_TEMPLATE.md`

**Important:** the selector remains lexical candidate discovery. The orchestration skill governs actual loading and application. Do not count recommendations as skill invocation.

## Couche adaptative vs skills specialises (2026-11-23)

Les 10 skills marques `generic: true` (`adaptive-agent-core`, `context-intelligence`,
`intent-reasoning`, `skill-orchestration`, `self-critique-and-verification`,
`continuous-learning`, `creative-intelligence`, `structural-reuse-intelligence`,
`visual-functional-judgment`, `research-intelligence`) sont une **couche de
raisonnement**, pas des candidats : toujours applicables, jamais en concurrence.

`tools/skill_select.py` les sort du classement et les affiche a part (`couche : ...`).
Sans ce garde, ils evincaient les skills qui portent la procedure, mesure a l'appui :

| Tache | Couche (avant) | Specialiste (avant) |
|---|---|---|
| capture de l'ecran Training | `visual-functional-judgment` **27** | `sandbox-capture-workflow` **24** |
| critique d'interface | `self-critique-and-verification` **45** | `design-critique` **24** |

### Preseance quand deux skills se recouvrent

| Sujet | Specialiste (execute) | Couche (verifie) |
|---|---|---|
| recherche | `deep-research` — l'outil qui fouille | `research-intelligence` — le protocole |
| critique UI | `design-critique` — 9 fichiers de reference | `self-critique-and-verification` — la porte de sortie |
| selection | `tools/skill_select.py` — le score | `skill-orchestration` — la combinaison |

**Le specialiste execute, la couche verifie. Jamais l'inverse.** Un skill de protocole
n'a pas de procedure propre : s'il gagne le classement, l'agent recoit « sois rigoureux »
au lieu de « voici les commandes ».

## Cycle obligatoire d'un skill (2026-11-23)

1. **Decouvrir** — le hook injecte 3 candidats a chaque message (`tools/skill_select.py`).
2. **Appliquer** — `python3 tools/skill_apply.py --text "<tache>" --skill <nom>` imprime
   la procedure du skill et enregistre la decision.
3. **Livrer** — `git commit` est refuse sans decision de moins de 90 minutes
   (`.git/hooks/pre-commit` -> `tools/skill_gate.py`, installe par `agents_restore.sh`).
   `SKILLS_OK=1` pour passer outre en connaissance.

Un skill cite mais jamais applique est du decor : le garde existe pour ca.
`python3 tools/skill_select.py --audit` liste les skills jamais choisis.


## Superpowers workflow methods (2026-11-28)

`superpowers-workflow` is the routing and synthesis layer for the adapted [obra/superpowers](https://github.com/obra/superpowers) methods. It does not create a second plugin or duplicate existing skills. It coordinates these existing procedures: `idea-refine` / `interview-me` / `spec-driven-development` (brainstorming), `planning-and-task-breakdown` (plans), `incremental-implementation` (execution), `test-driven-development` (RED/GREEN/REFACTOR), `debugging-and-error-recovery` (root cause), `code-review-and-quality` (request/review), `agent-development` (skill/agent authoring), plus OpenHands subagents and branch workflows. Read `docs/SUPERPOWERS_INTEGRATION.md` for the full upstream inventory and omissions.
