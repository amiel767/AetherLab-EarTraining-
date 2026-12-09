# Design System — EarTraining

Source de vérité visuelle du projet : **thème AetherLab — Slate & Soft Blue**.
L'interface de l'app est en **anglais** ; la documentation interne reste en
français.

## Contenu

| Fichier | Rôle |
|---|---|
| `DESIGN_SYSTEM.md` | Spécification : palette AetherLab, typographie, espacements, mouvement, anti-slop |
| `EarTraining_DesignSystem_Pack.zip` | Pack original reçu (provenance) |
| `ear_training_design_system/ui/theme/` | Tokens Kotlin : couleurs, typo, formes, mouvement, thème |
| `ear_training_design_system/ui/components/` | Composants : surface, bouton tactile, barre bulle, sélecteur de représentation |

Le package a été renommé de `com.aetherlab.eartraining` vers `com.eartraining`
pour suivre le namespace du dépôt. Les sources extraites sont la référence de
travail ; le ZIP reste la trace de la livraison d'origine.

## Thème

Les couleurs reprennent les tokens d'AetherLab (`AppColors.kt`) :

- fond `#141B27` → `#0F141D`, panneaux `#1A2230` / `#232C3E` ;
- encre `#E9EDF5`, texte secondaire `#9AA6B9`, texte discret `#8893A7` ;
- accent bleu `#8FB2E8`, sauge `#86A394`, ambre `#D8A24A`, rose `#C2587A`,
  danger `#E8708F` ;
- rayons 18 / 16 / 12 dp, pilule ; polices Plus Jakarta Sans + JetBrains Mono.

Les valeurs dérivées (surface3, textes AA, accents du mode papier) ne changent
que la luminance, jamais la teinte. Elles sont documentées dans
`DESIGN_SYSTEM.md` §2.

## Intégration prévue

1. Copier `ui/theme/*.kt` dans `app/src/main/java/com/eartraining/ui/theme/`.
2. Copier `ui/components/*.kt` dans `app/src/main/java/com/eartraining/ui/components/`.
3. Envelopper l'activité racine dans `EarTrainingTheme { … }` (sombre par défaut).
4. Embarquer **Plus Jakarta Sans** et **JetBrains Mono** dans `res/font`, puis
   remplacer `FontFamily.SansSerif` / `FontFamily.Monospace` dans `Type.kt`.
5. Écrire tous les libellés visibles en anglais.
6. Corriger les points de l'audit avant de figer les écrans (voir
   `docs/DESIGN_SYSTEM_ANALYSIS.md`).

## Prévisualiser le pack

```bash
python3 tools/design_pack_page.py
# page servie par tools/serve.py :
# https://work-1-ehlmdovzjtndpjcp.prod-runtime.all-hands.dev/eartraining-design-system/
```

Le générateur lit les tokens dans les fichiers Kotlin, vérifie les références
`EarTheme.*`, l'équilibre des accolades et les contrastes WCAG, puis écrit une
page statique en anglais. Aucun build Android n'est nécessaire pour voir le pack.
