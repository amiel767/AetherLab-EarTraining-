# EarTraining — Design System & Anti-Slop Specification

> **Source de vérité visuelle et technique** — Android Native (Kotlin + Jetpack Compose / Material 3 Expressive).  
> **Concept directeur :** *Acoustic Studio & Nocturne Resonance* — tactile, chaleureux, instrumental, sans jamais ressembler à un SaaS générique ni à un quiz scolaire.

---

## 1. Principes Anti-AI-Slop (synthèse des repos GitHub étudiés)

Ce système applique les règles strictes issues des référentiels *AntiSlopUI*, *anti-slop-design*, *ui-ux-kit*, *Impeccable* et *M3E-Skills* :

1. **Test d'identité (« Swap-the-Logo »)** : Aucun dégradé violet-bleu générique, aucune police par défaut non intentionnelle, aucun empilement de cartes décoratives ou de métriques vaniteuses.
2. **Règle UX 1-to-3** : 1 action primaire dominante par écran ou section → maximum 3 actions secondaires.
3. **Profondeur par tonalité, pas par bordures** : Séparation des surfaces par paliers de luminance (`Surface0` → `Surface1` → `Surface2` → `Surface3`) plutôt que par des bordures grises partout.
4. **Extrêmes interdits** : Zéro `#000000` pur et zéro `#FFFFFF` pur sur les surfaces principales. Contraste WCAG AA minimum **4.5:1** pour tout texte.
5. **Mathématique géométrique stricte** : Grille `4.dp / 8.dp` et rayons imbriqués :  
   `R_inner = max(0.dp, R_outer - padding)`.
6. **Physique du mouvement (Emil Kowalski + M3E)** :
   - Actions musicales répétées (touches, intervalles, tap rythmique) : **0 ms** pour le déclenchement audio, **80 ms** pour le retour tactile (`scale = 0.965f`).
   - Micro-interactions UI : **140 ms** avec courbe `ease-out` nerveuse (`CubicBezierEasing(0.23f, 1f, 0.32f, 1f)`). Jamais d'`ease-in`.
   - Transitions d'onglets organiques « bulles » : ressorts physiques (`spring(dampingRatio = 0.78f, stiffness = 420f)`), respectant `LocalReducedMotion`.

---

## 2. Palette & Stratégie 60 / 30 / 10

### Mode Studio Sombre (défaut recommandé pour l'écoute immersive)
| Rôle | Token | Hex | Usage |
|---|---|---|---|
| **60% Fond** | `bgCanvas` | `#0F1115` | Fond principal (Obsidienne acoustique) |
| **30% Surfaces** | `surface1` / `surface2` / `surface3` | `#161920` / `#1E222B` / `#272C37` | Conteneurs, touches, contrôles de drone |
| **Texte principal** | `textPrimary` | `#F4F1EA` | Ivoire chaud (contraste > 14:1) |
| **Texte secondaire** | `textSecondary` | `#A8A399` | Parchemin atténué |
| **10% Primaire** | `accentBrass` | `#E59A3C` | Laiton chaud — action principale, focus, jeu |
| **Secondaire** | `accentTeal` | `#38B2A5` | Jade acoustique — tonique, drone, stabilité |
| **Tension / Alerte** | `accentCoral` | `#E06C53` | Terracotta — dissonance, erreur douce |
| **Validation** | `accentSage` | `#6FCF97` | Sauge harmonique — réussite, maîtrise |

### Mode Papier Chaud (jour / bibliothèque / lecture)
| Rôle | Token | Hex | Usage |
|---|---|---|---|
| **60% Fond** | `bgCanvas` | `#F7F4ED` | Papier acoustique chaud |
| **30% Surfaces** | `surface1` / `surface2` / `surface3` | `#EFEAE0` / `#FAF8F3` / `#E4DDD0` | Conteneurs et élévations |
| **Texte principal** | `textPrimary` | `#181A1F` | Encre anthracite |
| **10% Primaire** | `accentBrass` | `#C2761A` | Laiton profond |
| **Secondaire** | `accentTeal` | `#1D8A7E` | Jade profond |

### Palette Chromatique de la Mascotte (v1)
*Strictement décorative/expressive — ne doit jamais servir d'indice de réponse pendant un exercice.*
- **Calme / Écoute passive** : `#38B2A5` (Teal)
- **Attention / Écoute active** : `#5B8DEF` (Bleu nocturne)
- **Curiosité / Découverte** : `#E59A3C` (Ambre)
- **Célébration / Résonance** : `#6FCF97` (Sauge)
- **Hésitation / Encouragement** : `#D48CE0` (Lavande douce)

---

## 3. Typographie (2 familles max)

1. **Plus Jakarta Sans** (Display, Titres, Corps UI) : lisible en petit format mobile, géométrique mais chaleureuse.
2. **JetBrains Mono** (Données musicales) : intervalles (`P5`, `m3`), degrés (`I`, `bVII`), BPM, Hz, temps de réponse avec `fontFeatureSettings = "tnum"` (chiffres tabulaires obligatoires pour éviter tout saut visuel).

---

## 4. Espacements & Rayons imbriqués

- **Échelle `EarSpacing`** : `xxs = 4.dp`, `xs = 8.dp`, `sm = 12.dp`, `md = 16.dp`, `lg = 24.dp`, `xl = 32.dp`, `xxl = 48.dp`.
- **Cible tactile minimale** : `48.dp x 48.dp` sur tous les boutons musicaux (ergonomie portrait à une main).
- **Rayons** : Conteneur externe `24.dp` avec `padding = 8.dp` → élément interne `16.dp`.

---

## 5. Contenu du Pack Réutilisable (`EarTraining_DesignSystem_Pack.zip`)

- `ui/theme/Color.kt` — Tokens sombres/clairs, sémantique musicale, états de la mascotte.
- `ui/theme/Type.kt` — Hiérarchie typographique + style `monoMetric` avec `tnum`.
- `ui/theme/Shape.kt` — Grille `EarSpacing`, `EarShapes` et fonction `nestedCornerRadius()`.
- `ui/theme/Motion.kt` — Courbes snappy, ressorts organiques et `LocalReducedMotion`.
- `ui/theme/Theme.kt` — `EarTrainingTheme` avec `CompositionLocalProvider`.
- `ui/components/EarTactileButton.kt` — Bouton tactile à retour physique (`scale 0.965f`) + haptique.
- `ui/components/EarSurface.kt` — Conteneur tonal sans bordure superflue.
- `ui/components/BubbleBottomBar.kt` — Barre de navigation à transition bulle organique (section 40.2).
- `ui/components/RepresentationSwitcher.kt` — Sélecteur de représentation musicale (Cercle, Clavier, Noms, Portée, Degrés — section 21).
