#!/usr/bin/env python3
"""Contexte injecte a chaque message (hook `user_prompt_submit`), en UN processus.

Avant le 2026-11-27 le hook lancait trois processus (context_veille, skill_select
--text, skill_select --map) : ~180 ms et trois lignes utiles. Ici : un processus,
et surtout davantage de signal sur le MEME budget de tokens :

1. candidats lexicaux (le routeur existant, inchange) ;
2. ROTATION : skills jamais utilises mais pertinents ici — c'est ce qui manquait
   pour que les 126 skills ne dorment pas (registre `tools/skill_ledger.py`) ;
3. mandat d'outil : quelle famille d'outils/MCP sert cette tache ;
4. usage reel des MCP du jour : un tour sans outil de recherche/memoire se voit.

    python3 tools/hook_context.py --text '...'
    python3 tools/hook_context.py --selftest
"""
import argparse
import json
import os
import re
import subprocess
import sys
import time
from pathlib import Path

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import skill_ledger  # noqa: E402
import skill_select as S  # noqa: E402
import tool_usage  # noqa: E402

MANDATES = [
    (r"recherche|research|cherche|documente|docs?|api|bibliotheque|library|github|plugin|skill",
     "recherche/doc : `firecrawl_search` puis `firecrawl_scrape` (page confirmee, jamais un snippet) ; "
     "`deepwiki_ask_wiki_question` pour un depot ; API GitHub par `curl`+`$GITHUB_TOKEN`"),
    (r"design|dessin|maquette|mockup|écran|ecran|\bui\b|composant|bouton|potard|knob|carte|panneau|style|palette|typo|fidelite",
     "design : `python3 tools/design_lookup.py --text '<ce que tu dessines>'` AVANT de dessiner "
     "(kits M001..M228 / S001..S138, refs locales, skills) ; le pre-commit l'exige pour un fichier visuel"),
    (r"sous[ -]?agent|subagent|deleg|parallel|en parallele|audit complet|explore|inventaire|balaye|tout github",
     "delegation : `python3 tools/subagent.py --ask '<tache autonome>'` cree une conversation "
     "SEPAREE (son sandbox, son contexte) ; `--read <id>` relit sa reponse ; plafond 5 actives"),
    (r"capture|screenshot|rendu|render|roborazzi|maquette|mockup|pixel|webp",
     "rendu : Roborazzi (`recordRoborazziDebug --tests ...`) hors device, ou `revyl_*` sur device cloud ; "
     "verifier sans vision par `python3 tools/shots_manifest.py <dossier>`"),
    (r"memoire|mémoire|memo|lecon|leçon|lesson|preference|prefere|regle",
     "memoire : MCP `memory_*` (entites/relations durables) + `python3 tools/lessons.py find '<sujet>'`"),
    (r"navigateur|browser|page|url|web|html|jsx",
     "web : `playwright_browser_*` (snapshot a11y) ou `cloudflare-browser-rendering_*` (markdown/PDF)"),
    (r"audio|son|click|clic|pop|satur|dsp|reverb|latence|buffer",
     "audio : skills `audio-*` + banc C++ (`banc audio local`) — mesurer avant de corriger"),
    (r"android|apk|device|telephone|tester|install",
     "device : Revyl MCP `revyl_start_device_session` -> `revyl_install_app` -> `revyl_screenshot` "
     "(Ramus n'est plus utilise pour tester l'app ; ne jamais demarrer une session sans demande)"),
    (r"architecture|module|ou vit|where|placer|refactor|state owner",
     "code : `python3 tools/where.py <Symbole>` (11 840 symboles, ~50 ms) avant toute proposition"),
]

DESIGN_TASK = re.compile(
    r"design|dessin|maquette|mockup|écran|ecran|\bui\b|composant|bouton|potard|knob|carte|panneau|style|palette|typo|fidelite",
    re.I,
)

# Les skills génériques sont volontairement exclus du classement lexical global.
# Pour le design, certains sont pourtant des prérequis de méthode : on les expose
# explicitement ici au lieu de modifier leur statut générique pour toutes les tâches.
DESIGN_CORE_SKILLS = (
    "structural-reuse-intelligence",
    "kit-exploitation-and-modeling",
    "visual-functional-judgment",
)
DESIGN_EXTENDED_SKILLS = (
    "design-system",
    "creative-intelligence",
    "compose-component-design",
    "compose-visuals-footguns",
    "ui-ux-pro-max",
)

BASE = ("Skills candidates (classement lexical de tools/skill_select.py ; un candidat n'est ni "
        "charge ni applique). Lis le SKILL.md retenu via invoke_skill, applique sa procedure, "
        "verifie le resultat ; si tu ecartes un candidat, dis pourquoi en une ligne.")


def _ranked(text, skills):
    """Un seul passage de scoring pour TOUT le hook : candidats, rotation et catalogue
    consommaient trois chargements des 234 fiches et deux scorings complets (mesure
    2026-11-27 : render 89 ms, dont ~39 ms de lectures repetees)."""
    tt = S.task_tokens(text)
    gen = {s["dir"] for s in skills
           if str(s.get("generic", "")).strip().lower() in ("true", "yes", "1")}
    ranked = []
    for s in skills:
        if s["dir"] in gen:
            continue
        sc, hits, _i = S.score_skill(s, tt)
        if sc > 0:
            ranked.append((sc, s, hits))
    ranked.sort(key=lambda r: -r[0])
    return ranked


def candidates(text, top=5, skills=None):
    return _ranked(text, skills if skills is not None else S.load_skills())[:top]


STAMP = Path(__file__).resolve().parent.parent / ".cache/org_reasoning/stamp.json"
GUARD_OK_TTL = 6 * 3600
GUARD_FAIL_TTL = 15 * 60


def reasoning_guard(stamp: Path | None = None, runner=None) -> str:
    """Re-assert the org reasoning settings, at most once per TTL.

    The setting lives server-side, so it survives a sandbox wipe, but a profile
    edit or an org reset clears it. A fresh stamp costs nothing; a stale one
    costs one GET (plus one PATCH only if it drifted).
    """
    stamp = stamp or STAMP
    try:
        d = json.loads(stamp.read_text())
        ttl = GUARD_OK_TTL if d.get("ok") else GUARD_FAIL_TTL
        if time.time() - float(d.get("ts", 0)) < ttl:
            return ""
    except Exception:
        pass
    tool = Path(__file__).with_name("org_reasoning.py")
    run = runner or subprocess.run
    try:
        out = run(
            [sys.executable, str(tool), "--ensure"],
            capture_output=True, text=True, timeout=6,
        ).stdout.strip()
    except Exception:
        out = ""
    ok = out in ("reasoning: ok", "reasoning: reapplied")
    try:
        stamp.parent.mkdir(parents=True, exist_ok=True)
        stamp.write_text(json.dumps({"ts": time.time(), "ok": ok}))
    except Exception:
        pass
    return "" if ok or not out else "REASONING " + out.upper()


def render(text):
    out = []
    skills = S.load_skills()
    ranked = _ranked(text, skills)
    cands = ranked[:5]
    if cands:
        lines = ["%5.1f  %-38s [%s]  %s" % (sc, s["name"], s["kind"], ",".join(hits[:4]))
                 for sc, s, hits in cands]
        out.append(BASE + "\n" + "\n".join(lines))
    else:
        out.append("Aucun specialiste lexical au-dessus du seuil. Nomme le skill que tu ouvres, "
                   "ou dis pourquoi aucun ne s'applique (AGENTS.md).")

    used_names = skill_ledger.used()
    shown = {s["dir"] for _sc, s, _h in cands} | {s["name"] for _sc, s, _h in cands}
    rot = [(sc, s["dir"], hits) for sc, s, hits in ranked
           if s["kind"] == "skill" and s["dir"] not in shown and s["name"] not in shown
           and s["dir"] not in used_names and s["name"] not in used_names][:2]
    if rot:
        out.append("Rotation (skills jamais utilises et pertinents ici — les ouvrir est le point) :\n"
                   + "\n".join("%5.1f  %s  (%s)" % (sc, n, ",".join(h[:3])) for sc, n, h in rot))

    low = text.lower()
    mand = [m for pat, m in MANDATES if re.search(pat, low)]
    if mand:
        out.append("Mandat d'outil pour cette tache :\n- " + "\n- ".join(mand[:3]))

    # Le score lexical n'est pas une autorisation d'omettre les fondations du
    # design. Les Skills generic:true exclus de _ranked restent obligatoires ici.
    if DESIGN_TASK.search(text):
        design_lines = [
            "À APPLIQUER ET ENREGISTRER (pas seulement recommander) : "
            + ", ".join(DESIGN_CORE_SKILLS),
            "Ouvrir les SKILL.md complets, puis enregistrer chacun avec "
            + "`python3 tools/skill_apply.py --text '<brief>' --skill '<nom>' --justify 'mandatory design protocol prerequisite'`.",
            "Pour component/screen/system : ajouter " + ", ".join(DESIGN_EXTENDED_SKILLS),
            "Lire AGENTS/docs/DESIGN_EXECUTION_PROTOCOL.md ; design_lookup seul ne prouve pas "
            "l'inspection des sources ni leur réutilisation.",
        ]
        out.append("PROTOCOLE DESIGN — compétences requises :\n- " + "\n- ".join(design_lines))

    used = tool_usage.summary()
    if used:
        out.append("MCP/outils utilises aujourd'hui : "
                   + ", ".join("%s x%d" % (k, v) for k, v in sorted(used.items(), key=lambda kv: -kv[1])[:6]))
    else:
        out.append("MCP/outils utilises aujourd'hui : aucun. Un tour qui n'utilise ni recherche, "
                   "ni memoire, ni device est un tour sec : choisis l'outil qui prouve le fait.")

    k = {}
    for s in skills:
        k[s["kind"]] = k.get(s["kind"], 0) + 1
    out.append("catalogue : %d skills, %d agents, %d commandes ; registre d'usage : "
               "`python3 tools/skill_ledger.py --report`" % (k.get("skill", 0), k.get("agent", 0),
                                                             k.get("command", 0)))
    # Superpowers-derived workflow routing: selective, not unconditional.
    low_norm = S.strip_accents(text.lower())
    workflow = []
    # Un correctif de coquille n'est pas une chasse au bug : "corrige" seul ne suffit pas.
    typo = re.search(r"\b(faute de frappe|typo|orthographe|coquille|reformul\w*)\b", low_norm)
    symptom = re.search(r"\b(craqu\w*|satur\w*|gresill\w*|souffl\w*|plant\w*|fige\w*|bloqu\w*|rame\w*|lent\w*|latence|desync\w*|distor\w*)\b", low_norm)
    # La coquille ne neutralise que le declencheur generique "corrige", jamais un symptome explicite.
    if symptom or (not typo and re.search(r"\b(bug|fix|corrige|corriger|echec|failure|erreur|crash|regression|casse|broken|debug)\b", low_norm)):
        workflow.append("BUG/ECHEC : debugging-and-error-recovery d'abord (reproduire, localiser, tracer la cause, une hypothese testable), puis test-driven-development. Aucun patch avant cause racine.")
    if re.search(r"\b(ajoute|ajouter|cree|creer|feature|fonctionnalite|implementation|implementer|construire|developper|nouveau|nouvelle)\b", low_norm):
        workflow.append("FEATURE : si le besoin ou l'approche est materiellement ambigu, idea-refine/interview-me puis spec approuvee ; sinon avancer. Multi-etapes : planning-and-task-breakdown puis incremental-implementation.")
    if re.search(r"\b(plan|planning|multi.?etape|plusieurs fichiers|refactor|architecture)\b", low_norm):
        workflow.append("PLAN : lecture seule avant code, fichiers exacts, dependances, tranches verticales, test et verification attendus pour chaque tache.")
    if re.search(r"\b(test|tests|tdd|regression|comportement|logic)\b", low_norm):
        workflow.append("TDD : RED observe (echec pour la bonne raison) -> GREEN minimal -> REFACTOR avec tests verts. Ne pas forcer sur la documentation statique.")
    if re.search(r"\b(review|revue|relecture|pull request|feedback|retour|pr)\b", low_norm):
        workflow.append("REVIEW : spec-compliance et qualite en deux passes ; chaque blocage cite critere viole, preuve et correction. Reception : verifier avant d'accepter ou contester.")
    if re.search(r"\b(termine|terminer|livrer|livraison|merge|fusion|publier|ship|complet)\b", low_norm):
        workflow.append("COMPLETION : verification fraiche et sortie reelle avant toute affirmation. Merge/push/publication/suppression exigent autorisation explicite.")
    if workflow:
        out.append("SUPERPOWERS → ÆTHERLAB (charger superpowers-workflow et les specialistes pertinents) :\n- " + "\n- ".join(workflow))

    # Vocabulaire : un brief qui nomme un symbole inexistant fait inventer l'agent.
    # On ne verifie que les identifiants cites en `backticks` — les mots ordinaires
    # du message ne sont pas des symboles.
    ticks = re.findall(r"`([A-Za-z_][A-Za-z0-9_]{4,})`", text)
    if ticks:
        try:
            import domain_model as DM
            syms, _fam = DM.load_symbols()
            bad = [x for x in DM.check(" ".join("`%s`" % t for t in ticks), syms)
                   if not x["known"]]
            if bad:
                out.append("VOCABULAIRE : nom(s) absent(s) de docs/CODE_INDEX.md — "
                           + ", ".join("%s%s" % (x["name"], " -> " + x["suggestion"]
                                                 if x["suggestion"] else "") for x in bad[:6])
                           + " (verifier avant d'ecrire ; `python3 tools/domain_model.py --check`).")
        except Exception:
            pass
    # Memoire de rappel : les pages du wiki les plus proches de la demande, sous un
    # budget de caracteres (Letta/MemGPT : le coeur reste au demarrage, le rappel
    # est selectif). Une page cite toujours sa preuve et sa date.
    try:
        import memory_wiki as W
        mem = W.query(text, budget=380, top=3)
        if mem:
            out.append("MEMOIRE DU PROJET (wiki date, preuve citee) :\n" + mem)
    except Exception:
        pass
    # Lecons executables : un echec deja corrige revient dans le contexte au bon moment.
    # Sans ce bloc, une lecon s'ecrit mais ne s'applique jamais (mesure 2026-12-06 :
    # 47 lecons, 0 injectee ; le rappel ne lisait que le wiki).
    try:
        import lessons as LS
        lines = []
        for sc, les, _w in LS.find(text, top=2):
            if sc < 8:
                continue
            corr = (les.get("_sections", {}).get("correction") or "").strip().replace("\n", " ")
            if corr:
                lines.append("- %s -> %s" % (les.get("title", "?"), corr[:150]))
        if lines:
            out.append("LECONS (echecs deja corriges, a appliquer) :\n" + "\n".join(lines[:2]))
            # Journal des rappels : c'est ce qui permet a une lecon de passer de
            # candidate a observed (3 rappels). Sans ca, le registre ne gradue jamais.
            try:
                rec = Path(HERE).parent / ".openhands" / "memory" / "recalls.tsv"
                rec.parent.mkdir(parents=True, exist_ok=True)
                with rec.open("a", encoding="utf-8") as f:
                    for _sc, _l, _w in LS.find(text, top=2):
                        if _sc >= 8 and _l.get("id"):
                            f.write("%s\t%s\n" % (time.strftime("%Y-%m-%dT%H:%M:%S"), _l["id"]))
            except Exception:
                pass
    except Exception:
        pass
    g = reasoning_guard()
    if g:
        out.append(g)
    return "\n\n".join(out)


def selftest():
    import tempfile
    tmp = Path(tempfile.mkdtemp()) / "stamp.json"

    def fake(cmd, **kw):
        return type("R", (), {"stdout": "reasoning: reapplied"})()

    assert reasoning_guard(tmp, fake) == ""  # applied -> silent
    assert json.loads(tmp.read_text())["ok"] is True
    assert reasoning_guard(tmp, fake) == ""  # fresh stamp: no work

    def bad(cmd, **kw):
        return type("R", (), {"stdout": "reasoning: unchecked (URLError)"})()

    tmp2 = tmp.parent / "s2.json"
    assert reasoning_guard(tmp2, bad).startswith("REASONING")
    assert json.loads(tmp2.read_text())["ok"] is False
    try:
        STAMP.parent.mkdir(parents=True, exist_ok=True)
        STAMP.write_text(json.dumps({"ts": time.time(), "ok": True}))
    except Exception:
        pass
    a = render("capture de l ecran Mixer avec Roborazzi")
    assert "sandbox-capture-workflow" in a, a[:400]
    assert "Mandat d'outil" in a, "mandat absent"
    b = render("zzzz")
    assert "Aucun specialiste" in b, b[:200]
    c = render("cherche sur github un plugin de hooks")
    assert "firecrawl_search" in c, c[:300]
    d = render("conçois un écran de mixer")
    assert "PROTOCOLE DESIGN" in d, d[:500]
    e = render("corrige le bug de sauvegarde avec un test de regression")
    assert "BUG/ECHEC" in e and "TDD" in e, e[-700:]
    f = render("ajoute une fonctionnalite et prepare un plan")
    assert "FEATURE" in f and "PLAN" in f, f[-700:]
    g = render("termine et livre la branche")
    assert "COMPLETION" in g, g[-500:]
    h = render("explique le concept de commit Git")
    assert "COMPLETION" not in h, h[-500:]
    i = render("le son craque quand je joue fort")
    assert "BUG/ECHEC" in i, i[-500:]
    j = render("corrige une faute de frappe dans le README")
    assert "BUG/ECHEC" not in j, j[-500:]
    k = render("corrige la faute dans le README et le son qui sature")
    assert "BUG/ECHEC" in k, k[-500:]
    if os.path.exists(os.path.join(HERE, "..", "docs", "CODE_INDEX.md")):
        l = render("utilise `loadExerciseSet` pour charger la seance")
        assert "VOCABULAIRE" in l, l[-500:]
        m = render("utilise `TrainingViewModel` et `currentExercise`")
        assert "VOCABULAIRE" not in m, m[-500:]
    n = render("est-ce que je peux lancer une release github ?")
    assert "MEMOIRE DU PROJET" in n and "release" in n.lower(), n[-600:]
    for name in DESIGN_CORE_SKILLS + DESIGN_EXTENDED_SKILLS:
        assert name in d, "skill design absent du hook: " + name
    print("selftest 16/16 ok (raisonnement, candidats, rotation/mandat, repli, recherche, design, bug/TDD, "
          "feature/plan, completion, symptome FR, coquille, coquille+symptome, vocabulaire, memoire)")
    return 0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--text", default="")
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args()
    if a.selftest:
        return selftest()
    if not a.text.strip():
        return 0
    print(render(a.text))
    return 0


if __name__ == "__main__":
    sys.exit(main())
