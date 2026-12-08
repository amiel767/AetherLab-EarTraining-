# ui-precision-pack

Pack de skills pour qu'un agent moyen en création produise des UI **précises** (Compose, XML, HTML) : il mesure, décompose, rend, compare, corrige — il ne « devine » plus.

## Contenu
| Élément | Rôle |
|---|---|
| `AGENTS.md` | Règles noyau toujours chargées (10 règles, format de rapport, rejets auto) |
| `ui-replicate-workflow` | Protocole maître REPLICATE / COPY / ANALYZE / MODIFY |
| `ui-spec-extract` | Image → `spec.json` chiffré (script numpy/Pillow) + prompt analyste |
| `compose-skeuo-recipes` | `SkeuoKit.kt` (couches Canvas pilotées par spec) + recettes |
| `ui-visual-diff` | Rendu vs référence → PASS/FAIL + corrections chiffrées + aperçu |
| `ui-translate-xml-html-compose` | Tables de conversion exactes HTML/CSS/XML ↔ Compose |
| `ui-modify-surgical` | Modifier sans casser : avant/après, diff minimal |

## Installation
- **Claude Code** : copier `skills/*` dans `.claude/skills/` (projet) ou `~/.claude/skills/` ; copier `AGENTS.md` (ou son contenu dans `CLAUDE.md`) à la racine du projet.
- **Autre agent** : mettre `AGENTS.md` en instructions système et référencer `skills/ui-replicate-workflow/SKILL.md`.
- Dépendances scripts : `pip install numpy pillow`.

## Un agent faible sous-déclenche les skills → lance-le explicitement
Prompt de départ à coller :
```
Tâche UI : <description>. Référence : <chemin image>.
Applique AGENTS.md et le skill ui-replicate-workflow, mode REPLICATE.
Tu ne dis « terminé » qu'avec la ligne VERDICT: de visual_diff.py collée dans ta réponse.
```

## Réalité à connaître
- Les scripts Python ont été testés ; `SkeuoKit.kt` n'a PAS été compilé : première étape = le compiler et corriger.
- Les seuils du diff sont des points de départ ; règle-les sur 2–3 composants réels.
- Le diff détecte un écart, il ne dessine pas à la place de l'agent : plus la spec est bonne, meilleur est le résultat. Idéal : modèle fort pour la phase spec, modèle faible pour l'exécution.
