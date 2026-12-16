---
name: ui-visual-diff
triggers: visual diff chaque profil alignement profils comparison compare rendu luminance utiliser chiffre rend fail
description: Compare un rendu UI à sa référence et rend un verdict PASS/FAIL chiffré (SSIM, ΔE, profils de luminance, stries, alignement) avec aperçu REF|OUT|ΔE. À utiliser après chaque rendu, avant de déclarer une tâche UI terminée.
---

# Comparaison visuelle avec verdict

> **Dépôt NewKeys- — vérifié le 2026-12-06.** La boucle complète sur la molette pitch réelle est
> passée de `ssim=0.336` (FAIL) à `ssim=0.866, dE=3.8, prof=(0.90,0.94), edges=0.79` (**PASS**) en
> 5 corrections, chacune dictée par le 1er `→` du rapport. Journal : `work/pitchwheel/journal.md`.
>
> **Deux ajouts mesurés :**
> - `--align N` : cherche le meilleur décalage de `out` dans ±N px et **recadre sur la zone commune**
>   (un `roll` replierait la colonne de bord et créerait un faux écart). Sans lui, 2-3 px de décalage
>   suffisent à faire tomber le SSIM de 0.62 à 0.36 sur une texture périodique.
> - **Rendre à 1 dp = 1 px** (`@Config(qualifiers = "…-160dpi")`) : un rendu 2,75 px/dp réduit à la
>   taille de la référence aliase les stries et fausse `edges`.
>
> `prof_x` reste la métrique la plus fragile : elle est tirée par 2-3 colonnes de bord (liseré sombre).
> Ne pas « corriger » le corps pour rattraper le bord — vérifier d'abord les colonnes extrêmes.

## Commande
```
python3 .agents/skills/ui-visual-diff/scripts/visual_diff.py ref.png out.png --align 6 --report diff.json --preview diff.png
python3 .agents/skills/ui-visual-diff/scripts/visual_diff.py ref.png out.png --ref-crop x,y,w,h --out-crop x,y,w,h
python3 .agents/skills/ui-visual-diff/scripts/visual_diff.py ref.png out.png --strict     # seuils durs (SSIM≥0.90, ΔE≤5)
```
Exit 0 = PASS, 1 = FAIL. Dépendances : numpy, Pillow.

## Métriques et seuils (mode normal)
| Métrique | Seuil | Si FAIL, ça veut dire |
|---|---|---|
| `aspect_err` | ≤ 4 % | mauvais ratio w/h → corriger EN PREMIER |
| `deltaE` | ≤ 9 | couleurs/luminosité globales fausses |
| `profile_corr` x,y | ≥ 0.90 | dégradé de volume (cylindre) faux |
| `edge_corr` | ≥ 0.55 | arêtes/stries/coins mal placés |
| `ssim` | ≥ 0.82 | structure globale différente |
| `stripe_period_err` | ≤ 12 % | mauvais nombre de stries |

Ces seuils sont des points de départ réglés sur des composants sombres ; ajuste dans `TH` du script si un composant très clair/flat est trop sévère ou trop tolérant, et note le changement.

## Ordre de correction (fixe)
1. aspect → 2. couleurs globales (ΔE) → 3. volume (profil) → 4. stries (période puis contraste) → 5. détails (arêtes, LED, spéculaire).
Raison : corriger les stries sur un corps de mauvaise couleur ne sert à rien.

## Lecture du rapport
- `worst_zone` : où chercher (`y_haut`, `x_gauche`, …).
- `diff.png` : à gauche REF, au milieu OUT, à droite carte ΔE (rouge = gros écart).
- `hints[]` : actions chiffrées dans l'ordre ; applique la 1re seulement.

## Pièges
- **Mesurer sur l'objet, pas sur la frame (mesuré 2026-12-06).** Même dessin, même référence :
  SSIM 0,7193 sur la frame complète, **0,3305 sur le masque de l'objet** — un fond uni qui occupe
  60 % des pixels gonfle le score de +0,39. Sur une icône ou un composant isolé, calculer le masque
  (différence au fond) et publier `ssim objet` + `IoU silhouette` avec le score global.
- **Un raster embarqué score 1,0000** (`Image(painterResource(...))` à 1 px = 1 dp) : c'est la seule
  preuve d'un « 100 % identique ». Un rendu Canvas doit annoncer sa mesure — mesuré 0,725 à l'œil,
  0,797 avec la silhouette relevée, plateau ≈ 0,80 sur un rendu 3D.
- **Mesurer un rendu « à plat » avant de juger.** Une traduction naïve (couleurs unies, formes
  correctes, aucun dégradé) atteint déjà SSIM 0,861 / ΔE 5,9 contre une référence CSS sombre :
  le SSIM seul ne prouve rien. C'est la corrélation de contours (0,54) qui la rejette. Exiger
  ensemble `ssim ≥ 0,82` **et** `edges ≥ 0,55` **et** `prof_y ≥ 0,80`.
- Même taille logique et même fond entre ref et out, sinon ΔE gonflé. Le script rééchantillonne `out` au cadre de `ref` mais ne corrige pas un fond différent.
- Si ref est une photo avec reflets d'éclairage, SSIM max réaliste ≈ 0.8 : vise PASS en `--strict` seulement quand ref est une capture d'écran.
- Un PASS ne remplace pas le regard humain sur le rendu final ; il garantit juste que l'agent ne livre pas une chenille.

## Rendu des captures
Voir `references/compose-screenshot-setup.md`.
