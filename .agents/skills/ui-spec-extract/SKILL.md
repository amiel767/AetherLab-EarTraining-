---
name: ui-spec-extract
triggers: extract spec ratio depuis profil visuel rendu luminance utiliser lumiere coder composant ressemble stries
description: Transforme une image de référence d'UI en spec JSON chiffrée (ratio, palette hex, profil de luminance, période de stries, lumière) via extract_spec.py. À utiliser avant de coder un composant visuel depuis une image, ou quand un rendu ne ressemble pas à la référence.
---

# Extraction de spec chiffrée

Objectif : remplacer « à l'œil » par des mesures. Dépendances : `numpy`, `Pillow`.

> **Dépôt NewKeys- — vérifié sur une capture réelle le 2026-12-06** (`mixer_keyboard_open.png`,
> molette pitch). Mesures obtenues sur le corps 124×152 px, comparées au code source :
> ratio `0.8158` (code : 124/152), `stripes.period_px = 8.0` (code : `2.9.dp × 2.75 px/dp = 7.97`),
> `stripes.count = 19`, `cylinder_hint.edge_vs_center_lum_x = -15.9` (bords sombres).
> **Trois pièges mesurés :**
> 1. **Un seul intrus dans le recadrage fausse tout.** Une touche blanche à 10 % de la surface a donné
>    un ratio 1.41 au lieu de 0.82 et une palette dominée par le blanc. Recadrer STRICTEMENT le composant.
> 2. **Le rayon de coin n'est pas fiable sur un objet sombre dans un creux sombre** : 0 ou 6 px au lieu
>    de 32 px, alors que `corner_radius_reliable` pouvait valoir `true`. Croiser avec le code source.
> 3. **`cylinder_hint` peut être dominé par un reflet** (un stop clair à 5 % a donné `+94` « bords
>    clairs »). Lire `lum_profile_across_x_16`, pas seulement le signe résumé.

## 1. Préparer l'image
- Recadre serré sur UN composant, vue de face. Une image = un composant.
- Si la photo est en perspective (comme un clavier pris de biais) : mesures peu fiables → demande une vue de face, ou note `WARNING perspective` dans le rapport.
- Fond le plus uni possible autour (le script détecte l'objet par différence avec le fond ; monte `--tol` si l'ombre/halo est compté dans la bbox).

## 2. Lancer
```
python3 .agents/skills/ui-spec-extract/scripts/extract_spec.py ref.png --out spec.json
python3 .agents/skills/ui-spec-extract/scripts/extract_spec.py grande.png --crop x,y,w,h --out spec.json
python3 .agents/skills/ui-spec-extract/scripts/extract_spec.py ref.png --axis horizontal   # stries en lignes horizontales (molette verticale)
```

## 3. Lire le résultat → paramètres de recette
| Clé du JSON | Signification | Où ça va |
|---|---|---|
| `aspect_w_over_h` | ratio exact | `Modifier.aspectRatio(...)` — jamais deviné |
| `palette[]` (hex, share, lum) | couleurs réelles par part de surface | classe-les par `lum` : la plus sombre = fente/ombre, médianes = corps, la plus claire (petite part) = highlight |
| `cylinder_hint.edge_vs_center_lum_x` | négatif = bords plus sombres que le centre | `edgeColor` plus sombre que `centerColor` ; plus la valeur est négative, plus `edgeStop` grand |
| `lum_profile_across_x_16` | forme du dégradé en travers | vérifier que le dégradé du corps suit cette courbe |
| `stripes.period_px`, `stripes.count` | pas des stries | `count` = hauteur_zone / period ; **ne pas inventer un count** |
| `stripes.peak_to_valley_lum` | contraste des stries | écart highlight/ombre : ≈ 40+ = marqué, < 15 = subtil |
| `light.top_minus_bottom_lum` | > 0 : lumière du haut | spéculaire et highlights en haut/gauche |
| `corner_radius_over_min_side` | rayon relatif | n'utilise que si `corner_radius_reliable` = true, sinon mesure à la main sur l'image |

## 4. Limites (à dire, pas à cacher)
- Le rayon de coin est approximatif ; une ombre/halo autour peut le fausser.
- Les stries sont détectées dans la bande centrale (35 %–65 % de la largeur) ; une texture non périodique renvoie `present: false` — dans ce cas ne mets PAS de stries régulières.
- Le script ne voit ni la LED ni les reflets fins : relève-les à la main avec `ESTIMATED`.
- Les mesures de photo gardent l'éclairage de la photo ; c'est voulu quand on copie un rendu, à adapter sinon.

## 5 bis. Image 3D / rendu photoréaliste (mesuré 2026-12-06)

Testé sur `loudspeaker_3d.png` (Fluent Emoji 3D, MIT, 256×256) traduit en Canvas :

- **Le script ne donne pas la silhouette.** Sur un PNG à transparence, relever le contour par le
  canal alpha (`xmin/xmax` par ligne, pas de 6 px, puis le retour) : c'est ce qui fait passer
  `edge_corr` de **0,12 à 0,29** et SSIM de **0,725 à 0,797**.
- **La palette par part de surface rattrape l'œil.** 38 % de la surface est lavande
  (`#BEB1D0`, `#CBC4D4`, `#B4A2C7`) sur un objet que l'œil lit « rose » : peindre le corps en rose
  a coûté ΔE 24,8 ; la correction mesurée donne ΔE 16,3.
- **`xmin/xmax` par ligne n'est pas un contour.** Ça remplit les creux : sur le haut-parleur, le
  pavillon se soude au corps et le dessin devient une **dalle** (ssim objet 0,33, IoU 0,80, et
  l'utilisateur le voit tout de suite). Correctif : bandes horizontales exactes (trous conservés)
  → IoU **0,975**, ssim objet **0,50**. Tracer le contour, jamais les extrêmes de ligne.
- **Plafond réel : ≈ 0,80 SSIM en Canvas.** Un rendu 3D à ombres douces et occlusion ambiante ne se
  redessine pas à l'identique. Pour « 100 % identique », garder le raster : mesuré **1,0000 / ΔE 0,0**
  (`Image(painterResource(...))`). Ne jamais promettre 100 % en vectoriel.

## 5. Compléter avec un modèle fort (optionnel mais recommandé)
`references/vision-prompt.md` : prompt à donner à un modèle vision capable pour décrire la structure en couches. Le modèle faible n'a plus qu'à exécuter.
