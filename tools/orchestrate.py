#!/usr/bin/env python3
"""Orchestrateur executable : decomposition, routage, qualite, verification.

Le protocole de `.agents/skills/skill-orchestration/SKILL.md` etait un texte :
il decrivait 9 etapes qu'aucun outil du depot n'executait. Ce script les rend
mecaniques et verifiables :

    1 decomposer       -> dimensions de la tache      (etape 1)
    2 router           -> skill candidat par dimension (etape 2)
    3 charger          -> fichiers SKILL.md a lire     (etape 3)
    4 ordonner         -> dependances + sequence       (etape 4)
    5 composer         -> 1 coeur + specialistes       (etape 5)
    6 responsabiliser  -> sortie attendue par etape    (etape 6)
    7/8 integrer       -> plan unique sans conflit     (7, 8)
    9 verifier         -> registre : quels skills ont REELLEMENT ete appliques

Usage :
    python3 tools/orchestrate.py "corrige le drone qui clippe"
    python3 tools/orchestrate.py "..." --json
    python3 tools/orchestrate.py --confirm 2 --skill audio-artifacts-debug
    python3 tools/orchestrate.py --verify          # exit 1 si une etape reste non appliquee
    python3 tools/orchestrate.py --status
    python3 tools/orchestrate.py --selftest

Limite assumee (a ne pas masquer) : le routage est LEXICAL, comme
`skill_select.py`. Il propose des candidats ; il ne prouve pas qu'un skill est
le bon. Seul le registre prouve ce qui a ete applique.
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import os
import re
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from skill_select import load_skills, score_skill, task_tokens, tokens  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
STATE = os.path.join(ROOT, ".cache", "orchestrator")

# Dimension -> (mots declencheurs, ordre canonique, verification reelle du depot)
DIMENSIONS = {
    "research": (
        {"cherche", "recherche", "documentation", "web", "compare", "source", "veille"},
        1,
        "python3 tools/research.py \"<requete>\" --max 20 puis --show",
    ),
    "design": (
        {"design", "maquette", "ui", "ecran", "composant", "couleur", "typo", "icone",
         "layout", "visuel", "style", "kit", "animation"},
        2,
        "lire DESIGN_AGENT.md puis python3 tools/kit_page.py ; capture Roborazzi + "
        "python3 tools/shots_manifest.py <dossier>",
    ),
    "audit": (
        {"audit", "revoir", "verifie", "inspecte", "analyse", "diagnostic", "cause",
         "pourquoi", "bug", "regression", "review", "critique", "mesure",
         # symptomes observes dans ce depot : un symptome est d'abord a MESURER
         "sature", "clippe", "gresille", "souffle", "detonne", "latence", "craque",
         "silence", "muet", "plante", "lent", "lenteur", "faux", "casse", "bloque"},
        3,
        "commande de mesure nommee dans le rapport + sortie collee (pas de 'semble')",
    ),
    "implement": (
        {"ajoute", "implemente", "corrige", "fix", "cree", "refactor", "migre",
         "branche", "cable", "ecris", "modifie", "supprime", "renomme",
         "construire", "construis", "ecrire", "ajouter", "developpe", "fabrique"},
        4,
        "./gradlew :app:compileDebugKotlin (ou g++ -O2 -std=c++17 -I app/src/main/cpp "
        "pour un banc natif)",
    ),
    "build": (
        {"build", "apk", "release", "compile", "gradle", "test", "lint", "capture"},
        4,
        "./gradlew :app:compileDebugKotlin puis la tache de test nommee, sortie collee",
    ),
    "document": (
        {"documente", "doc", "journal", "readme", "explique", "note", "memoire", "agenda"},
        6,
        "aucune verification executable : relecture humaine (a declarer tel quel)",
    ),
}
CORE = "verify"          # dimension toujours ajoutee (echelle de verification)
RECORD = "record"        # dimension toujours ajoutee (boucle d'apprentissage)
# Ces deux dimensions ont un proprietaire fixe : elles ne se routent pas au lexique,
# sinon le registre ne peut jamais etre declare complet.
FIXED = {CORE: "self-critique-and-verification", RECORD: "continuous-learning"}
# Requete de routage par dimension : courte et orientee metier. Router avec TOUTE
# la liste de mots-cles fait gagner les skills qui contiennent ces mots (« critique »
# envoyait toute dimension d'audit vers self-critique-and-verification).
HINTS = {
    "research": "recherche web documentation sources comparaison",
    "design": "design ui composant maquette couleur typographie",
    "audit": "audit diagnostic cause regression revue de code mesure",
    "implement": "implemente code kotlin refactor correctif",
    "build": "build gradle test lint apk compilation",
    "document": "documentation adr journal readme memoire",
}


def norm(w: str) -> str:
    """Ramene les formes verbales FR a une racine comparable.

    Le tokenizer reduit les pluriels mais pas les infinitifs : sans ca,
    « auditer » ne rejoint jamais « audit », ni « construire » « construit ».
    """
    for suf in ("er", "ez", "ir"):
        if w.endswith(suf) and len(w) > len(suf) + 2:
            return w[: -len(suf)]
    if w.endswith("e") and len(w) > 4:
        return w[:-1]
    return w


def _kwset(words) -> set[str]:
    return {norm(w) for w in tokens(" ".join(words))}


def dimensions_of(task: str) -> list[str]:
    tt = {norm(w) for w in task_tokens(task)}
    found = []
    for name, (kw, _order, _check) in DIMENSIONS.items():
        if tt & _kwset(kw):
            found.append(name)
    if not found:
        found = ["implement"]
    found.sort(key=lambda n: DIMENSIONS[n][1])
    if CORE not in found:
        found.append(CORE)
    if RECORD not in found:
        found.append(RECORD)
    return found


def lessons_for(text: str, min_score: float = 8.0) -> list[tuple[float, dict]]:
    """Lecons dont le `applies-when` ressemble a la tache.

    C'etait le maillon mort de l'apprentissage continu : les lecons etaient ECRITES
    puis relues par personne. Ici elles reviennent dans le brief de mission.
    """
    try:
        from lessons import find as _find
        return [(sc, les) for sc, les, _h in _find(text, top=3) if sc >= min_score]
    except Exception:
        return []


def lessons_block(text: str) -> str:
    """Section de brief : ce que le passe enseigne sur une tache ressemblante."""
    got = lessons_for(text)
    if not got:
        return "(aucune lecon ne correspond a cette tache)"
    out = []
    for sc, les in got:
        sec = les.get("_sections") or {}
        corr = sec.get("correction") or sec.get("prevention") or "voir le fichier"
        out.append(f"- **{les.get('title', les.get('id'))}** "
                   f"({les.get('status', '?')}, score {sc:.0f}) : "
                   f"{' '.join(corr.split())[:220]}")
    return "\n".join(out)


def is_generic(e: dict) -> bool:
    return str(e.get("generic", "")).strip().lower() in ("true", "yes", "1")


def rank(entries: list[dict], text: str, top: int = 3) -> list[tuple[float, dict]]:
    """Classe les SPECIALISTES. Les skills `generic: true` sont une couche de
    raisonnement, jamais un candidat : mesure du 2026-11-26, `visual-functional-
    judgment` evincait `sandbox-capture-workflow` sur 4 scenarios sur 35.
    """
    tt = task_tokens(text)
    scored = []
    for e in entries:
        if is_generic(e):
            continue
        total, _hits, _ident = score_skill(e, tt)
        if total > 0:
            scored.append((total, e))
    scored.sort(key=lambda x: -x[0])
    return scored[:top]


CHECK_COMMANDS = {
    CORE: "python3 tools/skill_select.py --selftest ; python3 tools/lessons.py --selftest",
    RECORD: "python3 tools/lessons.py add ... --evidence \"<commande + sortie>\"",
}


# Agent proprietaire par dimension : le plugin n'a pas d'agent "implement" ni
# "document", et c'est honnete de le dire plutot que de fabriquer un proprietaire.
AGENT_DEFAULT = {
    "research": "visual-researcher",
    "design": "design-critic",
    "audit": "code-reviewer",
    "implement": None,
    "build": "test-engineer",
    "document": None,
    CORE: "test-engineer",
    RECORD: None,
}
SPECIALISTS = (
    ("accessibilite", "accessibility-auditor"), ("a11y", "accessibility-auditor"),
    ("securite", "security-auditor"), ("security", "security-auditor"),
    ("secret", "security-auditor"), ("fuite", "security-auditor"),
)


def agent_of(entries, task: str, dim: str):
    """Agent Manager : qui porte l'etape. Renvoie (entree, origine)."""
    agents = [e for e in entries if e["kind"] == "agent"]
    tt = tokens(task)
    for key, name in SPECIALISTS:
        if key in tt:
            e = next((a for a in agents if a["name"] == name), None)
            if e:
                return e, "specialiste"
    best = rank(agents, task, top=1)
    if best and best[0][0] >= 8:
        return best[0][1], "route"
    name = AGENT_DEFAULT.get(dim)
    if name:
        e = next((a for a in agents if a["name"] == name), None)
        if e:
            return e, "defaut"
    return None, "aucun"


def confidence_of(score: float) -> str:
    if score >= 10:
        return "fort"
    if score >= 5:
        return "moyen"
    if score > 0:
        return "faible"
    return "nul"


def build_plan(task: str, entries: list[dict]) -> dict:
    dims = dimensions_of(task)
    steps = []
    for i, dim in enumerate(dims, 1):
        if dim in (CORE, RECORD):
            chosen = next((e for e in entries if e["name"] == FIXED[dim]), None)
            cand = [(0.0, chosen)] if chosen else []
        else:
            # La tache porte le signal le plus fort ; l'indice de dimension n'est
            # qu'un repli quand la tache seule ne designe personne.
            cand = rank(entries, task, top=3) or rank(entries, HINTS.get(dim, dim), top=3)
        check = CHECK_COMMANDS.get(dim) or DIMENSIONS[dim][2]
        if dim == CORE:
            criterion = "la verification revele ce que l'agent a fait, pas ce qu'il dit"
        elif dim == RECORD:
            criterion = "chaque echec ou reussite surprenante devient une lecon"
        else:
            criterion = f"livrable de la dimension '{dim}' observable et mesure"
        chosen = cand[0][1] if cand else None
        specialists = [c[1] for c in cand[1:]]
        owner, owner_src = agent_of(entries, task, dim)
        steps.append({
            "n": i, "dimension": dim,
            "skill": chosen["name"] if chosen else None,
            "skill_kind": chosen["kind"] if chosen else None,
            "skill_file": os.path.relpath(chosen["file"], ROOT) if chosen else None,
            "owner_agent": owner["name"] if owner else None,
            "owner_file": os.path.relpath(owner["file"], ROOT) if owner else None,
            "owner_source": owner_src,
            "score": round(cand[0][0], 1) if cand else 0.0,
            "confidence": confidence_of(cand[0][0]) if cand else "nul",
            "needs_confirmation": dim not in FIXED and bool(cand) and cand[0][0] < 5,
            "complement": [f"{s['name']} ({s['kind']})" for s in specialists],
            "responsibility": criterion,
            "check": check,
            "verifiable": not check.startswith("aucune verification"),
            "dispatched": False,
            "applied": False,
            "applied_skill": None,
            "evidence": None,
        })
    unresolved = [s["n"] for s in steps if not s["skill"]]
    plan = {
        "task": task,
        "created": dt.datetime.now().isoformat(timespec="seconds"),
        "steps": steps,
        "unresolved": unresolved,
        "sha": hashlib.sha1(task.encode()).hexdigest()[:10],
    }
    return plan


def state_dir(plan: dict) -> str:
    return os.path.join(STATE, f"{plan['created'][:10]}-{plan['sha']}")


def show(plan: dict) -> None:
    print(f"tache : {plan['task'][:100]}")
    print(f"{len(plan['steps'])} etape(s) | registre : {os.path.relpath(state_dir(plan), ROOT)}")
    for s in plan["steps"]:
        sk = s["skill"] or "AUCUN SKILL"
        who = s.get("owner_agent") or "agent principal"
        flags = ""
        if not s["verifiable"]:
            flags += "  [NON VERIFIABLE]"
        if s.get("needs_confirmation"):
            flags += f"  [A CONFIRMER: confiance {s['confidence']}]"
        print(f"\n  {s['n']}. {s['dimension']:10s} -> {sk}"
              f"{'' if s['skill'] else '  [A RESOUDRE]'}{flags}")
        print(f"     porteur : {who} ({s.get('owner_source')})")
        if s["score"]:
            print(f"     score {s['score']} ({s['confidence']}) | "
                  f"complement : {', '.join(s['complement']) or '—'}")
        print(f"     attendu : {s['responsibility']}")
        print(f"     preuve  : {s['check']}")
    if plan["unresolved"]:
        print(f"\nQUALITE : etape(s) sans skill {plan['unresolved']} — plan incomplet")
    nv = [s["n"] for s in plan["steps"] if not s["verifiable"]]
    if nv:
        print(f"QUALITE : etape(s) sans preuve executable {nv} — a declarer non verifiees")


def save(plan: dict) -> str:
    d = state_dir(plan)
    os.makedirs(d, exist_ok=True)
    path = os.path.join(d, "plan.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(plan, f, ensure_ascii=False, indent=2)
    return path


def latest() -> dict | None:
    """Plan le plus RECENT par date de fichier.

    Trier par nom de dossier ne marche pas : le nom est `<date>-<sha de tache>`,
    donc deux plans du meme jour sont ordonnes par sha, pas par anciennete.
    """
    if not os.path.isdir(STATE):
        return None
    best, best_m = None, -1.0
    for name in os.listdir(STATE):
        p = os.path.join(STATE, name, "plan.json")
        if not os.path.isfile(p):
            continue
        m = os.path.getmtime(p)
        if m > best_m:
            best, best_m = p, m
    return json.load(open(best, encoding="utf-8")) if best else None


BRIEF = """# Mission — etape {n} : {dim}

**Porteur** : {who}
**Methode (skill)** : {skill}
**Fichier du skill a lire AVANT de produire** : {skill_file}
**Registre** : {reg}

## Tache d'origine
{task}

## Ce qui est attendu
{resp}

## Lecons applicables (apprentissage continu)
{lessons}

## Preuve acceptee (obligatoire)
{check}

La preuve doit etre une commande de CE depot et sa sortie cle, pas une
affirmation. `orchestrate.py --complete {n} --evidence "<commande> -> <sortie>"`
refuse une preuve vide.

## Restitution
Ecrire le resultat dans `{out}` puis completer le registre. Si l'etape echoue,
`--fail {n} --reason "<cause racine>"` : la cause devient une lecon.
"""


def dispatch(n: int) -> int:
    plan = latest()
    if not plan:
        print("aucun plan : lance d'abord tools/orchestrate.py \"<tache>\"")
        return 1
    step = next((s for s in plan["steps"] if s["n"] == n), None)
    if not step:
        print(f"etape {n} inconnue")
        return 1
    d = state_dir(plan)
    out = os.path.join(d, "out", f"{n}.md")
    brief = os.path.join(d, "briefs", f"{n}-{step.get('owner_agent') or 'main'}.md")
    os.makedirs(os.path.dirname(brief), exist_ok=True)
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(brief, "w", encoding="utf-8") as f:
        f.write(BRIEF.format(
            n=n, dim=step["dimension"],
            who=step.get("owner_agent") or "agent principal (aucun agent dedie)",
            skill=step["skill"], skill_file=step.get("skill_file"),
            reg=os.path.relpath(d, ROOT), task=plan["task"],
            resp=step["responsibility"], check=step["check"],
            lessons=lessons_block(plan["task"]),
            out=os.path.relpath(out, ROOT)))
    step["dispatched"] = True
    save(plan)
    print(f"brief : {os.path.relpath(brief, ROOT)}")
    print(f"sortie attendue : {os.path.relpath(out, ROOT)}")
    # Porteur distant reel (verifie le 2026-11-27 : conversation efb40f5e -> 'SUBAGENT OK').
    print(f"sous-agent LLM : python3 tools/subagent.py --ask \"$(cat {os.path.relpath(brief, ROOT)})\" --wait 900")
    return 0


PROOF_MARKERS = ("python3", "./gradlew", "gradlew", "g++", "bash ", "git ", "curl",
                 "npx", "->", "→", "exit=")


def is_proof(text: str | None) -> bool:
    """Une preuve est une commande et sa sortie, pas une phrase d'assurance."""
    if not text or len(text.strip()) < 12:
        return False
    return any(m in text for m in PROOF_MARKERS)


def complete(n: int, skill: str | None, evidence: str | None) -> int:
    plan = latest()
    if not plan:
        print("aucun plan : lance d'abord tools/orchestrate.py \"<tache>\"")
        return 1
    step = next((s for s in plan["steps"] if s["n"] == n), None)
    if not step:
        print(f"etape {n} inconnue")
        return 1
    if not is_proof(evidence):
        print("refus : --evidence doit contenir une commande du depot et sa sortie "
              f"(marqueurs acceptes : {', '.join(PROOF_MARKERS[:5])}…)")
        return 1
    skill = skill or step["skill"]
    cands = [step["skill"]] + [c.split(" ")[0] for c in step["complement"]]
    if skill not in cands:
        print(f"refus : '{skill}' n'est pas candidat de l'etape {n} ({', '.join(cands)})")
        return 1
    step.update(applied=True, applied_skill=skill, evidence=evidence.strip())
    save(plan)
    print(f"etape {n} appliquee : {skill}")
    print(f"  preuve : {evidence.strip()[:120]}")
    return 0


def fail(n: int, reason: str, evidence: str | None = None) -> int:
    plan = latest()
    if not plan:
        print("aucun plan : lance d'abord tools/orchestrate.py \"<tache>\"")
        return 1
    step = next((s for s in plan["steps"] if s["n"] == n), None)
    if not step:
        print(f"etape {n} inconnue")
        return 1
    if not reason or len(reason.strip()) < 8:
        print("refus : --reason obligatoire (la cause, pas 'ca a echoue')")
        return 1
    # Une lecon sans preuve est une affirmation, et le hook la COMPTE comme une lecon
    # (`lessons N/V`). La premiere lecon produite ici avait `Evidence: unknown` et
    # `Correction: a completer` : elle violait la regle du depot dans le fichier
    # cense l'enseigner.
    if not is_proof(evidence):
        print("refus : --fail exige --evidence (commande + sortie). Une lecon sans "
              "preuve est une affirmation ; le hook la compterait comme une lecon.")
        return 1
    lessons = os.path.join(ROOT, "tools", "lessons.py")
    cmd = [sys.executable, lessons, "add",
           "--title", f"Echec etape {n} ({step['dimension']}) : {reason.strip()[:80]}",
           "--scope", "method", "--status", "candidate", "--confidence", "low",
           "--source", f"tools/orchestrate.py, tache « {plan['task'][:60]} »",
           "--observation", f"Critere de l'etape {n} ({step['dimension']}, skill "
                            f"{step['skill']}) non atteint : {step['check']}",
           "--evidence", evidence.strip(),
           "--root-cause", reason.strip(),
           "--correction", "a completer par la passe qui resout l'echec",
           "--prevention", f"verifier « {step['check']} » avant de declarer l'etape faite",
           "--applies-when", plan["task"][:200]]
    r = subprocess.run(cmd, capture_output=True, text=True)
    print((r.stdout or r.stderr).strip().splitlines()[-1] if (r.stdout or r.stderr) else "")
    step["dispatched"] = True
    # `failed` est ce qui permet a la retro de compter la dette : sans ce drapeau,
    # un echec ne laissait qu'une lecon et l'etape paraissait seulement « sans preuve ».
    step["failed"] = True
    step["failure_reason"] = reason.strip()[:200]
    save(plan)
    return r.returncode


def pending() -> int:
    """Consomme par le hook de session : une ligne, aucune exception."""
    plan = latest()
    if not plan:
        return 0
    todo = [s["n"] for s in plan["steps"] if not s["applied"]]
    if todo:
        print(f"plan en cours : {len(todo)}/{len(plan['steps'])} etape(s) sans preuve "
              f"({plan['task'][:50]})")
    return 0


def verify() -> int:
    plan = latest()
    if not plan:
        print("aucun registre : lance tools/orchestrate.py \"<tache>\"")
        return 1
    missing = [s["n"] for s in plan["steps"] if not s["applied"]]
    no_proof = [s["n"] for s in plan["steps"] if s["applied"] and not s.get("evidence")]
    for s in plan["steps"]:
        mark = "applique" if s["applied"] else "NON applique"
        print(f"  {s['n']}. {s['dimension']:10s} {mark} : {s['applied_skill'] or s['skill']}")
    if missing:
        print(f"\nREGISTRE INCOMPLET : etape(s) {missing} sans skill applique")
        return 1
    if no_proof:
        print(f"\nREGISTRE SANS PREUVE : etape(s) {no_proof} sans evidence")
        return 1
    print("\nregistre complet : chaque etape a un skill nomme ET une preuve")
    return 0


SELFTEST = [
    ("corrige le drone qui clippe a la crete et fais une capture de l ecran",
     {"audit", "implement", "build"}),
    ("documente l architecture du moteur audio dans le journal",
     {"document"}),
    ("cherche la documentation des limiteurs puis critique cette interface",
     {"research", "design"}),
]


def selftest() -> int:
    entries = load_skills()
    fails = []

    for task, expect in SELFTEST:
        plan = build_plan(task, entries)
        got = {s["dimension"] for s in plan["steps"]}
        if not expect <= got:
            fails.append(f"decomposition: {task[:40]} -> manque {expect - got}")
        if CORE not in got or RECORD not in got:
            fails.append(f"decomposition: verification/record absente pour {task[:30]}")
        if plan["unresolved"]:
            fails.append(f"routage: skill manquant pour {task[:40]} -> {plan['unresolved']}")

    # routage audio : un skill audio doit etre candidat de la dimension audit
    plan = build_plan("le le son du drone clippe et clippe, corrige le moteur audio", entries)
    audit = next(s for s in plan["steps"] if s["dimension"] == "audit")
    names = [audit["skill"]] + [c.split(" ")[0] for c in audit["complement"]]
    if not any("audio" in (n or "") for n in names):
        fails.append(f"routage: aucun skill audio en tete ({names})")

    # determinisme
    a = build_plan("ajoute un bouton mute sur la piste batterie", entries)
    b = build_plan("ajoute un bouton mute sur la piste batterie", entries)
    if json.dumps([{k: v for k, v in s.items() if k != "applied"} for s in a["steps"]], sort_keys=True) != \
       json.dumps([{k: v for k, v in s.items() if k != "applied"} for s in b["steps"]], sort_keys=True):
        fails.append("determinisme: deux plans differents pour la meme tache")

    # qualite : une tache sans aucun signal doit encore produire un plan,
    # mais chaque etape sans skill doit etre listee (pas de faux 'complet')
    z = build_plan("xyzzy plugh frobnicate", entries)
    if not z["steps"]:
        fails.append("qualite: plan vide au lieu d'un repli explicite")

    # registre : non applique -> echec ; sans preuve -> echec ; avec preuve -> succes
    global STATE
    import tempfile
    tmp = tempfile.mkdtemp(prefix="orch-selftest-")
    old, STATE = STATE, tmp
    try:
        p = build_plan("corrige le drone qui clippe", entries)
        save(p)
        import io
        import contextlib
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            v0 = verify()
            c0 = complete(1, None, "ca a marche, je le jure")  # phrase, pas une preuve
            for s in p["steps"]:
                complete(s["n"], s["skill"], f"python3 tools/orchestrate.py --selftest -> etape {s['n']} ok")
            v1 = verify()
            d0 = dispatch(1)
            f0 = fail(1, "cause racine de test sans preuve")   # doit refuser
        if v0 != 1:
            fails.append("registre: un plan non applique n'a pas echoue")
        if c0 != 1:
            fails.append("preuve: une evidence vide n'a pas ete refusee")
        if f0 == 0:
            fails.append("lecon: un echec sans preuve a ete accepte")
        if v1 != 0:
            fails.append("registre: un plan applique et prouve a echoue")
        if d0 != 0:
            fails.append("dispatch: aucun brief ecrit")
        plan_now = latest()
        if not any(s.get("dispatched") for s in plan_now["steps"]):
            fails.append("dispatch: le plan ne garde pas la trace du dispatch")
        briefs = os.path.join(tmp, os.listdir(tmp)[0], "briefs")
        if not os.path.isdir(briefs) or not os.listdir(briefs):
            fails.append("dispatch: dossier briefs vide")
    finally:
        STATE = old
        import shutil
        shutil.rmtree(tmp, ignore_errors=True)

    # agent manager : chaque dimension non-implement a un porteur, et la tache
    # de securite doit atteindre security-auditor (specialiste, pas defaut)
    p = build_plan("verifie qu aucun secret n est commite dans le depot", entries)
    audit = next((s for s in p["steps"] if s["dimension"] == "audit"), None)
    if not audit or audit.get("owner_agent") != "security-auditor":
        fails.append(f"agent: secret -> {audit and audit.get('owner_agent')} (attendu security-auditor)")
    for s in build_plan("corrige le drone qui clippe", entries)["steps"]:
        if s["dimension"] in ("audit", "verify") and not s.get("owner_agent"):
            fails.append(f"agent: dimension {s['dimension']} sans porteur")

    # apprentissage continu : une lecon proche doit remonter dans le brief
    blk = lessons_block("mesure le routeur sur des taches libres")
    if "aucune lecon" in blk or "score" not in blk:
        fails.append(f"lecons->brief: {blk[:80]}")
    if "aucune lecon" not in lessons_block("xyzzy qwerty plugh"):
        fails.append("lecons->brief: un texte sans rapport a remonte une lecon")

    # benchmark : la mesure doit etre un nombre, et le seuil doit pouvoir echouer
    top1, top3 = bench_score(entries)
    if top1 < BENCH_MIN:
        fails.append(f"bench: top1 {top1:.2f} < seuil {BENCH_MIN}")

    if fails:
        for f in fails:
            print(f"ECHEC {f}")
        return 1
    print(f"selftest orchestrateur : 11/11 ok (decomposition x3, routage audio, "
          f"determinisme, qualite, registre+preuve, lecon sans preuve refusee, lecons->brief, dispatch, agent manager, "
          f"bench top1 {top1:.0%} top3 {top3:.0%})")
    return 0


# Un routeur lexical n'a pas UNE reponse juste : chaque tache declare donc les
# reponses acceptables (meme principe que tools/router_stress.py). Un nom unique
# faisait echouer le banc sur des voisins defensables — « verifie qu aucun secret
# n est commite » -> security-auditor (agent du plugin) etait compte faux.
BENCH = [
    ("le le son du drone clippe a la crete", {"audio-artifacts-debug"}),
    ("fais une capture de l ecran mixer", {"sandbox-capture-workflow"}),
    ("traduis la maquette du panneau de formation en composants",
     {"html-to-compose-fidelity", "mockup-to-android-xml"}),
    ("critique cette interface avant livraison", {"design-critique"}),
    ("le build gradle echoue sur la tache lint", {"gradle-run"}),
    ("verifie qu aucun secret n est commite",
     {"security-and-hardening", "security-auditor", "security"}),
    ("documente l architecture du moteur audio", {"documentation-and-adrs"}),
    # Une persistance a tester : le skill de test OU celui des pieges Room sont justes.
    ("ecris un test pour la persistance des setlists",
     {"test-driven-development", "data-layer-footguns"}),
]
BENCH_MIN = 0.60


def bench_score(entries) -> tuple[float, float]:
    """Top-1 / top-3 du routeur sur un jeu etiquete. Mesure le routeur, rien d'autre."""
    n = len(BENCH)
    t1 = t3 = 0
    for task, want in BENCH:
        names = [e["name"] for _s, e in rank(entries, task, top=3)]
        t1 += bool(names[:1] and names[0] in want)
        t3 += bool(set(names) & want)
    return t1 / n, t3 / n


def bench(verbose: bool = True) -> int:
    entries = load_skills()
    t1, t3 = bench_score(entries)
    if verbose:
        for task, want in BENCH:
            names = [e["name"] for _s, e in rank(entries, task, top=3)]
            hit = ("ok  " if names[:1] and names[0] in want
                   else ("top3" if set(names) & want else "MISS"))
            print(f"  {hit} {task[:48]:50s} -> {names[0] if names else '—'}")
        print(f"\nrouteur : top1 {t1:.0%} | top3 {t3:.0%} | seuil top1 {BENCH_MIN:.0%}")
    return 0 if t1 >= BENCH_MIN else 1


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__,
                                 formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("task", nargs="?", help="la tache a orchestrer")
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--dispatch", type=int, metavar="N", help="ecrit le brief de l'etape N")
    ap.add_argument("--complete", type=int, metavar="N", help="etape N faite (exige --evidence)")
    ap.add_argument("--fail", type=int, metavar="N", help="etape N echouee (exige --reason)")
    ap.add_argument("--evidence", help="commande + sortie qui prouve l'etape")
    ap.add_argument("--reason", help="cause racine de l'echec (devient une lecon)")
    ap.add_argument("--skill", help="skill applique (avec --complete)")
    ap.add_argument("--verify", action="store_true")
    ap.add_argument("--pending", action="store_true")
    ap.add_argument("--bench", action="store_true")
    ap.add_argument("--status", action="store_true")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()

    if a.selftest:
        return selftest()
    if a.bench:
        return bench()
    if a.dispatch is not None:
        return dispatch(a.dispatch)
    if a.complete is not None:
        return complete(a.complete, a.skill, a.evidence)
    if a.fail is not None:
        return fail(a.fail, a.reason or "", a.evidence)
    if a.verify:
        return verify()
    if a.pending:
        return pending()
    if a.status:
        plan = latest()
        if not plan:
            print("aucun plan enregistre")
            return 0
        done = sum(1 for s in plan["steps"] if s["applied"])
        proofs = sum(1 for s in plan["steps"] if s.get("evidence"))
        print(f"{plan['created']}  {plan['task'][:70]}")
        print(f"  {done}/{len(plan['steps'])} etape(s) appliquee(s), {proofs} prouvee(s)")
        return 0
    if not a.task:
        ap.print_help()
        return 0

    plan = build_plan(a.task, load_skills())
    path = save(plan)
    if a.json:
        print(json.dumps(plan, ensure_ascii=False, indent=2))
    else:
        show(plan)
        print(f"\nplan : {os.path.relpath(path, ROOT)}")
    return 2 if plan["unresolved"] else 0


if __name__ == "__main__":
    sys.exit(main())
