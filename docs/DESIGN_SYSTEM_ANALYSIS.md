# Analyse — Design System Pack EarTraining

Date : 2026-12-09
Sources : `ARCHITECTURE_PLAN.md` (§21, §25, §26, §28.9, §33, §40),
`design/DESIGN_SYSTEM.md`, `design/ear_training_design_system/` (9 fichiers
Kotlin, 754 lignes), `AetherLab` (`app/src/main/java/com/soundstage/mixer/ui/theme/AppColors.kt`,
`StudioPalette.kt`).

## 1. Ce que le pack apporte

Le pack n'est pas une maquette d'écran : c'est un **socle de tokens et de
composants** Compose qui traduit le thème **AetherLab — Slate & Soft Blue** en
valeurs utilisables :

- deux palettes complètes (AetherLab sombre par défaut, Aether Paper pour la
  lecture) avec surfaces tonales, accents sémantiques et états de mascotte ;
- une hiérarchie typographique à deux familles (Plus Jakarta Sans, JetBrains
  Mono), avec un style `monoMetric` en chiffres tabulaires pour les intervalles,
  degrés, BPM, Hz et latences ;
- une grille 4/8 dp, une cible tactile 48 dp et la formule de rayon imbriqué ;
- des durées et courbes de mouvement (0 ms audio, 80 ms tactile, 140 ms
  micro-interaction, ressort organique) ;
- quatre composants : `EarSurface`, `EarTactileButton`, `BubbleBottomBar`,
  `RepresentationSwitcher`.

C'est cohérent avec le plan : navigation portrait (§40.1), transitions bulles
(§40.2), représentations musicales interchangeables (§21), feedback non intrusif
(§28.9) et mascotte chromatique unique en v1 (§40.3).

## 2. Tension à trancher : trois coachs ou une mascotte

Le plan contient deux directions successives :

- §26 décrit **trois personnages** (musicien, exploratrice, esprit musical) ;
- §40.3, plus récent, décide que **la première version utilise une seule
  mascotte**, sans duo de coachs humains.

Le pack suit §40.3 : il prévoit cinq états chromatiques pour une seule créature.
Décision recommandée : **v1 = une mascotte**, et garder les deux coachs humains
comme extension narrative post-MVP. Cela évite de produire trois feuilles de
modèle et trois bibliothèques d'animations avant d'avoir validé la boucle
d'apprentissage.

## 3. Audit du pack

| Contrôle | État | Constat |
|---|---|---|
| Aucun `#000000` / `#FFFFFF` pur | PASS | Aucun token concerné (les `onAccent` clairs sont `#F7FAFF`) |
| Contraste texte AA | PASS | `textMuted` = **5.58:1** (sombre), **4.94:1** (papier) |
| Contraste `onAccent` (papier) | PASS | 5.21–6.26:1 |
| Palette AetherLab | PASS | `#141B27`, `#232C3E`, `#8FB2E8`, `#D8A24A`, `#C2587A`, `#86A394` |
| Langue de l'interface | PASS | Tous les libellés, onglets et boutons du pack sont en anglais |
| Cible tactile 48 dp | WARN | `RepresentationSwitcher` : `minHeight = 36.dp` |
| Grille 4/8 dp | PASS | 4, 8, 12, 16, 24, 32, 48 |
| Rayons imbriqués | PASS | `nestedCornerRadius()` ; `EarSurface` utilise 18.dp (grande carte AetherLab) |
| Deux familles max | WARN | `FontFamily.SansSerif` / `Monospace` sont des placeholders |
| Échelle Material 3 complète | WARN | `toMaterialTypography()` ne mappe que 7 styles ; les autres retombent sur Roboto |
| Mouvement réduit | WARN | `LocalReducedMotion` existe, mais `Theme` ne lit pas l'échelle système |
| Sémantique des onglets | WARN | `Role.Tab` / `Role.RadioButton` sans état `selected` |
| Haptique | WARN | `TextHandleMove` n'est pas le retour attendu d'un bouton musical |
| Audio non bloquant | PASS | Aucune animation de navigation ne touche au moteur audio |
| Mascotte non-indice | PASS | Couleurs décoratives, jamais liées à la réponse |

### Corrections restantes avant intégration

1. **Polices** : embarquer Plus Jakarta Sans et JetBrains Mono, puis remplacer
   les `FontFamily` par des `Font(R.font.…)`.
2. **Material 3** : compléter `toMaterialTypography()` ou assumer que les styles
   non mappés utilisent Roboto — ce qui casse la règle « deux familles max ».
3. **Cible tactile** : passer `RepresentationSwitcher` à 48 dp, ou documenter
   pourquoi ce contrôle est une exception.
4. **Sémantique** : ajouter `Modifier.selectable(selected = …, role = Role.Tab)`
   et `Role.RadioButton` avec état sélectionné pour TalkBack.
5. **Haptique** : utiliser `LongPress` ou `Confirm` pour un bouton d'action
   musicale.
6. **Mouvement réduit** : lire `Settings.Global.ANIMATOR_DURATION_SCALE` ou
   exposer un réglage explicite.
7. **`EarSurface`** : le rayon 18.dp est la valeur AetherLab ; le déplacer dans
   `EarShapes` pour supprimer le dernier rayon en dur.

## 4. Ce que « compiler le pack » signifie ici

Le dépôt n'a pas encore de module Android (`app/`, `gradlew`, JDK). Une
compilation Compose réelle n'est donc pas possible à ce stade. La compilation
faite est une **compilation statique de tokens** :

- 9 fichiers Kotlin, 754 lignes ;
- 0 référence `EarTheme.*` non résolue ;
- accolades équilibrées sur les 9 fichiers ;
- packages cohérents (`com.eartraining`) ;
- page de rendu générée depuis les valeurs réelles, pas recopiées.

La page est servie à l'adresse :
`https://work-1-ehlmdovzjtndpjcp.prod-runtime.all-hands.dev/eartraining-design-system/`

## 5. Ordre d'intégration recommandé

**P0 — avant le premier écran**
- corriger les contrastes et les polices ;
- créer le module `app` et importer `ui/theme` + `ui/components` ;
- brancher `EarTrainingTheme` et vérifier le rendu sombre/papier sur un écran vide.

**P1 — premier écran réel (Training)**
- utiliser `EarSurface` pour la zone de question et la zone de réponse ;
- `EarTactileButton` pour l'action principale unique ;
- `RepresentationSwitcher` pour les modes Note circle / Keyboard / Names / Staff /
  Degrees / Intervals ;
- `BubbleBottomBar` pour la navigation, sans couper l'audio.

**P2 — après validation pédagogique**
- mascotte : états Calm/Listening/Curious/Celebrate/Hesitate, jamais d'indice ;
- animations de transition bulle ;
- thème papier pour la bibliothèque/lecture, sombre par défaut pour l'écoute.

## 6. Risques

- **Palette papier sous-calibrée** : les accents papier sont assombris pour AA ;
  ne pas les remplacer par les accents sombres sans re-mesurer.
- **Typographie non embarquée** : le pack paraîtra générique tant que les polices
  ne sont pas livrées avec l'app.
- **Trois coachs prématurés** : produire les trois personnages avant le MVP
  disperserait l'effort ; la mascotte unique est la bonne unité de validation.
- **Composants sans écran** : le pack ne prouve pas la lisibilité en situation
  réelle (portrait, une main, audio en cours). Il faudra une capture du premier
  écran Training.
