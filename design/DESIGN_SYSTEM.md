# EarTraining — Design System & Anti-Slop Specification

> **Source de vérité visuelle et technique** — Android natif (Kotlin + Jetpack Compose / Material 3 Expressive).
> **Thème de référence : AetherLab** — *Slate & Soft Blue*. On réutilise l'identité
> visuelle de l'app AetherLab (`AppColors.kt`, `StudioPalette`) : surfaces ardoise,
> bleu doux pour l'action, sauge pour la stabilité, ambre pour l'attention, rose
> pour la tension. Pas de dégradé SaaS, pas d'esthétique de quiz scolaire.
> **Langue de l'interface : anglais (US).** Tous les libellés, titres, boutons,
> messages et exemples visibles par l'utilisateur sont en anglais. Les échanges
> avec l'utilisateur et la documentation interne restent en français.

---

## 1. Principes Anti-AI-Slop

Ce système applique les règles issues des référentiels *AntiSlopUI*,
*anti-slop-design*, *ui-ux-kit*, *Impeccable* et *M3E-Skills* :

1. **Test d'identité (« Swap-the-Logo »)** : aucune palette générique, aucune
   police par défaut non intentionnelle, aucun empilement de cartes décoratives.
2. **Règle UX 1-to-3** : 1 action primaire dominante par écran ou section →
   maximum 3 actions secondaires.
3. **Profondeur par tonalité, pas par bordures** : séparation des surfaces par
   paliers de luminance (`bgCanvas` → `surface1` → `surface2` → `surface3`)
   plutôt que par des bordures grises partout.
4. **Extrêmes interdits** : zéro `#000000` pur et zéro `#FFFFFF` pur sur les
   surfaces principales. Contraste WCAG AA minimum **4.5:1** pour tout texte.
5. **Mathématique géométrique stricte** : grille `4.dp / 8.dp`, rayons imbriqués
   `R_inner = max(0.dp, R_outer - padding)`.
6. **Physique du mouvement (Emil Kowalski + M3E)** :
   - actions musicales répétées : **0 ms** pour le déclenchement audio, **80 ms**
     pour le retour tactile (`scale = 0.965f`) ;
   - micro-interactions UI : **140 ms**, ease-out nerveuse
     (`CubicBezierEasing(0.23f, 1f, 0.32f, 1f)`), jamais d'`ease-in` ;
   - transitions d'onglets « bulles » : ressorts physiques
     (`spring(dampingRatio = 0.78f, stiffness = 420f)`), respectant
     `LocalReducedMotion`.

---

## 2. Palette AetherLab & stratégie 60 / 30 / 10

### Mode sombre AetherLab (défaut)
| Rôle | Token | Hex | Usage |
|---|---|---|---|
| **60% Fond haut** | `bgCanvas` | `#141B27` | Fond principal (ardoise AetherLab) |
| **60% Fond bas** | `bgCanvasBottom` | `#0F141D` | Bas du dégradé de page |
| **30% Surfaces** | `surface1` / `surface2` / `surface3` | `#1A2230` / `#232C3E` / `#2B3548` | Panneaux, cartes, contrôles |
| **Puits** | `well` | `#0F141D` | Zones creuses, pistes, slots |
| **Filet** | `hairline` | `#2E3A4D` | Séparation discrète |
| **Texte principal** | `textPrimary` | `#E9EDF5` | Encre AetherLab (14.72:1) |
| **Texte secondaire** | `textSecondary` | `#9AA6B9` | Métadonnées (7.02:1) |
| **Texte discret** | `textMuted` | `#8893A7` | Aide, état désactivé (5.58:1) |
| **10% Primaire** | `accentBlue` | `#8FB2E8` | Action principale, focus, sélection |
| **Secondaire** | `accentSage` | `#86A394` | Tonique, drone, stabilité, réussite |
| **Attention** | `accentAmber` | `#D8A24A` | Curiosité, avertissement doux |
| **Tension / erreur** | `accentDanger` | `#E8708F` | Dissonance, erreur, hésitation |

### Mode Aether Paper (lecture / bibliothèque)
| Rôle | Token | Hex | Usage |
|---|---|---|---|
| **60% Fond** | `bgCanvas` | `#E9EDF5` | Papier AetherLab |
| **30% Surfaces** | `surface1` / `surface2` / `surface3` | `#DCE2EE` / `#F1F4F9` / `#CFD8E6` | Conteneurs et élévations |
| **Texte principal** | `textPrimary` | `#141B27` | Encre ardoise (14.72:1) |
| **Primaire** | `accentBlue` | `#3A6AAE` | Action (4.65:1 sur papier) |
| **Secondaire** | `accentSage` | `#2F6B57` | Stabilité (5.32:1) |
| **Attention** | `accentAmber` | `#8A5A12` | Curiosité (5.04:1) |
| **Tension** | `accentDanger` | `#9A3E5C` | Erreur (5.56:1) |

### Dérivations documentées (même teinte, luminance ajustée)
- `surface3` = `#232C3E` + un palier tonal de 4 %.
- `textSecondary` / `textMuted` = `Mute #8690A4` éclairci pour passer AA sur les
  panneaux (`#232C3E`), pas une nouvelle teinte.
- Accents du mode papier = accents AetherLab assombris pour passer AA sur
  `#E9EDF5`.
- `onAccent*` : `#0F1726` / `#141B27` en sombre, `#F7FAFF` en papier (jamais de
  blanc pur).

### Palette chromatique de la mascotte (v1)
*Strictement décorative/expressive — ne doit jamais servir d'indice de réponse.*
- **Calme / écoute passive** : `#8893A7`
- **Attention / écoute active** : `#8FB2E8`
- **Curiosité / découverte** : `#D8A24A`
- **Célébration / réussite** : `#86A394`
- **Hésitation / encouragement** : `#C2587A`

---

## 3. Typographie (2 familles max)

1. **Plus Jakarta Sans** (display, titres, corps UI) — la police d'AetherLab.
2. **JetBrains Mono** (données musicales) — intervalles (`P5`, `m3`), degrés
   (`I`, `bVII`), BPM, Hz, temps de réponse, avec
   `fontFeatureSettings = "tnum"` (chiffres tabulaires obligatoires).

Les exemples de contenu du pack sont en anglais : `Hear it before you name it.`,
`Drone Studio`, `Start session`, `INTERVALS · LEVEL 2`.

---

## 4. Espacements & rayons

- **Échelle `EarSpacing`** : `xxs = 4.dp`, `xs = 8.dp`, `sm = 12.dp`,
  `md = 16.dp`, `lg = 24.dp`, `xl = 32.dp`, `xxl = 48.dp`.
- **Cible tactile minimale** : `48.dp x 48.dp` sur tous les boutons musicaux.
- **Rayons** : conteneur externe `18.dp` (grande carte AetherLab), carte `16.dp`,
  contrôle `12.dp`, pilule `50`. Rayon imbriqué :
  `18.dp - 8.dp = 10.dp`.

---

## 5. Contenu du pack réutilisable (`EarTraining_DesignSystem_Pack.zip`)

- `ui/theme/Color.kt` — palettes AetherLab sombre/papier, accents sémantiques,
  états de la mascotte.
- `ui/theme/Type.kt` — hiérarchie typographique + style `monoMetric` avec `tnum`.
- `ui/theme/Shape.kt` — grille `EarSpacing`, `EarShapes`, `nestedCornerRadius()`.
- `ui/theme/Motion.kt` — courbes snappy, ressorts organiques, `LocalReducedMotion`.
- `ui/theme/Theme.kt` — `EarTrainingTheme` avec `CompositionLocalProvider`.
- `ui/components/EarTactileButton.kt` — bouton tactile (`scale 0.965f`) + haptique.
- `ui/components/EarSurface.kt` — conteneur tonal sans bordure superflue.
- `ui/components/BubbleBottomBar.kt` — navigation à bulle organique (§40.2).
- `ui/components/RepresentationSwitcher.kt` — sélecteur de représentation
  (Note circle, Keyboard, Names, Staff, Degrees, Intervals — §21).

---

## 6. Règles d'intégration

1. Copier `ui/theme/*.kt` dans `app/src/main/java/com/eartraining/ui/theme/`.
2. Copier `ui/components/*.kt` dans `app/src/main/java/com/eartraining/ui/components/`.
3. Envelopper l'activité racine dans `EarTrainingTheme { … }` (sombre par défaut).
4. Embarquer **Plus Jakarta Sans** et **JetBrains Mono** dans `res/font`, puis
   remplacer `FontFamily.SansSerif` / `FontFamily.Monospace` dans `Type.kt`.
5. Écrire tous les textes visibles en anglais ; garder les identifiants Kotlin,
   les clés et les commentaires internes en anglais également.
6. Corriger les points WARN de l'audit (`docs/DESIGN_SYSTEM_ANALYSIS.md`) avant
   de figer les écrans.

---

## 7. Prévisualiser le pack

```bash
python3 tools/design_pack_page.py
# page servie par tools/serve.py :
# https://work-1-ehlmdovzjtndpjcp.prod-runtime.all-hands.dev/eartraining-design-system/
```

Le générateur lit les tokens dans les fichiers Kotlin, vérifie les références
`EarTheme.*`, l'équilibre des accolades et les contrastes WCAG, puis écrit une
page statique en anglais. Aucun build Android n'est nécessaire pour voir le pack.
