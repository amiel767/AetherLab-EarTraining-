# INDEX — StudioKit

138 entrées numérotées `[Sxxx]` dans le code (certaines regroupent plusieurs variantes).


## Identité d'instrument (thème, surfaces, composants « Id* », éditeur) — `StudioIdentity.kt`

- **S001** InstrumentIdentity — carte d'identité complète (surface, couleurs, coins, relief, lueur, grain, knobs, compteurs, police, vis…)
- **S002** Identities — 8 identités prêtes (EarTraining, Analog Console, Neon Synth, Vintage Wood, Carbon Pro, Soft Neu, Flat Minimal, Ocean Glass)
- **S003** InstrumentTheme — applique une identité à tout l'arbre (et aux composants du kit 1 via KitTheme)
- **S004** IdText — texte qui suit la police, la casse et l'espacement de l'identité
- **S005** Modifier.woodGrain — placage bois (dégradé + veines ondulées)
- **S006** Modifier.identitySurface — la surface de l'identité (verre / relief / métal / carbone / plat / néon / bois) ; level = imbrication
- **S007** Modifier.identityInset — creux / écran encastré (LCD, afficheur de preset)
- **S008** Modifier.identityScrews — vis aux quatre coins si l'identité les demande
- **S009** IdKnob — knob qui change de style selon l'identité (Arc / Néon / Skeuo / Verre / Neu)
- **S010** IdSlider — slider horizontal selon l'identité
- **S011** IdFader — fader vertical aux couleurs de l'identité
- **S012** IdSwitch — interrupteur selon l'identité
- **S013** IdButton — bouton selon l'identité
- **S014** IdLed — voyant aux couleurs de l'identité
- **S015** IdentityEditor — éditeur d'identité en direct (surface, coins, relief, lueur, grain, teinte, knob, police, vis)

## Compteurs audio ultra optimisés (moteur + 19 variantes) — `StudioMeters.kt`

- **S016** MeterScale — échelle d'affichage (dB avec plancher/plafond, ou linéaire) : VU −20…+3, Db60, Db48, Db90, Linear
- **S017** MeterBank — moteur : N canaux, balistique (VU/PPM/Peak/custom), crêtes avec maintien, état lisible en phase de dessin
- **S018** rememberMeterBank — crée le MeterBank et sa boucle d'images (veille à 15 Hz si silence). source(canal) → amplitude linéaire 0..1
- **S019** SmoothValue + rememberSmoothValue — valeur signée lissée (corrélation, LUFS) lisible en phase de dessin
- **S020** rememberFakeAudio / fakeSpectrumSource — signal de démo sans état (aucune recomposition) : kicks, bruit, canaux décalés
- **S021** NeedleVuMeter — VU à aiguille (5 skins : Vintage, Dark, Amber rétro-éclairé, Neon, Studio), échelle −20…+3, lampe de crête
- **S022** StereoNeedleVu — deux VU côte à côte (canaux 0 et 1 du même MeterBank)
- **S023** LedBarMeter — barre à LED segmentées dessinée en UN seul Canvas (segments éteints en couche statique), crête maintenue
- **S024** GradientBarMeter — barre continue à dégradé vert→jaune→rouge, graduations dB, trait de crête, halo (horizontal ou vertical)
- **S025** GlassTubeMeter — tube de verre vertical rempli de liquide lumineux (ménisque, reflet, crête)
- **S026** ArcRingMeter — anneau de niveau (270°) à dégradé conique, bout lumineux, crête, lecture dB au centre
- **S027** SpeedoMeter — jauge demi-cercle façon compteur : cadran gradué, aiguille lumineuse, lecture numérique
- **S028** LcdBarMeter — barre LCD (segments fantômes + segments actifs sombres sur fond verdâtre)
- **S029** MultiChannelMeter — N canaux verticaux (bus, surround 5.1/7.1) en un seul Canvas, crêtes et échelle commune
- **S030** GainReductionMeter — réduction de gain de compresseur : barre qui descend du haut (valeur = réduction normalisée 0..1)
- **S031** CorrelationMeter — corrélation de phase −1…+1 (rouge = hors phase, vert = mono-compatible), repère de centre
- **S032** MeterHistory + HistoryMeter — historique défilant du niveau (courbe pleine) sur N secondes
- **S033** SpectrumBarsMeter — analyseur de spectre N bandes (barres dégradées + crêtes qui retombent) ; bank.channels = nombre de bandes
- **S034** SpectrumCurveMeter — spectre en courbe lissée (Catmull-Rom → Bézier) avec remplissage dégradé
- **S035** PhaseScope + GoniometerMeter — goniomètre (Lissajous L/R tourné de 45°), traînée qui s'estompe, aucun objet alloué par image
- **S036** WaveRing + ScopeMeter — oscilloscope à tampon circulaire (une polyligne, déclenchement sur passage par zéro)
- **S037** MagicEyeMeter — « œil magique » à tube (secteur d'ombre qui se referme quand le niveau monte)
- **S038** LufsBarMeter — loudness (LUFS) avec repère de cible : vert dans ±1 LU, jaune ±3, rouge au-delà

## Fenêtres (instrument, onglets, split, modale, popover, multi-fenêtres) — `StudioWindows.kt`

- **S039** AnimatedPopup — Popup qui reste composé pendant l'animation de sortie (échelle depuis le point d'ancrage + fondu)
- **S040** InstrumentWindow — fenêtre d'instrument : en-tête (LED power, titre, actions, pastilles), corps, pied ; surface = identité
- **S041** ModuleSection — cadre de section façon synthé (« OSC 1 », « FILTER ») avec titre gravé sur le filet
- **S042** PresetBar — sélecteur de preset : ◀ [écran LCD : n° + nom] ▶ + Parcourir / Sauver
- **S043** TabbedInstrumentWindow — fenêtre à onglets (OSC / FILTER / FX…) avec soulignement coulissant
- **S044** SplitPane — deux volets séparés par une poignée glissable (horizontal ou vertical)
- **S045** ModalWindow — fenêtre modale d'identité (Dialog + InstrumentWindow, apparition élastique)
- **S046** PopoverWindow — petit panneau flottant ancré (réglages rapides) avec animation d'échelle
- **S047** WindowManagerState — état du gestionnaire : ouvrir / fermer / focus / réduire / agrandir, ordre Z
- **S048** WindowHost — zone de travail : affiche les fenêtres du gestionnaire (glisser par l'en-tête, redimensionner au coin, dock des fenêtres réduites)

## Menus et cases déroulantes fluides — `StudioSelect.kt`

- **S049** Modifier.fieldLook — apparence d'un champ de sélection (Identité, Verre, Neu, Contour, Soulignement, Rempli) avec état focus
- **S050** FluidDropdown — liste déroulante fluide : panneau qui s'ouvre en échelle depuis le champ, options en cascade, flèche animée
- **S051** ComboBoxSearch — liste déroulante avec saisie : filtre en direct, correspondance surlignée, déploiement en ligne (pousse le contenu)
- **S052** MultiSelectDropdown — sélection multiple : puces dans le champ (ou « N sélectionnés »), cases à cocher animées dans la liste
- **S053** AccordionSelect — case déroulante en accordéon : le corps se déploie en ligne avec ressort, sélection radio
- **S054** WheelDropdown — case déroulante à roue : le corps est une roue de sélection 3D (WheelPicker du kit 1)
- **S055** ContextMenuArea — menu contextuel : appui long n'importe où dans la zone ouvre le menu au point touché
- **S056** OverflowMenuButton — bouton « ⋮ » qui ouvre un menu d'actions (origine d'animation en haut à droite)
- **S057** CascadingMenu — menu en cascade : catégories à gauche, sous-menu qui glisse à droite

## Puces & cases à cocher — `StudioChips.kt`

- **S058** WrapRow — mise en page « flux » : les éléments passent à la ligne (puces, tags), sans API expérimentale
- **S059** StudioChip — puce générique à 8 looks (Identité, Verre, Neu, Contour, Rempli, Dégradé, Néon, Plat), icônes avant/après, état sélectionné
- **S060** FilterChip — puce filtre : une coche apparaît en poussant le texte quand elle est sélectionnée
- **S061** InputChip — puce de saisie avec bouton de suppression
- **S062** AssistChip — puce d'action avec icône
- **S063** SuggestionChip — puce suggestion (contour discret)
- **S064** CountChip — puce avec compteur (« Rock 12 »)
- **S065** AvatarChip — puce avec pastille d'initiales colorée
- **S066** ColorChip — pastille de couleur sélectionnable (anneau + coche)
- **S067** LedChip — puce interrupteur avec voyant (état on/off d'un module : « Filtre », « Reverb »)
- **S068** ChoiceChipRow — rangée de puces à choix unique (défilable)
- **S069** MultiChipRow — nuage de puces filtres à choix multiples qui passent à la ligne
- **S070** ChipInputField — champ de saisie de tags : Entrée crée une puce, ✕ la supprime
- **S071** TagCloud — nuage de tags : taille et opacité proportionnelles au poids (0..1)
- **S072** CheckBounce — case : remplissage élastique + coche tracée
- **S073** CheckFillWipe — case qui se remplit du bas vers le haut
- **S074** CheckStroke — contour tracé puis coche (style « dessiné au trait »)
- **S075** CheckFlip3D — la case se retourne en 3D (face vide → face cochée)
- **S076** CheckTri — case à trois états (vide / cochée / indéterminée) pour « tout sélectionner »
- **S077** CheckBurst — case qui projette une gerbe de particules à la coche
- **S078** CheckTile — « case carte » : tuile de sélection (icône, titre, sous-titre) avec badge coche animé
- **S079** RadioTile — tuile à choix unique (anneau + point)
- **S080** SwitchTile — ligne de réglage avec interrupteur d'identité
- **S081** ChecklistItem — élément de liste de tâches : le texte se barre en s'estompant à la coche
- **S082** CheckGroup — groupe avec case parente à trois états (tout / rien / partiel) et enfants indentés

## Cartes modelables & cartes de bibliothèque — `StudioCards.kt`

- **S083** Modifier.cardLook — 11 apparences de carte (Identité, Verre, Neu, Métal, Carbone, Plat, Néon, Bois, Contour, Dégradé, Élevée) + état sélectionné
- **S084** StudioCard — carte générique entièrement modelable : look, coins, sélection, média, en-tête, contenu, pied, clic
- **S085** InstrumentArt — visuel d'instrument par défaut : dégradé, grille, grosse icône, grain (remplaçable par une image)
- **S086** InstrumentShowcaseCard — carte de présentation d'instrument en 4 mises en page (Hero, Tuile, Ligne, Compacte) : visuel, nom, catégorie, tags, presets, CPU, note
- **S087** PresetCard — carte de preset : mini-spectre décoratif, nom, auteur, tags, favori, lecture
- **S088** SampleCard — carte de sample : lecture, forme d'onde cliquable, BPM et tonalité
- **S089** TrackCard — carte de morceau : pochette en dégradé, titre, artiste, barre de progression, durée
- **S090** FileCard — carte de fichier : icône document, nom, taille, anneau de téléchargement cliquable
- **S091** PluginCard — carte de plugin / module : éditeur, types en puces, interrupteur d'activation
- **S092** MetricTile — tuile de mesure : anneau de progression (kit 1), valeur, unité, libellé
- **S093** ExpandableStudioCard — carte qui se déploie (résumé → détails) avec flèche animée et ressort

## Listes — `StudioLists.kt`

- **S094** Modifier.rowLook — apparence d'une ligne de liste (Plat, Identité, Verre, Neu, Contour, Élevée) + sélection
- **S095** StudioListRow — ligne de liste modelable : icône, titre, sous-titre, méta, élément final, 6 looks, sélection
- **S096** SelectableList — liste à sélection unique ou multiple, contenu de ligne libre
- **S097** GroupedList — liste groupée avec en-têtes de section
- **S098** SearchableList — champ de recherche + liste filtrée en direct (correspondance surlignée, compteur de résultats)
- **S099** TreeList — arborescence dépliable (dossiers, banques de sons) avec animation de déploiement
- **S100** AlphabetIndexList — liste triée avec lettres d'en-tête et index A–Z tactile sur le bord (glisser pour sauter)
- **S101** CarouselRow — carrousel horizontal à aimantation : l'élément central grandit, les autres s'estompent
- **S102** CoverFlowRow — cover flow 3D : les éléments pivotent autour de l'axe vertical, se chevauchent, celui du centre est de face
- **S103** SkeletonList — squelette de liste (pastille + 2 lignes) qui scintille pendant le chargement
- **S104** LibraryBrowser — navigateur de bibliothèque : rail de catégories + recherche + liste (banques / presets / samples)

## Animations de téléchargement (18) — `StudioDownloads.kt`

- **S105** DlState — état d'un téléchargement (phase, progression, octets, vitesse, ETA) + formatBytes
- **S106** DlSimulator — simulateur de démo (file → téléchargement à vitesse variable → vérification → terminé, en boucle) ; pause/reprise
- **S107** DlHairline — filet de 3 dp sous un élément : tête lumineuse qui avance, balayage en attente, vert au succès (la plus discrète)
- **S108** DlLabelBar — barre avec texte qui s'inverse sous le remplissage (le libellé change selon la phase)
- **S109** DlArrowFill — flèche + bac dessinés au trait qui se remplissent du bas vers le haut, puis se transforment en coche
- **S110** DlRingArrow — bouton rond : flèche → anneau de progression + stop → coche avec éclat ; attente/vérification = arc qui tourne ; pause = ▶ ; erreur = !
- **S111** DlPillExpand — bouton pilule : « Télécharger » → remplissage + pourcentage → « Ouvrir » vert ; le libellé s'anime à chaque phase
- **S112** DlBounceArrow — flèche qui rebondit pendant l'attente / la vérification, immobile pendant le téléchargement avec filet dessous
- **S113** DlLiquidDisc — disque rempli d'un liquide à vagues qui monte ; flèche au repos, pourcentage en cours, coche à la fin
- **S114** DlPieSweep — camembert qui se remplit en tournant dans un anneau ; coche au centre à la fin
- **S115** DlSegments — rangée de cellules qui s'allument une à une (la cellule courante pulse)
- **S116** DlParticleStream — particules qui tombent dans un bac dont le niveau monte (densité ∝ activité)
- **S117** DlFlyingFile — un fichier vole en arc jusqu'au bac et rétrécit, en boucle ; le bac se remplit et rebondit à la fin
- **S118** DlMorphArrowLine — une seule polyligne qui se déforme : flèche → ligne de progression → coche
- **S119** DlQueueCard — file de téléchargements : progression globale + une ligne par fichier (filet + statut)
- **S120** rememberSpeedHistory + DlSpeedGraph — courbe de vitesse en direct (Mo/s), vitesse actuelle, taille et ETA
- **S121** DlToastPill — pastille compacte (anneau + nom + %) qui s'ouvre au toucher pour afficher vitesse, taille et ETA
- **S122** DlPhaseStepper — 4 étapes (File → Téléchargement → Vérification → Installé) reliées par des connecteurs qui se remplissent
- **S123** DlStatusBadge — pastille d'état minuscule (icône par phase) ; secousse automatique en cas d'erreur
- **S124** DlInfoRow — ligne d'information texte : « 42 % · 104 Mo / 248 Mo · 6,5 Mo/s · 0:23 »

## Moteur 3D modelable — `Studio3D.kt`

- **S125** Transform3D / Material3D / Light3D / Camera3D — position-rotation-échelle, matière (couleur, alpha, spéculaire, émission, arêtes), lumière, caméra
- **S126** Mesh3D — maillage : sommets, faces (polygones), normales de face ; fusion (+), translation, échelle, rotation, recentrage
- **S127** Meshes3D — fabriques de formes : box, prism, pyramid, cylinder, cone, sphere, torus, capsule, lathe (révolution), extrude (tout polygone), extrudePath (tout Path / SVG), parseObj
- **S128** SceneObject — un maillage + ses matières + sa transformation
- **S129** Renderer3D — rendu logiciel d'une scène (tri global des faces, culling, ombrage Lambert + spéculaire, ombre de contact)
- **S130** OrbitState — état d'orbite (yaw/pitch/inertie) lu uniquement en phase de dessin
- **S131** Model3DView — vue 3D : glisser pour tourner (inertie), rotation automatique, caméra, lumière, ombre ; boucle en veille quand rien ne bouge
- **S132** Knob3D — knob en 3D réel : couronne crantée extrudée (28 dents), capuchon, repère ; glisser verticalement pour changer la valeur
- **S133** Switch3D — interrupteur 3D : rail extrudé + bouton cylindrique qui glisse avec ressort
- **S134** Button3D — bouton extrudé en relief qui s'enfonce au toucher ; libellé en surimpression
- **S135** CoinFlip3D — pièce 3D (disque + étoile en relief recto/verso) qui se retourne au toucher
- **S136** CubeLoader3D — cube qui tourne en continu (indicateur de chargement 3D)
- **S137** Logo3D — extrude n'importe quel Path (ou tracé SVG) en logo 3D biseauté qui tourne ; glisser pour orienter

## Catalogue de démo — `StudioShowcase.kt`

- **S138** StudioShowcase — écran catalogue : choix d'identité + éditeur en direct, fenêtres, cartes, listes, menus, puces, cases, 19 compteurs, 18 téléchargements, 3D


## XML / vue Android

**Drawables (suivent le thème d'identité)** : `studio_bg_card`, `studio_bg_card_selected`, `studio_bg_chip`, `studio_bg_chip_off`, `studio_bg_chip_on`, `studio_bg_chip_outline_on`, `studio_bg_field`, `studio_bg_field_off`, `studio_bg_field_on`, `studio_bg_inset`, `studio_bg_led_off`, `studio_bg_led_on`, `studio_bg_module`, `studio_bg_option_selected`, `studio_bg_popup`, `studio_bg_screen`, `studio_bg_tile`, `studio_bg_tile_off`, `studio_bg_tile_on`, `studio_bg_window`, `studio_bg_window_header`, `studio_check_off`, `studio_check_on`, `studio_checkbox`, `studio_dl_done`, `studio_dl_error`, `studio_dl_line`, `studio_dl_neon`, `studio_dl_pill`, `studio_dl_warn`, `studio_vu_amber`, `studio_vu_dark`, `studio_vu_studio`, `studio_vu_vintage`

**Icônes** : `ic_studio_check`, `ic_studio_chevron_down`, `ic_studio_close`, `ic_studio_download`, `ic_studio_file`, `ic_studio_pause`, `ic_studio_play`

**Styles / thèmes** : `Studio.Text`, `Studio.Text.Title`, `Studio.Text.Label`, `Studio.Text.Mono`, `Widget.Studio.Window`, `Widget.Studio.WindowHeader`, `Widget.Studio.Module`, `Widget.Studio.Inset`, `Widget.Studio.Screen`, `Widget.Studio.Card`, `Widget.Studio.Card.Selected`, `Widget.Studio.Chip`, `Widget.Studio.Field`, `Widget.Studio.Spinner`, `Widget.Studio.CheckBox`, `Widget.Studio.Tile`, `Widget.Studio.ProgressBar.Download`, `Widget.Studio.ProgressBar.Download.Neon`, `Widget.Studio.ProgressBar.Download.Done`, `Widget.Studio.ProgressBar.Download.Error`, `Widget.Studio.ProgressBar.Download.Paused`, `Widget.Studio.ProgressBar.Download.Pill`, `Theme.Studio`, `ThemeOverlay.Studio.Aether`, `ThemeOverlay.Studio.Console`, `ThemeOverlay.Studio.Neon`, `ThemeOverlay.Studio.Wood`, `ThemeOverlay.Studio.Carbon`, `ThemeOverlay.Studio.Neu`, `ThemeOverlay.Studio.Flat`

**Animations** : `studio_bounce`, `studio_check_pop`, `studio_dl_pulse`, `studio_popup_in`, `studio_popup_out`, `studio_spin`, `studio_press`

**Vue** : `StudioMeterView` (styles needle / led / bar / arc, balistiques vu / ppm / peak / fast)
