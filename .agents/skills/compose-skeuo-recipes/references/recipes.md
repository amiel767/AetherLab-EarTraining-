# Recettes de composants (ordre des couches + paramètres de départ)

Règle : la SPEC mesurée prime sur ces valeurs. Les plages ci-dessous sont des POINTS DE DÉPART pour ce que l'extraction ne mesure pas (alpha, épaisseurs fines) ; toute valeur prise ici est `ESTIMATED` et se règle via la boucle diff (un paramètre à la fois).

## Molette / slider strié (pitch, modulation)
| # | couche | helper | départ |
|---|--------|--------|--------|
| 1 | fente | `slotLayer` | depth ≈ 6 % de la largeur |
| 2 | corps cylindre | `cylinderBody` | edgeStop 0.15–0.25 ; edge plus sombre que center de 15–35 L* |
| 3 | stries | `ridges` | count = zone/period (MEASURED) ; hl α 0.25–0.35 ; sh α 0.4–0.5 ; ligne 15–20 % de la période |
| 4 | roll-off | `capShade` | top 0.3 / bottom 0.45 / span 0.10–0.15 |
| 5 | spéculaire | `specular` | x = côté lumière (spec.light) ; w 8–12 % ; α 0.08–0.14 |
| 6 | arête | `bevel` | α 0.08–0.12 |
| 7 | LED | `led` | seulement si présente dans la ref |
Zone striée partielle (comme la molette NI : corps lisse + zone striée) → `ridgeStartFrac/EndFrac`, pas de stries sur tout le corps.

## Knob rotatif (à écrire en suivant le même schéma — helpers à ajouter au kit)
Couches : ombre portée (couches alpha décalées) → socle → corps (dégradé SWEEP ou linéaire diagonal selon la ref) → anneau/grip → marqueur (trait ou point) → reflet haut-gauche → arête.
Mesurer en plus : diamètre/composant, épaisseur d'anneau, angle min/max du marqueur.

## Bouton / pad
Couches : fond creux → plaque (dégradé vertical clair→sombre, 8–25 L*) → liseré haut clair 1px → liseré bas sombre 1px → texte/icône → état pressé (inverser le dégradé + décaler de 1px).

## Écran / verre
Couches : cadre → fond sombre → contenu → dégradé de reflet diagonal (blanc α 0.04–0.08 sur 40 % de la surface) → liseré interne.

## Ajouter une recette au kit (quand aucun helper ne convient)
1. Nomme la couche et sa fonction `DrawScope.xxx(...)` pure, sans état.
2. Paramètres = nombres de la spec uniquement.
3. Ajoute-la ICI avec ses valeurs de départ et la métrique du diff qui la contrôle.
4. Ne crée pas de nouveau helper pour un usage unique : écris le code dans le composant.

## Ajouts vérifiés (2026-12-06, molette pitch réelle)

| Couche | Helper | Ce qu'il règle | Métrique du diff qui le contrôle |
|---|---|---|---|
| corps | `cylinderBody(stops)` / `bodyStops` | dégradé asymétrique mesuré (médiane par colonne) | `profile_corr_x`, `deltaE` |
| stries | `ribbedBand(periodPx, stops)` | profil réel : pic clair étroit + creux large (shader répété) | `ssim`, `edge_corr`, `stripe_period` |
| roll-off | `capShade(topColor, bottomColor)` | reflet blanc en haut, ombre en bas | `profile_corr_y` |
| reflet | `specular(startFrac, endFrac)` | le reflet ne couvre pas toute la hauteur | `profile_corr_x` (colonnes de bord) |

Valeurs mesurées de référence (`PITCH_WHEEL_SPEC`) : corps 124×152 px, `cornerFrac 0.26`,
19 stries, période 8 px, `bodyStops` de `#2A2F37` (gauche) à `#0A0D12` (bord droit),
reflet `#A2B0C0` α 0.55 sur 30–70 % de la hauteur, `bevel` α 0 (la référence n'en a pas).
