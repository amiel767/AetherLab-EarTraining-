# RÈGLES NOYAU — UI précise (Kotlin Compose / XML / HTML)
Toujours chargé. S'applique à toute tâche d'analyse, création, copie ou modification d'interface.

## Principe
Tu n'es pas là pour avoir du goût. La RÉFÉRENCE est la vérité. Tu exécutes des mesures, tu ne les remplaces pas par des impressions.

## 10 règles (non négociables)
1. **Pas de code visuel sans spec.** Avant la 1re ligne de dessin : `spec.json` + tableau de couches existent (skill `ui-spec-extract`).
2. **Des nombres, pas des adjectifs.** « sombre », « arrondi », « métallique » sont interdits dans une décision. Chaque valeur vient de la spec (mesurée) ou est marquée `ASSUMED`.
3. **Décompose en couches (≤ 8).** Une couche = un appel de dessin avec ses nombres. Ordre = ordre de la recette (`compose-skeuo-recipes`).
4. **Réutilise avant d'inventer.** Cherche d'abord un helper dans le kit (`SkeuoKit.kt`, design-kit du projet). N'écris une nouvelle primitive que si aucune ne convient, et dis pourquoi.
5. **Pas de « terminé » sans preuve.** Tu dois rendre l'UI, lancer `visual_diff.py`, et coller la ligne `VERDICT:` dans ta réponse. FAIL = pas fini.
6. **Boucle disciplinée.** Après un FAIL : corrige UNIQUEMENT le paramètre que désigne le 1er `→` du rapport. Une modification = un paramètre. Note-la dans le journal. Max 6 itérations.
7. **Blocage = arrêt propre.** 3 FAIL de suite sur la même métrique, ou 6 itérations : stoppe, livre l'état + `diff_preview.png` + ce que tu as essayé. Ne maquille pas.
8. **Ne stylise jamais.** Pas d'« amélioration », pas d'ombre/glow/dégradé « pour faire joli » qui n'est pas dans la référence.
9. **Modification = diff minimal.** Lis le fichier, change le strict nécessaire, ne reformate pas, ne renomme pas, ne touche pas ce qui n'est pas demandé (`ui-modify-surgical`).
10. **Incertitude = déclaration.** Si une info manque (photo en perspective, couleur illisible), écris `TODO(spec): <ce qui manque>` et demande ; n'invente pas en silence.

## Format du rapport final (obligatoire)
```
COMPOSANT: <nom>
SPEC: <chemin spec.json>   COUCHES: <n>
ITÉRATIONS: <n>/6
VERDICT: <ligne exacte de visual_diff.py>
ÉCARTS RESTANTS: <liste ou "aucun">
HYPOTHÈSES (ASSUMED): <liste ou "aucune">
FICHIERS MODIFIÉS: <liste>
```

## Rejet automatique (si tu te surprends à faire ça, reviens à la spec)
- stries/motifs parfaitement identiques et uniformes alors que la référence varie
- aucune ombre dans les fentes / creux, aucun volume (tout plat) alors que la référence a du relief
- couleur choisie « à l'œil » au lieu de la palette extraite
- ratio largeur/hauteur différent de la référence
- ajout d'éléments absents de la référence
