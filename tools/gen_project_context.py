#!/usr/bin/env python3
"""
Generate PROJECT_CONTEXT.md : the source tree of the project, inlined, so an agent
dropped into this repo is immediately in context.

Scope: every hand-written source file under app/src/main (Kotlin, Java, C/C++),
excluding build output, generated code and vendored third-party trees. The file is
regenerated on demand, never committed by default (add it to .gitignore if large).

Regenerate with:  python3 tools/gen_project_context.py
"""
import os
import re

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "app/src/main")
OUT = os.path.join(ROOT, "PROJECT_CONTEXT.md")

EXCLUDE_DIRS = {".git", "build", ".gradle", ".idea", ".cxx", "generated", "third_party", "vendored"}
EXCLUDE_FILES = {"local.properties"}
EXTS = (".kt", ".java", ".kts", ".c", ".cc", ".cpp", ".h", ".hpp", ".xml")

DECL_RE = re.compile(
    r'^(?:@\w+(?:\([^)]*\))?\s*)*'
    r'(?:public\s+|internal\s+|private\s+)?'
    r'(?:abstract\s+|open\s+|sealed\s+|data\s+|enum\s+|value\s+|annotation\s+)*'
    r'(class|object|interface|fun|val|var|typealias)\s+([A-Za-z_][A-Za-z0-9_]*)', re.M)


def walk():
    out = []
    if not os.path.isdir(SRC):
        return out
    for r, dirs, files in os.walk(SRC):
        dirs[:] = [d for d in dirs if d not in EXCLUDE_DIRS]
        for f in sorted(files):
            if f in EXCLUDE_FILES or not f.endswith(EXTS):
                continue
            out.append(os.path.join(r, f))
    return sorted(out)


def decls(text):
    names = []
    for m in DECL_RE.finditer(text):
        if re.search(r'\bprivate\b', m.group(0)):
            continue
        kind, name = m.group(1), m.group(2)
        if kind in ("val", "var") and name.islower():
            continue
        if name not in names:
            names.append(name)
    return names


def main():
    files = walk()
    lines = [
        "# PROJECT_CONTEXT.md — EarTraining",
        "",
        "Source complete des fichiers actifs sous `app/src/main/` (genere par",
        "`tools/gen_project_context.py`). Ne pas editer a la main.",
        "",
        "Reference produit : `ARCHITECTURE_PLAN.md`.",
        "",
        "## Arborescence",
        "",
        "```",
    ]
    for f in files:
        lines.append(os.path.relpath(f, ROOT))
    lines += ["```", "", "## Fichiers", ""]
    total = 0
    for f in files:
        rel = os.path.relpath(f, ROOT)
        try:
            text = open(f, encoding="utf-8", errors="ignore").read()
        except OSError:
            continue
        total += text.count("\n") + 1
        names = decls(text) if f.endswith((".kt", ".java", ".kts")) else []
        lines.append("### `%s`" % rel)
        if names:
            lines.append("")
            lines.append("Symboles : " + ", ".join("`%s`" % n for n in names[:40]))
        lines.append("")
        lines.append("```" + ("kotlin" if f.endswith(".kt") else ""))
        lines.append(text.rstrip())
        lines.append("```")
        lines.append("")
    lines.insert(8, "Total : %d fichiers, %d lignes." % (len(files), total))
    with open(OUT, "w", encoding="utf-8") as fh:
        fh.write("\n".join(lines))
    print("PROJECT_CONTEXT.md : %d fichiers, %d lignes" % (len(files), total))


if __name__ == "__main__":
    main()
