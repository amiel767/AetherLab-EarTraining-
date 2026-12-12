# Navigation — quatre onglets

Décision du 2026-12-09. L'app est en anglais ; ce document est en français.

## Principe

Un onglet = une intention. Quatre onglets seulement :

| # | Onglet | Question | Rôle |
|---|---|---|---|
| 1 | `Home` | Où j'en suis, quelle est la prochaine étape ? | Carte de parcours 2.5D |
| 2 | `Practice` | Qu'est-ce que je veux entraîner maintenant ? | Choix d'exercice libre |
| 3 | `Progress` | Est-ce que je progresse vraiment ? | Statistiques et Ear Profile |
| 4 | `Profile` | Qui je suis, comment je veux que l'app se comporte ? | Profil + Settings |

`Training` n'est pas un onglet : c'est une session plein écran, sans barre basse.
`Settings` n'est pas un onglet : la roue crantée ouvre `Profile`, qui contient les
réglages.

## 1. Home — Journey map

- En-tête : `UNIT 1 · INTERVAL WORLD`, `Hear the distance.`, streak/XP,
  `DailyGoalRing`.
- `JourneyMap` : carte 2.5D en perspective, plan incliné, grille de sol, chemin
  en ruban, nœuds `Listen`, `Name`, `Distance`, `Timbre`, `Boss`.
- États : `completed` (sauge, check), `current` (bleu, étoile, `START`), `locked`
  (surface, point). Le chemin complété s'arrête au dernier nœud terminé.
- Tap sur un nœud → `level_sheet` : niveau, compétence, détail, statut,
  `Start lesson` / `Replay lesson` / `Locked`.
- Sous la carte : mascotte, `NEXT · LEVEL n`, compétence, détail, `Continue`.
- Une leçon Home fait avancer la carte et débloque le nœud suivant.
- Le sheet masque la barre haute et la barre basse ; il est modal.

## 2. Practice — choix d'exercice

- `Recommended` : `Interval distance`, 5 questions, mixed, any timbre.
- `Build a session` : `Interval sprint` (10), `Ascending only`, `Harmonic`,
  `Warm timbre`.
- `Train by skill` : `Intervals` prêt ; `Chords`, `Harmony`, `Rhythm`, `Context`
  marqués `Soon`.
- `Explore` : `Harmony Map` (cercle des quintes) et `Keys` (piano libre),
  dépliés dans la page.
- Tap sur une carte → `practice_config` : questions 5/10, direction
  Mixed/Up/Down/Harmonic, timbre Any/Warm/Pure, `Start session`.
- Une session Practice nourrit l'historique, l'XP et l'Ear Profile, mais **ne
  débloque pas** la carte Home.
- Le sheet masque la barre haute et la barre basse ; il est modal.

## 3. Progress — progression et statistiques

- En-tête : streak, XP, nombre de sessions, `DailyGoalRing`.
- Segmented control : `Overview`, `Skills`, `History`.
- `Overview` : accuracy globale, barre, `Recent form` (7 dernières sessions),
  `Next focus` (intervalle le plus faible) et CTA `Train this weakness`
  (ou `Open Practice` sans données).
- `Skills` : `Ear Profile · Intervals`, une barre par intervalle avec
  `correct/total`.
- `History` : sessions réelles, mode, date, score.
- `Assessments` : les checkpoints sont sur la carte Home ; leurs résultats
  détaillés vivent dans Progress.
- Aucune donnée inventée : sans session, les états vides et les CTA s'affichent.

## 4. Profile — profil et réglages

- Identité : mascotte, `Aether Learner`, niveau, XP.
- Métriques : streak, leçons complétées, objectif.
- `Goals` : objectif XP quotidien (slider 20–120).
- `Audio` : `Play test tone`.
- `Notation` : `Letters` / `Solfège`.
- `Accessibility` : `Reduced motion`, `Haptics`.
- `Data` : `Reset progress` avec confirmation.
- `About` : version et signature AetherLab.

## Règles de session

1. Toute session est plein écran : pas de barre haute, pas de barre basse.
2. Le bouton `Exit` quitte la session sans enregistrer de résultat.
3. Le résultat revient à l'origine : Home → `Back to map`, Practice →
   `Back to practice`.
4. Home et Practice peuvent lancer une session, avec deux sens différents :
   - Home = leçon de parcours ;
   - Practice = entraînement libre.
5. `Progress` ne lance rien directement : elle redirige vers Practice.
6. `Profile` ne contient aucun contenu d'entraînement.

## Mapping avec `ARCHITECTURE_PLAN.md`

| Espace du plan | Emplacement actuel |
|---|---|
| Home | onglet `Home` |
| Training | sessions plein écran depuis Home/Practice |
| Assessments | checkpoints sur Home + résultats dans `Progress` |
| Library | `Practice > Explore/Reference` et feedback contextuel |
| Profile | onglet `Profile` (Settings inclus) |
