---
name: ui-modify-surgical
triggers: modify surgical robolectric shot taille modifier preuve parametre rendu existante capture utiliser regression regle
description: Règles pour modifier une UI existante avec un diff minimal : un paramètre à la fois, capture avant/après, preuve de non-régression. À utiliser pour « change la couleur/taille/position de… », « ajoute… », « corrige ce rendu ».
---

# Modification chirurgicale

> **Dépôt NewKeys- — vérifié le 2026-12-06.** Test réel sur le cylindre SkeuoKit : un seul
> paramètre changé (`specularAlpha 0.55 → 0.25`). `visual_diff before after` → `ssim=0.998, dE=0.1`,
> `worst_zone = x_gauche (dE=0.3)`, **toutes les autres zones à 0.0**. C'est la signature d'un diff
> minimal : si une zone non visée bouge, la modification a débordé.

## Avant de toucher
1. **Lis** le fichier entier du composant et cherche ses usages (`grep -rn "NomDuComposable"`). Note qui l'appelle.
2. **Capture « avant »** : `before.png` via `ui-visual-diff/references/compose-screenshot-setup.md`
   (dépôt : Roborazzi à 1 dp = 1 px, cf. `ui-replicate-workflow`). Sans « avant », pas de preuve de non-régression.
3. **Reformule la demande en 1 phrase mesurable** : « passer la couleur du bord de #121A22 à #0E141B », pas « rendre plus sombre ».
4. **Liste ce que tu NE touches PAS** (autres composants, noms, formatage, imports non concernés).

## Pendant
- Modifie le **strict nécessaire** : une valeur, une couche, une ligne. Pas de renommage, pas de refactoring, pas de reformatage de fichier entier, pas de changement de dépendances.
- Si la valeur vient d'un token/spec (`WheelSpec`, thème), change-la **à la source**, pas en doublon local.
- Si la demande est ambiguë (« plus joli », « plus réaliste ») : demande une mesure ou une image cible. Sans cible chiffrée, propose 2 options avec valeurs et attends.
- Un changement = un commit logique. Plusieurs demandes → plusieurs changements séparés, chacun vérifié.

## Après
1. Capture `after.png`.
2. `visual_diff.py before.png after.png` : le diff doit être **limité à la zone visée** (`worst_zone` cohérente avec la demande). Un écart ailleurs = régression → annule.
3. Si une cible existe (image de référence) : `visual_diff.py ref.png after.png`, verdict à joindre.
4. Rapport : fichiers modifiés, lignes changées (avant → après), verdict(s), ce qui n'a PAS été touché.

## Anti-patterns à refuser
- « J'en ai profité pour… » (nettoyer, renommer, optimiser). Interdit sans demande.
- Remplacer un composant entier alors qu'une valeur suffisait.
- Corriger un symptôme visuel avec un décalage magique (`offset(3.dp)`) sans trouver la cause (mauvais ratio, mauvaise fraction).
