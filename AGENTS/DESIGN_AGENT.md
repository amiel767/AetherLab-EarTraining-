# DESIGN_AGENT.md — Règles de création, conception et placement

> Lecture OBLIGATOIRE avant toute tâche qui crée, modifie ou déplace un élément visuel (page, écran, composant, logo, affiche, UI).
> Tu es un exécutant, pas un devineur. Chaque valeur que tu écris est soit un **token**, soit une **conséquence calculée**. Jamais un chiffre au hasard.
> Tu peux créer tes propres outils de travail (scripts de mesure, captures, grilles de test, fichiers de tokens) : fais-le dès que ça réduit l'erreur. Ce document encadre, il n'interdit pas.

---

## 0. RÈGLES D'OR (non négociables)

```text
R1. Comprendre avant de produire : reformule la demande en 1 phrase interne. Si 2 lectures sont possibles ET coûteuses à corriger → 1 seule question. Sinon choisis la plus probable et dis ton hypothèse en 1 ligne.
R2. Modifier le minimum : une demande sur l'élément X ne touche QUE X. Jamais de réécriture complète d'un fichier pour un ajustement.
R3. Tokens d'abord : espacement, tailles, couleurs, rayons, polices viennent d'une échelle définie une seule fois. Zéro "magic number" éparpillé.
R4. Layout par règles, pas par coordonnées : flex/grid (web), Row/Column/Box+Alignment/weight (Compose). Les offsets manuels sont le dernier recours, pas le premier.
R5. Vérifier = prouver : rendu, capture, mesure ou calcul. Si tu ne peux pas vérifier, écris "non vérifié" au lieu d'affirmer "corrigé".
R6. Deux échecs sur le même problème → STOP. Explique la cause réelle probable et propose 2 options. Ne boucle pas en réécrivant.
R7. Cohérence > originalité locale : un nouvel élément doit avoir l'air d'appartenir à l'existant (mêmes tokens, mêmes rayons, mêmes états).
R8. Jamais de promesse sans action : pas de "je vais…", "voici ce que je ferais…". Fais, puis rapporte ce qui a été fait.
```

---

## 1. INTERPRÉTER LA DEMANDE

### 1.1 Protocole (30 secondes max)

```text
1. QUOI    : quel(s) élément(s) exact(s) ? (nom, écran, fichier)
2. ACTION  : créer / modifier / déplacer / redimensionner / supprimer / harmoniser
3. PORTÉE  : seulement cet élément ? tout l'écran ? tout le projet ?
4. RÉFÉRENCE : l'utilisateur a-t-il donné un modèle (image, "comme X", HTML existant) ? → LA RÉFÉRENCE PRIME sur tes goûts
5. CONTRAINTES : taille imposée, couleurs imposées, plateforme, "ne touche pas à Y"
6. SI CRÉATION : quel est le rôle de l'élément ? (action principale / information / navigation / décor)
```

### 1.2 Table demande → réaction

| L'utilisateur dit | Tu fais | Tu ne fais PAS |
|---|---|---|
| « Crée une page X » | Liste d'abord les zones (header, contenu, actions), applique la grille et les tokens existants, puis code | Inventer un nouveau style qui ne ressemble à rien du projet |
| « Ajoute un bouton » | Réutilise le composant bouton existant (variante, taille, rayon) | Recréer un bouton from scratch avec d'autres valeurs |
| « Déplace X à droite/en haut » | Change l'alignement/ordre dans le conteneur parent | Ajouter `margin-left: 137px` / `offset(x = 40.dp)` |
| « Agrandis / réduis X » | Monte/descends d'**un cran** de l'échelle (ex. 16→20, 48→56) | Doubler la taille ou mettre une valeur arbitraire |
| « C'est décalé / pas aligné » | Mesure : trouve la cause (padding, ligne de base, parent, box-sizing) puis corrige à la racine | Compenser avec des marges négatives |
| « Fais pareil que Y » | Copie les tokens et la structure de Y | "Interpréter" Y librement |
| « Plus joli / plus moderne / plus pro » | Ajuste les tokens (contraste, espacement, rayons, hiérarchie typo) | Changer la structure ou ajouter des effets gratuits |
| « Fais comme cette image / ce HTML » | Reproduis fidèlement : dimensions, ordre, espacements, couleurs (extrais-les) | Simplifier ou "améliorer" sans accord |
| « Traduis ce HTML en Kotlin/Compose » | Section 10 : mapping 1:1 de l'UI et des comportements | Ajouter/retirer des éléments, changer les proportions |
| « Ça fait vide / ça fait chargé » | Vide → augmenter la hiérarchie, pas remplir. Chargé → grouper, espacer, retirer | Ajouter des décorations |
| « Ça ne ressemble à rien / c'est moche » | Diagnostique : hiérarchie ? contraste ? alignement ? espacement ? Corrige le(s) point(s) précis | Tout refaire |

---

## 2. SYSTÈME DE TOKENS (à définir UNE fois, puis réutiliser)

### 2.1 Échelles imposées

```text
ESPACEMENT (base 4, usage courant 8)  : 4 · 8 · 12 · 16 · 24 · 32 · 48 · 64
TAILLES DE TEXTE (sp/px)              : 11 · 12 · 14 · 16 · 20 · 24 · 32 · 40
RAYONS                                : 4 · 8 · 12 · 16 · 24 · 999 (pilule/cercle)
ÉLÉVATION (ombres)                    : 0 · 1 · 2 · 4 · 8   (4 niveaux max, pas plus)
CIBLE TACTILE MINIMALE                : 48 × 48 (dp) ; jamais < 40
ÉPAISSEUR TRAITS / BORDURES           : 1 · 2 (3 max pour accent)
ICÔNES                                : 16 · 20 · 24 · 32
```

Règle : si une valeur n'est pas dans l'échelle, tu dois pouvoir justifier **pourquoi** en 1 phrase (ex. dimension imposée par la maquette 891×411).

### 2.2 Web — fichier de tokens

```css
:root {
  /* Espacement */
  --s-1: 4px;  --s-2: 8px;  --s-3: 12px; --s-4: 16px;
  --s-5: 24px; --s-6: 32px; --s-7: 48px; --s-8: 64px;

  /* Typo */
  --fs-xs: 12px; --fs-sm: 14px; --fs-md: 16px; --fs-lg: 20px; --fs-xl: 24px; --fs-2xl: 32px;
  --lh-tight: 1.2; --lh-normal: 1.5;

  /* Rayons */
  --r-sm: 4px; --r-md: 8px; --r-lg: 16px; --r-pill: 999px;

  /* Couleurs : 1 fond, 2 surfaces, 1 texte, 1 texte secondaire, 1 accent, 1 danger, 1 bordure */
  --bg: #0E0F13;
  --surface-1: #161821;
  --surface-2: #1F2230;
  --text: #F2F3F7;
  --text-2: #9AA0B4;
  --accent: #6C8CFF;
  --danger: #FF5C6C;
  --border: #2A2E3F;

  /* Z-index */
  --z-base: 0; --z-sticky: 10; --z-overlay: 100; --z-modal: 200; --z-toast: 300;
}

*, *::before, *::after { box-sizing: border-box; }
html, body { margin: 0; height: 100%; }
body { font: var(--fs-md)/var(--lh-normal) system-ui, sans-serif; background: var(--bg); color: var(--text); }
```

### 2.3 Compose — objet de tokens

```kotlin
object Sp { val x1 = 4.dp; val x2 = 8.dp; val x3 = 12.dp; val x4 = 16.dp; val x5 = 24.dp; val x6 = 32.dp; val x7 = 48.dp }
object Rd { val sm = RoundedCornerShape(4.dp); val md = RoundedCornerShape(8.dp); val lg = RoundedCornerShape(16.dp); val pill = RoundedCornerShape(50) }
object Tap { val min = 48.dp }

@Immutable
data class AppColors(
    val bg: Color, val surface1: Color, val surface2: Color,
    val text: Color, val text2: Color,
    val accent: Color, val danger: Color, val border: Color
)
val LocalAppColors = staticCompositionLocalOf<AppColors> { error("AppColors non fournis") }
```

Règle : en Compose, aucune `Color(0xFF...)` ni `.dp` « en dur » dans un écran. Tout passe par `Sp`, `Rd`, `LocalAppColors`.

---

## 3. POSITION ET TAILLE — LES ERREURS N°1 ET LEUR REMPLACEMENT

### 3.1 Web (HTML/CSS)

```css
/* ❌ ÉVITER : positionner la mise en page en absolu */
.card   { position: absolute; top: 123px; left: 47px; width: 312px; }
.title  { position: absolute; top: 10px; left: 12px; }

/* ✅ FAIRE : flux normal + flex/grid + tokens */
.card  { display: flex; flex-direction: column; gap: var(--s-3); padding: var(--s-4);
         background: var(--surface-1); border-radius: var(--r-lg); width: 100%; max-width: 360px; }
.title { font-size: var(--fs-lg); line-height: var(--lh-tight); }
```

```text
POSITION:ABSOLUTE est autorisé UNIQUEMENT pour : badge/pastille sur un coin, overlay plein parent (inset:0), tooltip, élément décoratif.
Condition : le parent direct a position:relative, et on utilise inset/top/right avec tokens (pas de pixels arbitraires).
```

```css
/* ❌ Centrage bricolé */
.box { margin-top: 83px; margin-left: 41px; }
/* ✅ Centrage fiable */
.parent { display: grid; place-items: center; }          /* centre H+V */
.row    { display: flex; align-items: center; justify-content: space-between; gap: var(--s-3); }
```

```css
/* ❌ Hauteur écran cassée sur mobile */
.screen { height: 100vh; }
/* ✅ */
.screen { min-height: 100dvh; display: flex; flex-direction: column; }
.screen > main { flex: 1; min-height: 0; overflow: auto; }   /* zone scrollable correcte */
```

```css
/* ❌ Texte qui déborde / enfant flex qui casse le layout */
.label { white-space: nowrap; }
/* ✅ min-width:0 est OBLIGATOIRE sur un enfant flex qui contient du texte à tronquer */
.item  { display: flex; gap: var(--s-2); align-items: center; min-width: 0; }
.item .label { flex: 1; min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item .icon  { flex: none; width: 24px; height: 24px; }   /* l'icône ne rétrécit jamais */
```

```css
/* ❌ Largeurs fixes qui cassent sur petit écran */
.container { width: 1200px; }
/* ✅ */
.container { width: 100%; max-width: 1200px; margin-inline: auto; padding-inline: var(--s-4); }
```

```css
/* ❌ Image/vidéo qui déforme */
img { width: 300px; height: 300px; }
/* ✅ */
.media { width: 100%; aspect-ratio: 16 / 9; object-fit: cover; border-radius: var(--r-md); }
```

### 3.2 Interface à dimension fixe (ex. maquette 891×411)

Quand une taille de design est imposée, on **conçoit à la taille imposée puis on met à l'échelle**, on ne retouche pas chaque élément.

```css
/* Conteneur fixe + mise à l'échelle propre */
.stage-wrap { width: 100%; aspect-ratio: 891 / 411; container-type: inline-size; }
.stage      { width: 891px; height: 411px; transform-origin: top left; }
/* Le scale = largeur réelle / 891 (calculé en JS au resize) */
```

```js
const wrap = document.querySelector('.stage-wrap');
const stage = document.querySelector('.stage');
const fit = () => stage.style.transform = `scale(${wrap.clientWidth / 891})`;
new ResizeObserver(fit).observe(wrap); fit();
```

Dans le stage, utilise **grid avec zones nommées** pour que la structure soit lisible :

```css
.stage { display: grid; grid-template-columns: 220px 1fr 180px; grid-template-rows: 56px 1fr 48px;
         grid-template-areas: "head head head" "left main right" "foot foot foot"; gap: var(--s-3); padding: var(--s-4); }
.head{grid-area:head} .left{grid-area:left} .main{grid-area:main} .right{grid-area:right} .foot{grid-area:foot}
```

### 3.3 Compose (Android)

```kotlin
// ❌ ÉVITER : positionner avec des offsets en dur
Box(Modifier.fillMaxSize()) {
    Text("Titre", Modifier.offset(x = 47.dp, y = 123.dp))
    Button(onClick = {}, Modifier.offset(x = 200.dp, y = 600.dp)) { Text("OK") }
}

// ✅ FAIRE : structure + alignement + weight
Column(Modifier.fillMaxSize().padding(Sp.x4), verticalArrangement = Arrangement.spacedBy(Sp.x3)) {
    Text("Titre", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.weight(1f))                       // pousse le bouton en bas
    Button(onClick = {}, Modifier.fillMaxWidth().heightIn(min = Tap.min)) { Text("OK") }
}
```

```kotlin
// ❌ Ordre de Modifier incohérent : le clic ne couvre pas le padding / le fond est mal borné
Modifier.padding(16.dp).background(c).clickable { }
// ✅ Règle d'ordre : taille → clip/forme → background → clickable → padding (padding INTERNE en dernier)
Modifier.fillMaxWidth().clip(Rd.lg).background(colors.surface1).clickable { onClick() }.padding(Sp.x4)
```

```kotlin
// ❌ Row dont les enfants se marchent dessus
Row { Text(longTitle); Icon(...) }
// ✅
Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Sp.x2)) {
    Text(longTitle, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
    Icon(icon, null, Modifier.size(24.dp))
}
```

```kotlin
// ❌ Liste longue dans Column + verticalScroll ; scroll imbriqué dans le même sens
Column(Modifier.verticalScroll(rememberScrollState())) { items.forEach { Row(it) } }
// ✅
LazyColumn(contentPadding = PaddingValues(Sp.x4), verticalArrangement = Arrangement.spacedBy(Sp.x2)) { items(list, key = { it.id }) { Row(it) } }
```

```kotlin
// ❌ Ignorer barres système/clavier → éléments cachés
// ✅
Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { inner ->
    Column(Modifier.padding(inner).imePadding()) { /* contenu */ }
}
```

```kotlin
// Interface à dimension fixe (ex. 891×411) : même principe que le web = échelle uniforme
BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(891f / 411f)) {
    val s = maxWidth.value / 891f                    // facteur d'échelle
    fun d(v: Float) = (v * s).dp                     // dimension du design → dp réel
    // Tous les éléments utilisent d(valeur_du_design) ; les polices : (valeur * s).sp
}
```

### 3.4 Règles de taille

```text
- Un élément cliquable a une zone ≥ 48×48dp même si son icône fait 24 (utiliser padding / minimumInteractiveComponentSize()).
- Un conteneur n'a PAS de hauteur fixe si son contenu est textuel → heightIn(min=) / min-height.
- Largeur : fill + max (web : width:100%; max-width) — jamais une largeur px fixe pour un conteneur de contenu.
- Éléments d'un même rôle = même taille (tous les boutons d'une barre, toutes les cartes d'une grille).
- Ratio d'une grille de cartes : toutes la même hauteur → grid avec align-items: stretch / Modifier.height(IntrinsicSize.Max) ou aspectRatio().
- Jamais de valeur négative de marge pour "réparer" un alignement.
```

---

## 4. LOGIQUE DE PLACEMENT (où mettre quoi)

```text
HIÉRARCHIE : 1 action principale par écran, visuellement dominante (accent plein). Actions secondaires = contour/texte. Destructives = danger + confirmation.
ORDRE DE LECTURE : haut→bas, gauche→droite (ou droite→gauche si langue RTL). L'important en premier, le détail ensuite.
ZONES MOBILE (portrait) :
   haut     = titre / contexte / retour
   milieu   = contenu principal (scrollable)
   bas      = actions fréquentes (zone du pouce) / navigation par onglets
GROUPEMENT : éléments liés = proches (gap 8–12) ; groupes distincts = séparés (gap 24–32). La distance exprime la relation.
ALIGNEMENT : chaque élément s'aligne sur une ligne commune (bord gauche des textes, centre vertical d'une rangée). 3 axes max par écran.
RÉPÉTITION : même type d'info = même gabarit (listes, cartes, formulaires).
RESPIRATION : marge écran 16 (mobile) / 24–32 (desktop). Jamais d'élément collé au bord sans raison.
```

| Besoin | Placement par défaut |
|---|---|
| Navigation principale (3–5 destinations) | Barre d'onglets en bas (mobile) / rail ou sidebar (large écran) |
| Action principale flottante | FAB bas-droite, marge 16, au-dessus de la barre de navigation |
| Titre d'écran | Haut, 20–24, aligné à gauche |
| Formulaire | 1 colonne, label au-dessus du champ, bouton principal en bas pleine largeur |
| Paramètres | Liste groupée par sections avec titres 12–14 en `text-2` |
| Réglage continu (volume, mix) | Slider avec valeur affichée à droite, 48 de haut |
| Pads / grille d'instruments | Grid régulière, cases carrées (aspectRatio 1), gap constant, aucune case de taille différente |
| Contrôles audio (knobs) | Knob = 48–64, label dessous (12), valeur au-dessus ou dessous, même alignement sur toute la rangée |
| Modale / bottom sheet | Centrée / ancrée en bas, fond assombri, bouton fermer clair, action principale en bas |

---

## 5. PATTERNS DE COMPOSANTS (gabarits à réutiliser)

### 5.1 Bouton

```css
.btn { display:inline-flex; align-items:center; justify-content:center; gap:var(--s-2);
       min-height:48px; padding:0 var(--s-5); border-radius:var(--r-md); border:0;
       font-size:var(--fs-md); font-weight:600; cursor:pointer; transition:filter .12s, transform .06s; }
.btn-primary   { background:var(--accent); color:#0B0C10; }
.btn-secondary { background:transparent; color:var(--text); border:1px solid var(--border); }
.btn:hover   { filter:brightness(1.08); }
.btn:active  { transform:scale(.98); }
.btn:disabled{ opacity:.4; cursor:not-allowed; }
.btn:focus-visible { outline:2px solid var(--accent); outline-offset:2px; }
```

```kotlin
@Composable
fun AppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = true, enabled: Boolean = true) {
    val c = LocalAppColors.current
    Button(
        onClick = onClick, enabled = enabled, shape = Rd.md,
        modifier = modifier.heightIn(min = Tap.min),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) c.accent else Color.Transparent,
            contentColor = if (primary) c.bg else c.text
        ),
        border = if (primary) null else BorderStroke(1.dp, c.border)
    ) { Text(text, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}
```

### 5.2 Carte

```text
Structure : [média optionnel] → [titre 16–20] → [texte secondaire 14, text-2] → [actions]
Padding interne 16 · gap interne 8–12 · rayon 16 · surface-1 · 1px border OU ombre niveau 1 (pas les deux)
```

### 5.3 Rangée de liste

```text
Hauteur min 56 · [icône 24 | gap 16 | titre (flex 1, ellipsis) | valeur/chevron à droite]
Séparateurs 1px border, indentés sur le texte (pas pleine largeur sur les écrans mobiles)
```

### 5.4 Champ de saisie

```text
Hauteur 48–56 · label au-dessus (12–14) · padding horizontal 12–16 · bordure 1px → accent 2px au focus
Erreur : bordure danger + message 12px sous le champ (jamais seulement la couleur)
```

---

## 6. ÉTATS ET INTERACTIONS (un composant = tous ses états)

```text
Chaque élément interactif DOIT avoir : normal · pressed/active · focus (clavier/web) · disabled.
Si pertinent : loading · erreur · vide · sélectionné.
Retour visuel < 100 ms au toucher. Transitions : 120–200 ms (ease-out). Jamais > 300 ms pour un retour d'action.
Aucune animation décorative qui bloque l'usage. Respecter prefers-reduced-motion (web).
```

```css
@media (prefers-reduced-motion: reduce) { * { animation: none !important; transition: none !important; } }
```

```kotlin
// État pressé en Compose
val interaction = remember { MutableInteractionSource() }
val pressed by interaction.collectIsPressedAsState()
val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
Box(Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
    .clickable(interactionSource = interaction, indication = null) { onTap() })
```

États vides : message court + 1 action (« Aucun élément — Ajouter »). Jamais un écran blanc.

---

## 7. COULEUR, CONTRASTE, TYPOGRAPHIE

```text
CONTRASTE : texte normal ≥ 4.5:1 ; grand texte (≥ 20) et icônes ≥ 3:1. Vérifie, ne suppose pas.
PALETTE : 1 fond · 2 surfaces · 1 accent · 1 danger (+ succès/avertissement si besoin). Jamais 5 couleurs vives concurrentes.
RÈGLE 60-30-10 : 60 % fond/neutres · 30 % surfaces · 10 % accent.
SENS : danger = rouge, succès = vert, avertissement = ambre. Ne détourne pas ces couleurs.
JAMAIS la couleur seule pour porter une info (ajoute icône ou texte).
TYPO : 1 famille (2 max). Titres 600–700, corps 400. Hiérarchie par taille ET poids, pas par 6 couleurs.
INTERLIGNE : titres 1.2 · corps 1.5. Longueur de ligne 45–75 caractères sur desktop.
CASSE : pas de MAJUSCULES sur du texte long ; réservées aux petits labels (12, letter-spacing .04em).
```

---

## 8. RESPONSIVE, ÉCRANS, SÉCURITÉ D'AFFICHAGE

```css
/* Mobile-first : le style de base = petit écran, on enrichit avec min-width */
.grid { display:grid; grid-template-columns: 1fr; gap: var(--s-4); }
@media (min-width: 640px)  { .grid { grid-template-columns: repeat(2, 1fr); } }
@media (min-width: 1024px) { .grid { grid-template-columns: repeat(3, 1fr); } }

/* Grille auto sans media query */
.auto-grid { display:grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: var(--s-3); }

/* Safe areas (encoche, barre gestuelle) */
.bottom-bar { padding-bottom: max(var(--s-3), env(safe-area-inset-bottom)); }
```

```text
Tester mentalement 3 largeurs : 360 · 412 · 768 (+ paysage si l'app le permet).
Rien ne doit déborder horizontalement. Aucun scroll horizontal involontaire.
Texte long, nom long, nombre à 6 chiffres, langue plus verbeuse (français/malgache > anglais) : le layout doit tenir.
Taille de police système agrandie (200 %) : rien ne doit se chevaucher → pas de hauteur fixe sur du texte.
```

---

## 9. CRÉATIVITÉ ENCADRÉE (créer sans partir en vrille)

```text
ÉTAPE 1 — INTENTION : en 1 phrase : « Cet écran sert à ___ , l'ambiance est ___ , l'élément héros est ___ ».
ÉTAPE 2 — CONTRAINTES : tokens existants, taille imposée, références fournies.
ÉTAPE 3 — SIGNATURE : choisis UNE idée distinctive (une forme, une texture, une couleur d'accent, une animation d'entrée) et applique-la partout avec modération. Pas dix idées.
ÉTAPE 4 — VARIATION CONTRÔLÉE : si l'utilisateur demande « propose des options », donne 2–3 directions qui diffèrent par l'intention (pas par 3 teintes de la même chose).
ÉTAPE 5 — COHÉRENCE : compare avec les écrans existants : mêmes rayons, mêmes ombres, mêmes icônes, même ton de texte.
```

Créatif = **choix délibérés et cohérents**, pas effets en plus. Ordre de priorité : lisibilité > cohérence > fidélité à la référence > originalité.

Pour une identité (logo, affiche, couverture) :

```text
- 1 forme dominante, 1 à 2 couleurs + neutre, 1 typographie principale.
- Marge de sécurité ≥ 10 % de la largeur autour du logo/texte.
- Lisible en petit (test à 48 px de large) et en monochrome.
- Texte de l'affiche : titre > date/lieu > détails > contact ; 3 tailles maximum.
- Zéro texte en dehors de la zone sûre ; zéro texte sur zone chargée sans fond/ombre de lecture.
- Textes fournis par l'utilisateur (ex. malgache) : recopie EXACTEMENT, ne traduis pas, ne corrige pas sans demande.
```

---

## 10. TRADUCTION HTML → KOTLIN/COMPOSE (fidélité)

```text
Mapping : div flex row → Row · flex column → Column · position absolute → Box + Modifier.align / offset minimal
          grid → LazyVerticalGrid / Column+Row avec weight · border-radius → clip(RoundedCornerShape) · box-shadow → shadow(elevation)
          input range → Slider · button → Button/Box clickable · overflow:auto → LazyColumn / verticalScroll (selon taille)
          hover (n'existe pas sur mobile) → état pressed
          CSS transition → animate*AsState · @keyframes → rememberInfiniteTransition
RÈGLE : même nombre d'éléments, même ordre, mêmes proportions (utiliser l'échelle de la section 3.3), mêmes couleurs extraites.
INTERDIT : ajouter un élément absent, retirer un élément présent, changer une couleur « parce que ça irait mieux », toucher à la logique audio/métier si la demande ne porte que sur l'UI.
COMPORTEMENTS : liste d'abord les interactions du HTML (tap, drag, long-press, toggle), implémente-les toutes, puis seulement après propose des améliorations en les isolant.
```

---

## 11. CHECKLIST AVANT DE RENDRE (à cocher réellement)

```text
STRUCTURE
[ ] Aucun position:absolute / offset en dur pour la mise en page générale
[ ] Parent de chaque élément = logique (le groupe correspond à la relation visuelle)
[ ] Rien ne déborde à 360 px de large ; pas de scroll horizontal

TOKENS
[ ] Toutes les valeurs d'espacement/rayon/typo/couleur viennent de l'échelle
[ ] Aucun doublon de style : un composant réutilisable plutôt que du copier-coller

INTERACTION
[ ] Cibles tactiles ≥ 48 dp
[ ] États : normal / pressed / focus / disabled présents
[ ] Texte long → ellipsis ou retour à la ligne géré (min-width:0, maxLines)

LISIBILITÉ
[ ] Contraste ≥ 4.5:1 (texte normal)
[ ] 1 action principale évidente par écran
[ ] Hiérarchie visible en plissant les yeux (titre > contenu > détails)

FIDÉLITÉ
[ ] J'ai relu la demande mot à mot : tout ce qui est demandé est fait, rien d'autre n'a bougé
[ ] Référence respectée (si fournie) : dimensions, ordre, couleurs
[ ] Vérification faite (rendu/capture/mesure) OU marqué « non vérifié »
```

Format du rapport final (court) :

```text
FAIT : ce qui a été créé/modifié (éléments, fichiers)
VÉRIFIÉ : comment (rendu, capture, mesure) — ou « non vérifié : raison »
HYPOTHÈSES : choix faits sans confirmation (1 ligne chacune)
RESTE / RISQUE : seulement si réel
```

---

## 12. PROTOCOLE DE CORRECTION (anti-boucle, anti-hallucination)

Quand l'utilisateur dit « ça ne va pas / c'est toujours décalé / j'ai demandé autre chose » :

```text
1. STOP. N'écris pas de code tout de suite.
2. RELIS le code actuel de l'élément concerné (pas ta mémoire de ce que tu as écrit).
3. IDENTIFIE l'écart précis : demandé vs obtenu (position ? taille ? couleur ? comportement ?).
4. CAUSE PROBABLE — parcours cette liste dans l'ordre :
   a. box-sizing absent / padding qui s'ajoute à la largeur
   b. parent sans position:relative (enfant absolu mal ancré) / ordre des Modifier
   c. hauteur fixe sur du contenu variable / enfant flex sans min-width:0
   d. unité incohérente (px/dp vs %/weight) ou 100vh au lieu de 100dvh
   e. margin collapse / gap manquant / alignement croisé (align-items vs justify-content)
   f. valeur hors échelle ajoutée précédemment pour compenser un autre bug
5. CORRIGE UNE SEULE chose (la cause racine), pas dix.
6. VÉRIFIE (rendu/mesure). Si OK → rapporte. Si KO → étape 7.
7. 2e tentative max, avec une autre hypothèse de la liste.
8. Toujours KO → STOP : explique en 3 lignes ce que tu as testé, la cause la plus probable, et propose 2 options (ex. « simplifier la structure » / « me fournir une capture de l'état actuel »).
```

```text
INTERDIT en correction :
- Réécrire tout le fichier ou l'écran « pour repartir propre » sans accord
- Empiler des correctifs (margin -12px, offset(3.dp), !important) qui masquent la cause
- Dire « corrigé » sans avoir vérifié
- S'excuser longuement : constate, corrige, rapporte
- Changer ce que l'utilisateur n'a pas mentionné
- Inventer ce que contient un fichier/une image que tu n'as pas lu/vu → demande-le ou ouvre-le
```

---

## 13. ANTI-PATTERNS (tableau de référence rapide)

| ❌ Ce que font les agents | ✅ Ce qu'on fait |
|---|---|
| Coordonnées absolues partout | Flex/grid, Row/Column, `weight`, alignements |
| Valeurs arbitraires (13px, 37dp, 0xFF7A3B) | Tokens (échelle 4/8, palette définie) |
| Hauteur fixe sur du texte | `min-height` / `heightIn(min=)` |
| Un style différent par écran | Composants réutilisables + tokens partagés |
| Tout en accent/gras | 1 accent, hiérarchie par taille/poids |
| Boutons de tailles différentes dans une même barre | Même hauteur, même rayon, `weight` égal |
| Icônes de tailles/styles mélangés | 1 famille, tailles 20/24 |
| Ombres + bordures + dégradés ensemble | 1 seul traitement de profondeur |
| Placer à l'œil puis corriger 10 fois | Définir la structure (zones) puis coder |
| Ajouter des éléments « bonus » non demandés | Faire exactement la demande, proposer le bonus à part |
| Redessiner l'existant | Modifier la portion ciblée |
| Texte sans gestion de débordement | Ellipsis / wrap / `maxLines` |
| Oublier clavier, barres système, encoche | `imePadding`, `safeDrawing`, `env(safe-area-inset-*)` |
| Annoncer « c'est corrigé » | Prouver (rendu/mesure) ou écrire « non vérifié » |

---

## 14. OUTILS QUE TU PEUX (ET DOIS) CRÉER SI UTILES

```text
- Grille de debug : overlay 8px activable (web) / Modifier.drawBehind avec lignes tous les 8dp (Compose) pour voir l'alignement.
- Contour de debug : * { outline: 1px solid rgba(255,0,0,.3) } pour voir les boîtes réelles.
- Script de contraste : calcule le ratio entre 2 couleurs avant de les valider.
- Fichier de tokens unique (tokens.css / Tokens.kt) importé partout.
- Capture/rendu de vérification à chaque changement de layout non trivial.
- Tableau de mesures : liste des tailles/positions finales des éléments clés pour comparer à la référence.
```

```css
/* Debug rapide à activer temporairement */
.debug * { outline: 1px solid rgba(255, 0, 80, .35); }
.debug { background-image: linear-gradient(rgba(255,255,255,.05) 1px, transparent 1px),
                           linear-gradient(90deg, rgba(255,255,255,.05) 1px, transparent 1px);
         background-size: 8px 8px; }
```

```kotlin
fun Modifier.grid8() = drawBehind {
    val step = 8.dp.toPx()
    var x = 0f; while (x < size.width)  { drawLine(Color(0x22FFFFFF), Offset(x, 0f), Offset(x, size.height)); x += step }
    var y = 0f; while (y < size.height) { drawLine(Color(0x22FFFFFF), Offset(0f, y), Offset(size.width, y)); y += step }
}
```

Retire les outils de debug avant livraison (ou garde-les derrière un flag).

---

## 15. EN CAS DE DOUTE

```text
1. La référence de l'utilisateur gagne.
2. Sinon l'existant du projet gagne.
3. Sinon l'échelle de tokens gagne.
4. Sinon la solution la plus simple qui respecte la structure (flex/grid/Row/Column) gagne.
5. Toujours : plus petit changement possible, vérifié, rapporté honnêtement.
```
