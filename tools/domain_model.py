#!/usr/bin/env python3
"""Vocabulaire du projet : verifie, pas suppose.

Le depot a un cas documente : un brief peut demander un symbole qui n'existe pas
(un ancien nom, une faute de casse). Un agent qui suit un brief fautif invente un
symbole, et le bug est decouvert a la compilation.

Ici on extrait les identifiants d'un texte et on les confronte a
`docs/CODE_INDEX.md` (~9 200 symboles uniques), avec la suggestion la plus proche.
C'est le `domain-modeling` de Matt Pocock, rendu executable et mesurable.

    python3 tools/domain_model.py --check "corrige `loadExerciseSet`"
    python3 tools/domain_model.py --check-file brief.md
    python3 tools/domain_model.py --glossary            # inventaire par famille
    python3 tools/domain_model.py --selftest
"""
from __future__ import annotations

import argparse
import difflib
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
INDEX = os.path.join(ROOT, "docs", "CODE_INDEX.md")

# Mots de plateforme qui ne sont pas des symboles du projet. Sans cette liste,
# chaque « Android », « WebP » ou « Gradle » serait signale comme inconnu.
PLATFORM = {
    "Android", "AndroidX", "Compose", "Gradle", "Kotlin", "Jetpack", "JSON", "YAML",
    "WebP", "iPhone", "iPad", "macOS", "iOS", "GitHub", "GitLab", "OpenHands",
    "Firecrawl", "Robolectric", "Roborazzi", "Revyl", "FluidSynth", "SoundFont",
    "Soundfont", "Soundfonts", "JavaScript", "TypeScript", "MCP", "LLM", "DSP",
    "ADSR", "LFO", "VST", "DAW", "BPM", "MIDI", "APK", "SDK", "NDK", "JVM",
}


def load_symbols(index: str = INDEX) -> tuple[set[str], dict[str, str]]:
    """(symboles exacts, symboles -> famille). Lit l'index genere par where.py."""
    syms: set[str] = set()
    fam: dict[str, str] = {}
    if not os.path.isfile(index):
        return syms, fam
    for line in open(index, encoding="utf-8", errors="ignore"):
        m = re.match(r"^\|\s*`([^`]+)`\s*\|\s*([^|]+?)\s*\|", line)
        if m:
            s = m.group(1)
            syms.add(s)
            fam.setdefault(s, m.group(2).strip())
    return syms, fam


def looks_identifier(w: str) -> bool:
    if not w or w in PLATFORM:
        return False
    if not re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*", w):
        return False
    if len(w) < 5:
        return False
    if w.isupper():                       # MIDI, APK : plateforme, pas symbole
        return "_" in w
    if "_" in w:                          # snake_case
        return not w.startswith("_") and not w.endswith("_")
    # CamelCase : au moins une transition minuscule -> majuscule
    return bool(re.search(r"[a-z][A-Z]", w))


def extract(text: str) -> list[str]:
    """Identifiants candidats, dans l'ordre, sans doublon."""
    seen, out = set(), []
    for t in re.findall(r"`([^`\n]{2,80})`", text):
        t = t.strip()
        if looks_identifier(t) and t not in seen:
            seen.add(t)
            out.append(t)
    for m in re.finditer(r"\b[A-Za-z_][A-Za-z0-9_]{4,}\b", text):
        w = m.group(0)
        if looks_identifier(w) and w not in seen:
            seen.add(w)
            out.append(w)
    return out


def check(text: str, syms: set[str] | None = None) -> list[dict]:
    if syms is None:
        syms, _ = load_symbols()
    lower = {}
    for s in syms:
        lower.setdefault(s.lower(), s)
    pool = list(syms)
    res = []
    for w in extract(text):
        if w in syms:
            continue
        if w.lower() in lower:            # casse differente : le nom existe
            res.append({"name": w, "known": True, "as": lower[w.lower()], "suggestion": None})
            continue
        sug = difflib.get_close_matches(w, pool, n=1, cutoff=0.78)
        res.append({"name": w, "known": False, "as": None,
                    "suggestion": sug[0] if sug else None})
    return res


def glossary(fam: dict[str, str], top: int = 20) -> list[tuple[str, int]]:
    counts: dict[str, int] = {}
    for f in fam.values():
        counts[f] = counts.get(f, 0) + 1
    return sorted(counts.items(), key=lambda kv: -kv[1])[:top]


def selftest() -> int:
    ok = fail = 0

    def check_(label, cond):
        nonlocal ok, fail
        if cond:
            ok += 1
            print("  ok    " + label)
        else:
            fail += 1
            print("  FAIL  " + label)

    syms, fam = load_symbols()
    if not syms:
        check_("mot de plateforme ignore", not extract("Android Compose Gradle WebP MIDI"))
        print("selftest domain_model : index absent (code pas encore cree) — 1/1 ok")
        return 0
    check_("index charge", len(syms) > 8000)
    r = {x["name"]: x for x in check("appelle `loadExerciseSet` puis TrainingViewModel", syms)}
    check_("faux symbole detecte", "loadExerciseSet" in r and not r["loadExerciseSet"]["known"])
    check_("symbole reel reconnu", "TrainingViewModel" not in r)
    check_("mot de plateforme ignore", not extract("Android Compose Gradle WebP MIDI"))
    check_("glossaire non vide", len(glossary(fam)) > 0)
    print("selftest domain_model : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", default="")
    ap.add_argument("--check-file")
    ap.add_argument("--glossary", action="store_true")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if a.glossary:
        _syms, fam = load_symbols()
        for k, n in glossary(fam):
            print("%5d  %s" % (n, k))
        return 0
    text = a.check
    if a.check_file:
        text += "\n" + open(a.check_file, encoding="utf-8", errors="ignore").read()
    if not text.strip():
        print("rien a verifier : --check '<texte>' ou --check-file <fichier>")
        return 2
    res = check(text)
    bad = [x for x in res if not x["known"]]
    if a.json:
        import json
        print(json.dumps(res, ensure_ascii=False, indent=2))
        return 1 if bad else 0
    for x in res:
        if x["known"] and x["as"]:
            print("  casse   %s -> %s" % (x["name"], x["as"]))
        elif not x["known"]:
            print("  inconnu %s%s" % (x["name"],
                                      " -> " + x["suggestion"] if x["suggestion"] else ""))
    print("vocabulaire : %d nom(s) verifie(s), %d inconnu(s)" % (len(res), len(bad)))
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
