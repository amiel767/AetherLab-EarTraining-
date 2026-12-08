## Ce que la mesure a appris (Iron Grip, 2026-11-27)

Ces regles viennent d'un portage mesure (compresseur Iron Grip), pas d'une theorie.
Chaque ligne a coute une passe.

### 1. Une texture statique se REND depuis le CSS, elle ne se reinvente pas

Un empilement de `Brush` Compose « a peu pres » ne reproduit pas un `box-shadow` a
quatre couches + un `radial-gradient` + un `filter: blur`. On rend la texture une
fois, avec **le meme markup et le meme CSS** (`tools/fxcomp/knob_assets.py`), en 3x,
et on la livre en `drawable-nodpi`.

- Les **pseudo-elements sont rendus par le navigateur** : `.cap::after` (le reflet
  speculaire) n'a pas besoin d'etre recopie, il suffit que `.cap` existe. Si le
  reflet manque, c'est le *markup* qui est incomplet, pas le CSS.
- Ce qui **bouge** reste dessine : arc de valeur, index, aiguille, courbe.
- Verification : echantillonner le point du reflet dans la texture et dans la
  maquette (ici `(111,130)` : 83,89,96 contre 82,88,94). Un reflet « absent » se
  prouve par des chiffres, pas a l'oeil.

### 2. `conic-gradient` x `mask: conic-gradient` = UN seul `sweepGradient`

Le CSS multiplie une couleur par un masque, tous deux en conique. On fusionne en un
seul `Brush.sweepGradient` dont chaque arret porte `alpha = couleur(t) x masque(t)`.

**Le piege qui a produit les bouts durs** : un arret peut exister pour la *couleur*
et pas pour l'opacite. Exemple reel, `.hero .pipe` :

```css
conic-gradient(from 225deg, accB 0, acc 42%, acc 88%, acc2 100%)   /* couleur */
mask: conic-gradient(from 225deg, transparent 0, #000 30%, #000 70%, transparent 106%)
```

A `t = 0.88` la couleur est `acc` (opaque) mais le **masque vaut deja 0.5**
(`(1.06 - 0.88) / (1.06 - 0.70)`). Mettre `alpha = 1` sur cet arret tient la bande
pleine jusqu'a 277 deg puis la coupe en 24 deg, au lieu de l'eteindre sur 48.
Regle : **chaque arret calcule son alpha depuis le masque**, jamais depuis la couleur.

### 3. Ne jamais re-multiplier par un facteur « de correction »

`opacity` du CSS est le **seul** multiplicateur. Re-multiplier la passe pleine par
0,82 (pour compenser un halo) a fait tomber le plateau de la bande de 122 a 108
(R-B mesure). Le halo est une **passe separee** (elargie, faible alpha), pas un
coefficient sur la passe nette.

### 4. Mesurer un PROFIL, pas une moyenne

L'ecart moyen du potard valait **6,5/255** — bon — alors que la bande etait fausse :

| angle | 246 | 258 | 270 | 282 | 294 |
|---|---|---|---|---|---|
| maquette | 117 | 108 | 79 | 54 | 6 |
| avant | 113 | 112 | 112 | 93 | 33 |

Une moyenne ne voit pas une **pente**. Sur tout element dont la valeur varie le long
d'un axe (arc, degrade, aiguille), mesurer le **profil** le long de cet axe
(`tools/fxcomp/diff.py` le fait : profil angulaire + plateau + largeur d'extinction).

### 5. Les cotes de la maquette sont en dp, la geometrie du Canvas en pixels

`75f` / `186f * 0.72` / `inset = 8f` sans `* density` dessine a `1/densite` de
l'echelle. Regle : fractions de `size`, ou `dp * density`.

### 6. Le rapport de fidelite est une COMMANDE, pas une prose

    python3 tools/fxcomp/diff.py            # tableau par zone + profils + report.json

Un rapport sans chiffres reproductibles n'est pas un rapport. Le `report.json` est
ecrit a cote des captures pour que n'importe quel agent (ou hook) puisse le relire.

### 7. Ce qui ne se reproduit pas — a declarer, pas a masquer

- `backdrop-filter` (verre depoli derriere un panneau) : Compose n'a pas d'equivalent
  bon marche avant l'API 31. A declarer.
- Les polices **synthetisees** (Space Grotesk 900 absent) : le titre sort 2-3 %
  plus large. Mesure, declare, accepte.
- Les captures ne sont comparables qu'a **meme echelle** : verifier que la fenetre
  de la maquette occupe exactement la meme surface dans les deux images, sinon tous
  les ecarts sont faux.
