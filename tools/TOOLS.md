# Registre des outils (`AGENT_MASTER.md` §5.1)

Un outil n'entre ici qu'une fois **créé et testé** : la colonne « preuve » cite la
commande réellement lancée et son effet observé, pas une intention.

## Chaîne d'agents : sélection, application, mesure

| Outil | Rôle | Preuve |
|---|---|---|
| `tools/agents_restore.sh` | contrôle les skills, valide et réinstalle les plugins dans `$HOME`, signale JDK/SDK/`local.properties` absents | `skills N/N suivis ok` + `plugin … installé` |
| `tools/validate_skills.py [root]` | vérifie `SKILL.md`, le frontmatter et les champs `name` / `description` | fixture valide → 0 ; `description` absente → 1 |
| `tools/validate_plugin_agents.py [plugin]` | vérifie les frontmatters des agents et commandes, les doublons et le JSON du manifeste | fixture valide → 0 ; description manquante → 1 |
| `tools/skill_select.py` | sélection déterministe des skills/agents/commandes (`--selftest`, `--audit`) | `--selftest` → familles ok |
| `tools/skill_apply.py` | enregistre le skill retenu, imprime sa procédure, alimente le registre suivi | écrit `.cache/skills/decision.json` + une ligne de `.openhands/skills_usage.tsv` |
| `tools/skill_ledger.py` | registre d'usage suivi par git : `--record`, `--report`, `--never-relevant --text '…'`, `--stats` | `--selftest` |
| `tools/tool_usage.py` | registre d'usage des MCP : `--record`, `--summary`, `--all` | `--selftest` |
| `tools/hook_context.py` | contexte d'un message en un processus : candidats + rotation des skills dormants + mandat d'outil + usage MCP | `--selftest` |
| `tools/skill_gate.py` + `tools/git-hooks/pre-commit` | refuse un commit sans décision récente et sans ligne de registre du jour ; refuse un fichier visuel sans recherche de design fraîche | `python3 tools/skill_gate.py --commit` |
| `tools/orchestrate.py` | plan d'orchestration exécutable, étapes avec preuve, `--dispatch` pour un sous-agent | `--selftest` |
| `tools/subagent.py` | sous-agent LLM réel : `--ask` crée une conversation Cloud séparée, `--read` relit sa réponse, plafond 5 actives | `--check` / `--selftest` |
| `tools/toolchain_stress.py` | banc de charge de la chaîne d'agents : routage, hooks, gates, fuzz, résilience | `--all`, `--report` |
| `tools/scaffold_audit.py` | budget du contexte dépôt (≤ 16 000 tokens) et cohérence des documents | sort en code 1 au-delà du budget |

## Mémoire et apprentissage

| Outil | Rôle |
|---|---|
| `tools/memory_wiki.py` | `add`, `query`, `core`, `lint`, `seed`, `glossary` (génère `docs/GLOSSARY.md`) |
| `tools/learn_inbox.py` | compte, liste, vide la boîte d'échecs `.openhands/memory/inbox.tsv` |
| `tools/lessons.py` | écrit et cherche une leçon datée (`find`, `add`, `set-status`) |
| `tools/retro.py` | compte la dette : leçons, plans, échecs, triggers (`--due`) |
| `tools/learn_loop.py` | agrège inbox + conversations + lint, rend 3 actions, sort en 1 s'il reste de la dette |
| `tools/memory_eval.py` | questions réelles contre le wiki, hit@1 / hit@3 / MRR |
| `tools/memory_stress.py` | stress du rappel et des pages de mémoire |
| `tools/skill_triggers.py` | propose/écrit des triggers, avec `--bench` avant/après |
| `tools/domain_model.py` | vérifie un identifiant contre `docs/CODE_INDEX.md` |
| `tools/context_veille.py` | note chaque message pour la garde de périmètre |

## Design et preuve visuelle

| Outil | Rôle |
|---|---|
| `tools/design_lookup.py` | **chercher avant de dessiner** : kits `M…`/`S…`, refs locales, skills de design, composables |
| `tools/design_evidence.py` | ledger de preuves design par tâche et scope (`micro/component/screen/system`) ; `check` avant commit, `stress`, `mutate` |
| `tools/design_stress.py` | simulations adverses du ledger design |
| `tools/design_fetch.py` | aspire des fichiers d'un dépôt de design par l'API, avec `MANIFEST.md` (licence + sha) |
| `tools/shots_page.py` | page de captures filtrée (`--only`), reencodage WebP (vignette 520 px + pleine 1500 px) |
| `tools/shots_manifest.py` | écrit `SHOTS.txt` : md5, dimensions, OCR, carte ASCII, `diff_bbox` entre images |
| `tools/verify_shots.py` | compare deux captures et sort en 1 si rien n'a changé |
| `tools/ascii_shot.py` | carte ASCII d'une image, sans vision |
| `tools/curate_shots.py` | liste blanche des captures représentatives |
| `tools/svg2vector.py` | traduit un SVG en VectorDrawable Android |
| `tools/audio_sim.py` | audit indépendant des WAV de `ToneSynthTest` : pitch Goertzel, peak, durée, 48 mesures |

## Conversation, recherche, environnement

| Outil | Rôle |
|---|---|
| `tools/serve.py` | sert `/workspace/dl/pub` en `no-store`, avec `Range` (port 12000) |
| `tools/reasoning_show.py` | relit le CoT complet d'une conversation (`--raw`) |
| `tools/org_reasoning.py` | réaffirme le raisonnement natif côté organisation (`--ensure`) |
| `tools/think.py` | appelle la clé Cloud pour un raisonnement (`--check`) |
| `tools/conv_*.py` | lisent les conversations Cloud : messages, dernier message, dump, veille |
| `tools/research.py` | recherche multi-sources, pages sur disque, sortie bornée |
| `tools/repo_survey.py` | fiche comparable de dépôts connus |
| `tools/searx_local.sh` | instance SearXNG locale (docker) |
| `tools/where.py` | localise un symbole dans `docs/CODE_INDEX.md` ; `--build` régénère l'index |
| `tools/gen_project_context.py` | régénère `PROJECT_CONTEXT.md` depuis `app/src/main/` |
| `tools/install_sdk.sh`, `tools/gradle-mirror.gradle` | SDK Android minimal et miroir Maven (mavenCentral renvoie 429 en sandbox) |
| `tools/ai_slop_check.py`, `tools/prose_slop.py` | détectent le texte générique et les tics de prose |
| `tools/eco.py`, `tools/eco_grep.py`, `tools/eco_journal.py` | mode économique : commandes bornées, journaux compacts |

## Hooks (`.openhands/hooks.json`)

| Hook | Événement | Effet |
|---|---|---|
| `session_start.sh` | `session_start` | skills, plugins, leçons, rétro, inbox, cœur mémoire, usage, environnement |
| `skill_hint.sh` | `user_prompt_submit` | candidats de skills + rotation + mandat d'outil + rappel de mesure |
| `tool_ledger.sh` | `post_tool_use` | enregistre les MCP lourds, dépose les échecs dans `inbox.tsv` |

## Pièges connus

- `shots_manifest.py` : sans `tesseract`, il écrit `tesseract not installed` et le
  manifeste perd sa valeur de preuve. Contrôler `grep -c "tesseract not installed"`.
- Les registres d'usage sont **suivis par git** : un registre gitignoré perd son
  histoire à chaque wipe et l'audit répond toujours « 0 utilisé ».
- `hook_context.py` : le mandat d'outil est un regex ; les motifs courts doivent
  être ancrés (`ui` sans `\b` matche « build », « guide », « suite »).
- `design_lookup.py` : l'index des kits a la forme `- **M048** Nom — …` ; un motif
  qui attend `M048` en début de ligne ne trouve rien.
- `design_evidence.py` : un `inspect` est invalidé dès que le fichier change.
  Éditer d'abord, puis enregistrer les `inspect`, puis `decision`, puis `verify`.

## design_pack_page.py — rendu du Design System

`python3 tools/design_pack_page.py` lit les tokens Kotlin de
`design/ear_training_design_system/`, vérifie les références `EarTheme.*` et
l'équilibre des accolades, puis écrit une page statique dans
`/workspace/dl/pub/eartraining-design-system/`. Servir avec `tools/serve.py`.

- `--check` : audit seulement, sans écrire la page.
- La page montre les deux palettes, la typo, les espacements, le mouvement, les
  composants, la mascotte et l'audit contraste/tactile.
