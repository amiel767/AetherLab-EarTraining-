# Produire `out.png` depuis Compose

Choisis UNE méthode. Vérifie les versions actuelles des plugins avant d'écrire les numéros (non figés ici volontairement).

## A. Roborazzi (rendu JVM, rapide, sans émulateur)
Plugin Gradle : `io.github.takahirom.roborazzi`. Dépendances de test : `roborazzi`, `roborazzi-compose`, Robolectric, `androidx.compose.ui:ui-test-junit4`.
```kotlin
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)   // indispensable pour un rendu graphique fidèle (dégradés, blur)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class WheelShot {
  @get:Rule val rule = createComposeRule()
  @Test fun wheel() {
    rule.setContent { Box(Modifier.background(Color(0xFF1A2230)).padding(8.dp)) { SkeuoWheel(NI_WHEEL, Modifier.height(320.dp)) } }
    rule.onRoot().captureRoboImage("work/wheel/out.png")
  }
}
```
Commande : `./gradlew recordRoborazziDebug` (ou la tâche équivalente de ta version).

## B. Paparazzi (rendu layoutlib)
Plugin : `app.cash.paparazzi`.
```kotlin
class WheelShot { @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)
  @Test fun wheel() = paparazzi.snapshot { SkeuoWheel(NI_WHEEL, Modifier.height(320.dp)) } }
```
Commande : `./gradlew recordPaparazziDebug`. Limite : certains effets (BlurMaskFilter, RenderEffect) rendent différemment de l'appareil → préfère A ou C pour du skeuo fin.

## C. Appareil/émulateur (référence réelle)
Affiche le composant plein écran sur fond uni dans une Activity de debug (ou un `@Preview` lancé), puis :
```
adb exec-out screencap -p > work/wheel/screen.png
python scripts/visual_diff.py ref.png work/wheel/screen.png --out-crop x,y,w,h
```
Le plus fidèle ; nécessite de connaître le rectangle du composant (calcule-le : dp × densité).

## Règles communes
- Fond de capture = fond de la référence (utilise `spec.json.background_hex`).
- Densité fixe (xxhdpi=3x) pour que 1 dp = 3 px : note-la dans le journal.
- Si aucune méthode n'est utilisable dans l'environnement de l'agent : il doit le dire et livrer en « non vérifié ».
