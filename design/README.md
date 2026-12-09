# Design System — EarTraining

Source de vérité visuelle du projet : **Acoustic Studio & Nocturne Resonance**.

## Contenu

| Fichier | Rôle |
|---|---|
| `DESIGN_SYSTEM.md` | Spécification : palette, typographie, espacements, mouvement, anti-slop |
| `EarTraining_DesignSystem_Pack.zip` | Pack original reçu (provenance) |
| `ear_training_design_system/ui/theme/` | Tokens Kotlin : couleurs, typo, formes, mouvement, thème |
| `ear_training_design_system/ui/components/` | Composants : surface, bouton tactile, barre bulle, sélecteur de représentation |

Le package a été renommé de `com.aetherlab.eartraining` vers `com.eartraining`
pour suivre le namespace du dépôt. Les sources extraites sont la référence de
travail ; le ZIP reste la trace de la livraison d'origine.

## Intégration prévue

1. Copier `ui/theme/*.kt` dans `app/src/main/java/com/eartraining/ui/theme/`.
2. Copier `ui/components/*.kt` dans `app/src/main/java/com/eartraining/ui/components/`.
3. Envelopper l'activité racine dans `EarTrainingTheme { … }`.
4. Embarquer **Plus Jakarta Sans** et **JetBrains Mono** dans `res/font`, puis
   remplacer `FontFamily.SansSerif` / `FontFamily.Monospace` dans `Type.kt`.
5. Corriger les points de l'audit avant de figer les écrans (voir
   `docs/DESIGN_SYSTEM_ANALYSIS.md`).

## Prévisualiser le pack

```bash
python3 tools/design_pack_page.py
# page servie par tools/serve.py :
# https://work-1-ehlmdovzjtndpjcp.prod-runtime.all-hands.dev/eartraining-design-system/
```

Le générateur lit les tokens dans les fichiers Kotlin, vérifie les références
`EarTheme.*`, l'équilibre des accolades, puis écrit une page statique. Aucun
build Android n'est nécessaire pour voir le pack.
