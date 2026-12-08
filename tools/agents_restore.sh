#!/usr/bin/env bash
# Contrôle rapide des actifs agents (skills + plugin) et restauration du plugin
# si le sandbox a effacé $HOME. Aucune compilation.
cd "$(dirname "$0")/.." || exit 1

# Le nombre attendu n'est pas ecrit en dur : c'est ce que git suit.
# Un compte fige (102, puis 113) cassait le demarrage a chaque skill ajoute.
tracked_hint=
# Plugins : plusieurs plugins desormais (ear-toolkit = agents/commands,
# ear-ops = instrumentation). Avant, le script ne connaissait qu'un nom et ne
# copiait QUE si la destination manquait : une modification d'agent restait donc
# invisible au runtime (9 agents installes alors que le depot en avait 11).
DEST="$HOME/.agents/plugins"
mkdir -p "$DEST" 2>/dev/null || true
for P in plugins/*/; do
  P=${P%/}
  name=$(basename "$P")
  [ -f "$P/.plugin/plugin.json" ] || continue
  python3 tools/validate_plugin_agents.py "$P" || exit 1
  a=$(find "$P/agents" -name '*.md' 2>/dev/null | wc -l)
  c=$(find "$P/commands" -name '*.md' 2>/dev/null | wc -l)
  v=$(python3 -c "import json;print(json.load(open('$P/.plugin/plugin.json'))['version'])" 2>/dev/null || echo '?')
  printf 'plugin    %-14s %s agents, %s commands (v%s)\n' "$name" "$a" "$c" "$v"
  rm -rf "$DEST/$name" 2>/dev/null
  cp -r "$P" "$DEST/" 2>/dev/null && printf 'installé  %s/%s\n' "$DEST" "$name"
done

tracked=$(git ls-files '.agents/skills/*/SKILL.md' 2>/dev/null | wc -l)
n=$(find .agents/skills -mindepth 2 -maxdepth 2 -name SKILL.md 2>/dev/null | wc -l)
if [ "$n" -ge "$tracked" ] && [ "$tracked" -gt 0 ]; then s="ok"; else s="MANQUANTS"; fi
printf 'skills    %s/%s suivis  %s\n' "$n" "$tracked" "$s"
[ "$s" = "ok" ] || { echo "des skills suivis par git manquent dans l'arbre" >&2; exit 1; }
python3 tools/validate_skills.py .agents/skills || exit 1

# garde de commit : reinstalle a chaque session (le .git n'est pas versionne)
if [ -f tools/git-hooks/pre-commit ]; then
  cp tools/git-hooks/pre-commit .git/hooks/pre-commit 2>/dev/null && chmod +x .git/hooks/pre-commit
  printf 'hook      pre-commit installe (skill_gate)\n'
fi

missing=""
{ [ -x "${JAVA_HOME:-/nonexistent}/bin/java" ] || [ -x /usr/lib/jvm/java-21-openjdk-amd64/bin/java ]; } || missing="$missing jdk"
[ -d "${ANDROID_HOME:-/workspace/android-sdk}" ] || missing="$missing sdk"
[ -f local.properties ] || missing="$missing local.properties"
if [ -z "$missing" ]; then echo "env       ok"; else echo "env       à réinstaller:$missing (voir AGENTS.md)"; fi
