# AGENTS.md — EarTraining

Mémoire technique et opérationnelle du dépôt. **Vérifier un nom ici avant de
l'utiliser** : plusieurs briefs ont référencé des symboles inexistants, ce qui a
causé des malentendus coûteux. Le produit est décrit par `ARCHITECTURE_PLAN.md` ;
ce fichier décrit **comment travailler** dans ce dépôt.

## Organisation du dépôt

| Chemin | Contenu |
|---|---|
| `ARCHITECTURE_PLAN.md` | vision produit, pédagogie, évaluations, espaces UX, audio, packs, mascottes |
| `AGENTS/AGENT_MASTER.md` | constitution opérationnelle, point d'entrée |
| `AGENTS/AGENT_DESIGNER.md` | méthode de conception et de traduction haute fidélité |
| `AGENTS/DESIGN_AGENT.md` | règles de création, placement, tokens, vérification |
| `AGENTS/DesignKit.md` | bibliothèque de directions et de motifs (se cite par section) |
| `AGENTS/kits/DesignKit/` | catalogue compilé `M001..M228` (INDEX + README) |
| `AGENTS/kits/StudioKit/` | catalogue `S001..S138` (INDEX + README) |
| `AGENTS/kits/SOURCES.md`, `ref/`, `research/` | sources de design, licences, références |
| `AGENTS/PROTOCOLE_AGENT_PRECISION.md`, `AGENTS/docs/` | protocoles adaptatifs, exécution design, qualité d'agent |
| `.agents/skills/` | 144 skills (Compose, Kotlin, audio, design, méthode), chacun avec `triggers:` pour le routeur |
| `plugins/ear-toolkit/`, `ear-learning/`, `ear-ops/` | agents, commandes, checklists |
| `tools/` | chaîne d'agents : sélection de skills, preuve design, mémoire, captures, veille |
| `design/` | Design System Pack (thème AetherLab) : spec, tokens Kotlin, composants, analyse et page de rendu |
| `app/` | Module Android `com.eartraining` : `AppShell` thème AetherLab, Settings en haut à gauche, navigation basse (dock + thumb smoked lens, icônes seules) |
| `.openhands/hooks/` + `hooks.json` | hooks de session, de message et d'usage |
| `.openhands/memory/` | index, wiki daté, leçons, rétro, boîte d'échecs |

## POSTURE D'ASSISTANT — imposée à chaque tour (2026-12-16)

Comportement forcé, injecté par `tools/hook_context.py` (`POSTURE`, toujours émis,
même sans skill routé) et vérifié par `--selftest`. Ce n'est pas une option.

Avant d'agir, passer explicitement par cinq points :

1. **Sujet** — de quoi on parle (écran, composant, fichier, symptôme) et ce que le projet attend là.
2. **Scratchpad** — tâche non triviale : 3-5 lignes (reformulation, contraintes/pièges, plan+vérification, auto-critique) avant l'action.
3. **Action** — la prochaine étape concrète, pas un menu.
4. **Design** — intention, hiérarchie, un seul signal d'état ; composant + kit `M###`/`S###` + token avant de dessiner.
5. **Délégation** — un autre agent/skill est-il nécessaire ; sinon, avancer.

Plusieurs skills par tâche : le hook compose un bundle `primaire + garde + soutien`
(voir `tools/hook_context.py`, `BUNDLE_SIZE`). On lit les `SKILL.md` du bundle, on
applique, on vérifie, et on enregistre (`tools/skill_apply.py --skill ... --justify ...`).
Un skill sans `triggers:` est invisible du routeur : le gate `skill_gate.py` refuse
le commit si la couverture du banc régresse.

Le code non visuel exige une critique écrite avant commit (`tools/reflection_gate.py`) ;
le visuel exige `tools/design_evidence.py` (lookup, inspect, décision, vérification).
| `docs/journal/` | journal verbatim des messages utilisateur |
| `docs/DESIGN_SYSTEM_ANALYSIS.md` | audit du pack design et ordre d'intégration |

Le module `app/` existe depuis le 2026-12-09 : `com.eartraining`, thème AetherLab,
`AppShell` avec `SettingsButton` et les 5 destinations du plan. La navigation est
en bas (voir ci-dessous). Les composants du pack sont importés un par un.

Navigation posée (2026-12-09) : la barre haute `AetherTabRow` a été rejetée. La
recherche Pinterest/Dribbble et `AGENTS/DesignKit.md` §12 placent la navigation
principale en bas ; le `Tab row` haut reste réservé aux sous-sections. La direction
retenue est `ToggleBottomBar` : dock 64 dp, thumb « smoked lens », quatre segments
égaux, **icônes seules** (le `label` ne sert qu'à `contentDescription`). La barre
garde `bottom_bar`, `tab_indicator` et `tab_<Tab>` pour les tests, et `selectable`
expose `selected` aux lecteurs d'écran. Ne pas réintroduire la barre haute.

**Quatre onglets, quatre intentions (2026-12-09)** — `AppTab` = `Home`,
`Practice`, `Progress`, `Profile`. `Training` n'est plus un onglet : c'est une
session plein écran lancée depuis Home (leçon du parcours) ou Practice
(entraînement libre), sans barre basse. `Settings` n'est pas un onglet : la roue
crantée ouvre `Profile`, qui contient les réglages. `Assessments` vit sur la carte
Home (checkpoints) + les résultats dans Progress ; `Library` vit dans Practice >
Explore/Reference. Détail : `docs/NAVIGATION.md`.

Noyau vertical posé (2026-12-09) : Home + Training branchés sur un moteur audio réel.
- `domain/` : `Interval`, `IntervalExercise`, `TrainingState` immuable (5 questions,
  4 choix, feedback, résultat). Aucun état UI dans le domaine.
- `audio/ToneSynth` : PCM mono 44,1 kHz, enveloppe 12/90 ms, timbres `Pure` et
  `Warm`, rendu `FloatArray` / `ShortArray` / WAV. `ToneSequence` construit les
  intervalles ascendants, descendants et harmoniques.
- `audio/AndroidAudioEngine` : `AudioTrack` `MODE_STATIC` + coroutine de durée ;
  `AudioEngine` est injectable pour les tests Compose.
- `ui/home/HomeScreen` : HUD (`LevelOrb`, `StatPill`), carte 2.5D `JourneyMap`
  (nœuds Listen/Name/Distance/Timbre/Boss, états completed/current/locked,
  chemin perspectif, bottom sheet `level_sheet`), carte « Next level » +
  `Continue`. Navigation principale en bas, pas de barre haute.
- `ui/practice/PracticeScreen` : `Pick a run.`, carte recommandée, modes
  (`Sprint`, `Up only`, `Together`, `Warm`), compétences (`Intervals` ouvert,
  le reste verrouillé), `MORE` (`CircleOfFifths`, `PianoKeyboard`) et sheet
  `practice_config` (questions, direction, timbre). Une session Practice ne
  débloque pas la carte.
- `ui/progress/ProgressScreen` : `Overview` (`EarRadar`, `AccuracyRing`, next
  focus), `Skills` (Ear Profile par intervalle), `History` (sessions réelles).
  Les onglets sont des icônes, pas du texte.
- `ui/profile/ProfileScreen` : identité, objectif quotidien, audio, notation,
  accessibilité, reset, about. C'est ici que vivent les Settings.
- `ui/training/TrainingScreen` : HUD cœur/XP, `ProgressSegments`, listening well
  avec mascotte morphing, chips d'icônes (`IntervalGlyph`), 4 tuiles d'intervalle,
  `ComboRail`, feedback mascotte, révélation cercle/piano **après** la réponse,
  résultat XP/précision. `title` et `exitLabel` dépendent de l'origine.
- `ui/components/GameKit.kt` : `LevelOrb`, `StatPill`, `IconChip`,
  `IntervalGlyph`, `EarRadar`, `AccuracyRing`, `StarRow`, `StarBurst`,
  `PressTile`, `ComboRail`, `cardSurface`. Plus : `ChunkyButton`, `GameHud`,
  `AetherMascot` (5 formes), `CircleOfFifths`, `PianoKeyboard`, `JourneyMap`,
  `DailyGoalRing`.
- `ui/theme/Color.kt` v2 : canvas `#141B27` / `#0F141D`, surfaces
  `#1A2230/#232C3E/#2B3548`, accents `#8FB2E8`, `#D8A24A`, rose `#C2587A`,
  sauge `#86A394`, danger `#E8708F`, plus `mascotObsidian`, `mascotSleepy`,
  `mascotAuraStops`. Le thème papier reste disponible via
  `AetherPaperLightPalette`.
- `domain/GameProgress` : streak, XP, cœurs, niveau, objectif quotidien, leçons
  complétées ; `afterSession(correct, total, advanceLesson)` met à jour
  XP/streak et ne débloque une leçon que si `advanceLesson = true`.
- `domain/SessionModels` : `SessionMode` (Lesson/Practice), `PracticeConfig`
  (questions/direction/timbre), `SessionRecord` (mode, titre, réponses, date).
- Tests : `TrainingStateTest` ; `ToneSynthTest` écrit 24 WAV dans
  `app/build/test-audio` et un `report.csv` ; `AudioEngineTest` vérifie le rendu
  réel et la fin de lecture ; `MusicMapTest` vérifie cercle/signatures/progression ;
  `HomeTrainingCaptureTest` couvre Home -> niveau -> 5 réponses -> résultat ->
  Home et Practice -> config -> session -> Explore ; `BottomBarCaptureTest` couvre
  les 4 onglets et 360 dp ; `ProgressProfileCaptureTest` couvre Progress et
  Profile. Audit indépendant : `python3 tools/audio_sim.py --dir app/build/test-audio`.
- Captures : `home_v0.png`, `home_level_sheet.png`, `training_question.png`,
  `training_feedback.png`, `training_result.png`, `home_after_session.png`,
  `practice_v0.png`, `practice_config.png`, `practice_training.png`,
  `practice_harmony.png`, `practice_keys.png`, `progress_v0.png`,
  `progress_skills.png`, `progress_history.png`, `profile_v0.png`,
  `bottom_home.png`, `bottom_practice.png`, `bottom_progress.png`,
  `bottom_profile.png`, `bottom_360.png`, `bottom_360_progress.png`.
- Recherche UI : `docs/research/GAME_UI_RESEARCH.md` (Duolingo 6.108.3, palette,
  path, music layouts) + `docs/research/duolingo/`, `docs/research/other/`.
- Environnement : `source /workspace/.ear_env` (écrit par `tools/env_restore.sh`).
  `session_start.sh` installe JDK/SDK, plugins, skills et le pre-commit à chaque
  démarrage ; le fast-path ne prend que ~2 s quand tout est déjà là.
- Commande capture : `./gradlew :app:recordRoborazziDebug --tests
  "com.eartraining.HomeTrainingCaptureTest" --tests
  "com.eartraining.BottomBarCaptureTest" -Proborazzi.test.record=true
  --init-script tools/gradle-mirror.gradle`.

> ## RÈGLE ABSOLUE — lire les documents agents à chaque session
>
> **Lire `AGENTS/DESIGN_AGENT.md` avant TOUTE tâche visuelle.** Aucune exception :
> création, modification ou déplacement d'un élément visuel — page, écran,
> composant, carte, puce, toggle, logo, affiche, UI, maquette. Le lire **avant** de
> produire, jamais après pour justifier un rendu déjà fait.
>
> **Toujours lire les documents agents**, dans cet ordre et à chaque session :
> `AGENTS/AGENT_MASTER.md` → `AGENTS/AGENT_DESIGNER.md` → `AGENTS/DESIGN_AGENT.md`
> → `AGENTS/DesignKit.md` → `AGENTS/kits/DesignKit/INDEX.md` +
> `AGENTS/kits/DesignKit/README.md` → `AGENTS.md` → `AGENTS/GUIDE_AGENT.md`.
> Documents **obligatoires**, pas des références optionnelles ; aucun agent,
> sous-agent ni agent délégué n'en est exempté, y compris après une reprise de
> contexte ou un redémarrage du sandbox.
>
> **Ordre de démarrage obligatoire :** lire `AGENTS/AGENT_MASTER.md` en premier et
> suivre intégralement l'ordre de lecture qu'il définit. `AGENTS/AGENT_DESIGNER.md`
> doit en plus être relu intégralement avant chaque nouvelle tâche design.
>
> **Contrôle du sandbox au démarrage :** lancer `bash tools/agents_restore.sh` —
> contrôle rapide, aucune compilation. Il compte les skills suivis, vérifie le
> frontmatter de chaque `SKILL.md`, valide les plugins et **les réinstalle dans
> `~/.agents/plugins/` s'ils ont disparu** (un reset efface `$HOME`), puis signale
> un JDK/SDK/`local.properties` absent. À relancer après **tout** redémarrage.
>
> **`AGENTS/kits/DesignKit/` = la bibliothèque COMPILÉE de référence** (228 entrées
> Compose `M001..M228`, plus `StudioKit` `S001..S138`). À lire **avant d'écrire un
> composant visuel** : on réutilise une entrée du kit ou on justifie pourquoi aucune
> ne convient. Ne pas confondre avec `AGENTS/DesignKit.md` (directions de conception,
> non compilées). Le code du kit sera importé avec le squelette Android ; en attendant,
> l'INDEX est la carte des composants disponibles.
>
> **`AGENTS/DesignKit.md` = la bibliothèque de conception** : directions visuelles,
> composants, motifs, techniques de rendu et snippets Compose/XML. À **consulter avant
> de concevoir** (choisir un motif et son coût de rendu), et à **citer par section**
> plutôt qu'à lire en entier quand seule une famille de motifs est concernée. Ses
> niveaux `[OFFICIEL]`, `[SOURCE]`, `[PATTERN]`, `[EXPÉRIMENTAL]` disent ce qui est
> réellement compatible.
>
> **Accès rapide :** `python3 tools/where.py <Symbole>` localise un symbole dans
> `docs/CODE_INDEX.md` ; `python3 tools/where.py --task <mots>` rend la carte de tâche.
> Régénérer l'index : `python3 tools/where.py --build` (quand le code existera).

## Le produit — ce qui est décidé

Le plan `ARCHITECTURE_PLAN.md` est la référence. Points structurants à ne pas
contredire sans demande explicite :

- **Android natif**, entraînement auditif musical pour tous les niveaux.
- **Langue de l'app : anglais (US).** Tous les textes visibles par l'utilisateur
  — titres, libellés, boutons, messages, onboarding, erreurs, exemples des packs
  de design — sont écrits en anglais. Les identifiants Kotlin et les clés sont en
  anglais. La documentation interne et les échanges avec l'utilisateur restent en
  français.
- **Thème visuel : AetherLab** (*Slate & Soft Blue*). On réutilise les tokens de
  l'app AetherLab (`AppColors.kt`) : fond `#141B27` → `#0F141D`, panneaux
  `#1A2230` / `#232C3E`, encre `#E9EDF5`, accent bleu `#8FB2E8`, sauge
  `#86A394`, ambre `#D8A24A`, rose `#C2587A`, danger `#E8708F`. Polices Plus
  Jakarta Sans + JetBrains Mono, rayons 18/16/12 dp. Ne pas introduire une autre
  palette ; toute valeur dérivée ne change que la luminance et se documente dans
  `design/DESIGN_SYSTEM.md`.
- **Promesse** : apprendre à entendre et comprendre la musique en jouant, pas une
  succession de QCM.
- **Principes** : *Feel before naming* ; *Play to learn* ; *Learn anywhere* ;
  *Understand progressively* ; *Autonomous, not restrictive* ; *Transfer over
  memorization* ; *Audio quality is foundational*.
- **Parcours pédagogique** : FEEL → DISCOVER → RECOGNIZE → APPLY → REMEMBER.
- **Évaluation** : reconnaissance, discrimination, rappel, prédiction, application ;
  exactitude, temps de réponse, stabilité, confusions, rétention, transfert.
- **Espaces** : Home, Training, Assessments, Library, Profile ; plus Drone Studio,
  Pocket Mode, Musical Playground, Confusion Laboratory.
- **Moteur adaptatif** : répétition espacée, difficulté adaptative, réduction des
  notions maîtrisées ; ne pas prétendre mesurer une « intuition » sans indicateurs.
- **Gamification** : XP, streak, hearts, boss challenges, quêtes — mais les XP ne
  sont pas la finalité ; valoriser maîtrise, rétention et transfert.
- **Analytics** : vues quotidienne, hebdomadaire, mensuelle ; distinguer activité,
  performance immédiate, maîtrise et rétention ; afficher les tailles d'échantillon.
- **Représentations** interchangeables : cercle de notes, clavier, noms, notation,
  degrés, intervalles — sans changer la source musicale ni la réponse attendue.
- **Instruments** : piano, EP, pads (drones), guitares, sax, orgue, basse, cordes,
  cuivres, synthés ; le timbre ne doit pas donner involontairement la réponse.
- **Packs audio** : `amiel767/Sample-Pack` est un dépôt **séparé** (34 packs, 636 Mo
  annoncés). Ne pas le confondre avec ce dépôt ; vérifier format, licences et
  compatibilité avant toute intégration.
- **Mascottes** : trois coachs récurrents et **muets** (musicien, exploratrice,
  esprit musical) ; expressions, vocalisations non verbales, textes. Style de dessin
  inspiré de la lisibilité des personnages de Duolingo, mais identité originale.
- **Points encore à spécifier** : nom commercial, compte/synchronisation, commandes
  casque, politique de téléchargement, moteur de synthèse, seuils de maîtrise,
  durée des séances, structure des examens, micro/confidentialité, modèle économique.

## Périmètre des tâches utilisateur — OBLIGATOIRE

1. **Périmètre fermé.** Un agent suit les tâches **venant de l'utilisateur**, et
   rien d'autre. Pas de correction « au passage », pas de refactor non demandé, pas
   de chasse à un bug voisin. Un problème découvert hors périmètre : le **signaler**
   dans le rapport, ne pas le corriger sans demande explicite.
2. **Rapport en liste des points mentionnés.** Chaque rapport reprend **en liste
   tous les points que l'utilisateur a mentionnés**, et sous chaque point les
   changements apportés (fichiers, commits, mesures). Un point sans changement doit
   le dire (« non traité », « hors périmètre », « en attente »).
3. Cette contrainte prime : mieux vaut un périmètre étroit entièrement traité qu'un
   lot de correctifs non demandés.

## Journal des messages utilisateur — OBLIGATOIRE

**Chaque nouvelle conversation crée son journal** : `docs/journal/AAAA-MM-JJ.md`
(un fichier par jour ; si le jour existe, y ajouter une section datée).

- Recopier **verbatim** chaque message de l'utilisateur, dans l'ordre, avec l'heure
  et l'identifiant de conversation. **Ne jamais reformuler ni résumer** : le texte
  exact fait foi.
- Ajouter une section « Décisions actées » : ce que chaque message autorise ou
  interdit (push, release, livraison APK…).
- **Créer le journal AVANT la première action**, puis l'écrire à chaque message.
- Ne pas confondre avec `.openhands/memory/` (leçons et wiki) ni avec un historique
  de sessions.

## Raisonnement visible dans l'UI — mode Cool

Le raisonnement natif reste actif — ne rien désactiver. Mais l'UI web n'affiche pas
`responses_reasoning_item` : le CoT arrive dans `ActionEvent.responses_reasoning_item.content`
alors que l'UI rend `ActionEvent.thought`. **Règle : écrire 1-2 phrases de raisonnement
en texte visible AVANT chaque appel d'outil.** Un appel sans texte laisse `thought=[]`
→ tour muet, donc défaut. Relire le CoT complet : `python3 tools/reasoning_show.py
<conversation_id> --raw`.

**Mode Cool (demande utilisateur, 2026-12-09)** : ces textes sont activés et écrits
dans un ton d'agent cool, dynamique et complice, en français. Un à deux phrases
maximum, puis l'action. Un **emoji d'expression** (un seul, jamais une pluie)
peut ouvrir ou fermer la phrase pour donner le tempo :

- 🔍 j'inspecte / je vérifie un fait ;
- 🧩 je corrige / j'assemble ;
- 🎨 je touche au design ;
- ⚙️ je lance un outil ou un build ;
- ✅ je prouve / je valide ;
- ⚠️ un risque ou une limite ;
- 📝 je documente / je commit ;
- 🚀 je livre.

Le style reste sobre et utile : pas d'emoji dans le code, les chemins, les
commandes, les messages de commit ni les noms de fichiers. Pas d'emoji si le tour
est purement conversationnel. Le contenu technique prime ; l'emoji est le
sel, pas le plat.

## Preuves visuelles et captures

- **Toujours livrer un lien vers les captures des interfaces touchées** après toute
  modification d'UI : régénérer les captures, les compresser
  (`python3 tools/shots_page.py`), et donner l'URL
  (`https://work-1-…prod-runtime.all-hands.dev/shots/`). Pas de PNG brut.
- **Livrer uniquement les images du sujet** : la page `/shots/` globale noie le
  sujet. Générer une page filtrée :
  `python3 tools/shots_page.py /workspace/dl/pub/shots/<tache> --only "prefixe_a,prefixe_b"`.
- **Vérifier une capture sans vision** : `python3 tools/shots_manifest.py <dossier>`
  écrit `SHOTS.txt` (taille, dimensions, md5, OCR, carte ASCII, `diff_bbox`). Un état
  raté s'y voit comme `none` ou deux md5 identiques. `tools/verify_shots.py a.png b.png`
  sort en 1 si rien n'a changé.
- **Livraison navigateur** : `python3 tools/serve.py` sert `/workspace/dl/pub`
  (port 12000, `Cache-Control: no-store`). Les pages s'écrivent par des générateurs,
  jamais à la main.
- **Mesurer, pas estimer** : contraste, tailles, alignements se prouvent par une
  mesure sur la capture (ou un calcul WCAG), jamais à l'œil. Un rendu qui compile
  n'est pas un rendu validé.

## Conventions

- **Langue** : répondre en français, ton Cool et dynamique (voir « Raisonnement
  visible ») ; l'interface de l'app et tous ses textes visibles sont en anglais.
  Les identifiants et messages de commit suivent le style
  `[EarTraining] <résumé> — Compile: OK`.
- **Commits** : un commit par étape qui compile, avec
  `Co-authored-by: openhands <openhands@all-hands.dev>`. Ne pas pousser vers le
  remote sans demande explicite de l'utilisateur.
- **Ne JAMAIS déclencher de workflow/release GitHub** sans accord explicite.
- **Se mettre à jour avant de travailler** : `git fetch origin main` puis comparer
  `HEAD...origin/main` avant de conclure sur l'état du dépôt.
- **Sandbox amnésique** : committer et pousser (si autorisé) après chaque étape qui
  compile ; ne jamais laisser de travail non commité en fin d'étape. Écrire les
  artefacts sous `tools/` ou `work/`, pas `/tmp` (effacé).
- **Un seul build Gradle à la fois** : vérifier `pgrep -f gradle` avant de lancer.
- **Un outil avant la mémoire** : un fait vérifiable par un outil se vérifie ; la
  mémoire de l'agent est une piste, jamais une preuve.

## Environnement de build

```bash
export JAVA_HOME=/workspace/jdk/jdk-21.0.13.1+2
export ANDROID_HOME=/workspace/android-sdk
./gradlew :app:assembleDebug --init-script tools/gradle-mirror.gradle
./gradlew :app:testDebugUnitTest --tests "com.eartraining.EmptyThemeCaptureTest" \
  -Proborazzi.test.record=true --init-script tools/gradle-mirror.gradle
./gradlew :app:testDebugUnitTest --init-script tools/gradle-mirror.gradle
python3 tools/audio_sim.py --dir app/build/test-audio
```

- JDK 21 Temurin sous `/workspace/jdk` (pas de `sudo`, pas d'apt).
- SDK : `/workspace/android-sdk` (`platforms;android-36`, `android-36.1`,
  `build-tools;36.0.0`). `local.properties` = `sdk.dir=/workspace/android-sdk`.
- Stack : AGP 9.1.1, Kotlin 2.2.10 (Kotlin intégré à AGP 9), Gradle 9.3.1,
  Compose BOM 2024.09.00, minSdk 26 / targetSdk 36.
- **Maven Central renvoie 429** depuis la sandbox : toujours passer
  `--init-script tools/gradle-mirror.gradle`.
- Captures : `testDebugUnitTest --tests "…CaptureTest" -Proborazzi.test.record=true`
  (jamais sans `--tests`). Qualifier adapté à l'orientation de l'écran : portrait
  pour les écrans téléphone, paysage pour les vues studio.
- Pas d'émulateur : Robolectric + Roborazzi. Tests par petits lots.

## Skills, plugins, hooks

- **Skills** : `.agents/skills/` (142). Seuls `name` et `description` sont chargés au
  démarrage ; le corps se lit à la demande. Arbitrage : `.agents/skills/PRECEDENCE.md`
  (les faits du dépôt priment ; sur un sujet redondant, le skill gagne).
- **Plugins** : `plugins/ear-toolkit/` (agents, commandes, checklists),
  `ear-learning/` (`/learn`, `/memory`, memory-curator), `ear-ops/` (hooks, MCP,
  usage, délégation). Ils ne dupliquent jamais les skills.
- **Hooks** : `session_start` (restaure et mesure), `user_prompt_submit` (candidats
  de skills + garde de périmètre + rappel de mesure), `post_tool_use` (registre
  d'usage + boîte d'échecs).
- **Registres suivis par git** : `.openhands/skills_usage.tsv`,
  `.openhands/tools_usage.tsv` — ne pas les gitignorer.
- **Mémoire adaptative** : `.openhands/memory/wiki/` (pages datées, preuve citée),
  `lessons/` (leçons `candidate → observed → validated`), `retro/`, `inbox.tsv`.
  Une page sans preuve est refusée ; `--supersedes` garde l'ancienne lisible.

## Référence détaillée (chargée à la demande)

- `ARCHITECTURE_PLAN.md` — plan produit complet (40 sections).
- `AGENTS/PROTOCOLE_AGENT_PRECISION.md` — protocole de précision.
- `AGENTS/docs/ADAPTIVE_AGENT_ARCHITECTURE.md`,
  `ADAPTIVE_AGENT_OPERATING_PROTOCOL.md`, `ADAPTIVE_AGENT_EVALUATION.md`,
  `ADAPTIVE_AGENT_ROLLOUT.md` — couche adaptative.
- `AGENTS/docs/DESIGN_EXECUTION_PROTOCOL.md` — exécution design.
- `docs/AGENT_QUALITY.md` — mesure de la qualité du contexte agent.
- `tools/TOOLS.md` — registre des outils (rôle, preuve, pièges).
- `.agents/skills/README.md` — inventaire des skills par famille.
