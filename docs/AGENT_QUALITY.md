# Qualité de l'agent — mesures, pas impressions (2026-12-02)

Le modèle (DeepSeek V4.1 Flash) est plafonné par ce qu'on lui donne à lire. Ce
document mesure trois choses qu'on peut changer : le poids du contexte, la précision
du rappel mémoire, et la couverture de la recherche design. Chaque ligne se rejoue
par une commande.

## Tableau de bord

| Mesure | Avant | Après | Cible | Commande |
|---|---|---|---|---|
| Contexte dépôt (tokens) | **57 431** | **14 932** | ≤ 16 000 | `python3 tools/scaffold_audit.py` |
| dont AGENTS.md | 27 193 | 10 682 | — | idem |
| dont MEMORY.md | 15 581 | 3 335 | — | idem |
| Injection par message | 451 | 451 | ≤ 700 | idem |
| Mémoire, 15 questions écrites | 100 % hit@1 | 100 % | ≥ 90 % | `python3 tools/memory_eval.py --bench` |
| Mémoire, 495 requêtes générées | 88 % hit@1 / 98 % hit@3 | **91 % / 99 %** | hit@3 ≥ 90 % | `python3 tools/memory_stress.py --bench --seeds 4` |
| Recherche design, 366 entrées | **4 % hit@3** | **99 % hit@1 / 100 % hit@3** | hit@3 ≥ 90 % | `python3 tools/design_stress.py --bench` |
| Routeur de skills | 71 % hit@1 / 91 % hit@3 | inchangé | hit@3 ≥ 85 % | `python3 tools/router_stress.py --bench` |
| Selftests d'outils | 15 | **19** | 100 % | `python3 tools/toolchain_stress.py --selftest-status` |

Une passe complète (mémoire 4 graines + design 366 + routeur 720 + hooks) dépasse
**1 500 cas déterministes**, rejouables sans réseau ni LLM.

## Les quatre vraies failles trouvées

1. **Le contexte était deux fois trop lourd.** AGENTS.md (108 Ko) et MEMORY.md
   (62 Ko) étaient injectés entiers. Le rapport technique de V4.1 Flash mesure que
   les échafaudages fins gagnent (DSH Minimal 72,6 vs Claude Code 69,8). Passage en
   divulgation progressive : AGENTS.md garde les règles et les faits qui coûtent
   cher s'ils sont oubliés ; 36 sections sont dans `AGENTS/docs/reference/` ;
   MEMORY.md garde 12 règles et pointe vers `archive/MEMORY-2026-12-02.md`.
   **57 431 → 14 932 tokens de dépôt (−74 %).**

2. **Le rappel mémoire acceptait n'importe quoi.** Une page `user` de confiance
   haute marquait 3,0 sans un seul mot commun : « zzz qqq » ramenait une page.
   Corrigé par un test de recouvrement de tokens.

3. **Le score ignorait la rareté des mots.** Sans IDF, les pages dont le titre
   contient des mots courants (« ne pas », « sans ») tombaient à 55 % de hit@1 sur
   le stress. Pondération IDF ajoutée : 91 % / 99 %.

4. **La recherche design était morte.** `design_lookup.py` pointait vers
   `design/DesignKit/` qui n'existe pas (les kits sont dans `AGENTS/kits/`),
   et tokenisait la requête et l'index différemment (`KitPalettes` →
   `kitpalettes` contre `kit palettes`), donc 4 % de hit@3 sur ses propres entrées.
   Chemins corrigés, tokenizer rendu symétrique, départage par couverture du nom :
   **99 % / 100 %**.

## Politique de contexte

- Le dépôt (fichiers + hook de session) reste **sous 16 000 tokens**. Au-delà,
  `scaffold_audit` sort en code 1 et le commit doit être refusé.
- Une section d'AGENTS.md qui dépasse ~1 500 caractères et n'est pas une règle
  permanente va dans `AGENTS/docs/reference/` avec un pointeur d'une ligne.
- MEMORY.md ne reçoit qu'une ligne par règle durable ; le récit va dans le wiki
  daté ou dans l'archive.

## Quand « le modèle est mauvais »

Dans cet ordre : budget de contexte (`scaffold_audit`), fait présent dans le prompt
(`memory_stress`), entrée de kit trouvée (`design_stress`), bon skill routé
(`router_stress`), puis `finish_reason` et `content` vides (budget de sortie, pas
capacité). Détail du modèle : `.agents/skills/deepseek-flash-operating/SKILL.md`.

## Le modele tourne sans raisonnement (preuve, 2026-12-02)

`openhands/deepseek-v4.1-flash` via `llm-proxy.app.all-hands.dev`, config
`reasoning_effort=high`, `extended_thinking_budget=200000`, et pourtant :

| Conversation | Entree | Sortie | `reasoning_tokens` |
|---|---|---|---|
| 9c93aa40 (Clone 3) | 251 889 576 | 992 769 | **0** |

Niveau source : `chat_options.py` n'emet un bloc `thinking` que si
`thinking_mode == "manual"`, et `model_features.py` ne donne a DeepSeek ni manual
ni adaptive (seuls Claude en ont). **Aucun bloc thinking n'est demande** ;
`reasoning_effort` peut quand meme partir. 12 conversations confirment
`reasoning_tokens=0`. Reserve : ce champ est rapporte par le proxy, donc 0 peut
vouloir dire « non rapporte » ; le fait de code, lui, tient.

```bash
python3 tools/model_probe.py --conv <ID> --require-reasoning   # sort 1 si 0
```

**Ce que ca change pour « est-ce que tout ce qu'on a fait suffit ? »** Non. Le
travail fait corrige l'echafaudage (design 4 % -> 100 %, memoire 88 % -> 92 %,
contexte -74 %). Il ne peut pas corriger un raisonnement desactive : c'est un
reglage de modele, pas un prompt.
