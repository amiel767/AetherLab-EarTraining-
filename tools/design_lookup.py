#!/usr/bin/env python3
"""Chercher AVANT de dessiner : sources de design locales, kits et skills.

Regle utilisateur (2026-11-27) : « ne jamais laisser l'agent faire ce qu'il veut avec
la base de la creation avec ses propres connaissances ». Un agent qui dessine de
memoire invente des valeurs ; ici il doit d'abord trouver une entree de kit, une
reference locale ou un skill de design, et le prouver.

Ce que l'outil interroge (tout est local, ~1,2 Mo, donc instantane) :
  1. `AGENTS/kits/DesignKit/INDEX.md`            — 228 entrees M001..M228 compilees
  2. `AGENTS/kits/StudioKit/INDEX.md`            — 138 entrees S001..S138
  3. `AGENTS/kits/ref/**`, `AGENTS/kits/research/**`  — references et jeux de donnees
  4. `.agents/skills/*/SKILL.md`            — skills de design (nom + description + triggers)
  5. le code du kit (`app/src/main/java/com/eartraining/**`)    — composables reellement disponibles

Chaque appel ecrit `.cache/design/lookup.json` : c'est la preuve que la recherche a
eu lieu, et le hook `pre-commit` l'exige pour un fichier visuel (voir skill_gate.py).

    python3 tools/design_lookup.py --text 'knob verre arc conique'
    python3 tools/design_lookup.py --text 'glass card' --web
    python3 tools/design_lookup.py --selftest
"""
import argparse
import json
import os
import re
import subprocess
import sys
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STAMP = os.path.join(ROOT, ".cache", "design", "lookup.json")

DESIGN_SKILLS = (
    "kit-exploitation-and-modeling", "structural-reuse-intelligence", "creative-intelligence",
    "visual-functional-judgment", "design-critique", "design-system", "anti-slop",
    "ui-ux-pro-max", "frontend-design", "compose-visuals-footguns", "compose-component-design",
    "html-to-compose-fidelity", "mockup-to-android-xml", "svg-to-android-vector",
)

INDEXES = (
    ("M", os.path.join(ROOT, "AGENTS", "kits", "DesignKit", "INDEX.md")),
    ("S", os.path.join(ROOT, "AGENTS", "kits", "StudioKit", "INDEX.md")),
)

REF_DIRS = (os.path.join(ROOT, "AGENTS", "kits", "ref"),
            os.path.join(ROOT, "AGENTS", "kits", "research"))


# Vocabulaire FR <-> EN : les index des kits sont en francais, les noms de composants
# en anglais. Sans ce pont, 10 requetes sur 59 ne rendaient RIEN (mesure du 2026-11-27) :
# « infobulle », « elevation », « degrade », « etiquette », « sequenceur », « limiteur »…
SYN = {
    "infobulle": ("tooltip", "popover", "hint"),
    "tooltip": ("infobulle", "popover", "hint"),
    "echelle": ("scale", "typography", "type", "sizes"),
    "typographique": ("typography", "type", "font", "scale"),
    "typographie": ("typography", "type", "font"),
    "elevation": ("shadow", "elevation", "depth", "relief"),
    "ombre": ("shadow", "elevation", "depth"),
    "degrade": ("gradient", "fade"),
    "gradient": ("degrade", "fade"),
    "neomorphisme": ("neumorphic", "neu", "soft", "relief"),
    "neumorphisme": ("neumorphic", "neu", "soft", "relief"),
    "separateur": ("divider", "separator", "rule"),
    "etiquette": ("chip", "badge", "label", "tag"),
    "badge": ("etiquette", "chip", "label"),
    "infobulle": ("tooltip", "popover"),
    "arpegiateur": ("arp", "arpeggiator", "arpège"),
    "arpeggiateur": ("arp", "arpeggiator"),
    "sequenceur": ("sequencer", "step", "sequence"),
    "limiteur": ("limiter", "ceiling", "brickwall"),
    "compresseur": ("compressor", "comp", "ratio"),
    "filtre": ("filter", "cutoff", "resonance"),
    "enveloppe": ("envelope", "adsr", "attack", "decay"),
    "metronome": ("metronome", "tempo", "click"),
    "analyseur": ("analyser", "analyzer", "spectrum", "fft"),
    "compteur": ("meter", "vu", "ppm", "peak"),
    "potard": ("knob", "dial", "rotary"),
    "curseur": ("slider", "fader", "track"),
    "interrupteur": ("switch", "toggle"),
    "case": ("checkbox", "toggle", "switch"),
    "onglets": ("tabs", "tab", "segmented"),
    "fenetre": ("window", "dialog", "panel", "frame"),
    "liste": ("list", "row", "item"),
    "menu": ("menu", "dropdown", "popover"),
    "roue": ("wheel", "picker", "drum"),
    "puce": ("chip", "badge", "pill"),
    "barre": ("bar", "rail", "strip"),
    "grille": ("grid", "columns", "layout"),
    "fond": ("background", "surface", "backdrop"),
    "verre": ("glass", "frosted", "blur"),
    "lueur": ("glow", "halo", "bloom"),
    "grain": ("noise", "texture", "grain"),
    "bord": ("border", "stroke", "edge"),
    "coins": ("corner", "radius", "round"),
}


def _fold(s):
    import unicodedata
    return "".join(c for c in unicodedata.normalize("NFD", s)
                   if unicodedata.category(c) != "Mn")


def _tokens(text):
    # CamelCase d'abord : « KitPalettes » doit donner « kit » + « palettes » des
    # deux cotes. Sans ca, la requete donnait « kitpalettes » et la ligne
    # « kit palettes » -> score 0 (mesure 2026-12-02 : 4 % de hit@3).
    toks = {t for t in re.findall(r"[a-z0-9]{3,}", _fold(_split_camel(text).lower()))}
    for w in list(toks):
        toks.update(SYN.get(w, ()))
    return toks


def _score(line, toks):
    words = set(re.findall(r"[a-z0-9]{3,}", _fold(_split_camel(line).lower())))
    return len(words & toks)


def _split_camel(s):
    return re.sub(r"(?<=[a-z0-9])(?=[A-Z])", " ", s)


def search_indexes(toks, limit=6):
    out = []
    cover = {}
    for prefix, path in INDEXES:
        if not os.path.exists(path):
            continue
        for line in open(path, encoding="utf-8", errors="ignore"):
            m = re.match(r"\s*[-*]?\s*\*\*([MS]\d{3})\*\*", line)
            if not m:
                continue
            sc = _score(line, toks)
            if not sc:
                continue
            ident = m.group(1)
            # Departage : l'entree dont le NOM est couvert par la requete passe
            # avant une entree qui matche par sa description (S009 IdKnob contre
            # M044 KnobArc, meme score).
            name = re.split(r"[—–|:\-]", line[m.end():])[0]
            nt = set(re.findall(r"[a-z0-9]{3,}", _fold(_split_camel(name).lower())))
            cover[ident] = len(nt & toks) / max(len(nt), 1)
            out.append((sc, ident, line.strip()[:150], os.path.relpath(path, ROOT)))
    out.sort(key=lambda r: (-r[0], -cover.get(r[1], 0.0)))
    return out[:limit]


def search_refs(toks, limit=5):
    hits = []
    for base in REF_DIRS:
        if not os.path.isdir(base):
            continue
        for dirpath, _dirs, files in os.walk(base):
            for f in files:
                rel = os.path.relpath(os.path.join(dirpath, f), ROOT)
                sc = _score(rel, toks)
                if sc:
                    hits.append((sc, rel))
    hits.sort(key=lambda r: -r[0])
    return hits[:limit]


def search_skills(toks, limit=6):
    hits = []
    for name in DESIGN_SKILLS:
        path = os.path.join(ROOT, ".agents", "skills", name, "SKILL.md")
        if not os.path.exists(path):
            continue
        head = "".join(open(path, encoding="utf-8", errors="ignore").readlines()[:8])
        sc = _score(head, toks) + (3 if _score(name.replace("-", " "), toks) else 0)
        if sc:
            hits.append((sc, name, os.path.relpath(path, ROOT)))
    hits.sort(key=lambda r: -r[0])
    return hits[:limit]


def search_kit_code(toks, limit=5):
    base = os.path.join(ROOT, "app", "src", "main", "java", "com", "eartraining")
    hits = []
    if not os.path.isdir(base):
        return hits
    for dirpath, _dirs, files in os.walk(base):
        for f in files:
            if not f.endswith(".kt"):
                continue
            path = os.path.join(dirpath, f)
            try:
                src = open(path, encoding="utf-8", errors="ignore").read()
            except OSError:
                continue
            for m in re.finditer(r"^fun\s+(?:[A-Z]\w*\.)?([A-Z]\w+)\s*\(", src, re.M):
                sc = _score(m.group(1), toks)
                if sc:
                    hits.append((sc, m.group(1), os.path.relpath(path, ROOT)))
    hits.sort(key=lambda r: -r[0])
    return hits[:limit]


def search_web(toks, limit=5):
    """GitHub seulement : licence et taille sont verifiables avant de cloner."""
    token = os.environ.get("GITHUB_TOKEN")
    if not token:
        return [("token GitHub absent", "GITHUB_TOKEN non defini", "")]
    q = "+".join(sorted(toks)[:4])
    url = ("https://api.github.com/search/repositories?q=%s&sort=stars&per_page=%d" % (q, limit))
    try:
        raw = subprocess.run(["curl", "-s", "-H", "Authorization: Bearer " + token, url],
                             capture_output=True, text=True, timeout=15).stdout
        data = json.loads(raw)
    except Exception as exc:
        return [("erreur", str(exc), "")]
    out = []
    for it in data.get("items", [])[:limit]:
        lic = (it.get("license") or {}).get("spdx_id") or "licence inconnue"
        mb = int(it.get("size", 0) / 1024)
        out.append((it["full_name"], "%s · %s Mo · ★%s" % (lic, mb, it.get("stargazers_count")),
                    it.get("html_url", "")))
    return out


def stamp(query, counts):
    os.makedirs(os.path.dirname(STAMP), exist_ok=True)
    json.dump({"ts": time.time(), "query": query, "hits": counts}, open(STAMP, "w", encoding="utf-8"))


def render(text, web=False):
    toks = _tokens(text)
    idx = search_indexes(toks)
    refs = search_refs(toks)
    skills = search_skills(toks)
    kit = search_kit_code(toks)
    counts = {"index": len(idx), "refs": len(refs), "skills": len(skills), "kit": len(kit)}
    out = ["Sources de design pour : %s" % text]
    if idx:
        out.append("Kit (entrees catalogue) :\n" + "\n".join(
            "  %s  %s  (%s)" % (i, line, path) for _sc, i, line, path in idx))
    if kit:
        out.append("Kit (composables du code) :\n" + "\n".join(
            "  %s  %s" % (sym, path) for _sc, sym, path in kit))
    if refs:
        out.append("References locales :\n" + "\n".join("  %s" % p for _sc, p in refs))
    if skills:
        out.append("Skills de design :\n" + "\n".join(
            "  %-32s %s" % (n, p) for _sc, n, p in skills))
    if web:
        out.append("Repos GitHub (licence et taille a verifier avant de cloner) :\n" + "\n".join(
            "  %-40s %s %s" % r for r in search_web(toks)))
    if not (idx or kit or refs or skills):
        out.append("Aucune source locale. Elargis les mots, ou `--web` pour chercher un depot ; "
                   "ne dessine pas de memoire pour autant.")
    out.append("Tracer : ce lookup est enregistre dans .cache/design/lookup.json "
               "(exige par le hook pre-commit sur un fichier visuel).")
    stamp(text, counts)
    # Un lookup effectif est consigne dans la tache design active.
    try:
        import design_evidence as DE
        if (os.path.isfile(DE.DEFAULT_PATH)
                and os.path.abspath(STAMP) == os.path.abspath(DE.DEFAULT_PATH)):
            DE.add_event("lookup", {"query": text, "result": json.dumps(counts, sort_keys=True)},
                         root=ROOT)
    except Exception as exc:  # ne masque pas le resultat de recherche; le gate echouera ferme
        print("preuve lookup design non enregistree: %s" % exc, file=sys.stderr)
    return "\n".join(out)


def selftest():
    global STAMP
    keep = STAMP
    STAMP = os.path.join("/tmp", "design_lookup_selftest.json")
    try:
        a = render("knob verre arc conique")
        assert "DesignKit" in a or "Kit" in a, a[:300]
        assert os.path.exists(STAMP), "stamp non ecrit"
        b = render("zzzqqq introuvable")
        assert "Aucune source locale" in b, b[:200]
        c = render("glass card")
        assert "Skills de design" in c or "Kit" in c, c[:200]
        print("selftest 4/4 ok (kit, references, skills, repli sans source)")
        return 0
    finally:
        STAMP = keep


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--text", default="")
    ap.add_argument("--web", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if not a.text.strip():
        print("--text requis", file=sys.stderr)
        return 2
    print(render(a.text, a.web))
    return 0


if __name__ == "__main__":
    sys.exit(main())
