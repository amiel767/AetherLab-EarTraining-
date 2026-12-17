# Project memory (index)

Index court : seules les règles opératoires vivent ici. Le détail (sessions,
inventaires, décisions passées) est dans `.openhands/memory/AAAA-MM-JJ.md`, dans
`.openhands/memory/wiki/` et dans les leçons `.openhands/memory/lessons/`, à lire
**à la demande**. Le produit est décrit par `ARCHITECTURE_PLAN.md` — le lire avant
toute décision de conception.

## RÈGLE PERMANENTE — lire les documents agents à chaque session
- **Toujours lire, dans cet ordre :** `AGENTS/AGENT_MASTER.md` →
  `AGENTS/AGENT_DESIGNER.md` → `AGENTS/DESIGN_AGENT.md` → `AGENTS/DesignKit.md` →
  `AGENTS/kits/DesignKit/INDEX.md` + `README.md` → `AGENTS.md` →
  `AGENTS/GUIDE_AGENT.md`. Documents obligatoires, aucun agent délégué exempté.
- `AGENTS/DESIGN_AGENT.md` avant **toute** tâche visuelle (page, écran, composant,
  logo, UI, maquette). Il porte les règles d'or : tokens avant magic numbers, layout
  par règles, vérification par mesure/capture, minimum de modification, stop après
  2 échecs.
- `AGENTS/DesignKit.md` = bibliothèque de **directions** (2 600 l.) : se cite **par
  section**, ne s'écrit pas. `AGENTS/kits/DesignKit/INDEX.md` = catalogue compilé
  `M001..M228` ; `AGENTS/kits/StudioKit/INDEX.md` = `S001..S138`. Chercher avant de
  dessiner (`tools/design_lookup.py`), puis réutiliser ou justifier.
- `AGENTS/PROTOCOLE_AGENT_PRECISION.md` et `AGENTS/docs/` complètent la méthode
  (protocoles adaptatifs, exécution design, qualité d'agent).

## ⛔ CONTRAINTES ABSOLUES
1. **Ne JAMAIS déclencher de workflow/release GitHub** sans accord explicite.
   Construire l'APK en local et pousser un commit est acceptable.
2. **Journal `docs/journal/AAAA-MM-JJ.md` obligatoire** : recopier verbatim chaque
   message utilisateur AVANT la première action, puis à chaque message. Jamais de
   résumé.
3. **Raisonnement visible** : écrire 1-2 phrases de raisonnement en texte visible
   avant chaque appel d'outil. Le CoT natif n'est pas rendu par l'UI web.
4. **Livrer un lien** vers les captures des interfaces touchées, jamais un PNG brut.
   Page filtrée par sujet (`tools/shots_page.py --only …`), jamais la page globale.
5. **Périmètre fermé** : suivre uniquement les tâches demandées. Un problème hors
   périmètre se **signale**, ne se corrige pas sans demande.

## Mode économique (demande utilisateur)
- Toute commande sort ≤ 10 lignes : `cmd > /tmp/x.log 2>&1; tail -3`. Jamais de
  `ls -la`/`grep`/`cat` non filtré, jamais de heredoc de script (il revient en
  entier), jamais de listing complet. Une conversation qui gonfle coûte à chaque tour.
- Le contexte dépôt est renvoyé à chaque tour : ne pas remettre d'historique dans
  `AGENTS.md` ni `MEMORY.md`. Un journal va dans `docs/journal/`, une leçon dans
  `.openhands/memory/lessons/`, un fait court dans l'index.

## Projet EarTraining — repères
- Application Android native d'entraînement auditif. Référence produit :
  `ARCHITECTURE_PLAN.md` (vision, pédagogie, évaluations, Drone Studio, Pocket Mode,
  gamification, analytics, instruments, packs, mascottes).
- Promesse : **apprendre à entendre et comprendre la musique en jouant**, pas une
  succession de QCM. Principes : *Feel before naming*, *Play to learn*, *Learn
  anywhere*, *Transfer over memorization*, *Audio quality is foundational*.
- Trois espaces structurants : **Training World** (guidé/évalué) et **Musical
  Playground** (libre), plus Drone Studio, Pocket Mode, Confusion Laboratory.
- Le dépôt `amiel767/Sample-Pack` est séparé : ne pas le confondre avec ce dépôt.
- L'app n'existe pas encore en code : le dépôt contient le plan et l'outillage agent.
  Ne pas inventer de chemins `app/src/...` tant qu'ils n'existent pas.

## Design System Pack (2026-12-09)
- **Thème AetherLab (2026-12-09)** : le pack réutilise `AppColors.kt` d'AetherLab
  (`/workspace/pr13/app/src/main/java/com/soundstage/mixer/ui/theme/AppColors.kt`) :
  fond `#141B27` → `#0F141D`, panneaux `#1A2230`/`#232C3E`, encre `#E9EDF5`,
  accent `#8FB2E8`, sauge `#86A394`, ambre `#D8A24A`, rose `#C2587A`, danger
  `#E8708F`. Tokens renommés `accentBlue` / `accentSage` / `accentAmber` /
  `accentDanger`. Polices Plus Jakarta Sans + JetBrains Mono, rayons 18/16/12 dp.
- **Langue de l'app : anglais (US)** — tous les textes visibles, libellés et
  exemples du pack. Documentation et échanges en français.
- Source : `design/DESIGN_SYSTEM.md` + `design/EarTraining_DesignSystem_Pack.zip`,
  extrait dans `design/ear_training_design_system/` (9 fichiers Kotlin, 754 lignes).
  Package renommé `com.aetherlab.eartraining` -> `com.eartraining`.
- Page de rendu : `python3 tools/design_pack_page.py` -> `/workspace/dl/pub/eartraining-design-system/`
  (servie par `tools/serve.py`, port 12000). `--check` pour l'audit seul.
  La page est en anglais et rend les palettes AetherLab sombre + papier.
- Audit 2026-12-09 : 0 référence `EarTheme.*` non résolue, accolades équilibrées,
  `textMuted` = **5.58:1** (sombre) / **4.94:1** (papier), `onAccent` papier
  5.21–6.26:1. Restent WARN : cible 36 dp du `RepresentationSwitcher`, polices
  placeholders, mapping M3 partiel, mouvement réduit système, sémantique d'onglet,
  haptique `TextHandleMove`.
- Piège contraste : `textMuted #8893A7` passe AA sur `bgCanvas`/`surface1`/
  `surface2` (4.51:1 sur `#232C3E`) mais **pas sur `surface3 #2B3548` (3.97:1)**.
  Sur `surface3`, utiliser `textSecondary`.
- Décision de plan : §40.3 (plus récent) dit **une seule mascotte en v1** ; §26
  décrivait trois coachs. Le pack suit §40.3.
- Le pack n'est pas encore compilé en Android : pas de module `app` ni de Gradle.
  La « compilation » faite est statique (tokens, accolades, références).

## Préférences utilisateur
- **Textes de réflexion visibles, mode Cool (2026-12-09)** : 1-2 phrases en
  français avant chaque appel d'outil, ton dynamique et complice, un seul emoji
  d'expression (🔍 inspecter, 🧩 corriger, 🎨 design, ⚙️ outil/build, ✅ preuve,
  ⚠️ risque, 📝 doc/commit, 🚀 livraison). Jamais d'emoji dans le code, les
  chemins, les commandes ou les commits. Règle écrite dans `AGENTS.md`.
- **Fuseau horaire : Madagascar (UTC+3, Indian/Antananarivo).** Le sandbox est en UTC.
- **Captures** : WebP très léger, 1x, recadrage utile, qualité ~52 ; jamais un PNG brut.
- **Goût visuel** : rejette le « matériel dur » (bord 1 px coloré, valeurs dans des
  boîtes, séparateurs pleine largeur). Veut du verre, une seule source de lumière,
  un seul signal d'état par élément.
- **Méthode** : demande le **jugement** (critique) plus que l'empilement d'effets ;
  une fois validé, on passe à la suite.
- **Data** : forfait mobile payé — déployer le contexte lourd à la demande.

## Environnement de build (sandbox effacé à chaque session)
- JDK 21 Temurin : `/workspace/jdk/jdk-21.0.13.1+2` (pas de `sudo`, pas d'apt).
- SDK : `/workspace/android-sdk` (platforms;android-36 et 36.1,
  build-tools;36.0.0 et 36.1.0). `local.properties` = `sdk.dir=/workspace/android-sdk`.
- Stack app : AGP 9.1.1, Kotlin 2.2.10 (intégré à AGP 9), Gradle 9.3.1,
  Compose BOM 2024.09.00, minSdk 26 / targetSdk 36.
- Toujours `--init-script tools/gradle-mirror.gradle` (mavenCentral renvoie 429).
- `testDebugUnitTest --tests "…CaptureTest" -Proborazzi.test.record=true` écrit
  les PNG ; sans `--tests` ou sans record, aucun fichier. Pas d'émulateur :
  Robolectric + Roborazzi.
- Une seule build Gradle à la fois ; vérifier `pgrep -f gradle`.

## App Android — coquille de base (2026-12-09)
- Module `app/`, package `com.eartraining`. `MainActivity` ->
  `EarTrainingTheme` -> `EmptyThemeScreen` : un `Box` plein écran `bgCanvas`,
  **aucun élément**.
- `./gradlew :app:assembleDebug --init-script tools/gradle-mirror.gradle` ->
  BUILD SUCCESSFUL (35 tâches, ~1 min à chaud).
- Capture `EmptyThemeCaptureTest` -> `app/build/screenshots/empty_theme.png` :
  1233×2673 px, **une seule couleur** `#141B27`.
- Piège : `captureToImage()` échoue sur un `Box` Compose vide en Robolectric
  (`ComposeTimeoutException` dans `forceRedraw`). Utiliser directement
  `onRoot().captureRoboImage(...)`.

## Navigation EarTraining (2026-12-09)
- **Barre haute rejetée.** `AGENTS/DesignKit.md` §12 : navigation principale en bas,
  `Tab row` haut réservé aux sous-sections. Ne pas réintroduire `AetherTabRow`.
- Direction A retenue et implémentée : `AetherBottomBar` (dock flottant) + capsule
  active **remplie** `accentBlue`, 108 dp, spring 0.88/320, label 11 sp, inactifs
  icône seule. `SettingsButton` en haut à gauche.
- Captures `BottomBarCaptureTest` : `bottom_home.png`, `bottom_training.png`,
  `bottom_360.png`, `bottom_360_assessments.png`.
- Étude publique `/workspace/dl/pub/eartraining-tabs-research/` : A/B/C, A = filled
  capsule ; anti-slop PASS 0.
- `AGENTS.md` mis à jour.
- Conversation partagée : `GET https://app.all-hands.dev/api/shared-conversations?ids=<id>`
  et `GET /api/shared-events/search?conversation_id=<id>&limit=100` avec
  `$OPENHANDS_API_KEY` ; paginer via `next_page_id`.

## Pièges coûteux
- Le shell du sandbox mange les guillemets **doubles** : utiliser des guillemets
  **simples** et vérifier l'effet sur disque, pas le code de sortie.
- « Compile + pousse » ne prouve pas qu'une UI a bougé : vérifier par capture + OCR
  (`tools/shots_manifest.py`) ou mesure de diff (`tools/verify_shots.py`).
- Un code de sortie de pipeline est celui du dernier maillon (`cmd | grep` sort en 1).
- `design_evidence` : un `inspect` est invalidé dès que le fichier change. Éditer,
  puis enregistrer les `inspect`, puis `decision`, puis `verify`.
- Un test Robolectric peut attribuer une exception au test suivant : lancer par
  petits lots, jamais toute la suite d'un coup.

## Noyau vertical audio + Training (2026-12-09)
- `domain/` : `Interval` (M3/m3/P5/P8), `IntervalExercise` (root MIDI, direction,
  timbre), `TrainingState` immuable (5 questions, 4 options, feedback, résultat,
  liste `answers`). `IntervalExerciseFactory.session(seed)` garantit les 4
  intervalles sur 5 questions.
- `audio/ToneSynth` : mono 44,1 kHz, 12 ms attaque / 90 ms release, timbres
  `Pure` (sinus) et `Warm` (0,74/0,20/0,06), normalisation 0,92, fade 6 ms.
  `ToneSequence` : mélodique 620 ms + 140 ms gap ; harmonique 900 ms.
  `WavWriter` little-endian PCM16.
- `AndroidAudioEngine` : `AudioTrack` `MODE_STATIC`, coroutine `delay(duration)` ;
  `AudioEngine` injectable. `AudioTrackPlayer` ne crée la piste qu'au `play()`.
- `HomeScreen` : une seule console de séance + waveform réelle + dernier score,
  pas de grille de cartes. `TrainingScreen` : auto-play, replay, 4 choix,
  feedback, résultat 5 points. `AppShell` garde `TrainingState` pour survivre
  aux changements d'onglet ; `Home` met à jour `lastSession`.
- Tests : `ToneSynthTest` rend 24 WAV (4 intervalles × 3 directions × 2 timbres)
  dans `app/build/test-audio`, `report.csv` 48 mesures ; `audio_sim.py` indépendant
  trouve 0,000 cent d'erreur max. `AudioEngineTest` vérifie le vrai rendu + fin.
  `TrainingStateTest` ; `HomeTrainingCaptureTest` parcourt Home → 5 réponses →
  résultat → Home.
- Captures : `home_v0.png`, `training_question.png`, `training_feedback.png`,
  `training_result.png`, `home_after_session.png`. Page filtrée :
  `https://work-1-ehlmdovzjtndpjcp.prod-runtime.all-hands.dev/shots/eartraining-training-v0/`.
- Commit : `6ad4482`.

## Game UI Duolingo-like (2026-12-09)
- Home = carte de jeu : `GameHud` (streak/XP/hearts/level), héros mascotte +
  `DailyGoalRing`, `LessonPath` (5 nœuds winding, completed/current/locked,
  `START` à droite du nœud courant), `CircleOfFifths` 228 dp + `PianoKeyboard`.
- Training = leçon musicale : HUD cœurs + `ProgressSegments`, listening well 140 dp,
  cercle compact 164 dp (mineures masquées), piano 2 octaves labels root/target
  seulement, 4 cartes A–D 62 dp, feedback mascotte, bouton Next visible.
- `CircleOfFifths` helpers purs : `circleIndexForPitchClass`, `circleKeyName`,
  `circleRelativeMinor`, `circleSignature` (singulier « 1 sharp/1 flat »).
- `PianoKeyboard` : Canvas + `nativeCanvas` pour les labels ; `showLabels=false`
  en training pour éviter la bouillie ; root `accentBlue`, target `accentSage`.
- `GameProgress.afterSession(5,5)` : +65 XP, daily 95, streak +1, leçons +1.
- Duolingo 6.108.3 : `layout_new_path.xml`, `view_path_level_oval.xml`,
  `fragment_music_key_play/staff_play/...`, palette `Green4 #58CC02`,
  `Purple4 #CE82FF`, `Pink4 #FF86D0`, `Orange4 #FF9600`, `Blue3 #84D8FF`.
  Preuves : `docs/research/GAME_UI_RESEARCH.md`, `docs/research/duolingo/`.
- Captures : `home_v0.png`, `home_tools.png`, `home_piano.png`,
  `training_question.png`, `training_feedback.png`, `training_result.png`,
  `home_after_session.png`. `recordRoborazziDebug` obligatoire (test seul n'écrit pas).

## Creative UI v2 (2026-12-09)
- Archive `EarTraining_Creative_UI_v2.zip` (5 fichiers) integree :
  `Color.kt`, `AetherMascot.kt`, `LiquidBubbleBottomBar.kt`, `HomeScreen.kt`,
  `TrainingScreen.kt`.
- Palette v2 : canvas `#0D0F14`, surfaces `#151821/#1C202B/#252A38`, teal
  `#38B2A5`, amber `#E59A3C`, sage `#6FCF97`, danger `#E06C53`. Ajouter les
  champs teal/mascotte a `EarColorPalette` en gardant `AetherPaperLightPalette`,
  sinon `Theme.kt` ne compile plus.
- `LiquidBubbleBottomBar` : dock 64 dp, encoche liquide, bulle 46 dp, ressort
  0.68/0.88. Contrat tests conserve : `bottom_bar`, `tab_capsule`, `tab_<Tab>`.
  Utiliser `selectable` (pas `clickable`) pour `assertIsSelected`.
- Label actif : 9 sp + `maxLines=1`, sinon « Assessments » passe sur 2 lignes a
  360 dp. Label place en bas de barre (`align(BottomCenter)`, padding 2 dp).
- Home v2 : hero `Continue`, `Tap Aether`, onglets `Journey/Harmony Map/Keys`
  (`home_tab_<TAB>`), path + cercle + piano. Training v2 : `Feel the distance.`,
  cartes sans A-D, revelation cercle/piano apres reponse.
- `AetherMascot` 5 formes : BlobAura, SoulFluid, CatCurious, Rocker, SleepyNeon.
  Rocker a besoin d'un rim stroke sinon silhouette obsidienne invisible sur fond.

## Quatre onglets et sessions (2026-12-09)
- `AppTab` = Home, Practice, Progress, Profile. Training n'est plus un onglet :
  `trainingOpen` dans `AppShell` rend `TrainingScreen` plein écran, sans barre
  haute/basse ; `onBackHome` revient a Home (lecon) ou Practice (libre).
- `SessionMode.Lesson` avance `completedLessons` ; `SessionMode.Practice` non.
  `GameProgress.afterSession(correct,total,advanceLesson)` porte cette difference.
  `SessionRecord` (mode, titre, answers, date) alimente Progress.
- Home : `JourneyMap` 2.5D (`graphicsLayer rotationX=12`, `cameraDistance`,
  Canvas grille/chemin/noeuds), hauteur 390 dp pour que le CTA tienne a 360x800.
  Le chemin vert s'arrete au dernier noeud complete (`completedCount - 1`).
- Les bottom sheets Home/Practice sont dessines dans le contenu. Pour qu'ils
  soient modaux, `HomeScreen`/`PracticeScreen` remontent `onSheetVisibilityChange`
  a `AppShell`, qui masque top bar + bottom bar. Sinon la nav reste cliquable.
- Practice : `practice_config` (5/10, direction, timbre) ; Explore = cercle/piano.
  Progress : Overview/Skills/History, `Ear Profile` par intervalle, etats vides.
  Profile : objectif, test tone, notation, accessibilite, reset confirme.
- `design_evidence.py init --scope screen` exige 8 skills, 1 ux, 1 model,
  6 agents (`analysis_fallback` accepte), 1 verify avec capture. Lancer le lookup
  APRES les edits, puis inspect/decision/verify, puis `check`.
- Captures livrees : `app/src/test/screenshots/` + page filtree
  `/shots/eartraining-four-tabs/` (21 captures, 1.4 Mo).




## Progression page — chapitres Duolingo + chat (2026-12-12)
- Home n'est plus une carte isolee : c'est une **page LazyColumn** avec des
  chapitres. `journeyChapters` = Interval World, Chord Garden, Scale Forest ;
  `journeyLevels` est le flatten des trois.
- Chaque chapitre : bandeau 60 dp (section + titre + `n/5` + **tete de chat**
  dans un inset), puis 5 cercles 50/56 dp. Aucun chemin continu.
- `JourneyChapterSection` est l'item de chapitre ; le current porte un anneau
  violet 4.5 dp et une bulle `START` a droite ou a gauche selon le zigzag.
- Suppression de la mascotte et du bloc hero. Header = `PROGRESS`, titre du
  niveau courant, streak/XP, DailyGoalRing. `last_session` reste un texte fin
  sous le header (test existant).
- `HomeTrainingCaptureTest.homeScrollsThroughChapters` verifie le scroll et
  produit `home_chapter_2.png` / `home_chapter_3.png`.
- Pour le chat : la marque de chapitre remplace le livre de l'oiseau ; pas de
  personnage, pas de mascotte.

## Toggle bottom bar smoked glass (2026-12-15)
- `LiquidBubbleBottomBar` supprimé ; remplacé par `ToggleBottomBar` fourni par
  l'utilisateur. Quatre segments égaux, piste 64 dp, rayon 24, inset 5.
- Thumb « smoked lens » `surface3 -> surface2`, icône sélectionnée `accentBlue`,
  label `textPrimary` 8.5 sp ; ressort 0.78/420, `reducedMotion` -> snap.
- Contrat tests conservé : `bottom_bar`, `tab_<Tab>`, `assertIsSelected` ;
  nouveau `tab_indicator`. Labels toujours visibles, y compris à 360 dp.
- Captures : `bottom_home.png`, `bottom_practice.png`, `bottom_360.png`.

## Icon-only tabs + Circle of Fifths (2026-12-15)
- Onglets : `ToggleBottomBar` n'affiche plus de texte. `label` ne sert qu'a
  `contentDescription` ; icone 22 dp centree, thumb smoked glass inchange.
  `BottomBarCaptureTest` verifie `onNodeWithContentDescription("Home")`.
- Circle : `ui/circle/CircleOfFifthsScreen.kt` (design seul, non branche dans
  `AppShell`). Roue 12 quartes, C en haut ; anneau majeur sature 0.295-0.415,
  mineur 0.195-0.285, centre 0.17 ; signatures a 0.450, labels aux centres.
- Couleurs : 12 teintes `wheelColors` dans l'ordre du cercle. Halo + arc blanc
  sur la quarte selectionnee. Cartes voisins (IV/I/V), regle et carte tonalite.
- Captures : `circle_of_fifths.png`, `circle_of_fifths_360.png` ; page
  `/shots/circle-of-fifths/`. `tools/shots_page.py` a une section `circle_`.

## ExerciseCircle + bascule piano (2026-12-15)
- `ExerciseCircle` (`ui/components/ExerciseCircle.kt`) est le cercle des exercices :
  tonique **en haut**, segment racine teal, cible ambre, tout le reste `surface2`
  gris. Labels **Nashville** par defaut (`I`, `V`, `bIII`...), option `Letters`.
- `TrainingScreen` : carte `training_music_map` avec `Crossfade` cercle/piano,
  icone unique `music_view_toggle` (piano quand cercle, cercle quand piano) et
  chip `circle_notation_toggle` (`I` / `A`). Cercle 200 dp.
- `PracticeScreen` Harmony Map reutilise `ExerciseCircle` en mode Letters, 190 dp.
- Captures : `training_feedback.png` (Nashville), `training_feedback_letters.png`,
  `training_feedback_piano.png`, `practice_harmony.png`. Page
  `/shots/circle-exercises/`.
- Capture obsolete supprimee : `app/src/test/screenshots/empty_theme.png`
  (le test EmptyTheme ecrit dans `build/screenshots/`).

## Parcours type Duolingo (2026-12-15)
- `JourneyChapterSection` : carte unite 88 dp avec tranche sombre 6 dp, titre 20 sp.
  Chemin pointille continu (`PathEffect.dashPathEffect`) calcule dans un Canvas.
- Noeuds : 84 dp (94 dp courant), face 72/80 dp, tranche 7/9 dp, ombre 14/24 dp.
  Offsets `0, .28, .12, -.24, 0` pour un zigzag large ; START 84x36 a droite.
- Tags conserves : `journey_progress`, `level_<i>`, `start_session`.
- Captures `home_v0`, `home_chapter_2`, `bottom_360` mises a jour ; 30 tests OK.

## Palette AetherLab + 3-5 exercices par cercle (2026-12-15)
- Palette revenue aux tokens AetherLab : `#141B27`/`#0F141D`, bleu `#8FB2E8`,
  sauge `#86A394`, ambre `#D8A24A`, rose `#C2587A`. `accentTeal` porte la rose
  (pas de teal/purple), `accentBlue` le bleu doux.
- Chapitres : rose, bleu, ambre. Le texte des cartes bascule en encre sombre
  selon la luminance (`readableOn`), sinon blanc.
- `JourneyLevel.exerciseCount` = 3-5 ; `openLesson` et `TrainingState` utilisent
  ce total ; le sheet affiche « N exercises » et le training « 1/N ».
- Tests : `JourneyLevelTest` verifie 3/4/5 et `HomeTrainingCaptureTest` verifie
  « 5 exercises » dans le sheet. 32 tests, 0 echec.

## NewKeys + Game HUD (2026-12-16)
- **NewKeys intégré** : triggers sur les 144 skills, `session_start.sh` (env +
  plugins + pre-commit + `numpy`/`Pillow` si absents), `agents_restore.sh`,
  `context_bench`, `real_bench`, `reflection_gate`, `design_evidence`,
  `env_restore`. Deux skills ajoutés : `claude-code-porting`,
  `deep-reflection-protocol`.
- **GameKit** (`ui/components/GameKit.kt`) : `LevelOrb`, `StatPill`, `IconChip`,
  `IntervalGlyph`, `EarRadar`, `AccuracyRing`, `StarRow`, `StarBurst`,
  `PressTile`, `ComboRail`, `cardSurface`.
- **Règle visuelle** : icône = sens, nombre = état ; une seule source de lumière
  (halo bleu en haut + sheen `cardSurface`), pas de bordure 1 px.
- **Moins de texte** : Practice dit `Pick a run.` puis `MODES` / `SKILLS` /
  `MORE` ; plus de `WORKOUT` ni `CONFIGURE SESSION`. Training : `Feel the
  distance`, chips d'icônes, rail de combo, feedback court.
- **Piège pre-commit** : après une édition visuelle, relancer
  `design_lookup.py`, ajouter un événement `lookup` frais, puis re-enregistrer
  les `verify` (hash des captures) et les `inspect` (hash des sources). Le
  `reflection_gate` hashe aussi chaque fichier de code.
- Commits : `bd5dcf9`, `4367b9c`, `2a69780`, `8c508fb` (4 commits d'avance sur
  `origin/main`, non poussés).
- Captures : page `https://work-1-odqcjpkfljdepxmq.prod-runtime.all-hands.dev/shots/`
  (serveur `python3 -m http.server 12000 --directory /workspace/dl/pub`).

## Process gates (2026-12-16)
- Ne jamais coder avant `session_start.sh` + `skill_hint.sh` + `skill_apply` +
  `reflection_gate init` + `design_evidence init`. Le pré-commit les vérifie.
- Texte visible de 1-2 phrases + un emoji avant chaque appel d'outil.
- `design_evidence` scope `screen` = 8 skills, lookup, inspect, décision, UX,
  modèle, 6 rôles (fallback accepté), verify avec capture.
- Hook réel : `.git/hooks/pre-commit` -> `tools/skill_gate.py --commit`.

## Relief pass (2026-12-17)
- **Leçon** : « calmer les dégradés » ne veut pas dire « tout aplatir ». Le
  premier passage a supprimé les lèvres/ombres et le user a rejeté le résultat.
  La bonne direction : face plate, **lèvre plus sombre + ombre douce + un seul
  reflet**, jamais de dégradé surface→surface.
- `ChunkyButton` : lèvre 3 dp, course 2 dp, ombre 6 dp. `PressTile` : lèvre 3 dp,
  ombre 8 dp. `JourneyNode` : lèvre 5-7 dp, ombre 9-14 dp. Bannière : lèvre
  4 dp. `START` : lèvre 4 dp. Réponses : lèvre 3 dp.
- Le clavier 3D reste **hors carte** dans Practice et Training. Le graphique
  LAST 7 utilise 7 pistes de 44 dp. Le cercle de feedback fait 152 dp pour que
  `Next` tienne à l'écran.
- `PianoKeyboardTest` exige `-Proborazzi.test.record=true` : sans record, le
  draw n'est pas forcé, `hitPolys` reste vide et les clics renvoient -1.
- Unslop après restauration : home 55, practice 65, training 65, progress 80,
  profile 65. Commit `481318e`.
- Page filtrée : `https://work-1-odqcjpkfljdepxmq.prod-runtime.all-hands.dev/shots/eartraining-relief-v2/`

## Intégration NewKeys (2026-12-17)
- Hooks/skills/plugins installés au démarrage : `session_start.sh` ->
  `tools/env_restore.sh` + `tools/agents_restore.sh` + deps numpy/Pillow.
  `--check` rend 144/144 skills, plugins ear-learning/ear-ops/ear-toolkit,
  pre-commit `skill_gate`.
- `PianoKeyboardTest` Robolectric : sans mode record, le Canvas n'est pas
  dessiné et `hitPolys` reste vide. Forcer `roborazzi.test.record=true`
  avant chaque test, puis cliquer la géométrie rendue.
- Écran question : `BoxWithConstraints` + `heightIn(min = viewport)` +
  `Arrangement.SpaceBetween` dans le scroll ancre les réponses en bas sans
  casser `performScrollTo`.
- Practice : chips d'icônes teintés par mode (amber/blue/violet/danger) ;
  Explore blue/violet. Plus de couleurs sans ajouter de texte.
