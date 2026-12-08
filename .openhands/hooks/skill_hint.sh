#!/bin/bash
# UserPromptSubmit : injecte le contexte de travail calcule par tools/hook_context.py
# (candidats de skills, ROTATION des skills jamais utilises mais pertinents, mandat
# d'outil, usage MCP du jour). Un seul processus Python au lieu de trois.
set -u
dir="${OPENHANDS_PROJECT_DIR:-$PWD}"
log="$dir/.openhands/hooks.log"
mkdir -p "$(dirname "$log")" 2>/dev/null || true
t0=$(date +%s%N)

payload=$(cat)
msg=$(printf '%s' "$payload" | jq -r 'if (.message|type)=="string" then .message elif .message then (.message|tostring) else (.prompt // "") end' 2>/dev/null || true)
[ -z "${msg:-}" ] && exit 0

# Notation du message : c'est la veille de contexte qui alimente la garde de perimetre.
(cd "$dir" 2>/dev/null && python3 tools/context_veille.py --note "$msg" >/dev/null 2>&1 &) || true
# Un seul processus : candidats + rotation des skills dormants + mandat d'outil +
# usage MCP du jour (tools/hook_context.py). Il remplace trois processus (~180 ms).
ctx=$(cd "$dir" 2>/dev/null && python3 tools/hook_context.py --text "$msg" 2>/dev/null || true)
[ -z "${ctx:-}" ] && exit 0

# Rappel de mesure : sur un mot de maquette/rendu, un rendu se prouve par une
# capture et une mesure, pas par une impression. Regex locale, 0 ms reseau.
if printf '%s' "$msg" | grep -qiE 'maquette|mockup|pixel|rendu|fidelite|fidelity|contraste'; then
  ctx="$ctx
Mesure visuelle : capture reelle + mesure (tools/shots_manifest.py, tools/design_evidence.py). Un ecart moyen ne voit pas une pente fausse — mesurer le PROFIL."
fi

ms=$(( ($(date +%s%N) - t0) / 1000000 ))
printf '%s skill_hint %sms %s\n' "$(date -Is)" "$ms" "$(printf '%s' "$msg" | cut -c1-60)" >> "$log" 2>/dev/null
jq -nc --arg c "$ctx" '{additionalContext:$c}' 2>/dev/null
exit 0
