# INDEX des modules

228 entrées Compose (certaines regroupent plusieurs variantes), numérotées `[Mxxx]` dans le code (cherche `M042` dans le projet).


## Noyau (palettes, tokens, texte, verre dépoli)  —  `KitCore.kt`

- **M001** KitPalettes — 8 palettes prêtes (Midnight, Aurora, Ember, Ocean, Graphite, Mint, Ivory, Sakura)
- **M002** KitTheme — fournit la palette à tout l'arbre
- **M003** Tokens KitSp / KitShapes / KitMotion — échelle d'espacement, rayons, ressorts
- **M004** KText — texte de base du kit (sans Material), mono / brush / ombre
- **M005** BackdropHost — conteneur : fond + contenu ; les GlassPanel floutent le fond réel (API 31+)
- **M006** GlassPanel — panneau verre dépoli (flou réel si BackdropHost parent, sinon verre translucide)
- **M007** KitScreen — écran prêt à l'emploi : fond + BackdropHost + thème

## Modifiers (verre, relief, ombres, 3D, motifs)  —  `KitModifiers.kt`

- **M008** Modifier.glassSurface — verre translucide léger (fonctionne partout, sans flou)
- **M009** Modifier.softShadow — ombre douce multi-couches (toutes API, couleur/offset libres)
- **M010** Modifier.glow — halo néon coloré autour de l'élément
- **M011** Modifier.innerShadow — ombre intérieure directionnelle (creux / pressé)
- **M012** Modifier.neuRaised — neumorphisme en relief (double ombre claire/sombre)
- **M013** Modifier.neuPressed — neumorphisme enfoncé (creux)
- **M014** Modifier.bevel — biseau / relief gravé (arête lumineuse + arête sombre)
- **M015** Modifier.gradientBorder — bordure dégradée
- **M016** Modifier.animatedBorder — bordure arc-en-ciel / néon qui tourne en continu
- **M017** Modifier.shimmer — reflet qui balaie (skeleton / premium)
- **M018** Modifier.noise — grain de film procédural
- **M019** Modifier.bounceClick — clic avec rebond élastique (sans ripple)
- **M020** Modifier.tilt3D — inclinaison 3D qui suit le doigt (perspective)
- **M021** Modifier.brushedMetal — métal brossé (lignes fines + dégradé)
- **M022** Modifier.carbonFiber — texture fibre de carbone
- **M023** Modifier.dotGrid — fond de points régulier
- **M024** Modifier.lineGrid — grille type blueprint (mineure + majeure)
- **M025** Modifier.specular — point de lumière brillant (aspect plastique / verre bombé)
- **M026** Modifier.diagonalSheen — reflet diagonal de vitre
- **M027** Modifier.liquidRim — bord « liquid glass » (double liseré + reflet haut)
- **M028** Modifier.shake — secousse d'erreur (incrémente trigger)
- **M029** Modifier.kitDebugGrid — grille 8dp de debug (retirer avant livraison)

## Boutons  —  `KitButtons.kt`

- **M030** GlassButton — bouton verre translucide
- **M031** NeuButton — bouton neumorphique (relief → creux au toucher)
- **M032** SkeuoKeyButton — touche matérielle 3D (biseau + ombre portée qui s'écrase)
- **M033** NeonButton — contour néon dégradé + halo
- **M034** GradientButton — dégradé accent + ombre colorée
- **M035** GummyButton — bouton « chunky » semi-3D avec lèvre pleine qui s'écrase
- **M036** OutlineButton — contour fin, remplissage au toucher
- **M037** GhostButton — texte seul avec soulignement animé
- **M038** IconGlassButton — bouton rond verre (48dp) avec slot d'icône
- **M039** IconNeuButton — bouton rond neumorphique
- **M040** GlassFab — bouton d'action flottant (halo + reflet)
- **M041** LiquidButton — bouton « goutte » qui s'étire à la pression
- **M042** HoldToConfirmButton — maintenir pour confirmer (remplissage progressif)
- **M043** SwipeToConfirm — glisser pour confirmer

## Knobs, sliders, faders, XY pad  —  `KitKnobs.kt`

- **M044** KnobArc — knob minimal : piste + arc de valeur + point
- **M045** KnobBipolar — knob centré sur zéro (pan, EQ gain)
- **M046** KnobNeon — arc lumineux avec halo
- **M047** KnobSkeuo — knob matériel : capuchon métal, graduations, reflet
- **M048** KnobGlass — knob verre : disque translucide + arc
- **M049** KnobNeu — knob neumorphique avec encoche
- **M050** KnobStepped — knob à crans (détentes) avec graduations
- **M051** KnobRotary — vrai geste circulaire (tourner autour du centre)
- **M052** KnobDualRing — double anneau : extérieur = grossier, intérieur = fin
- **M053** SliderGlass — slider verre (piste dépolie + poignée bombée)
- **M054** SliderNeon — piste fine + halo sur la partie remplie et la poignée
- **M055** SliderNeu — rail creusé + poignée en relief
- **M056** SliderTicks — slider à crans avec graduations et libellés
- **M057** RangeSliderGlass — curseur double (min/max) verre
- **M058** FaderVertical — fader de console de mixage (graduations + capuchon strié)
- **M059** XYPad — pad 2D (filtre cutoff/résonance, pan/volume…) avec réticule lumineux

## Switches, cases, radios, chips, segmentés  —  `KitToggles.kt`

- **M060** SwitchGlass — interrupteur verre
- **M061** SwitchNeu — interrupteur neumorphique (rail creusé, bouton en relief)
- **M062** SwitchSkeuo — interrupteur 3D façon iOS ancien (rail dégradé + bouton chromé)
- **M063** SwitchNeon — interrupteur contour néon
- **M064** SwitchRocker — interrupteur à bascule 3D (I / O)
- **M065** SwitchPower — bouton « power » rond avec LED
- **M066** SwitchLabeled — rail avec libellés ON / OFF
- **M067** CheckboxGlass — case verre avec coche animée
- **M068** CheckboxNeon — case néon, contour qui s'illumine
- **M069** CheckboxNeu — case neumorphique (relief → creux coché)
- **M070** CheckboxMorph — carré qui devient disque plein quand coché
- **M071** RadioGlass — bouton radio verre
- **M072** RadioNeon — radio néon à point lumineux
- **M073** RadioNeu — radio neumorphique
- **M074** ChipGlass — puce sélectionnable (filtre)
- **M075** SegmentedGlass — contrôle segmenté avec poignée coulissante
- **M076** SegmentedNeu — contrôle segmenté neumorphique (rail creusé)
- **M077** StarRating — notation par étoiles avec rebond
- **M078** StepperGlass — compteur − valeur + (verre)
- **M079** LikeButton — cœur avec rebond et pluie de points

## Progressions, spinners, téléchargements  —  `KitProgress.kt`

- **M080** LinearProgressGlass — barre verre avec remplissage dégradé et reflet
- **M081** LinearProgressNeon — barre néon fine avec halo
- **M082** LinearProgressNeu — rail creusé, remplissage en relief
- **M083** LinearProgressStriped — rayures diagonales animées (style barre de chargement)
- **M084** LinearProgressSegmented — barre à segments (style jauge)
- **M085** LinearProgressLiquid — remplissage liquide à bord ondulant
- **M086** LinearProgressIndeterminate — bloc glissant sans fin
- **M087** ProgressWithBubble — barre avec bulle de pourcentage qui suit
- **M088** RingProgress — anneau à dégradé conique, bouts arrondis, texte central
- **M089** RingProgressNeon — anneau fin à halo lumineux
- **M090** RingProgressSegments — anneau à segments (type tableau de bord)
- **M091** RingProgressWave — disque rempli d'eau avec vagues animées
- **M092** RingProgressDual — deux anneaux concentriques (ex. batterie + stockage)
- **M093** CountdownRing — anneau de compte à rebours (secondes restantes / total)
- **M094** SpinnerOrbit — points en orbite de tailles décroissantes
- **M095** SpinnerArc — arc qui tourne en s'allongeant / raccourcissant
- **M096** SpinnerDots — trois points qui rebondissent
- **M097** SpinnerBars — barres d'égaliseur qui dansent
- **M098** SpinnerPulse — ondes concentriques qui se propagent
- **M099** DownloadCard — carte de téléchargement (nom, taille, vitesse, ETA, pause/annuler)
- **M100** DownloadMorphButton — bouton qui devient anneau puis coche (null = prêt, 0..1 = en cours, ≥1 = fini)
- **M101** BatteryIndicator — batterie avec niveau coloré et éclair de charge
- **M102** StepProgress — étapes numérotées reliées (formulaire, onboarding)

## Compteurs & afficheurs  —  `KitMeters.kt`

- **M103** rememberFakeLevel / rememberFakeSpectrum / rememberFakeWaveform — données de démo animées
- **M104** VuMeterNeedle — VU-mètre analogique à aiguille (plaque crème, zone rouge)
- **M105** LedMeterBar — jauge à LED segmentées (vert / jaune / rouge), horizontale ou verticale
- **M106** LedMeterStereo — deux jauges L/R verticales avec étiquettes
- **M107** PeakHoldMeter — barre de niveau avec repère de crête qui retombe
- **M108** SpectrumBars — analyseur de spectre (barres dégradées aux sommets arrondis)
- **M109** WaveformSeek — forme d'onde cliquable (partie jouée colorée) pour se déplacer dans un morceau
- **M110** OscilloscopeLine — oscilloscope : sinusoïde lumineuse animée sur grille
- **M111** SevenSegment — afficheur LED 7 segments (chiffres, '-', ':', '.') avec fantômes éteints
- **M112** LcdPanel — écran LCD vert à lignes de balayage (contenu libre)
- **M113** TunerMeter — accordeur : aiguille de -50 à +50 cents, halo « juste » au centre

## Règles & sélecteurs  —  `KitRulers.kt`

- **M114** RulerHorizontal — règle graduée horizontale (grandes / moyennes / petites graduations + valeurs)
- **M115** RulerVertical — règle graduée verticale (valeurs à droite)
- **M116** RulerScrollable — règle horizontale défilante (largeur d'unité fixe)
- **M117** RulerPicker — sélecteur à règle défilante avec repère central et aimantation
- **M118** TimelineRuler — règle de temps (m:ss) avec tête de lecture ; toucher pour se déplacer
- **M119** BeatRuler — règle musicale mesures/temps (style DAW) avec zone de boucle
- **M120** WheelPicker — roue de sélection verticale (effet 3D : taille et opacité selon la distance)
- **M121** AngleDial — cadran d'angle 0–360° avec graduations tous les 10° et poignée
- **M122** DimensionLine — cote d'architecte : ligne à flèches avec valeur au centre
- **M123** ScaleBar — échelle de carte alternée noir/blanc avec repères

## Cartes & panneaux  —  `KitCards.kt`

- **M124** GlassCard — carte verre (blur=true : vrai flou via BackdropHost)
- **M125** NeuCard — carte neumorphique en relief
- **M126** NeuInsetCard — zone creusée (champ, bac, écran encastré)
- **M127** SkeuoPanel — plaque de métal brossé avec vis aux coins (façade d'instrument)
- **M128** NeonCard — carte sombre à bordure néon dégradée et halo
- **M129** GradientCard — carte dégradée avec grain et reflet
- **M130** Card3D — carte qui s'incline en 3D sous le doigt (reflet + ombre profonde)
- **M131** FlipCard — carte recto/verso qui se retourne en 3D au toucher
- **M132** StatCard — carte statistique : valeur, variation, mini-courbe
- **M133** ImageCard — carte média : fond libre + voile dégradé + titres
- **M134** ExpandableCard — carte à déploiement animé avec chevron
- **M135** StackedCards — pile de cartes en éventail (semi-3D), la 0 est au premier plan
- **M136** CarbonPanel — panneau fibre de carbone à liseré dégradé
- **M137** HoloCard — carte holographique : bordure arc-en-ciel qui tourne + reflet qui balaie

## Fenêtres & overlays  —  `KitWindows.kt`

- **M138** GlassDialog — dialogue verre (le Dialog système assombrit déjà le fond)
- **M139** NeuDialog — dialogue neumorphique
- **M140** NeonDialog — dialogue sombre à bordure néon
- **M141** ConfirmDialog — dialogue de confirmation prêt à l'emploi (titre, message, 2 actions)
- **M142** BottomSheetGlass — feuille du bas en verre, glissable pour fermer (à poser dans un Box plein écran)
- **M143** WindowTitleBar — barre de titre façon bureau (pastilles fermer / réduire / agrandir)
- **M144** FloatingWindow — fenêtre flottante déplaçable (barre de titre) et redimensionnable (coin bas-droit)
- **M145** ToastState + KitToastHost — toasts verre empilés en haut (state.show("Sauvegardé", ToastKind.Success))
- **M146** ToastGlass — bulle de notification verre avec pastille de statut
- **M147** TooltipBubble — bulle d'aide avec flèche (haut ou bas)
- **M148** DropdownMenuGlass — menu déroulant verre (Popup) ; ancrer dans un Box
- **M149** SideDrawerGlass — tiroir latéral verre avec voile (à poser dans un Box plein écran)
- **M150** LoadingOverlay — voile de chargement plein écran avec spinner et message

## Listes & séparateurs  —  `KitLists.kt`

- **M151** ListRowGlass — ligne de liste verre (icône, titre, sous-titre, élément final)
- **M152** ListRowNeu — ligne de liste neumorphique
- **M153** SettingsGroup + SettingsRow — bloc de réglages groupés, séparateurs indentés
- **M154** SectionHeader — titre de section en petites capitales avec filet
- **M155** DividerGradient — filet dégradé qui s'efface sur les bords
- **M156** DividerGlow — filet néon à halo
- **M157** DividerDashed — filet en pointillés
- **M158** DividerLabel — séparateur avec texte au centre (« OU »)
- **M159** SwipeRevealRow — ligne qu'on glisse vers la gauche pour révéler des actions
- **M160** ReorderColumn — liste réordonnable par appui long + glisser (lignes de hauteur fixe)
- **M161** ExpandableListItem — ligne dépliable (titre + contenu animé)
- **M162** TimelineList — chronologie verticale (points reliés, heure, titre, détail)
- **M163** LeaderboardRow — ligne de classement (médailles or / argent / bronze)
- **M164** ChatBubble — bulle de message (dégradé pour moi, verre pour l'autre) avec heure
- **M165** SelectableListItem — ligne avec case à cocher (sélection multiple)

## Champs de saisie  —  `KitInputs.kt`

- **M166** TextFieldGlass — champ verre ; la bordure s'allume au focus
- **M167** TextFieldNeu — champ neumorphique creusé
- **M168** TextFieldNeon — champ sombre ; bordure néon rotative au focus
- **M169** SearchBarGlass — barre de recherche verre (loupe + bouton d'effacement)
- **M170** PasswordFieldGlass — mot de passe avec bascule afficher / masquer
- **M171** OtpField — code à N cases (SMS, PIN) avec case active en surbrillance
- **M172** DropdownField — liste déroulante (champ verre + menu)

## Icônes & navigation  —  `KitNav.kt`

- **M173** KIcon — 19 icônes dessinées au Canvas (aucune dépendance), teinte et taille libres
- **M174** BottomBarGlass — barre du bas flottante en verre, capsule indicatrice qui glisse
- **M175** BottomBarNeu — barre du bas neumorphique, l'onglet actif est enfoncé
- **M176** TopBarGlass — barre supérieure verre (retour, titre, actions)
- **M177** TabRowUnderline — onglets à soulignement coulissant
- **M178** TabRowPills — onglets en pilules avec capsule coulissante
- **M179** NavRailGlass — rail de navigation vertical verre (tablettes, paysage)
- **M180** DockBar — dock façon macOS : les icônes voisines de l'actif grossissent
- **M181** PagerDots — indicateur de pages (3 styles : ver, échelle, trait)
- **M182** Breadcrumb — fil d'Ariane cliquable, le dernier élément est actif

## Fonds animés  —  `KitBackgrounds.kt`

- **M183** AuroraBackground — blobs lumineux qui dérivent lentement (aurore)
- **M184** MeshGradientBackground — dégradé « mesh » : 4 points colorés qui bougent
- **M185** StarfieldBackground — champ d'étoiles scintillantes en dérive lente
- **M186** RetroGridBackground — grille synthwave en perspective qui défile + soleil
- **M187** DotGridBackground — points réguliers avec vague lumineuse qui passe
- **M188** WaveBackground — trois couches de vagues superposées
- **M189** BokehBackground — cercles flous qui flottent (profondeur de champ)
- **M190** GradientShiftBackground — dégradé linéaire dont l'angle et les couleurs respirent
- **M191** NoiseGrainBackground — dégradé sombre avec grain de film
- **M192** BlueprintBackground — papier millimétré bleu (mineure + majeure)

## Effets & textes stylisés  —  `KitEffects.kt`

- **M193** Modifier.floating — flottement doux vertical (éléments héros, mascottes)
- **M194** Modifier.pulse — battement d'échelle (appel à l'action, enregistrement)
- **M195** Modifier.pulseGlow — halo qui respire
- **M196** Modifier.rotateForever — rotation continue (loader, disque vinyle)
- **M197** Modifier.tapRipple — onde qui part du point touché (à combiner avec clip)
- **M198** Modifier.staggeredEntrance — apparition en cascade (fondu + montée), index = rang dans la liste
- **M199** ShimmerBox — bloc squelette qui scintille (chargement de contenu)
- **M200** TypewriterText — texte tapé caractère par caractère avec curseur clignotant
- **M201** GradientText — texte rempli par un dégradé
- **M202** NeonText — texte néon (ombre colorée lumineuse)
- **M203** EmbossText — texte gravé / en relief doux (surfaces neumorphiques)
- **M204** Text3D — texte extrudé (profondeur en couches empilées)
- **M205** CountUpText — nombre qui monte jusqu'à sa valeur (statistiques)
- **M206** AnimatedNumber — chiffre qui glisse verticalement quand il change (compteur de score)
- **M207** ConfettiBurst — explosion de confettis (incrémenter trigger pour déclencher)

## Badges, avatars, bannières  —  `KitMisc.kt`

- **M208** BadgeCount — pastille de compteur (notifications) ; 0 = invisible, >99 = « 99+ »
- **M209** AvatarRing — avatar à initiales avec anneau dégradé (style « story »)
- **M210** AvatarStack — avatars qui se chevauchent + compteur « +N »
- **M211** KeyCap — touche de clavier 3D (raccourcis : ⌘ K, Ctrl, Entrée…)
- **M212** CalloutBanner — bannière d'information (info / succès / attention / erreur) avec barre latérale
- **M213** LedDot — voyant LED (allumé = halo, éteint = terne)
- **M214** StatusPill — pastille d'état (« En ligne », « Brouillon »…) avec point coloré
- **M215** TagChip — étiquette avec bouton de suppression optionnel
- **M216** EmptyState — état vide : pastille d'icône, titre, message, action
- **M217** SkeletonLines — paragraphe squelette (N lignes de largeurs variées)
- **M218** CircleIconBadge — pastille ronde dégradée avec icône (catégories, fonctionnalités)

## Modules musique  —  `KitMusic.kt`

- **M219** PianoKeyboard — clavier de piano 3D multi-touch (touches blanches/noires, notes MIDI)
- **M220** DrumPad — pad de batterie 3D : s'allume à la frappe, LED, déclenche à l'appui (pas au relâché)
- **M221** DrumPadGrid — grille de pads (ex. 4×4) ; onHit reçoit l'index du pad
- **M222** StepSequencerGrid — séquenceur pas-à-pas : pistes × pas, groupes de 4, colonne courante éclairée
- **M223** TransportBar — barre de transport verre : stop / lecture-pause / enregistrement (point rouge qui pulse)
- **M224** MetronomePendulum — pendule de métronome synchronisé sur le BPM (un aller = un temps)
- **M225** ChannelStrip — tranche de console : nom, VU LED, fader, Mute / Solo
- **M226** AdsrView — courbe d'enveloppe Attack / Decay / Sustain / Release (valeurs 0..1)
- **M227** VinylDisc — disque vinyle avec sillons et étiquette, tourne quand spinning = true

## Catalogue de démo  —  `KitShowcase.kt`

- **M228** KitShowcase — écran catalogue : sélecteur de palette + tous les modules en démo (copier-coller pour tester)


## XML / Vues Android

**Drawables** : `kit_avatar_ring`, `kit_badge_accent`, `kit_badge_danger`, `kit_bg_aurora`, `kit_bg_blueprint`, `kit_bg_card_carbon`, `kit_bg_card_gradient`, `kit_bg_card_holo`, `kit_bg_card_inset`, `kit_bg_card_metal`, `kit_bg_card_neon`, `kit_bg_chip_glass`, `kit_bg_chip_glass_off`, `kit_bg_chip_glass_on`, `kit_bg_glass_card`, `kit_bg_glass_circle`, `kit_bg_glass_dialog`, `kit_bg_glass_pill`, `kit_bg_glass_sheet`, `kit_bg_glass_strong`, `kit_bg_glass_toast`, `kit_bg_input_glass`, `kit_bg_input_glass_off`, `kit_bg_input_glass_on`, `kit_bg_input_neu`, `kit_bg_list_row_glass`, `kit_bg_midnight`, `kit_bg_neu_circle`, `kit_bg_neu_pressed`, `kit_bg_neu_pressed_pill`, `kit_bg_neu_raised`, `kit_bg_neu_raised_pill`, `kit_bg_ocean`, `kit_bg_scrim`, `kit_bg_sunset`, `kit_bg_tooltip`, `kit_btn_glass`, `kit_btn_glass_pressed`, `kit_btn_gradient`, `kit_btn_gradient_normal`, `kit_btn_gradient_pressed`, `kit_btn_gummy`, `kit_btn_gummy_normal`, `kit_btn_gummy_pressed`, `kit_btn_key`, `kit_btn_key_normal`, `kit_btn_key_pressed`, `kit_btn_neon`, `kit_btn_neon_normal`, `kit_btn_neon_pressed`, `kit_btn_neu`, `kit_btn_outline`, `kit_btn_outline_normal`, `kit_btn_outline_pressed`, `kit_callout_error`, `kit_callout_info`, `kit_callout_success`, `kit_callout_warning`, `kit_check_off`, `kit_check_on`, `kit_checkbox`, `kit_divider_dashed`, `kit_divider_glow`, `kit_divider_gradient`, `kit_led_off`, `kit_led_on`, `kit_pill_danger`, `kit_pill_success`, `kit_pill_warning`, `kit_progress_danger`, `kit_progress_glass`, `kit_progress_neon`, `kit_progress_neu`, `kit_progress_success`, `kit_progress_sunset`, `kit_radio`, `kit_radio_off`, `kit_radio_on`, `kit_ripple_card`, `kit_ripple_glass`, `kit_seek_thumb`, `kit_seek_thumb_normal`, `kit_seek_thumb_pressed`, `kit_switch_thumb`, `kit_switch_track`, `kit_switch_track_off`, `kit_switch_track_on`

**Icônes vectorielles** : `ic_kit_back`, `ic_kit_bell`, `ic_kit_check`, `ic_kit_close`, `ic_kit_download`, `ic_kit_heart`, `ic_kit_home`, `ic_kit_menu`, `ic_kit_pause`, `ic_kit_play`, `ic_kit_plus`, `ic_kit_record`, `ic_kit_search`, `ic_kit_star`, `ic_kit_stop`, `ic_kit_trash`

**Styles / thèmes** : `Theme.Kit`, `Kit.Text`, `Kit.Text.Title`, `Kit.Text.Display`, `Kit.Text.Body`, `Kit.Text.Caption`, `Kit.Text.Label`, `Kit.Text.Mono`, `Widget.Kit.Button`, `Widget.Kit.Button.Glass`, `Widget.Kit.Button.Neu`, `Widget.Kit.Button.Neon`, `Widget.Kit.Button.Gradient`, `Widget.Kit.Button.Gummy`, `Widget.Kit.Button.Outline`, `Widget.Kit.Button.Key`, `Widget.Kit.Button.Ghost`, `Widget.Kit.Card.Glass`, `Widget.Kit.Card.Neu`, `Widget.Kit.Card.Neon`, `Widget.Kit.Card.Gradient`, `Widget.Kit.Card.Metal`, `Widget.Kit.Card.Carbon`, `Widget.Kit.Card.Inset`, `Widget.Kit.Card.Holo`, `Widget.Kit.EditText`, `Widget.Kit.EditText.Glass`, `Widget.Kit.EditText.Neu`, `Widget.Kit.ProgressBar`, `Widget.Kit.ProgressBar.Glass`, `Widget.Kit.ProgressBar.Neon`, `Widget.Kit.ProgressBar.Success`, `Widget.Kit.ProgressBar.Danger`, `Widget.Kit.ProgressBar.Sunset`, `Widget.Kit.ProgressBar.Neu`, `Widget.Kit.SeekBar`, `Widget.Kit.Switch`, `Widget.Kit.CheckBox`, `Widget.Kit.RadioButton`, `Widget.Kit.Chip`, `Widget.Kit.ListRow`, `Widget.Kit.Divider`, `Widget.Kit.Badge`, `Widget.Kit.Pill.Success`, `Widget.Kit.Tooltip`, `Theme.Kit.Dialog`, `Kit.Anim.Dialog`

**Animations** : `kit_cycle`, `kit_fade_in`, `kit_fade_out`, `kit_float`, `kit_pop_in`, `kit_pulse`, `kit_shake`, `kit_slide_down`, `kit_slide_up`, `kit_spin`, `kit_press_scale`

**Layouts** : `kit_demo`, `kit_item_list_row`, `kit_dialog_glass`

**Vues personnalisées** : `KitKnobView`, `KitRingProgressView`, `KitLedMeterView` (package `com.eartraining.designkit.views`, attributs `kit_*`)
