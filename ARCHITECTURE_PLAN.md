# EARTRAINING — Architecture Plan
>
> Document de cadrage produit, pédagogique, fonctionnel et UX.
> Statut : vision initiale consolidée — décembre 2026.
> Dépôt : `amiel767/AetherLab-EarTraining-`
>
> Ce document rassemble les décisions et idées explicitement évoquées dans les premières discussions. Il sert de référence de conception ; ce n'est pas encore une spécification technique exhaustive ni une validation scientifique des méthodes.

## 1. Vision du produit

Créer une application complète et polyvalente d'entraînement auditif musical qui développe la perception, la compréhension, l'anticipation et l'intégration instinctive des éléments du langage musical.

L'objectif n'est pas de produire une application de quiz supplémentaire. L'application doit aider l'utilisateur à reconnaître, ressentir, mémoriser et réutiliser les couleurs musicales dans des situations variées, jusqu'à ce que certaines reconnaissances deviennent rapides et naturelles.

**Promesse centrale :** apprendre à entendre et comprendre la musique en jouant, plutôt que subir une succession d'exercices scolaires.

Le produit s'inspire de la capacité de Duolingo à rendre l'apprentissage accessible, régulier et ludique, mais vise une profondeur musicale, pédagogique et évaluative nettement supérieure.

### Principes directeurs

1. **Feel before naming** — ressentir et discriminer avant d'exiger le vocabulaire théorique.
2. **Play to learn** — apprendre par des expériences interactives et ludiques.
3. **Learn anywhere** — entraînement possible à la maison, en déplacement et sans regarder l'écran.
4. **Understand progressively** — introduire les explications, les noms et la théorie au moment utile.
5. **Autonomous, not restrictive** — le moteur recommande et organise les séances, mais l'utilisateur conserve un espace d'exploration libre.
6. **Transfer over memorization** — vérifier que la compétence fonctionne avec de nouveaux sons, tonalités, registres, timbres et contextes musicaux.
7. **Audio quality is foundational** — la qualité, la cohérence et la fiabilité des stimuli audio sont aussi importantes que l'interface.

## 2. Public, plateforme et philosophie retenus

Orientations retenues à partir des recommandations proposées et acceptées :

- **Public :** tous les niveaux, du débutant au musicien avancé. La progression doit s'adapter au niveau réel, sans infantiliser les utilisateurs expérimentés.
- **Plateforme prioritaire :** Android natif.
- **Philosophie :** apprentissage hybride. Le moteur pilote les parcours et les révisions, mais l'utilisateur peut choisir des activités, explorer et pratiquer librement.
- **Positionnement UX :** jeu musical premium, accueillant et expressif, pas une application scolaire austère ni un jeu enfantin superficiel.

Ces orientations sont des décisions de cadrage. Le choix définitif des technologies audio, des bibliothèques et de l'architecture logicielle reste à spécifier.

## 3. Compétences musicales à entraîner

L'application doit couvrir progressivement six grands domaines complémentaires.

### 3.1 Pitch & Intervals

- Perception des hauteurs et des notes.
- Intervalles mélodiques ascendants et descendants.
- Intervalles harmoniques simultanés.
- Comparaison et discrimination d'intervalles proches.
- Mémoire de référence et reconnaissance avec ou sans note d'ancrage.
- Reproduction vocale ou instrumentale lorsque le matériel le permet.

### 3.2 Chord Intelligence

- Triades majeures, mineures, diminuées et augmentées.
- Renversements et différentes dispositions.
- Accords de septième.
- Extensions, tensions et altérations.
- Voicings et couleurs harmoniques.
- Reconnaissance sans indication préalable de la fondamentale.
- Comparaison de couleurs proches, notamment maj7 et dominante 7, ou m7 et autres qualités voisines.
- Reconnaissance d'accords isolés puis dans un contexte musical.

### 3.3 Tonal & Harmonic Intelligence

- Tonalités et centres tonals.
- Degrés et fonctions harmoniques.
- Stabilité, tension, attraction et résolution.
- Cadences et progressions.
- Emprunts modaux et modulation.
- Reconnaissance de mouvements harmoniques et anticipation de résolutions.

### 3.4 Rhythm Intelligence

- Pulsation et subdivisions.
- Motifs rythmiques et dictées.
- Mesures et signatures rythmiques.
- Polyrythmie.
- Reconnaissance et reproduction de motifs.

### 3.5 Musical Context

- Reconnaissance dans des contextes instrumentaux variés : piano, guitare, basse, orgue, synthétiseur et autres timbres.
- Écoute d'éléments isolés, puis intégrés à un mix ou à une progression.
- Contextes stylistiques progressifs : gospel, jazz, blues, classique et autres univers musicaux.
- Vérification qu'une compétence ne dépend pas d'un seul son synthétique ou d'un seul arrangement.

### 3.6 Musical Application

- Accompagnement et compréhension de fonctions.
- Anticipation de changements d'accords.
- Reconnaissance de mouvements de basse et de progressions.
- Reproduction de motifs.
- Improvisation guidée et application dans des situations musicales.

## 4. Philosophie pédagogique : Feel → Discover → Master

Une notion ne doit pas être enseignée uniquement par une définition suivie d'un questionnaire. Le parcours pédagogique de référence comporte plusieurs étapes.

1. **FEEL — ressentir :** écouter sans forcément afficher le nom, la notation ou les touches. Explorer les sensations et les contrastes.
2. **DISCOVER — découvrir :** révéler progressivement la structure musicale, les notes, les intervalles, la fonction et le vocabulaire.
3. **RECOGNIZE — reconnaître :** identifier sans indice, avec des variations de tonalité, de registre, de disposition et de timbre.
4. **APPLY — appliquer :** retrouver la notion dans une progression, une phrase ou un contexte musical plus réaliste.
5. **REMEMBER — mémoriser :** réévaluer après un délai et dans un contexte différent.

### Sensations et vocabulaire

Les qualificatifs comme « warm », « dreamy », « tense », « unstable » ou « bright » peuvent servir de portes d'entrée intuitives. Ils ne doivent pas être présentés comme des propriétés universelles et fixes d'un accord : les associations perceptives sont en partie subjectives et dépendent du contexte, du voicing, du registre, du timbre et de l'auditeur.

L'application doit ensuite relier les impressions personnelles à des caractéristiques musicales analysables : intervalles constitutifs, tensions, fonctions, résolutions et contexte tonal.

## 5. Évaluations et examens — différenciateur majeur

L'évaluation doit mesurer davantage que la capacité à choisir une bonne réponse dans un quiz.

### Types d'évaluation

| Type | Compétence observée |
|---|---|
| Recognition | Identifier ce qui est entendu |
| Discrimination | Distinguer deux éléments proches |
| Recall | Retrouver sans indice ni choix guidé |
| Prediction | Anticiper un mouvement ou une résolution |
| Application | Réutiliser la compétence dans un contexte musical |

### Dimensions mesurées

- Exactitude.
- Temps de réponse.
- Stabilité de la reconnaissance.
- Hésitations et confusions récurrentes.
- Dépendance aux indices visuels ou théoriques.
- Rétention après plusieurs jours.
- Transfert vers de nouvelles tonalités, dispositions, octaves, timbres et contextes.

### Exemple de diagnostic

Un utilisateur peut reconnaître un accord maj7 :
- immédiatement ;
- après plusieurs secondes ;
- seulement lorsqu'une liste de réponses est affichée ;
- dans un son isolé mais pas dans une progression ;
- au piano mais pas avec un autre timbre.

Ces performances ne doivent pas être considérées comme équivalentes. Le système doit distinguer reconnaissance assistée, reconnaissance autonome, rapidité, stabilité et transfert.

### Examens

- Tests diagnostiques de départ.
- Contrôles courts après des séquences d'apprentissage.
- Défis de fin de région ou de compétence (« boss challenges »).
- Évaluations périodiques de rétention.
- Examens de transfert avec stimuli jamais utilisés pendant l'entraînement.
- Historique des résultats et évolution du profil auditif.

Les examens doivent être exigeants mais lisibles, avec des consignes claires, une difficulté calibrée et des retours explicatifs utiles. Le score ne doit jamais être le seul résultat.

## 6. Ear Profile — cartographie évolutive des capacités

Chaque utilisateur possède un profil auditif qui représente ses compétences et leurs évolutions.

Indicateurs envisagés :
- Précision.
- Temps de réponse.
- Stabilité.
- Confusions fréquentes.
- Rétention à court et long terme.
- Capacité à reconnaître dans des contextes variés.
- Compétences consolidées, en cours ou fragiles.

Le profil doit permettre de comprendre pourquoi le moteur recommande un exercice. Il doit rester lisible et éviter les tableaux de statistiques décoratifs sans conséquence pédagogique.

## 7. Adaptive Learning Engine — apprentissage autonome

Le moteur organise les séances et adapte les exercices en fonction des résultats réels.

### Boucle pédagogique

1. Diagnostic des compétences.
2. Introduction ciblée d'une notion.
3. Discrimination entre notions proches.
4. Rappel actif sans indices.
5. Réactivation espacée.
6. Validation indépendante dans des situations inédites.

### Adaptation

Exemple : si l'utilisateur confond souvent m7 et dominante 7, le moteur doit :
- détecter la confusion à partir de plusieurs réponses et contextes ;
- isoler les caractéristiques auditives pertinentes ;
- proposer des comparaisons ciblées ;
- utiliser si utile un drone ou une référence tonale ;
- faire varier les tonalités, registres, voicings et timbres ;
- réintroduire les accords dans des progressions ;
- tester à nouveau après un délai.

Le moteur doit également savoir réduire la fréquence des notions maîtrisées pour laisser de la place aux compétences fragiles et aux nouvelles découvertes.

La répétition espacée, la difficulté adaptative et les seuils de maîtrise devront être définis et validés par des essais. Ne pas prétendre mesurer directement une « intuition » sans indicateurs opérationnels.

## 8. Drone Studio — espace central de pratique immersive

Les drones sont une fonctionnalité centrale, pas un simple outil secondaire.

Un drone maintient une référence tonale pendant que l'utilisateur explore des notes, intervalles, accords et degrés. Il permet de travailler les relations harmoniques dans la durée, plutôt que d'écouter uniquement des sons isolés.

### Fonctions envisagées

- Drone de fondamentale.
- Drone de tonique et de dominante.
- Basses continues.
- Notes de référence.
- Combinaisons de deux notes.
- Drones polyphoniques.
- Choix de tonalité.
- Choix de registre.
- Réglage d'intensité et de texture sonore.
- Transposition instantanée.
- Transitions audio propres et continues.

### Expérience guidée : ressentir les degrés

Exemple : maintenir Do comme référence et faire entendre successivement Ré, Mi, Fa, Sol et Si.

L'utilisateur explore les sensations de chaque degré : stabilité, tension, attraction et envie de résolution. Dans un second temps, l'application révèle les noms et les fonctions (II, III, IV, V, VII).

Le but est d'associer une expérience auditive à une compréhension musicale, pas de remplacer la théorie par des étiquettes émotionnelles.

## 9. Pocket Mode — entraînement audio en mobilité

Le Pocket Mode doit être une expérience autonome, conçue pour marcher ou se déplacer avec des écouteurs, sans devoir consulter l'écran.

### Exercices adaptés

- Reconnaître une direction mélodique.
- Identifier une couleur d'accord.
- Comparer deux intervalles.
- Reconnaître une fonction harmonique.
- Anticiper la résolution d'une progression.
- Chanter une note ou une mélodie.
- Reproduire mentalement un motif.

### Exigences UX

- Consignes vocales courtes et claires.
- Réponses audio lorsque possible.
- Réponses simples par boutons physiques uniquement si le casque et le système les prennent réellement en charge.
- Sessions courtes et adaptées au contexte.
- Reprise automatique de la séance.
- Pause et arrêt immédiats.
- Aucun besoin de regarder l'écran pendant les exercices essentiels.
- Mode entièrement audio lorsqu'il est utilisé en déplacement.
- Aucun exercice nécessitant une attention visuelle ou une interaction complexe pendant la marche.

La reconnaissance vocale et les commandes de casque sont des possibilités à étudier, pas des capacités garanties sur tous les appareils. Le comportement doit être testé sur Android et avec différents casques.

## 10. Gamification — une expérience de jeu musical

S'inspirer de Duolingo pour la régularité, la lisibilité et le plaisir de progresser, tout en évitant une gamification superficielle.

### Musical Journey — carte de progression

Régions envisagées :
- Sound Explorer — notes, hauteurs et premières sensations.
- Interval World — relations et distances entre les notes.
- Chord Galaxy — triades, couleurs et extensions.
- Harmonic Universe — fonctions, degrés et progressions.

Chaque région contient des missions, expériences auditives, défis et examens de validation. Les déblocages doivent suivre une progression pédagogique cohérente.

### Mécaniques de jeu envisagées

| Mécanique | Rôle |
|---|---|
| XP | Récompenser la pratique utile |
| Streak | Encourager la régularité sans culpabiliser |
| Hearts | Introduire une contrainte légère, sans punition excessive |
| Boss challenges | Vérifier une compétence complète |
| Daily quests | Entretenir les acquis |
| Unlockables | Débloquer de nouvelles expériences |
| Personal records | Comparer les performances dans le temps |

Règle essentielle : les XP ne doivent pas devenir l'objectif principal. Il ne doit pas être possible de progresser artificiellement en répétant uniquement des exercices faciles. Les récompenses doivent valoriser la maîtrise, la rétention et le transfert.

La gamification doit encourager, pas manipuler ni punir l'utilisateur pour une interruption.

## 11. Confusion Laboratory — entraînement ciblé des confusions

Un espace dédié aux difficultés personnelles.

Exemples :
- maj7 contre dominante 7 ;
- m7 contre d'autres qualités proches ;
- intervalles proches ;
- degrés voisins ou fonctions confondues ;
- reconnaissance d'un accord isolé contre reconnaissance dans une progression.

Le laboratoire propose des paires contrastées, des séquences graduelles, des drones ou références tonales lorsque pertinents, puis des tests sans indice. Il doit expliquer ce qui distingue les éléments plutôt que seulement annoncer une mauvaise réponse.

## 12. Musical Playground — exploration libre

Un espace sans pression, sans score et sans parcours obligatoire.

Fonctions envisagées :
- Construire des progressions.
- Superposer un drone et des accords.
- Explorer les degrés d'une tonalité.
- Comparer des voicings.
- Jouer avec les tensions et les résolutions.
- Changer les instruments.
- Chanter ou jouer une note pour la retrouver.

Deux expériences complémentaires structurent le produit :

- **Training World :** le système guide, entraîne et évalue.
- **Musical Playground :** l'utilisateur expérimente librement.

## 13. Architecture UX — espaces principaux

Navigation principale proposée :

1. **Home** — diagnostic rapide, séance recommandée, objectifs et progression.
2. **Training** — parcours, exercices, entraînements libres et séances adaptatives.
3. **Assessments** — examens, validations, diagnostics et résultats.
4. **Library** — connaissances, couleurs, exemples audio et références.
5. **Profile** — Ear Profile, historique, objectifs et paramètres.

Espaces fonctionnels complémentaires :
- Drone Studio.
- Pocket Mode.
- Musical Playground.
- Confusion Laboratory.

Ces espaces peuvent être accessibles depuis la navigation, les parcours ou les recommandations du moteur. L'architecture de navigation finale reste à tester.

### Direction UX

- Interface premium, expressive et musicale.
- Progression ludique inspirée de Duolingo, mais moins enfantine et plus profonde.
- Animations audio vivantes et utiles.
- Interactions tactiles soignées.
- Visualisations qui aident à comprendre sans dévoiler systématiquement les réponses.
- Cohérence visuelle entre Training, Drone Studio, Pocket Mode, Playground et Assessments.
- Priorité à la clarté, à la concentration auditive et à la rapidité d'accès à l'exercice.
- Éviter une interface faite de cartes décoratives, statistiques omniprésentes et boutons génériques « Start Training ».
- Ne pas transformer chaque expérience en questionnaire à choix multiples.

## 14. Fonctionnalités transversales et exigences d'usage

| Fonction | Attente |
|---|---|
| Offline Mode | Exercices et séances téléchargés utilisables sans connexion |
| Audio First | Activités essentielles utilisables sans regarder l'écran |
| Adaptive Difficulty | Difficulté adaptée aux performances |
| Smart Review | Réactivation automatique des compétences fragiles |
| Audio Replay | Réécoute, ralentissement et comparaison |
| Session Resume | Reprendre une séance là où elle s'est arrêtée |
| Accessibility | Réglages de volume, tempo, registre et interactions |
| Audio Calibration | Vérification des niveaux et de la latence audio |

La prise en charge hors ligne doit être conçue explicitement : contenu audio téléchargeable, données locales, synchronisation ultérieure si un compte ou un service distant est retenu. La stratégie de compte et de synchronisation reste à décider.

## 15. Audio Engine — socle technique à concevoir

La qualité audio est une exigence produit majeure.

Le moteur devra prendre en charge :
- Génération fiable des notes, intervalles et accords.
- Drones stables et continus.
- Changements de tonalité et de registre sans coupures audibles.
- Transpositions.
- Contrôle de tempo et ralentissement.
- Variations de voicings et d'inversions.
- Plusieurs timbres et familles instrumentales.
- Lecture de progressions et de séquences.
- Variations contrôlées pour éviter la mémorisation d'un seul fichier audio.
- Stimuli et réponses vérifiables.
- Gestion de la latence et des interruptions audio Android.

Les exercices devront être générés à partir de règles musicales contrôlées, avec une réponse attendue vérifiable et des variations reproductibles. Éviter les fichiers audio aléatoires et les ambiguïtés de correction.

La stratégie de synthèse, les banques d'échantillons, les formats audio, les licences et l'éventuel traitement du microphone restent à étudier.

## 16. Premier noyau produit — périmètre initial recommandé

Ne pas développer tous les domaines en même temps. Construire un premier noyau pédagogique et technique solide :

1. Intervalles et perception des hauteurs.
2. Drones et exploration tonale.
3. Triades et accords de septième.
4. Degrés et fonctions harmoniques.
5. Missions, parcours et progression ludique.
6. Examens et Ear Profile.
7. Pocket Mode.

Extensions ultérieures :
- Dictées musicales.
- Rythme et polyrythmie.
- Reconnaissance de timbres.
- Progressions complexes.
- Application musicale et improvisation.
- Bibliothèque stylistique plus large.

Le premier noyau doit déjà démontrer la boucle complète : ressentir, découvrir, reconnaître, appliquer, mémoriser et valider.

## 17. Plan de conception et de réalisation

Ordre de travail recommandé :

| Phase | Livrable |
|---|---|
| 01 | Architecture pédagogique et critères de maîtrise |
| 02 | Modèle d'évaluation, examens et diagnostic |
| 03 | Moteur adaptatif et stratégie de mémorisation |
| 04 | Architecture UX et parcours utilisateur |
| 05 | Direction artistique et Design System |
| 06 | Écrans, états et interactions |
| 07 | Architecture audio et génération des exercices |
| 08 | Prototype, tests utilisateurs et validation pédagogique |

Trois expériences visuelles représentatives doivent être conçues avant de généraliser le Design System :

1. **Home & Learning Journey** — expérience quotidienne et progression.
2. **Training Experience** — cœur du jeu et des exercices.
3. **Drone Studio** — expérience musicale immersive.

Le Pocket Mode doit ensuite être conçu comme un parcours audio-first, et non comme un écran mobile ordinaire simplement simplifié.

## 18. Critères de réussite

Le produit ne doit pas être jugé uniquement sur le nombre d'exercices, la durée d'utilisation ou les XP.

Critères à vérifier par des tests :
- L'utilisateur distingue mieux les éléments entraînés.
- Les temps de réponse évoluent sans sacrifier l'exactitude.
- Les compétences persistent après un délai.
- La reconnaissance se transfère à des tonalités, registres et timbres nouveaux.
- Les utilisateurs savent expliquer ou appliquer ce qu'ils reconnaissent.
- Le Pocket Mode fonctionne réellement sans attention visuelle.
- Les drones et les expériences guidées sont compréhensibles et musicalement fiables.
- Les séances restent engageantes sans devenir répétitives ou infantilisantes.

## 19. Garde-fous de conception

- Ne pas réduire l'Ear Training à des QCM.
- Ne pas présenter les associations émotionnelles comme des vérités acoustiques universelles.
- Ne pas confondre réussite dans un exercice connu et compétence transférable.
- Ne pas faire de l'XP ou des streaks la finalité.
- Ne pas pénaliser excessivement les erreurs ou les pauses.
- Ne pas rendre le Pocket Mode dépendant de l'écran.
- Ne pas laisser un seul timbre devenir le signal à mémoriser.
- Ne pas sacrifier la qualité audio à la quantité de contenu.
- Ne pas afficher des métriques qui ne conduisent à aucune décision pédagogique.

## 20. Questions restant à spécifier

Ces sujets n'ont pas encore fait l'objet d'une décision :
- Nom commercial définitif et identité de marque.
- Modèle de compte, sauvegarde et synchronisation.
- Fonctionnement exact des commandes casque et de la réponse vocale.
- Politique de téléchargement des banques audio.
- Choix du moteur de synthèse et des instruments.
- Modèle de progression et seuils quantitatifs de maîtrise.
- Durée et fréquence recommandées des séances.
- Structure détaillée des examens et niveaux de certification éventuels.
- Politique de confidentialité pour le microphone, si des exercices vocaux sont ajoutés.
- Modèle économique éventuel.

---

**État du document :** vision produit consolidée à partir des échanges initiaux. Les éléments marqués comme envisagés ou restant à spécifier ne doivent pas être traités comme des décisions techniques déjà prises.


## 21. Représentations musicales personnalisables

L'utilisateur doit pouvoir choisir la représentation visuelle qui l'aide le mieux à comprendre, mémoriser et manipuler une notion musicale. La représentation ne doit pas être imposée par l'exercice.

### Modes de représentation envisagés

- **Cercle de notes :** représentation circulaire des 12 notes chromatiques, avec visualisation des intervalles, degrés, relations et déplacements.
- **Keyboard :** clavier de piano interactif pour visualiser les notes, intervalles, accords, renversements et voicings.
- **Noms de notes :** notation textuelle (Do, Ré, Mi… ou C, D, E…), avec choix de nomenclature.
- **Notation musicale :** portée et symboles conventionnels, lorsque cela sert l'objectif.
- **Vue degrés / fonctions :** chiffres romains, degrés, fonctions et relations tonales.
- **Vue intervalles :** distances et relations entre notes, avec une présentation visuelle adaptée à l'exercice.

### Comportement UX

- Sélecteur de présentation accessible depuis les exercices et les préférences.
- Possibilité de changer de représentation sans perdre l'exercice en cours.
- Préférence mémorisée par utilisateur, avec possibilité de revenir à la représentation recommandée.
- L'exercice doit conserver une source musicale et une réponse attendue identiques, quelle que soit la présentation.
- Certaines évaluations pourront volontairement masquer les aides visuelles ou imposer une représentation neutre afin de vérifier la reconnaissance auditive réelle.
- Ne pas afficher automatiquement les notes ou la structure si l'objectif est précisément de les reconnaître à l'oreille.

Le cercle de notes doit être conçu comme un outil musical fonctionnel, pas comme une décoration : il doit pouvoir montrer les relations chromatiques et tonales, les intervalles, les degrés et les déplacements. Il faudra décider précisément des modes d'affichage et éviter de mélanger plusieurs systèmes de notation sans explication.

## 22. Analytics — progression quotidienne, hebdomadaire et mensuelle

Ajouter un espace de visualisation de la progression qui permette de comprendre l'évolution dans le temps, et pas seulement d'afficher un score global.

### Périodes

- Vue quotidienne : séances, temps d'entraînement, exercices réalisés, précision et compétences travaillées.
- Vue hebdomadaire : régularité, volume, évolution des résultats et compétences consolidées ou à revoir.
- Vue mensuelle : tendances, rétention, progression par domaine et comparaison avec les périodes précédentes.
- Historique étendu : évolution à long terme et consultation des anciennes évaluations.
- Possibilité future de choisir une période personnalisée.

### Indicateurs envisagés

- Temps réellement consacré à l'entraînement.
- Nombre et type d'exercices terminés.
- Précision et temps de réponse, par compétence.
- Évolution de la stabilité de reconnaissance.
- Résultats des évaluations et examens.
- Rétention après réactivation espacée.
- Compétences consolidées, fragiles ou en progression.
- Régularité des séances.

### Visualisations

- Graphiques de tendance par jour, semaine et mois.
- Calendrier d'activité ou heatmap.
- Comparaison entre domaines (intervalles, accords, degrés, rythme, etc.).
- Historique des évaluations.
- Vue synthétique des progrès et des priorités pédagogiques.

### Règles de conception des métriques

- Distinguer clairement activité, performance immédiate, maîtrise et rétention.
- Ne pas présenter le temps passé ou le nombre de réponses comme une preuve de progrès auditif.
- Afficher les tailles d'échantillon et signaler les données insuffisantes.
- Comparer des évaluations comparables, sans prétendre qu'un exercice plus facile représente une amélioration.
- Expliquer pourquoi une compétence est considérée comme consolidée ou fragile.
- Relier les graphiques aux recommandations du moteur adaptatif : chaque donnée importante doit pouvoir aider l'utilisateur à décider quoi pratiquer ensuite.

## 23. Instrument Engine — identité sonore et bibliothèque d'instruments

L'application doit intégrer une bibliothèque d'instruments dédiée à ses expériences audio. Les instruments ne sont pas de simples habillages : ils rendent les exercices plus agréables, plus musicaux et permettent de vérifier le transfert auditif entre timbres.

### Familles et instruments envisagés

- **Piano :** plusieurs caractères et registres, pour les références tonales, les notes, les intervalles, les accords et les progressions.
- **Electric Piano (EP) :** plusieurs couleurs d'EP/Rhodes et textures adaptées aux exercices harmoniques.
- **Pads :** particulièrement importants pour les drones, avec des sons doux, stables, enveloppants et agréables à maintenir dans la durée.
- **Guitares :** timbres adaptés aux notes, intervalles, accords et contextes musicaux.
- **Saxophone :** timbre mélodique expressif pour les exercices de reconnaissance et de transfert.
- **Autres familles possibles :** orgue, basse, cordes, cuivres, synthétiseurs et percussions selon les besoins pédagogiques et les packs disponibles.

### Drones en Pads

Les drones doivent pouvoir utiliser des pads musicaux plutôt qu'une simple sinusoïde ou un son de référence austère.

Prévoir :
- Pads continus et sans clic de boucle perceptible.
- Attaque et relâchement progressifs.
- Plusieurs textures et densités harmoniques.
- Réglage de volume et de registre.
- Possibilité de drone simple, basse + pad ou plusieurs notes.
- Contrôle de la fondamentale et de la tonalité.
- Transitions propres lors des changements de notes.
- Niveau sonore stable et confortable sur de longues sessions.

La texture doit rester suffisamment stable pour ne pas masquer les notes ou les tensions que l'exercice demande d'entendre. Un drone riche ne doit pas rendre la réponse ambiguë.

### Usage pédagogique des instruments

- L'instrument peut être sélectionné dans les exercices libres et le Playground.
- Le moteur peut choisir automatiquement un timbre adapté à l'objectif pédagogique.
- Les exercices de transfert doivent faire varier les timbres pour éviter l'apprentissage d'un son unique.
- Les évaluations doivent pouvoir utiliser des timbres inconnus ou moins familiers, de façon contrôlée.
- Le timbre ne doit pas introduire d'indice involontaire qui révèle la réponse.
- La bibliothèque doit permettre de distinguer le choix esthétique de l'utilisateur et les exigences de calibration des évaluations.

## 24. Réutilisation et évolution du dépôt Sample-Pack

Un dépôt de packs audio existe déjà séparément : **[amiel767/Sample-Pack](https://github.com/amiel767/Sample-Pack)**. Il ne s'agit pas du dépôt EarTraining et il ne faut pas le confondre avec celui-ci.

L'inspection du README et du manifest de ce dépôt montre qu'il contient actuellement 34 packs, annoncés pour un total de 636 MB :

| Famille | Nombre de packs |
|---|---:|
| Piano | 8 |
| Electric piano | 10 |
| Pad | 8 |
| Sax | 4 |
| Drumstation | 2 |
| Brass | 1 |
| Strings | 1 |
| **Total** | **34** |

Le dépôt comprend un `manifest.json` qui décrit les packs avec notamment leur identifiant, nom, famille instrumentale, taille, empreinte SHA-256 et URL de téléchargement. Le README décrit un flux de téléchargement depuis les Releases, avec vérification SHA-256 avant installation et évitement du téléchargement des packs déjà présents.

### Orientation pour EarTraining

- Considérer Sample-Pack comme une bibliothèque source existante à évaluer et à réutiliser lorsque les formats, licences et besoins audio sont compatibles.
- Ne pas supposer que les packs sont immédiatement intégrables dans EarTraining : le dépôt les décrit actuellement comme des assets pour SoundStage Mixer. Il faudra vérifier le format binaire, le moteur de lecture, les métadonnées, les performances et les conditions de redistribution.
- Prévoir ultérieurement des packs supplémentaires spécifiquement utiles à EarTraining, notamment des pads de drones, des pianos, guitares, EP, saxophones et autres timbres pertinents.
- Garder les packs et leurs téléchargements séparés de l'APK lorsque cela est techniquement et économiquement pertinent.
- Étudier un catalogue de packs avec taille, famille, aperçu audio, statut installé/téléchargeable et gestion de l'espace.
- Prévoir téléchargement à la demande, vérification d'intégrité, reprise en cas d'interruption et absence de doublons.
- Concevoir une stratégie de packs de base suffisamment légère pour permettre une première utilisation rapide, puis proposer des extensions.
- Ne pas télécharger toute la bibliothèque automatiquement : le poids actuel annoncé (636 MB) rend nécessaire une gestion explicite du stockage et du réseau.

La compatibilité technique et la stratégie de livraison des packs seront décidées pendant la conception de l'Audio Engine. Aucune modification du dépôt Sample-Pack n'est incluse dans cette mise à jour du plan.

## 25. Mise à jour du périmètre UX et des critères de réussite

Les trois expériences visuelles représentatives initialement retenues restent prioritaires :
1. Home & Learning Journey.
2. Training Experience.
3. Drone Studio.

Elles doivent désormais intégrer ou anticiper :
- le choix de représentation musicale (cercle, clavier, noms, notation et vues de degrés) ;
- les graphiques de progression et l'accès aux périodes quotidienne, hebdomadaire et mensuelle ;
- le choix de timbre lorsque pertinent ;
- les pads de drones et les contrôles d'écoute ;
- l'état des packs audio installés et disponibles, sans transformer les exercices en gestionnaire de fichiers.

Le design system doit définir des composants cohérents pour les cercles de notes, claviers, visualisations de progression, sélecteurs de timbre, contrôles de drone, lecteurs d'aperçu et états de téléchargement.

Les critères de réussite incluent désormais :
- l'utilisateur peut choisir une représentation adaptée sans altérer la validité de l'exercice ;
- les évaluations savent masquer les aides visuelles lorsqu'elles fausseraient la mesure ;
- les graphiques distinguent pratique, performance et maîtrise durable ;
- les instruments rendent l'écoute plus engageante sans compromettre la précision pédagogique ;
- les drones en pads restent agréables, stables et suffisamment transparents pour l'entraînement ;
- les packs sont gérés de façon efficace, vérifiable et respectueuse du stockage.

## 26. Mascottes et coachs — personnages récurrents et expressivité

EarTraining intégrera **trois personnages récurrents** qui incarnent les coachs de l'expérience. Ils ne sont pas de simples illustrations décoratives : ils accompagnent les apprentissages, réagissent aux actions de l'utilisateur et donnent une identité reconnaissable à l'application.

### Direction artistique

- La référence graphique demandée est **le style de dessin des personnages de Duolingo**, avec une proximité visuelle assumée : personnages illustrés en 2D, formes lisibles et mémorables, silhouettes immédiatement reconnaissables, expressions faciales très expressives et langage corporel exagéré mais clair.
- Il faut viser cette famille esthétique plutôt qu'un rendu 3D réaliste, des mascottes génériques ou un style d'illustration académique.
- Les personnages, leurs silhouettes, leurs vêtements, leurs détails, leurs couleurs et leur univers doivent toutefois être originaux et propres à EarTraining : ne pas reproduire Duo, les personnages existants de Duolingo, leurs noms, leurs éléments distinctifs ni leur identité de marque.
- Chaque personnage doit rester identifiable en petit format, dans les bulles de dialogue, les écrans d'exercice, les notifications et les animations.
- Définir une feuille de modèle cohérente par personnage : vues et proportions, palette, expressions, poses, gestes, animations et règles de mise en scène.

### Les trois personnages

1. **Le musicien — coach de pratique**
   - Personnage humain masculin.
   - Accompagne les activités concrètes : reproduction, intervalles, accords, clavier, guitare, accompagnement, improvisation et application musicale.
   - Attitude de musicien curieux et passionné ; peut montrer, mimer ou suggérer un geste musical.

2. **L'exploratrice — coach de compréhension**
   - Personnage humain féminin.
   - Guide les découvertes et les explications : degrés, fonctions harmoniques, progressions, tensions, résolutions, analyse et évaluations.
   - Attitude vive, observatrice et méthodique ; aide à formuler ce qui vient d'être entendu sans transformer chaque exercice en cours théorique.

3. **L'esprit musical — coach de perception et mascotte centrale**
   - Créature originale située entre un petit animal et un esprit sonore.
   - Incarne l'écoute, la perception, les sensations et la curiosité musicale.
   - Peut flotter, rebondir et réagir visuellement aux sons ; ses changements d'expression et de posture peuvent évoquer la tension, la détente, la surprise, l'attirance ou la résolution.
   - Constitue la mascotte centrale et le symbole sensoriel d'EarTraining.

### Affectation contextuelle

Les coachs se relaient selon la nature de l'exercice, sans être enfermés dans une affectation rigide. Un même parcours peut faire intervenir plusieurs personnages lorsque cela sert la pédagogie. Exemples d'affectation par défaut :

- Notes, intervalles et perception : esprit musical.
- Reconnaissance et pratique des accords : musicien.
- Degrés, fonctions et compréhension harmonique : exploratrice.
- Drone Studio et exploration des couleurs : esprit musical.
- Accompagnement et application : musicien.
- Examens, défis et interprétation des résultats : exploratrice.
- Pocket Mode : esprit musical, avec interventions compatibles avec une expérience audio-first.
- Missions, progression et récompenses : les trois personnages peuvent intervenir en alternance.

La sélection doit rester contextuelle et cohérente avec l'objectif pédagogique, le ton de l'activité et le moment du parcours. Éviter les apparitions arbitraires ou répétitives.

### Expression, mouvement et communication

Les personnages sont **muets : aucune phrase parlée ni voix dialoguée**. Leur communication combine trois canaux :

- **Expressions et langage corporel :** joie, surprise, doute, concentration, réflexion, frustration légère, encouragement, fierté, curiosité, etc.
- **Vocalisations non verbales :** petits rires, soupirs, sons de surprise, fredonnements, réactions et encouragements sonores. Ces sons ne doivent pas devenir des dialogues parlés.
- **Textes et bulles :** tous les messages compréhensibles, conseils, explications, réactions et petites plaisanteries sont affichés à l'écran sous forme de texte. Les bulles doivent rester courtes, lisibles et utiles.

Prévoir notamment :
- Des chorégraphies et petites séquences animées récurrentes, avec un caractère propre à chaque personnage.
- Des animations de célébration, de découverte, d'encouragement, d'hésitation, d'erreur et de réussite.
- Des réactions synchronisées avec les événements réels de l'exercice : réponse correcte ou incorrecte, série de réussites, découverte d'une notion, progression, fin de mission ou résultat d'évaluation.
- Des animations d'attente et de transition discrètes, sans détourner l'attention de l'écoute.
- Des vocalisations désactivables et des animations suffisamment légères pour ne pas ralentir l'application ni perturber les exercices audio-first.

### Règles UX et pédagogiques

- Les personnages accompagnent l'apprentissage mais ne donnent pas involontairement la réponse avant que l'utilisateur ait écouté.
- Pendant une évaluation, leurs expressions, gestes et textes ne doivent pas révéler la réponse ni fournir d'indice non prévu par le protocole.
- Dans Pocket Mode, ne pas dépendre de la lecture d'une bulle ou de l'observation d'une animation pour poursuivre l'activité.
- Les messages doivent être contextualisés, concis et cohérents avec la personnalité de chaque coach ; éviter les encouragements génériques répétés.
- Les animations et chorégraphies sont des éléments de personnalité et de récompense, pas une interruption systématique de chaque exercice.
- Prévoir des préférences permettant de réduire ou désactiver les animations et les vocalisations.

### Livrables de conception à prévoir

- Fiches de personnalité et rôle pédagogique des trois coachs.
- Concepts visuels originaux et feuilles de modèle cohérentes.
- Bibliothèque d'expressions, poses, gestes et chorégraphies.
- Inventaire des états et événements de l'application auxquels chaque personnage peut réagir.
- Bibliothèque de vocalisations non verbales et textes contextuels.
- Règles d'apparition, de rotation et de fréquence pour préserver la concentration.
- Spécifications d'intégration et de performance pour Android.

Les mascottes deviennent un élément transversal du système UX et du langage visuel d'EarTraining. Elles doivent renforcer l'attachement à l'application et rendre l'apprentissage vivant, sans infantiliser le contenu musical ni compromettre la qualité de l'entraînement auditif.

### Précision visuelle du troisième coach — créature-esprit chromatique

Les deux images de référence fournies par l'utilisateur précisent fortement la conception de l'esprit musical :

- Petite créature compacte, non humanoïde, à mi-chemin entre un animal stylisé et un esprit.
- Silhouette très simple, immédiatement reconnaissable, pouvant évoquer un petit chat stylisé sans devoir être un chat réaliste.
- Grandes formes lisibles, oreilles pointues possibles, queue expressive et surtout de très grands yeux capables de porter l'essentiel des émotions.
- Graphisme 2D stylisé, aplats de couleur et contours/silhouette nets ; éviter les détails anatomiques, textures réalistes et ornements superflus.
- Les références servent à comprendre la simplicité de la silhouette et son expressivité, pas à reproduire exactement un personnage existant.

#### Couleur évolutive

La créature doit pouvoir changer de couleur de manière visible et fluide, avec une inspiration générale des âmes colorées du film *Soul* :

- La couleur du personnage peut évoluer selon son état expressif, son énergie et le contexte musical.
- Les changements peuvent être doux ou plus marqués selon l'événement : découverte, curiosité, écoute attentive, tension, détente, surprise, réussite ou célébration.
- La couleur peut être accompagnée d'une légère variation de luminosité ou d'un halo discret, sans rendre l'effet lumineux obligatoire ni surcharger le dessin.
- Définir une palette cohérente et une logique de transition pour éviter des changements arbitraires ou purement décoratifs.
- La couleur ne doit jamais servir d'indice involontaire sur la bonne réponse pendant un exercice ou une évaluation.

La créature peut aussi adopter des poses musicales — jouer d'un instrument, battre la mesure, danser ou effectuer de petites chorégraphies — tout en conservant une silhouette simple et une animation lisible.

Cette précision complète la direction artistique de la section 26 : l'esprit musical est une mascotte chromatique, minimaliste et extrêmement expressive, distincte des deux coachs humains.

## 27. Architecture pédagogique — première structuration du curriculum

**Statut : proposition de travail à valider.** Cette section transforme les six domaines de compétences déjà retenus en une architecture d'apprentissage exploitable. Elle ne fixe pas encore les seuils chiffrés de maîtrise ni la totalité des leçons.

### 27.1 Principe d'organisation : un curriculum en réseau, pas une seule ligne

EarTraining ne doit pas imposer le même parcours à tous les utilisateurs. Le programme est organisé en domaines et en compétences reliées par des prérequis. Le diagnostic estime le point de départ de chaque compétence ; le moteur construit ensuite un parcours adapté.

Trois règles structurent le curriculum :

- **Un socle commun, plusieurs points d'entrée :** les débutants peuvent commencer par les fondations ; les musiciens expérimentés peuvent passer un diagnostic et accéder directement aux compétences pertinentes.
- **Des domaines parallèles :** le rythme, l'écoute des timbres et certaines activités de perception peuvent être introduits tôt, sans attendre la maîtrise complète de l'harmonie.
- **Des dépendances explicites :** une compétence avancée ne doit pas être proposée comme acquise que si les prérequis nécessaires ont été vérifiés, ou si un diagnostic démontre qu'ils sont déjà maîtrisés.

### 27.2 Les grandes étapes de progression

Ces étapes décrivent une progression de complexité, pas des niveaux rigides ni des durées fixes.

| Étape | Objectif | Compétences principales |
|---|---|---|
| 0. Calibration | Comprendre le point de départ et les conditions d'écoute | Consignes, volume, latence, familiarité musicale, diagnostic initial |
| 1. Écouter | Développer l'attention auditive et les repères | Hauteur, grave/aigu, contour mélodique, répétition, contraste, pulsation |
| 2. Discriminer | Entendre les différences entre éléments proches | Intervalles simples, mouvement mélodique, qualités d'accords, motifs rythmiques |
| 3. Identifier | Associer une perception à une catégorie musicale | Noms d'intervalles, triades, septièmes, degrés et fonctions élémentaires |
| 4. Relier | Comprendre les éléments dans un contexte | Tonalité, basse, progression, cadence, résolution, relations entre accords |
| 5. Anticiper | Prévoir auditivement ce qui peut suivre | Direction mélodique, fonction, mouvement de basse, résolution, continuité rythmique |
| 6. Appliquer | Utiliser l'écoute dans une situation musicale | Accompagnement, reproduction, choix de voicings, transcription guidée, improvisation |
| 7. Transférer | Vérifier une compétence hors de son contexte d'apprentissage | Nouvelles tonalités, registres, timbres, dispositions, tempos et contextes musicaux |

Le passage d'une étape à la suivante dépend des résultats observés, et non du seul nombre de leçons terminées ou de l'XP accumulée.

### 27.3 Les parcours de compétences

#### A. Hauteur, notes et intervalles

1. Distinguer grave et aigu.
2. Repérer une note répétée ou différente.
3. Reconnaître un mouvement ascendant, descendant ou stable.
4. Comparer deux distances sonores sans devoir les nommer.
5. Discriminer les intervalles mélodiques.
6. Discriminer les intervalles harmoniques.
7. Identifier les intervalles avec une référence, puis sans référence.
8. Retrouver un intervalle dans une mélodie ou un contexte instrumental.
9. Reproduire ou chanter une note, un intervalle ou un motif lorsque le matériel le permet.
10. Transférer la reconnaissance à d'autres tonalités, octaves et timbres.

#### B. Intelligence des accords

1. Distinguer un son isolé de plusieurs sons simultanés.
2. Comparer une sonorité stable, sombre, lumineuse ou tendue sans imposer ces qualificatifs comme des vérités universelles.
3. Discriminer les triades majeures, mineures, diminuées et augmentées.
4. Identifier fondamentale et qualité lorsque l'exercice le demande.
5. Reconnaître les renversements et les changements de disposition.
6. Introduire les accords de septième et leurs contrastes.
7. Discriminer les qualités proches, notamment maj7 et dominante 7, m7 et autres couleurs voisines.
8. Reconnaître les extensions, tensions et altérations progressivement.
9. Reconnaître des accords sans fondamentale explicite et dans des voicings variés.
10. Retrouver les mêmes qualités dans une progression et avec plusieurs timbres.

#### C. Tonalité et intelligence harmonique

1. Entendre une note de référence et un centre tonal.
2. Explorer les notes autour d'une tonique avec un drone.
3. Ressentir et comparer stabilité, tension, attraction et résolution.
4. Introduire les degrés et leur nomenclature.
5. Distinguer les grandes fonctions : tonique, sous-dominante et dominante.
6. Reconnaître les mouvements harmoniques simples.
7. Identifier les cadences et progressions courantes.
8. Relier accords, degrés, basse et fonction.
9. Explorer les emprunts modaux et les changements de centre tonal.
10. Anticiper et expliquer des mouvements harmoniques dans des contextes variés.

L'expérience par drone doit précéder ou accompagner l'introduction des étiquettes théoriques lorsque cela améliore la compréhension auditive.

#### D. Intelligence rythmique — parcours parallèle

1. Sentir et maintenir une pulsation.
2. Distinguer pulsation et rythme joué.
3. Comparer des durées et subdivisions.
4. Reconnaître et reproduire des motifs courts.
5. Comprendre les accents et les mesures.
6. Discriminer des motifs plus complexes et des syncopes.
7. Travailler les changements de tempo et les mesures composées.
8. Introduire progressivement les polyrythmies.
9. Maintenir une pulsation tout en écoutant une autre partie.
10. Appliquer le rythme à des contextes musicaux et instrumentaux variés.

Le rythme ne doit pas être relégué à une phase tardive : il peut être entraîné dès les premières séances, avec une difficulté adaptée.

#### E. Timbres et contexte musical — parcours transversal

1. Découvrir les différences de familles sonores.
2. Distinguer les paramètres de timbre sans confondre timbre et hauteur.
3. Reconnaître une même note ou structure avec plusieurs instruments.
4. Repérer un élément dans un contexte simple, puis dans un mélange.
5. Réduire progressivement la familiarité du timbre utilisé.
6. Vérifier le transfert sans faire du timbre un indice de réponse.

Les styles (gospel, jazz, blues, classique et autres) servent de contextes d'application et de découverte, pas de catégories de niveau obligatoires.

#### F. Application musicale — intégration progressive

1. Retrouver une note ou un motif entendu.
2. Reproduire une ligne simple.
3. Identifier une basse ou un changement d'accord.
4. Anticiper un changement harmonique.
5. Choisir des notes ou accords compatibles avec un contexte donné.
6. Accompagner une progression avec des choix guidés.
7. Comparer des voicings et des mouvements de voix.
8. Compléter ou reproduire une progression.
9. Improviser à partir de contraintes auditives simples.
10. Réutiliser les compétences dans des contextes nouveaux et moins guidés.

### 27.4 Structure commune d'une compétence

Chaque compétence du curriculum doit être décrite avec la même fiche de référence :

- Identifiant stable et nom de la compétence.
- Domaine et compétences prérequises.
- Objectif auditif observable.
- Expérience de découverte (« Feel »).
- Explication et vocabulaire introduits (« Discover »).
- Exercices de reconnaissance et de discrimination.
- Exercices de rappel sans aide.
- Exercices d'application en contexte.
- Variantes contrôlées : tonalité, registre, voicing, timbre, tempo et densité.
- Erreurs et confusions que le moteur doit détecter.
- Critères de maîtrise et conditions de réévaluation différée.
- Critères de transfert vers des stimuli non rencontrés.
- Aides visuelles et auditives autorisées ou masquées selon le type d'évaluation.

Cette structure doit permettre d'ajouter de nouvelles compétences sans inventer un format pédagogique différent à chaque fois.

### 27.5 Progression à l'intérieur d'une compétence

Une compétence ne doit pas être déclarée maîtrisée après une seule bonne réponse. Le moteur doit distinguer au minimum :

1. **Découverte :** l'utilisateur explore la notion, avec guidage.
2. **Familiarisation :** il commence à reconnaître les contrastes.
3. **Reconnaissance assistée :** il réussit avec des indices ou des choix proposés.
4. **Reconnaissance autonome :** il identifie sans aide déterminante.
5. **Stabilité :** il réussit de manière répétée, dans plusieurs essais comparables.
6. **Rétention :** il conserve la compétence après un délai.
7. **Transfert :** il réussit avec des variations et des contextes non familiers.
8. **Application :** il sait réutiliser la compétence dans une situation musicale.

Ces états ne sont pas nécessairement tous strictement linéaires : certaines compétences peuvent être appliquées avec guidage avant d'atteindre une reconnaissance autonome complète. Le profil doit conserver cette distinction.

### 27.6 Diagnostic initial et placement

Le diagnostic ne doit pas être un examen long et intimidant. Il doit estimer progressivement les compétences utiles au placement :

- proposer des tâches courtes issues de plusieurs domaines ;
- commencer avec des stimuli accessibles et ajuster la difficulté ;
- distinguer absence de connaissance théorique et difficulté perceptive ;
- éviter de conclure à une faiblesse sur la base d'un petit nombre de réponses ;
- repérer les compétences déjà solides pour éviter de faire recommencer inutilement tout le programme ;
- identifier les zones incertaines à vérifier lors des premières séances.

Le placement est révisable : les performances observées pendant les entraînements peuvent corriger l'estimation initiale.

### 27.7 Principes de maîtrise et de validation

Les seuils numériques définitifs restent à définir après prototypage et collecte de données. Les règles de fond sont néanmoins les suivantes :

- Une réussite isolée ne suffit pas à valider une compétence.
- L'exactitude doit être interprétée avec le temps de réponse et la taille de l'échantillon.
- Les aides, choix multiples et indices visuels doivent être enregistrés pour qualifier le niveau d'autonomie.
- Les variations de stimuli doivent être contrôlées afin de mesurer une vraie compétence et non la mémorisation d'un exemple.
- La rétention doit être mesurée sur des essais différés.
- Le transfert doit employer des variations non utilisées dans l'apprentissage.
- Une compétence fragile peut être réactivée sans effacer les acquis précédents.
- Les critères doivent être adaptés au type de compétence : les seuils d'une tâche rythmique ne se déduisent pas automatiquement de ceux d'une tâche de reconnaissance d'accords.

### 27.8 Décisions encore nécessaires pour finaliser le curriculum

- Déterminer le niveau de granularité des leçons et la taille des unités de progression.
- Établir les prérequis exacts entre compétences et les exceptions possibles.
- Définir les variantes minimales nécessaires pour valider chaque compétence.
- Fixer les intervalles de réévaluation et les règles de répétition espacée.
- Définir les seuils quantitatifs à partir de prototypes et de tests, et non arbitrairement.
- Établir la liste complète des exercices disponibles pour chaque compétence.
- Déterminer les compétences incluses dans le premier MVP et celles reportées aux versions suivantes.

Cette architecture est une première proposition de curriculum. Elle doit être confrontée à des scénarios d'apprentissage réels avant de devenir la spécification pédagogique définitive.

## 28. Catalogue d'exercices — intervalles et accords

**Statut : catalogue fonctionnel initial, à prototyper et à valider.** Cette section décrit les premières familles d'exercices que le moteur devra pouvoir générer. Les identifiants sont stables afin de faciliter leur référence dans les futurs écrans, données, tests et outils d'analyse. Les exemples de séquences ne constituent pas encore un programme de leçons définitif.

### 28.1 Contrat commun à tous les exercices

Chaque exercice généré doit être une instance vérifiable d'un modèle d'exercice. Il ne suffit pas de choisir aléatoirement des notes ou un fichier audio.

Chaque modèle doit définir :

- **Identifiant et version :** identifiant stable, version du modèle et domaine de compétence.
- **Objectif :** capacité auditive précise que l'exercice cherche à développer ou évaluer.
- **Prérequis :** notions nécessaires, ou niveau de guidage à prévoir si elles ne sont pas encore acquises.
- **Consigne :** instruction courte, compréhensible et adaptée au mode de pratique.
- **Recette du stimulus :** paramètres musicaux et règles de génération du son.
- **Réponse attendue :** réponse canonique, variantes acceptées et logique de correction explicite.
- **Interaction :** choix, comparaison, réponse libre, clavier, reproduction ou autre action.
- **Aides :** répétition, référence tonale, représentation visuelle, choix proposés ou explication ; chaque aide utilisée doit être enregistrée.
- **Variantes :** dimensions que le moteur peut modifier sans changer l'objectif de l'exercice.
- **Feedback :** réaction immédiate, explication éventuelle et possibilité de réécoute.
- **Mesures :** exactitude, temps de réponse, nombre de réécoutes, aides utilisées, hésitations et erreurs typiques.
- **Conditions de validité :** contrôles empêchant un stimulus ambigu, inaudible, trop masqué ou incompatible avec la consigne.

Le moteur doit séparer le **contenu musical** de sa **réalisation sonore** : une même question musicale peut être rendue par plusieurs instruments, tandis que la réponse attendue reste identique.

### 28.2 Famille A — intervalles, hauteur et relations entre notes

Le parcours des intervalles doit progresser de l'écoute d'une différence vers la reconnaissance autonome, puis vers la réutilisation dans des contextes musicaux. Il ne doit pas présupposer l'oreille absolue : la plupart des exercices portent sur des relations entre sons, pas sur l'identification d'une note sans référence.

#### INT-001 — Même note ou note différente

- **Objectif :** détecter une répétition ou un changement de hauteur.
- **Stimulus :** deux notes successives, avec timbre et durée contrôlés.
- **Action :** répondre « identiques » ou « différentes ».
- **Progression :** commencer par des écarts nets, puis rapprocher les hauteurs ; faire varier le registre et, dans une étape séparée, le timbre.
- **Vérification :** éviter que le changement de timbre, de volume ou d'enveloppe sonore soit le seul indice de réponse.
- **Confusions suivies :** tendance à déclarer différentes deux notes identiques rendues par des sons différents ; difficulté avec les petits écarts.

#### INT-002 — Direction mélodique

- **Objectif :** entendre si la seconde note monte, descend ou reste identique.
- **Stimulus :** deux notes jouées successivement.
- **Action :** choisir ascendant, descendant ou stable.
- **Progression :** utiliser d'abord des écarts faciles à percevoir, puis réduire l'écart et varier les registres.
- **Extension :** demander de reproduire le mouvement avec la voix ou une interface de notes lorsque cette interaction est disponible.
- **Confusions suivies :** inversion du sens, confusion entre répétition et petit mouvement.

#### INT-003 — Comparer la taille de deux intervalles

- **Objectif :** comparer des distances auditives sans exiger leur nom.
- **Stimulus :** deux intervalles successifs, présentés avec des départs contrôlés.
- **Action :** dire lequel est le plus large, ou s'ils ont la même taille.
- **Progression :** commencer avec des distances très contrastées, puis utiliser des intervalles voisins.
- **Garde-fou :** neutraliser les différences de volume, de durée et de registre qui pourraient donner un indice non pertinent.
- **Confusions suivies :** jugement fondé sur la hauteur finale plutôt que sur la distance parcourue.

#### INT-004 — Intervalles mélodiques : discrimination identique ou différente

- **Objectif :** reconnaître si deux mouvements mélodiques ont la même distance.
- **Stimulus :** deux paires de notes jouées l'une après l'autre ; la seconde paire peut être transposée.
- **Action :** répondre identique ou différent.
- **Progression :** commencer avec le même registre et la même direction, puis introduire transposition, directions différentes et timbres variés.
- **Garde-fou :** une transposition ne doit pas transformer une réponse identique en réponse différente ; la tâche porte sur la relation, pas sur la hauteur absolue.

#### INT-005 — Intervalle mélodique à reconnaître

- **Objectif :** associer une relation entendue à une catégorie d'intervalle.
- **Stimulus :** deux notes successives, ascendantes ou descendantes.
- **Action :** sélectionner ou nommer l'intervalle.
- **Progression :** démarrer avec un petit ensemble de catégories clairement différenciées ; élargir ensuite aux intervalles voisins et aux octaves composées.
- **Aides graduelles :** choix limités au début, puis réponse libre ou rappel sans liste.
- **Confusions suivies :** catégories voisines, dépendance à une seule mélodie de référence, réussite uniquement dans une direction.

#### INT-006 — Intervalle harmonique à reconnaître

- **Objectif :** identifier la relation entre deux notes entendues simultanément.
- **Stimulus :** deux notes simultanées, avec registre, durée et équilibre des voix contrôlés.
- **Action :** choisir ou nommer l'intervalle.
- **Progression :** commencer avec des intervalles suffisamment séparés et lisibles ; rapprocher ensuite les registres et varier les renversements de registre.
- **Garde-fou :** éviter les sons trop denses ou les timbres qui masquent une des deux notes. Le volume relatif des notes doit rester contrôlé.
- **Confusions suivies :** confusion entre intervalle mélodique et harmonique, écoute de la note supérieure seulement ou de la note inférieure seulement.

#### INT-007 — Identifier avec et sans note de référence

- **Objectif :** distinguer la reconnaissance relative avec ancrage de la reconnaissance sans aide de référence.
- **Stimulus :** un intervalle précédé, dans la variante guidée, d'une note ou d'un drone de référence.
- **Action :** identifier la relation, puis refaire une tâche comparable sans référence.
- **Progression :** retirer progressivement la référence, sans confondre cette progression avec un test d'oreille absolue.
- **Mesure :** enregistrer explicitement la condition « référence présente » ou « référence absente ».

#### INT-008 — Reconnaître un intervalle dans une courte mélodie

- **Objectif :** repérer une relation connue au milieu d'une phrase musicale.
- **Stimulus :** motif de quelques notes contenant un intervalle cible, avec possibilité de distracteurs.
- **Action :** identifier le mouvement ou l'intervalle demandé, éventuellement en choisissant sa position.
- **Progression :** motif court et isolé, puis phrase plus longue, rythme varié et notes de contexte.
- **Garde-fou :** le rythme ou l'articulation ne doit pas suffire à deviner la réponse si l'objectif est la hauteur.

#### INT-009 — Intervalles sur drone et repère tonal

- **Objectif :** percevoir les relations d'une note ou d'un intervalle avec un centre tonal.
- **Stimulus :** drone stable de référence, suivi d'une note ou d'un intervalle.
- **Action :** comparer la sensation de stabilité, de tension ou de mouvement, puis identifier la relation demandée lorsque le vocabulaire est introduit.
- **Progression :** exploration libre guidée, comparaison de quelques relations, puis identification sans affichage des noms.
- **Garde-fou :** les qualificatifs sensoriels servent de descriptions personnelles ou de repères exploratoires, pas de propriétés universelles imposées.

#### INT-010 — Rappel et reproduction d'intervalles

- **Objectif :** retrouver activement une relation entendue.
- **Stimulus :** note de départ ou motif court, suivi d'une demande de reproduction.
- **Action :** chanter, fredonner, jouer sur un clavier virtuel ou sélectionner les notes reproduites, selon les capacités disponibles.
- **Variantes :** reproduction avec référence, sans référence, après un délai, ou après une courte activité distractrice.
- **Microphone :** toute analyse vocale doit être optionnelle, expliquée et soumise à une politique de confidentialité distincte ; une alternative sans enregistrement doit exister.
- **Mesure :** ne pas confondre justesse de reproduction et capacité à nommer l'intervalle.

#### INT-011 — Transfert d'intervalle entre timbres et registres

- **Objectif :** vérifier que la compétence ne dépend pas d'un son ou d'une octave connus.
- **Stimulus :** intervalle déjà étudié, rendu par un timbre ou dans un registre différent.
- **Action :** réaliser une tâche de comparaison ou d'identification déjà maîtrisée dans un contexte familier.
- **Progression :** varier un paramètre à la fois, puis plusieurs paramètres lorsque le niveau le permet.
- **Garde-fou :** les nouveaux timbres doivent rester suffisamment lisibles et ne pas modifier la relation musicale cible.

#### INT-012 — Identifier une note avec référence (extension distincte)

- **Objectif :** retrouver une hauteur à partir d'une référence donnée, sans supposer l'oreille absolue.
- **Stimulus :** note d'ancrage puis note cible, ou drone et note cible.
- **Action :** trouver la note cible sur un clavier, parmi des choix ou par reproduction.
- **Statut :** extension du parcours de hauteur ; ne doit pas être confondue avec la reconnaissance d'intervalles ni devenir un prérequis universel pour l'entraînement relatif.

### 28.3 Progression proposée pour les intervalles

| Niveau fonctionnel | Exercices dominants | Ce qui est vérifié |
|---|---|---|
| Écoute initiale | INT-001, INT-002 | Détecter un changement et sa direction |
| Discrimination | INT-003, INT-004 | Comparer des distances et des relations |
| Reconnaissance | INT-005, INT-006 | Identifier les intervalles mélodiques et harmoniques |
| Référence et contexte | INT-007, INT-008, INT-009 | Utiliser une référence puis reconnaître en contexte |
| Rappel et application | INT-010 | Reproduire une relation entendue |
| Transfert | INT-011 | Généraliser à des timbres et registres variés |
| Extension de hauteur | INT-012 | Retrouver une note avec un ancrage |

Cette progression peut être réorganisée par le moteur adaptatif : un utilisateur expérimenté peut passer les premières étapes après diagnostic, et une confusion récurrente peut ramener temporairement à une activité de discrimination.

### 28.4 Famille B — accords, qualités, renversements et voicings

Le parcours des accords doit séparer plusieurs questions souvent mélangées : entendre qu'il y a plusieurs notes, reconnaître une qualité, retrouver la fondamentale, distinguer un renversement, comprendre un voicing et reconnaître une fonction dans un contexte. Un exercice ne doit pas demander tout cela à la fois sans l'avoir explicitement annoncé.

#### CHD-001 — Son unique ou accord

- **Objectif :** différencier une note seule d'une superposition simultanée de plusieurs notes.
- **Stimulus :** note isolée ou accord simple, avec durée et niveau sonore contrôlés.
- **Action :** répondre « note » ou « plusieurs notes ».
- **Progression :** commencer par des accords ouverts et lisibles ; introduire ensuite des voicings plus serrés.
- **Garde-fou :** éviter qu'un simple niveau sonore plus élevé révèle les accords.

#### CHD-002 — Même accord ou accord différent

- **Objectif :** détecter si deux événements harmoniques conservent la même identité ou changent.
- **Stimulus :** deux accords successifs ; la variante peut conserver la qualité en changeant de fondamentale, ou conserver la fondamentale en changeant de qualité. Ces deux objectifs doivent être distingués.
- **Action :** répondre identique ou différent selon la consigne explicite.
- **Progression :** commencer avec une dimension modifiée à la fois ; proposer ensuite des variations de registre et de voicing.
- **Garde-fou :** ne pas mélanger « même qualité » et « même accord exact » dans une seule réponse.

#### CHD-003 — Explorer et comparer les couleurs des triades

- **Objectif :** apprendre à entendre les contrastes entre triades sans exiger immédiatement leur nom.
- **Stimulus :** triades majeures, mineures, diminuées et augmentées, dans des conditions contrôlées.
- **Action :** écouter, comparer et décrire librement ou choisir un contraste demandé.
- **Progression :** présenter d'abord deux catégories, puis élargir le nombre de catégories.
- **Feedback :** faire réécouter les deux exemples et attirer l'attention sur la différence pertinente, sans imposer un adjectif émotionnel universel.

#### CHD-004 — Reconnaissance de la qualité d'une triade

- **Objectif :** identifier majeure, mineure, diminuée ou augmentée.
- **Stimulus :** triade dont la fondamentale, le registre et le voicing sont générés de façon contrôlée.
- **Action :** sélectionner la qualité, puis répondre sans liste lorsque la compétence progresse.
- **Progression :** deux qualités contrastées, trois qualités, puis les quatre ; introduire ensuite des voicings et tonalités variés.
- **Confusions suivies :** catégories proches, dépendance à une seule disposition, confusion entre qualité et hauteur globale de l'accord.

#### CHD-005 — Distinguer la fondamentale et la qualité

- **Objectif :** séparer l'identification de la fondamentale de celle de la qualité.
- **Stimulus :** accord avec ou sans fondamentale renforcée à la basse, selon la variante.
- **Action :** répondre à une seule question à la fois : « quelle qualité ? » ou « quelle fondamentale ? ».
- **Progression :** fondamentale clairement audible, puis basse moins évidente et contexte harmonique.
- **Garde-fou :** la fondamentale ne doit pas être déduite uniquement de la note la plus grave si l'exercice porte sur un renversement.

#### CHD-006 — Reconnaître les renversements

- **Objectif :** entendre la position de l'accord et le mouvement de sa basse sans confondre cela avec sa qualité.
- **Stimulus :** même triade présentée à l'état fondamental, premier renversement ou deuxième renversement.
- **Action :** identifier la position, ou dire si deux versions ont la même qualité mais une basse différente.
- **Progression :** une qualité et une tonalité au départ ; augmenter ensuite les qualités et les registres.
- **Mesure :** suivre séparément la reconnaissance de qualité et celle du renversement.

#### CHD-007 — Reconnaître une qualité dans plusieurs voicings

- **Objectif :** reconnaître l'identité harmonique lorsque l'espacement et l'ordre des notes changent.
- **Stimulus :** même accord dans plusieurs dispositions : serrée, ouverte, doublée, répartie entre registres.
- **Action :** identifier la qualité ou comparer deux voicings.
- **Progression :** formes simples, puis dispositions plus espacées et doublées.
- **Garde-fou :** contrôler les notes doublées et les omissions ; la clé de réponse doit refléter exactement les notes réellement présentes.

#### CHD-008 — Distinguer les accords de septième

- **Objectif :** reconnaître les principales qualités d'accords de quatre sons.
- **Stimulus :** familles introduites progressivement : maj7, dominante 7, m7, demi-diminué et diminué 7 selon le niveau.
- **Action :** discriminer d'abord deux qualités, puis identifier parmi plusieurs possibilités.
- **Progression :** les contrastes proches sont introduits après une familiarisation séparée avec chaque famille.
- **Confusions suivies :** maj7 / dominante 7, m7 / demi-diminué, demi-diminué / diminué 7, selon les familles effectivement étudiées.

#### CHD-009 — Laboratoire de confusions d'accords

- **Objectif :** corriger une confusion personnelle détectée par plusieurs essais.
- **Stimulus :** paire ciblée, par exemple maj7 / dominante 7, rendue dans des conditions comparables.
- **Action :** comparaison A/B, discrimination, identification, puis rappel sans choix.
- **Progression :** contraste clair, variations de voicing, déplacement de tonalité, contexte et timbre, puis test différé.
- **Règle :** ne sélectionner une confusion comme difficulté personnelle qu'à partir de données suffisantes ; une erreur isolée ne suffit pas.

#### CHD-010 — Extensions et tensions

- **Objectif :** distinguer les extensions et altérations ajoutées à une structure connue.
- **Stimulus :** accord de référence et variante comportant une note ajoutée, modifiée ou altérée.
- **Action :** détecter le changement, puis identifier la famille de tension lorsque le niveau le permet.
- **Progression :** comparaison avec une seule note modifiée, puis voicings plus complexes et tensions multiples.
- **Garde-fou :** annoncer si l'exercice porte sur la détection d'un changement ou sur l'identification théorique de l'extension ; ces objectifs sont différents.

#### CHD-011 — Accords sans fondamentale explicite

- **Objectif :** reconnaître une structure harmonique dont la fondamentale n'est pas jouée.
- **Stimulus :** voicing rootless contrôlé, avec ou sans contexte de basse ou de progression.
- **Action :** identifier la qualité ou déduire la fonction selon le contexte demandé.
- **Progression :** introduction après maîtrise des qualités et voicings de base.
- **Garde-fou :** un voicing isolé peut permettre plusieurs interprétations ; fournir le contexte nécessaire ou accepter plusieurs analyses musicales valides.

#### CHD-012 — Reconnaître un accord dans une progression

- **Objectif :** retrouver une qualité ou un changement harmonique au sein d'un contexte tonal.
- **Stimulus :** courte progression avec accords précédents et suivants contrôlés.
- **Action :** identifier l'accord cible, son changement de qualité ou son rôle selon la consigne.
- **Progression :** progression lente et claire, puis contexte plus musical, voicings variés et basses moins explicites.
- **Garde-fou :** distinguer l'identification d'une qualité de l'identification d'une fonction ; un même accord peut remplir des rôles différents selon le contexte.

#### CHD-013 — Comparer deux progressions ou deux résolutions

- **Objectif :** entendre les différences entre deux enchaînements harmoniques.
- **Stimulus :** deux progressions partageant une partie du matériau mais différant sur un accord, un voicing ou une résolution.
- **Action :** identifier si elles sont identiques, où elles diffèrent ou laquelle satisfait la consigne.
- **Progression :** une différence localisée, puis plusieurs événements et contextes plus longs.

#### CHD-014 — Rappel et reconstruction d'accords

- **Objectif :** reconstruire une structure entendue plutôt que la reconnaître parmi des choix.
- **Stimulus :** accord joué puis masqué, ou référence de fondamentale suivie d'une demande de construction.
- **Action :** sélectionner les notes sur un clavier, construire l'accord, le chanter ou le jouer si le matériel le permet.
- **Progression :** triades simples, renversements, septièmes, puis voicings.
- **Mesure :** distinguer reconstruction correcte, qualité reconnue et reproduction approximative.

#### CHD-015 — Transfert des accords entre timbres

- **Objectif :** vérifier que l'utilisateur reconnaît une qualité au-delà du son instrumental familier.
- **Stimulus :** même famille d'accords rendue par piano, EP, guitare, orgue, pad ou autres timbres validés.
- **Action :** réaliser une tâche de reconnaissance déjà entraînée.
- **Progression :** timbres familiers, puis timbres moins familiers ; varier un paramètre à la fois avant de combiner timbre, registre et voicing.
- **Garde-fou :** aucun timbre ne doit être systématiquement associé à une seule réponse.

### 28.5 Progression proposée pour les accords

| Niveau fonctionnel | Exercices dominants | Ce qui est vérifié |
|---|---|---|
| Premiers contrastes | CHD-001, CHD-002 | Entendre une superposition et détecter un changement |
| Découverte des qualités | CHD-003 | Explorer les couleurs sans pression de nomenclature |
| Triades | CHD-004, CHD-005 | Reconnaître qualité et fondamentale séparément |
| Structure et voicings | CHD-006, CHD-007 | Distinguer renversement et disposition |
| Septièmes | CHD-008 | Identifier et différencier les familles |
| Confusions personnelles | CHD-009 | Corriger les contrastes difficiles |
| Extensions | CHD-010, CHD-011 | Entendre tensions et structures sans fondamentale |
| Contexte harmonique | CHD-012, CHD-013 | Reconnaître dans les progressions |
| Rappel et transfert | CHD-014, CHD-015 | Reconstruire et généraliser |

### 28.6 Règles musicales de validité et d'absence d'ambiguïté

Ces règles sont essentielles pour éviter qu'un exercice prétende mesurer une capacité qu'il ne peut pas isoler.

- **Hauteur absolue et intervalle relatif :** ne pas demander d'identifier une note absolue lorsqu'aucune référence n'est fournie et que l'exercice vise l'écoute relative. Les deux compétences doivent être séparées.
- **Direction et taille :** le sens montant ou descendant ne doit pas être confondu avec la taille de l'intervalle.
- **Mélodique et harmonique :** une relation jouée successivement et la même relation jouée simultanément sont deux tâches différentes ; leurs résultats sont enregistrés séparément.
- **Enharmonie :** en tempérament égal, certains intervalles écrits différemment peuvent sonner à la même hauteur (par exemple seconde augmentée et tierce mineure). Un exercice purement auditif ne peut pas toujours départager leur orthographe. La correction doit alors accepter l'équivalence sonore, ou fournir un contexte tonal/noté si l'objectif porte sur l'orthographe musicale.
- **Qualité et fondamentale :** reconnaître « majeur » ne signifie pas connaître la note fondamentale ; ces résultats doivent être mesurés séparément.
- **Qualité et inversion :** un renversement conserve la qualité de l'accord tout en changeant la basse ; ne pas considérer ce changement comme un changement de qualité.
- **Voicing et identité harmonique :** une disposition différente ne constitue pas automatiquement un accord différent.
- **Accord rootless :** sans fondamentale ni contexte, plusieurs analyses peuvent être possibles ; l'exercice doit définir les interprétations acceptées.
- **Fonction harmonique :** la fonction dépend du contexte tonal et de la progression, pas uniquement du nom de l'accord isolé.
- **Timbre :** les différences de timbre ne doivent pas révéler la réponse ni modifier la catégorie musicale attendue.

### 28.7 Génération contrôlée des stimuli

Le générateur doit construire les stimuli à partir d'une représentation musicale explicite, puis demander au moteur audio de la rendre.

Pour les intervalles, les paramètres pertinents incluent notamment :
- notes de départ et d'arrivée ;
- distance et orthographe si elle est pertinente ;
- direction ascendante, descendante ou simultanée ;
- registre et octave ;
- durée, articulation et espacement ;
- référence tonale présente ou absente ;
- timbre et niveau sonore ;
- contexte isolé ou motif musical.

Pour les accords, les paramètres pertinents incluent notamment :
- fondamentale et qualité ;
- notes réellement présentes ;
- renversement et note de basse ;
- voicing, espacement, doublures et omissions ;
- registre et durée ;
- contexte isolé ou progression ;
- timbre et équilibre des voix.

Chaque génération doit produire une clé de réponse calculée à partir de la structure musicale, et non déduite du nom du fichier audio ou d'une position de réponse dans l'interface.

Le générateur doit aussi :
- pouvoir reproduire exactement un stimulus pour analyser une erreur ou comparer une réécoute ;
- éviter les répétitions trop proches et les biais de séquence ;
- contrôler la distribution des bonnes réponses et des distracteurs ;
- enregistrer la graine et les paramètres nécessaires à la reproductibilité ;
- vérifier que les choix proposés sont musicalement plausibles et non ambigus ;
- produire des stimuli de validation différents de ceux utilisés pour l'apprentissage.

### 28.8 Données à enregistrer pour chaque tentative

En plus du résultat correct ou incorrect, chaque tentative doit conserver au minimum :

- identifiant et version du modèle d'exercice ;
- identifiant de la compétence ciblée ;
- stimulus généré et paramètres musicaux pertinents ;
- réponse attendue et réponse fournie ;
- moment de présentation et temps de réponse ;
- nombre de réécoutes et répétitions ;
- aides affichées ou utilisées ;
- mode de réponse et représentation visuelle active ;
- timbre, registre, tonalité et contexte ;
- type d'erreur lorsqu'une confusion connue peut être identifiée ;
- conditions techniques utiles à l'interprétation (interruption audio, latence anormale ou stimulus non joué correctement).

Les données techniques ne doivent pas être interprétées comme des erreurs musicales : si l'audio n'a pas été joué correctement, la tentative doit pouvoir être invalidée ou exclue des métriques.

### 28.9 Règles de feedback et rôle des coachs

- Pendant une étape « Feel », laisser d'abord écouter et comparer avant d'afficher les noms théoriques.
- Après une réponse, donner un feedback lié à l'objectif précis de l'exercice ; éviter un simple « correct / incorrect » sans information utile.
- Lors d'une erreur, proposer si pertinent une réécoute contrastée ou une comparaison ciblée.
- Révéler progressivement les explications : perception, relation musicale, puis nomenclature.
- Le coach à l'écran peut encourager ou poser une question, mais ne doit pas annoncer la bonne réponse avant la tentative.
- Pendant une évaluation autonome, réduire ou neutraliser les interventions qui pourraient fournir des indices.
- Les animations, expressions et vocalisations doivent réagir aux événements sans perturber l'écoute ni masquer le stimulus.

### 28.10 Périmètre de réalisation recommandé

Pour le premier prototype pédagogique, implémenter un petit ensemble représentatif plutôt que les quinze modèles de chaque domaine en même temps :

**Intervalles :**
1. INT-001 — même note / note différente.
2. INT-002 — direction mélodique.
3. INT-003 — comparaison de tailles.
4. INT-005 — reconnaissance d'intervalles mélodiques.
5. INT-006 — reconnaissance d'intervalles harmoniques.

**Accords :**
1. CHD-001 — note seule / accord.
2. CHD-003 — exploration des couleurs des triades.
3. CHD-004 — reconnaissance de la qualité d'une triade.
4. CHD-006 — reconnaissance des renversements.
5. CHD-008 — reconnaissance des accords de septième, après validation des triades.

Ce noyau permet de tester le générateur, le rendu audio, la correction, les interactions, les confusions et les mesures avant d'étendre le catalogue. Les autres modèles restent définis comme cibles fonctionnelles, mais ne doivent pas être considérés comme déjà implémentés.

### 28.11 Points à valider par prototypage

- Lisibilité auditive des intervalles et accords avec les timbres retenus.
- Choix des registres et des voicings adaptés à chaque exercice.
- Longueur et rythme des consignes.
- Nombre de catégories simultanément proposées à chaque niveau.
- Utilité réelle des références tonales et des drones selon les compétences.
- Fiabilité de la correction et des réponses alternatives acceptées.
- Mesure pertinente du temps de réponse, en tenant compte de la durée du stimulus et des réécoutes.
- Acceptabilité des exercices de reproduction vocale et disponibilité d'une alternative sans microphone.
- Absence d'indices involontaires dans l'interface, les coachs et les timbres.
- Robustesse du générateur face aux répétitions, aux cas ambigus et aux interruptions audio Android.

Cette première bibliothèque définit les comportements attendus et le périmètre du prototype ; elle ne remplace pas les tests auditifs, pédagogiques et techniques nécessaires avant de figer les exercices.

## 29. Custom Exercises — entraînements personnalisés et génération ouverte

### 29.1 Objectif produit

Custom Exercises est un espace de création et de pilotage d'entraînements. Il doit permettre à l'utilisateur de travailler une compétence précise, de combiner plusieurs domaines ou de construire une routine personnelle, sans être enfermé dans les parcours prédéfinis.

Le catalogue livré avec l'application constitue une bibliothèque de modèles et de règles, pas une limite au nombre de séances possibles. Le système doit générer de nouvelles variantes à partir de paramètres musicaux contrôlés, de contraintes pédagogiques et du profil de l'utilisateur.

« Variété sans limite » désigne une capacité d'expansion et de recombinaison, et non une promesse mathématique d'exercices tous uniques ou toujours pertinents. La validité musicale, la progression pédagogique et l'absence d'ambiguïté priment sur la quantité.

### 29.2 Deux niveaux de personnalisation

**A. Réglages rapides**

L'utilisateur choisit une compétence, une difficulté et une durée ou un nombre de questions. Le moteur prend en charge les autres paramètres, en respectant les compétences déjà acquises, les confusions et les objectifs actifs.

**B. Construction avancée**

L'utilisateur peut régler explicitement les paramètres disponibles pour le type d'exercice :

- Compétence(s) et objectif(s) : notes, intervalles, triades, accords de septième, degrés, fonctions, cadences, progressions, rythme, timbres, basse, mélodie et application.
- Tonalité(s), mode(s), notes de référence et présence/absence de drone.
- Registre, tessiture, direction mélodique et disposition harmonique.
- Instruments, timbres, densité, articulation et contexte musical.
- Tempo, durée, nombre de questions, répétitions et espacement.
- Difficulté, nombre de distracteurs, aides, notation visible ou masquée.
- Type de réponse : choix, comparaison, ordre, anticipation, chant/reproduction ou construction.
- Conditions d'évaluation : avec aides, sans aides, timbre familier ou transfert vers un timbre moins familier.

Les réglages affichés doivent dépendre du modèle choisi. Ne pas montrer des paramètres sans effet sur l'exercice.

### 29.3 Exemples de recettes personnalisées

- « Reconnaître les degrés I à VII en Do majeur avec un drone de tonique, au piano, sans afficher les noms avant ma réponse. »
- « Distinguer IV et V dans des progressions courtes, dans quatre tonalités, avec piano et orgue. »
- « Travailler les accords m7 et 7 qui sont souvent confondus, en positions variées et sans fondamentale systématique. »
- « Identifier la note de basse puis la fonction de l'accord dans une progression gospel. »
- « Comparer des intervalles harmoniques dans plusieurs registres, sans choix visuel de réponse. »
- « Faire une séance mixte de 15 minutes : intervalles, degrés, triades et prédiction de résolution. »

Ces formulations sont des exemples d'intention utilisateur. L'interface peut proposer des constructeurs guidés et des recettes préconfigurées ; une saisie en langage naturel pourra être envisagée ultérieurement, mais ne doit pas être une dépendance du MVP.

### 29.4 Reconnaissance des degrés et entraînement harmonique

La reconnaissance des degrés est une compétence centrale, avec des variantes distinctes :

- Degré entendu par rapport à une tonique maintenue.
- Degré entendu après une référence tonale brève, puis sans drone.
- Comparaison de deux degrés et distinction de leur stabilité ou attraction.
- Reconnaissance du degré dans une mélodie, une basse ou une voix intérieure.
- Identification du degré dans un accord ou une progression.
- Prédiction du mouvement ou de la résolution probable, sans présenter une seule continuation musicale comme universellement obligatoire.
- Transposition de la même tâche dans plusieurs tonalités et modes.
- Reconnaissance des fonctions tonique, prédominante/sous-dominante et dominante en contexte.
- Distinction entre degré de la fondamentale, qualité de l'accord et fonction harmonique.

Le moteur doit définir clairement la référence tonale utilisée. Une réponse de degré sans tonique perceptible ou établie par le contexte peut être sous-déterminée ; dans ce cas, l'exercice doit fournir une référence ou mesurer une autre compétence.

### 29.5 Générateur de séances et variété contrôlée

Le générateur combine des modèles validés et des paramètres compatibles. Il doit :

- Construire une séance à partir d'un objectif et d'un budget de temps ou de questions.
- Alterner les tâches selon une logique pédagogique : découverte, discrimination, rappel, application et transfert.
- Pondérer les exercices selon le profil, les erreurs récurrentes, la stabilité et la rétention différée.
- Varier tonalités, notes de départ, registres, rythmes, voicings, timbres et contextes sans changer plusieurs facteurs à la fois lorsque cela brouillerait l'évaluation.
- Éviter les répétitions immédiates et les séries prévisibles.
- Contrôler l'équilibre des bonnes réponses et des distracteurs.
- Garantir qu'une génération respecte les règles de validité musicale du modèle.
- Enregistrer la recette, la version des règles, les paramètres et la graine de génération afin de reproduire une tentative.
- Séparer les variantes d'apprentissage des variantes utilisées pour vérifier le transfert.
- Permettre de mettre en pause, reprendre, modifier ou régénérer une séance, en signalant ce qui change.

La variété ne doit jamais devenir de l'aléatoire sans objectif : chaque variation doit servir une compétence identifiée.

### 29.6 Sauvegarde et réutilisation

L'utilisateur doit pouvoir :

- Sauvegarder une recette sous un nom personnel.
- Dupliquer, modifier, réordonner et supprimer ses recettes.
- Relancer une recette avec de nouveaux stimuli.
- Consulter les résultats des séances associées.
- Épingler les recettes favorites et les ajouter à une routine.
- Exporter ou partager ultérieurement la définition d'une recette, sans inclure de fichier audio protégé ni de données personnelles par défaut.

Les recettes sauvegardées conservent leurs réglages et leur version. Une évolution du moteur ne doit pas modifier silencieusement le sens d'une ancienne recette.

### 29.7 Garde-fous et mesure

- Distinguer le score d'une séance personnalisée d'une évaluation standardisée : les conditions et la difficulté peuvent différer.
- Indiquer les paramètres importants qui influencent l'interprétation du résultat.
- Ne pas présenter un résultat sur un seul type de stimulus comme une maîtrise générale.
- Détecter les recettes trop faciles, répétitives ou incohérentes et proposer une variation utile.
- Laisser l'utilisateur contrôler les aides et la difficulté ; l'adaptation automatique reste explicable et désactivable.
- Les exercices générés doivent passer les mêmes contrôles de validité que les exercices du catalogue officiel.

### 29.8 Critères de validation

- Un utilisateur peut construire et sauvegarder une séance ciblant précisément une confusion.
- Une même recette peut produire des variantes musicales différentes tout en évaluant la même compétence.
- Les degrés sont évalués avec une référence tonale explicite et cohérente.
- Les résultats personnalisés restent séparés des mesures standardisées du profil.
- Les paramètres incompatibles sont bloqués ou expliqués.
- Les stimuli et leurs réponses sont reproductibles pour analyser une erreur.
- Le moteur ne génère pas de questions ambiguës simplement pour augmenter la variété.

## 30. Music Listening Lab — analyse active de musiques personnelles

### 30.1 Vision

Music Listening Lab permet à l'utilisateur d'importer un morceau audio disponible sur son téléphone et de transformer son écoute en activité d'entraînement. L'objectif est de transférer les compétences développées sur les exercices générés vers de la musique réelle, avec ses arrangements, ses timbres, ses changements harmoniques et ses couches simultanées.

Ce module complète les exercices synthétiques ; il ne les remplace pas. Une chanson complète est un signal complexe et ses éléments ne sont pas toujours séparables ou identifiables avec certitude.

### 30.2 Import, accès et confidentialité

- Utiliser le sélecteur de fichiers/document Android pour laisser l'utilisateur choisir explicitement un fichier audio local, sans demander un accès général à toute sa bibliothèque lorsque ce n'est pas nécessaire.
- Commencer par les formats réellement décodables sur les appareils ciblés ; afficher clairement les formats pris en charge et gérer les erreurs d'import.
- Ne pas supposer qu'un service de streaming, un fichier protégé par DRM ou une URL distante peut être importé comme un fichier local ordinaire.
- Traitement local sur l'appareil par défaut, lorsque les capacités techniques le permettent.
- Aucun envoi automatique d'un morceau personnel vers un serveur ou un service d'IA. Tout traitement distant futur devra être facultatif, expliqué et soumis à un consentement explicite.
- Ne pas conserver une copie supplémentaire si un accès temporaire au fichier sélectionné suffit. Si l'utilisateur choisit de conserver une copie dans l'application, lui fournir une commande claire de suppression.
- Ne jamais redistribuer, intégrer au catalogue public ou partager le fichier importé sans autorisation. Le partage éventuel d'une analyse ou d'une recette ne doit pas inclure le morceau lui-même.
- Respecter les droits d'auteur et les conditions d'utilisation applicables ; le module est conçu pour l'écoute et l'étude personnelles, pas pour contourner des protections.

### 30.3 Modes d'écoute et d'entraînement

**A. Écoute libre et annotée**

L'utilisateur écoute le morceau, navigue dans sa forme d'onde et peut placer des marqueurs sur des moments à réécouter. Il peut nommer ses observations : changement d'accord, entrée de basse, motif mélodique, cadence, instrument, tension ou résolution.

**B. Écoute guidée**

L'application propose une mission ciblée, par exemple :
- Suivre la basse et repérer ses changements.
- Repérer les changements harmoniques.
- Identifier la tonalité ou tester plusieurs hypothèses.
- Entendre les degrés d'une mélodie par rapport à une référence.
- Repérer une cadence, une tension ou une résolution.
- Identifier un motif mélodique et le reproduire.
- Distinguer les couches instrumentales et leurs rôles.
- Repérer le rythme, la pulsation, les subdivisions ou les changements de mesure.
- Prédire la suite d'une phrase ou d'une progression avant de relancer la lecture.

**C. Défi à l'aveugle**

L'application sélectionne une portion du morceau et pose une question avant de révéler les outils visuels ou les hypothèses d'analyse. L'utilisateur répond d'abord à l'oreille, puis peut vérifier et annoter.

**D. Exploration par segments**

L'utilisateur peut sélectionner une région, créer une boucle A/B, répéter un passage, ralentir la lecture et comparer deux moments. Le changement de vitesse doit préserver la hauteur lorsque le traitement le permet ; sinon l'application doit signaler clairement que la hauteur change également.

### 30.4 Outils d'écoute

- Lecture, pause, déplacement dans le morceau et affichage de la durée.
- Forme d'onde avec sélection de région et marqueurs.
- Boucle d'un segment et répétition A/B.
- Réglage de vitesse avec option de préservation de hauteur si disponible.
- Contrôle de volume et normalisation prudente, sans écrêtage.
- Métadonnées disponibles (titre, durée, format) sans exiger de métadonnées complètes.
- Annotations personnelles synchronisées avec la position de lecture.
- Réécoute d'un passage avec une référence générée par l'Instrument Engine, par exemple une tonique ou un accord de comparaison.

### 30.5 Analyse assistée : capacités et limites

Des outils automatiques pourront proposer des estimations de tempo, pulsation, tonalité, tonal centres, segments, changements harmoniques, notes dominantes ou couches sonores. Chaque résultat doit être présenté comme une hypothèse avec un niveau de confiance ou un état « incertain », jamais comme une vérité garantie.

Points de vigilance :

- La détection d'accords sur un mix complet peut se tromper à cause des inversions, extensions, notes de passage, réverbérations, distorsions, superpositions et accords ambigus.
- La tonalité estimée peut différer de la tonalité perçue ou changer au cours du morceau.
- La séparation de sources (voix, basse, batterie, instruments) est une fonction avancée, coûteuse en calcul et potentiellement imparfaite ; elle ne doit pas être une dépendance du premier prototype.
- Une estimation automatique ne doit jamais servir de seule clé de correction pour un exercice si elle n'a pas été validée.
- L'utilisateur doit pouvoir corriger, confirmer ou ignorer les annotations automatiques.
- Quand l'analyse est incertaine, proposer une écoute comparative ou une annotation manuelle plutôt que d'inventer une réponse.

### 30.6 Parcours pédagogique sur un morceau

Un parcours type peut suivre cette séquence :

1. **Écouter :** entendre le morceau sans analyse préalable.
2. **Observer :** repérer les sections, changements et événements.
3. **Choisir une mission :** basse, harmonie, mélodie, rythme, timbre ou forme.
4. **Prédire :** répondre avant de consulter les hypothèses automatiques.
5. **Vérifier :** comparer avec une référence sonore, une visualisation ou une analyse assistée.
6. **Décortiquer :** isoler un segment et travailler une relation musicale.
7. **Transférer :** refaire la tâche sur un autre passage ou un autre morceau.
8. **Consolider :** relier les découvertes aux compétences du profil et proposer un exercice généré complémentaire.

### 30.7 Lien avec Custom Exercises et le profil

- Une difficulté observée dans le morceau peut générer une recette Custom ciblée, sans supposer que l'analyse automatique a raison.
- Une compétence maîtrisée dans les exercices synthétiques doit être vérifiée sur des passages réels avant d'être considérée comme transférée.
- Les résultats du Listening Lab sont identifiés comme contexte « musique réelle importée » et séparés des évaluations standardisées.
- Le profil peut distinguer réussite sur stimuli contrôlés, réussite sur morceaux personnels et capacité à reproduire ou appliquer ce qui a été entendu.
- Les morceaux et annotations restent privés ; les statistiques peuvent être conservées sans conserver le fichier audio, selon le choix de l'utilisateur.

### 30.8 Périmètre de réalisation progressif

**Premier prototype :**
- Import local via le sélecteur Android.
- Lecture, pause, navigation et forme d'onde.
- Sélection et boucle d'un segment.
- Annotations manuelles.
- Missions guidées sans dépendre d'une extraction automatique parfaite : repérer un changement, suivre la basse à l'oreille, reproduire un motif, comparer deux passages.
- Génération d'une référence sonore (tonique, intervalle ou accord) pour aider à vérifier une hypothèse.

**Étapes ultérieures :**
- Estimation du tempo et de la pulsation.
- Estimation de tonalité et propositions de changements harmoniques.
- Détection/annotation assistée de segments et de motifs.
- Ralentissement avec préservation de hauteur.
- Séparation de sources si la qualité, les performances et les licences des modèles le permettent.
- Exercices automatiques contextualisés à partir des passages analysés, avec validation et contrôle utilisateur.

### 30.9 Critères de réussite

- L'utilisateur peut importer et étudier un fichier local sans compte ni envoi distant obligatoire.
- Les commandes de lecture et de boucle sont fiables et réactives.
- Il peut annoter et retrouver ses observations.
- Les missions développent une écoute active plutôt qu'une simple consultation de résultats automatiques.
- Les estimations automatiques sont accompagnées de limites et ne sont jamais présentées comme infaillibles.
- Les résultats du morceau personnel ne sont pas confondus avec les scores des exercices contrôlés.
- Le module fonctionne sur des appareils Android ciblés avec une consommation mémoire et batterie acceptable.
- L'utilisateur garde le contrôle du fichier, de ses annotations et de leur suppression.

## 31. Music Analysis Engine — détection harmonique et structurelle avancée

### 31.1 Objectif et principe de fiabilité
Faire évoluer le Music Listening Lab vers un moteur qui estime, sur un morceau réel, le centre tonal, les tonalités et modes candidats, les accords, la progression, la basse, le tempo, la pulsation, les sections et les événements harmoniques. « Ultra précis » est une ambition à valider par benchmarks, jamais une garantie universelle : le moteur doit pouvoir signaler l'incertitude, proposer plusieurs hypothèses et s'abstenir lorsqu'un segment est ambigu.

### 31.2 Analyse multi-passes
Le moteur combine plusieurs analyses complémentaires :
1. Pré-analyse du signal : décodage, canaux, fréquence d'échantillonnage, niveau, clipping, silences et qualité.
2. Analyse temporelle : tempo, pulsation, subdivisions, onset et segmentation.
3. Analyse fréquentielle/harmonique : chroma, classes de hauteurs, profils de notes et évolution temporelle.
4. Analyse de basse : notes graves, mouvements, pédales et changements possibles.
5. Reconnaissance d'accords : fondamentale, qualité, renversement, extensions et omissions candidates.
6. Analyse tonale : centre tonal, tonalité/mode candidats, emprunts et modulations possibles.
7. Analyse de progression : succession d'accords, degrés/fonctions candidats, cadences et relations entre segments.
8. Analyse structurelle : répétitions, sections, motifs et changements d'arrangement.
9. Fusion contextuelle : combiner les indices tout en conservant les désaccords et hypothèses concurrentes.

Les algorithmes, bibliothèques et modèles seront sélectionnés après benchmark sur les appareils Android ciblés. Une combinaison de DSP, modèles spécialisés embarqués et traitements optionnels plus lourds est envisageable ; aucun fournisseur ni modèle n'est présumé.

### 31.3 Résultats synchronisés
Chaque résultat est ancré à un intervalle temporel : début/fin, tempo et alternatives, pulsation, centre tonal et mode candidats, accord candidat, basse estimée, degré/fonction contextuels, changement harmonique, cadence/modulation possible, motif ou section. Une timeline harmonique synchronisée permet d'écouter, boucler, ralentir, comparer et corriger chaque segment.

Distinguer explicitement :
- contenu sonore estimé (notes, basse, accord) ;
- interprétation théorique (degré, fonction, tonalité) ;
- hypothèse automatique et annotation confirmée par l'utilisateur.

La basse entendue, la fondamentale théorique et la note la plus grave ne sont pas nécessairement identiques.

### 31.4 Incertitude et ambiguïtés
- Utiliser des niveaux de confiance calibrés sur des données de test, jamais des pourcentages décoratifs.
- Afficher plusieurs hypothèses lorsque c'est pertinent, ou « indéterminé / à vérifier ».
- Ne pas forcer une tonalité globale sur un morceau modal, atonal ou à centres tonals changeants.
- Ne pas forcer un accord unique en présence de superpositions, notes de passage, pédales, extensions ou arrangements ambigus.
- Réduire la confiance sur les segments de mauvaise qualité ou très denses.
- Permettre à l'utilisateur de confirmer, corriger ou ignorer une analyse ; une correction personnelle reste une annotation, pas automatiquement une vérité de référence.
- Une estimation incertaine ne peut pas devenir seule la clé de correction d'un exercice.

### 31.5 Benchmark de précision
Mesurer séparément tonalité/centre tonal, tempo/pulsation, frontières de changements d'accords, qualité/fondamentale des accords, basse, degrés/fonctions et segmentation. Tester des styles, arrangements, qualités d'enregistrement, tonalités, métriques et densités instrumentales variés, avec des références annotées et légalement utilisables.

Évaluer exactitude/rappel par tâche, tolérance temporelle, qualité de la confiance et de l'abstention, stabilité entre appareils, latence, mémoire, batterie et température. Séparer les données de développement des extraits de test jamais vus. Une moyenne globale ne doit pas masquer les faiblesses par style ou type d'accord. Toute promesse marketing de précision doit correspondre à des résultats mesurés.

### 31.6 Usage pédagogique et contraintes Android
L'analyse soutient l'écoute, elle ne la remplace pas : l'utilisateur peut répondre avant de voir les hypothèses, puis vérifier par comparaison sonore. Le moteur ne bloque pas la lecture. Les analyses sont asynchrones, annulables et reprenables ; proposer des niveaux rapide/approfondi selon les capacités de l'appareil. Privilégier le traitement local. Aucun morceau ne part vers un serveur sans consentement explicite. Documenter taille, licences et conditions de redistribution des modèles embarqués.

### 31.7 Réalisation progressive et critères d'acceptation
Prototype : benchmarker tempo/pulsation, tonalité/chroma et détection d'accords sur extraits annotés, puis afficher une timeline simple. Étape suivante : améliorer segmentation harmonique, basse, progression et changements de centre tonal. Étape avancée : séparation de sources, analyse des voicings/extensions et structure si les résultats justifient coût et complexité.

Acceptation : résultats vérifiables par écoute, possibilité d'abstention, distinction entre accord/basse/fonction, évaluation par tâche et style, lecture non bloquée, comparaison reproductible entre versions et absence de promesse de précision non démontrée.

## 32. Diagnostic adaptatif individuel et plan de progression personnalisé

### 32.1 Objectif
EarTraining doit repérer progressivement les difficultés réelles de l'utilisateur, comprendre dans quelles conditions elles apparaissent et générer un plan personnel pour les combler. Le diagnostic n'est pas une étiquette définitive ni un examen exhaustif unique : il évolue avec les nouvelles preuves.

### 32.2 Diagnostic progressif
Commencer par une calibration courte, puis approfondir les domaines pertinents : hauteur/référence, intervalles mélodiques et harmoniques, triades et accords de septième, fondamentale/renversements/voicings, degrés/fonctions, basse/progressions, rythme/pulsation, timbres/contexte, mémoire/reproduction/anticipation/application. Ne pas imposer un test complet à la première utilisation.

Les tests utilisent des stimuli contrôlés, des réponses vérifiables, des variantes non mémorisables et des réévaluations différées. Distinguer réussite avec référence, sans référence, avec indices et autonome. Enregistrer réécoutes, temps de réponse, aides et conditions techniques. Autoriser « je ne sais pas ». Une erreur isolée ou un échantillon faible ne suffit pas à conclure à une lacune.

### 32.3 Profil de compétences
Pour chaque compétence, conserver performance estimée et incertitude, nombre/diversité des essais valides, précision, latence, stabilité entre séances, dépendance aux références/aides/visuels, confusions, rétention, transfert (tonalités, registres, voicings, timbres, contextes) et fraîcheur des preuves.

États possibles : non évalué, en découverte, en apprentissage, fragile, stable, consolidé, transféré. Ce sont des catégories opérationnelles à calibrer, pas des jugements absolus.

### 32.4 Détection des lacunes
Identifier des motifs d'erreurs et leurs conditions, par exemple : tierce majeure/mineure confondue ; m7/7 confondus ; qualité reconnue mais fondamentale perdue ; degré reconnu avec drone mais pas sans ; accords suivis mais basse non suivie ; réussite au piano mais échec à la guitare ; réussite isolée mais échec en musique réelle ; réponse correcte avec choix visuels mais pas en rappel libre.

Conserver les preuves et les hypothèses. Ne pas transformer une corrélation en explication psychologique ou diagnostic définitif.

### 32.5 Construction du plan personnel
Le moteur établit :
1. Priorités selon les lacunes démontrées, prérequis et objectifs choisis.
2. Objectifs auditifs observables et conditions de réussite.
3. Séquences : découverte, contraste guidé, discrimination, rappel actif, application, transfert.
4. Répartition en séances variées, rappels espacés et charge raisonnable.
5. Difficulté adaptative en faisant varier un paramètre à la fois lorsque possible.
6. Vérification sans aides, sur nouveaux stimuli et après délai.
7. Révision du plan selon les résultats et l'efficacité réelle des stratégies.

Le plan explique pourquoi chaque compétence est prioritaire et comment son amélioration sera vérifiée.

### 32.6 Contrôle de l'utilisateur
L'utilisateur choisit ses objectifs musicaux (accompagnement, improvisation, gospel, jazz, classique, composition, jeu d'ensemble, etc.), peut accepter, réordonner, mettre en pause ou ignorer les recommandations, créer des séances Custom indépendantes et demander une réévaluation. L'adaptation est explicable et désactivable ; les parcours libres restent accessibles. Les interruptions ne déclenchent ni culpabilisation ni punition.

### 32.7 Exemple de plan adaptatif
Si l'utilisateur reconnaît les accords majeurs/mineurs au piano mais confond m7 et 7, surtout dans les renversements et en contexte, le système peut :
- comparer des paires m7/7 en voicings contrôlés ;
- isoler la note caractéristique qui différencie les qualités ;
- commencer avec basse/fondamentale explicites, puis les masquer ;
- varier progressivement renversements et registres ;
- intégrer les accords dans de courtes progressions ;
- transférer vers EP, guitare ou orgue ;
- retester plus tard avec stimuli nouveaux et sans indices.

Ce scénario illustre la logique ; le plan réel dépend des résultats mesurés.

### 32.8 Vérification de l'efficacité
Comparer les résultats initiaux et ultérieurs dans des conditions comparables, mesurer rétention différée et transfert vers stimuli non pratiqués, tonalités, registres, voicings et timbres différents. Distinguer progrès sur les exercices entraînés et généralisation réelle. Le temps passé et le nombre de réponses ne prouvent pas à eux seuls une amélioration. Détecter les plans qui répètent sans progrès et changer de stratégie. Conserver l'historique des changements et leurs raisons.

### 32.9 Critères d'acceptation
Le diagnostic est progressif et ne surcharge pas le débutant ; les lacunes ne sont retenues qu'avec preuves suffisantes et incertitude explicite ; le plan cible des compétences et confusions précises ; les stimuli varient sans changer l'objectif mesuré ; les recommandations sont explicables et modifiables ; l'amélioration est vérifiée sur de nouveaux stimuli et à distance ; le système sait indiquer « non évalué » ou « données insuffisantes » ; les données et historiques restent sous le contrôle de l'utilisateur.

## 33. Evidence-based Adaptive Planning — progression flexible, prudente et justifiée

### 33.1 Principe directeur
Le programme n'est jamais un calendrier rigide ni une succession automatique de niveaux. C'est une hypothèse de travail continuellement ajustée à partir de preuves observées. Le moteur n'accélère pas parce qu'un chapitre est terminé et ne ralentit pas définitivement après une mauvaise séance. Il estime ce qui est acquis, fragile, insuffisamment testé ou à vérifier. La vitesse est une conséquence de la maîtrise, jamais une finalité.

### 33.2 Modèle de compétence multidimensionnel
Une compétence ne reçoit pas un score unique. Pour « reconnaître les accords de septième », distinguer au minimum : qualité, fondamentale, renversements, registres, timbres, contexte isolé ou musical, rappel libre, stabilité différée, transfert vers stimuli nouveaux et application dans une progression. Un utilisateur peut être solide au piano en reconnaissance isolée et encore en apprentissage dans un contexte dense.

### 33.3 Journal de preuves — Evidence Ledger
Chaque tentative valide conserve : compétence et sous-compétence ; modèle/version d'exercice ; stimulus et paramètres musicaux ; réponse et type d'erreur ; tonalité, registre, timbre, voicing et contexte ; aides, références, affichages et réécoutes ; latence et durée du stimulus ; date et délai depuis le dernier entraînement ; validité technique ; origine de la preuve (diagnostic, entraînement, test différé, transfert ou morceau importé). Les tentatives invalidées par une interruption ou une anomalie audio ne sont pas des erreurs musicales. Les répétitions identiques ne comptent pas comme preuves indépendantes. Toute décision doit pouvoir être reliée aux observations qui l'ont motivée.

### 33.4 Qualité et indépendance des preuves
Distinguer réussite avec indices, avec référence sonore, rappel libre, stimulus déjà rencontré, stimulus inédit, autre registre/tonalité/timbre, contexte musical réel et réussite répétée lors d'une séance ultérieure. Une série de réponses dans une seule séance mesure surtout la performance immédiate ; elle ne prouve pas à elle seule la stabilité ou la rétention. Rechercher diversité et indépendance temporelle.

### 33.5 États de maîtrise et incertitude
Pour chaque dimension, stocker estimation de performance, incertitude, quantité/diversité des preuves et fraîcheur des observations. États possibles : non évalué, données insuffisantes, découverte, en apprentissage, fragile, stable, consolidé, transféré ou à réviser. Ne pas imposer un seuil universel ni un nombre magique de questions. Les seuils seront calibrés par prototypage, fiabilité et objectifs pédagogiques. « Consolidé » exige des preuves répétées et variées ; « transféré » exige des stimuli et conditions nouveaux.

### 33.6 Graphe de dépendances
Modéliser les compétences sous forme de graphe : les degrés nécessitent une référence tonale établie ; l'analyse fonctionnelle dépend de la perception des relations et du contexte ; les voicings complexes supposent une familiarité avec les qualités d'accords ; l'accompagnement combine harmonie, basse, rythme et anticipation. Distinguer prérequis bloquants, compétences utiles et objectifs parallèles. Ne jamais empêcher l'exploration libre au nom du graphe.

### 33.7 Décision adaptative à chaque séance
Examiner objectifs personnels, lacunes démontrées, prérequis utiles, compétences fragiles ou preuves anciennes, résultats récents, signes de surcharge, diversité des stimuli, temps disponible et mode choisi (court, approfondi, Pocket, Custom ou musique réelle). Choisir une combinaison justifiée : découverte, travail ciblé, révision espacée, test de stabilité, transfert ou exploration. Une preuve forte peut modifier la prochaine séance ; une réorientation majeure doit être confirmée si les données restent incertaines.

### 33.8 Progression non linéaire et réversible
Une compétence peut progresser quand une autre reste fragile. Le moteur peut simplifier temporairement une dimension, réactiver une compétence consolidée si un test différé révèle une faiblesse, ou alterner plusieurs domaines. Une bonne séance ne fait pas sauter des étapes de validation ; une erreur isolée ne provoque pas de rétrogradation automatique. Les adaptations sont explicables, historisées et modifiables.

### 33.9 Incertitude et données manquantes
Distinguer faiblesse démontrée, maîtrise probable, résultats contradictoires, données rares, conditions inadéquates et compétence jamais évaluée. Si les preuves sont insuffisantes, proposer un diagnostic court et ciblé plutôt que d'inventer un niveau. En cas de contradiction, examiner timbre, registre, aides, contexte, fatigue et latence avant de conclure à une régression.

### 33.10 Allocation du temps
Répartir dynamiquement le temps entre lacunes démontrées, prérequis, révision espacée, transfert et objectifs personnels. Ne pas consacrer toute une séance à la dernière erreur ni abandonner les acquis anciens. Respecter le temps disponible ; une interruption de pratique n'est pas un échec.

### 33.11 Explication des décisions
Toute recommandation importante doit expliquer pourquoi cette compétence est travaillée, quelles observations la justifient, quel aspect précis est visé et comment le progrès sera vérifié. Exemple : « Tu identifies les accords m7 au piano en position fondamentale, mais tes réponses sont moins stables en renversement. Cette séance isole cette difficulté avant un test à l'orgue. » Éviter les jugements vagues et les explications psychologiques non fondées.

### 33.12 Validation du moteur adaptatif
Tester qu'il ne déclare pas une maîtrise sur trop peu de réponses, ne sur-réagit pas à une mauvaise séance, distingue aides et transfert, réactive les compétences fragiles, évite les répétitions inutiles, respecte les objectifs personnels et différencie score entraîné et généralisation. Les seuils, poids et modèles statistiques restent à calibrer sur des données fiables ; ne pas figer prématurément une formule de score.

### 33.13 Critères d'acceptation
Chaque décision est justifiable par des preuves ; performance immédiate, stabilité, rétention et transfert sont distincts ; les compétences sont multidimensionnelles ; les données insuffisantes déclenchent une vérification ; le plan peut avancer, ralentir, alterner ou revenir sur une compétence sans pénalité ; les objectifs personnels restent modifiables ; les morceaux importés sont distingués des tests contrôlés ; les seuils sont validés empiriquement avant toute promesse de fiabilité.

## 34. Adaptive Decision & Planning Engine — architecture opérationnelle

### 34.1 Séparer les responsabilités
Le système adaptatif est composé de modules distincts, afin qu'une erreur d'estimation ne devienne pas automatiquement une mauvaise décision pédagogique :
1. **Evidence Store** : conserve les tentatives valides, conditions, provenance et historique.
2. **Skill State Estimator** : estime l'état de chaque compétence et son incertitude à partir des preuves.
3. **Skill Dependency Graph** : décrit prérequis, dépendances partielles et compétences parallèles.
4. **Goal & Priority Manager** : combine objectifs déclarés, besoins démontrés et révisions nécessaires.
5. **Session Planner** : construit une séance réaliste selon le temps, le mode, la charge et les exercices disponibles.
6. **Exercise Generator** : produit les stimuli conformes à l'objectif et aux contraintes de mesure.
7. **Outcome Evaluator** : mesure l'effet de la séance et transmet les nouvelles preuves au cycle suivant.

Ces responsabilités ne doivent pas être fusionnées dans un score opaque. Le moteur audio et le moteur d'analyse musicale restent des services séparés.

### 34.2 Boucle de décision
À chaque préparation de séance et après chaque bloc significatif :
1. Collecter les nouvelles observations et vérifier leur validité technique.
2. Mettre à jour les estimations de compétences, leur incertitude et la fraîcheur des preuves.
3. Repérer les lacunes confirmées, les résultats contradictoires, les compétences fragiles et les objectifs de l'utilisateur.
4. Déterminer si une courte vérification est nécessaire avant de décider.
5. Construire les objectifs candidats en tenant compte des dépendances et des possibilités de progression parallèle.
6. Prioriser et composer une séance réalisable.
7. Générer des exercices qui mesurent réellement les dimensions ciblées.
8. Évaluer les résultats, expliquer les changements et préparer la prochaine décision.

Le cycle est continu : il ne dépend pas uniquement de la fin d'un niveau ou d'un chapitre.

### 34.3 Priorisation sans formule prématurée
Les facteurs de décision comprennent : importance pour l'objectif choisi, niveau de difficulté démontré, confiance dans les preuves, ancienneté de la dernière vérification, risque d'oubli, rôle de prérequis, potentiel de transfert, variété récente, charge cognitive, durée disponible et préférence exprimée.

Ne pas fixer maintenant des coefficients arbitraires ni une formule universelle. Commencer par des règles explicites, testables et traçables ; calibrer ensuite les poids ou modèles à partir de données de validation. Une compétence mal évaluée ne doit pas être classée automatiquement comme faible.

### 34.4 Objectifs personnels et recommandations
Distinguer :
- **Objectif choisi** : ce que l'utilisateur veut apprendre ou savoir faire.
- **Besoin démontré** : ce que les observations indiquent comme lacune.
- **Recommandation système** : proposition argumentée du moteur.
- **Contrainte pratique** : temps, disponibilité, mode, fatigue déclarée ou accessibilité.

En cas de conflit, ne pas ignorer silencieusement l'intention de l'utilisateur. Expliquer le compromis et proposer une séance qui respecte autant que possible son objectif tout en intégrant une courte activité de consolidation si elle est pertinente. L'utilisateur peut refuser, reporter ou remplacer la recommandation.

### 34.5 Plan glissant à plusieurs horizons
Ne pas construire un programme rigide de plusieurs mois. Maintenir :
- **Prochaine séance** : objectifs, durée estimée, exercices, aides autorisées et critère de réussite.
- **Cycle court** : quelques séances articulant découverte, pratique ciblée, révision et transfert.
- **Cap à moyen terme** : compétences et applications musicales visées, avec état et incertitude.

Le plan se recalcule à partir des preuves récentes. Les objectifs à moyen terme restent des directions, pas des promesses de date.

### 34.6 Composition et contraintes de séance
Le planificateur vérifie les prérequis réellement nécessaires, la disponibilité des exercices et des sons, le temps demandé, les transitions, la diversité des tâches, le niveau de difficulté, les révisions dues et le mode choisi (standard, court, Pocket, Custom ou Listening Lab). Il évite les séances monotones et les changements simultanés de trop nombreuses variables lorsqu'une mesure précise est recherchée.

Prévoir une sortie propre si un exercice, un timbre ou une ressource audio n'est pas disponible : proposer une variante équivalente en indiquant ce qui change, ou reporter la tâche. Ne jamais prétendre avoir testé une dimension qui n'a pas été présentée.

### 34.7 Quand diagnostiquer, pratiquer ou transférer
- **Diagnostiquer** lorsque les données sont insuffisantes, contradictoires ou techniquement douteuses et que la décision en dépend.
- **Découvrir** lorsque la compétence ou une de ses dimensions n'a pas encore été enseignée.
- **Pratiquer de façon ciblée** lorsqu'une difficulté est suffisamment établie.
- **Réviser** lorsque les preuves deviennent anciennes ou qu'un test différé révèle une fragilité.
- **Tester la stabilité** lorsque la réussite immédiate semble bonne mais n'a pas été confirmée dans le temps.
- **Transférer** lorsque les bases nécessaires sont assez solides pour varier les tonalités, registres, timbres, voicings ou contextes.
- **Explorer** lorsque l'utilisateur privilégie la curiosité ou la pratique libre.

Ces décisions peuvent être combinées dans une même séance, sans imposer une séquence identique à tous.

### 34.8 Anti-boucle et efficacité pédagogique
Détecter les séances qui répètent les mêmes stimuli ou la même stratégie sans amélioration démontrée. Dans ce cas, changer une dimension pédagogique : référence sonore, contraste, explication, registre, contexte, type de réponse ou difficulté. Ne pas augmenter simplement le volume de questions. Mesurer si la stratégie modifiée améliore la stabilité et le transfert, pas seulement le score immédiat.

### 34.9 Explicabilité, historique et contrôle
Pour chaque changement important, enregistrer l'état précédent, les nouvelles preuves, la décision, sa confiance, les alternatives écartées et la raison. Présenter une explication courte et compréhensible. Permettre de consulter le plan, modifier les objectifs, remplacer une activité et revenir à un parcours libre. L'utilisateur ne doit pas être enfermé dans une recommandation automatique.

### 34.10 Validation du planificateur
Évaluer séparément la qualité des recommandations et les performances musicales : pertinence perçue, acceptation/refus, réalisation des séances, progrès par compétence, rétention, transfert, répétitions inutiles, surcharge, diversité des parcours et équité selon niveau, style musical, appareil et qualité audio. Ne pas optimiser uniquement le taux de complétion ou le temps passé.

### 34.11 Critères d'acceptation
Le moteur distingue estimation, priorisation, planification et génération ; chaque séance est faisable et traçable ; les objectifs de l'utilisateur sont pris en compte ; l'incertitude peut déclencher un diagnostic ciblé ; les plans sont glissants et réversibles ; les recommandations expliquent leur raison ; les stratégies inefficaces sont remplacées ; aucun seuil ou poids non validé n'est présenté comme scientifiquement établi.


## 35. Degree Color Modules — étude approfondie et individualisée de chaque degré

### 35.1 Intention pédagogique
Créer des modules dédiés à chaque degré par rapport à une tonique de référence : I, II, III, IV, V, VI, VII, ainsi que les degrés altérés ou empruntés pertinents selon le parcours (bII, bIII, #IV, bVI, bVII, etc.). L'objectif est de développer une reconnaissance auditive autonome de l'identité et du comportement de chaque degré, et non de mémoriser une étiquette ou une chanson-repère.

Les exemples « 1, 5, 4, 2, b3 » désignent des cibles d'apprentissage distinctes. Le système doit pouvoir proposer un module isolé pour un seul degré, un parcours comparatif entre plusieurs degrés et des exercices personnalisés centrés sur les confusions réelles.

### 35.2 Distinguer degré mélodique, note de basse et fonction harmonique
Ne jamais traiter ces notions comme interchangeables :
- **Degré mélodique** : hauteur entendue relativement à la tonique, dans une ligne mélodique.
- **Degré de basse** : note de basse entendue relativement à la tonique, éventuellement sous un accord.
- **Accord construit sur un degré** : qualité et renversement de l'accord dont la fondamentale est ce degré.
- **Fonction harmonique** : rôle de l'accord dans le contexte et la progression ; elle ne se déduit pas toujours du seul chiffre du degré.

Chaque module précise laquelle de ces dimensions est entraînée. Les combiner ensuite dans des tâches intégrées, sans ambiguïté sur la réponse attendue.

### 35.3 Parcours interne d'un module
Un module de degré peut suivre ces étapes, adaptées aux résultats réels :
1. **Ancrage tonal** : établir une tonique claire, la faire entendre et la conserver en mémoire ; utiliser un drone si nécessaire.
2. **Découverte sensorielle** : écouter le degré dans plusieurs positions et relations musicales, sans imposer immédiatement une terminologie.
3. **Contrastes ciblés** : comparer le degré cible à ceux avec lesquels il est souvent confondu.
4. **Discrimination** : identifier le degré dans des stimuli contrôlés, d'abord avec aides puis sans aides.
5. **Rappel actif** : produire, chanter, jouer ou nommer le degré sans choix de réponse, selon les capacités et périphériques disponibles.
6. **Comportement musical** : écouter son mouvement vers la tonique, ses résolutions possibles, sa stabilité ou sa tension dans un contexte donné.
7. **Transfert** : changer de tonalité, octave, direction, timbre, registre, rythme et contexte harmonique.
8. **Rétention** : retester après un délai sur des stimuli nouveaux.

Les étapes ne sont ni obligatoirement linéaires ni toutes nécessaires à chaque séance.

### 35.4 Étudier la couleur sans en faire une vérité universelle
La « couleur » d'un degré est une expérience auditive à explorer, pas une émotion universelle ni une propriété isolée du contexte. Des mots comme stable, ouvert, suspendu, lumineux, sombre, tendu ou attiré peuvent servir de repères personnels ou de portes d'entrée, mais doivent être confrontés à l'écoute et reliés à des faits musicaux : distance à la tonique, mouvement mélodique, note de basse, accord sous-jacent, mode, résolution et contexte.

L'application peut laisser l'utilisateur choisir ou annoter ses propres associations sensorielles. Elle ne doit pas imposer qu'un degré signifie toujours une émotion précise.

### 35.5 Variations et conditions d'écoute
Pour chaque degré, prévoir des variations contrôlées :
- tonalités et hauteurs de tonique différentes ;
- plusieurs octaves et registres ;
- mouvement ascendant, descendant, répété ou tenu ;
- note seule, drone + note, mélodie, basse ou accord ;
- timbres de référence puis piano, EP, guitare, orgue, basse, cordes et synthés disponibles ;
- pulsation, rythme et placement différents ;
- contexte tonal clair, progression, cadence ou extrait musical ;
- réponse avec choix, réponse libre, chant ou jeu lorsque le microphone ou l'entrée instrumentale sont fiables.

Ne changer qu'un nombre limité de paramètres à la fois pendant les exercices de diagnostic afin de savoir ce qui explique une réussite ou une erreur. Le transfert avancé peut ensuite varier plusieurs paramètres.

### 35.6 Modules de contraste et confusions
Permettre des séances comparatives telles que I vs V, IV vs V, II vs IV, II vs VI, III vs bIII, VII vs bVII, ou toute paire identifiée dans le profil. Ces exemples ne constituent pas une liste universelle de difficultés : les confusions sont estimées à partir des réponses de chaque utilisateur.

Le moteur doit également distinguer une confusion de degré d'une difficulté à retenir la tonique, d'un problème de registre, de timbre, de mémoire, de qualité audio ou de compréhension de la consigne. Si l'ancrage tonal est instable, le module revient à l'établissement de la tonique au lieu de conclure que tous les degrés sont mal reconnus.

### 35.7 Reconnaissance par fonction et résolution
Après la reconnaissance isolée, faire entendre les degrés dans leur comportement musical : maintien, départ, approche de la tonique, résolution, mouvement vers un autre degré, préparation d'accord et rôle dans une progression. Proposer des expériences où l'utilisateur anticipe la suite, compare plusieurs résolutions ou joue une ligne d'accompagnement.

Ne pas réduire la fonction à une règle simpliste : le comportement dépend du mode, de l'harmonie, de la conduite des voix et du contexte.

### 35.8 Personnalisation et planification adaptative
Chaque degré possède son propre état multidimensionnel dans le profil : reconnaissance mélodique, basse, rappel libre, stabilité de la tonique, comportement/résolution, reconnaissance en contexte, transfert et rétention. Un utilisateur peut être avancé sur I et V mais débutant sur II ou bIII ; le moteur ne doit pas imposer un niveau global unique.

Le planificateur peut :
- créer un module ciblé sur un degré précis ;
- comparer deux ou plusieurs degrés ;
- reprendre uniquement une dimension fragile (par exemple bIII en basse, mais pas en mélodie) ;
- varier les tonalités ou timbres sans réenseigner ce qui est déjà solide ;
- alterner modules dédiés et musique réelle ;
- retester plus tard et modifier les priorités selon les preuves.

Les degrés non encore évalués restent « non évalués », jamais automatiquement faibles.

### 35.9 Contenu de chaque module et générateur
Un module contient une définition de la cible, les prérequis, les stimuli autorisés, les contrastes pertinents, les étapes possibles, les réponses acceptées, les critères de validité, les variantes de transfert et les tests différés. Le générateur doit conserver une référence tonale cohérente et garantir que la réponse possède une vérité de référence calculable. Il doit éviter les stimuli ambigus, les accords ou contextes qui rendent plusieurs réponses plausibles et les indices visuels ou sonores qui révèlent la réponse.

Les recettes d'exercices sont versionnées et reproductibles pour permettre de comparer les performances. Les exercices personnalisés ne sont pas automatiquement assimilés aux évaluations standardisées.

### 35.10 Critères d'acceptation
L'utilisateur peut travailler un degré seul ou en comparaison ; le système distingue degré mélodique, degré de basse, accord sur degré et fonction ; les couleurs sensorielles sont explorées sans être présentées comme universelles ; chaque degré évolue indépendamment dans le profil ; les exercices couvrent découverte, contraste, rappel, comportement, transfert et rétention ; les confusions ciblées sont justifiées par les preuves ; les tonalités et timbres varient sans ambiguïté de réponse ; la reconnaissance est testée sur des stimuli nouveaux et différés.

## 36. Degree Module Pedagogy — scénarios pédagogiques concrets et progression par couleur

### 36.1 Une fiche pédagogique standard pour chaque degré
Chaque module de degré est construit à partir d'un même schéma de conception, sans imposer un parcours identique à tous :
- **Identité cible** : degré, qualité diatonique/altérée, système tonal ou modal et référence utilisée.
- **Dimension entraînée** : mélodique, basse, accord construit sur le degré, fonction harmonique ou combinaison explicitement définie.
- **Ancrage** : méthode de présentation et de maintien de la tonique.
- **Signature auditive à explorer** : relations intervalliques, notes voisines, direction, stabilité/tension relative et comportements possibles.
- **Contrastes** : degrés proches ou confondus par l'utilisateur.
- **Contextes** : note isolée, phrase, basse, accord, progression, musique réelle.
- **Progression d'aides** : drone, tonique préalable, comparaison, choix de réponse, puis retrait progressif des indices.
- **Production** : chanter, jouer, fredonner ou construire une réponse lorsque le dispositif le permet.
- **Transfert et rétention** : nouveaux stimuli, tonalités, registres, timbres et tests différés.
- **Critères de validité** : référence tonale stable, stimulus non ambigu, audio correctement rendu et réponse vérifiable.

La fiche conserve les variantes déjà maîtrisées et les difficultés individuelles ; elle n'est pas une simple liste fixe de niveaux.

### 36.2 Exemple de module V — quinte juste mélodique
**Cible initiale** : entendre le cinquième degré d'une tonalité majeure ou mineure naturelle selon le contexte annoncé. En Do majeur, la cible de départ est Sol. Cette référence n'est qu'un exemple : le module doit transposer la tonique et la cible.

**Découverte** :
1. Faire entendre Do comme tonique, puis maintenir un drone discret.
2. Présenter Sol au-dessus de la tonique, puis dans d'autres octaves.
3. Faire écouter Do–Sol, Sol–Do et Sol tenu sur le drone, sans exiger immédiatement le nom.
4. Laisser l'utilisateur décrire sa sensation et comparer ses propres descriptions sur plusieurs écoutes.
5. Relier ensuite l'expérience à la relation de quinte juste et à la position du degré dans la tonalité.

**Discrimination** :
- Comparer V à I, IV, II et VI, avec des stimuli de même durée et de même timbre.
- Alterner présentation ascendante, descendante et note cible précédée d'une courte phrase.
- Commencer avec tonique audible, puis réduire les aides et tester la mémoire de la référence.
- Introduire des tonalités inédites après une réussite suffisamment stable dans la tonalité de départ.

**Comportement musical** :
- Comparer V mélodique tenu, V qui revient vers I et V qui poursuit vers un autre degré.
- Faire anticiper plusieurs suites possibles plutôt que d'enseigner une seule résolution obligatoire.
- Distinguer cette note V de l'accord de dominante V, dont la tierce et la septième éventuelle produisent des tensions supplémentaires.

**Validation** : test de rappel libre, tonalité nouvelle, registre nouveau, timbre nouveau et réévaluation différée. Une bonne reconnaissance du V mélodique ne valide pas automatiquement la reconnaissance de l'accord V ni la fonction dominante.

### 36.3 Exemple de module II — seconde majeure mélodique
**Cible initiale** : entendre le deuxième degré par rapport à une tonique clairement établie. En Do majeur, la cible est Ré. La cible est définie relativement à la tonique, et non comme une fréquence absolue.

**Découverte** :
1. Établir Do et le maintenir avec un drone.
2. Faire entendre Ré comme note voisine supérieure, puis revenir vers Do.
3. Comparer Do–Ré, Ré–Do et Ré tenu au-dessus du drone.
4. Écouter Ré dans de courtes phrases où les autres notes changent, afin d'éviter la mémorisation d'un seul motif.
5. Faire décrire la relation entendue avant d'introduire le nom « deuxième degré ».

**Discrimination** :
- Comparer II à I, III, IV et VI selon les erreurs observées.
- Varier la durée, le rythme et le contour tout en gardant d'abord le même registre et le même timbre.
- Tester ensuite II en registre grave et aigu, en mouvement ascendant et descendant, puis sans drone.
- Si l'utilisateur perd la tonique, réévaluer l'ancrage tonal au lieu d'accumuler des questions sur les degrés.

**Comportement musical** :
- Entendre II comme note mélodique dans plusieurs phrases et observer ses mouvements possibles.
- Séparer cette expérience de l'accord construit sur II (par exemple ii en contexte majeur) et de sa fonction harmonique fréquente de préparation, sans présenter cette fonction comme obligatoire dans tous les styles ou contextes.
- Comparer la note II seule, la basse II et l'accord ii pour identifier ce que l'utilisateur reconnaît réellement.

**Validation** : rappel libre, mélodies inédites, transposition, timbre différent, contexte harmonique puis test différé. La réussite sur la note II ne prouve pas à elle seule la maîtrise de l'accord ii ou de sa fonction.

### 36.4 Comparer les couleurs de plusieurs degrés
Quand plusieurs degrés sont travaillés ensemble, l'application utilise des contrastes progressifs :
- **I vs V** : centre tonal et quinte, avec distinction entre stabilité de la tonique et relation de quinte.
- **IV vs V** : deux degrés importants dans de nombreuses progressions, à comparer sans réduire leur identité à une formule émotionnelle.
- **II vs IV** : proximité de certaines fonctions pré-dominantes dans des contextes courants, mais différences de hauteur et de conduite mélodique.
- **III vs bIII** : contraste de tierce majeure et mineure, en précisant le mode et le contexte.
- **VII vs bVII** : sensible et septième abaissée, dont le comportement dépend fortement du système tonal/modal et de l'harmonie.

Ne présenter que les paires pertinentes au niveau et aux confusions observées. Éviter les comparaisons simultanées trop nombreuses qui rendent l'objectif de l'exercice opaque.

### 36.5 Progression de difficulté par dimension
La difficulté n'est pas un niveau global unique. Elle peut évoluer indépendamment selon :
1. **Référence** : tonique constamment audible, tonique initiale, puis rappel interne sans drone.
2. **Stimulus** : note seule, intervalle, motif, phrase, basse, progression.
3. **Réponse** : choix assisté, comparaison, identification libre, chant/jeu.
4. **Variabilité** : même tonalité, tonalité transposée, octave, registre, timbre, rythme et contexte.
5. **Densité** : note isolée, accompagnement simple, texture polyphonique puis extrait musical.
6. **Autonomie** : reconnaissance guidée, rappel autonome, anticipation et application musicale.

Le moteur n'augmente pas toutes les dimensions à la fois lorsqu'il cherche à identifier l'origine d'une difficulté. Il peut maintenir un registre facile tout en retirant le drone, ou conserver le drone tout en changeant de timbre.

### 36.6 Diagnostic des erreurs dans les modules de degré
Classer les erreurs de façon informative, par exemple :
- tonique oubliée ou mal identifiée ;
- degré voisin confondu ;
- contour mélodique reconnu mais degré non identifié ;
- réponse correcte seulement avec drone ;
- réussite en registre aigu mais pas grave ;
- réussite sur note seule mais échec en phrase ;
- difficulté liée au timbre ou à la densité ;
- réponse correcte en choix multiple mais impossible en rappel libre ;
- confusion entre note mélodique, note de basse et fondamentale d'accord ;
- difficulté de compréhension ou de saisie de réponse.

Ces catégories sont des hypothèses opérationnelles. Le moteur ne conclut à une difficulté auditive spécifique que si les conditions de test l'étayent. Une erreur de microphone, de latence ou de lecture audio ne doit pas être classée comme erreur musicale.

### 36.7 Quand considérer un degré comme maîtrisé
Ne pas déclarer un degré maîtrisé sur la base d'un seul score ou d'une série répétitive. Vérifier séparément :
- reconnaissance assistée et autonome ;
- stabilité dans plusieurs séances ;
- stimuli non répétés ;
- plusieurs tonalités et registres ;
- au moins un transfert de timbre ou de contexte pertinent ;
- rappel libre lorsque cette capacité est visée ;
- rétention différée.

Les exigences exactes et seuils sont calibrés par les essais pédagogiques et techniques. Le statut « reconnu en mélodie » ne doit jamais être étendu automatiquement à « reconnu en basse » ou « compris en fonction harmonique ».

### 36.8 Bibliothèque de contenus et contrôle qualité
Les modules reposent sur des familles de stimuli documentées : notes, intervalles, motifs, lignes de basse, accords, progressions et extraits synthétiques contrôlés. Chaque stimulus possède une vérité de référence, une tonalité, un mode, un contexte, une dimension évaluée et une version.

Avant publication, vérifier :
- justesse des hauteurs et de la transposition ;
- cohérence du drone et de la tonique ;
- absence de clics, coupures et latence excessive ;
- absence d'indice visuel ou sonore involontaire ;
- unicité ou pluralité des réponses acceptables selon le contexte ;
- diversité réelle des stimuli ;
- cohérence entre consigne, réponse attendue et correction.

Les extraits musicaux importés peuvent enrichir l'écoute et l'application, mais ne deviennent pas automatiquement des questions notées à vérité unique lorsque l'analyse est incertaine.

### 36.9 Critères d'acceptation
Un module V ou II peut être suivi du début à la validation avec des stimuli reproductibles ; les notes de degré et les accords/fonctions sont explicitement séparés ; les aides diminuent progressivement selon les preuves ; les erreurs sont classées sans surinterprétation ; la difficulté varie dimension par dimension ; les descriptions sensorielles restent personnelles et contextualisées ; la maîtrise est vérifiée par rappel, transfert et rétention, pas seulement par score immédiat.

## 37. Chord Color Learning — reconnaissance des couleurs, tensions et identités d'accords

### 37.1 Objectif
Construire des parcours dédiés à la reconnaissance auditive des familles et qualités d'accords, depuis les triades jusqu'aux accords enrichis. L'utilisateur doit apprendre à distinguer ce qui définit la qualité d'un accord, ce qui relève de son voicing, de son renversement, de son registre, de son timbre et de sa fonction dans une progression.

La « couleur » d'un accord désigne ici un ensemble de caractéristiques perceptibles et contextualisées : intervalles constitutifs, notes caractéristiques, densité, tensions, conduite des voix et comportement harmonique. Elle ne correspond pas à une émotion universelle.

### 37.2 Dimensions à apprendre séparément
Le moteur doit pouvoir entraîner et évaluer indépendamment :
- **Fondamentale** : identifier la note racine ou reconnaître la qualité sans connaître la fondamentale.
- **Qualité** : majeur, mineur, diminué, augmenté, sus2, sus4 et autres familles validées.
- **Septième** : maj7, 7 dominante, m7, mMaj7, demi-diminué, diminué septième.
- **Extensions et couleurs ajoutées** : add9, 6, m6, 9, maj9, m9, 11, 13, altérations et omissions.
- **Renversement et basse** : reconnaître la qualité indépendamment de la note la plus grave ; distinguer fondamentale et basse.
- **Voicing et disposition** : notes rapprochées/écartées, doublures, omissions, drop voicings, positions ouvertes/fermées et rootless voicings.
- **Contexte** : accord isolé, enchaînement, progression, cadence, accompagnement ou morceau.
- **Fonction** : tonique, prédominante, dominante, emprunt modal ou autre rôle selon le contexte.

Un test de qualité d'accord ne doit pas être invalidé parce que la fondamentale n'est pas demandée ; inversement, une réponse correcte sur la qualité ne prouve pas l'identification de la fondamentale.

### 37.3 Progression pédagogique par familles
Organiser la bibliothèque en familles qui peuvent être ouvertes séparément :
1. Triades majeures, mineures, diminuées et augmentées.
2. Accords suspendus et accords sans tierce explicite.
3. Accords de sixième et de septième : maj7, 7, m7, mMaj7, m7♭5 et dim7.
4. Accords add et extensions : add9, 9, maj9, m9, 11, 13.
5. Tensions et altérations : ♭9, ♯9, ♯11, ♭13, autres couleurs dominantes.
6. Voicings avancés : rootless, quartaux, espacés, clusters contrôlés et dispositions propres aux instruments.
7. Couleurs en contexte : accords empruntés, substitutions, dominantes secondaires et harmonies modales.

Cette organisation est une bibliothèque, pas un cursus obligatoire. Les exercices avancés ne doivent apparaître que lorsque les prérequis pertinents sont suffisamment établis ou lorsque l'utilisateur choisit librement de les explorer.

### 37.4 Parcours interne d'une couleur d'accord
Pour une qualité cible, par exemple maj7 ou m7 :
1. **Écoute de référence** : présenter plusieurs exemples propres et musicalement cohérents, avec fondamentale et voicing contrôlés.
2. **Description sensorielle** : laisser l'utilisateur noter ce qu'il perçoit (ouvert, doux, dense, suspendu, lumineux, instable, etc.) sans imposer une association universelle.
3. **Décomposition guidée** : faire entendre les notes ou intervalles caractéristiques séparément, puis dans l'accord.
4. **Contraste ciblé** : comparer la cible avec une ou deux qualités proches ou fréquemment confondues.
5. **Reconnaissance assistée** : choix limité ou comparaison A/B, puis retrait des indices.
6. **Rappel autonome** : identifier la qualité sans liste, puis éventuellement la fondamentale.
7. **Production** : construire ou jouer la qualité sur un instrument, ou chanter une voix caractéristique si les capacités le permettent.
8. **Application** : reconnaître la couleur dans une progression et anticiper les mouvements possibles.
9. **Transfert et rétention** : nouveaux voicings, tonalités, registres, timbres et test différé.

Le moteur peut revenir à une étape antérieure ou sauter une étape déjà maîtrisée selon les preuves.

### 37.5 Exemple de contraste maj7 / dominante 7 / m7
Construire un module comparatif précis qui maintient la fondamentale et le voicing aussi constants que possible afin d'isoler la différence de qualité :
- maj7 : tierce majeure et septième majeure ;
- dominante 7 : tierce majeure et septième mineure ;
- m7 : tierce mineure et septième mineure.

Faire entendre les accords dans le même registre et avec le même timbre, puis isoler les notes caractéristiques et reconstruire l'accord. Ensuite, masquer progressivement la fondamentale ou modifier le voicing pour tester la reconnaissance de la qualité indépendamment de la position.

Le module doit éviter de laisser une seule note, un volume ou une différence de registre devenir un indice involontaire. Les stimuli doivent être égalisés autant que possible en niveau perçu et contrôlés techniquement.

### 37.6 Reconnaître une qualité malgré les renversements et voicings
La qualité d'accord doit rester la cible lorsque le renversement ou la disposition change. Prévoir une progression contrôlée :
- position fondamentale avec fondamentale audible ;
- premiers renversements ;
- basse différente de la fondamentale ;
- voicing ouvert et notes espacées ;
- notes doublées ou omises si la qualité reste identifiable ;
- rootless voicings lorsque la cible et la réponse attendue sont définies sans ambiguïté.

Séparer les tests de reconnaissance de qualité, d'identification de basse et d'identification de fondamentale. Un rootless voicing peut rendre l'identification de la fondamentale ambiguë dans certains contextes ; le moteur doit alors évaluer la qualité ou la fonction prévue, ou accepter plusieurs analyses justifiées.

### 37.7 Tensions et notes caractéristiques
Pour les accords enrichis, apprendre à reconnaître ce que chaque extension ajoute à la couleur sans réduire l'exercice à une mémorisation de noms :
- comparer triade et accord enrichi ;
- isoler la note ajoutée puis la réintégrer ;
- comparer add9 et 9 lorsque la septième change la qualité ;
- distinguer maj9, m9 et dominante 9 ;
- comparer les tensions dominantes (♭9, ♯9, ♯11, ♭13) sur une base harmonique contrôlée ;
- écouter les frottements, espacements, registres et résolutions possibles.

Les symboles et règles d'orthographe harmonique doivent être cohérents avec la tonalité et la fonction. Une couleur altérée n'est pas évaluée par une étiquette si plusieurs interprétations sont possibles.

### 37.8 De l'accord isolé à la fonction harmonique
Après la reconnaissance de qualité, placer les accords dans des contextes musicaux :
- même accord avec plusieurs fonctions possibles selon le contexte ;
- même fonction réalisée par plusieurs qualités ou voicings ;
- progressions où la basse et la conduite des voix sont entendues séparément ;
- anticipation de la résolution ou du prochain accord ;
- comparaison entre harmonie diatonique, emprunt modal et dominante secondaire.

Distinguer trois questions : « quelle qualité entends-tu ? », « quelle est la fondamentale/basse ? », « quel rôle cet accord joue-t-il ici ? ». Ne pas faire passer une réponse à l'une pour une réponse aux autres.

### 37.9 Diagnostic des confusions d'accords
Suivre des confusions concrètes et conditionnelles : maj7 vs 7 ; m7 vs 7 ; m7 vs mMaj7 ; sus4 vs add4 ou accord sans tierce ; add9 vs 9 ; demi-diminué vs diminué ; qualité reconnue mais fondamentale perdue ; position fondamentale réussie mais renversement échoué ; piano réussi mais orgue/guitare échoué ; accord isolé reconnu mais progression non comprise.

Tester les hypothèses en maintenant les autres paramètres constants. Vérifier également l'ancrage tonal, la mémoire, le timbre, la densité, le registre, le niveau audio et la qualité du rendu avant d'attribuer l'erreur à la perception de la qualité.

### 37.10 Profil de maîtrise indépendant par dimension
Pour chaque qualité et famille, conserver séparément : qualité, fondamentale, basse, renversements, voicings, extensions, contexte, fonction, rappel libre, production, rétention et transfert. L'utilisateur peut maîtriser les triades majeures et mineures mais pas les accords de septième ; reconnaître m7 en position fondamentale mais pas en rootless ; entendre la qualité sans identifier la fonction.

Les états et preuves suivent le modèle adaptatif des sections 32 à 34. Ne pas agréger toutes les dimensions dans une note unique ni déclarer une famille entière acquise à partir d'une seule sous-compétence.

### 37.11 Génération et validation des stimuli
Chaque exercice possède une définition harmonique explicite : tonalité/mode, fondamentale, qualité, notes réelles, basse, voicing, omissions/doublures, contexte, cible évaluée et réponses acceptées. Le générateur vérifie que le stimulus correspond à la consigne et que l'identité attendue est réellement perceptible.

Prévoir :
- variations contrôlées et reproductibles ;
- contrôle du volume perçu et des transitoires ;
- absence de clics, coupures ou notes manquantes ;
- égalisation prudente sans effacer les caractéristiques harmoniques ;
- validation des accords enharmoniques et de leur orthographe ;
- détection des stimuli ambigus ou mal adaptés au niveau ;
- possibilité d'exclure un voicing ou une famille d'instruments défectueuse.

Les fichiers audio, synthèses et échantillons doivent être testés sur les appareils ciblés. Une erreur de rendu n'est jamais comptabilisée comme une erreur de reconnaissance.

### 37.12 Critères d'acceptation
L'utilisateur peut ouvrir un module sur une couleur précise ou une famille ; les qualités sont séparées des fondamentales, basses, renversements, voicings et fonctions ; les contrastes isolent réellement les notes caractéristiques ; les extensions sont introduites progressivement ; la reconnaissance est testée en contexte et sur de nouveaux voicings ; les confusions sont diagnostiquées sous conditions contrôlées ; les preuves et états restent indépendants par dimension ; les stimuli sont validés et reproductibles.

## 38. Harmonic Ear in Real Musical Situations — entendre les progressions, les basses et les mouvements harmoniques

### 38.1 Objectif et périmètre
Développer la capacité à comprendre une séquence harmonique comme un mouvement musical continu : percevoir les changements d'accords, suivre la basse, entendre les relations entre les accords, reconnaître les comportements de tension et de résolution et anticiper plusieurs suites plausibles.

Ce domaine relie les compétences de degrés (sections 35–36) et de couleurs d'accords (section 37) à leur usage réel. Il ne les remplace pas : reconnaître la qualité d'un accord isolé, identifier un degré mélodique et comprendre le rôle d'un accord dans une progression sont trois compétences distinctes.

L'objectif n'est pas de faire mémoriser des suites de chiffres romains. L'utilisateur doit progressivement entendre ce qui change, ce qui reste commun, où la musique semble aller et quelles possibilités sont cohérentes avec le contexte.

### 38.2 Dimensions auditives à distinguer
Le moteur doit pouvoir entraîner séparément, puis combiner :

- **Détection des changements** : entendre le moment où l'harmonie change, même sans identifier l'accord.
- **Basse harmonique** : suivre les fondamentales, les notes de basse réelles, les mouvements conjoints, les sauts et les pédales.
- **Intervalles de basse** : reconnaître la relation entre deux notes successives de basse sans confondre cette compétence avec l'identification de leur fonction.
- **Identité des accords** : reconnaître la qualité ou la famille d'accords, avec ou sans fondamentale explicite.
- **Degrés et fonctions** : comprendre le rôle relatif d'un accord dans le centre tonal établi.
- **Conduite des voix** : suivre les notes communes, les mouvements par demi-ton ou ton, les résolutions et les lignes intérieures.
- **Rythme harmonique** : percevoir la fréquence et le placement des changements d'accords par rapport à la pulsation et à la phrase.
- **Cadences et trajectoires** : entendre les fins de phrase, suspensions, départs, retours et résolutions possibles.
- **Anticipation** : prédire une ou plusieurs suites plausibles à partir des indices disponibles, sans imposer une réponse unique lorsque la musique en autorise plusieurs.
- **Application** : accompagner, retrouver la basse, proposer un voicing ou jouer une réponse adaptée à la progression.

Un exercice doit annoncer clairement la dimension ciblée. Une réponse correcte sur la basse ne prouve pas que l'utilisateur connaît la qualité des accords ; identifier une cadence ne prouve pas qu'il peut nommer chaque accord.

### 38.3 Progression pédagogique
Organiser l'apprentissage du plus lisible au plus musical, sans imposer une séquence rigide :

1. **Entendre qu'il se passe quelque chose** : comparer une harmonie maintenue et une progression simple ; repérer les changements sans les nommer.
2. **Suivre la basse** : écouter une ligne de basse isolée, puis la même ligne sous les accords ; repérer les notes tenues, les mouvements conjoints et les sauts.
3. **Sentir les relations** : comparer deux accords successifs, les notes communes et les mouvements des voix ; observer la direction harmonique.
4. **Établir un centre tonal** : entendre la tonique et utiliser une référence lorsque nécessaire ; identifier les relations de degrés dans un contexte contrôlé.
5. **Reconnaître des fonctions** : comparer des rôles harmoniques fréquents dans le style et le contexte annoncés, sans supposer qu'une même qualité d'accord implique toujours la même fonction.
6. **Comprendre les cadences** : écouter des fins de phrase et comparer résolution, demi-cadence, cadence plagale, cadence rompue ou autres comportements pertinents.
7. **Anticiper** : interrompre une progression à un point musical pertinent et demander une suite plausible, puis faire entendre plusieurs continuations cohérentes.
8. **Réutiliser** : jouer une basse, choisir un accompagnement, chanter une voix intérieure ou retrouver la progression sur un instrument.
9. **Transférer** : travailler sur d'autres tonalités, tempos, voicings, timbres, styles et extraits inédits ; réévaluer après un délai.

Les aides (tonique, drone, basse isolée, clavier visuel, choix de réponses) sont retirées progressivement en fonction des preuves, et non selon un calendrier fixe.

### 38.4 Bibliothèque de progressions et de contextes
Créer une bibliothèque de progressions contrôlées, classées par difficulté, comportement harmonique, style et objectif pédagogique. Elle peut inclure, à titre d'exemples et non de formules universelles :

- mouvements entre I, IV et V ;
- progressions incluant vi et ii ;
- cycles de quintes et séquences ;
- progressions pop courantes, dont I–V–vi–IV ;
- cadences classiques et variations de phrase ;
- blues et formes harmoniques associées ;
- turnarounds et mouvements fréquents en jazz ;
- progressions gospel, dominantes secondaires, substitutions et mouvements chromatiques ;
- emprunts modaux, accords de passage et changements de centre tonal ;
- pédales de basse, basses descendantes ou ascendantes et harmonies à faible mouvement de fondamentale.

Chaque exemple doit être traité selon son contexte stylistique. Ne pas réduire le gospel, le jazz, le blues ou la musique classique à quelques progressions standardisées : les conventions, le rythme harmonique, les voicings et les comportements de voix diffèrent selon les traditions et les morceaux.

La bibliothèque doit proposer des variantes contrôlées : transposition, durée, tempo, renversements, densité, voicings, ligne de basse, timbre et longueur de phrase. La variation ne doit pas changer accidentellement la compétence évaluée.

### 38.5 Exercices ciblés
Prévoir plusieurs familles d'exercices, indépendantes et combinables :

- **Harmonic Change Detection** : indiquer si et quand l'accord change.
- **Bass Tracking** : retrouver ou chanter la ligne de basse, d'abord seule puis dans le mix.
- **Bass Movement** : comparer deux mouvements de basse et identifier leur relation.
- **Root vs Bass** : distinguer la fondamentale théorique de la note réellement jouée à la basse.
- **Function Hearing** : reconnaître un rôle harmonique à partir d'une tonique et d'un contexte établis.
- **Progression Recognition** : reconnaître une structure harmonique parmi des possibilités réellement distinctes, puis en rappel libre.
- **Cadence Recognition** : identifier le comportement d'une fin de phrase et son degré de résolution.
- **Next-Chord Prediction** : proposer plusieurs suites plausibles, puis expliquer les indices qui les rendent cohérentes.
- **Voice-Leading Listening** : suivre une voix supérieure ou intérieure et repérer les notes communes et résolutions.
- **Harmonic Rhythm** : repérer le placement des changements par rapport à la pulsation.
- **Accompaniment Response** : choisir ou jouer une réponse d'accompagnement adaptée à la basse et à la fonction.
- **Blind Continuation** : écouter le début d'une progression, imaginer sa suite, puis comparer avec plusieurs continuations possibles.

Les modes de réponse peuvent être auditifs, tactiles, visuels ou instrumentaux. La notation en degrés et les noms d'accords peuvent être masqués pendant certains tests afin de mesurer l'écoute plutôt que la lecture.

### 38.6 Anticipation et pluralité des réponses
L'anticipation harmonique ne doit pas être corrigée comme une devinette à réponse unique lorsque plusieurs suites sont musicalement possibles.

Pour chaque exercice, définir :
- le contexte tonal ou modal réellement établi ;
- les indices disponibles (basse, voix, accord précédent, mélodie, rythme, style) ;
- la question exacte : fonction attendue, mouvement de basse, résolution, ou continuation libre ;
- les réponses acceptables et les conditions qui les rendent cohérentes ;
- les continuations volontairement surprenantes ou non fonctionnelles, lorsqu'elles servent de contraste.

Si le contexte est insuffisant, accepter plusieurs analyses, demander une réponse moins spécifique ou signaler que l'information ne permet pas de trancher. Ne pas confondre « probable dans ce style » avec « obligatoire en théorie ».

### 38.7 Diagnostic des difficultés
Le profil doit distinguer notamment :
- changements d'accords entendus mais non localisés ;
- basse suivie correctement seule mais perdue dans le mix ;
- basse reconnue mais fondamentale théorique confondue ;
- accords identifiés isolément mais relations entre eux non perçues ;
- centre tonal instable ;
- fonction reconnue uniquement avec tonique ou drone ;
- cadence reconnue mais progression non identifiée ;
- progression mémorisée par son contour ou son timbre plutôt que par ses relations ;
- anticipation dépendante d'une formule apprise ;
- conduite des voix non suivie ;
- rythme harmonique confondu avec le rythme de la mélodie ;
- transfert difficile vers une autre tonalité, un autre voicing ou un autre style.

Ces diagnostics restent des hypothèses à tester. Une mauvaise balance, une basse masquée, un mix dense, une latence ou un rendu audio défectueux ne doivent pas être interprétés comme une faiblesse de perception harmonique.

### 38.8 Lien avec le Music Listening Lab
Le Music Listening Lab (section 30) devient un terrain d'application : l'utilisateur peut importer un morceau depuis son appareil, sélectionner un passage, boucler une progression et annoter les changements qu'il entend.

Les activités guidées peuvent demander de suivre la basse, compter les changements, repérer une cadence, chanter une voix intérieure ou comparer deux interprétations. L'utilisateur doit pouvoir écouter d'abord sans analyse automatique, puis consulter des hypothèses générées par le moteur lorsqu'elles sont disponibles.

Les analyses automatiques de morceaux réels restent incertaines selon le mix, les instruments, les accords incomplets, les substitutions et les ambiguïtés harmoniques. Elles doivent afficher leur niveau de confiance et des alternatives, et ne pas devenir automatiquement une vérité de correction ou une preuve de maîtrise.

### 38.9 Profil de compétence et adaptation
Suivre séparément la détection des changements, le suivi de basse, les intervalles de basse, les degrés, les fonctions, les cadences, la conduite des voix, le rythme harmonique, l'anticipation et l'accompagnement.

Le moteur adaptatif (sections 33–34) sélectionne ensuite le bon type de séance :
- renforcer une compétence de base si elle bloque la compréhension ;
- isoler basse, harmonie ou conduite des voix pour diagnostiquer une confusion ;
- revenir à une progression plus simple sans pénaliser les compétences déjà stables ;
- réintroduire des progressions connues après un délai ;
- tester une progression inédite pour vérifier le transfert ;
- proposer une application instrumentale lorsque l'écoute est suffisamment stable ;
- laisser l'utilisateur explorer librement une progression ou un style.

Les recommandations doivent expliquer leur raison à partir d'éléments observés. Un résultat sur une seule progression ne doit pas déclencher une réorientation majeure du parcours.

### 38.10 Critères de validité et d'acceptation
Chaque stimulus synthétique possède une référence vérifiable : tonalité ou centre, mode, accords, notes réelles, basse, voicings, rythme harmonique, conduite des voix, style ou convention annoncée, dimension ciblée et réponses acceptées.

Avant d'évaluer, vérifier que :
- la progression est musicalement cohérente avec la consigne ;
- la basse et les voix sont audibles pour la tâche ;
- le mix ne masque pas l'indice essentiel ;
- les variantes conservent la compétence ciblée ;
- les réponses alternatives justifiées sont reconnues ;
- les extraits et analyses incertains ne sont pas notés comme des vérités absolues ;
- les problèmes techniques sont exclus du score auditif.

**Critère final :** l'utilisateur doit pouvoir passer d'une progression synthétique contrôlée à une progression nouvelle, puis à un extrait musical réel, en conservant la capacité de suivre les changements, comprendre les relations et anticiper des possibilités. La réussite ne se résume ni à réciter des chiffres romains ni à reconnaître une suite déjà mémorisée.

## 39. Rhythm Intelligence — pulsation, subdivision, groove et indépendance rythmique

### 39.1 Objectif et périmètre
Développer une perception rythmique utilisable en situation musicale : sentir et maintenir la pulsation, comprendre les subdivisions, reconnaître et reproduire des motifs, percevoir les accents et les syncopes, suivre le placement rythmique et coordonner plusieurs couches.

Le domaine ne doit pas se limiter à lire des figures sur une portée ou à répondre à des quiz de durée. L'utilisateur doit apprendre à entendre, ressentir, prévoir, reproduire et utiliser le rythme avec le corps, la voix ou un instrument.

Distinguer trois résultats qui ne sont pas équivalents :
- **Exactitude rythmique** : les événements sont-ils placés aux positions attendues ?
- **Stabilité temporelle** : l'utilisateur maintient-il le tempo et la pulsation sur la durée ?
- **Sensation de groove et placement** : le motif produit-il le caractère rythmique visé dans le contexte donné ?

Le système ne doit pas réduire le groove à une grille métronomique unique. Certains styles reposent sur des placements souples, des anticipations, des retards, du swing ou des micro-variations qui doivent être étudiés dans leur contexte.

### 39.2 Compétences à entraîner séparément
Le moteur doit pouvoir isoler puis combiner les dimensions suivantes :

- **Pulse** : ressentir, identifier et maintenir une pulsation régulière.
- **Tempo** : estimer la vitesse, reconnaître un changement de tempo et maintenir une vitesse cible.
- **Beat placement** : repérer les temps forts, faibles et les regroupements métriques.
- **Subdivision** : entendre et reproduire les divisions binaires, ternaires et leurs combinaisons.
- **Durées et silences** : reconnaître les notes longues/courtes, les pauses et les espaces entre événements.
- **Rhythmic patterns** : mémoriser, reconnaître et reproduire des motifs courts puis complexes.
- **Accents** : distinguer accent métrique, accent dynamique et accent déplacé.
- **Syncopation** : entendre les attaques sur les parties faibles ou entre les temps et leur relation avec la pulsation.
- **Swing et feel** : comparer des subdivisions droites et inégales, avec des ratios adaptés au style et au tempo.
- **Mètre et mesure** : reconnaître et sentir les regroupements réguliers ou composés, les changements de mesure et les métriques asymétriques.
- **Polyrhythm et cross-rhythm** : entendre plusieurs organisations rythmiques simultanées.
- **Microtiming** : percevoir les placements légèrement en avance ou en retard par rapport à une référence, sans les confondre avec une erreur technique.
- **Coordination** : maintenir une pulsation pendant qu'une autre partie du corps ou de l'instrument produit un motif différent.
- **Rythme musical en contexte** : suivre groove, batterie, basse, accompagnement, mélodie et interactions rythmiques dans un ensemble.

Une compétence doit être évaluée selon la tâche réelle. Taper la pulsation ne prouve pas que l'utilisateur peut reproduire une subdivision ; reproduire un motif isolé ne prouve pas qu'il sait le maintenir dans un groove.

### 39.3 Progression pédagogique
Proposer une progression graduelle et réversible :

1. **Ressentir la pulsation** : écouter une pulsation simple, la marquer avec le corps ou un instrument, puis continuer lorsque le son s'arrête brièvement.
2. **Stabilité interne** : maintenir le tempo sans clic continu, puis comparer sa pulsation à la référence après une période silencieuse.
3. **Découvrir les subdivisions** : sentir les divisions en deux, trois et quatre parties avant d'introduire leur notation.
4. **Construire des motifs** : écouter, mémoriser et reproduire des combinaisons de sons et de silences.
5. **Comprendre accents et syncopes** : déplacer les accents tout en maintenant la pulsation, puis identifier ce qui crée la sensation de tension rythmique.
6. **Explorer le mètre** : sentir les regroupements, les temps forts et les cycles, puis comparer des mesures simples, composées et asymétriques.
7. **Développer le feel** : comparer straight, swing, shuffle et autres placements dans des exemples musicaux contextualisés.
8. **Coordonner plusieurs couches** : maintenir la pulsation ou une partie simple pendant qu'une seconde couche joue une autre subdivision ou un motif.
9. **Transférer en musique** : appliquer les compétences à des grooves, accompagnements, phrases et morceaux nouveaux, puis réévaluer après un délai.

La notation peut être introduite après l'expérience auditive ou utilisée comme aide facultative. Les utilisateurs qui lisent déjà la musique peuvent l'activer, mais certains tests doivent masquer la notation pour vérifier l'écoute réelle.

### 39.4 Exercices et modes d'entraînement
Prévoir des exercices ciblés, paramétrables et combinables :

- **Pulse Lock** : marquer la pulsation sur une séquence, puis continuer pendant une coupure du métronome.
- **Tempo Match** : reproduire ou estimer un tempo, avec variations graduelles.
- **Subdivision Hearing** : comparer binaire, ternaire, doubles et triples subdivisions.
- **Rhythm Echo** : écouter un motif puis le reproduire après un délai.
- **Rhythm Dictation** : reconstruire un motif à partir de sons et de silences, avec notation facultative.
- **Accent Shift** : entendre un même motif avec des accents déplacés.
- **Syncopation Lab** : comparer motifs droits et syncopés sur une pulsation stable.
- **Rest Awareness** : identifier et reproduire les silences, anticiper la reprise après une pause.
- **Meter Explorer** : comparer les regroupements et sentir le cycle d'une mesure.
- **Swing & Shuffle Lab** : comparer subdivisions droites, ternaires et placements swing selon le style.
- **Polyrhythm Lab** : superposer des rapports simples (2:3, 3:4), d'abord séparément puis simultanément.
- **Cross-Rhythm Challenge** : maintenir une pulsation pendant qu'une autre couche accentue un cycle différent.
- **Microtiming Comparison** : comparer des placements légèrement en avance, centrés ou en arrière d'une référence, dans un cadre stylistique défini.
- **Groove Reconstruction** : écouter une batterie ou une basse, puis reconstruire une partie rythmique complémentaire.
- **Rhythm in Context** : repérer une subdivision, un accent ou une syncope dans un arrangement complet.
- **Instrumental Application** : reproduire un motif sur clavier, guitare, percussion ou autre instrument lorsque l'entrée utilisateur le permet.

Pour les exercices de production, prévoir plusieurs modalités : tapotement à l'écran, percussion virtuelle, clavier MIDI si disponible, microphone lorsque pertinent, ou réponse instrumentale. Chaque modalité doit être évaluée selon ses limites techniques.

### 39.5 Groove, swing et contexte stylistique
Le groove doit être abordé comme une interaction entre pulsation, subdivision, accents, durée, articulation, dynamique et placement des différentes parties.

Prévoir des corpus et exemples distincts selon les traditions : gospel, funk, jazz, blues, rock, pop, musiques afro-diasporiques, musiques africaines et autres styles pertinents. Ne pas appliquer un seul modèle de swing ou de placement à toutes les musiques.

Les exercices doivent comparer :
- subdivisions droites et swing ;
- shuffle et autres patterns ternaires ;
- placements en avance, centrés ou en arrière ;
- accents sur les temps et contretemps ;
- interactions entre kick, caisse claire, charleston, basse et accompagnement ;
- patterns répétitifs et variations d'interprétation.

Les termes « laid-back », « driving », « tight » ou « relaxed » peuvent aider à décrire une sensation, mais restent des descriptions contextuelles. Ne pas déclarer un placement « meilleur » sans référence stylistique et objectif clairement définis.

### 39.6 Mesure de la performance et limites techniques
Pour chaque tentative de reproduction, enregistrer lorsque la modalité le permet :
- différence temporelle entre attaque attendue et attaque détectée ;
- dérive du tempo au fil de la séquence ;
- régularité des intervalles ;
- omissions, attaques supplémentaires et erreurs de subdivision ;
- stabilité des accents ;
- précision de reproduction après délai ;
- tolérance aux variations de tempo et de timbre.

Le système doit distinguer la précision moyenne et la stabilité : un utilisateur peut avoir un décalage constant mais régulier, ou une moyenne proche de zéro avec des variations importantes.

Les mesures de tapotement et de microphone sont sensibles à la latence de l'appareil, au buffer audio, au traitement du signal, à la détection des transitoires, au bruit ambiant et au matériel. Calibrer les entrées et sorties ; enregistrer la modalité et les conditions ; prévoir une zone d'incertitude ; ne pas pénaliser une latence système comme une erreur musicale.

Le microphone ne doit pas être requis pour le noyau du produit. Les exercices d'écoute et de choix peuvent fonctionner sans autorisation micro. Toute capture audio doit être explicite, limitée à l'exercice et traitée selon les règles de confidentialité retenues.

### 39.7 Diagnostic des difficultés
Distinguer des hypothèses telles que :
- pulsation comprise mais non maintenue après retrait du clic ;
- tempo stable mais subdivision imprécise ;
- motif reconnu mais mal reproduit ;
- sons correctement placés mais silences oubliés ;
- accent métrique confondu avec accent dynamique ;
- difficulté avec les syncopes malgré une pulsation stable ;
- mesure ressentie en deux au lieu de trois ou quatre, ou inversement ;
- swing reconnu à l'écoute mais non reproduit ;
- polyrhythmie comprise séparément mais impossible à maintenir simultanément ;
- groove isolé réussi mais perdu dans un mix ;
- difficulté spécifique à un tempo, une articulation, un timbre ou une modalité de réponse.

Ces catégories sont des pistes à vérifier avec des exercices contrôlés. Ne pas conclure à une faiblesse rythmique sur la base d'une seule tentative ou d'une entrée techniquement instable.

### 39.8 Adaptation et rétention
Le profil rythmique conserve des états distincts pour pulse, tempo, subdivisions, motifs, accents, syncopes, mètre, swing, polyrhythmie, microtiming et application.

Le moteur adaptatif peut :
- réduire le tempo sans modifier la structure du motif ;
- conserver le tempo et simplifier la subdivision ;
- isoler la couche de basse ou de percussion ;
- retirer progressivement le métronome ;
- augmenter la durée avant de tester la stabilité ;
- introduire une nouvelle signature rythmique sans changer simultanément le timbre et la vitesse ;
- réactiver une compétence après un délai ;
- proposer un transfert vers un groove inédit ou un morceau réel.

La difficulté doit évoluer dimension par dimension. Ne pas augmenter simultanément tempo, densité, complexité métrique et nombre de couches si l'objectif est de diagnostiquer précisément une faiblesse.

### 39.9 Génération et validation des stimuli
Chaque motif généré possède une représentation temporelle explicite : tempo, métrique, subdivision, positions d'attaque, durées, silences, accents, couches, swing ou microtiming éventuel, et tolérances de correction.

Le générateur doit :
- produire des motifs musicaux cohérents et reproductibles ;
- vérifier que la consigne correspond au motif réellement joué ;
- éviter les indices involontaires de timbre, volume ou durée ;
- varier les motifs sans changer la dimension ciblée ;
- contrôler les décalages temporels et la synchronisation des couches ;
- fournir une référence stable pour les tests de précision ;
- définir les réponses acceptables et les tolérances selon le tempo et le type d'exercice ;
- exclure les stimuli dont le rendu audio est instable.

Les ratios de swing et les placements microtemporels doivent être paramétrables et contextualisés. Une grille strictement quantifiée ne constitue pas une référence universelle de groove.

### 39.10 Critères d'acceptation
Le domaine doit permettre de tester indépendamment pulsation, tempo, subdivisions, motifs, silences, accents, syncopes, métrique, swing, polyrhythmie et application. Les exercices de production distinguent précision et stabilité ; le moteur retire les aides progressivement ; les styles ne sont pas réduits à une seule grille rythmique ; les mesures tiennent compte de la latence et des limites des entrées ; les stimuli sont reproductibles et vérifiés ; la maîtrise est confirmée sur des motifs nouveaux, dans plusieurs conditions et après un délai.

**Critère final :** l'utilisateur doit pouvoir entendre et maintenir une pulsation, comprendre les subdivisions et le placement, reproduire des motifs et interagir rythmiquement avec une musique réelle. Le but n'est pas seulement de « taper juste », mais de développer une perception temporelle suffisamment stable et flexible pour jouer avec d'autres musiciens.



## 40. Direction visuelle et expérience mobile

### 40.1 Format et composition générale
L'application est conçue prioritairement en **portrait**, avec une expérience mobile continue inspirée par la lisibilité et la progression accessibles de Duolingo, sans reprendre son identité graphique ni reproduire ses écrans.

- Concevoir d'abord les parcours essentiels pour le format portrait et une utilisation confortable à une main.
- Organiser les écrans autour d'une hiérarchie claire, d'un contenu principal identifiable et d'actions accessibles ; éviter les dashboards génériques, les empilements de cartes et l'esthétique de quiz scolaire.
- Préserver une identité propre à EarTraining : les choix de couleurs, formes, typographie, illustrations, composants et animations doivent former un langage cohérent.
- Le paysage n'est pas le format de référence de la navigation générale. Un écran spécialisé pourra néanmoins adopter une autre disposition si une tâche musicale le justifie réellement.

### 40.2 Navigation et transitions
Les changements d'onglet doivent avoir une signature animée reconnaissable : transitions organiques inspirées de bulles souples et de matière fluide.

- Les éléments peuvent se dilater, se contracter, se déformer légèrement et se recomposer pour donner une continuité entre les espaces.
- Les animations doivent rester courtes, lisibles et fluides ; elles ne doivent pas retarder l'accès au contenu ni perturber les exercices audio.
- Prévoir une réduction ou désactivation des mouvements lorsque les préférences d'accessibilité du système le demandent.
- Éviter les transitions standard appliquées partout sans intention. Chaque mouvement doit aider à comprendre le changement d'espace ou renforcer l'identité de l'application.
- Les animations de navigation ne doivent jamais interrompre, redémarrer ou désynchroniser une lecture audio en cours.

### 40.3 Mascotte principale — première version
La première version utilise **une seule mascotte**, sans duo de coachs humains ni multiplication de personnages à ce stade.

La direction de référence est celle des images partagées : une petite créature organique, simple et immédiatement reconnaissable, entre esprit, blob et silhouette animale stylisée. Les références montrent notamment des volumes arrondis et souples, des formes évoquant un petit chat, des silhouettes très simplifiées, ainsi que des poses expressives.

- Corps compact, formes douces et légèrement asymétriques ; éviter une anatomie rigide ou trop détaillée.
- Possibilité d'une apparence sombre presque silhouettée, avec contour lumineux, dégradés colorés ou matière irisée ; d'autres états peuvent prendre une apparence plus colorée et fluide.
- La couleur peut évoluer selon le contexte, l'état ou l'expression, sans devenir un code pédagogique obligatoire ni suggérer une émotion universelle.
- Conserver des signes distinctifs stables (silhouette générale, visage, proportions ou détail reconnaissable) pour que le personnage reste identifiable malgré ses variations.
- Le personnage peut changer de posture, de forme et d'expression ; prévoir une bibliothèque cohérente de poses et d'états plutôt qu'une illustration statique réutilisée partout.
- Il communique sans voix parlée : expressions, gestes, petites chorégraphies, réactions et bulles de texte courtes si nécessaire.
- Son rôle est d'accompagner, de réagir et de donner du caractère à l'expérience, sans envahir l'écran ni infantiliser l'apprentissage.

Les images sont des références de direction artistique, pas des modèles à recopier. Le design final doit produire un personnage original adapté à l'univers musical d'EarTraining.

### 40.4 Expressions, animations et usage pédagogique
Prévoir progressivement des états utiles à l'expérience : curiosité, écoute attentive, découverte, réussite, hésitation, encouragement, surprise, concentration et célébration. Ces états doivent être exprimés par des variations de posture, de regard, de forme et de mouvement, pas uniquement par un changement de couleur.

Les animations peuvent inclure de petits rebonds, étirements, oscillations, rotations, danses ou réactions synchronisées à un événement de l'interface. Elles doivent rester discrètes pendant l'écoute et ne pas masquer les informations musicales.

Ne pas utiliser la mascotte pour commenter chaque action. Sa présence doit être intentionnelle : onboarding, découverte d'une notion, retour utile après un exercice, progression importante ou moments de respiration.

### 40.5 Cohérence et critères d'acceptation
Le format portrait doit rester confortable sur les tailles d'écran Android ciblées ; la navigation doit être immédiatement compréhensible ; les transitions organiques doivent rester fluides et non bloquantes ; l'audio doit continuer sans interruption lors des changements d'onglet ; la mascotte doit rester reconnaissable dans ses différentes formes et couleurs ; les expressions doivent être lisibles à petite taille ; l'identité globale ne doit pas ressembler à une copie de Duolingo ni à une interface éducative générique.
