#!/usr/bin/env python3
"""Ajoute des `triggers` aux skills qui n'en ont pas, et mesure le routeur.

Mesure du 2026-12-02 : 102 skills sur 132 n'ont pas de `triggers`. Or
`tools/skill_select.py` les pese x7 : un skill sans triggers est presque
invisible, donc il dort. Ce script propose des triggers derives du nom et de la
description, les ecrit, puis compare le routeur avant/apres. Si le routeur
regresse, `git checkout -- .agents/skills` annule tout.

    python3 tools/skill_triggers.py --suggest
    python3 tools/skill_triggers.py --apply --all
    python3 tools/skill_triggers.py --apply --only audio-dsp-review,anti-slop
    python3 tools/skill_triggers.py --bench
    python3 tools/skill_triggers.py --selftest
"""
from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)

ROOT = os.path.dirname(HERE)
SKILLS = os.path.join(ROOT, ".agents", "skills")

STOP = set("""
a an the this that these those when where which who whom whose what how why
use used uses using user users ask asks asked need needs want wants should must
can could would may might will shall do does did done be been being is are was were
for from with without into onto over under about after before during while
skill skills agent agents task tasks work works working thing things way ways
file files code project projects create creates creating add adds adding new
good best better great simple simply also just only more most less least very
like such other another same own each every all any some no not nor
description trigger triggers when to of in on at by as it its their your our
and or but if then than so because about above below more most also into over under
""".split())

GENERIC = set("""
android kotlin compose app application module class function method
implementation implement improve improving guide guidance reference references
documentation document docs example examples pattern patterns practice practices
""".split())


def _split_fm(text: str):
    if not text.startswith("---"):
        return None, None, None
    end = text.find("\n---", 3)
    if end < 0:
        return None, None, None
    return text[:end], text[end:], text[end:].split("\n", 1)


def frontmatter(path: str) -> dict:
    raw = open(path, encoding="utf-8", errors="ignore").read()
    head, _, _ = _split_fm(raw)
    out = {}
    if head:
        for line in head.splitlines()[1:]:
            if ":" in line and not line.startswith(" "):
                k, v = line.split(":", 1)
                out[k.strip()] = v.strip()
    return out


def _words(text: str) -> list[str]:
    # Pas le tokenizer du routeur : il reduit les pluriels et coupe « autonomous »
    # en « autonomou », ce qui produit des triggers qui ne matchent jamais.
    return re.findall(r"[a-z][a-z0-9]{2,}", text.lower())


def document_frequency(skills_dir: str = SKILLS) -> dict:
    df = {}
    if not os.path.isdir(skills_dir):
        return df
    for name in os.listdir(skills_dir):
        p = os.path.join(skills_dir, name, "SKILL.md")
        if not os.path.isfile(p):
            continue
        for w in set(_words(frontmatter(p).get("description", ""))):
            df[w] = df.get(w, 0) + 1
    return df


def propose(name: str, description: str, df: dict | None = None) -> list[str]:
    """Triggers tires du NOM d'abord.

    Mesure du 2026-12-02 : des triggers tires des descriptions ont fait tomber le
    routeur de 71 % a 57 % en hit@1, parce qu'un mot generique (« review », « design »,
    « audio ») present dans vingt descriptions rapproche vingt skills a la fois.
    Les mots du nom sont specifiques : on les garde, et on n'ajoute un mot de
    description que s'il reste moins de deux mots de nom utiles.
    """
    df = df or {}
    total = max(len(df), 1)
    limit = max(2, int(0.12 * total))

    def ok(w):
        return w not in STOP and w not in GENERIC and df.get(w, 0) <= limit

    cand = [t for t in re.split(r"[-_.]", name.lower()) if len(t) >= 3 and ok(t)]
    if len(cand) >= 2:
        return cand[:8]
    freq = {}
    for w in _words(description):
        if len(w) >= 5 and ok(w):
            freq[w] = freq.get(w, 0) + 1
    ranked = [w for w in sorted(freq, key=lambda t: (-freq[t], t)) if w not in cand]
    return (cand + ranked)[:8]


def apply(skill: str, triggers: list[str], skills_dir: str = SKILLS) -> bool:
    path = os.path.join(skills_dir, skill, "SKILL.md")
    if not os.path.isfile(path):
        return False
    raw = open(path, encoding="utf-8", errors="ignore").read()
    head, tail, _ = _split_fm(raw)
    if head is None:
        return False
    if re.search(r"^triggers:", head, re.M):
        return False
    lines = head.splitlines()
    value = ", ".join(triggers)
    for i, line in enumerate(lines):
        if line.startswith("name:"):
            lines.insert(i + 1, "triggers: " + value)
            break
    else:
        lines.insert(1, "triggers: " + value)
    open(path, "w", encoding="utf-8").write("\n".join(lines) + tail)
    return True


def missing(skills_dir: str = SKILLS) -> list[str]:
    out = []
    if not os.path.isdir(skills_dir):
        return out
    for name in sorted(os.listdir(skills_dir)):
        p = os.path.join(skills_dir, name, "SKILL.md")
        if os.path.isfile(p) and not frontmatter(p).get("triggers"):
            out.append(name)
    return out


def bench() -> int:
    r = subprocess.run([sys.executable, os.path.join(HERE, "router_stress.py"), "--bench"],
                       capture_output=True, text=True)
    print((r.stdout or r.stderr).strip()[-600:])
    return r.returncode


def selftest() -> int:
    ok = fail = 0

    def check(label, cond):
        nonlocal ok, fail
        if cond:
            ok += 1
            print("  ok    " + label)
        else:
            fail += 1
            print("  FAIL  " + label)

    tmp = tempfile.mkdtemp(prefix="triggers-selftest-")
    try:
        d = os.path.join(tmp, "demo-skill")
        os.makedirs(d)
        p = os.path.join(d, "SKILL.md")
        open(p, "w", encoding="utf-8").write(
            "---\nname: demo-skill\ndescription: Review audio DSP callbacks for realtime safety and denormals.\n---\n\n# Demo\n")
        check("skill sans triggers detecte", missing(tmp) == ["demo-skill"])
        props = propose("demo-skill", frontmatter(p)["description"], {"audio": 1, "realtime": 1})
        check("proposition non vide", len(props) >= 3 and "audio" in props)
        check("application", apply("demo-skill", props, tmp))
        check("triggers ecrits", "audio" in frontmatter(p).get("triggers", ""))
        check("idempotent", not apply("demo-skill", props, tmp))
        check("plus de skill sans triggers", missing(tmp) == [])
    finally:
        shutil.rmtree(tmp, ignore_errors=True)
    print("selftest triggers : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--suggest", action="store_true")
    ap.add_argument("--apply", action="store_true")
    ap.add_argument("--all", action="store_true")
    ap.add_argument("--only", default="")
    ap.add_argument("--bench", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if a.bench:
        return bench()
    names = missing()
    df = document_frequency()
    if a.suggest or not (a.apply or a.all):
        print("%d skill(s) sans triggers" % len(names))
        for n in names[:40]:
            p = os.path.join(SKILLS, n, "SKILL.md")
            fm = frontmatter(p)
            print("  %-42s %s" % (n, ", ".join(propose(n, fm.get("description", ""), df))))
        return 0
    targets = [x.strip() for x in a.only.split(",") if x.strip()] if a.only else names
    done = 0
    for n in targets:
        p = os.path.join(SKILLS, n, "SKILL.md")
        if not os.path.isfile(p):
            continue
        fm = frontmatter(p)
        if apply(n, propose(n, fm.get("description", ""), df)):
            done += 1
    print("triggers ajoutes : %d skill(s) ; restants : %d" % (done, len(missing())))
    return 0


if __name__ == "__main__":
    sys.exit(main())
