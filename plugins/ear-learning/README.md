# ear-learning

Apprentissage continu du depot. Ce plugin ne contient **aucun skill** : les skills
vivent dans `.agents/skills/` et les re-declarer creerait des noms en double. Il
apporte ce qu'un dossier de skills ne peut pas porter : un agent, des commandes et
un branchement sur les hooks.

| Element | Fichier | Role |
|---|---|---|
| Agent | `agents/memory-curator.md` | vide la boite d'echecs, ecrit lecons et pages du wiki, lint la memoire |
| Commande | `commands/learn.md` (`/learn`) | transforme ce que la session vient d'apprendre en lecon + page datee |
| Commande | `commands/memory.md` (`/memory`) | montre ce que l'agent sait de l'utilisateur et du projet, puis lint |

## La boucle

```text
commande en echec
   -> hook post_tool_use (tool_ledger.sh)        .openhands/memory/inbox.tsv
   -> /learn ou memory-curator                   .openhands/memory/lessons/
   -> fait durable (preference, decision)         .openhands/memory/wiki/
   -> rappel au bon moment                       hook_context.py (query, 380 car.)
   -> coeur au demarrage                         session_start.sh (core)
   -> dette mesuree                              tools/retro.py --due
```

## Outils

| Outil | Role |
|---|---|
| `tools/learn_inbox.py` | compte, liste et vide la boite d'echecs |
| `tools/lessons.py` | ecrit et rappelle les lecons (statuts, dedup) |
| `tools/memory_wiki.py` | wiki date : `add`, `query`, `core`, `lint`, `seed` |
| `tools/domain_model.py` | verifie un identifiant contre `docs/CODE_INDEX.md` |
| `tools/retro.py` | compte la dette et ecrit la retro |

## Installation

`bash tools/agents_restore.sh` installe tous les `plugins/*/` dans
`~/.agents/plugins/` (le home ne survit pas au reset du sandbox ; le depot est la
source de verite). Verification :

```bash
python3 tools/validate_plugin_agents.py plugins/ear-learning
```
