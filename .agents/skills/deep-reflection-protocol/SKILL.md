---
name: deep-reflection-protocol
description: >
  Force une reflexion reelle avant de livrer du design ou du code : remettre en question
  chaque pixel, chaque bouton, chaque etat et chaque ligne, en reliant chaque decision a
  un critere explicite de l'utilisateur. A appliquer des qu'une tache produit une UI, un
  composant, un ecran ou du code non trivial. Le gate `tools/reflection_gate.py` refuse un
  commit de code sans cette critique ecrite ; le gate design (`design_evidence.py`) couvre
  le visuel. But : empecher l'agent de "deduire et livrer" sans avoir pense.
triggers: reflechir, reflexion, critique, self-critique, remettre en question, pixel, bouton, subtilite, criteres utilisateur, deep reflection, doubt, adversaire, chaque ligne
---

# Protocole de reflexion profonde (design + code)

Un agent de base **deduit** puis livre. Ce protocole l'oblige a **penser avant**, a
questionner chaque detail et a prouver que le resultat remplit un critere reel de
l'utilisateur. Ce n'est pas de la prose : la sortie est une critique ecrite qui alimente
un gate de commit.

## Quand l'appliquer

- Toute UI : ecran, composant, bouton, etat, animation, icone, espacement.
- Tout code non trivial : logique, etat, frontiere, persistance, calcul, thread.
- Toute correction dont le "pourquoi" n'est pas deja prouve par un test.

Ne pas confondre avec le protocole d'execution design (`AGENTS/docs/DESIGN_EXECUTION_PROTOCOL.md`),
qui gere la recherche de sources, le ledger d'evidence et les specialistes. Ce protocole-ci
est la **posture de doute** qui s'y ajoute et qui, pour le code, est la seule barriere.

## Les 6 questions (design, bouton par bouton)

Pour **chaque** element visible (chaque bouton, chaque champ, chaque etat), repondre :

1. **Role** : quel est son unique job ? que se passe-t-il au clic (action, etat, feedback,
   destination) ? Si l'affordance promet une action non cablee, c'est un defaut.
2. **Critere utilisateur** : a quel besoin explicite de l'utilisateur cet element repond-il ?
   (citer le besoin, pas une generalite). Sans critere, l'element est de la decoration.
3. **Subtilitе** : rayon, ombre, luminance, contraste, alignement optique, densite, hit
   target (>= 48 dp), focus, desactive/erreur/chargement. Qu'est-ce qui est *juste* ici, et
   pourquoi pas la valeur voisine ?
4. **Coherence** : reprend-il un token / composant existant ? sinon, pourquoi en creer un ?
5. **Cas limites** : texte long, i18n/RTL, petit ecran, etat vide, erreur, repetition.
6. **Preuve** : quelle capture / mesure prouve le rendu et l'interaction ? (Roborazzi ou
   device ; `tools/shots_manifest.py` pour verifier sans vision).

## Les 6 questions (code, ligne par ligne)

1. **Job reel** : resolu le besoin de l'utilisateur ou seulement le libelle litteral ?
2. **Hypothese la moins sure** : laquelle ? comment la verifier maintenant ?
3. **Ce que j'ai ignore** : quel code/composant/contrainte existant ai-je oublie ?
4. **Cas adverses** : vide, invalide, min/max, lent, repete, interrompu, echec.
5. **Effet de bord** : un correctif local casse-t-il un comportement voisin ?
6. **Plus simple** : existe-t-il une solution equivalente et plus simple ?

Regle : une reponse doit **changer une decision ou corriger quelque chose**. Une critique
qui ne modifie rien est du bavardage, pas de la reflexion.

## Echelle de preuve (ne jamais surclasser)

- L0 raisonnement seul, L1 inspection/syntaxe, L2 build/test, L3 runtime reproductible,
  L4 rendu/device + tests. Ne pas appeler "teste" ce qui est L0/L1. Pour le visuel, une
  revue de source ne prouve jamais la correction visuelle.

## Enregistrer la reflexion (obligatoire pour le code)

```bash
python3 tools/reflection_gate.py init --task "<brief>" --scope code|design|mixed
python3 tools/reflection_gate.py record \
  --files chemin/a.kt,chemin/b.py \
  --critique "Quel job reel ?|<reponse>" \
  --critique "Cas adverses ?|<reponse>" \
  --critique "Effet de bord ?|<reponse>" \
  --criteria "<critere explicite de l'utilisateur>" \
  --per-element "bouton Play|etat actif/desactive|raison" \
  --verify "L2|<commande>|<resultat reel>"
python3 tools/reflection_gate.py check
```

- Le pre-commit (`tools/skill_gate.py`) refuse un commit de **code non visuel** sans ledger
  frais (< 4 h), couvrant les fichiers indexes par leur hash, avec >= 3 critiques (reponses
  >= 30 caracteres), au moins un critere utilisateur, et une verification L1-L4 **ou** un
  ecart assume (`--gap`). Le visuel reste gere par `design_evidence.py`.
- Echappement conscient seulement : `REFLECT_OK=1 git commit ...` (et le dire dans le commit).

## Anti-patterns (le mal a eviter)

- Livrer un ecran "joli" sans avoir verifie une seule interaction.
- Inventer une valeur (rayon, couleur, marge) "au feeling" au lieu de mesurer/lire un token.
- Declarer "corrige" sans build ni capture ; confondre "ca compile" et "ca marche".
- Copier un composant sans ouvrir son implementation reelle.
- Empiler des effets (verre, ombre, neon) parce que le kit les a, sans fonction qui le justifie.
