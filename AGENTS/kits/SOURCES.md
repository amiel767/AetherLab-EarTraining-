# Sources de design — consulter AVANT de dessiner

Règle utilisateur (2026-11-27) : **un agent ne dessine jamais de mémoire avec ses
propres connaissances.** Il cherche d'abord une entrée de kit, une référence locale
ou un skill de design, puis il compose. Le geste est outillé, pas seulement écrit :

```bash
python3 tools/design_lookup.py --text 'knob verre arc'      # kits + refs + skills + code
python3 tools/design_lookup.py --text 'glass card' --web    # + repos GitHub (licence, taille)
```

L'appel écrit `.cache/design/lookup.json` ; le hook `pre-commit` (`tools/skill_gate.py`)
**refuse** un fichier visuel stagé si ce témoin est absent ou plus ancien que le fichier.
Échappement : `DESIGN_OK=1 git commit ...`.

## 1. Ce qui est déjà local — à utiliser en premier

| Ressource | Contenu | Taille | Comment s'en servir |
|---|---|---|---|
| `design/DesignKit/INDEX.md` | **228 entrées compilées** `M001..M228` (verre, néomorphisme, knobs, faders, fenêtres, fonds, effets) | 24 K | `design_lookup.py` cite l'entrée + le fichier |
| `app/src/main/java/com/eartraining/designkit/` | le code de ces 228 entrées (18 fichiers) | 4 759 l. | appel direct du composable |
| `design/StudioKit/INDEX.md` | **138 entrées** `S001..S138` (identités d'instrument, compteurs, 3D, menus roue) | 20 K | idem, couche « identité » |
| `app/src/main/java/com/eartraining/studiokit/` | code du kit 2 (10 fichiers) | 3 745 l. | `InstrumentTheme(identité) { … }` |
| `design/ref/` | références visuelles et planches | 496 K | images et notes de direction |
| `design/research/taste-skill/` | jeu de données palette/typographie (Taste Skill) | 100 K | valeurs de référence, pas un thème |
| `.agents/skills/ui-ux-pro-max/` | 194 palettes, 74 pairings, 80 styles, 141 règles UX | 3,8 M | `search.py` du skill |
| `DesignKit.md` | bibliothèque de conception (27 familles, snippets Compose/XML, coût de rendu) | 88 K | citer par section |

**Conclusion mesurée : la base de création est déjà là.** Ce qui manquait n'était pas
un dépôt de plus, mais un moyen de *trouver* dans ce qui existe — c'est
`tools/design_lookup.py`.

## 2. Dépôts externes — cloner ou consulter ? (mesuré le 2026-11-27)

| Dépôt | Licence | Taille | Décision | Pourquoi |
|---|---|---|---|---|
| `anthropics/skills` | voir `LICENSE` du dépôt | 5 Mo | **consulter** | les skills sont déjà exposés au runtime ; cloner duplique |
| `nextlevelbuilder/ui-ux-pro-max-skill` | MIT | 8 Mo | **déjà local** (importé) | données dans `.agents/skills/ui-ux-pro-max/` |
| `cuellarfr/design-skills` | MIT | < 1 Mo | **déjà local** (`design-critique`) | — |
| `tabler/tabler-icons` | MIT | **1 120 Mo** | **ne pas cloner** — `raw.githubusercontent.com` à la demande | 6 500 SVG ; on n'en convertit que quelques-uns (`tools/svg2vector.py`) |
| `google/material-design-icons` | Apache-2.0 | **5 049 Mo** | **ne pas cloner** — API/raw à la demande | 5 Go pour 20 icônes utilisées |
| `ibelick/background-snippets` | **licence non détectée** | < 1 Mo | **ne pas utiliser** | provenance/licence non vérifiable (règle du dépôt) |

**Règle qui en découle :** on clone ce qui est **petit, licencié et relu souvent**
(kits, jeux de données de skills — déjà fait) ; on **consulte à la demande** ce qui est
gros et ponctuel (icônes). Un clone de 1 Go pour trois SVG est un coût de disque, de
`git status` et de sauvegarde, sans bénéfice.

Commande de récupération ponctuelle d'une icône (sans clone) :

```bash
curl -sL "https://raw.githubusercontent.com/tabler/tabler-icons/main/icons/outline/adjustments.svg" -o /tmp/x.svg
python3 tools/svg2vector.py /tmp/x.svg app/src/main/res/drawable/ic_x.xml --size 20
```

## 3. Modelage — toujours en assistance

Le modelage n'est pas une étape facultative après le dessin : c'est la couche qui
**produit** le contrôle à partir des primitives.

- Skill : `.agents/skills/kit-exploitation-and-modeling/` (primitives, matières, relief,
  déformation, shaders).
- Code : `app/src/main/java/com/eartraining/designkit/KitModelage.kt` — **40 modules
  `mk01..mk40`**, 3 variantes chacun, 14 animés.
- Agents : `designer` (produit la spec) travaille **avec** `creative-modeler` (exploration)
  et `design-critic` (verdict) ; `architect` ne décide de la structure qu'après.

Chaîne imposée pour toute tâche visuelle :

```text
design_lookup  →  entrée de kit (M/S)  →  modelage si le contrôle n'existe pas
               →  spec mesurée (dp/sp, états)  →  critique  →  capture + mesure
```

## 4. Skills de design à faire tourner (jamais utilisés au 2026-11-27)

`kit-exploitation-and-modeling`, `structural-reuse-intelligence`, `creative-intelligence`,
`visual-functional-judgment`, `design-critique`, `design-system`, `anti-slop`,
`ui-ux-pro-max`, `frontend-design`, `compose-visuals-footguns`,
`compose-component-design`, `html-to-compose-fidelity`, `mockup-to-android-xml`,
`svg-to-android-vector`.

Le hook `user_prompt_submit` injecte désormais une **rotation** : deux d'entre eux,
pertinents pour la tâche et **jamais utilisés**, sont proposés à chaque message
(`tools/skill_ledger.py --never-relevant`).

## 5. Références consultables trouvées par recherche (2026-11-27)

Recherche Firecrawl + API GitHub. Critère : licence vérifiable, taille, et **ce qui est
réellement transférable vers Compose**.

| Référence | Licence | Ce qui se transfère | Ce qui ne se transfère pas |
|---|---|---|---|
| `JUNGHERZ/GlassKit` (★19, 4 Mo, MIT) — 38 composants verre, `SKILL.md` optimisé pour agent | MIT | discipline de **tokens** (aucune surcharge de littéral), anneau de focus **3:1 minimum** en clair comme en sombre, `--droplet` (l'objet choisi glisse sur une goutte, s'étire, se pose avec un léger rebond), AA sur les remplissages d'accent | les classes CSS et le balisage HTML : l'app est en Compose, et `PRECEDENCE.md` interdit qu'une pile CSS prime sur `DesignKit.md` |
| `ibelick/background-snippets` (★2 028) | **non détectée** | — | **écarté** : licence non vérifiable, donc pas de provenance défendable |

**Décision : GlassKit n'est pas importé comme skill.** Son `SKILL.md` documente des
classes CSS qu'aucune ligne de ce dépôt ne peut appeler ; l'importer ajouterait un
concurrent lexical à `kit-exploitation-and-modeling` sans contenu applicable. Il est
**cité comme référence de comportement** (focus, mouvement, tokens) dans cette section,
ce qui suffit à l'exploiter sans polluer le sélecteur.

Le mouvement « droplet » est le seul élément qui manque réellement à nos contrôles
segmentés : il se réalise en Compose par `animateDpAsState` avec un ressort
(`KitMotion`) et une largeur interpolée entre l'ancien et le nouvel item — pas par un
portage du CSS.
