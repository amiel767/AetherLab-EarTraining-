#!/bin/bash
# PostToolUse : enregistre l'usage des outils/MCP lourds dans un registre SUIVI par
# git. L'utilisateur demande que l'agent ne puisse plus travailler « sechement » sans
# utiliser l'outillage : une regle ecrite ne se verifie pas, un registre si.
#
# Cout : un `cat` + un test de chaine bash. Pas de jq, pas de python, et les appels
# `terminal`/`file_editor` (le gros du trafic) sortent par le `*)` en ~3 ms.
set -u
dir="${OPENHANDS_PROJECT_DIR:-$PWD}"
ledger="$dir/.openhands/tools_usage.tsv"
p=$(cat)

# Apprentissage : une commande qui sort en code non nul est deposee dans la boite
# `inbox.tsv` (tools/learn_inbox.py). Sans elle, un echec ne laisse qu'une ligne de
# transcript que personne ne relit. Filtre bon marche : la plupart des payloads
# n'ont pas d'`exit_code` (file_editor), donc un seul grep.
if printf '%s' "$p" | grep -q '"exit_code"'; then
  etool=$(printf '%s' "$p" | grep -o '"tool_name"[[:space:]]*:[[:space:]]*"[^"]*"' \
          | head -1 | sed -E 's/.*"([^"]*)"$/\1/')
  code=$(printf '%s' "$p" | grep -o '"exit_code"[[:space:]]*:[[:space:]]*-\{0,1\}[0-9]\+' \
         | head -1 | grep -o -- '-\{0,1\}[0-9]\+$')
  # -1 = soft timeout du terminal (un gradle long, pas un echec) ; 130 = C-c.
  # Les compter remplissait la boite a 50 % de faux positifs (mesure 2026-12-06 : 53/106).
  if [ "${etool:-}" = "terminal" ] && [ -n "${code:-}" ] \
     && [ "$code" != "0" ] && [ "$code" != "-1" ] && [ "$code" != "130" ]; then
    cmd=$(printf '%s' "$p" | jq -r '.tool_input.command // empty' 2>/dev/null \
          | tr '\t\n' '  ' | head -c 200)
    # Un code 1 de grep/test/diff n'est pas un echec d'agent : c'est une reponse.
    # Idem pour un pipeline filtre : le code est celui du DERNIER maillon, donc
    # `cmd | grep motif` sort en 1 quand il n'y a pas de correspondance.
    case "$cmd" in
      grep*|rg*|egrep*|fgrep*|test*|"["*|diff*|cmp*|find*|*"|| true"*|*"|| :"*|*"2>/dev/null"*|*" -q"*|*"| grep"*|*"|grep"*|*"| head"*|*"| tail"*|*"| wc"*|*"&& grep"*|*"&& rg"*|*"&& head"*|*"&& tail"*|*"&& wc"*|*"&& test"*|*"&& diff"*|*"&& ["*) ;;
      *)
        err=$(printf '%s' "$p" | jq -r '.tool_response.output // .tool_response.error // .error // empty' 2>/dev/null \
              | tr '\t\n' '  ' | tail -c 200)
        mkdir -p "$dir/.openhands/memory" 2>/dev/null
        printf '%s\t%s\t%s\t%s\n' "$(date +%Y-%m-%dT%H:%M:%S)" "$code" "$cmd" "$err" \
          >> "$dir/.openhands/memory/inbox.tsv" 2>/dev/null
        ;;
    esac
  fi
fi

# Prefiltre bon marche : le gros du trafic (terminal, file_editor) sort ici en ~3 ms.
case "$p" in
  *firecrawl*|*tavily*|*deepwiki*|*cloudflare*|*playwright*|*revyl*|*Ramus_android*|*browser_*|*memory_*|*sequential_thinking*) ;;
  *) exit 0 ;;
esac

# Le nom de l'outil, pas le contenu de la commande : un `terminal` qui MENTIONNE
# « firecrawl » etait compte comme un appel Firecrawl (mesure du 2026-11-27, 3/3 faux
# positifs). On lit donc la valeur de "tool_name".
tool=$(printf '%s' "$p" | grep -o '"tool_name"[[:space:]]*:[[:space:]]*"[^"]*"' \
       | head -1 | sed -E 's/.*"([^"]*)"$/\1/')
[ -z "$tool" ] && exit 0

case "$tool" in
  firecrawl*)             t=firecrawl ;;
  tavily*)                t=tavily ;;
  deepwiki*)              t=deepwiki ;;
  cloudflare*)            t=cloudflare ;;
  playwright*)            t=playwright ;;
  revyl*)                 t=revyl ;;
  Ramus_android*)         t=ramus_android ;;
  browser_*|browser)      t=browser ;;
  memory_*|memory)        t=memory ;;
  sequential_thinking*)   t=sequential_thinking ;;
  *) exit 0 ;;
esac


mkdir -p "$(dirname "$ledger")" 2>/dev/null || exit 0
printf '%s\t%s\n' "$(date +%Y-%m-%dT%H:%M)" "$t" >> "$ledger" 2>/dev/null
exit 0
