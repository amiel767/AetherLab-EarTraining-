#!/usr/bin/env python3
"""Validate the minimum Agent Skills front matter contract without third-party dependencies."""
import argparse
import re
import sys
from pathlib import Path


def parse_front_matter(path: Path):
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
    for required in ("name", "description"):
        if not fields.get(required, "").strip():
            return None, f"missing required front matter field: {required}"
    return fields, None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", nargs="?", default=".agents/skills")
    args = parser.parse_args()
    root = Path(args.root)
    if not root.is_dir():
        print(f"skill root not found: {root}", file=sys.stderr)
        return 2
    directories = sorted(path for path in root.iterdir() if path.is_dir())
    failures = []
    valid = 0
    for directory in directories:
        skill_file = directory / "SKILL.md"
        if not skill_file.is_file():
            failures.append(f"{directory.name}: missing SKILL.md")
            continue
        _, error = parse_front_matter(skill_file)
        if error:
            failures.append(f"{directory.name}: {error}")
        else:
            valid += 1
    print(f"skill metadata: {valid}/{len(directories)} valid")
    for failure in failures:
        print(f"INVALID {failure}", file=sys.stderr)
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
