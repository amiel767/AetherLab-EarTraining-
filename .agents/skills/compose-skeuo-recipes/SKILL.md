---
name: compose-skeuo-recipes
triggers: recipes recipe skeuo compose molette dessiner mesuree geom drawscope skeuomorphes measure relief helpers cylindre
description: Helpers Kotlin DrawScope pour dessiner en Compose des composants skeuomorphes précis (cylindre strié, molette, knob, pad, LED, fente) pilotés par une spec mesurée. Utiliser dès qu'un composant a du volume, du relief ou une texture.
---

# Recettes skeuomorphes Compose

## Quand l'utiliser
Tout composant avec volume/texture : molette, slider, knob, bouton relief, pad, LED, écran verre, fente. Pour du flat simple (rectangle uni, texte), pas besoin.

> **Dépôt NewKeys- — kit COMPILÉ et VÉRIFIÉ le 2026-12-06.**
> La source de vérité est `app/src/main/java/com/aetherlab/skeuo/SkeuoKit.kt` (paquet
> `com.aetherlab.skeuo`), pas `assets/SkeuoKit.kt` qui n'en est qu'une copie de transport.
> `:app:compileDebugKotlin` → OK ; rendu comparé à la capture réelle : **VERDICT PASS**
> (`ssim=0.866, dE=3.8, prof=(0.90,0.94), edges=0.79`, stries 8 px des deux côtés).
> Preset mesuré : `PITCH_WHEEL_SPEC`.
>
> **Ce que la boucle a appris (à ne pas réapprendre) :**
> - `ridges` en **2 rectangles par période ne suffit pas** pour une molette nervurée : le profil
>   mesuré est un **pic clair étroit + un creux large**. `ribbedBand` (shader `TileMode.Repeated`,
>   6 stops) fait passer le SSIM de 0.36 à 0.85. Garder `ridges` pour une texture grossière.
> - **Ne pas empiler deux sources de clair** : le stop clair du dégradé de corps ET un reflet large
>   au même endroit donnent une bande à 113 lum au lieu de 55.
> - **Le haut d'un cylindre reçoit un reflet blanc**, pas une ombre noire : `capTopColor`.
> - **Le reflet ne couvre pas toute la hauteur** : `specularStartFrac`/`EndFrac` (0.30–0.70 ici).
> - **Un liseré (`bevel`) clair éclaircit le bord droit** que la référence garde sombre : le laisser
>   à `alpha = 0` quand la référence n'en a pas.
> - Les couleurs de `bodyStops` se lisent en **médiane par colonne** sur la capture, pas dans le code
>   d'origine : le rendu capturé et le `wheelBrush` du source divergent.

## Comment
1. Récupère `spec.json` + `layers.md` (voir `ui-spec-extract`).
2. Utilise `com.aetherlab.skeuo.SkeuoKit` (déjà dans le module, compilé). Ne recopie `assets/SkeuoKit.kt` que pour un autre projet.
3. Crée un `WheelSpec` (ou la spec de ta recette) avec les nombres de la spec. Aucun littéral visuel en dehors de la spec.
4. Appelle le composant ; l'ordre des couches est fixé dans le helper : slot → body → ridges → capShade → specular → bevel → led.
5. Passe à `ui-visual-diff`.

## Règles de dessin
- **Volume = dégradé en travers.** Un cylindre vertical a ses bords sombres et son centre clair. Un corps à couleur uniforme = « chenille ».
- **Stries = 2 traits** par période (highlight puis ombre, ombre plus épaisse), pas un trait unique répété.
- **Creux = ombre interne** à l'intérieur de la fente, côté éclairé opposé à la lumière.
- **Pas de BlurMaskFilter/blur obligatoire** : les couches alpha empilées rendent pareil sur tous les API et en test JVM. N'utilise un blur que si la référence en a un vrai ET que tu peux capturer le rendu.
- **Lumière cohérente** : même direction pour spéculaire, highlights de stries, arête (donnée par `spec.light`).
- **Fractions partout** (`size.width * frac`), pas de `dp` en dur dans le dessin → le composant garde ses proportions à toute taille.
- **Un nouveau helper = une ligne ajoutée dans `references/recipes.md`** avec valeurs de départ et métrique du diff qui le contrôle.

## Recettes
Voir `references/recipes.md` (molette, knob, bouton/pad, écran/verre).
