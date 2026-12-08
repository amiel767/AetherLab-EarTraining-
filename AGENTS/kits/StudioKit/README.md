# StudioKit — kit n°2 (Jetpack Compose + XML)

Complément du premier kit (`designkit`) : **138 entrées** (≈ 116 composables publics + 7 modifiers) et **41 drawables XML** (7 icônes), 30 styles/thèmes, 7 animations, 1 vue Android.
Contenu : fenêtres d'instrument modelables · système d'**identité** · cartes · listes · menus déroulants fluides · puces · cases · **19 compteurs audio optimisés** · **18 animations de téléchargement** · **moteur 3D** pour n'importe quelle forme.

## ⚠️ État honnête du code
- Écrit **sans pouvoir compiler** (pas de SDK Android ici). XML : 53 fichiers validés syntaxiquement. Kotlin : vérifié statiquement (accolades, doublons, visibilité, aucune utilisation de symboles internes du kit 1) mais **jamais compilé ni testé sur appareil**. Prévois quelques erreurs à la première build (imports, signatures qui bougent selon la version de Compose) : colle-moi l'erreur exacte.
- Le moteur 3D est un **rendu logiciel** (algorithme du peintre) : parfait pour objets fermés/convexes (boutons, knobs, logos extrudés, formes de révolution), artefacts possibles sur formes concaves très imbriquées ou objets qui s'interpénètrent. Ce n'est pas un moteur PBR : pour des modèles lourds, utilise Filament / SceneView.
- Les compteurs sont conçus pour la fluidité (voir plus bas) mais je n'ai pas pu les profiler : mesure avec Macrobenchmark / Layout Inspector sur ton appareil cible.

## Installation
1. `designkit/` (kit 1) + `studiokit/` dans ton projet ; `include(":designkit", ":studiokit")`.
2. `studiokit/build.gradle.kts` : mêmes plugins/dépendances que le kit 1 (versions à vérifier sur developer.android.com), plus :
```kotlin
dependencies { api(project(":designkit")) }   // le kit 2 réutilise tokens, KText, modifiers et knobs du kit 1
android { namespace = "com.eartraining.studiokit" }
```
`PathParser` (SVG → Path) est dans `androidx.compose.ui:ui-graphics`.

## Démarrage
```kotlin
setContent { StudioShowcase() }   // catalogue vivant + éditeur d'identité
```
```kotlin
InstrumentTheme(Identities.AnalogConsole) {            // 1 identité = tout l'aspect
    InstrumentWindow("AETHER PAD", power = on, onPower = { on = !on }) {
        PresetBar("Warm Pad", onPrev, onNext, index = 0)
        ModuleSection("FILTER") { IdKnob(cutoff, { cutoff = it }, label = "CUTOFF") }   // knob selon l'identité
    }
}
```
Une identité (`InstrumentIdentity`) pilote : surface (verre, relief, métal, carbone, plat, néon, bois), coins, relief, lueur, grain, knob, skin de VU, police, casse, vis. Modifie n'importe quel champ avec `.copy(...)` ou l'`IdentityEditor`. Côté XML : applique `ThemeOverlay.Studio.Console / Neon / Wood / Carbon / Neu / Flat` (les drawables utilisent `?attr/studio_*`).

## Compteurs : comment ils restent fluides (références vérifiées)
- **Balistiques réelles** : VU = 300 ms pour atteindre 99 % (montée et descente, échelle −20…+3) ; PPM EBU/DIN = attaque 10 ms, retombée ≈ 20 dB en 1,5 s ; PPM BBC ≈ 24 dB en 2,8 s ; crête vraie = attaque instantanée + maintien. Presets : `Ballistics.Vu / PpmEbu / PpmBbc / Peak / Fast / Smooth / Spectrum` ou ta propre `Ballistics(...)`.
- **Zéro recomposition** : l'état animé vit dans `MeterBank` et n'est lu que dans la phase de dessin (principe « defer reads » de la doc Android).
- **2 couches par compteur** : fond/graduations/texte en cache GPU + couche dynamique minimale. Segments éteints, plaques, ticks : dessinés une seule fois.
- **Veille automatique** : sans signal, la boucle passe à ≈ 15 Hz.
- **Usage** : `val bank = rememberMeterBank(2, Ballistics.Vu) { ch -> engine.peak(ch) }` puis `NeedleVuMeter(bank, Modifier.fillMaxWidth())`. Donne toujours une **taille** au compteur (`height`, `size` ou `aspectRatio`).
- Zones de couleur de `LedStyle` réglables (vert/jaune/rouge, seuils) ; conventions DAW variables (OBS, K-Meter…), donc tout est paramétrable.

## Téléchargements
Machine d'états `Idle → Queued → Downloading ⇄ Paused → Verifying → Done | Error` (patterns observés : forme du bouton qui change, anneau + stop, succès avec éclat, secousse sur erreur). `LocalReducedMotion` désactive les animations infinies. `rememberDlSimulator()` pour tester sans réseau.

## 3D
`Meshes3D` : box, prism, pyramid, cylinder, cone, sphere, torus, capsule, **lathe** (révolution d'un profil), **extrude** (tout polygone), **extrudePath** (tout `Path`, ou tracé SVG via `pathFromSvg`), `parseObj`, + polygones prêts (étoile, cœur, engrenage, rectangle arrondi…). `Mesh3D` se combine avec `+`, se déforme (`scaled`, `rotated`, `translated`, `fitted`). Matières : couleur, alpha (verre), spéculaire, émission, arêtes. `Model3DView` : glisser pour tourner (inertie), rotation auto, ombre de contact.

## Structure
```
studiokit/src/main/kotlin/com/eartraining/studiokit/  Studio*.kt (10 fichiers) + views/StudioMeterView.kt
studiokit/src/main/res/                            values, drawable, anim, animator, layout
INDEX.md                                            liste numérotée de tous les modules
```
