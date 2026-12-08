#!/usr/bin/env python3
"""Veille de contexte : notation des messages, profil de conversation, garde de domaine.

Pourquoi ce fichier existe
--------------------------
`skill_select.py` route **un message isole**. Mesure du 2026-11-26 : « analyse et
critique l'outillage » part vers `design-critique` (45.0), alors que la conversation
porte sur l'outillage depuis des heures. Le routeur n'a pas d'amnesie a corriger par
un synonyme : il lui manque un **etat**.

Ce que fait cet outil
---------------------
1. **Note chaque message** dans un profil de sujets (`product_audio`, `ui_compose`,
   `tooling`, `docs`, `build`, `security`), avec decroissance : le sujet courant
   domine, les anciens s'effacent.
2. **Garde de domaine** : un skill d'un domaine etranger au sujet courant est
   demote — sauf si le message lui-meme parle de ce domaine (une demande explicite
   bat toujours le contexte).
3. **Trace lisible** : `--status` dit quel sujet domine et pourquoi.

    python3 tools/context_veille.py --note "critique l outillage"   # note + etat
    python3 tools/context_veille.py --status                        # ou en est-on
    python3 tools/context_veille.py --guard "analyse l outillage"   # effet sur un texte
    python3 tools/context_veille.py --reset
    python3 tools/context_veille.py --selftest

Le profil vit dans `.cache/context/profile.json` (gitignore) : c'est un etat local,
jamais une source de verite a committer.
"""
from __future__ import annotations

import argparse
import json
import os
import sys
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
from skill_select import strip_accents, tokens  # noqa: E402

PROFILE = os.path.join(ROOT, ".cache", "context", "profile.json")
LEDGER = os.path.join(ROOT, ".cache", "context", "messages.jsonl")
DECAY = 0.65          # poids garde par le passe a chaque nouveau message
SEUIL = 3.0           # en dessous, aucun sujet ne domine
DEMOTE = 0.30         # facteur applique a un skill hors domaine
BOOST = 1.15          # facteur applique a un skill du domaine courant

# Un sujet = ses mots. Le francais et l'anglais, accents retires par strip_accents.
TOPICS: dict[str, tuple[str, ...]] = {
    "product_audio": (
        "accords", "son", "audio", "satur", "sature", "crete", "clic", "clique",
        "sax", "synth", "detonn", "moteur", "fader", "velocite", "mixage",
        "sample", "banque", "ep", "drumpad", "latence", "clipping", "jank",
        "reverb", "boucle", "note", "accord", "voice", "dsp", "loudness",
    ),
    "ui_compose": (
        "ecran", "ui", "interface", "compose", "maquette", "design", "bouton",
        "panneau", "layout", "capture", "visuel", "couleur", "typo", "fenetre",
        "drawer", "icone", "style", "theme", "accessibilite", "screen", "mockup",
    ),
    "tooling": (
        "skill", "skills", "outil", "outillage", "hook", "agent", "agents",
        "routeur", "routage", "orchestr", "lecon", "lecons", "gate", "journal",
        "contexte", "selection", "catalogue", "frontmatter", "declencheur",
        "tooling", "prompt", "subagent",
    ),
    "docs": ("documente", "redige", "adr", "readme", "doc", "documentation", "note"),
    "build": ("build", "gradle", "lint", "compile", "apk", "workflow", "ci"),
    "security": ("secret", "token", "securite", "fuite", "leak", "permission"),
}

# Domaine de chaque famille de skills : sert a la garde de perimetre. Un skill absent
# de cette table est considere neutre et n'est jamais demote.
DOMAIN_OF: dict[str, str] = {}
for _d in ("audio-artifacts-debug", "audio-numerics-review", "audio-dsp-review",
           "audio-performance-debug", "audio-signal-flow-explainer",
           "media-playback-footguns"):
    DOMAIN_OF[_d] = "product_audio"
for _d in ("design-critique", "ui-ux-pro-max", "ui-styling", "frontend-design",
           "design", "design-system", "html-to-compose-fidelity",
           "mockup-to-android-xml", "compose-ui", "compose-feature",
           "compose-component-design", "banner-design", "slides", "brand",
           "accessibility-engineering", "sandbox-capture-workflow",
           "svg-to-android-vector", "preview-isolated-module"):
    DOMAIN_OF[_d] = "ui_compose"
for _d in ("using-agent-skills", "using-chrisbanes-skills", "skill-orchestration",
           "self-refine", "skill-creator", "add-skill", "adaptive-agent-core",
           "context-intelligence", "intent-reasoning", "continuous-learning"):
    DOMAIN_OF[_d] = "tooling"
for _d in ("gradle-run", "configuring-r8-for-compose", "ci-cd-and-automation",
           "desktop-and-build-footguns"):
    DOMAIN_OF[_d] = "build"
for _d in ("documentation-and-adrs", "technical-writing", "plain-english-content",
           "grounded-writing", "doc-coauthoring", "comment-cleanup", "changelog"):
    DOMAIN_OF[_d] = "docs"
for _d in ("security", "security-and-hardening", "cve-remediation-factory"):
    DOMAIN_OF[_d] = "security"


def score_message(text: str) -> dict[str, float]:
    """Note un message sur chaque sujet. Un mot du sujet vaut 1, un prefixe 0.6."""
    words = set()
    for w in tokens(text):
        words.add(w)
    plain = set()
    for w in strip_accents(text.lower()).replace("-", " ").replace("_", " ").split():
        plain.add(w.strip(".,;:!?()[]\"'«»"))
    out: dict[str, float] = {}
    for topic, kws in TOPICS.items():
        s = 0.0
        for kw in kws:
            if kw in words or kw in plain:
                s += 1.0
            elif len(kw) >= 5 and any(p.startswith(kw[:5]) and len(p) > len(kw) for p in plain):
                s += 0.6
        if s:
            out[topic] = s
    return out


def load() -> dict[str, float]:
    try:
        d = json.load(open(PROFILE, encoding="utf-8"))
        return {k: float(v) for k, v in d.get("topics", {}).items()}
    except (OSError, ValueError, AttributeError):
        return {}


def save(topics: dict[str, float]) -> None:
    os.makedirs(os.path.dirname(PROFILE), exist_ok=True)
    json.dump({"updated": time.strftime("%Y-%m-%dT%H:%M:%S"),
               "topics": {k: round(v, 2) for k, v in topics.items()}},
              open(PROFILE, "w", encoding="utf-8"), ensure_ascii=False, indent=1)


def update(text: str) -> dict[str, float]:
    """Decroissance du passe + apport du message. Retourne le profil a jour."""
    cur = {k: v * DECAY for k, v in load().items()}
    for k, v in score_message(text).items():
        cur[k] = cur.get(k, 0.0) + v
    cur = {k: v for k, v in cur.items() if v >= 0.5}
    save(cur)
    try:
        os.makedirs(os.path.dirname(LEDGER), exist_ok=True)
        with open(LEDGER, "a", encoding="utf-8") as f:
            f.write(json.dumps({"ts": time.strftime("%Y-%m-%dT%H:%M"),
                                "text": text[:200],
                                "scores": {k: round(v, 1) for k, v in score_message(text).items()}},
                               ensure_ascii=False) + "\n")
    except OSError:
        pass
    return cur


def current_topic(topics: dict[str, float] | None = None) -> tuple[str | None, float]:
    topics = load() if topics is None else topics
    if not topics:
        return None, 0.0
    name, val = max(topics.items(), key=lambda kv: kv[1])
    return (name, val) if val >= SEUIL else (None, val)


def guard(ranked: list, text: str) -> list:
    """Applique la garde de perimetre a une liste [(score, name, dir, hits)].

    Regle : un skill dont le domaine differe du sujet courant est demote — SAUF si le
    message parle lui-meme de ce domaine. Une demande explicite bat le contexte.
    """
    topic, _v = current_topic()
    if topic is None:
        return ranked
    msg = score_message(text)
    out = []
    for item in ranked:
        sc, name, d, hits = item[0], item[1], item[2], item[3]
        dom = DOMAIN_OF.get(d)
        if dom and dom != topic and msg.get(dom, 0) == 0:
            sc = round(sc * DEMOTE, 2)
        elif dom and dom == topic:
            sc = round(sc * BOOST, 2)
        out.append((sc, name, d, hits))
    out.sort(key=lambda r: -r[0])
    return out


def status() -> int:
    topics = load()
    if not topics:
        print("aucun profil : la veille n'a pas encore note de message")
        return 0
    topic, val = current_topic(topics)
    print(f"sujet courant : {topic or 'indetermine'} ({val:.1f})")
    for k, v in sorted(topics.items(), key=lambda kv: -kv[1]):
        bar = "#" * min(30, int(v))
        print(f"  {k:14} {v:5.1f}  {bar}")
    return 0


def selftest() -> int:
    """Le contrat : la veille doit deplacer le routage, et le prouver."""
    import tempfile
    global PROFILE, LEDGER
    fails: list[str] = []
    tmp = tempfile.mkdtemp(prefix="veille-")
    old = (PROFILE, LEDGER)
    PROFILE = os.path.join(tmp, "profile.json")
    LEDGER = os.path.join(tmp, "messages.jsonl")
    try:
        # 1. notation : un message d'outillage doit scorer tooling, pas ui_compose
        s = score_message("analyse et critique l outillage et les hooks")
        if s.get("tooling", 0) <= s.get("ui_compose", 0):
            fails.append(f"notation: outillage -> {s}")
        # 2. profil : trois messages d'outillage doivent installer le sujet
        for m in ("corrige le routeur de skills", "le hook ecrit des lecons",
                  "analyse l outillage et ses failles"):
            update(m)
        topic, val = current_topic()
        if topic != "tooling":
            fails.append(f"profil: sujet {topic} au lieu de tooling ({val:.1f})")
        # 3. garde : design-critique doit tomber sur une tache d'outillage...
        ranked = [(45.0, "design-critique", "design-critique", ["critique"]),
                  (16.0, "using-agent-skills", "using-agent-skills", ["skill"])]
        got = [r[1] for r in guard(ranked, "analyse et critique l outillage")]
        if got[0] != "using-agent-skills":
            fails.append(f"garde: ordre {got} (attendu using-agent-skills en tete)")
        # 4. ...mais rester en tete si le message parle d'interface
        got = [r[1] for r in guard(ranked, "critique cette interface avant livraison")]
        if got[0] != "design-critique":
            fails.append(f"garde: une demande UI explicite a ete demotee -> {got}")
        # 5. la decroissance doit rendre la main : beaucoup de messages audio ensuite
        for _ in range(6):
            update("le le son du drone clippe a la crete, le sax claque")
        topic, _ = current_topic()
        if topic != "product_audio":
            fails.append(f"decroissance: sujet {topic} apres 6 messages audio")
    finally:
        PROFILE, LEDGER = old
        import shutil
        shutil.rmtree(tmp, ignore_errors=True)

    if fails:
        for f in fails:
            print(f"ECHEC {f}")
        return 1
    print("selftest veille : 5/5 ok (notation, profil, garde x2, decroissance)")
    return 0


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__,
                                 formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--note", metavar="MSG", help="note un message et met a jour le profil")
    ap.add_argument("--status", action="store_true")
    ap.add_argument("--guard", metavar="TEXT", help="montre l'effet de la garde sur un texte")
    ap.add_argument("--reset", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()

    if a.selftest:
        return selftest()
    if a.reset:
        for p in (PROFILE, LEDGER):
            if os.path.exists(p):
                os.remove(p)
        print("profil efface")
        return 0
    if a.note:
        update(a.note)
        topic, val = current_topic()
        print(f"note : sujet {topic or 'indetermine'} ({val:.1f})")
        return 0
    if a.guard:
        from skill_select import load_skills
        from orchestrate import rank
        entries = load_skills()
        base = [(sc, e["name"], e["dir"], []) for sc, e in rank(entries, a.guard, top=5)]
        print("sans veille :", " | ".join(f"{n} {sc:.0f}" for sc, n, _d, _h in base))
        topic, val = current_topic()
        print(f"sujet courant : {topic or 'indetermine'} ({val:.1f})")
        print("avec veille :", " | ".join(f"{n} {sc:.0f}" for sc, n, _d, _h in guard(base, a.guard)))
        return 0
    return status()


if __name__ == "__main__":
    sys.exit(main())
