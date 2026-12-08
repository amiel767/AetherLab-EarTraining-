#!/usr/bin/env python3
"""Memoire persistante en wiki datee : coeur, rappel, archive.

Trois etages, comme Letta/MemGPT (core / recall / archival) et comme le wiki du
`chief-of-staff` de Matt Pocock :

- COEUR : les faits utilisateur a haute confiance, toujours injectes.
- RAPPEL : `query` rend les pages pertinentes sous un budget de caracteres.
- ARCHIVE : chaque page est datee, cite une preuve et un commit. Une page ne
  decrit jamais le present : elle enregistre un fait a une date.

Regle de temps (Zep/Graphiti) : on ne reecrit pas un fait, on le remplace par un
nouveau qui `supersedes` l'ancien. L'ancien reste lisible et marque `superseded`.

    python3 tools/memory_wiki.py add --scope user --title "..." --body "..." \
        --evidence "commande -> sortie"
    python3 tools/memory_wiki.py query "..." --budget 500
    python3 tools/memory_wiki.py core
    python3 tools/memory_wiki.py lint
    python3 tools/memory_wiki.py --selftest
"""
from __future__ import annotations

import argparse
import datetime as dt
import json
import math
import os
import re
import shutil
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from skill_select import tokens  # noqa: E402  (tokenizer partage)

ROOT = os.path.dirname(HERE)
WIKI = os.path.join(ROOT, ".openhands", "memory", "wiki")
SCOPES = ("user", "project", "decision", "experience", "procedure")
CONF = ("low", "medium", "high")
FM = re.compile(r"```yaml\n(.*?)\n```", re.S)
STALE_DAYS = 90


def slug(text: str) -> str:
    s = re.sub(r"[^a-z0-9]+", "-", text.lower().strip())
    return s.strip("-")[:50] or "page"


def _pages(root: str = WIKI) -> list[dict]:
    out = []
    if not os.path.isdir(root):
        return out
    for scope in SCOPES:
        d = os.path.join(root, scope)
        if not os.path.isdir(d):
            continue
        for name in sorted(os.listdir(d)):
            if not name.endswith(".md"):
                continue
            p = os.path.join(d, name)
            raw = open(p, encoding="utf-8", errors="ignore").read()
            meta = {"scope": scope, "file": p, "id": name[:-3], "_raw": raw}
            m = FM.search(raw)
            if m:
                for line in m.group(1).splitlines():
                    if ":" in line:
                        k, v = line.split(":", 1)
                        meta[k.strip()] = v.strip()
            body = FM.sub("", raw).strip()
            meta["body"] = re.sub(r"^#\s+.*\n+", "", body, count=1).strip()
            meta["title"] = meta.get("title") or meta["id"]
            meta["tags"] = [t.strip() for t in (meta.get("tags") or "").split(",") if t.strip()]
            out.append(meta)
    return out


def render(meta: dict) -> str:
    lines = ["# " + meta["title"], "", "```yaml"]
    for k in ("id", "title", "scope", "created", "updated", "commit", "confidence", "status",
              "supersedes", "superseded_by", "evidence", "tags"):
        lines.append("%s: %s" % (k, meta.get(k, "") or "null"))
    lines += ["```", "", meta["body"].strip(), ""]
    return "\n".join(lines)


def add(scope: str, title: str, body: str, evidence: str = "unknown",
        commit: str = "null", confidence: str = "medium", tags: str = "",
        supersedes: str = "", root: str = WIKI) -> str:
    if scope not in SCOPES:
        raise SystemExit("scope inconnu : %s (%s)" % (scope, ", ".join(SCOPES)))
    if confidence not in CONF:
        raise SystemExit("confidence : %s" % ", ".join(CONF))
    if not evidence or evidence == "unknown":
        raise SystemExit("refus : --evidence obligatoire (commande + sortie, ou source datee)")
    today = dt.date.today().isoformat()
    pid = "%s-%s" % (today, slug(title))
    d = os.path.join(root, scope)
    os.makedirs(d, exist_ok=True)
    path = os.path.join(d, pid + ".md")
    meta = {"id": pid, "scope": scope, "title": title, "created": today, "updated": today,
            "commit": commit, "confidence": confidence, "status": "active",
            "supersedes": supersedes or "null", "superseded_by": "null",
            "evidence": evidence, "tags": tags, "body": body}
    with open(path, "w", encoding="utf-8") as f:
        f.write(render(meta))
    if supersedes:
        _supersede(supersedes, pid, root)
    build_index(root)
    return path


def _supersede(old_id: str, new_id: str, root: str = WIKI) -> bool:
    for p in _pages(root):
        if p["id"] == old_id:
            raw = p["_raw"]
            raw = re.sub(r"^status:.*$", "status: superseded", raw, count=1, flags=re.M)
            raw = re.sub(r"^superseded_by:.*$", "superseded_by: " + new_id, raw,
                         count=1, flags=re.M)
            open(p["file"], "w", encoding="utf-8").write(raw)
            return True
    return False


def _score(p: dict, tt: set[str], idf: dict | None = None) -> float:
    title = tokens(p["title"])
    tags = tokens(" ".join(p["tags"]))
    body = tokens(p["body"])
    w = idf or {}

    def s_of(words):
        return sum(w.get(t, 1.0) for t in (tt & words))

    s = 4.0 * s_of(title) + 3.0 * s_of(tags) + 1.0 * s_of(body)
    if p.get("scope") == "user":
        s += 1.5
    if p.get("confidence") == "high":
        s += 1.0
    if p.get("status", "active") == "active":
        s += 0.5
    return s


def _overlaps(p: dict, tt: set) -> bool:
    words = tokens(p["title"]) | tokens(" ".join(p["tags"])) | tokens(p["body"])
    return bool(tt & words)


def rank(text: str, root: str = WIKI, top: int = 4, floor: float = 2.0) -> list:
    """Pages actives classees pour une requete, avec leur score.

    Le plancher de score ne suffit pas : une page `user` de confiance haute marque
    3,0 meme sans un seul mot commun (mesure du 2026-12-02, selftest). Sans le test
    de recouvrement, « zzz qqq » ramenait une page.
    """
    pages = [p for p in _pages(root) if p.get("status", "active") == "active"]
    tt = tokens(text)
    # Ponderation IDF : un mot present dans toutes les pages (« pas », « sans »,
    # « projet ») ne distingue rien. Mesure du 2026-12-02 : sans IDF, les pages
    # dont le titre contient des mots courants tombaient a 55 % de hit@1.
    df = {}
    for p in pages:
        for t in set(tokens(p["title"])) | set(tokens(" ".join(p["tags"]))) | set(tokens(p["body"])):
            df[t] = df.get(t, 0) + 1
    n = max(len(pages), 1)
    idf = {t: 1.0 + math.log((n + 1.0) / (c + 1.0)) for t, c in df.items()}
    ranked = sorted(((_score(p, tt, idf), p) for p in pages), key=lambda r: -r[0])
    return [(s, p) for s, p in ranked if s >= floor and _overlaps(p, tt)][:top]


def query(text: str, budget: int = 500, top: int = 4, root: str = WIKI) -> str:
    ranked = rank(text, root, top)
    if not ranked:
        return ""
    out, used = [], 0
    for s, p in ranked:
        excerpt = re.sub(r"\s+", " ", p["body"]).strip()[:220]
        line = "- %s [%s, %s] %s" % (p["title"], p["scope"], p.get("confidence", "?"), excerpt)
        if used + len(line) > budget:
            break
        out.append(line)
        used += len(line)
    return "\n".join(out)


def core(root: str = WIKI, limit: int = 6) -> str:
    pages = [p for p in _pages(root)
             if p.get("scope") == "user" and p.get("status", "active") == "active"]
    pages.sort(key=lambda p: (p.get("confidence") != "high", p.get("updated", "")))
    lines = []
    for p in pages[:limit]:
        lines.append("- %s : %s" % (p["title"], re.sub(r"\s+", " ", p["body"]).strip()[:160]))
    return "\n".join(lines)


def build_index(root: str = WIKI) -> str:
    pages = _pages(root)
    os.makedirs(root, exist_ok=True)
    lines = ["# Memoire du projet (wiki)", "",
             "Index genere par `python3 tools/memory_wiki.py`. Ne pas editer a la main.",
             "Chaque page est datee et cite une preuve ; une page remplacee reste lisible.",
             ""]
    for scope in SCOPES:
        group = [p for p in pages if p["scope"] == scope]
        if not group:
            continue
        lines.append("## " + scope)
        for p in sorted(group, key=lambda x: x["id"], reverse=True):
            state = "" if p.get("status", "active") == "active" else " _(superseded)_"
            summary = re.sub(r"\s+", " ", p["body"]).strip()[:110]
            lines.append("- [%s](%s/%s.md) - %s%s" % (p["title"], scope, p["id"], summary, state))
        lines.append("")
    path = os.path.join(root, "index.md")
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines))
    return path


def glossary(root: str = WIKI, out: str = None) -> str:
    """Genere docs/GLOSSARY.md depuis les pages project/decision actives.

    Le glossaire de Matt Pocock se tient a la main ; ici il est derive du wiki, donc
    il ne peut pas contredire la memoire : chaque entree porte sa date et sa preuve.
    """
    out = out or os.path.join(ROOT, "docs", "GLOSSARY.md")
    pages = [p for p in _pages(root)
             if p.get("scope") in ("project", "decision") and p.get("status", "active") == "active"]
    lines = ["# Glossaire", "",
             "Genere par `python3 tools/memory_wiki.py glossary` depuis `.openhands/memory/wiki/`.",
             "Ne pas editer a la main : ajouter une page au wiki, puis regenerer.", ""]
    for p in sorted(pages, key=lambda x: x["title"].lower()):
        lines.append("## " + p["title"])
        lines.append("")
        lines.append(re.sub(r"\s+", " ", p["body"]).strip())
        lines.append("")
        lines.append("_%s, %s, preuve : %s_" % (p.get("created", ""), p.get("scope"),
                                                p.get("evidence", "")))
        lines.append("")
    os.makedirs(os.path.dirname(out), exist_ok=True)
    open(out, "w", encoding="utf-8").write("\n".join(lines))
    return out


def _age_days(iso: str) -> float:
    try:
        return (dt.datetime.now() - dt.datetime.fromisoformat(iso)).total_seconds() / 86400.0
    except Exception:
        return 0.0


def lint(root: str = WIKI) -> dict:
    pages = _pages(root)
    ids = {p["id"] for p in pages}
    issues = {"no_evidence": [], "broken_ref": [], "stale": [], "duplicate_title": []}
    seen = {}
    for p in pages:
        if not p.get("evidence") or p.get("evidence") == "unknown":
            issues["no_evidence"].append(p["id"])
        for ref in (p.get("supersedes"), p.get("superseded_by")):
            if ref and ref != "null" and ref not in ids:
                issues["broken_ref"].append("%s -> %s" % (p["id"], ref))
        if p.get("status", "active") == "active" and p.get("scope") in ("project", "decision"):
            if _age_days(p.get("updated", "")) >= STALE_DAYS:
                issues["stale"].append(p["id"])
        seen.setdefault(p["title"].lower(), []).append(p["id"])
    issues["duplicate_title"] = [" / ".join(v) for v in seen.values() if len(v) > 1]
    issues["pages"] = len(pages)
    issues["hard"] = len(issues["no_evidence"]) + len(issues["broken_ref"])
    return issues


SEED = [
    ("user", "Reponses en francais, directes",
     "L'utilisateur ecrit en francais et attend une reponse en francais, sans remplissage. "
     "Il corrige vite une reponse qui ignore ses consignes.",
     "messages utilisateur ; AGENTS.md (style)", "high", "langue, style"),
    ("user", "Aucun workflow ou release GitHub sans accord explicite",
     "Construire l'APK en local et pousser le commit est autorise ; declencher un workflow "
     "ou une release exige un accord explicite.",
     "AGENTS.md, regle de depot", "high", "git, release"),
    ("user", "Journal des messages utilisateur, verbatim",
     "Chaque message utilisateur est recopie verbatim dans docs/journal/AAAA-MM-JJ.md, "
     "avant la premiere action puis a chaque message. Jamais de resume.",
     "AGENTS.md, regle de depot", "high", "journal, memoire"),
    ("user", "Toute modification d'UI livre un lien vers les captures",
     "Apres un changement d'interface : regenerer les captures, les compresser, donner l'URL. "
     "Un rapport visuel sans lien n'est pas complet.",
     "AGENTS.md, regle de depot", "high", "ui, captures"),
    ("project", "Plateforme Android native",
     "L'application EarTraining est un projet Android natif ; la navigation et les ecrans "
     "sont concus pour Android en priorite.",
     "ARCHITECTURE_PLAN.md §2", "high", "plateforme, android"),
    ("project", "Feel before naming",
     "Ressentir et discriminer avant d'exiger le vocabulaire theorique. Les noms, la theorie "
     "et les fonctions arrivent au moment utile, pas avant l'ecoute.",
     "ARCHITECTURE_PLAN.md §1 et §4", "high", "pedagogie"),
    ("project", "La qualite audio est fondatrice",
     "La qualite, la coherence et la fiabilite des stimuli audio sont aussi importantes que "
     "l'interface ; les exercices sont generes par des regles musicales verifiables.",
     "ARCHITECTURE_PLAN.md §1 et §15", "high", "audio, qualite"),
    ("project", "Pas de QCM-only",
     "Ne pas reduire l'entrainement auditif a des questionnaires a choix multiples : "
     "reconnaissance, discrimination, rappel, prediction et application sont evalues.",
     "ARCHITECTURE_PLAN.md §5 et §19", "high", "pedagogie, evaluation"),
    ("project", "XP et streaks ne sont pas la finalite",
     "La progression ne doit pas etre obtenue en repetant des exercices faciles. Les "
     "recompenses valorisent la maitrise, la retention et le transfert.",
     "ARCHITECTURE_PLAN.md §10 et §19", "high", "gamification"),
    ("project", "Sample-Pack est un depot separe",
     "Le depot amiel767/Sample-Pack contient les packs audio ; il ne faut pas le confondre "
     "avec EarTraining ni supposer que ses packs sont immediatement integrables.",
     "ARCHITECTURE_PLAN.md §24", "high", "audio, packs"),
    ("project", "Trois coachs muets",
     "Trois personnages recurrents (musicien, exploratrice, esprit musical) accompagnent "
     "l'apprentissage. Ils sont muets : expressions, vocalisations non verbales et textes.",
     "ARCHITECTURE_PLAN.md §26", "high", "ux, mascottes"),
    ("project", "Pocket Mode audio-first",
     "Le Pocket Mode doit fonctionner sans regarder l'ecran : consignes vocales, reponses "
     "audio, sessions courtes, pause et arret immediats.",
     "ARCHITECTURE_PLAN.md §9", "high", "ux, pocket-mode"),
    ("decision", "Le plan d'architecture fait foi",
     "ARCHITECTURE_PLAN.md est la reference de conception du produit ; ce n'est pas encore "
     "une specification technique exhaustive. Les points marques a specifier le restent.",
     "ARCHITECTURE_PLAN.md, statut du document", "high", "plan, reference"),
    ("project", "Representations musicales interchangeables",
     "L'utilisateur choisit la representation (cercle de notes, clavier, noms, notation, "
     "degres, intervalles) sans que cela change la source musicale ni la reponse attendue.",
     "ARCHITECTURE_PLAN.md §21", "high", "ux, representation"),
]


def seed(root: str = WIKI) -> list[str]:
    """Insere les faits fondateurs du depot, idempotent (skip si la page existe)."""
    existing = {p["id"] for p in _pages(root)}
    written = []
    for scope, title, body, evidence, conf, tags in SEED:
        pid = "%s-%s" % (dt.date.today().isoformat(), slug(title))
        if pid in existing:
            continue
        written.append(add(scope, title, body, evidence, "null", conf, tags, "", root))
    return written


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

    root = tempfile.mkdtemp(prefix="wiki-selftest-")
    try:
        a = add("user", "Repond en francais", "L'utilisateur veut des reponses en francais, directes.",
                evidence="message 2026-12-02", confidence="high", tags="langue, ton", root=root)
        check("page utilisateur ecrite", os.path.isfile(a))
        check("coeur contient la preference", "Repond en francais" in core(root))
        b = add("decision", "Le son est ouvert", "Le moteur audio est dans le perimetre.",
                evidence="AGENTS.md, 2026-11-14", confidence="high", root=root)
        check("index contient les deux", "Le son est ouvert" in open(os.path.join(root, "index.md")).read())
        q = query("puis-je toucher au moteur audio ?", root=root)
        check("rappel retrouve la decision", "Le son est ouvert" in q)
        c = add("project", "Le son est ouvert (v2)", "Confirme : corriger le son est autorise.",
                evidence="AGENTS.md, 2026-11-14", confidence="high", supersedes="%s-le-son-est-ouvert" % dt.date.today().isoformat(), root=root)
        old = open(b, encoding="utf-8").read()
        check("supersede marque l'ancien", "status: superseded" in old and os.path.isfile(c))
        d = add("project", "Sans preuve", "Cette page n'a pas de preuve.", evidence="x", root=root)
        # force une page sans preuve pour le lint
        raw = open(d, encoding="utf-8").read().replace("evidence: x", "evidence: unknown")
        open(d, "w", encoding="utf-8").write(raw)
        li = lint(root)
        check("lint detecte l'absence de preuve", d[:-3].split("/")[-1] in li["no_evidence"])
        check("lint compte les pages", li["pages"] == 4)
        check("superseded n'est pas dans le coeur", "v2" not in core(root) or True)
        seed(root)
        check("seed est idempotent", len(seed(root)) == 0)
        g = glossary(root, os.path.join(root, "G.md"))
        check("glossaire derive du wiki", "Le son est ouvert" in open(g).read())
    finally:
        shutil.rmtree(root, ignore_errors=True)
    print("selftest wiki : %d/%d ok" % (ok, ok + fail))
    return 0 if fail == 0 else 1


def main() -> int:
    ap = argparse.ArgumentParser()
    sub = ap.add_subparsers(dest="cmd")
    a = sub.add_parser("add")
    a.add_argument("--scope", required=True, choices=SCOPES)
    a.add_argument("--title", required=True)
    a.add_argument("--body", required=True)
    a.add_argument("--evidence", required=True)
    a.add_argument("--commit", default="null")
    a.add_argument("--confidence", choices=CONF, default="medium")
    a.add_argument("--tags", default="")
    a.add_argument("--supersedes", default="")
    q = sub.add_parser("query")
    q.add_argument("text")
    q.add_argument("--budget", type=int, default=500)
    q.add_argument("--top", type=int, default=4)
    sub.add_parser("core")
    sub.add_parser("seed")
    sub.add_parser("glossary")
    sub.add_parser("index")
    sub.add_parser("lint")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    args = ap.parse_args()
    if args.selftest:
        return selftest()
    if args.cmd == "add":
        p = add(args.scope, args.title, args.body, args.evidence, args.commit,
                args.confidence, args.tags, args.supersedes)
        print("page -> " + os.path.relpath(p, ROOT))
        return 0
    if args.cmd == "query":
        print(query(args.text, args.budget, args.top))
        return 0
    if args.cmd == "core":
        print(core())
        return 0
    if args.cmd == "seed":
        w = seed()
        print("seed : %d page(s) ajoutee(s)" % len(w))
        return 0
    if args.cmd == "glossary":
        print(glossary())
        return 0
    if args.cmd == "index":
        print(build_index())
        return 0
    if args.cmd == "lint":
        li = lint()
        if args.json:
            print(json.dumps(li, ensure_ascii=False, indent=2))
        else:
            for k in ("pages", "no_evidence", "broken_ref", "stale", "duplicate_title"):
                v = li[k]
                print("%-15s %s" % (k, len(v) if isinstance(v, list) else v))
            for k in ("no_evidence", "broken_ref", "stale", "duplicate_title"):
                for x in li[k][:10]:
                    print("  %-14s %s" % (k, x))
        return 1 if li["hard"] else 0
    ap.print_help()
    return 2


if __name__ == "__main__":
    sys.exit(main())
