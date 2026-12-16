---
name: ui-translate-xml-html-compose
triggers: drawable html xml compose layout constraintlayout translate angles vers exactes table argb maquette absolute
description: Tables exactes de conversion HTML/CSS/XML vers Jetpack Compose : px vers dp, angles de dégradé, ARGB, box-shadow, flex et absolute. À utiliser pour porter une maquette HTML ou un layout XML en Compose sans dérive de couleurs ni de proportions.
---

# Traduction HTML/CSS/XML ↔ Compose

> **Dépôt NewKeys- — vérifié le 2026-12-06.** `scripts/verify_mapping.py` applique les tables à la
> vraie maquette `AGENTS/docs/mockups/sheets-editor.html` (880 px, `linear-gradient(180deg)`,
> `border-radius:20px`, `rgba(0,0,0,.55)`, `#141B27`) : **12/12 conversions PASS**, dont
> `180deg → (dx,dy)=(0,1)` vertical, `rgba(0,0,0,.55) → 0x8C000000`, `#11223344 → 0x44112233`.
> Le lancer avant de convertir un écran :
> `python3 .agents/skills/ui-translate-xml-html-compose/scripts/verify_mapping.py --html <fichier> --target-dp <largeur>`.

## Procédure (COPY)
1. **Inventaire** : liste tous les éléments du source avec leurs valeurs brutes (px, couleurs, angles, ombres) dans un tableau `source_values.md`. Rien n'est converti de tête.
2. **Facteur d'échelle** : `k = largeurCibleDp / largeurSourcePx`. Toute longueur en px × k. Les fractions/pourcentages ne changent pas. Écris `k` dans le journal.
3. **Conversion ligne par ligne** avec `references/mapping-tables.md`. Une ligne source → une ligne Compose, même ordre.
4. **Préserver la hiérarchie visuelle** : l'ordre de dessin (z-order) du source = ordre d'appel en Compose (`layer-list` : premier = dessous ; CSS : ordre du DOM + z-index).
5. **Ne pas « traduire l'intention »** : si le source a `border-radius: 7px`, ça donne `7 × k` dp, pas « 8.dp parce que c'est plus propre ».
6. Rendre, puis `ui-visual-diff` contre une capture du source (navigateur ou émulateur). Pour du HTML : capture avec le navigateur à la taille du source.

## Pièges fréquents (à vérifier systématiquement)
- **Ordre ARGB** : CSS `#RRGGBBAA` ≠ Compose `Color(0xAARRGGBB)`. Convertis explicitement.
- **Angles de dégradé** : CSS (0° = vers le haut, sens horaire) ≠ XML Android (0° = gauche→droite, 90° = bas→haut) ≠ Compose (pas d'angle : deux points). Utilise les formules du fichier de mapping.
- **box-shadow** n'existe pas tel quel ; `Modifier.shadow` n'est PAS équivalent (ombre Material). Voir recettes d'ombre dans le mapping.
- **inset shadow** : à dessiner en couches (cf. `slotLayer` du kit).
- **px → dp → sp** : sp pour le texte (suit l'échelle de police), dp pour le reste ; ne mélange pas.
- **Filtres** (`blur`, `backdrop-filter`) : support dépendant de l'API ; signale la dégradation au lieu de la cacher.
