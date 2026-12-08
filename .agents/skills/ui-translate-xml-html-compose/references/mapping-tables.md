# Tables de correspondance

## Unités
| Source | Compose | Note |
|---|---|---|
| `Npx` (CSS, 1x) | `(N*k).dp` | k = largeurCibleDp / largeurSourcePx |
| `Ndp` (XML) | `N.dp` | identique |
| `Nsp` / `font-size: Npx` | `(N*k).sp` | texte → sp |
| `N%` | `fillMaxWidth(N/100f)` ou fraction de `size` | |
| `line-height` | `TextStyle(lineHeight = …sp)` | |
| `letter-spacing: Nem` | `letterSpacing = N.em` | |

## Couleurs
| Source | Compose |
|---|---|
| `#RRGGBB` | `Color(0xFFRRGGBB)` |
| `#RRGGBBAA` (CSS) | `Color(0xAARRGGBB)` ← l'alpha passe DEVANT |
| `rgba(r,g,b,a)` | `Color(red=r/255f, green=g/255f, blue=b/255f, alpha=a)` |
| `opacity: a` | `Modifier.alpha(a)` (ou `graphicsLayer { alpha = a }`) |

## Formes
| Source | Compose |
|---|---|
| `border-radius: R` / `<corners android:radius>` | `RoundedCornerShape(R*k .dp)` |
| `border: W solid C` / `<stroke>` | `Modifier.border(W*k .dp, C, shape)` ou `Stroke(width)` dans Canvas |
| hairline 1px device | `Stroke(width = 1f)` en Canvas (pixels device) |
| `overflow: hidden` + radius | `Modifier.clip(shape)` |

## Dégradés
CSS `linear-gradient(θ, stops…)` — θ en degrés, 0° = vers le haut, sens horaire.
```kotlin
fun cssLinear(angleDeg: Float, size: Size, vararg stops: Pair<Float, Color>): Brush {
    val t = Math.toRadians(angleDeg.toDouble())
    val dx = Math.sin(t).toFloat(); val dy = (-Math.cos(t)).toFloat()      // vecteur direction, y vers le bas
    val len = Math.abs(size.width * dx) + Math.abs(size.height * dy)       // longueur de la ligne de dégradé (spec CSS)
    val c = Offset(size.width / 2f, size.height / 2f)
    return Brush.linearGradient(*stops, start = c - Offset(dx, dy) * (len / 2f), end = c + Offset(dx, dy) * (len / 2f))
}
```
Cas courants : `180deg` = `Brush.verticalGradient` (haut→bas) ; `90deg` = `Brush.horizontalGradient` (gauche→droite).

XML `<gradient android:angle>` : 0 = gauche→droite, 90 = bas→haut, 180 = droite→gauche, 270 = haut→bas (multiples de 45).
`type="radial"` → `Brush.radialGradient(center, radius)` ; `type="sweep"` → `Brush.sweepGradient(center)`.
Stops : toujours passer des `colorStops` explicites (0f to a, 1f to b) pour garder les positions du source.

### Rayon d'un dégradé radial : `farthest-corner` par défaut (mesuré 2026-12-06)
`radial-gradient(circle at X% Y%, …)` sans taille explicite vaut `farthest-corner` : le rayon
va du centre au **coin le plus éloigné de la boîte**, pas au bord de la forme dessinée. Un capuchon
116×116 avec `circle at 38% 30%` a donc un rayon de **108 px** alors que sa forme fait r=58 px.
Passer `radius = 58` fait arriver les stops sombres trop tôt : le rendu sort **8 à 12 lum trop
sombre** (mesuré : SSIM −0,005, corrélation de profil vertical 0,86 → 0,73).
```kotlin
fun farthestCorner(w: Float, h: Float, cx: Float, cy: Float): Float =
    maxOf(hypot(cx, cy), hypot(w - cx, cy), hypot(cx, h - cy), hypot(w - cx, h - cy))
```
`ellipse` projette `farthest-corner` séparément sur les deux axes ; approximation acceptable :
`drawOval` + `Brush.radialGradient(radius = farthestCorner(...))`.
Correctif mesuré (même dessin, seul le rayon change) : 69,6 → 108,4 fait passer
SSIM 0,916 → **0,951**, ΔE 3,7 → **2,2**, profil 0,91 → **0,98**.

### `conic-gradient` : deux décalages, pas un (mesuré 2026-12-06)
CSS `conic-gradient(from Adeg, …)` : 0° en **haut (12 h)**, sens horaire.
Compose `drawArc(startAngle = …)` : 0° à **3 h**, sens horaire. Donc `startAngle = A − 90`.
`Brush.sweepGradient` démarre lui aussi à 3 h : il faut l'envelopper dans `rotate(A − 90)`, sinon
le dégradé tourne avec l'angle et les couleurs ne tombent plus sur l'arc.
```kotlin
rotate(cssFrom - 90f, center) {
    drawArc(Brush.sweepGradient(listOf(hot, warm, Color.Transparent)), 0f, sweep, false, tl, sz,
            style = Stroke(width))
}
```
Coût de l'erreur mesuré (même dessin, seul l'angle change) : SSIM 0,875 → 0,859,
profil vertical 0,87 → 0,55, contours 0,54 → 0,48.

### `repeating-conic-gradient` : la période est le cercle entier (mesuré 2026-12-06)
`repeating-conic-gradient(from A, c 0 1.1deg, transparent 1.1deg 10deg)` répète tous les 10° sur
**360°**, pas sur l'arc visible. Répartir N traits sur 240° (`step = 240/N`) décale chaque
graduation : mesuré par échantillonnage de l'anneau, la référence donne 9,5 / 19,5 / … / 60 / 90,5
et la sortie 60 / 66,5 / 80 / 86,5 (pas de 6,67° au lieu de 10°). Coût : SSIM −0,007 — le seul
niveau de l'échelle qui régresse — et MAE de l'anneau 17,6. Correctif `step = 360/N` : +0,015 SSIM,
contours 0,87 → 0,91, MAE 13,8.

### Le creux vient du `inset box-shadow`, pas du dégradé (mesuré 2026-12-06)
Sur un puits de 124 px, remplacer un aplat par un `radial-gradient` à 3 stops ne change **rien**
(ΔSSIM −0,001) : c'est l'ombre interne (`inset 0 5px 12px rgba(0,0,0,.9)`) qui porte la lecture.
Traduction : `clipPath(cercle) { drawRect(Brush.verticalGradient(noir .9 → transparent), 0, ~26 px) }`.

### Grain `feTurbulence` : pas d'équivalent, et M018 n'est pas le même bruit (mesuré 2026-12-06)
`M018 Modifier.noise` du kit (700 points blancs 1,2 dp, alpha .06) **n'est pas** `feTurbulence` :
l'ajouter coûte SSIM −0,005 et contours −0,01 (0,896 → 0,901 en le retirant). Si la référence a du
grain SVG, le déclarer non traduisible, ou mesurer l'écart — jamais l'annoncer fidèle sans mesure.

## Ombres
| Source | Compose |
|---|---|
| `box-shadow: x y blur spread color` (externe) | Canvas : dessiner un `drawRoundRect` décalé (x,y) et agrandi de `spread`, en 3–5 couches d'alpha décroissant pour simuler le flou (rendu identique partout). Ou `BlurMaskFilter` via `Paint().asFrameworkPaint()` : sigma CSS = blur/2 ; rayon Skia ≈ (sigma − 0.5)/0.57735 — formule à valider visuellement, et fiable surtout API 28+. |
| `box-shadow: inset …` | couches alpha à l'intérieur (voir `slotLayer`) |
| `android:elevation` / Material | `Modifier.shadow(elevation, shape)` — c'est l'ombre Material, pas un `box-shadow` |
| `text-shadow` | `TextStyle(shadow = Shadow(color, offset, blurRadius))` |

Mesuré 2026-12-06 : sur un potard 180×220, ajouter une ombre portée et une ombre interne
approximée n'a changé **aucune** métrique (ΔSSIM 0,000). Une ombre se mesure ou se déclare
non mesurable — ne pas la présenter comme un gain de fidélité.

## Mise en page
| Source | Compose |
|---|---|
| `display:flex; flex-direction:row/column` | `Row` / `Column` |
| `gap: N` | `Arrangement.spacedBy((N*k).dp)` |
| `justify-content` / `align-items` | `horizontalArrangement` / `verticalAlignment` (et inversement en Column) |
| `position:absolute; left/top` | `Box` + `Modifier.offset(x = …, y = …)` ou `align` ; en fractions : `Layout`/`BoxWithConstraints` |
| `LinearLayout`/`FrameLayout`/`ConstraintLayout` | `Row`·`Column` / `Box` / `ConstraintLayout` (compose) |
| `z-index` / ordre `FrameLayout` | ordre d'appel dans `Box` (dernier = dessus) |

## Filtres et mélange
| Source | Compose | Réserve |
|---|---|---|
| `filter: blur(Npx)` | `Modifier.blur(…dp)` | rendu réel seulement sur API récentes (31+) ; sinon ignoré → le dire |
| `mix-blend-mode` | `BlendMode` dans un `drawWithContent` + `graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)` | |
| Vector drawable `pathData` | `PathParser().parsePathString(data).toPath()` | `androidx.compose.ui.graphics.vector.PathParser` |

## XML layer-list
Premier `<item>` = dessous. En Compose : une couche de `drawBehind`/`Canvas` par item, dans le même ordre, avec les mêmes `inset`/`left/top/right/bottom` convertis en dp.
