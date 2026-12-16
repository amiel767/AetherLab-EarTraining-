# Registre des outils créés (`AGENT_MASTER.md` §5.1)

Un outil n'entre ici qu'une fois **créé et testé** : la colonne « preuve » cite la
commande réellement lancée et son effet observé, pas une intention.

## Captures d'écran

| Outil | Rôle | Preuve |
|---|---|---|
| `tools/shots_manifest.py <dossier>` | Écrit `<dossier>/SHOTS.txt` : md5, dimensions, OCR, carte ASCII, et `diff_bbox` entre images consécutives. Rend une capture vérifiable **sans vision**. | Mutation check (2026-11-19) : en dupliquant une capture, la ligne `kml_app_02 -> kml_app_03` passe de `(47,177,1677,418)` à `None`. L'outil détecte donc bien un état identique. |
| `tools/kml_emulator.py` | Génère la galerie `/workspace/dl/pub/kml/index.html` **et** reencode les 10 WebP depuis `tools/kml_shots/` via `SHOT_MAP`. | `python3 tools/kml_emulator.py` → `webp: 10 images depuis tools/kml_shots/` ; md5 servi == disque vérifié. |
| `tools/keygrid.py <png> [--region x0,y0,x1,y1]` | Mesure la grille des touches (hauts de rangée, pas, hauteur, interstice) et liste les écarts : `TALL_BAD_HEIGHT`, `TALL_OFF_GRID`, `FUSED`, `ROW_SHIFTED`, `BOTTOM_GAP` (segments lus sur la colonne MEDIANE du groupe : un bord anti-aliasé fusionne deux touches et produit des faux positifs). Remplace le diagnostic à l'œil d'une touche décalée. | `python3 tools/keygrid.py capture.png --region 40,70,2310,545` → `x1610-1664 hauteur=160 attendu=126px (+34px)` sur l'ENTER alpha avant correctif (2026-11-20) ; grille déduite `pas=73 hauteur=53 interstice=20`. Code retour 1 si anomalie. |

## Validation des skills

| Outil | Rôle | Preuve |
|---|---|---|
| `tools/validate_skills.py [root]` | Vérifie pour chaque dossier de skill la présence de `SKILL.md`, les clôtures du frontmatter et les champs `name` / `description`. Appelé par `tools/agents_restore.sh`. | Test sur fixture temporaire : un SKILL.md valide retourne 0 ; un frontmatter sans `description` retourne 1 et nomme le dossier invalide. L'inventaire complet du dépôt reste à exécuter dans le sandbox. |

## Validation du plugin agents

| Outil | Rôle | Preuve |
|---|---|---|
| `tools/validate_plugin_agents.py [plugin]` | Vérifie les frontmatters des agents et commandes, les noms d'agents (fichier = nom), les doublons et le JSON du manifeste. Appelé par `tools/agents_restore.sh`. | Fixtures temporaires : métadonnées valides → code 0 ; description manquante → code 1 avec le fichier invalide. |

## Chaîne d'agents : sélection, application, mesure (2026-11-27)

| Outil | Rôle | Preuve (commande de ce dépôt) |
|---|---|---|
| `tools/skill_select.py` | sélection déterministe des skills/agents/commandes (`--selftest` 13 familles, `--audit`) | `--selftest` → 12 ok, 0 échec |
| `tools/skill_apply.py` | enregistre le skill retenu, imprime sa procédure, **alimente le registre suivi** | écrit `.cache/skills/decision.json` + une ligne de `.openhands/skills_usage.tsv` |
| `tools/skill_ledger.py` | registre d'usage **suivi par git** : `--record`, `--report`, `--never-relevant --text '…'`, `--stats` | `--selftest` → 5/5 (écriture, dédup, lecture, rotation, faux positif) |
| `tools/tool_usage.py` | registre d'usage des MCP : `--record`, `--summary`, `--all` | `--selftest` → 3/3 |
| `tools/hook_context.py` | contexte d'un message en **un** processus : candidats + **directives réelles des skills en tête** (extraits de procédure) + rotation des skills dormants + mandat d'outil + **contexte présent** (git, gates, journal) + usage MCP | `--selftest` (18 assertions) ; ~165 ms p50 mesuré (git status borné à 2 s) |
| `tools/skill_gate.py` + `tools/git-hooks/pre-commit` | refuse un commit sans décision récente **et sans ligne de registre du jour** ; refuse aussi un fichier visuel sans recherche de design fraîche | `python3 tools/skill_gate.py --commit` → exit 1 « la recherche de design est plus ancienne que le fichier visuel » |
| `tools/reflection_gate.py` | **gate de réflexion sur le code** (le visuel est couvert par `design_evidence`) : refuse un commit de code non visuel sans critique écrite fraîche (>=3 réponses, critère utilisateur, vérification L1-L4 ou écart assumé) | `stress` → 16/16 ; `check` → exit 1 « réflexion insuffisante sur le code » ; échappement `REFLECT_OK=1` |
| `tools/research.py` | recherche multi-sources, pages sur disque, sortie bornée | 14 pages → `index.md` 2,0 Ko |
| `tools/searx_local.sh` | instance SearXNG locale (docker) | 15-20 résultats, 200 |
| `tools/design_evidence.py` | ledger de preuves design par tache et scope (`micro/component/screen/system`) ; valide les sources, skills appliques, decisions, UX, modelage, agents et verifications | `stress` → 10 504 simulations adversariales deterministes ; `check` avant commit |
| `tools/design_lookup.py` | **chercher avant de dessiner** : kits `M…`/`S…`, refs locales, skills de design, composables | `--text 'knob glass arc'` → M048 KnobGlass, M044 KnobArc, S009 IdKnob + fichiers ; `--selftest` 4/4 |
| `tools/toolchain_stress.py` | **banc de charge** de la chaine d'agents : 720 taches deformees, hooks en sous-processus, gates attaques, 9 004 simulations design, fuzz, resilience | `--all` -> `routage 720 taches hit@1 78% hit@3 89%` ; `--report` |
| `tools/subagent.py` | **sous-agent LLM réel** : `--ask` crée une conversation Cloud séparée (son sandbox, son contexte), `--read <id>` relit sa réponse, `--check`/`--list` l'état, plafond 5 actives | `--ask 'Reponds exactement: SUBAGENT OK'` → conversation `efb40f5e…`, statut `finished`, réponse `SUBAGENT OK` ; `--selftest` 4/4 |
| `tools/mcp_catalog.txt` | inventaire des serveurs MCP disponibles et de leur usage ici | lu par `/mcp` et par le hook |

### Hooks (`.openhands/hooks.json`)

| Hook | Événement | Coût mesuré | Effet vérifié |
|---|---|---|---|
| `session_start.sh` | `session_start` | 197-208 ms | skills 131/131, plugin ×2 installés, env, usage `0/131`, `mcp N appels` |
| `skill_hint.sh` | `user_prompt_submit` | 118 ms (1 processus) | candidats + rotation + mandat d'outil + rappel de fidélité |
| `tool_ledger.sh` | `post_tool_use` | 8 ms (early-exit `terminal`/`file_editor`) | `firecrawl_*` enregistré, `terminal` ignoré |

## Pièges connus de ces outils

- `shots_manifest.py` : sans `tesseract` installé il n'échoue pas, il écrit
  `tesseract not installed` dans les 10 entrées et le fichier passe de ~29 000 à
  ~23 600 octets. **Contrôler `grep -c "tesseract not installed" SHOTS.txt` avant
  de commiter le manifeste** — un manifeste dégradé perd sa valeur de preuve.
- `kml_emulator.py` : les noms de la page (`app-control-qwerty.webp`) diffèrent de
  ceux des captures (`kml_app_01_control_qwerty.png`). Une conversion manuelle avait
  écrit `app_01_...` que la page ne lit pas, et la galerie servait des WebP d'une
  session antérieure. Passer par `SHOT_MAP`, jamais par une boucle sur les noms de
  fichiers.
- `skill_ledger.py` / `tool_usage.py` : un registre **gitignoré** perd son histoire à
  chaque wipe, et l'audit répond alors toujours « 0 utilisé, N jamais choisis ». Les
  deux registres sont donc suivis par git (`.openhands/skills_usage.tsv`,
  `.openhands/tools_usage.tsv`).
- `hook_context.py` : le mandat d'outil est un **regex** ; `ui` sans `\b` matche
  « build », « guide », « suite ». Les motifs courts doivent être ancrés.
- `design_lookup.py` : l'index des kits a la forme `- **M048** Nom — …` ; un motif
  qui attend `M048` en début de ligne ne trouve **rien** (mesuré, corrigé). Et la
  recherche de code doit découper le camelCase, sinon `IdKnob` ne matche pas `knob`.
- `design_evidence.py mutate` : test de mutation du validateur. Chaque mutation
  s'applique a une **copie** du fichier dans un dossier temporaire, donc le fichier
  du depot n'est jamais ecrit et la restauration est garantie par construction.
  Une mutation qui survit = une regle qu'aucun scenario ne couvre. Mesure du
  2026-11-27 : 14/14 detectees apres ajout des scenarios manquants (7/14 avant).
- `design_evidence.py stress` : les scenarios negatifs doivent asserter **la cause**
  (`kind` dans le message), pas seulement `not ok`. Un cas de tamper dont l'erreur
  attendue arrive par un autre chemin (`json.loads` qui leve avant la comparaison
  d'empreinte) teste zero regle.
- `toolchain_stress.py` : `report()` marque `[HISTORIQUE]` toute suite non executee
  pendant le run courant (valeurs lues dans `docs/toolchain_audit.json`). Sans ce
  marquage, `--design_gate` seul reimprime des chiffres d'un autre jour.
- `retro.py` : la retro est un **comptage**, pas un recit. Elle lit les lecons
  (`lessons.py`), les plans (`orchestrate.py`), le registre d'usage et les
  frontmatter de skills. `--due` sort en code 1 quand une retro est due et le hook
  `session_start` l'affiche. Piege mesure : `orchestrate.py --fail` ne posait aucun
  drapeau `failed` ; une etape echouee ressemblait a une etape « sans preuve ».
  Corrige : `failed` + `failure_reason` sont ecrits dans `plan.json`.
- `domain_model.py` : verifie les identifiants d'un brief contre
  `docs/CODE_INDEX.md` (~9 200 symboles uniques ; le chiffre 15 920 compte les
  occurrences par fichier). Cas fondateur : `loadSoundfontToSlot` n'existe pas,
  le vrai nom est `loadSoundFontForSlot`. `hook_context.py` l'appelle des qu'un
  message cite un identifiant en `backticks` (+20 ms mesure).
- `prose_slop.py` : signaux d'ecriture artificielle FR/EN (26 tics de
  `blader/humanizer`, reduits a 10 familles mesurables). **Ce n'est pas un
  detecteur** : `--strict` sert a retravailler un document, jamais a bloquer un
  commit. Un tiret cadratin n'est pas une preuve d'IA.
- `skill_select.py --audit` / `skill_ledger.py --report` : les deux lisaient mal la
  couverture. L'audit lisait `.openhands/skills.log` (gitignore, efface au wipe) et
  repondait « 0 utilise » ; `report()` avait `u & {names} | {dirs}`, donc le `|`
  gagnait et affichait 132/132. Mesure reelle apres correctif : 36/132.
- `memory_wiki.py` : memoire en trois etages (coeur injecte au demarrage, rappel
  par message sous budget, archive datee). Une page sans `--evidence` est refusee,
  et un fait ne se reecrit pas : il `supersedes` l'ancien, qui reste lisible.
  `docs/GLOSSARY.md` en est derive (`glossary`), donc il ne peut pas le contredire.
  `seed` pose les 15 faits fondateurs du depot, idempotent apres un wipe.
- `learn_inbox.py` + `tool_ledger.sh` : une commande qui sort en code non nul est
  deposee dans `.openhands/memory/inbox.tsv`. Piege mesure : un pipeline
  `cmd | grep motif` sort en 1 quand grep ne trouve rien, ce n'est pas un echec ;
  le hook ignore les derniers maillons grep/head/tail/wc et les codes 1 de
  grep/test/diff. Sans ce filtre, la boite se remplit de faux positifs.
- `skill_triggers.py` : **mesure du 2026-12-02** — ajouter des triggers a tous les
  skills fait BAISSER le routeur (hit@1 71 % -> 57 % avec des triggers tires des
  descriptions, 60 % tires des noms ; 89 % en hit@3 contre 91 %). Le routeur lit
  deja le nom (x6) et la description (x2) ; un trigger ajoute pese x7 et rapproche
  trop de skills a la fois. L'outil reste pour un usage **cible** (`--only`), avec
  `--bench` avant/apres. Les deux skills ajoutes (domain-modeling, handoff) portent
  des triggers parce qu'ils sont neufs et specifiques : le routeur reste a 71/91.
- `design_fetch.py` : aspire une selection de fichiers d'un depot de design par
  l'API GitHub, sans cloner. Filtre chemin + motif + extension, plafonds 400 Ko par
  fichier et 4 Mo au total, et ecrit un `MANIFEST.md` qui cite la licence et le sha
  exact — une reference sans licence ni commit n'est pas citable. Mesure : les 10
  pages HIG d'Apple (design-principles, accessibility, layout, color, liquid-glass,
  materials, buttons, dark-mode, typography) = 114 Ko, la ou le depot pese des Mo.
- `repo_survey.py` : fiche comparable de depots connus (etoiles, licence, taille,
  dossiers reels, signaux memoire/apprentissage dans le README). Mesure du
  2026-12-02 : mem0 (memory 19, personalization 5, retrieval 5), crewAI (learn 13),
  openai-agents (session 8), dspy (learn 5). Un signal de README est un indice,
  pas une architecture : letta affiche memory 2 alors que c'est son sujet.
- `conv_memory.py` : memoire commune aux conversations paralleles. Lit les messages
  utilisateur via l'API Cloud (`{"items":[…], "next_page_id":N}` ; `page_id` est un
  curseur, avancer de 1 en 1 saute des evenements), en extrait les phrases de
  consigne (je veux / toujours / jamais / il faut / on doit / decision / always /
  never / must), et les depose dans `.openhands/memory/inbox_conv.jsonl`. Rien
  n'entre dans le wiki sans `--promote N --scope …` : une phrase isolee n'est pas
  un fait.
- `learn_loop.py` : un point d'entree qui agrege inbox + conversations + lint du
  wiki et rend trois actions ordonnees ; sort en code 1 s'il reste de la dette,
  donc utilisable en cron. Il ne modifie jamais le wiki : la curation reste une
  decision.
- `.gitattributes` : `*.tsv`, `*.jsonl`, `docs/journal/*.md` et l'index du wiki en
  `merge=union`. Sans ca, deux conversations qui ecrivent le meme jour produisent
  un conflit a chaque push (vecu sur `.openhands/skills_usage.tsv`).
- `memory_eval.py` : 15 questions telles qu'un utilisateur les ecrit (fautes
  comprises) contre les pages du wiki. Mesure du 2026-12-02 : hit@1 100 %, hit@3
  100 %, MRR 1,00. C'est ce banc qui a trouve le defaut : une page `user` de
  confiance haute marquait 3,0 sans un mot commun, donc « zzz qqq » ramenait une
  page. Corrige par un test de recouvrement dans `memory_wiki.rank`.
