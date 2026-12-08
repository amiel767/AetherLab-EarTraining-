---
description: Delegate a self-contained task to a real LLM sub-agent (separate Cloud conversation) and read its answer back
disable-model-invocation: true
---

# /delegate — sous-agent LLM réel

Ce dépôt n'a **aucune** clé LLM locale (`LLM_API_KEY`, `OPENAI_API_KEY`,
`ANTHROPIC_API_KEY` absentes ; `openhands`/`litellm`/`openai` non installés). Le seul
porteur réel disponible est **la plateforme** : `OPENHANDS_API_KEY` crée une
conversation Cloud qui a **son** sandbox, **son** modèle et **son** contexte. C'est un
vrai sous-agent, pas un brief.

## Vérifié le 2026-11-27

```bash
OPENHANDS_API_KEY=$OPENHANDS_API_KEY python3 tools/subagent.py --ask 'Reponds exactement: SUBAGENT OK'
# -> conversation efb40f5ef4824187803333fcf1e3bf72, statut finished, reponse « SUBAGENT OK »
```

## Procédure

1. **Contrôler la capacité et le plafond** — `python3 tools/subagent.py --check`
   (compte, conversations actives ; plafond `MAX_RUNNING = 5`).
2. **Écrire une tâche autosuffisante.** La conversation déléguée n'a aucun contexte :
   dépôt, branche, chemins, contraintes, sortie attendue. Un brief de
   `tools/orchestrate.py --dispatch N` est déjà dans ce format.
3. **Lancer** — `python3 tools/subagent.py --ask "<brief>" --repo amiel767/AetherLab-EarTraining- --wait 900`.
   Pour un brief déjà écrit :
   `python3 tools/subagent.py --ask "$(cat .cache/orchestrate/<plan>/briefs/1-designer.md)"`.
4. **Relire** — `python3 tools/subagent.py --read <id>` rend le statut, le lien Canvas et
   le dernier message de l'assistant. `--list` montre les conversations récentes.
5. **Restituer** — reprendre la réponse dans le rapport, avec l'id de conversation.

## Règles

- **Jamais implicite.** Une conversation = un sandbox facturé. On ne délègue que sur
  demande explicite, ou pour une tâche d'audit réellement indépendante.
- **La clé doit être nommée dans la commande** : la plateforme n'injecte un secret que
  si son nom apparaît dans le texte de la commande. Sans cela, `--check` sort
  proprement « OPENHANDS_API_KEY absent » au lieu d'un 401 opaque.
- **Ne pas déléguer ce qui dépend du contexte courant** (un correctif qui vient d'être
  discuté ici). Un sous-agent n'a pas cette conversation.
- Ce que le sous-agent produit est une **proposition** : la vérification (compilation,
  captures, tests) reste celle de la conversation principale.
