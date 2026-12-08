# layers.md — tableau de couches (à remplir AVANT de coder)

Composant : ______   Taille cible : ____ dp × ____ dp   Ratio w/h : ____ (MEASURED)

Toutes les géométries en FRACTIONS du composant (0.0–1.0) pour rester indépendant de la taille.

| # | rôle | forme | géométrie (fractions) | remplissage / couleurs (hex) | autres nombres | source |
|---|------|-------|-----------------------|------------------------------|----------------|--------|
| 1 | fente / logement | roundRect | x0 y0 w1 h1, r=0.__ | #______ (creux) | ombre interne depth=__px | MEASURED |
| 2 | corps | roundRect | inset __ | bords #______ → centre #______, edgeStop=0.__ | axe de l'ombrage : x / y | MEASURED |
| 3 | stries | lignes | zone y 0.__→0.__ | highlight #______ α__, ombre #______ α__ | count=__, épaisseur=__ % période | MEASURED |
| 4 | roll-off haut/bas | dégradé | tout le corps | noir α__ en haut, α__ en bas | stop=0.__ | ESTIMATED |
| 5 | spéculaire | bande | x=0.__, largeur=0.__ | blanc α__ | | ESTIMATED |
| 6 | arête / biseau | stroke | contour corps | #______ α__ | épaisseur 1px | ESTIMATED |
| 7 | LED | roundRect | x0.__ y0.__ w0.__ h0.__ | #______ + glow α__ | | MEASURED |

Règles : ≤ 8 lignes. Chaque cellule remplie par un nombre ou un hex. Pas d'adjectif.
`ASSUMED` = à recopier dans le rapport final.
