# Clip before border, rectangular overlays, 3D hit-testing, shimmer blend

Cinq pieges mesures sur `app/src/main/java/com/eartraining/designkit/` (2026-12-07). Aucun
n'etait couvert par les references existantes ; chacun a un correctif d'une ligne.

## Trap 1 — `clip(shape)` avant `border(w, brush, shape)` rogne la moitie du trait

`KitModifiers.kt:44-49` :

```kotlin
.clip(shape)
.drawBehind { /* sheen */ }
.border(1.dp, Brush.linearGradient(...), shape)
```

`Modifier.border` dessine **sur le contour**, moitie dedans, moitie dehors. Le `clip`
place avant coupe la moitie exterieure : la bordure visible fait **0,5 dp** au lieu de 1.
Symptome : une bordure « fine » qui disparait sur les coins et reste lisible sur les
segments droits.

Correctif : dessiner le trait a l'interieur.

```kotlin
.drawWithContent {
    drawContent()
    val w = 1.dp.toPx()
    drawRoundRect(brush, topLeft = Offset(w / 2, w / 2),
                  size = Size(size.width - w, size.height - w),
                  style = Stroke(w), cornerRadius = CornerRadius(r - w / 2))
}
```

## Trap 2 — un degrade qui s'eteint vers `Color.Transparent` s'eteint vers le NOIR

`Color.Transparent` vaut `rgba(0,0,0,0)`. Un sheen blanc a 14 % qui « s'eteint » passe donc
par du gris, pas par du blanc invisible. Mesure : `KitModifiers.kt:47,120,126,166,260,279`
(6 sites). Sur surface claire, le bord du reflet est sale.

Correctif : la meme couleur a alpha 0.

```kotlin
Brush.verticalGradient(listOf(Color.White.copy(alpha = .14f), Color.White.copy(alpha = 0f)))
```

## Trap 3 — un overlay rectangulaire sur une forme arrondie couvre les coins

`KitModifiers.kt:258-271` : `specular` et `diagonalSheen` dessinent un `drawRect` /
parallelogramme sur toute la boite, sans `shape`. Sur une carte a coins arrondis, le reflet
deborde dans le coin transparent.

Correctif : passer la `shape` et dessiner avec `drawRoundRect`, ou `clipPath(shape)` dans
le `drawWithContent` de l'overlay.

## Trap 4 — `graphicsLayer { rotationX/rotationY }` et le hit-test

`KitModifiers.kt:191-211` (`tilt3D`) : la couche est projetee en 3D, mais `pointerInput`
lit les positions **non transformees**. Le doigt ne « suit » pas la surface inclinee :
l'effet se declenche a cote sur les bords.

Correctif : garder la zone de hit sur les bornes non transformees et calculer l'angle a
partir de la position normalisee dans ces bornes (ne pas tenter d'inverser la matrice) ;
ou appliquer le tilt a un enfant et laisser le parent gerer le geste.

## Trap 5 — `Offscreen` + `SrcAtop` sur une base semi-transparente rend le shimmer invisible

`KitEffects.kt:90` + `KitModifiers.kt:161-167` :

```kotlin
Box(modifier.clip(shape).background(Kit.colors.onSurface.a(0.09f)).shimmer())
// shimmer : CompositingStrategy.Offscreen + BlendMode.SrcAtop
```

`SrcAtop` multiplie par l'alpha de destination : avec une base a 9 %, le balayage est
multiplie par 0,09 et devient quasi nul. La base solide est **load-bearing**.

Correctif : base opaque (teinte de surface pleine, ou `alpha = .18f` minimum) avant
d'appliquer le shimmer ; garder `Offscreen` seulement pour le masque du balayage.
