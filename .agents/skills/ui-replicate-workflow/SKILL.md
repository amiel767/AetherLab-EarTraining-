---
name: ui-replicate-workflow
triggers: replicate workflow traduis drawable depuis couche pixel html rendu spec demande tradui utiliser reproduire
description: Protocole maître pour reproduire, copier ou analyser une UI (Compose, XML, HTML) depuis une image ou du code : spec chiffrée, couches, rendu, diff pixel, verdict PASS/FAIL. Utiliser dès qu'on demande « reproduis cette image », « fais ce composant », « traduis cette UI ».
---

# Protocole maître — répliquer une UI avec précision

Lis aussi `references/core-rules.md` (les 10 règles noyau du pack). Ce skill orchestre les autres :
`ui-spec-extract` → `compose-skeuo-recipes` → `ui-visual-diff`, et `ui-translate-xml-html-compose` / `ui-modify-surgical` selon le mode.

> **Dépôt NewKeys- — adapté et vérifié le 2026-12-06.**
> Le dossier de travail est `work/<composant>/` à la racine du dépôt (suivi par git : il survit
> aux resets de sandbox). Rendu hors device : Roborazzi, **à 1 dp = 1 px**
> (`@Config(qualifiers = "w851dp-h393dp-160dpi")`) pour que la sortie ait la taille native de la
> référence et qu'aucun rééchantillonnage n'aliase les stries.
> Priorité : les règles du dépôt (`AGENTS.md`, `DESIGN_AGENT.md`, `PRECEDENCE.md`) priment sur ce
> pack. Vérifié de bout en bout sur la molette pitch réelle : `work/pitchwheel/` (VERDICT PASS).
> Les phases 2→5 ont demandé **5 itérations** ; c'est le comportement attendu, pas un échec.

## Choisir le mode
| Demande | Mode | Chemin |
|---|---|---|
| image/maquette → code | REPLICATE | phases 0→6 ci-dessous |
| code HTML/XML/CSS → Compose (ou inverse) | COPY | `ui-translate-xml-html-compose`, puis phases 4→6 |
| comprendre/expliquer une UI existante | ANALYZE | phases 0→1 seulement, livrer la spec |
| changer un composant existant | MODIFY | `ui-modify-surgical`, puis phases 4→6 |

## Phase 0 — Intake (2 min)
1. Vue de FACE et recadrée serrée sur l'objet. Si la référence est en perspective ou entourée de bruit : demande une meilleure image ou note `TODO(spec)`. Ne devine pas.
2. Note la taille cible en dp (ou « même taille que l'image / 1 px = 1 dp »).
3. Crée un dossier de travail `work/<composant>/` avec : `ref.png` (recadrée), `spec.json`, `layers.md`, `journal.md`.

## Phase 1 — Spec (jamais sauter)
1. `python3 .agents/skills/ui-spec-extract/scripts/extract_spec.py work/<c>/ref.png --out work/<c>/spec.json` (voir `ui-spec-extract`).
2. Remplis `layers.md` avec `references/layers-template.md` : une ligne par couche, chaque nombre étiqueté `MEASURED` (vient du script) / `ESTIMATED` (relevé sur l'image) / `ASSUMED` (hypothèse, à lister dans le rapport).
3. Si un modèle plus fort est disponible : c'est LUI qui fait la phase 1 (prompt dans `ui-spec-extract/references/vision-prompt.md`), le modèle faible exécute 2→6.
4. Vérification de la spec avant de coder : ratio w/h présent ? palette en hex ? nombre de couches ≤ 8 ? chaque couche a un ordre ? Sinon, complète.

## Phase 2 — Plan
Pour chaque couche, écris la ligne d'appel prévue : `helper(param=valeur_de_la_spec)`.
Choisis la recette dans `compose-skeuo-recipes/references/recipes.md`. Aucune couche sans helper ou sans justification « pas de helper ».

## Phase 3 — Build
- Un seul `@Composable` pour le composant, paramétré par une `data class XxxSpec` (les nombres de la spec, pas des littéraux éparpillés).
- Ajoute un `@Preview` à taille FIXE (`widthDp`, `heightDp` de la spec), fond identique à la référence.
- Construis couche par couche dans l'ordre de la recette ; compile à chaque couche.

## Phase 4 — Rendu
Produis `work/<c>/out.png` à la même taille logique que la référence. Méthodes : `ui-visual-diff/references/compose-screenshot-setup.md` (Roborazzi/Paparazzi, ou `adb exec-out screencap`).
Si tu ne peux pas rendre : dis-le explicitement et passe en « livraison non vérifiée » — interdit de prétendre à la précision.

## Phase 5 — Comparaison + boucle
```
python3 .agents/skills/ui-visual-diff/scripts/visual_diff.py work/<c>/ref.png work/<c>/out.png \
    --align 6 --report work/<c>/diff.json --preview work/<c>/diff.png
```
- PASS → phase 6.
- FAIL → lis le 1er `→`. Change UN paramètre du groupe désigné. Re-rends. Re-compare. Ajoute au `journal.md` : `iter N | métrique en échec | paramètre changé | avant → après | nouveau verdict`.
- Ouvre `diff.png` (REF | OUT | carte ΔE) : la zone rouge est l'endroit à corriger.
- Même métrique en échec 3 fois, ou 6 itérations : arrêt propre (règle 7).

## Phase 6 — Livraison
Rapport au format de `AGENTS.md`. Joint `out.png`, `diff.png`, `spec.json`. Liste les `ASSUMED`.

## Cas d'école : « la molette qui ressemble à une chenille »
Cause : l'agent a codé le mot « molette » (= rayures horizontales) au lieu de la référence. La spec chiffrée l'aurait attrapé : période de stries réelle, volume cylindrique (bords sombres), ratio, LED, fente. Le diff aurait donné FAIL sur « profil de luminance » et « période de stries » avant même de montrer quoi que ce soit à l'humain.

## Échelle d'essais (méthode mesurée 2026-12-06)

Référence complexe : ne pas viser la fidélité en un coup. Rendre une échelle **cumulative** où
chaque niveau ajoute **une seule capacité CSS** (à plat → fond → puits → capuchon → anneau →
dégradé conique → reflet → LED → ombres → correction d'angle). Le delta de chaque niveau attribue
la fidélité à une capacité précise ; un **delta négatif** nomme une vraie erreur de conversion au
lieu d'un « pas assez fini ».

Mesuré sur un potard 180×220 (11 rendus, un build) : 10 niveaux, **1 seul PASS** (0,916), 3 deltas
négatifs — deux dus au rayon radial et à l'angle conique, corrigés au niveau 11 (**0,951**, ΔE 2,2).
Livrable : `scores.json` + tableau `niv / verdict / ssim / dE / prof / edges / zone`.
