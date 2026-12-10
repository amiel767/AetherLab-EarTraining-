# Critique design — Creative UI v2

Date : 2026-12-10 · Périmètre : Home, Training, navigation liquide, écrans secondaires.

## Méthode

- Captures Roborazzi en 411×891 dp et 360×800 dp.
- Calcul des ratios de contraste WCAG sur la palette réelle.
- Audit Compose des cibles tactiles, des libellés, des états et de la sémantique.
- Vérification du code mort et des composants de navigation concurrents.

## Verdict

La direction v2 est bonne : palette sombre chaude, mascotte lisible, hiérarchie plus calme et navigation liquide distinctive. Les principaux défauts ne venaient pas du style mais de la finition : contraste insuffisant sur le texte secondaire, barre de navigation trop basse, glyphes hétérogènes, écrans secondaires vides et quelques cibles tactiles sous 48 dp.

## Failles corrigées

| Sévérité | Problème | Preuve | Correction |
|---|---|---|---|
| Critique | `textMuted` échouait AA sur les petites tailles | 3,30:1 sur `surface1`, 3,56:1 sur le canvas, pour du 9–12 sp | `#918B80` → 5,24:1 sur `surface1`, 5,67:1 sur le canvas |
| Majeure | Écrans Assessments / Library / Profile presque vides, sans action | Grandes zones mortes sous un simple titre | Carte « Coming soon » avec icône, titre, progression et bouton « Train a lesson » |
| Majeure | Barre liquide : glyphes texte de poids différents, label actif à 2 dp du bord | Label collé au bas de la barre, icônes incohérentes | Vraies icônes vectorielles, barre 68 dp, label à 6 dp, 9,5 sp, ellipsis |
| Majeure | Onglets Home à ~37 dp et bouton Play Harmony à 44 dp | Sous la cible tactile minimale de 48 dp | `heightIn(min = 48.dp)` et bouton à 48 dp |
| Moyenne | Training sans repère de question | Seulement les segments, pas de « 1 / 5 » | `INTERVAL RUN 1/5` dans l’en-tête |
| Moyenne | Bas de Training vide avant réponse | ~35 % de l’écran sans contenu | Carte de consigne « Listen to the whole interval… » |
| Moyenne | Sémantique incomplète | Progression, anneau quotidien, cercle et piano peu annoncés | `progressBarRangeInfo`, descriptions et rôles ajoutés |
| Faible | Ancienne `AetherBottomBar` encore présente | Deux composants de navigation dans le dépôt | Fichier mort supprimé |

## Risques restants

- **Cercle des quintes** : les pastilles font 38×24 dp. Elles restent sous 48 dp ; c’est un contrôle exploratoire secondaire, mais une itération future devrait ajouter une zone de tap annulaire plus large ou un mode zoom.
- **Clavier piano** : les touches blanches font ~24 dp de large à 360 dp. Le clavier est utilisable mais dense ; une version « focus » avec moins d’octaves ou un défilement horizontal serait plus confortable.
- **TalkBack** : le clavier expose une description globale, pas chaque touche. Les notes restent inaccessibles individuellement.
- **Training** : la partie basse reste généreuse sur les grands écrans. Une bande « Hear · Feel · Name » ou un centrage vertical du bloc de réponses pourrait équilibrer la composition.
- **Label actif** : à 320 dp, « Assessments » peut être tronqué. L’ellipsis évite le débordement, mais le libellé reste petit.

## Vérifications

- `:app:compileDebugKotlin` OK.
- `:app:testDebugUnitTest` OK.
- `:app:recordRoborazziDebug` OK.
- Captures revues : Home 411/360, Training question/feedback/result, navigation 360, écran Assessments.
