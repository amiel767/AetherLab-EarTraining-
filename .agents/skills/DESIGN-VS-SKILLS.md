# Design documents vs design skills — measured comparison (2026-11-23)

Every number below was measured in this checkout (`wc -l`, `grep -c`, `du`).

## The corpus

| Source | Volume | Structure | Code | Language |
|---|---|---|---|---|
| `DesignKit.md` | 2 604 l. / 88 K | 141 sections, 27 families (§1-27) | 128 blocs, 24 `Modifier.*` | FR |
| `DESIGN_AGENT.md` | 602 l. / 32 K | 15 sections | 90 blocs | FR |
| `AGENT_DESIGNER.md` | 221 l. / 20 K | 10 sections, protocole 6 phases | — | FR |
| `AGENTS/kits/DesignKit/INDEX.md` | 301 l. / 24 K | 228 entrées `M001..M228` | — | FR |
| `AGENTS/kits/StudioKit/INDEX.md` | 185 l. / 20 K | 138 entrées `S001..S138` | — | FR |
| `ui-ux-pro-max` | 243 l. + **3,8 M** de données | SKILL + `search.py` + 20 CSV | extraits | EN |
| `design` | 344 l. + 19 refs / 428 K | SKILL + références | — | EN |
| `design-system` | 248 l. + 7 refs / 276 K | SKILL + références | — | EN |
| `ui-styling` | 336 l. + 8 refs | SKILL + références | — | EN |
| `frontend-ui-engineering` | 346 l. | SKILL seul | — | EN |
| `accessibility-engineering` | 133 l. | SKILL seul | — | EN |
| `compose-component-design` | 50 l. + 3 refs | SKILL + références | — | EN |
| `compose-visuals-footguns` | 65 l. + **37 fichiers de pièges** | SKILL + refs | — | EN |

## Par axe — qui est le plus détaillé

| Axe | Plus détaillé | Pourquoi (mesure) |
|---|---|---|
| **Rendu Compose réel** (verre, blur, 3D, shaders, coût de rendu) | **`DesignKit.md`** | Seule source avec des snippets Compose/XML (128 blocs) et une notion de coût. Aucun skill ne couvre le rendu. |
| **Décisions de design** (palette, typo, styles) | **`ui-ux-pro-max`** | 194 palettes produit + 74 pairings + 80 styles + 141 règles UX, **interrogeables** et sourcées (URL + date de vérification). `DesignKit.md` §3 en liste 12. |
| **Architecture de tokens** | **`design-system`** | 3 couches (primitive → sémantique → composant) + 7 refs. `DesignKit.md` §2 = 1 section plate. |
| **Accessibilité** | **`accessibility-engineering`** | Audit WCAG 2.2 AA + remédiation. `DesignKit.md` §19 = principes généraux. |
| **API de composant Compose** | **`compose-component-design` + `compose-visuals-footguns`** | 37 fichiers de pièges Android réels (tokens de thème, gradients, scrims, ombres) contre 0 côté skills avant import. |
| **Process et discipline** | **`DESIGN_AGENT.md` + `AGENT_DESIGNER.md`** | 8 règles d'or, protocole anti-boucle, audit de fidélité HTML→Kotlin. Aucun équivalent dans les skills. |
| **Catalogue d'implémentation du dépôt** | **`design/*/INDEX.md`** | 228 + 138 entrées réellement compilées. Aucun skill ne connaît ce code. |

## Efficacité — ce n'est pas la même

**`DesignKit.md` est plus *complet* sur Android, les skills sont plus *efficaces* en contexte.**

- `DesignKit.md` = 88 K à charger, pas de recherche : il faut le citer **par section**
  (règle déjà en place). Coût élevé si mal ciblé, mais une seule source.
- `ui-ux-pro-max` = 243 lignes chargées + **une requête** (`search.py "..." --stack
  jetpack-compose`) qui rend 1 à 5 règles sourcées. Coût de contexte minimal, précision
  meilleure sur la décision, nulle sur le code Compose.
- Les skills `compose-*` = 50-65 lignes + références à la demande : le meilleur ratio
  signal/bruit pour « comment structurer ce composant » et « quels pièges éviter ».

**Verdict** : pour *décider* (quelle palette, quelle hiérarchie, quel état, quelle API),
les skills sont plus détaillés et plus efficaces. Pour *rendre* (quel `Modifier`, quel
coût, quel snippet), `DesignKit.md` reste seul et gagne.

## Ce qui reste faux dans les skills pour ce dépôt

- `ui-ux-pro-max` : sa stack `jetpack-compose` ne compte que **52 règles**
  (Layout 10, State 7, Performance 4…) — utile, mais très en dessous des 141 sections
  de `DesignKit.md`. Ses 1 301 lignes de stacks sont dominées par le web
  (react 67, shadcn 69, nuxt 68…).
- `ui-styling` : shadcn/ui + Tailwind, **inapplicable** à Compose.
- `design` : brand, logos, slides, bannières, photos sociales — **pas** de l'UI d'app.
- Les skills sont en anglais et leurs exemples de libellés ne doivent pas entrer dans
  l'app (règle du dépôt : UI en anglais, chaînes dans `strings.xml`).

## Comment les faire travailler ensemble

```text
1. DESIGN_AGENT.md            → règles, toujours, avant de produire
2. ui-ux-pro-max / design-system / accessibility-engineering
                              → décisions (palette, tokens, contraste, états)
3. compose-* / compose-visuals-footguns
                              → structure du composant et pièges Compose
4. DesignKit.md (par section) → snippet Compose/XML et coût de rendu
5. AGENT_DESIGNER.md          → si la source est une maquette HTML/JSX
```
