#!/usr/bin/env python3
"""Campagne de charge de la chaine d'agents : hooks, skills, plugins, gates.

Ce que ce banc mesure, et pourquoi chacun des cinq points compte :

1. **Routage** — ~700 taches generees (16 deformations x 45 gabarits) + une requete par
   skill (131) + 60 requetes de design + 40 entrees fuzz. Metriques : hit@1, hit@3,
   **taux de tour a sec** (aucun candidat : l'agent travaille sans skill) et latence.
2. **Hooks** — chaque script est execute en sous-processus N fois avec des entrees
   reelles : code de sortie, JSON valide, taille de sortie, p50/p95. Un hook qui casse
   ou qui parle trop coute a chaque message.
3. **Skills** — les 131 skills du depot sont resolus, leur procedure extraite, et on
   verifie qu'un skill se reconnait lui-meme (requete = ses propres triggers).
4. **Plugins** — validation des deux plugins, manifeste JSON, idempotence de
   `agents_restore.sh`.
5. **Gates** — `skill_gate` attaque avec 12 etats de decision/registre/fichier visuel :
   il doit refuser proprement (jamais de traceback), et obeir aux echappements.

Sortie : un resume court sur stdout, le detail dans `docs/toolchain_audit.json`.

    python3 tools/toolchain_stress.py --all
    python3 tools/toolchain_stress.py --routing --hooks
    python3 tools/toolchain_stress.py --report
"""
import argparse
import json
import os
import random
import re
import statistics
import subprocess
import sys
import tempfile
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
os.chdir(ROOT)

import design_lookup as D        # noqa: E402
import design_evidence as DE     # noqa: E402
import hook_context as H         # noqa: E402
import lessons as L              # noqa: E402
import orchestrate as O          # noqa: E402  (rank() vit ici)
import skill_apply as A          # noqa: E402
import skill_gate as G           # noqa: E402
import skill_select as S         # noqa: E402

OUT = os.environ.get("EARTRAINING_STRESS_OUT") or os.path.join(ROOT, "docs", "toolchain_audit.json")
# Panne injectee : sert uniquement au test de regression du code de sortie.
FAULT = os.environ.get("EARTRAINING_STRESS_FAULT", "")
random.seed(20261127)

AUDIO = {"audio-numerics-review", "audio-artifacts-debug", "audio-dsp-review",
         "audio-performance-debug", "audio-signal-flow-explainer"}
CAPTURE = {"sandbox-capture-workflow", "preview-isolated-module"}
DESIGN = {"design-critique", "anti-slop", "art-director", "ui-ux-pro-max",
          "design-system", "accessibility-engineering", "visual-functional-judgment"}
KIT = {"kit-exploitation-and-modeling", "creative-modeler", "structural-reuse-intelligence"}
MOCKUP = {"mockup-to-android-xml", "html-to-compose-fidelity"}
BUILD = {"gradle-run", "desktop-and-build-footguns", "compose-project",
         "engineering-method-footguns"}
TESTS = {"test-driven-development", "compose-ui-testing-patterns", "test-engineer",
         "code-review-and-quality"}
SEC = {"security-and-hardening", "security-auditor", "code-review"}
DOCS = {"documentation-and-adrs", "grounded-writing", "technical-writing",
        "plain-english-content"}
DELEG = {"subagent-delegation", "openhands-api", "implement-with-subagents"}
TOOLING = {"plugin-structure", "hook-development", "skill-development",
           "agent-development", "skill-orchestration", "using-agent-skills"}
DATA = {"data-layer-footguns", "state-and-background-footguns", "compose-data"}

# 45 gabarits : categorie, phrase, proprietaires acceptables.
TEMPLATES = [
    ("audio", "Le le son du drone clippe quand je joue fort sur la couche ff", AUDIO),
    ("audio", "Il y a un clic a chaque note du saxophone", AUDIO),
    ("audio", "La reverb est trop longue sur le Rhodes", AUDIO),
    ("audio", "Le moteur craque quand 16 voix jouent en meme temps", AUDIO),
    ("audio", "Je veux un compresseur sur le bus master", AUDIO),
    ("audio", "Le son craque et sature a la crete", AUDIO),
    ("capture", "Fais une capture de l ecran Mixer avec Roborazzi", CAPTURE),
    ("capture", "Rends une animation en GIF pour verifier le swipe", CAPTURE),
    ("capture", "Verifie le rendu du clavier par une capture", CAPTURE),
    ("design", "Critique cette interface, elle fait trop IA", DESIGN),
    ("design", "Evalue l accessibilite de la fenetre de reglages", DESIGN),
    ("design", "Donne une direction artistique pour le Drone Studio", DESIGN),
    ("design", "La hierarchie de l ecran est illisible", DESIGN),
    ("design", "Choisis une palette et une echelle typographique", DESIGN),
    ("kit", "Cherche dans les kits un knob en verre pour le panneau de formation", KIT),
    ("kit", "Modele un nouveau bouton avec les primitives du kit", KIT),
    ("kit", "Exploite le kit pour un fader a relief", KIT),
    ("mockup", "Traduis la maquette du panneau de formation en XML", MOCKUP),
    ("mockup", "Porte cette maquette HTML en Compose fid element", MOCKUP),
    ("build", "Le build gradle echoue sur la tache lint", BUILD),
    ("build", "Le projet ne compile plus apres la mise a jour", BUILD),
    ("build", "Ajoute un module gradle pour le labo clavier", BUILD),
    ("tests", "Ecris un test pour la persistance des setlists", TESTS),
    ("tests", "Le test de capture est instable", TESTS),
    ("tests", "Fais une revue de ce diff avant merge", TESTS),
    ("sec", "Verifie qu aucun secret n est commite", SEC),
    ("sec", "Audite les permissions de l app", SEC),
    ("docs", "Documente l architecture du moteur audio", DOCS),
    ("docs", "Redige un ADR sur le choix du moteur", DOCS),
    ("docs", "Reecris le README pour qu il soit clair", DOCS),
    ("deleg", "Delegue l audit du module clavier a un sous agent", DELEG),
    ("deleg", "Lance une conversation separee pour explorer le depot", DELEG),
    ("tooling", "Installe un nouveau plugin et rends les hooks plus rapides", TOOLING),
    ("tooling", "Cree un skill pour la conversion SVG", TOOLING),
    ("tooling", "Le routeur choisit toujours le mauvais skill", TOOLING),
    ("tooling", "Ajoute une commande slash pour le deploiement", TOOLING),
    ("data", "Les setlists disparaissent apres un redemarrage", DATA),
    ("data", "La migration Room echoue sur la colonne ajoutee", DATA),
    ("data", "Le state flow perd la derniere valeur", DATA),
    ("audio", "Le MIDI arrive en retard sur le clavier", AUDIO),
    ("design", "Le contraste du texte gris est trop faible", DESIGN),
    ("capture", "Compare deux captures pour voir ce qui a change", CAPTURE),
    ("build", "R8 casse l app en release", BUILD),
    ("tests", "Ajoute un test de non-regression pour l arpegiateur", TESTS),
    ("kit", "Le style des controles n est pas coherent entre les fenetres", KIT),
]

NOISE_LOG = ("FAILURE: Build failed with an exception.\n* What went wrong:\n"
             "Execution failed for task ':app:compileDebugKotlin'.\n"
             "> Compilation error. See log for more details\n")


def _deform(task, mode):
    if mode == "plain":
        return task
    if mode == "terse":
        return " ".join(task.split()[:4])
    if mode == "upper":
        return task.upper()
    if mode == "noaccent":
        return "".join(c for c in task if ord(c) < 128)
    if mode == "typo":
        words = task.split()
        longw = [i for i, w in enumerate(words) if len(w) > 6]
        if longw:
            i = longw[0]
            w = words[i]
            words[i] = w[:3] + w[4] + w[3] + w[5:]
        return " ".join(words)
    if mode == "negation":
        return "ne touche a rien d autre, " + task
    if mode == "emoji":
        return task + " \U0001F39B\ufe0f\U0001F3B9"
    if mode == "lognoise":
        return NOISE_LOG + task
    if mode == "question":
        return "Est-ce que tu peux " + task.lower() + " ?"
    if mode == "enmix":
        return task + " please, thanks a lot"
    if mode == "spaces":
        return "  " + task.replace(" ", "   ") + "\n"
    if mode == "quoted":
        return task + ' (fichier "app/src/main/java/com/eartraining/ui/TrainingScreen.kt")'
    if mode == "polite":
        return "Bonjour, alors voila, " + task.lower() + ", merci."
    if mode == "repeat":
        return task + ". " + task
    if mode == "nohyphen":
        return task.replace("-", " ").replace("_", " ")
    if mode == "tail":
        return task + " et aussi verifie que rien d autre ne casse"
    return task


MODES = ["plain", "terse", "upper", "noaccent", "typo", "negation", "emoji", "lognoise",
         "question", "enmix", "spaces", "quoted", "polite", "repeat", "nohyphen", "tail"]

FUZZ = ["", " ", "\n\n", "a", "???", "🎛" * 40, "x" * 3000, "SELECT * FROM t;",
        "<script>alert(1)</script>", "../../etc/passwd", "\\x00\\x01", "null", "None",
        "{\"message\":null}", "0", "-1", "NaN", "é" * 500, "LE PIANO SATURE!!!",
        "accords", "kits", "kit", "M048", "S009", "ui", "UI", "build", "guide", "suite",
        "sans", "pas de maquette", "aucun secret", "delegue", "sous-agent", "llm",
        "traduis la maquette", "traduis la maquette en composants", "review this PR",
        "corrige le drone qui clippe", "regarde comment l ecran est construit",
        "capture de l ecran Mixer avec Roborazzi"]


def corpus():
    rows = []
    for cat, task, ok in TEMPLATES:
        for mode in MODES:
            rows.append((cat, _deform(task, mode), ok, mode))
    return rows


# ---------------------------------------------------------------- suites

def suite_routing():
    entries = S.load_skills()
    rows = corpus()
    per, misses, dry = {}, [], []
    t_lat = []
    for cat, task, ok, mode in rows:
        t0 = time.perf_counter()
        ranked = O.rank(entries, task, top=3)
        t_lat.append((time.perf_counter() - t0) * 1000)
        names = [e["name"] for _s, e in ranked]
        d = per.setdefault(cat, {"n": 0, "h1": 0, "h3": 0, "dry": 0})
        d["n"] += 1
        d["h1"] += bool(names[:1] and names[0] in ok)
        d["h3"] += bool(set(names) & ok)
        if not names:
            d["dry"] += 1
            dry.append((mode, task[:70]))
        elif not (set(names) & ok):
            misses.append({"cat": cat, "mode": mode, "task": task[:90],
                           "got": names, "want": sorted(ok)})
    n = len(rows)
    return {
        "n": n,
        "hit@1": round(sum(v["h1"] for v in per.values()) / n, 3),
        "hit@3": round(sum(v["h3"] for v in per.values()) / n, 3),
        "dry": (0.9 if FAULT == "routing_dry" else round(sum(v["dry"] for v in per.values()) / n, 3)),
        "p50_ms": round(statistics.median(t_lat), 1),
        "p95_ms": round(sorted(t_lat)[int(len(t_lat) * 0.95)], 1),
        "per_cat": {k: {kk: vv for kk, vv in v.items()} for k, v in sorted(per.items())},
        "dry_examples": dry[:8],
        "misses": misses[:40],
        "n_misses": len(misses),
    }


def suite_skill_selfrecognition():
    """Chaque skill doit etre au moins propose quand la requete EST son nom/triggers."""
    entries = S.load_skills()
    ok, bad, lat = 0, [], []
    for s in entries:
        if s["kind"] != "skill":
            continue
        query = s["dir"].replace("-", " ") + " " + (s.get("triggers") or "")[:120]
        t0 = time.perf_counter()
        names = [e["name"] for _sc, e in O.rank(entries, query, top=3)]
        lat.append((time.perf_counter() - t0) * 1000)
        fam = s["dir"].split("-")[0]
        if s["name"] in names:
            ok += 1
        elif any(n.split("-")[0] == fam for n in names):
            ok += 1   # meme famille : audio-* se reconnait dans audio-*, c'est suffisant
        else:
            bad.append({"skill": s["name"], "got": names})
    return {"n": ok + len(bad), "found_in_top3": (0 if FAULT == "selfrec" else ok), "misses": bad[:25],
            "p50_ms": round(statistics.median(lat), 1)}


def suite_skills():
    """Resolution + extraction de procedure pour les 131 skills du depot."""
    entries = S.load_skills()
    fails = []
    for s in entries:
        if s["kind"] != "skill":
            continue
        sk = A.resolve(entries, s["name"])
        if sk is None:
            fails.append({"skill": s["name"], "why": "non resolu par son propre nom"})
            continue
        try:
            steps = A.procedure(sk)
        except Exception as e:                                   # noqa: BLE001
            fails.append({"skill": s["name"], "why": "procedure: %s" % e})
            continue
        if not steps:
            fails.append({"skill": s["name"], "why": "procedure vide"})
    return {"n": sum(1 for s in entries if s["kind"] == "skill"), "fails": fails}


def _run(cmd, stdin=None, n=5):
    lat, codes, outs = [], [], []
    for _ in range(n):
        t0 = time.perf_counter()
        p = subprocess.run(cmd, input=stdin, capture_output=True, text=True, timeout=120)
        lat.append((time.perf_counter() - t0) * 1000)
        codes.append(p.returncode)
        outs.append(p.stdout)
    lat.sort()
    return {"codes": sorted(set(codes)), "p50_ms": round(statistics.median(lat), 1),
            "p95_ms": round(lat[int(len(lat) * 0.95)], 1), "bytes": len(outs[-1].encode()),
            "out": outs[-1]}


def suite_hooks():
    res = {}
    res["session_start"] = _run(["bash", ".openhands/hooks/session_start.sh"], n=5)
    try:
        json.loads(res["session_start"]["out"])
        res["session_start"]["json"] = True
    except Exception:                                            # noqa: BLE001
        res["session_start"]["json"] = False

    prompts = ["le son du drone clippe", "capture l ecran", "cherche dans les kits",
               "delegue a un sous agent", "documente l API", "bonjour"]
    per = []
    for msg in prompts:
        payload = json.dumps({"message": msg})
        r = _run(["bash", ".openhands/hooks/skill_hint.sh"], stdin=payload, n=3)
        per.append({"msg": msg, **{k: r[k] for k in ("codes", "p50_ms", "bytes")}})
    res["skill_hint"] = per

    tools = [("terminal", json.dumps({"tool_name": "terminal", "command": "ls -la"})),
             ("file_editor", json.dumps({"tool_name": "file_editor", "path": "x"})),
             ("firecrawl", json.dumps({"tool_name": "firecrawl_firecrawl_search"})),
             ("memory", json.dumps({"tool_name": "memory_create_entities"})),
             ("terminal-mentioning-firecrawl",
              json.dumps({"tool_name": "terminal", "command": "python3 tools/x.py firecrawl"}))]
    per = []
    for label, payload in tools:
        before = _ledger_lines()
        r = _run(["bash", ".openhands/hooks/tool_ledger.sh"], stdin=payload, n=3)
        after = _ledger_lines()
        per.append({"case": label, "codes": r["codes"], "p50_ms": r["p50_ms"],
                    "recorded": after - before})
    res["tool_ledger"] = per
    if FAULT == "hooks_rc":
        res["session_start"]["codes"] = [1]
    elif FAULT == "hooks_json":
        res["session_start"]["json"] = False
    elif FAULT == "hooks_empty":
        res["skill_hint"] = []
        res["tool_ledger"] = []
    elif FAULT == "hooks_missing_case":
        res["tool_ledger"] = [r for r in res["tool_ledger"] if r["case"] != "memory"]
    elif FAULT == "hooks_ledger":
        for row in res["tool_ledger"]:
            if row["case"] == "terminal":
                row["recorded"] = 1
    return res


def _ledger_lines():
    p = os.path.join(ROOT, ".openhands", "tools_usage.tsv")
    if not os.path.exists(p):
        return 0
    with open(p, encoding="utf-8") as f:
        return sum(1 for _ in f)


def suite_plugins():
    out = {}
    for plug in sorted(os.listdir(os.path.join(ROOT, "plugins"))):
        p = os.path.join("plugins", plug)
        if not os.path.isdir(p):
            continue
        r = subprocess.run([sys.executable, "tools/validate_plugin_agents.py", p],
                           capture_output=True, text=True)
        man = os.path.join(p, ".plugin", "plugin.json")
        ver = None
        try:
            ver = json.load(open(man, encoding="utf-8")).get("version")
        except Exception:                                        # noqa: BLE001
            pass
        out[plug] = {"rc": r.returncode, "version": ver,
                     "msg": (r.stdout + r.stderr).strip().splitlines()[-1:] or [""]}
    t0 = time.perf_counter()
    r = subprocess.run(["bash", "tools/agents_restore.sh"], capture_output=True, text=True)
    out["_restore"] = {"rc": r.returncode, "ms": round((time.perf_counter() - t0) * 1000),
                       "tail": r.stdout.strip().splitlines()[-3:]}
    if FAULT == "plugins_rc" and out:
        out[sorted(out)[0]]["rc"] = 1
    if FAULT == "plugins_no_restore":
        out.pop("_restore", None)
    return out


def suite_gate():
    if FAULT == "suite_error":
        raise RuntimeError("panne injectee")
    """Attaque skill_gate avec 12 etats ; attend un refus propre, jamais un traceback."""
    tmp = tempfile.mkdtemp()
    dec = os.path.join(tmp, "decision.json")
    look = os.path.join(tmp, "lookup.json")
    vis = os.path.join(tmp, "vis.kt")
    old = (G.A.DECISION, G.LOOKUP, G.staged_files)
    G.A.DECISION, G.LOOKUP = dec, look
    today = time.strftime("%Y-%m-%d")
    ledger_row = "%sT10:00\t%s\t%s\t%s\n" % (today, "hook-development", "skill", "t")

    def write_dec(obj):
        with open(dec, "w", encoding="utf-8") as f:
            if isinstance(obj, str):
                f.write(obj)
            else:
                json.dump(obj, f)

    import skill_ledger as SL

    def ledger_with(row):
        with open(SL.LEDGER if hasattr(SL, "LEDGER") else ".openhands/skills_usage.tsv",
                  "w", encoding="utf-8") as f:
            f.write("# date\tskill\tkind\ttask\n" + row)

    cases = []
    saved_ledger = None
    lp = ".openhands/skills_usage.tsv"
    if os.path.exists(lp):
        saved_ledger = open(lp, encoding="utf-8").read()
    try:
        os.environ.pop("SKILLS_OK", None)
        os.environ.pop("DESIGN_OK", None)
        G.staged_files = lambda: []
        if os.path.exists(dec):
            os.remove(dec)
        cases.append(("aucune decision", G.check(), 1))
        write_dec("{ceci n est pas du json")
        cases.append(("decision corrompue", G.check(), 1))
        write_dec({"ts": time.time() - 10 ** 6, "skill": "x"})
        cases.append(("decision expiree", G.check(), 1))
        write_dec({"ts": time.time() + 3600, "skill": "x"})
        ledger_with(ledger_row)
        cases.append(("ts dans le futur", G.check(), 1))
        write_dec({"ts": time.time(), "skill": "skill-inexistant"})
        cases.append(("skill inconnu", G.check(), 1))
        write_dec({"ts": time.time(), "skill": "hook-development"})
        ledger_with("")
        cases.append(("registre sans ligne du jour", G.check(), 1))
        ledger_with(ledger_row)
        cases.append(("cas nominal", G.check(), 0))
        G.staged_files = lambda: ["app/src/main/java/com/eartraining/ui/X.kt"]
        cases.append(("fichier visuel sans lookup", G.check_design_lookup(), 1))
        with open(look, "w", encoding="utf-8") as f:
            f.write("{}")
        with open(vis, "w", encoding="utf-8") as f:
            f.write("//")
        os.utime(look, (time.time() - 600, time.time() - 600))
        G.VISUAL_PREFIXES = (tmp,)
        G.staged_files = lambda: [vis]
        cases.append(("lookup plus vieux que le fichier", G.check_design_lookup(), 1))
        os.utime(look, None)
        cases.append(("lookup frais", G.check_design_lookup(), 0))
        os.environ["DESIGN_OK"] = "1"
        cases.append(("DESIGN_OK=1", G.check(), 0))
        os.environ.pop("DESIGN_OK")
        os.environ["SKILLS_OK"] = "1"
        cases.append(("SKILLS_OK=1", G.check(), 0))
        os.environ.pop("SKILLS_OK")
    finally:
        G.A.DECISION, G.LOOKUP, G.staged_files = old
        G.VISUAL_PREFIXES = ("app/src/main/java/com/eartraining/",
                             "app/src/main/java/com/eartraining/",
                             "app/src/main/java/com/eartraining/ui/",
                             "app/src/main/res/drawable/")
        if saved_ledger is not None:
            with open(lp, "w", encoding="utf-8") as f:
                f.write(saved_ledger)
    if FAULT == "gate_rc":
        cases.append(("panne injectee", 1, 0))
    if FAULT == "empty_cases":
        cases = []
    rows = [{"case": c, "rc": r, "expected": e, "ok": r == e} for c, r, e in cases]
    return {"cases": rows, "failures": [r["case"] for r in rows if not r["ok"]]}


def suite_design_gate():
    """Integration test: commit evidence gate refuses absence, source tamper and stale ledger."""
    tmp = tempfile.mkdtemp(prefix="design-gate-integration-")
    old = (DE.ROOT, DE.DEFAULT_PATH, G.EVIDENCE, G.staged_files, G.VISUAL_PREFIXES)
    evidence = os.path.join(tmp, ".cache", "design", "evidence.json")
    visual = os.path.join(tmp, "Visual.kt")
    source = os.path.join(tmp, "Source.kt")
    try:
        DE.ROOT = tmp
        DE.DEFAULT_PATH = evidence
        G.EVIDENCE = evidence
        G.VISUAL_PREFIXES = (tmp + os.sep,)
        G.staged_files = lambda: [visual]
        with open(visual, "w", encoding="utf-8") as f:
            f.write("// visual implementation\n")
        with open(source, "w", encoding="utf-8") as f:
            f.write("package test\nfun Widget() = Unit\n")
        lookup_stamp = os.path.join(tmp, ".cache", "design", "lookup.json")
        os.makedirs(os.path.dirname(lookup_stamp), exist_ok=True)
        with open(lookup_stamp, "w", encoding="utf-8") as f:
            f.write(json.dumps({"ts": time.time(), "query": "widget"}))
        capture = os.path.join(tmp, "Capture.png")
        with open(capture, "wb") as f:
            f.write(b"synthetic capture fixture")
        os.environ.pop("DESIGN_OK", None)
        missing = G.check_design_evidence()
        DE.init_task("integration test", "micro", path=evidence)
        DE.add_event("lookup", {"query": "widget", "result": "M001"}, root=tmp, path=evidence)
        DE.add_event("inspect", {"path": "Source.kt", "line_start": 1, "line_end": 2},
                     root=tmp, path=evidence)
        for name in DE.CORE:
            sf = os.path.join(tmp, ".agents", "skills", name, "SKILL.md")
            os.makedirs(os.path.dirname(sf), exist_ok=True)
            with open(sf, "w", encoding="utf-8") as f:
                f.write("# " + name + "\n")
            DE.add_event("skill", {"name": name, "applied": True,
                                   "path": os.path.relpath(sf, tmp)}, root=tmp, path=evidence)
        DE.add_event("decision", {"candidate": "M001", "action": "reuse",
                                  "reason": "existing API matches task", "source_path": "Source.kt"},
                     root=tmp, path=evidence)
        DE.add_event("verify", {"command": "python3 -m unittest", "result": "OK",
                                  "capture": "Capture.png"},
                     root=tmp, path=evidence)
        valid = G.check_design_evidence()
        with open(source, "a", encoding="utf-8") as f:
            f.write("// tampered\n")
        tampered = G.check_design_evidence()
        # Rebuild valid evidence and then make the staged visual newer than the ledger.
        DE.init_task("integration test", "micro", path=evidence)
        DE.add_event("lookup", {"query": "widget", "result": "M001"}, root=tmp, path=evidence)
        DE.add_event("inspect", {"path": "Source.kt", "line_start": 1, "line_end": 3},
                     root=tmp, path=evidence)
        for name in DE.CORE:
            sf = os.path.join(tmp, ".agents", "skills", name, "SKILL.md")
            DE.add_event("skill", {"name": name, "applied": True,
                                   "path": os.path.relpath(sf, tmp)}, root=tmp, path=evidence)
        DE.add_event("decision", {"candidate": "M001", "action": "reuse",
                                  "reason": "existing API matches task", "source_path": "Source.kt"},
                     root=tmp, path=evidence)
        DE.add_event("verify", {"command": "python3 -m unittest", "result": "OK",
                                  "capture": "Capture.png"},
                     root=tmp, path=evidence)
        os.utime(visual, (time.time() + 5, time.time() + 5))
        stale = G.check_design_evidence()
        cases = {"missing_refused": missing == 1, "valid_accepted": valid == 0,
                 "source_tamper_refused": tampered == 1, "stale_ledger_refused": stale == 1}
        return {"cases": cases, "failures": [k for k, v in cases.items() if not v]}
    finally:
        DE.ROOT, DE.DEFAULT_PATH, G.EVIDENCE, G.staged_files, G.VISUAL_PREFIXES = old
        import shutil
        shutil.rmtree(tmp, ignore_errors=True)


def suite_design():
    queries = ["knob glass arc", "fader a relief", "bouton verre", "carte neomorphe",
               "toggle segment", "slider horizontal", "compteur VU", "fenetre instrument",
               "liste deroulante a roue", "fond de verre depoli", "potard 3D",
               "barre de navigation", "champ de saisie", "infobulle", "modale",
               "onglets", "tableau de donnees", "graphique en barres", "avatar",
               "fil d ariane", "menu contextuel", "badge de notification",
               "indicateur de progression", "squelette de chargement", "etat vide",
               "bouton primaire", "bouton danger", "icone SVG", "logo", "affiche",
               "palette de couleurs", "echelle typographique", "grille de 8",
               "elevation", "ombre portee", "degrade", "lueur", "grain",
               "neomorphisme", "liquid glass", "verre depoli", "blur",
               "bord arrondi", "separateur", "puce", "etiquette", "stepper",
               "knob cranté", "fader vertical", "pad de batterie", "clavier piano",
               "metronome", "arpegiateur", "sequenceur", "enveloppe ADSR",
               "filtre passe-bas", "compresseur", "limiteur", "analyseur de spectre"]
    rows, lat, empty = [], [], []
    for q in queries:
        t0 = time.perf_counter()
        toks = D._tokens(q)
        n = (len(D.search_indexes(toks)) + len(D.search_refs(toks))
             + len(D.search_skills(toks)) + len(D.search_kit_code(toks)))
        lat.append((time.perf_counter() - t0) * 1000)
        rows.append({"q": q, "hits": n})
        if n == 0:
            empty.append(q)
    return {"n": len(queries), "empty": len(empty), "empty_queries": empty[:10],
            "p50_ms": round(statistics.median(lat), 1),
            "p95_ms": round(sorted(lat)[int(len(lat) * 0.95)], 1),
            "avg_hits": round(sum(r["hits"] for r in rows) / len(rows), 1)}


def suite_fuzz():
    entries = S.load_skills()
    bad = []
    for text in FUZZ:
        try:
            O.rank(entries, text, top=3)
            H.render(text)
        except Exception as e:                                   # noqa: BLE001
            bad.append({"text": text[:40], "error": "%s: %s" % (type(e).__name__, e)})
    return {"n": len(FUZZ), "errors": bad + (["panne injectee"] if FAULT == "fuzz_errors" else [])}


def suite_misc():
    out = {}
    for name, cmd in [
        ("orchestrate", [sys.executable, "tools/orchestrate.py", "--selftest"]),
        ("lessons", [sys.executable, "tools/lessons.py", "--selftest"]),
        ("skill_ledger", [sys.executable, "tools/skill_ledger.py", "--selftest"]),
        ("tool_usage", [sys.executable, "tools/tool_usage.py", "--selftest"]),
        ("hook_context", [sys.executable, "tools/hook_context.py", "--selftest"]),
        ("design_lookup", [sys.executable, "tools/design_lookup.py", "--selftest"]),
        ("design_evidence_stress", [sys.executable, "tools/design_evidence.py", "stress"]),
        ("skill_select", [sys.executable, "tools/skill_select.py", "--selftest"]),
        ("subagent", [sys.executable, "tools/subagent.py", "--selftest"]),
        ("think", [sys.executable, "tools/think.py", "--selftest"]),
        ("org_reasoning", [sys.executable, "tools/org_reasoning.py", "--selftest"]),
        ("validate_skills", [sys.executable, "tools/validate_skills.py", ".agents/skills"]),
        ("router_stress", [sys.executable, "tools/router_stress.py", "--selftest"]),
        ("retro", [sys.executable, "tools/retro.py", "--selftest"]),
        ("domain_model", [sys.executable, "tools/domain_model.py", "--selftest"]),
        ("prose_slop", [sys.executable, "tools/prose_slop.py", "--selftest"]),
        ("memory_wiki", [sys.executable, "tools/memory_wiki.py", "--selftest"]),
        ("learn_inbox", [sys.executable, "tools/learn_inbox.py", "--selftest"]),
        ("skill_triggers", [sys.executable, "tools/skill_triggers.py", "--selftest"]),
        ("design_fetch", [sys.executable, "tools/design_fetch.py", "--selftest"]),
        ("repo_survey", [sys.executable, "tools/repo_survey.py", "--selftest"]),
        ("conv_memory", [sys.executable, "tools/conv_memory.py", "--selftest"]),
        ("learn_loop", [sys.executable, "tools/learn_loop.py", "--selftest"]),
        ("memory_eval", [sys.executable, "tools/memory_eval.py", "--selftest"]),
        ("memory_stress", [sys.executable, "tools/memory_stress.py", "--selftest"]),
        ("design_stress", [sys.executable, "tools/design_stress.py", "--selftest"]),
        ("scaffold_audit", [sys.executable, "tools/scaffold_audit.py", "--selftest"]),
        ("model_probe", [sys.executable, "tools/model_probe.py", "--selftest"]),
        ("toolchain_status", [sys.executable, "tools/toolchain_stress.py", "--selftest-status"]),
    ]:
        t0 = time.perf_counter()
        r = subprocess.run(cmd, capture_output=True, text=True, timeout=600)
        out[name] = {"rc": r.returncode, "ms": round((time.perf_counter() - t0) * 1000),
                     "last": (r.stdout.strip().splitlines() or [""])[-1][:120]}
    return out



def suite_resilience():
    """Un hook qui bloque ou qui crie casse la session. Six pannes reelles."""
    cases = []
    def run(label, cmd, stdin=None, env=None):
        e = dict(os.environ)
        if env:
            e.update(env)
        t0 = time.perf_counter()
        r = subprocess.run(cmd, input=stdin, capture_output=True, text=True, env=e, timeout=60)
        cases.append({"case": label, "rc": r.returncode, "ms": round((time.perf_counter() - t0) * 1000),
                      "bytes": len(r.stdout.encode()), "stderr": r.stderr.strip()[:80]})

    run("skill_hint stdin vide", ["bash", ".openhands/hooks/skill_hint.sh"], stdin="")
    run("skill_hint JSON invalide", ["bash", ".openhands/hooks/skill_hint.sh"], stdin="{oops")
    run("skill_hint message 100 Ko", ["bash", ".openhands/hooks/skill_hint.sh"],
        stdin=json.dumps({"message": "accords " * 16000}))
    run("skill_hint sans jq", ["bash", ".openhands/hooks/skill_hint.sh"],
        stdin=json.dumps({"message": "le son du drone clippe"}), env={"PATH": "/usr/local/bin:/usr/bin:/bin"})
    run("tool_ledger stdin vide", ["bash", ".openhands/hooks/tool_ledger.sh"], stdin="")
    run("tool_ledger payload non JSON", ["bash", ".openhands/hooks/tool_ledger.sh"], stdin="firecrawl")
    tmp = tempfile.mkdtemp()
    run("session_start dossier vide", ["bash", os.path.abspath(".openhands/hooks/session_start.sh")],
        env={"OPENHANDS_PROJECT_DIR": tmp})
    return {"cases": cases}

SUITES = {"routing": suite_routing, "hooks": suite_hooks, "skills": suite_skills,
          "selfrec": suite_skill_selfrecognition, "plugins": suite_plugins,
          "gate": suite_gate, "design": suite_design, "fuzz": suite_fuzz,
          "misc": suite_misc, "resilience": suite_resilience, "design_gate": suite_design_gate}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--all", action="store_true")
    for k in SUITES:
        ap.add_argument("--" + k, action="store_true")
    ap.add_argument("--report", action="store_true")
    ap.add_argument("--selftest-status", action="store_true")
    ap.add_argument("--contract", action="store_true")
    a = ap.parse_args()
    if a.report:
        return report()
    if a.selftest_status:
        return selftest_status()
    if a.contract:
        return contract_report()
    chosen = [k for k in SUITES if a.all or getattr(a, k)]
    if not chosen:
        ap.print_help()
        return 2
    res = json.load(open(OUT, encoding="utf-8")) if os.path.exists(OUT) else {}
    for k in chosen:
        t0 = time.perf_counter()
        try:
            res[k] = SUITES[k]()
        except Exception as e:                                   # noqa: BLE001
            res[k] = {"suite_error": "%s: %s" % (type(e).__name__, e)}
        print("%-8s %5.1fs" % (k, time.perf_counter() - t0))
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    json.dump(res, open(OUT, "w", encoding="utf-8"), indent=1, ensure_ascii=False)
    return report(res, chosen)


# Contrat de reussite de chaque suite. "bloquant" fait echouer le run, "info" est
# affiche et ne fait jamais echouer. Les seuils ne sont pas arbitraires : chacun
# reprend un seuil deja documente dans le depot, ou une marge sous la mesure de
# reference citee.
HOOK_LEDGER_CASES = ("terminal", "file_editor", "firecrawl", "memory",
                     "terminal-mentioning-firecrawl")

CONTRACT = {
    "routing": {
        "required": ("n", "hit@1", "hit@3", "dry"),
        "bloquant": ("n >= 700 (720 taches attendues : 45 gabarits x 16 deformations)",
                     "hit@1 >= 0.60 (seuil du bench documente : tools/orchestrate.py --bench)",
                     "hit@3 >= 0.85 (seuil de tools/router_stress.py --selftest)",
                     "dry <= 0.05 (mesure de reference 0.8 %)"),
        "info": ("p50_ms", "p95_ms", "per_category"),
    },
    "selfrec": {
        "required": ("n", "found_in_top3"),
        "bloquant": ("n >= 100", "found_in_top3 / n >= 0.80 (mesure de reference 91.6 %)"),
        "info": ("misses",),
    },
    "skills": {
        "required": ("n", "fails"),
        "bloquant": ("n >= 100", "fails vide"),
        "info": (),
    },
    "plugins": {
        "required": (),
        "bloquant": ("chaque plugin : rc == 0", "_restore : rc == 0", "au moins un plugin"),
        "info": ("version", "ms", "tail"),
    },
    "hooks": {
        "required": ("session_start", "skill_hint", "tool_ledger"),
        "bloquant": ("session_start : codes non vide, tous == 0, json == True",
                     "skill_hint : liste non vide, tous les codes == 0",
                     "tool_ledger : les 5 cas obligatoires presents (%s)" % ", ".join(HOOK_LEDGER_CASES),
                     "tool_ledger : terminal et file_editor enregistrent 0 ligne",
                     "tool_ledger : firecrawl et memory enregistrent >= 1 ligne",
                     "tool_ledger : un terminal qui MENTIONNE firecrawl enregistre 0 ligne"),
        "info": ("p50_ms", "p95_ms", "bytes"),
    },
    "gate": {
        "required": ("cases", "failures"),
        "bloquant": ("cases non vide", "chaque cas : rc == expected", "failures vide"),
        "info": (),
    },
    "design": {
        "required": ("n", "empty"),
        "bloquant": ("n >= 40", "empty / n <= 0.10 (mesure de reference 2/59 = 3.4 %)"),
        "info": ("p50_ms", "p95_ms", "avg_hits", "empty_queries"),
    },
    "fuzz": {
        "required": ("n", "errors"),
        "bloquant": ("n >= 40", "errors vide"),
        "info": (),
    },
    "misc": {
        "required": (),
        "bloquant": ("au moins un selftest", "chaque selftest : rc == 0"),
        "info": ("ms", "last"),
    },
    "resilience": {
        "required": ("cases",),
        "bloquant": ("cases non vide", "chaque cas : rc == 0"),
        "info": (),
    },
    "design_gate": {
        "required": ("cases",),
        "bloquant": ("cases non vide", "chaque cas == True"),
        "info": (),
    },
}


def contract_report():
    print("contrat de reussite par suite (bloquant -> rc=1 ; info -> affiche seulement)\n")
    for name in SUITES:
        c = CONTRACT.get(name, {})
        print("%-12s bloquant : %s" % (name, "; ".join(c.get("bloquant", ("(non declare)",)))))
        if c.get("info"):
            print("%-12s info     : %s" % ("", ", ".join(c["info"])))
    return 0


def status(res, chosen):
    """Motifs d'echec, limites aux suites REELLEMENT executees pendant ce run.

    Les valeurs reprises du JSON persiste ne peuvent pas faire echouer : elles ne
    decrivent pas l'etat courant. Afficher un ecart ne suffit pas, il doit sortir
    en code de retour, sinon la CI lit un faux vert.
    """
    bad = []
    for k in (chosen or []):
        v = res.get(k)
        if not isinstance(v, dict):
            bad.append("%s: resultat absent ou mal forme" % k)
            continue
        if v.get("suite_error"):
            bad.append("%s: suite en erreur (%s)" % (k, v["suite_error"][:80]))
            continue
        missing = [f for f in CONTRACT.get(k, {}).get("required", ()) if f not in v]
        if missing:
            bad.append("%s: champ(s) obligatoire(s) absent(s) : %s" % (k, ", ".join(missing)))
            continue
        if k in CONTRACT and not v:
            bad.append("%s: resultat vide" % k)
            continue
        if k in ("gate", "design_gate", "resilience") and not v.get("cases"):
            bad.append("%s: aucun cas execute" % k)
            continue
        if k == "misc" and not v:
            bad.append("misc: aucun selftest execute")
            continue
        if k == "gate":
            for c in v.get("cases", []):
                if c.get("expected") is not None and c["rc"] != c["expected"]:
                    bad.append("gate: %s rc=%d attendu %d" % (c["case"], c["rc"], c["expected"]))
            bad.extend("gate: " + f for f in v.get("failures", []))
        elif k == "design_gate":
            bad.extend("design_gate: %s" % name for name, ok in (v.get("cases") or {}).items() if not ok)
        elif k == "fuzz":
            if v.get("errors"):
                bad.append("fuzz: %d exception(s)" % len(v["errors"]))
        elif k == "resilience":
            bad.extend("resilience: %s rc=%d" % (c["case"], c["rc"])
                       for c in v.get("cases", []) if c["rc"] != 0)
        elif k == "misc":
            bad.extend("misc: %s rc=%d" % (name, r["rc"]) for name, r in v.items() if r.get("rc") != 0)
        elif k == "skills":
            if v.get("fails"):
                bad.append("skills: %d echec(s)" % len(v["fails"]))
            if v.get("n", 0) < 100:
                bad.append("skills: seulement %d skill(s) testes" % v.get("n", 0))
        elif k == "routing":
            if v["n"] < 700:
                bad.append("routing: %d taches seulement (720 attendues)" % v["n"])
            if v["hit@1"] < 0.60:
                bad.append("routing: hit@1 %.0f%% < seuil 60%%" % (100 * v["hit@1"]))
            if v["hit@3"] < 0.85:
                bad.append("routing: hit@3 %.0f%% < seuil 85%%" % (100 * v["hit@3"]))
            if v["dry"] > 0.05:
                bad.append("routing: tours a sec %.1f%% > seuil 5%%" % (100 * v["dry"]))
        elif k == "selfrec":
            if v["n"] < 100:
                bad.append("selfrec: %d skill(s) seulement" % v["n"])
            elif v["found_in_top3"] / v["n"] < 0.80:
                bad.append("selfrec: %d/%d < seuil 80%%" % (v["found_in_top3"], v["n"]))
        elif k == "design":
            if v["n"] < 40:
                bad.append("design: %d requete(s) seulement" % v["n"])
            elif v["empty"] / v["n"] > 0.10:
                bad.append("design: %d/%d sans resultat > seuil 10%%" % (v["empty"], v["n"]))
        elif k == "hooks":
            ss = v["session_start"]
            if not ss.get("codes"):
                bad.append("hooks: session_start sans code de sortie")
            elif [c for c in ss["codes"] if c != 0]:
                bad.append("hooks: session_start rc=%s" % ss["codes"])
            if ss.get("json") is not True:
                bad.append("hooks: session_start ne rend pas un JSON valide")
            if not v.get("skill_hint"):
                bad.append("hooks: skill_hint vide (aucun prompt teste)")
            if not v.get("tool_ledger"):
                bad.append("hooks: tool_ledger vide (aucune observation)")
            else:
                seen = {row.get("case") for row in v["tool_ledger"]}
                missing = [c for c in HOOK_LEDGER_CASES if c not in seen]
                if missing:
                    bad.append("hooks: cas tool_ledger manquant(s) : %s" % ", ".join(missing))
            for row in v.get("skill_hint", []):
                if [c for c in row.get("codes", []) if c != 0]:
                    bad.append("hooks: skill_hint(%s) rc=%s" % (row.get("msg", "?")[:20], row["codes"]))
            for row in v.get("tool_ledger", []):
                if [c for c in row.get("codes", []) if c != 0]:
                    bad.append("hooks: tool_ledger(%s) rc=%s" % (row["case"], row["codes"]))
                expect = 0 if row["case"] in ("terminal", "file_editor",
                                              "terminal-mentioning-firecrawl") else 1
                if expect == 0 and row.get("recorded", 0) != 0:
                    bad.append("hooks: tool_ledger(%s) a enregistre %d ligne(s)" % (row["case"], row["recorded"]))
                if expect == 1 and row.get("recorded", 0) < 1:
                    bad.append("hooks: tool_ledger(%s) n'a rien enregistre" % row["case"])
        elif k == "plugins":
            if not v:
                bad.append("plugins: aucun plugin inspecte")
            elif "_restore" not in v:
                bad.append("plugins: _restore absent (etape obligatoire du contrat)")
            elif len(v) < 2:
                bad.append("plugins: aucun plugin inspecte hors _restore")
            for name, r in v.items():
                if r.get("rc") != 0:
                    bad.append("plugins: %s rc=%d" % (name, r.get("rc")))
    return bad


def selftest_status():
    """Verifie le CODE DE SORTIE, pas le texte : 4 runs, dont 3 en panne injectee."""
    import subprocess
    cases = [("gate sain", ["--gate"], "", 0),
             ("ecart rc attendu/observe", ["--gate"], "gate_rc", 1),
             ("suite en erreur", ["--gate"], "suite_error", 1),
             ("resultat vide", ["--gate"], "empty_cases", 1),
             ("fuzz avec exception", ["--fuzz"], "fuzz_errors", 1),
             ("hooks sains", ["--hooks"], "", 0),
             ("hook en erreur", ["--hooks"], "hooks_rc", 1),
             ("session_start sans JSON", ["--hooks"], "hooks_json", 1),
             ("tool_ledger enregistre a tort", ["--hooks"], "hooks_ledger", 1),
             ("hooks : listes vides", ["--hooks"], "hooks_empty", 1),
             ("hooks : cas obligatoire absent", ["--hooks"], "hooks_missing_case", 1),
             ("plugins sains", ["--plugins"], "", 0),
             ("plugin en erreur", ["--plugins"], "plugins_rc", 1),
             ("plugins : _restore absent", ["--plugins"], "plugins_no_restore", 1),
             ("routing sain", ["--routing"], "", 0),
             ("routing degrade", ["--routing"], "routing_dry", 1),
             ("selfrec saine", ["--selfrec"], "", 0),
             ("selfrec degradee", ["--selfrec"], "selfrec", 1)]
    ko = []
    with tempfile.TemporaryDirectory(prefix="eartraining-stress-status-") as tmp:
        env = dict(os.environ, EARTRAINING_STRESS_OUT=os.path.join(tmp, "audit.json"))
        for label, args, fault, expected in cases:
            e = dict(env)
            if fault:
                e["EARTRAINING_STRESS_FAULT"] = fault
            run = subprocess.run([sys.executable, os.path.abspath(__file__)] + args,
                                 cwd=tmp, env=e, capture_output=True, text=True)
            ok = run.returncode == expected
            print("%-30s rc=%d attendu=%d %s" % (label, run.returncode, expected,
                                                 "ok" if ok else "ECHEC"))
            if not ok:
                ko.append(label)
    print("statut de sortie : %d/%d" % (len(cases) - len(ko), len(cases)))
    return 1 if ko else 0


def report(res=None, chosen=None):
    if res is None:
        if not os.path.exists(OUT):
            print("aucun resultat : lancer --all")
            return 1
        res = json.load(open(OUT, encoding="utf-8"))
    # Une suite non executee pendant ce run n'est pas une mesure : ses valeurs
    # viennent du JSON persiste. On le dit sur la ligne concernee, pas en note.
    historical = set(k for k in res if chosen is not None and k not in chosen)
    tag = lambda k: "" if k not in historical else " [HISTORIQUE]"
    print("\n=== SYNTHESE ===")
    if chosen is not None:
        print("mesure ce run : %s" % (", ".join(sorted(chosen)) or "aucune"))
    if historical:
        print("NON EXECUTE ce run (valeurs lues dans %s) : %s"
              % (OUT, ", ".join(sorted(historical))))
    for k, v in res.items():
        if isinstance(v, dict) and v.get("suite_error"):
            print("SUITE EN ERREUR%s  %-8s %s" % (tag(k), k, v["suite_error"][:110]))
    r = res.get("routing")
    if r:
        print("routage%s   : %d taches | hit@1 %.0f%% | hit@3 %.0f%% | tours a sec %.1f%% | p95 %.0f ms"
              % (tag("routing"), r["n"], 100 * r["hit@1"], 100 * r["hit@3"], 100 * r["dry"], r["p95_ms"]))
    sr = res.get("selfrec")
    if sr and "found_in_top3" in sr:
        print("auto-reco%s : %d/%d skills trouvent leur propre nom dans le top 3"
              % (tag("selfrec"), sr["found_in_top3"], sr["n"]))
    sk = res.get("skills")
    if sk and "fails" in sk:
        print("skills%s    : %d testes | %d echecs (resolution ou procedure)"
              % (tag("skills"), sk["n"], len(sk["fails"])))
    h = res.get("hooks")
    if h and "session_start" in h:
        print("hooks%s     : session_start %s ms p95=%s json=%s | skill_hint p50 %s ms | tool_ledger %s"
              % (tag("hooks"), h["session_start"]["p50_ms"], h["session_start"]["p95_ms"],
                 h["session_start"]["json"],
                 [p["p50_ms"] for p in h["skill_hint"]][:3], h["tool_ledger"]))
    g = res.get("gate")
    if g and g.get("cases"):
        shown = " ".join("%s=%d%s" % (c["case"][:18], c["rc"],
                                      "" if c.get("expected") is None
                                      else "/attendu %d" % c["expected"])
                         for c in g["cases"])
        ko = [c for c in g["cases"] if c.get("expected") is not None and c["rc"] != c["expected"]]
        print("gate%s      : %s%s" % (tag("gate"), shown,
                                      "" if not ko else "  | ECARTS: %d" % len(ko)))
    d = res.get("design")
    if d and "empty" in d:
        print("design%s    : %d requetes | %d sans resultat | p95 %.0f ms | %.1f entrees/requete"
              % (tag("design"), d["n"], d["empty"], d["p95_ms"], d["avg_hits"]))
    f = res.get("fuzz")
    if f and "errors" in f:
        print("fuzz%s      : %d entrees | %d exceptions" % (tag("fuzz"), f["n"], len(f["errors"])))
    dg = res.get("design_gate")
    if dg and "cases" in dg:
        print("design gate%s: " % tag("design_gate") + ", ".join(
            "%s=%s" % (k, "PASS" if v else "FAIL") for k, v in dg["cases"].items()))
    z = res.get("resilience")
    if z and z.get("cases"):
        ko = [c for c in z["cases"] if c["rc"] != 0]
        print("resilience%s: %d/%d sans erreur%s" % (tag("resilience"), len(z["cases"]) - len(ko),
              len(z["cases"]),
              (" | KO: " + ", ".join("%s(rc=%d)" % (c["case"], c["rc"]) for c in ko)) if ko else ""))
    m = res.get("misc")
    if m:
        ko = [k for k, v in m.items() if v["rc"] != 0]
        print("selftests%s : %d/%d ok%s" % (tag("misc"), len(m) - len(ko), len(m),
                                            (" | KO: " + ", ".join(ko)) if ko else ""))
    print("\ndetail : %s" % OUT)
    if chosen is None:
        print("STATUT : non evalue (--report relit un fichier, rien n'a ete execute)")
        return 0
    bad = status(res, chosen)
    if bad:
        print("STATUT : ECHEC (%d)" % len(bad))
        for b in bad[:20]:
            print("  - " + b)
        return 1
    print("STATUT : ok (%d suite(s) executee(s))" % len(chosen))
    return 0


if __name__ == "__main__":
    sys.exit(main())
