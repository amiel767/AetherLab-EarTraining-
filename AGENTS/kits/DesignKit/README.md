# EarTraining DesignKit — Jetpack Compose + XML

Bibliothèque de design réutilisable : **228 entrées Compose** (≈ 201 composables publics + 28 modifiers de style) et **103 drawables XML** (dont 16 icônes vectorielles), **47 styles/thèmes**, **11 animations**, 3 layouts d'exemple et 3 vues Android personnalisées.
Styles couverts : verre translucide, **vrai verre dépoli** (flou de l'arrière-plan), neumorphisme (relief / creux), skeuomorphisme (métal brossé, vis, touches 3D), néon, dégradés, semi-3D (tilt, flip, piles de cartes), « liquid glass », holographique.

## ⚠️ État honnête du code
- Écrit **sans pouvoir compiler** (pas de SDK Android dans mon environnement). Les 122 fichiers XML sont vérifiés syntaxiquement ; le Kotlin est vérifié statiquement (accolades, doublons de noms, visibilité entre fichiers) mais **jamais compilé**.
- Prévois quelques petites erreurs à la première build (imports, signatures qui ont bougé entre versions de Compose). Colle-moi l'erreur exacte et on corrige vite.
- Le flou de `GlassPanel` / `GlassCard(blur = true)` marche à partir d'**Android 12 (API 31)** ; en dessous, il retombe sur un verre translucide sans flou.
- Rien n'a été testé sur appareil : les ombres « douces » sont dessinées par couches (pas de `setShadowLayer`), à surveiller côté performance sur de très grandes listes.

## Installation
1. Copie le dossier `designkit/` dans ton projet, puis `include(":designkit")` dans `settings.gradle.kts`.
2. Dans `designkit/build.gradle.kts` (adapte les versions : regarde la dernière sur developer.android.com, le BOM Compose change souvent) :

```kotlin
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")   // Kotlin 2.x
}
android {
    namespace = "com.eartraining.designkit"
    compileSdk = <COMPILE_SDK>
    defaultConfig { minSdk = 26 }
    buildFeatures { compose = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:<VERSION_BOM>"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
}
```
3. Dans ton app : `implementation(project(":designkit"))`. Aucune dépendance Material : tout est en `foundation` + `ui`.

## Démarrage en 30 secondes
```kotlin
setContent { KitShowcase() }        // catalogue vivant : tous les modules, palette changeable
```
```kotlin
setContent {
    KitScreen(KitPalettes.Aurora) {                 // fond + thème + verre dépoli actif
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            GlassCard { KText("Salut", weight = FontWeight.Bold, color = Color.White) }
            KnobNeon(value, { value = it }, label = "GAIN")
            GradientButton("Lancer", { })
        }
    }
}
```
Côté XML : `Theme.Kit` + styles `Widget.Kit.Button.Glass`, `Widget.Kit.Card.Neon`, `Widget.Kit.ProgressBar.Sunset`… (voir `layout/kit_demo.xml`).

## Comment l'adapter (« modelable »)
- **Palettes** : 8 prêtes (`KitPalettes.Midnight/Aurora/Ember/Ocean/Graphite/Mint/Ivory/Sakura`). Crée la tienne avec `KitColors(...)` et passe-la à `KitTheme` / `KitScreen`.
- **Tokens** : `KitSp` (espacements), `KitShapes` (rayons), `KitMotion` (ressorts).
- **Chaque module** expose `color`, `size`, `modifier`, etc. ; les styles se **combinent** : `Modifier.glassSurface().bevel().glow(color)`.
- **Règles de lisibilité** : les composants *verre/néon* sont pensés pour fonds **sombres ou colorés** (texte blanc). Pour les palettes claires (Mint/Ivory/Sakura), privilégie les composants **Neu** (relief) dont le fond doit être de la couleur `surface`.
- Les noms de modules `[Mxxx]` sont dans les commentaires : utile pour dire à ton agent « utilise M087 ».

## Pour ton agent
Ajoute dans ton `.md` d'agent : « Avant de dessiner un composant, cherche-le dans `INDEX.md` ; s'il existe, **réutilise-le** (paramètres, pas de copie). Ne recrée jamais un bouton/knob/slider déjà présent. Utilise `KitSp`/`KitShapes`/`KitPalettes` pour toute valeur. » Combiné à `DESIGN_AGENT.md`, ça évite les valeurs magiques et les placements au hasard.

## Structure
```
designkit/
  src/main/kotlin/com/eartraining/designkit/   Kit*.kt (18 fichiers) + views/KitViews.kt
  src/main/res/                              values, drawable, anim, animator, layout
  src/main/AndroidManifest.xml
INDEX.md                                      liste numérotée de tous les modules
```
