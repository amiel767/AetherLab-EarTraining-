#!/bin/bash
# SessionStart : le sandbox est amnesique (JDK, SDK, plugin, vendor UMD).
# Restaure ce qui manque et injecte un verdict d'une ligne dans le prompt.
set -u
dir="${OPENHANDS_PROJECT_DIR:-$PWD}"
log="$dir/.openhands/hooks.log"
mkdir -p "$(dirname "$log")" 2>/dev/null || true
t0=$(date +%s%N)
cd "$dir" 2>/dev/null || true

out=""
# Environnement de build : installe AVANT le reste pour que les outils qui
# compilent ou mesurent trouvent un JDK/SDK des le premier tour. Idempotent.
if [ ! -x /workspace/jdk/current/bin/java ] || [ ! -x /workspace/android-sdk/platforms/android-36/android.jar ] || [ ! -d /workspace/android-sdk/build-tools/36.0.0 ] || [ ! -f "$dir/debug.keystore" ]; then
  E=$(bash tools/env_restore.sh 2>&1 | tail -1)
  [ -n "$E" ] && out="$E "
fi
[ -f /workspace/.ear_env ] && . /workspace/.ear_env 2>/dev/null || true

# Outils Python de critique visuelle : numpy/Pillow manquent dans un sandbox neuf.
# Installation silencieuse et idempotente, sans bloquer le demarrage.
if ! python3 -c 'import numpy, PIL' >/dev/null 2>&1; then
  python3 -m pip install --quiet --disable-pip-version-check numpy pillow >/dev/null 2>&1 \
    || python3 -m pip install --user --quiet --disable-pip-version-check numpy pillow >/dev/null 2>&1 \
    || true
fi

if [ -f "$dir/tools/agents_restore.sh" ]; then
  out=$(bash tools/agents_restore.sh 2>&1 | tail -3 | tr '\n' ' ')
else
  out="tools/agents_restore.sh absent"
fi

# UMD hors depot : necessaires au SEUL rendu JSX. Les telecharger ici coutait
# ~3 Mo de reseau a chaque ouverture de conversation (babel.js = 2,98 Mo), pour
# un usage qui n'a lieu que si l'on rend une maquette. C'est desormais
# tools/sheets_render.py qui les recupere, au premier rendu.
V=/workspace/dl/pub/vendor
if [ -s "$V/react.js" ] && [ -s "$V/react-dom.js" ] && [ -s "$V/babel.js" ]; then
  out="$out vendor UMD ok."
else
  out="$out vendor UMD absent (auto au 1er rendu)."
fi

# Lecons : rend la boucle d'apprentissage visible au demarrage. Comptage seul
# (pas d'import Python) pour rester sous les 100 ms.
L=.openhands/memory/lessons
if [ -d "$L" ]; then
  shopt -s nullglob
  files=("$L"/[0-9]*.md)
  shopt -u nullglob
  n=${#files[@]}
  v=0
  if [ "$n" -gt 0 ]; then
    v=$(grep -h '^status: validated' "${files[@]}" 2>/dev/null | wc -l)
  fi
  out="$out lessons ${n}/${v}."
fi

# Retrospective : la boucle d'apprentissage ne se ferme que si quelqu'un la
# reclame. `--due` ne lit que des compteurs et des mtimes (aucun import lourd).
RT=$(cd "$dir" 2>/dev/null && python3 tools/retro.py --due 2>/dev/null | head -1)
[ -n "$RT" ] && out="$out $RT."

# Dette d'apprentissage : une commande qui a echoue attend une lecon. Comptage bash.
IN="$dir/.openhands/memory/inbox.tsv"
if [ -s "$IN" ]; then
  out="$out inbox $(wc -l < "$IN" 2>/dev/null) echec(s) a transformer en lecon."
fi

# Memoire commune : les consignes lues dans les conversations paralleles, en
# attente de promotion. Le wiki est partage par git ; ceci en est l'entree.
CV="$dir/.openhands/memory/inbox_conv.jsonl"
if [ -s "$CV" ]; then
  out="$out conversations $(wc -l < "$CV" 2>/dev/null) consigne(s) a trier."
fi

# Coeur de memoire : les preferences utilisateur a haute confiance, injectees UNE
# fois par session (le rappel par message est dans tools/hook_context.py). Une page
# du wiki cite toujours sa preuve et sa date.
MEM=""
if [ -f "$dir/tools/memory_wiki.py" ]; then
  MEM=$(cd "$dir" 2>/dev/null && python3 tools/memory_wiki.py core 2>/dev/null | head -6)
fi


# Plan d'orchestration en cours : etapes sans preuve (lecture d'un fichier local).
P=$(cd "$(dirname "$0")/../.." && python3 tools/orchestrate.py --pending 2>/dev/null | head -1)
[ -n "$P" ] && out="$out $P."

# Usage reel, suivi par git : skills (registre) et MCP (registre d'outils). C'est le
# chiffre qui rend visible l'inbalance signalee par l'utilisateur (quelques skills
# tournent, les autres dorment). Comptage bash : aucun import Python.
U="$dir/.openhands/skills_usage.tsv"
total=$(ls -d "$dir"/.agents/skills/*/ 2>/dev/null | wc -l)
if [ -f "$U" ]; then
  nu=$(grep -vc "^#" "$U" 2>/dev/null || :)
  dk=$(grep -v '^#' "$U" 2>/dev/null | cut -f2 | sort -u | wc -l)
  out="$out usage ${dk}/${total} skills (${nu} applications)."
else
  out="$out usage 0/${total} skills (registre vide : tools/skill_ledger.py --record)."
fi
T="$dir/.openhands/tools_usage.tsv"
if [ -f "$T" ]; then
  tm=$(grep -c "$(date +%Y-%m-%d)" "$T" 2>/dev/null || :)
  out="$out mcp ${tm} appels aujourd'hui."
else
  out="$out mcp 0 appel (tools/tool_usage.py --summary)."
fi

# Environnement de build : il est efface a chaque wipe, et un build qui echoue pour
# un JDK absent coute plus cher qu'une ligne ici.
env=""
[ -x /workspace/jdk/current/bin/java ] || env="$env jdk"
[ -d /workspace/android-sdk/platforms/android-36 ] || env="$env sdk"
[ -f "$dir/local.properties" ] || env="$env local.properties"
[ -f "$dir/debug.keystore" ] || env="$env keystore"
[ -n "$env" ] && out="$out env a installer:$env (tools/env_restore.sh)."

# Cle Cloud : le sandbox est amnesique et les secrets ne sont pas exportes dans
# le processus du hook. Resolution en cascade, sans jamais ecrire la cle dans le
# depot : env (secret plateforme OH_CLOUD_KEY) -> /workspace/.oh_key (survit aux
# redemarrages, hors git) -> ~/.oh_key. Puis export + copie dans ~/.oh_key, que
# tools/think.py et tools/org_reasoning.py lisent en dernier recours.
if [ -z "${OPENHANDS_API_KEY:-}" ] && [ -n "${OH_CLOUD_KEY:-}" ]; then
  export OPENHANDS_API_KEY="$OH_CLOUD_KEY"
fi
if [ -z "${OPENHANDS_API_KEY:-}" ] && [ -s /workspace/.oh_key ]; then
  OPENHANDS_API_KEY=$(tr -d '\r\n' < /workspace/.oh_key)
  export OPENHANDS_API_KEY
fi
if [ -z "${OPENHANDS_API_KEY:-}" ] && [ -s "$HOME/.oh_key" ]; then
  OPENHANDS_API_KEY=$(tr -d '\r\n' < "$HOME/.oh_key")
  export OPENHANDS_API_KEY
fi
if [ -n "${OPENHANDS_API_KEY:-}" ] && [ ! -s "$HOME/.oh_key" ]; then
  (umask 077; printf '%s\n' "$OPENHANDS_API_KEY" > "$HOME/.oh_key") 2>/dev/null || true
fi

# Raisonnement natif : le reglage vit cote plateforme (settings d'org), donc il
# survit aux wipes, mais une edition de profil ou un reset d'org le remet a zero.
# On le reaffirme ici : 1 GET, 1 PATCH seulement s'il a derive. Borne par timeout.
if [ -f "$dir/tools/org_reasoning.py" ]; then
  RS=$(cd "$dir" 2>/dev/null && timeout 12 python3 tools/org_reasoning.py --ensure 2>/dev/null | head -1)
  [ -n "$RS" ] && out="$out $RS."
fi

out="$out env: source /workspace/.ear_env. docs: AGENTS/AGENT_MASTER.md en premier."

ms=$(( ($(date +%s%N) - t0) / 1000000 ))
printf '%s session_start %sms\n' "$(date -Is)" "$ms" >> "$log" 2>/dev/null
ctx="Session setup (${ms}ms) : $out"
[ -n "$MEM" ] && ctx="$ctx
Coeur memoire (preferences utilisateur, verifiees, preuve dans .openhands/memory/wiki) :
$MEM"
jq -nc --arg c "$ctx" '{additionalContext:$c}' 2>/dev/null
exit 0
