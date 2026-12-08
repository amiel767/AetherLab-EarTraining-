# DesignKit.md — Bibliothèque de conception Android
> **Référence de travail pour ÆTHERLAB** · Kotlin · Jetpack Compose · Android Views/XML · Material 3 · Motion · rendu graphique  
> Édition de recherche : **20 novembre 2026**  
> Objectif : constituer un dictionnaire très large de directions visuelles, de composants, de motifs d'interface, de techniques de rendu et de références de code réutilisables pour concevoir des interfaces Android riches sans confondre inspiration visuelle et implémentation réellement compatible.

---

## Sommaire

- [0. Comment utiliser ce kit](#0-comment-utiliser-ce-kit)
- [1. Carte des technologies Android](#1-carte-des-technologies-android)
- [2. Fondations du design system](#2-fondations-du-design-system)
- [3. Langages visuels et styles](#3-langages-visuels-et-styles)
- [4. Surfaces, cartes et relief](#4-surfaces-cartes-et-relief)
- [5. Glassmorphism, blur et liquid glass](#5-glassmorphism-blur-et-liquid-glass)
- [6. 3D, profondeur, perspective et spatial UI](#6-3d-profondeur-perspective-et-spatial-ui)
- [7. Couleurs, gradients, lumière et shaders](#7-couleurs-gradients-lumière-et-shaders)
- [8. Formes, contours, bordures et découpes](#8-formes-contours-bordures-et-découpes)
- [9. Typographie et composition éditoriale](#9-typographie-et-composition-éditoriale)
- [10. Boutons, contrôles et états](#10-boutons-contrôles-et-états)
- [11. Listes, grilles, rubans et collections](#11-listes-grilles-rubans-et-collections)
- [12. Navigation, panneaux et organisation spatiale](#12-navigation-panneaux-et-organisation-spatiale)
- [13. Champs, formulaires et saisie](#13-champs-formulaires-et-saisie)
- [14. Graphiques, visualisation et données](#14-graphiques-visualisation-et-données)
- [15. Images, médias et avatars](#15-images-médias-et-avatars)
- [16. Motion design et micro-interactions](#16-motion-design-et-micro-interactions)
- [17. États, feedback et chargement](#17-états-feedback-et-chargement)
- [18. Adaptation, densité et responsive](#18-adaptation-densité-et-responsive)
- [19. Accessibilité, lisibilité et ergonomie](#19-accessibilité-lisibilité-et-ergonomie)
- [20. Android Views/XML : bibliothèque de snippets](#20-android-viewsxml--bibliothèque-de-snippets)
- [21. Jetpack Compose : bibliothèque de snippets](#21-jetpack-compose--bibliothèque-de-snippets)
- [22. Bibliothèques et dépendances à explorer](#22-bibliothèques-et-dépendances-à-explorer)
- [23. Galeries, catalogues et dépôts de référence](#23-galeries-catalogues-et-dépôts-de-référence)
- [24. Matrice de sélection technique](#24-matrice-de-sélection-technique)
- [25. Checklist avant intégration](#25-checklist-avant-intégration)
- [26. Glossaire](#26-glossaire)
- [27. Sources et liens directs](#27-sources-et-liens-directs)

---

# 0. Comment utiliser ce kit

Ce document est une **bibliothèque de recherche et de conception**, pas un thème à appliquer uniformément. Chaque motif doit être choisi selon sa fonction, sa lisibilité, les contraintes de l'écran et le coût de rendu.

### Niveaux de fiabilité utilisés

- **[OFFICIEL]** : documentation Android/Google ou documentation du mainteneur.
- **[SOURCE]** : dépôt public dont le code peut être étudié. Vérifier activité, licence, compatibilité et maintenance avant adoption.
- **[PATTERN]** : motif de conception reproductible, à adapter.
- **[EXPÉRIMENTAL]** : effet coûteux, dépendant d'une version Android, d'un GPU ou d'une bibliothèque en évolution.

### Règles de lecture du code

1. Les versions de dépendances sont volontairement notées `<version>` lorsqu'elles doivent être résolues dans le catalogue Gradle du projet. Ne pas copier une version inventée.
2. Les imports sont parfois abrégés pour privilégier la structure du motif. Vérifier les imports et signatures dans la documentation de la version réellement installée.
3. Les exemples Compose supposent un module Android déjà configuré avec Jetpack Compose et Kotlin.
4. Les exemples XML utilisent Android Views. Ils peuvent nécessiter Material Components, AndroidX, ConstraintLayout ou MotionLayout.
5. Les effets de flou, shaders, refraction et 3D ne doivent pas être appliqués à chaque élément. Les réserver aux zones où ils renforcent la hiérarchie.
6. Une capture de référence ne prouve pas qu'un effet est natif, performant ou accessible. Il faut inspecter le code, la licence et les API.

### Convention de nommage suggérée

```text
design/
  tokens/
    Color.kt
    Type.kt
    Shape.kt
    Elevation.kt
    Motion.kt
    Spacing.kt
  components/
    surfaces/
    buttons/
    lists/
    navigation/
    inputs/
    feedback/
    data/
  patterns/
    editor/
    inspector/
    library/
    timeline/
  legacy-views/
    drawable/
    layout/
    styles/
```

---

# 1. Carte des technologies Android

## 1.1 Jetpack Compose

Compose est le toolkit déclaratif moderne. Les composants sont des fonctions `@Composable`, les styles sont des valeurs et des `Modifier`, et l'interface est reconstruite à partir de l'état.

**À privilégier pour :**
- nouveaux écrans et nouveaux composants ;
- design systems modulaires ;
- animations d'interface et transitions ;
- composants fortement personnalisés ;
- mise en page adaptative.

API et concepts à connaître :
- `MaterialTheme`, `ColorScheme`, `Typography`, `Shapes`
- `Surface`, `Card`, `Scaffold`
- `Row`, `Column`, `Box`, `ConstraintLayout`
- `LazyColumn`, `LazyRow`, `LazyVerticalGrid`, `LazyVerticalStaggeredGrid`
- `Canvas`, `DrawScope`, `drawBehind`, `drawWithContent`, `drawWithCache`
- `graphicsLayer`, `clip`, `shadow`, `blur`
- `animate*AsState`, `updateTransition`, `AnimatedContent`, `AnimatedVisibility`
- `remember`, `derivedStateOf`, `rememberSaveable`
- `WindowSizeClass`, `NavigationSuiteScaffold`

## 1.2 Android Views / XML

Le système Views reste pertinent dans les applications existantes et pour les composants natifs historiques.

**À privilégier pour :**
- écrans déjà construits en XML ;
- intégration progressive avec Compose ;
- `RecyclerView`, `ConstraintLayout`, `MotionLayout` ;
- vues spécialisées qui existent déjà en version View ;
- interopérabilité avec des SDK reposant sur les Views.

Technologies :
- XML layouts, `styles.xml`, `themes.xml`
- `shape`, `selector`, `ripple`, `layer-list`, `StateListAnimator`
- `MaterialCardView`, `ShapeableImageView`, `TextInputLayout`
- `RecyclerView`, `ListAdapter`, `DiffUtil`
- `ConstraintLayout`, `MotionLayout`
- `ViewBinding`, `FragmentContainerView`
- `WindowInsets`, `WindowCompat`

## 1.3 Interopérabilité

- `AndroidView` permet d'intégrer une View dans Compose.
- `ComposeView` permet d'intégrer du Compose dans un écran View/XML.
- Une migration peut se faire composant par composant, sans réécrire toute l'application.
- Éviter les hiérarchies imbriquées View → Compose → View profondes sans raison.

Référence : [Migrer depuis les Views vers Compose](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis).

---

# 2. Fondations du design system

Un design system robuste ne se limite pas à une palette. Il décrit les décisions visuelles, les composants, les états, les règles de composition et les contraintes d'utilisation.

## 2.1 Tokens de couleur

Définir les rôles, pas seulement les couleurs brutes.

| Token | Fonction |
|---|---|
| `background` | arrière-plan global |
| `surface` | surface principale |
| `surfaceVariant` | surface secondaire |
| `surfaceElevated` | surface surélevée |
| `primary` | action principale |
| `onPrimary` | contenu sur l'action principale |
| `secondary` | action ou accent secondaire |
| `tertiary` | accent complémentaire |
| `outline` | contours et séparateurs |
| `error` | erreur |
| `success` | confirmation |
| `warning` | avertissement |
| `scrim` | voile derrière modal |
| `focus` | indication de focus |
| `disabled` | état désactivé |

Exemple de palette de départ, à ajuster selon le produit :

```kotlin
object StudioColors {
    val Ink = Color(0xFF111318)
    val Canvas = Color(0xFF171A21)
    val Surface = Color(0xFF20242D)
    val SurfaceRaised = Color(0xFF292F3A)
    val Border = Color(0xFF3A424F)
    val TextPrimary = Color(0xFFF4F6FA)
    val TextSecondary = Color(0xFFABB4C2)
    val Accent = Color(0xFF8EA7FF)
    val AccentStrong = Color(0xFF6688FF)
    val Positive = Color(0xFF65C89A)
    val Warning = Color(0xFFF0BD68)
    val Danger = Color(0xFFFF777F)
}
```

## 2.2 Échelle d'espacement

Échelle recommandée en dp : `2, 4, 6, 8, 12, 16, 20, 24, 32, 40, 48, 64`.

```kotlin
object Space {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val base = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val section = 40.dp
}
```

Éviter les valeurs arbitraires dispersées. Les écrans denses peuvent utiliser une échelle compacte, mais elle doit être cohérente.

## 2.3 Échelle de formes

```kotlin
object StudioShapes {
    val xs = RoundedCornerShape(6.dp)
    val sm = RoundedCornerShape(10.dp)
    val md = RoundedCornerShape(14.dp)
    val lg = RoundedCornerShape(20.dp)
    val xl = RoundedCornerShape(28.dp)
    val pill = CircleShape
}
```

Une forme doit communiquer le rôle : contrôle compact, carte, panneau, modal ou élément flottant.

## 2.4 Élévation et couches

Établir une échelle explicite :

| Niveau | Usage |
|---|---|
| 0 | fond et surfaces plates |
| 1 | surface légèrement détachée |
| 2 | carte interactive |
| 3 | menu, popover, tooltip |
| 4 | panneau flottant, FAB |
| 5 | modal, drawer, overlay |

L'élévation ne doit pas être uniquement une ombre. La hiérarchie peut aussi venir de la couleur, du contour, de la taille et de la position.

## 2.5 Thème Compose minimal

```kotlin
@Composable
fun StudioTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = StudioColors.Accent,
        onPrimary = StudioColors.Ink,
        background = StudioColors.Canvas,
        onBackground = StudioColors.TextPrimary,
        surface = StudioColors.Surface,
        onSurface = StudioColors.TextPrimary,
        surfaceVariant = StudioColors.SurfaceRaised,
        outline = StudioColors.Border
    )

    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        shapes = Shapes(
            small = StudioShapes.sm,
            medium = StudioShapes.md,
            large = StudioShapes.lg
        ),
        content = content
    )
}
```

## 2.6 Styles de design system à combiner

- **Material 3** : fondation native Android, composants accessibles, états et comportements établis.
- **Material You / Dynamic Color** : couleurs issues du système lorsque cela sert l'identité de l'application.
- **Custom Design System** : tokens et composants propriétaires, tout en conservant les conventions Android utiles.
- **Fluent-inspired** : surfaces calmes, hiérarchie nette, densité contrôlée.
- **Human Interface-inspired** : transitions douces, contrôles lisibles, surfaces contextuelles.
- **Editorial system** : typographie expressive, grands titres, compositions asymétriques.
- **Studio / pro tools** : densité maîtrisée, panneaux, rubans, raccourcis, états persistants.

Références :
- [Android Design — Mobile](https://developer.android.com/design/ui/mobile)
- [Material Design 3](https://m3.material.io/)
- [Material Components overview](https://developer.android.com/design/ui/mobile/guides/components/material-overview)
- [Compose Design Systems](https://developer.android.com/develop/ui/compose/designsystems)
- [Custom design systems in Compose](https://developer.android.com/develop/ui/compose/designsystems/custom)

---

# 3. Langages visuels et styles

Les styles ci-dessous sont des directions de conception. Ils peuvent se combiner, mais ne doivent pas être mélangés sans règle.

## 3.1 Flat design

- surfaces unies ;
- ombres faibles ou absentes ;
- contours fonctionnels ;
- icônes simples ;
- priorité à la typographie et à l'espacement.

À utiliser : outils professionnels, écrans de données, paramètres, interfaces sobres.

## 3.2 Material / tonal surfaces

- surfaces organisées par niveaux ;
- couleurs sémantiques ;
- composants cohérents ;
- états pressé, sélectionné, désactivé ;
- élévation tonale ou ombrage.

À utiliser : base d'un produit Android cohérent.

## 3.3 Neumorphism / soft UI

- fond et composant proches en couleur ;
- ombre claire d'un côté ;
- ombre sombre de l'autre ;
- effet enfoncé ou extrudé ;
- contraste souvent faible.

Risque : faible lisibilité et mauvais contraste. Réserver à des contrôles décoratifs secondaires, pas aux informations critiques.

## 3.4 Glassmorphism

- transparence ;
- flou de l'arrière-plan ;
- bordure claire ;
- reflet subtil ;
- teinte de surface ;
- séparation nette avec le contenu sous-jacent.

Le verre doit laisser lire le contenu sans devenir un brouillard uniforme.

## 3.5 Liquid glass / refractive glass

- réfraction des éléments derrière la surface ;
- distorsion des contours ;
- reflets spéculaires ;
- dispersion chromatique limitée ;
- mouvement lié à la lumière ou au geste.

[EXPÉRIMENTAL] Effet exigeant, à tester sur appareils réels. Ne pas confondre un rectangle semi-transparent avec un vrai effet de réfraction.

## 3.6 Skeuomorphism

- matériaux inspirés du monde physique ;
- boutons creusés, molettes, cadrans, textures ;
- lumière et ombre directionnelles ;
- affordances tactiles.

À utiliser pour des métaphores instrumentales ou créatives, pas pour chaque surface.

## 3.7 Claymorphism

- formes épaisses et arrondies ;
- ombres molles ;
- volumes doux ;
- couleurs pastel ;
- aspect modelé.

Bien pour des interfaces ludiques. Moins adapté aux interfaces denses.

## 3.8 Neobrutalism

- bordures franches ;
- aplats saturés ;
- ombres dures décalées ;
- typographie forte ;
- asymétrie assumée.

À doser : les contrastes et la hiérarchie doivent rester fonctionnels.

## 3.9 Bento layout

- grille de cartes de tailles variées ;
- chaque carte porte une information ou une fonction ;
- coins et espacements cohérents ;
- hiérarchie par taille et densité.

Très utile pour tableaux de bord, bibliothèques et hubs d'outils.

## 3.10 Minimalisme éditorial

- beaucoup d'espace négatif ;
- titres distinctifs ;
- petites métadonnées ;
- images fortes ;
- peu de décorations.

## 3.11 Cyber / futuristic UI

- fonds très sombres ;
- accents lumineux ;
- lignes techniques ;
- grille, coordonnées, indicateurs ;
- animation mesurée.

Éviter l'abus de glow, qui diminue la netteté et donne un aspect artificiel.

## 3.12 Glass + industrial / studio

- surfaces translucides limitées aux overlays ;
- panneaux solides pour les outils ;
- accent lumineux réservé à la sélection ;
- lignes fines ;
- typographie compacte ;
- icônes géométriques.

Direction particulièrement utile pour les logiciels créatifs et les interfaces d'édition.

---

# 4. Surfaces, cartes et relief

## 4.1 Familles de surfaces

1. **Flat surface** : surface simple, sans ombre.
2. **Outlined surface** : surface séparée par un contour.
3. **Tonal surface** : surface distinguée par sa teinte.
4. **Elevated surface** : ombre et légère séparation.
5. **Inset surface** : zone visuellement creusée.
6. **Layered surface** : plusieurs couches avec décalage.
7. **Glass surface** : surface translucide et floutée.
8. **Gradient surface** : couleur progressive.
9. **Textured surface** : grain, bruit, motif ou texture.
10. **Interactive surface** : réponse visuelle au toucher, au focus et à la sélection.

## 4.2 Carte Compose avec contour et élévation

```kotlin
@Composable
fun StudioCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = if (selected) StudioColors.SurfaceRaised else StudioColors.Surface,
        tonalElevation = if (selected) 3.dp else 1.dp,
        shadowElevation = if (selected) 8.dp else 2.dp,
        border = BorderStroke(
            1.dp,
            if (selected) StudioColors.Accent else StudioColors.Border
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}
```

## 4.3 Carte avec barre d'accent

```kotlin
@Composable
fun AccentCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border, RoundedCornerShape(16.dp))
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(StudioColors.Accent)
        )
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                color = StudioColors.TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
```

## 4.4 Ombre double / relief Compose

```kotlin
fun Modifier.softRelief(
    shape: Shape,
    light: Color = Color.White.copy(alpha = 0.10f),
    dark: Color = Color.Black.copy(alpha = 0.34f),
    offset: Dp = 3.dp,
    blur: Dp = 8.dp
): Modifier = this
    .drawBehind {
        val radius = blur.toPx()
        val dx = offset.toPx()
        val dy = offset.toPx()

        drawIntoCanvas { canvas ->
            val paint = Paint().asFrameworkPaint().apply {
                color = android.graphics.Color.TRANSPARENT
                setShadowLayer(radius, -dx, -dy, light.toArgb())
            }
            canvas.nativeCanvas.drawRoundRect(
                0f, 0f, size.width, size.height,
                18.dp.toPx(), 18.dp.toPx(), paint
            )
            paint.setShadowLayer(radius, dx, dy, dark.toArgb())
            canvas.nativeCanvas.drawRoundRect(
                0f, 0f, size.width, size.height,
                18.dp.toPx(), 18.dp.toPx(), paint
            )
            paint.clearShadowLayer()
        }
    }
```

**Attention :** ce snippet illustre la technique, mais un `drawIntoCanvas` basé sur `setShadowLayer` doit être testé avec le clipping, le hardware acceleration, le rendu et la forme exacte. Pour une vraie bibliothèque de neumorphism, étudier les projets dédiés plutôt que copier aveuglément.

## 4.5 Relief pressé / inset

```kotlin
@Composable
fun InsetPanel(content: @Composable BoxScope.() -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(StudioColors.Ink)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        content = content
    )
}
```

Le relief enfoncé est plus crédible si le contraste de la bordure et l'ombre sont inversés par rapport à une surface extrudée.

## 4.6 XML : carte avec contour et élévation

```xml
<com.google.android.material.card.MaterialCardView
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_margin="8dp"
    app:cardBackgroundColor="@color/studio_surface"
    app:cardCornerRadius="16dp"
    app:cardElevation="4dp"
    app:strokeColor="@color/studio_border"
    app:strokeWidth="1dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:padding="16dp">
        <!-- contenu -->
    </LinearLayout>
</com.google.android.material.card.MaterialCardView>
```

---

# 5. Glassmorphism, blur et liquid glass

## 5.1 Anatomie d'une bonne surface vitrée

- un arrière-plan visuellement riche mais non indispensable à la lecture ;
- une capture ou un blur de l'arrière-plan ;
- une couche de teinte semi-transparente ;
- une bordure supérieure ou périphérique ;
- un reflet très discret ;
- une ombre légère ;
- un contraste texte/fond contrôlé.

Ne jamais placer du texte essentiel sur une zone dont la luminance varie fortement sans ajouter une couche de protection.

## 5.2 Compose : blur de contenu

```kotlin
@Composable
fun BlurredPreview(image: Painter) {
    Image(
        painter = image,
        contentDescription = null,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .blur(18.dp),
        contentScale = ContentScale.Crop
    )
}
```

`Modifier.blur` floute le contenu de la couche du composable. Ce n'est pas à lui seul un système de backdrop blur qui floute automatiquement les éléments derrière un panneau. Vérifier la disponibilité API et les conditions de rendu dans la documentation Android.

## 5.3 Compose : verre simple sans backdrop blur

```kotlin
@Composable
fun GlassTintPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.border(
            1.dp,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.08f),
                    Color.White.copy(alpha = 0.18f)
                )
            ),
            RoundedCornerShape(22.dp)
        ),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.10f),
        tonalElevation = 0.dp,
        shadowElevation = 12.dp
    ) {
        Column(
            Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.025f)
                        )
                    )
                )
                .padding(18.dp),
            content = content
        )
    }
}
```

Ce motif est un **tint translucide** : il ne simule pas un vrai flou de l'arrière-plan.

## 5.4 Haze : backdrop blur et Glass Compose

Projet maintenu par Chris Banes : [Haze](https://github.com/chrisbanes/haze). Le projet propose des modules séparés pour la capture de source, le blur, les styles de blur et l'effet Glass. Les artefacts doivent rester sur une version cohérente.

Dépendances (exemple documentaire, remplacer `<version>` par la version stable consultée) :

```kotlin
dependencies {
    implementation("dev.chrisbanes.haze:haze:<version>")
    implementation("dev.chrisbanes.haze:haze-blur:<version>")
    implementation("dev.chrisbanes.haze:haze-blur-materials:<version>")
    // Ajouter haze-glass uniquement si l'effet de réfraction est requis.
}
```

Les noms et signatures de l'API Haze évoluent. Consulter le README et les guides correspondant exactement à la version choisie avant d'intégrer les composables.

Références :
- [Haze — GitHub](https://github.com/chrisbanes/haze)
- [Haze — documentation](https://chrisbanes.github.io/haze/)
- [Guide Blur](https://github.com/chrisbanes/haze/tree/main/docs/blur)
- [Guide Glass](https://github.com/chrisbanes/haze/tree/main/docs/glass)

## 5.5 Android Views : BlurView

[BlurView](https://github.com/Dimezis/BlurView) fournit un effet de flou dynamique pour le système View. Sa version récente utilise une cible de flou dédiée (`BlurTarget`) et une vue configurée pour cette cible. La migration d'anciennes versions change l'API : ne pas reprendre un snippet ancien sans vérifier la version.

Points à vérifier :
- ordre de dessin ;
- cible de flou ;
- scrolling ;
- hardware acceleration ;
- transparence et clipping ;
- consommation GPU ;
- compatibilité des vues dans la hiérarchie.

## 5.6 Liquid glass / shaders

Pistes de recherche :
- [Prismal — OpenGL ES glass morphism](https://github.com/styropyr0/Prismal)
- [Liquid Glass Android — View system](https://github.com/QWEA0/Liquid-Glass-Android)
- [PrismalAGSL — recherche du successeur AGSL](https://github.com/search?q=PrismalAGSL&type=repositories)
- [Android AGSL / RuntimeShader](https://developer.android.com/develop/ui/views/graphics/agsl)

Les effets de réfraction physique sont souvent dépendants de shaders et de la version Android. Ils doivent être traités comme une couche graphique optionnelle, avec un fallback opaque ou translucide simple.

---

# 6. 3D, profondeur, perspective et spatial UI

## 6.1 Familles de profondeur

- **Elevation** : ombre sous une surface.
- **Layering** : éléments empilés.
- **Parallax** : déplacement relatif de couches.
- **Tilt** : inclinaison selon le pointeur ou le capteur.
- **Perspective** : réduction apparente avec la profondeur.
- **Extrusion** : épaisseur visuelle sur les bords.
- **3D transform** : rotation X/Y/Z et échelle.
- **Spatial navigation** : relation spatiale entre panneau, contenu et détails.

## 6.2 Compose : carte inclinée au toucher

```kotlin
@Composable
fun TiltCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val rotationX by animateFloatAsState(
        targetValue = if (pressed) 5f else 0f,
        label = "tiltX"
    )
    val rotationY by animateFloatAsState(
        targetValue = if (pressed) -5f else 0f,
        label = "tiltY"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        label = "tiltScale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                this.rotationX = rotationX
                this.rotationY = rotationY
                scaleX = scale
                scaleY = scale
                cameraDistance = 18 * density
            }
            .clip(RoundedCornerShape(20.dp))
            .background(StudioColors.Surface)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    }
                )
            }
            .padding(18.dp),
        content = content
    )
}
```

Ce motif produit une inclinaison pressée simple, pas une vraie interaction 3D avec suivi du doigt. Pour un tilt continu, calculer le point de contact relativement au centre, borner les angles, lisser le mouvement et remettre la carte à plat au relâchement.

## 6.3 Parallax à plusieurs couches

```kotlin
@Composable
fun ParallaxLayers(progress: Float) {
    Box(Modifier.fillMaxWidth().height(220.dp)) {
        Box(
            Modifier
                .offset(x = (progress * 12).dp, y = (progress * 5).dp)
                .size(170.dp)
                .clip(CircleShape)
                .background(StudioColors.Accent.copy(alpha = 0.16f))
        )
        Box(
            Modifier
                .align(Alignment.Center)
                .offset(x = (-progress * 7).dp, y = (-progress * 3).dp)
                .size(130.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(StudioColors.SurfaceRaised)
        )
        Text(
            "Spatial layer",
            Modifier.align(Alignment.Center),
            color = StudioColors.TextPrimary
        )
    }
}
```

## 6.4 Perspective et caméra

- augmenter `cameraDistance` pour éviter une perspective trop agressive ;
- garder les rotations faibles ;
- éviter les textes inclinés pour les informations importantes ;
- éviter les effets 3D permanents sur les listes ;
- désactiver ou réduire les effets en mode réduction des animations.

## 6.5 3D avec Android Canvas / OpenGL

Pour une géométrie réellement 3D, utiliser un moteur ou une couche dédiée :
- OpenGL ES ;
- Filament ;
- SceneView ;
- RuntimeShader/AGSL pour des illusions 2D avancées.

Ressources :
- [Filament](https://github.com/google/filament)
- [SceneView](https://github.com/SceneView/sceneview)
- [Android graphics](https://developer.android.com/develop/ui/views/graphics)
- [AGSL](https://developer.android.com/develop/ui/views/graphics/agsl)

---

# 7. Couleurs, gradients, lumière et shaders

## 7.1 Gradients courants

- Linear gradient : direction simple.
- Radial gradient : halo, lumière ou focus.
- Sweep gradient : anneau, jauge, spectre circulaire.
- Mesh gradient : transitions complexes entre plusieurs points de couleur.
- Noise gradient : texture organique.
- Gradient border : contour lumineux.
- Gradient scrim : protection progressive du texte sur image.

## 7.2 Compose : dégradé de fond

```kotlin
@Composable
fun GradientPanel() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF202B55),
                        Color(0xFF51418B),
                        Color(0xFFB16A92)
                    )
                )
            )
    )
}
```

## 7.3 Halo radial

```kotlin
Box(
    Modifier
        .size(220.dp)
        .background(
            Brush.radialGradient(
                colors = listOf(
                    StudioColors.Accent.copy(alpha = 0.42f),
                    StudioColors.Accent.copy(alpha = 0.08f),
                    Color.Transparent
                )
            )
        )
)
```

## 7.4 Bordure gradient

```kotlin
Modifier
    .clip(RoundedCornerShape(18.dp))
    .background(StudioColors.Surface)
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                StudioColors.Accent.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.08f)
            )
        ),
        shape = RoundedCornerShape(18.dp)
    )
```

## 7.5 Glow contrôlé

Un glow peut être construit avec plusieurs halos de faible alpha. Éviter un grand flou très opaque.

```kotlin
@Composable
fun AccentGlow() {
    Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(100.dp)
                .blur(28.dp)
                .background(StudioColors.Accent.copy(alpha = 0.28f), CircleShape)
        )
        Box(
            Modifier
                .size(52.dp)
                .background(StudioColors.Accent, CircleShape)
        )
    }
}
```

## 7.6 AGSL / RuntimeShader

AGSL est une variante de langage de shader Android utilisée via `RuntimeShader`. Les usages comprennent bruit, distorsion, motifs, effets de lumière et masques. L'accès à `RuntimeShader` nécessite de gérer le niveau d'API (Android 13 / API 33 et plus) et un fallback.

Documentation :
- [AGSL — Android Developers](https://developer.android.com/develop/ui/views/graphics/agsl)
- [Brush et shaders Compose](https://developer.android.com/develop/ui/compose/graphics/draw/brush)
- [Graphics modifiers](https://developer.android.com/develop/ui/compose/graphics/draw/modifiers)

---

# 8. Formes, contours, bordures et découpes

## 8.1 Familles de formes

- rectangle ;
- rounded rectangle ;
- capsule / pill ;
- cercle ;
- squircle ;
- superellipse ;
- hexagone ;
- losange ;
- ticket / notch ;
- forme organique / blob ;
- contour asymétrique ;
- forme découpée ;
- shape morphing.

## 8.2 Compose : clip et contour

```kotlin
Box(
    Modifier
        .size(120.dp)
        .clip(CutCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
        .background(StudioColors.Accent)
)
```

## 8.3 XML : drawable arrondi avec gradient et stroke

```xml
<!-- res/drawable/bg_panel.xml -->
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="18dp" />
    <gradient
        android:angle="0"
        android:startColor="#FF293347"
        android:centerColor="#FF252D42"
        android:endColor="#FF1D2433" />
    <stroke
        android:width="1dp"
        android:color="#554F6380" />
    <padding
        android:left="14dp"
        android:top="12dp"
        android:right="14dp"
        android:bottom="12dp" />
</shape>
```

## 8.4 XML : selector de contrôle

```xml
<!-- res/drawable/bg_control_selector.xml -->
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_enabled="false">
        <shape>
            <solid android:color="#FF292D35" />
            <corners android:radius="12dp" />
            <stroke android:width="1dp" android:color="#FF3A414D" />
        </shape>
    </item>
    <item android:state_pressed="true">
        <shape>
            <solid android:color="#FF39445B" />
            <corners android:radius="12dp" />
        </shape>
    </item>
    <item android:state_selected="true">
        <shape>
            <solid android:color="#FF303F61" />
            <corners android:radius="12dp" />
            <stroke android:width="1dp" android:color="#FF8EA7FF" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="#FF20242D" />
            <corners android:radius="12dp" />
            <stroke android:width="1dp" android:color="#FF3A424F" />
        </shape>
    </item>
</selector>
```

---

# 9. Typographie et composition éditoriale

## 9.1 Échelle recommandée

| Rôle | Taille indicative | Usage |
|---|---:|---|
| Display | 32–48sp | titres de page très courts |
| Headline | 24–32sp | titre de page |
| Title | 18–22sp | titre de section |
| Body large | 16sp | texte principal |
| Body | 14sp | contenu dense |
| Label | 12–14sp | boutons, métadonnées |
| Caption | 11–12sp | aide secondaire |

Ne pas réduire systématiquement les textes pour faire tenir plus de contenu. Utiliser le repli, les panneaux, les sections et la hiérarchie.

## 9.2 Compositions typographiques

- **Title + subtitle** : titre principal et contexte.
- **Eyebrow + title** : catégorie discrète au-dessus du titre.
- **Metric typography** : chiffre large + unité + variation.
- **Monospace data** : valeurs techniques, codes, coordonnées.
- **Kinetic typography** : texte animé pour une transition ou un feedback.
- **Editorial stack** : titre, résumé, contenu, métadonnées.

## 9.3 Compose : hiérarchie typographique

```kotlin
@Composable
fun SectionHeading(title: String, detail: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (detail != null) {
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = StudioColors.TextSecondary
            )
        }
    }
}
```

---

# 10. Boutons, contrôles et états

## 10.1 Types de boutons

- Filled / Primary : action principale.
- Tonal : action secondaire importante.
- Outlined : action alternative.
- Text : action légère.
- Icon button : action compacte et connue.
- FAB : action dominante contextuelle.
- Split button : action + menu.
- Segmented control : choix mutuellement exclusif.
- Toggle : état on/off.
- Hold action : action longue, à réserver aux cas justifiés.

## 10.2 États obligatoires

- default ;
- pressed ;
- focused ;
- hovered (clavier/souris/trackpad) ;
- selected ;
- disabled ;
- loading ;
- error, si applicable.

Ne pas faire reposer l'état sélectionné uniquement sur la couleur. Ajouter contour, icône, texte ou forme.

## 10.3 Compose : bouton principal

```kotlin
@Composable
fun PrimaryAction(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}
```

## 10.4 Compose : segmented control simple

```kotlin
@Composable
fun ModeSelector(
    options: List<String>,
    selected: Int,
    onSelected: (Int) -> Unit
) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(StudioColors.Ink)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selected
            Text(
                text = label,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (active) StudioColors.SurfaceRaised else Color.Transparent
                    )
                    .clickable { onSelected(index) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                color = if (active) StudioColors.TextPrimary
                        else StudioColors.TextSecondary
            )
        }
    }
}
```

Pour une production complète, utiliser les composants Material 3 appropriés ou ajouter les semantics, rôles, états de focus et interactions clavier manquants dans cet exemple compact.

## 10.5 XML : ripple

```xml
<!-- res/drawable/bg_ripple_control.xml -->
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#338EA7FF">
    <item android:drawable="@drawable/bg_panel" />
</ripple>
```

---

# 11. Listes, grilles, rubans et collections

Les listes sont des systèmes de hiérarchie, pas uniquement des répétitions de cartes. Choisir le motif selon la densité, le type de contenu et la fréquence d'interaction.

## 11.1 Types de listes

1. **Simple list** : ligne texte + action.
2. **Two-line list** : titre + sous-titre.
3. **Three-line list** : titre + description + métadonnée.
4. **Leading icon list** : icône ou avatar à gauche.
5. **Trailing action list** : menu, statut ou action à droite.
6. **Selectable list** : sélection par ligne.
7. **Expandable list** : détails repliables.
8. **Grouped list** : sections avec en-têtes.
9. **Dense technical list** : lignes compactes, alignement strict.
10. **Media list** : miniature + contenu.
11. **Timeline list** : progression chronologique.
12. **Activity feed** : événements récents.
13. **Swipe actions list** : actions révélées au glissement.
14. **Reorderable list** : poignée de déplacement.
15. **Horizontal ribbon** : collection horizontale.
16. **Carousel** : éléments de largeur variable ou fixe.
17. **Masonry grid** : hauteurs variables.
18. **Staggered grid** : grille en colonnes de hauteur variable.
19. **Bento grid** : cellules de tailles différentes.
20. **List-detail** : liste et panneau de détail.

## 11.2 Compose : liste dense avec séparateurs

```kotlin
@Composable
fun DenseToolList(
    items: List<String>,
    selected: String?,
    onSelect: (String) -> Unit
) {
    LazyColumn {
        items(items, key = { it }) { item ->
            val active = item == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (active) StudioColors.SurfaceRaised
                        else Color.Transparent
                    )
                    .clickable { onSelect(item) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item,
                    Modifier.weight(1f),
                    color = if (active) StudioColors.TextPrimary
                            else StudioColors.TextSecondary
                )
                if (active) {
                    Icon(Icons.Default.Check, contentDescription = "Sélectionné")
                }
            }
        }
    }
}
```

## 11.3 Compose : grille

```kotlin
@Composable
fun ToolGrid(items: List<ToolItem>, onOpen: (ToolItem) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 148.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }) { item ->
            ToolTile(item = item, onClick = { onOpen(item) })
        }
    }
}
```

## 11.4 Compose : grille staggered

```kotlin
@Composable
fun StaggeredGallery(items: List<GalleryItem>) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(150.dp),
        verticalItemSpacing = 12.dp,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        items(items, key = { it.id }) { item ->
            GalleryCard(item)
        }
    }
}
```

## 11.5 Compose : ruban horizontal

```kotlin
@Composable
fun HorizontalRibbon(
    labels: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        items(labels, key = { it }) { label ->
            FilterChip(
                selected = label == selected,
                onClick = { onSelected(label) },
                label = { Text(label) }
            )
        }
    }
}
```

## 11.6 XML : RecyclerView

```xml
<androidx.recyclerview.widget.RecyclerView
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/toolRecycler"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:clipToPadding="false"
    android:paddingHorizontal="12dp"
    android:paddingVertical="8dp"
    android:overScrollMode="never" />
```

Kotlin :

```kotlin
class ToolAdapter(
    private val onClick: (ToolItem) -> Unit
) : ListAdapter<ToolItem, ToolViewHolder>(ToolDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ToolViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tool, parent, false)
        return ToolViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ToolViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
```

## 11.7 XML : item de liste

```xml
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="64dp"
    android:background="@drawable/bg_ripple_control"
    android:paddingHorizontal="14dp">

    <ImageView
        android:id="@+id/itemIcon"
        android:layout_width="24dp"
        android:layout_height="24dp"
        android:contentDescription="@null"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />

    <TextView
        android:id="@+id/itemTitle"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:textColor="@color/studio_text_primary"
        android:textSize="14sp"
        app:layout_constraintStart_toEndOf="@id/itemIcon"
        app:layout_constraintEnd_toStartOf="@id/itemAction"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />

    <ImageButton
        android:id="@+id/itemAction"
        android:layout_width="40dp"
        android:layout_height="40dp"
        android:background="?attr/selectableItemBackgroundBorderless"
        android:contentDescription="@string/more_options"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

## 11.8 Motifs pour rubans d'outils

- **Icon ribbon** : icônes seules avec tooltip/label accessible.
- **Icon + label ribbon** : icône et libellé court.
- **Segmented tool groups** : outils groupés par fonction.
- **Scrollable tool strip** : ruban horizontal défilant.
- **Overflow group** : outils secondaires dans un menu.
- **Contextual ribbon** : le ruban change selon le contexte actif.
- **Pinned favorites** : favoris fixes avant les outils secondaires.
- **Compact/expanded** : même modèle avec deux densités.
- **Selected tool indicator** : fond + contour + indicateur, pas couleur seule.

## 11.9 Références de composants

- [Compose Lazy lists & grids](https://developer.android.com/develop/ui/compose/lists)
- [RecyclerView](https://developer.android.com/develop/ui/views/layout/recyclerview)
- [Awesome Android UI](https://github.com/wasabeef/awesome-android-ui)
- [Awesome Compose](https://github.com/jetpack-compose/jetpack-compose-awesome)

---

# 12. Navigation, panneaux et organisation spatiale

## 12.1 Structures de navigation

- Navigation bar : destinations principales, petit nombre d'entrées.
- Navigation rail : destinations persistantes sur largeur moyenne.
- Navigation drawer : navigation plus longue.
- Top app bar : titre, actions globales.
- Bottom app bar : actions liées à la vue.
- Tab row : sous-sections d'une même destination.
- Split pane : liste + détail.
- Side inspector : propriétés contextuelles.
- Command palette : recherche et commandes clavier.
- Context menu : actions sur l'élément ciblé.
- Floating toolbar : outils contextuels proches de la sélection.

## 12.2 Compose : panneau latéral

```kotlin
@Composable
fun InspectorPanel(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .widthIn(min = 240.dp, max = 320.dp)
            .fillMaxHeight()
            .background(StudioColors.Surface)
            .border(1.dp, StudioColors.Border)
            .padding(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        content()
    }
}
```

## 12.3 Motif list-detail

- téléphone : navigation vers une page détail ;
- tablette : liste et détail côte à côte ;
- écran large : liste, détail, inspecteur si nécessaire ;
- garder le même modèle d'état pour toutes les tailles.

## 12.4 Drawer / panneau glissant

Un drawer ne doit pas masquer les commandes critiques ou empêcher la fermeture. Prévoir :
- geste de fermeture ;
- bouton de fermeture visible si nécessaire ;
- état de focus ;
- scrim ;
- retour système ;
- largeur max ;
- animation limitée.

---

# 13. Champs, formulaires et saisie

## 13.1 Familles de champs

- filled field ;
- outlined field ;
- search field ;
- inline editable text ;
- numeric input ;
- slider ;
- range slider ;
- segmented input ;
- dropdown ;
- autocomplete ;
- color picker ;
- date/time picker ;
- keyboard shortcut input ;
- token/chip input ;
- multi-line editor.

## 13.2 Compose : champ contrôlé

```kotlin
@Composable
fun StudioTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
```

## 13.3 Slider de réglage

```kotlin
@Composable
fun ParameterSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f))
            Text(
                "%.2f".format(value),
                color = StudioColors.TextSecondary,
                fontFamily = FontFamily.Monospace
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}
```

## 13.4 XML : TextInputLayout

```xml
<com.google.android.material.textfield.TextInputLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="@string/parameter_name"
    app:boxBackgroundMode="outline"
    app:boxCornerRadiusTopStart="12dp"
    app:boxCornerRadiusTopEnd="12dp"
    app:boxCornerRadiusBottomStart="12dp"
    app:boxCornerRadiusBottomEnd="12dp">

    <com.google.android.material.textfield.TextInputEditText
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:inputType="text"
        android:maxLines="1" />
</com.google.android.material.textfield.TextInputLayout>
```

---

# 14. Graphiques, visualisation et données

## 14.1 Motifs de visualisation

- KPI / metric card ;
- line chart ;
- area chart ;
- bar chart ;
- stacked bar ;
- donut / radial progress ;
- sparkline ;
- heatmap ;
- timeline ;
- waveform ;
- histogram ;
- scatter plot ;
- gauge ;
- matrix ;
- data table ;
- status distribution.

## 14.2 Règles

- légende et unités explicites ;
- axe et échelle honnêtes ;
- couleurs non ambiguës ;
- contraste suffisant ;
- valeurs exactes accessibles hors du graphique ;
- animations non trompeuses ;
- ne pas coder une catégorie uniquement par couleur.

## 14.3 Compose : barre de progression personnalisée

```kotlin
@Composable
fun ProgressTrack(progress: Float) {
    val fraction = progress.coerceIn(0f, 1f)
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(StudioColors.Border)
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(StudioColors.Accent, StudioColors.Positive)
                    )
                )
        )
    }
}
```

## 14.4 Librairies de graphiques

- [Vico](https://github.com/patrykandpatrick/vico) : graphiques Compose.
- [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart) : bibliothèque Views historique ; vérifier maintenance et compatibilité.
- [Compose Charts](https://github.com/ehsannarmani/ComposeCharts) : explorer les capacités et l'état du projet.
- [KoalaPlot](https://github.com/KoalaPlot/koalaplot-core) : visualisation Compose Multiplatform.

Ne pas adopter une bibliothèque uniquement parce que son aperçu est séduisant : contrôler accessibilité, performances, licences, maintenance, format des données et personnalisation.

---

# 15. Images, médias et avatars

## 15.1 Traitements visuels

- crop ;
- rounded crop ;
- circular avatar ;
- border mask ;
- gradient scrim ;
- duotone ;
- blur placeholder ;
- parallax hero ;
- image stack ;
- thumbnail grid ;
- waveform / media thumbnail ;
- image with metadata overlay.

## 15.2 Compose : image avec scrim

```kotlin
@Composable
fun ImageHero(
    painter: Painter,
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .height(220.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )
        Text(
            title,
            Modifier.align(Alignment.BottomStart).padding(18.dp),
            color = Color.White,
            style = MaterialTheme.typography.titleLarge
        )
    }
}
```

## 15.3 Chargement d'images

- Coil : [https://github.com/coil-kt/coil](https://github.com/coil-kt/coil)
- Landscapist : [https://github.com/skydoves/landscapist](https://github.com/skydoves/landscapist)
- Glide : [https://github.com/bumptech/glide](https://github.com/bumptech/glide)

---

# 16. Motion design et micro-interactions

## 16.1 Principes

- le mouvement explique un changement d'état ;
- il conserve la continuité spatiale ;
- il respecte le rythme de l'action ;
- il n'empêche pas la lecture ;
- il peut être réduit ou désactivé ;
- il ne doit pas être décoratif partout.

## 16.2 Familles d'animations

- fade ;
- scale ;
- slide ;
- expand/collapse ;
- crossfade ;
- shared element ;
- morphing shape ;
- spring ;
- parallax ;
- shimmer ;
- reveal mask ;
- progress animation ;
- gesture-following;
- haptic feedback ;
- page transition ;
- list item placement.

## 16.3 Compose : apparition

```kotlin
@Composable
fun RevealContent(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + expandVertically(tween(220)),
        exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
    ) {
        content()
    }
}
```

## 16.4 Compose : animation d'état

```kotlin
@Composable
fun AnimatedSelection(selected: Boolean, content: @Composable () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.97f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "selectionScale"
    )
    Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }) {
        content()
    }
}
```

## 16.5 Shared elements

Les transitions d'éléments partagés relient visuellement un élément de la liste à son détail. Utiliser les APIs officielles Compose (`SharedTransitionLayout`, `sharedElement`, `sharedBounds`) en suivant les limites et le mode de navigation concernés.

Références :
- [Shared element transitions](https://developer.android.com/develop/ui/compose/animation/shared-elements)
- [Navigation with shared elements](https://developer.android.com/develop/ui/compose/animation/shared-elements/navigation)
- [Compose animation quick guide](https://developer.android.com/develop/ui/compose/animation/quick-guide)

## 16.6 XML : MotionLayout

MotionLayout permet de décrire des états et transitions de Views via ConstraintSets et MotionScene. Il est adapté aux transitions complexes dans un écran XML.

- [MotionLayout overview](https://developer.android.com/develop/ui/views/animations/motionlayout)
- [ConstraintLayout](https://developer.android.com/develop/ui/views/layout/constraint-layout)

## 16.7 Lottie

Lottie lit les animations JSON exportées depuis After Effects via Bodymovin :
- [Lottie Android](https://github.com/airbnb/lottie-android)
- [Lottie Compose](https://github.com/airbnb/lottie/blob/master/android-compose.md)

À utiliser pour les illustrations animées, états vides, feedbacks et animations de marque. Préférer des animations légères et testées sur appareils modestes.

---

# 17. États, feedback et chargement

## 17.1 États d'interface

- idle ;
- hover ;
- pressed ;
- focused ;
- selected ;
- loading ;
- success ;
- warning ;
- error ;
- empty ;
- offline ;
- permission required ;
- disabled ;
- read-only ;
- syncing ;
- partial failure.

## 17.2 Skeleton loading

Le skeleton doit ressembler à la structure réelle du contenu, pas à une animation aléatoire.

```kotlin
@Composable
fun SkeletonLine(width: Dp, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )
    Box(
        modifier
            .width(width)
            .height(12.dp)
            .clip(CircleShape)
            .background(StudioColors.TextSecondary.copy(alpha = alpha))
    )
}
```

## 17.3 Empty states

Une empty state efficace comprend :
- un titre explicite ;
- une phrase qui explique la situation ;
- une action utile ;
- une illustration uniquement si elle aide ;
- aucune fausse alerte.

## 17.4 Feedback d'action

- micro-animation du contrôle ;
- changement de label ou d'icône ;
- toast/snackbar pour un résultat non bloquant ;
- dialogue uniquement pour une décision importante ;
- confirmation explicite pour les actions destructrices.

---

# 18. Adaptation, densité et responsive

## 18.1 Adapter au contexte

- largeur de fenêtre ;
- orientation ;
- densité ;
- clavier matériel ;
- souris/trackpad ;
- pliable ;
- tablette ;
- écran externe ;
- taille du texte ;
- mode multi-fenêtre.

## 18.2 Règles de mise en page

- utiliser des contraintes plutôt que des tailles absolues partout ;
- éviter de coder la position avec des offsets arbitraires ;
- prévoir des états compacts et étendus ;
- ne pas étirer une liste dense pour remplir artificiellement l'espace ;
- conserver l'alignement des colonnes et des rubans ;
- prévoir le scroll horizontal/vertical sans débordement non contrôlé.

## 18.3 Compose : fenêtre adaptative

```kotlin
@Composable
fun AdaptiveWorkspace(
    compact: @Composable () -> Unit,
    expanded: @Composable RowScope.() -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        if (maxWidth < 700.dp) {
            compact()
        } else {
            Row(Modifier.fillMaxSize(), content = expanded)
        }
    }
}
```

Pour un produit réel, préférer les Window Size Classes et les API adaptatives recommandées plutôt que de multiplier les seuils locaux.

## 18.4 XML : ConstraintLayout

```xml
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <TextView
        android:id="@+id/title"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:text="Workspace"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

</androidx.constraintlayout.widget.ConstraintLayout>
```

---

# 19. Accessibilité, lisibilité et ergonomie

## 19.1 Contraste

Repères WCAG usuels :
- texte courant : 4.5:1 ;
- grand texte : 3:1 ;
- éléments d'interface et graphiques nécessaires : viser au moins 3:1 par rapport aux couleurs adjacentes pertinentes.

Le contraste doit être mesuré, pas estimé à l'œil.

## 19.2 Cibles tactiles

- Android recommande des cibles tactiles d'environ 48dp pour les contrôles interactifs.
- Une icône visuelle peut rester petite si sa zone cliquable est agrandie.
- Ne pas coller des actions indépendantes les unes aux autres.

## 19.3 Semantics Compose

```kotlin
IconButton(
    onClick = onClose,
    modifier = Modifier.semantics {
        contentDescription = "Fermer le panneau"
    }
) {
    Icon(Icons.Default.Close, contentDescription = null)
}
```

## 19.4 Checklist

- [ ] Les contrôles ont un nom accessible.
- [ ] Les états sélectionnés sont annoncés.
- [ ] Le focus clavier est visible.
- [ ] L'ordre de navigation est logique.
- [ ] Les cibles tactiles sont suffisamment grandes.
- [ ] Le contraste est mesuré.
- [ ] Les informations ne dépendent pas uniquement de la couleur.
- [ ] Les animations peuvent être réduites.
- [ ] Le texte peut être agrandi sans casser l'écran.
- [ ] Les images décoratives sont ignorées par les lecteurs d'écran.
- [ ] Les erreurs sont expliquées et associées au champ concerné.

Références :
- [Android accessibility](https://developer.android.com/guide/topics/ui/accessibility)
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)
- [WCAG 2.2](https://www.w3.org/TR/WCAG22/)

---

# 20. Android Views/XML : bibliothèque de snippets

## 20.1 Couleurs

```xml
<!-- res/values/colors.xml -->
<resources>
    <color name="studio_ink">#FF111318</color>
    <color name="studio_canvas">#FF171A21</color>
    <color name="studio_surface">#FF20242D</color>
    <color name="studio_surface_raised">#FF292F3A</color>
    <color name="studio_border">#FF3A424F</color>
    <color name="studio_text_primary">#FFF4F6FA</color>
    <color name="studio_text_secondary">#FFABB4C2</color>
    <color name="studio_accent">#FF8EA7FF</color>
</resources>
```

## 20.2 Style de texte

```xml
<!-- res/values/styles.xml -->
<style name="TextAppearance.Studio.Title">
    <item name="android:fontFamily">sans</item>
    <item name="android:textSize">20sp</item>
    <item name="android:textStyle">bold</item>
    <item name="android:textColor">@color/studio_text_primary</item>
</style>

<style name="TextAppearance.Studio.Body">
    <item name="android:textSize">14sp</item>
    <item name="android:textColor">@color/studio_text_secondary</item>
</style>
```

## 20.3 Fond arrondi

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/studio_surface" />
    <corners android:radius="14dp" />
    <stroke android:width="1dp" android:color="@color/studio_border" />
</shape>
```

## 20.4 Fond gradient

```xml
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <corners android:radius="20dp" />
    <gradient
        android:angle="45"
        android:startColor="#FF26395C"
        android:endColor="#FF51418B" />
</shape>
```

## 20.5 Sélecteur d'état

```xml
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_selected="true">
        <shape>
            <solid android:color="#FF34476B" />
            <corners android:radius="10dp" />
            <stroke android:width="1dp" android:color="#FF8EA7FF" />
        </shape>
    </item>
    <item android:state_pressed="true">
        <shape>
            <solid android:color="#FF303B50" />
            <corners android:radius="10dp" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="#FF20242D" />
            <corners android:radius="10dp" />
        </shape>
    </item>
</selector>
```

## 20.6 Ripple sur forme

```xml
<ripple xmlns:android="http://schemas.android.com/apk/res/android"
    android:color="#338EA7FF">
    <item android:drawable="@drawable/bg_rounded_surface" />
</ripple>
```

## 20.7 Ombre View

```xml
<FrameLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:background="@drawable/bg_rounded_surface"
    android:elevation="6dp"
    android:outlineProvider="background" />
```

## 20.8 MaterialCardView

```xml
<com.google.android.material.card.MaterialCardView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:cardCornerRadius="18dp"
    app:cardElevation="3dp"
    app:strokeWidth="1dp"
    app:strokeColor="@color/studio_border"
    app:cardBackgroundColor="@color/studio_surface" />
```

## 20.9 Chips

```xml
<com.google.android.material.chip.Chip
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Selected"
    android:checkable="true"
    android:checked="true" />
```

## 20.10 TabLayout

```xml
<com.google.android.material.tabs.TabLayout
    android:id="@+id/tabs"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:tabMode="scrollable"
    app:tabIndicatorFullWidth="false" />
```

## 20.11 Bottom sheet

Utiliser `BottomSheetDialog` / `BottomSheetBehavior` du Material Components. Définir explicitement les états expanded, half-expanded et collapsed selon le besoin, et ne pas masquer les actions primaires derrière un geste.

## 20.12 MotionScene : structure minimale

```xml
<MotionScene xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:motion="http://schemas.android.com/apk/res-auto">

    <Transition
        motion:constraintSetStart="@id/start"
        motion:constraintSetEnd="@id/end"
        motion:duration="280">
        <OnSwipe
            motion:touchAnchorId="@id/panel"
            motion:touchAnchorSide="bottom"
            motion:dragDirection="dragUp" />
    </Transition>

    <ConstraintSet android:id="@+id/start">
        <Constraint
            android:id="@id/panel"
            android:layout_width="match_parent"
            android:layout_height="120dp"
            motion:layout_constraintBottom_toBottomOf="parent" />
    </ConstraintSet>

    <ConstraintSet android:id="@+id/end">
        <Constraint
            android:id="@id/panel"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            motion:layout_constraintBottom_toBottomOf="parent" />
    </ConstraintSet>
</MotionScene>
```

Ce fragment illustre la structure MotionScene. Les contraintes du parent et les dimensions réelles doivent être complétées dans le layout XML.

---

# 21. Jetpack Compose : bibliothèque de snippets

## 21.1 Surface sélectionnable

```kotlin
@Composable
fun SelectableSurface(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) StudioColors.SurfaceRaised else StudioColors.Surface
            )
            .border(
                1.dp,
                if (selected) StudioColors.Accent else StudioColors.Border,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
```

## 21.2 Ligne avec icône, titre et action

```kotlin
@Composable
fun SettingsRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = StudioColors.TextSecondary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioColors.TextSecondary
            )
        }
        Icon(Icons.AutoMirrored.Filled.ChevronRight, contentDescription = null)
    }
}
```

## 21.3 Badge

```kotlin
@Composable
fun StatusBadge(label: String, color: Color) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(label, color = color, style = MaterialTheme.typography.labelSmall)
    }
}
```

## 21.4 Divider avec marges

```kotlin
HorizontalDivider(
    modifier = Modifier.padding(horizontal = 12.dp),
    color = StudioColors.Border.copy(alpha = 0.75f),
    thickness = 1.dp
)
```

## 21.5 Bottom sheet

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = StudioColors.Surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            content = content
        )
    }
}
```

Vérifier l'opt-in et la signature dans la version Material 3 du projet.

## 21.6 Dialog

```kotlin
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Confirmer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
```

## 21.7 Tooltip

Utiliser `TooltipBox` et les composants Material 3 pour les aides contextuelles. Les tooltips ne doivent pas être l'unique moyen de découvrir une action importante.

## 21.8 Canvas : anneau de progression

```kotlin
@Composable
fun RingProgress(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val stroke = 10.dp.toPx()
        val inset = stroke / 2
        drawArc(
            color = StudioColors.Border,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        drawArc(
            color = StudioColors.Accent,
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(size.width - stroke, size.height - stroke),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
    }
}
```

## 21.9 DrawWithCache : fond personnalisé

```kotlin
Modifier.drawWithCache {
    val brush = Brush.linearGradient(
        colors = listOf(
            StudioColors.Accent.copy(alpha = 0.28f),
            StudioColors.Surface,
            StudioColors.SurfaceRaised
        ),
        start = Offset.Zero,
        end = Offset(size.width, size.height)
    )
    onDrawBehind {
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(18.dp.toPx())
        )
    }
}
```

## 21.10 Reorderable lists

Pour les listes réordonnables, utiliser une bibliothèque compatible avec la version Compose ou implémenter pointer input + état de déplacement avec gestion explicite du scroll, du hit-testing, du focus et de l'accessibilité. Ne pas simuler un drag-and-drop avec un simple `clickable`.

---

# 22. Bibliothèques et dépendances à explorer

> **Important :** cette liste est une carte de recherche, pas une validation automatique de production. Contrôler le dernier commit, les releases, les issues ouvertes, les licences, les minSdk, les versions Kotlin/Compose et les exemples.

## 22.1 Sources de composants et catalogues

| Projet | Utilité | Lien |
|---|---|---|
| Awesome Android UI | index de composants Views et Compose | https://github.com/wasabeef/awesome-android-ui |
| Awesome Compose | applications et bibliothèques Compose | https://github.com/jetpack-compose/jetpack-compose-awesome |
| Compose Catalog | découverte de composants et librairies | https://www.jetpackcompose.app/compose-catalog |
| Compose Samples | exemples officiels Google | https://github.com/android/compose-samples |
| Android UI Encyclopedia | catalogue XML/Java/Kotlin | https://github.com/Willykez/android-ui-encyclopedia |
| Why Not Compose | playground et exemples d'animations | https://github.com/ImaginativeShohag/Why-Not-Compose |

## 22.2 Glass, blur et effets

| Projet | Technologie / usage | Lien |
|---|---|---|
| Haze | blur et glass pour Compose Multiplatform | https://github.com/chrisbanes/haze |
| BlurView | backdrop blur pour Android Views | https://github.com/Dimezis/BlurView |
| Prismal | glass / refraction OpenGL ES | https://github.com/styropyr0/Prismal |
| Liquid Glass Android | effet liquid glass pour View system | https://github.com/QWEA0/Liquid-Glass-Android |
| Compose Glassmorphism | démonstration de style glass | https://github.com/MRTHAKER/Compose-Glassmorphism |
| xblur-compose | exploration blur Compose | https://github.com/x3rocode/xblur-compose |

## 22.3 Neumorphism et relief

| Projet | Utilité | Lien |
|---|---|---|
| neumorphic-compose | expérimentation neumorphism Compose | https://github.com/curiousnikhil/neumorphic-compose |
| Awesome Android UI | autres composants de relief | https://github.com/wasabeef/awesome-android-ui |

Vérifier les limitations et l'état du projet `neumorphic-compose` : son README historique signale des limites de rendu et un statut alpha à certains moments. Ne pas en faire une dépendance critique sans audit.

## 22.4 Animations

| Projet | Utilité | Lien |
|---|---|---|
| Lottie Android | animation JSON After Effects | https://github.com/airbnb/lottie-android |
| Compose animation docs | APIs natives Compose | https://developer.android.com/develop/ui/compose/animation |
| MotionLayout | animation Views/XML | https://developer.android.com/develop/ui/views/animations/motionlayout |
| Why Not Compose | collection d'animations | https://github.com/ImaginativeShohag/Why-Not-Compose |

## 22.5 Images et rendu média

| Projet | Utilité | Lien |
|---|---|---|
| Coil | chargement d'images Kotlin | https://github.com/coil-kt/coil |
| Landscapist | intégration image Compose | https://github.com/skydoves/landscapist |
| Glide | chargement d'images Views | https://github.com/bumptech/glide |
| ZoomImage | zoom d'image Compose | https://github.com/panpf/zoomimage |

## 22.6 Graphiques et données

| Projet | Utilité | Lien |
|---|---|---|
| Vico | charts Compose | https://github.com/patrykandpatrick/vico |
| MPAndroidChart | charts Android Views | https://github.com/PhilJay/MPAndroidChart |
| KoalaPlot | charts Compose Multiplatform | https://github.com/KoalaPlot/koalaplot-core |

## 22.7 Layouts et composants

| Projet | Utilité | Lien |
|---|---|---|
| ConstraintLayout | layouts complexes Views | https://developer.android.com/develop/ui/views/layout/constraint-layout |
| RecyclerView | listes virtualisées Views | https://developer.android.com/develop/ui/views/layout/recyclerview |
| Material Components Android | composants Views | https://github.com/material-components/material-components-android |
| Compose Material 3 | composants Compose | https://developer.android.com/develop/ui/compose/components |
| Showkase | catalogue de composants Compose | https://github.com/airbnb/Showkase |
| Accompanist | anciennes extensions Compose, vérifier statut | https://github.com/google/accompanist |

## 22.8 3D et rendu avancé

| Projet | Utilité | Lien |
|---|---|---|
| Filament | moteur de rendu 3D temps réel | https://github.com/google/filament |
| SceneView | intégration SceneView / 3D Android | https://github.com/SceneView/sceneview |
| AGSL docs | shaders Android | https://developer.android.com/develop/ui/views/graphics/agsl |
| HypnoticCanvas | shader backgrounds Compose | https://github.com/mikepenz/HypnoticCanvas |

## 22.9 Icônes et typographies

- [Material Symbols](https://fonts.google.com/icons)
- [Google Fonts](https://fonts.google.com/)
- [Phosphor Icons](https://phosphoricons.com/)
- [Lucide](https://lucide.dev/)
- [Tabler Icons](https://tabler.io/icons)

Toujours vérifier les licences des polices et des packs d'icônes.

---

# 23. Galeries, catalogues et dépôts de référence

## 23.1 Android natif et Material

- [Android Design](https://developer.android.com/design)
- [Android UI Gallery](https://developer.android.com/design/ui/mobile)
- [Material 3](https://m3.material.io/)
- [Material Components](https://developer.android.com/design/ui/mobile/guides/components/material-overview)
- [Compose samples](https://github.com/android/compose-samples)
- [Now in Android](https://github.com/android/nowinandroid)

## 23.2 Références de code

- [Awesome Android UI](https://github.com/wasabeef/awesome-android-ui)
- [Awesome Compose](https://github.com/jetpack-compose/jetpack-compose-awesome)
- [Android UI Encyclopedia](https://github.com/Willykez/android-ui-encyclopedia)
- [Why Not Compose](https://github.com/ImaginativeShohag/Why-Not-Compose)
- [Compose Catalog](https://www.jetpackcompose.app/compose-catalog)

## 23.3 Inspiration visuelle

- [Mobbin](https://mobbin.com/) — captures d'écrans d'applications et parcours.
- [Pttrns](https://pttrns.com/) — motifs d'interfaces mobiles.
- [Page Flows](https://pageflows.com/) — parcours et flux d'applications.
- [Dribbble](https://dribbble.com/) — exploration visuelle, à filtrer fortement.
- [Behance](https://www.behance.net/) — études de cas et systèmes graphiques.
- [Awwwards](https://www.awwwards.com/) — direction artistique web, utile pour les surfaces et les compositions.
- [Godly](https://godly.website/) — inspiration web contemporaine.
- [Refero](https://refero.design/) — bibliothèque d'interfaces et de patterns.
- [Figma Community](https://www.figma.com/community) — kits et fichiers de design.

Ces galeries ne sont pas des sources de vérité Android. Elles servent à découvrir des compositions, puis à reconstruire les comportements avec des API natives.

---

# 24. Matrice de sélection technique

| Besoin | Première piste | Alternative / précaution |
|---|---|---|
| composants Android cohérents | Material 3 | thème custom |
| interface nouvelle | Jetpack Compose | Views si contraintes existantes |
| écran XML complexe | ConstraintLayout | Compose interop |
| listes longues | LazyColumn / RecyclerView | pagination et clés stables |
| grille adaptative | LazyVerticalGrid | StaggeredGrid |
| blur du contenu | Modifier.blur | API/clip à vérifier |
| backdrop blur Compose | Haze | vérifier version et plateforme |
| blur Views | BlurView | cible et hiérarchie |
| verre réfractif | Haze Glass / AGSL | fallback sans shader |
| relief doux | draw/cache ou custom modifier | vérifier contraste et rendu |
| animations de composants | Compose Animation | AnimatedVectorDrawable |
| animations de marque | Lottie | poids et performance |
| transition Views | MotionLayout | transitions simples AndroidX |
| 3D réelle | Filament / SceneView | éviter si une illusion suffit |
| charts | Vico | Canvas custom pour cas simples |
| images | Coil | Glide selon stack |
| design system custom | tokens + composants | conserver semantics Material |
| large screens | adaptive layouts | list-detail / panes |

---

# 25. Checklist avant intégration

## Design
- [ ] Le style sert-il le rôle de l'élément ?
- [ ] La hiérarchie est-elle visible sans animation ?
- [ ] Les surfaces ont-elles des niveaux cohérents ?
- [ ] Les bordures, ombres et rayons sont-ils cohérents ?
- [ ] La densité est-elle adaptée à la tâche ?
- [ ] Les rubans restent-ils dans leur conteneur ?
- [ ] Les contenus ne débordent-ils pas ?
- [ ] Les états sélectionnés sont-ils immédiatement identifiables ?

## Technique
- [ ] La bibliothèque est-elle active et maintenue ?
- [ ] La licence permet-elle l'usage prévu ?
- [ ] Le minSdk et les versions Kotlin/Compose sont-ils compatibles ?
- [ ] Les signatures ont-elles été vérifiées dans la version exacte ?
- [ ] Le rendu a-t-il été testé sur appareil réel ?
- [ ] Le scroll et les animations restent-ils fluides ?
- [ ] Les effets GPU ont-ils un fallback ?
- [ ] Les ressources et images sont-elles optimisées ?

## Android
- [ ] Insets et edge-to-edge corrects.
- [ ] Clavier et IME gérés.
- [ ] Retour système géré.
- [ ] Mode sombre et clair vérifiés si supportés.
- [ ] Rotation et tailles de fenêtre testées.
- [ ] Clavier matériel et navigation focus vérifiés.
- [ ] Lecteur d'écran testé.

---

# 26. Glossaire

| Terme | Définition |
|---|---|
| AGSL | Android Graphics Shading Language |
| Backdrop blur | flou appliqué au contenu situé derrière une surface |
| Bento grid | grille de blocs de tailles différentes |
| Blur | flou graphique |
| Elevation | profondeur visuelle d'une surface |
| Extrusion | épaisseur simulée d'un élément |
| Glassmorphism | style translucide avec blur et reflets |
| Gradient | transition progressive entre couleurs |
| Lazy list | liste qui ne compose que les éléments nécessaires |
| Liquid glass | verre simulant réfraction et distorsion |
| Material 3 | système de design Google actuel |
| Mesh gradient | gradient multi-points |
| MotionLayout | système de transition pour Views |
| Neobrutalism | aplats forts, contours et ombres dures |
| Neumorphism | surfaces avec ombres claires et sombres |
| Parallax | déplacement différentiel des couches |
| RuntimeShader | shader compilé et exécuté au runtime Android |
| Scrim | couche de couleur/transparence de protection |
| Shape morphing | transformation animée d'une forme |
| Skeleton | représentation simplifiée d'un contenu en chargement |
| Spatial UI | organisation d'interface fondée sur des couches et relations spatiales |
| Surface | conteneur visuel d'un contenu |
| Tonal elevation | distinction de surface par tonalité |
| View system | système historique Android Views/XML |

---

# 27. Sources et liens directs

## Documentation officielle Android

1. [Android Design — Mobile](https://developer.android.com/design/ui/mobile)
2. [Material Components overview](https://developer.android.com/design/ui/mobile/guides/components/material-overview)
3. [Material Design 3](https://m3.material.io/)
4. [Compose Design Systems](https://developer.android.com/develop/ui/compose/designsystems)
5. [Custom design systems in Compose](https://developer.android.com/develop/ui/compose/designsystems/custom)
6. [Compose components](https://developer.android.com/develop/ui/compose/components)
7. [Compose graphics overview](https://developer.android.com/develop/ui/compose/graphics/draw/overview)
8. [Compose graphics modifiers](https://developer.android.com/develop/ui/compose/graphics/draw/modifiers)
9. [Compose brush and shaders](https://developer.android.com/develop/ui/compose/graphics/draw/brush)
10. [Compose blur overview](https://developer.android.com/develop/ui/compose/graphics/blur/overview)
11. [Compose blur examples](https://developer.android.com/develop/ui/compose/graphics/blur/examples)
12. [Compose lazy lists and grids](https://developer.android.com/develop/ui/compose/lists)
13. [Compose animation](https://developer.android.com/develop/ui/compose/animation)
14. [Shared element transitions](https://developer.android.com/develop/ui/compose/animation/shared-elements)
15. [Navigation shared elements](https://developer.android.com/develop/ui/compose/animation/shared-elements/navigation)
16. [ConstraintLayout Views](https://developer.android.com/develop/ui/views/layout/constraint-layout)
17. [RecyclerView Views](https://developer.android.com/develop/ui/views/layout/recyclerview)
18. [MotionLayout](https://developer.android.com/develop/ui/views/animations/motionlayout)
19. [AGSL](https://developer.android.com/develop/ui/views/graphics/agsl)
20. [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)
21. [Android accessibility](https://developer.android.com/guide/topics/ui/accessibility)
22. [Window size classes](https://developer.android.com/develop/ui/compose/layouts/adaptive)
23. [Compose interop](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis)

## Dépôts de code

24. [android/compose-samples](https://github.com/android/compose-samples)
25. [android/nowinandroid](https://github.com/android/nowinandroid)
26. [wasabeef/awesome-android-ui](https://github.com/wasabeef/awesome-android-ui)
27. [jetpack-compose/jetpack-compose-awesome](https://github.com/jetpack-compose/jetpack-compose-awesome)
28. [Willykez/android-ui-encyclopedia](https://github.com/Willykez/android-ui-encyclopedia)
29. [ImaginativeShohag/Why-Not-Compose](https://github.com/ImaginativeShohag/Why-Not-Compose)
30. [chrisbanes/haze](https://github.com/chrisbanes/haze)
31. [Dimezis/BlurView](https://github.com/Dimezis/BlurView)
32. [curiousnikhil/neumorphic-compose](https://github.com/curiousnikhil/neumorphic-compose)
33. [styropyr0/Prismal](https://github.com/styropyr0/Prismal)
34. [QWEA0/Liquid-Glass-Android](https://github.com/QWEA0/Liquid-Glass-Android)
35. [MRTHAKER/Compose-Glassmorphism](https://github.com/MRTHAKER/Compose-Glassmorphism)
36. [airbnb/lottie-android](https://github.com/airbnb/lottie-android)
37. [coil-kt/coil](https://github.com/coil-kt/coil)
38. [skydoves/landscapist](https://github.com/skydoves/landscapist)
39. [patrykandpatrick/vico](https://github.com/patrykandpatrick/vico)
40. [PhilJay/MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)
41. [google/filament](https://github.com/google/filament)
42. [SceneView/sceneview](https://github.com/SceneView/sceneview)
43. [mikepenz/HypnoticCanvas](https://github.com/mikepenz/HypnoticCanvas)
44. [airbnb/Showkase](https://github.com/airbnb/Showkase)
45. [material-components/material-components-android](https://github.com/material-components/material-components-android)

## Galeries d'inspiration

46. [Mobbin](https://mobbin.com/)
47. [Pttrns](https://pttrns.com/)
48. [Page Flows](https://pageflows.com/)
49. [Dribbble](https://dribbble.com/)
50. [Behance](https://www.behance.net/)
51. [Awwwards](https://www.awwwards.com/)
52. [Godly](https://godly.website/)
53. [Refero](https://refero.design/)
54. [Figma Community](https://www.figma.com/community)
55. [Compose Catalog](https://www.jetpackcompose.app/compose-catalog)

---

## Note de maintenance

Cette bibliothèque doit évoluer avec le code réel du projet. Avant toute intégration, relever la version Kotlin, Compose BOM, Material 3, minSdk, targetSdk et les dépendances déjà présentes. Ne jamais ajouter une seconde bibliothèque pour résoudre un problème déjà couvert par une dépendance existante. Les snippets sont des points de départ documentés, pas une garantie de compilation universelle.
