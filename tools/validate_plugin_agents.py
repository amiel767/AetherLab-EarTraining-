#!/usr/bin/env python3
"""Validate ear-toolkit agent and command metadata without third-party dependencies."""
import argparse
import json
import re
import sys
from pathlib import Path


def front_matter(path: Path, required):
    try:
        lines = path.read_text(encoding="utf-8").splitlines()
    except (OSError, UnicodeError) as exc:
        return None, f"cannot read: {exc}"
    if not lines or lines[0].strip() != "---":
        return None, "missing opening YAML fence"
    try:
        end = next(i for i in range(1, len(lines)) if lines[i].strip() == "---")
    except StopIteration:
        return None, "missing closing YAML fence"
    fields = {}
    for line in lines[1:end]:
        match = re.match(r"^([a-z_]+):\s*(.*)$", line)
        if match:
            key, value = match.groups()
            fields[key] = (fields.get(key, "") + " " + value).strip()
    for key in required:
        if not fields.get(key, "").strip():
            return None, f"missing required front matter field: {key}"
    return fields, None


def validate_dir(root: Path, kind: str, required):
    if not root.is_dir():
        return [], [f"{kind} directory not found: {root}"]
    files = sorted(root.glob("*.md"))
    failures, names = [], {}
    for path in files:
        fields, error = front_matter(path, required)
        if error:
            failures.append(f"{path.name}: {error}")
            continue
        name = fields.get("name", path.stem).strip()
        if kind == "agent" and name != path.stem:
            failures.append(f"{path.name}: name '{name}' does not match filename")
        if name in names:
            failures.append(f"{path.name}: duplicate name '{name}' (also {names[name]})")
        names[name] = path.name
    return files, failures


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("plugin", nargs="?", default="plugins/ear-toolkit")
    args = parser.parse_args()
    root = Path(args.plugin)
    agents, agent_errors = validate_dir(root / "agents", "agent", ("name", "description"))
    commands, command_errors = validate_dir(root / "commands", "command", ("description",))
    failures = agent_errors + command_errors
    manifest = root / ".plugin" / "plugin.json"
    try:
        data = json.loads(manifest.read_text(encoding="utf-8"))
        if not data.get("name"):
            failures.append("plugin.json: missing name")
    except (OSError, UnicodeError, json.JSONDecodeError) as exc:
        failures.append(f"plugin.json: invalid or unreadable: {exc}")
    print(f"plugin metadata: {len(agents)} agents, {len(commands)} commands")
    for failure in failures:
        print(f"INVALID {failure}", file=sys.stderr)
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
