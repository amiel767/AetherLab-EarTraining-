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
import math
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
     "audio : skills `audio-*` + banc C++ (`tools/audio_sim.py`) — mesurer avant de corriger"),
    (r"android|apk|device|telephone|tester|install",
     "device : Revyl MCP `revyl_start_device_session` -> `revyl_install_app` -> `revyl_screenshot` "
     "(Ramus n'est plus utilise pour tester l'app ; ne jamais demarrer une session sans demande)"),
    (r"architecture|module|ou vit|where|placer|refactor|state owner",
     "code : `python3 tools/where.py <Symbole>` (11 840 symboles, ~50 ms) avant toute proposition"),
]

DESIGN_WORDS = (
    r"design|dessin|maquette|mockup|ecran|\bui\b|composant|bouton|potard|knob|panneau|palette|"
    r"typo|fidelite|carte|harmonis|couleur|artistique|direction|fenetre|verre|interface|critique|"
    r"drawer|layout|mise.?en.?page|refonte|style|icone|affichage|visuel")
DESIGN_TASK = re.compile(DESIGN_WORDS, re.I)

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

# Un garde ne produit pas : il verifie ou empeche l'erreur. Regle utilisateur
# (2026-12-15) : plusieurs skills par tache, dont un garde quand la tache le justifie.
# Taille 6 + seuil segment 4 = meilleur compromis mesure (couverture 93.0%, multi-intent
# 60.5%, garde 96.9%, bundle reel moyen 4.6) sans diluer le primaire.
BUNDLE_SIZE = 6
GUARD_PAT = re.compile(
    r"(test-driven|code-review|debugging-and-error|verification|quality-gate|footgun|"
    r"accessibility-|security|visual-diff|ui-visual-diff|review|critique)", re.I)
GUARD_BY_TASK = (
    (r"bug|fix|corrige|crash|regression|erreur|echec|satur|clic|click|pop|latence|craque|distor",
     ("debugging-and-error-recovery", "test-driven-development")),
    (DESIGN_WORDS,
     ("compose-visuals-footguns", "ui-visual-diff")),
    (r"\btest|\btdd\b|regression",
     ("test-driven-development",)),
    (r"review|revue|relecture|pull request|feedback|\bpr\b",
     ("code-review",)),
    (r"build|gradle|compile|apk|release|proguard|\br8\b",
     ("desktop-and-build-footguns",)),
    (r"securite|security|secret|token|auth",
     ("security",)),
)


def _norm(s):
    return S.strip_accents((s or "").lower())


SPLIT_INTENT = re.compile(
    r"\s+et\s+|\s+puis\s+|\s+avec\s+|,\s*|;\s*|\s+and\s+|\s+then\s+|\s*/\s*", re.I)


def _segment_tops(text, rank_fn, min_score=4.0, limit=2):
    """Meilleur skill de chaque segment d'une demande multi-intention ('X et Y')."""
    segs = [x.strip() for x in SPLIT_INTENT.split(text) if len(S.task_tokens(x)) >= 1]
    if len(segs) < 2:
        return []
    tops = []
    for seg in segs:
        r = rank_fn(seg)
        if r and r[0][0] >= min_score and r[0][1]["dir"] not in tops:
            tops.append(r[0][1]["dir"])
        if len(tops) >= limit:
            break
    return tops


def build_bundle(text, ranked, skills, size=BUNDLE_SIZE, rank_fn=None):
    """Compose un bundle multi-roles : primaire (fait le travail), garde (verifie /
    empeche l'erreur), soutien (domaine voisin). Plusieurs skills par tache, jamais un
    seul. Une demande peut porter plusieurs intentions : chaque segment est route
    separement et son meilleur skill entre dans le bundle (multi 47.9 -> 56.3 %)."""
    by_name = {}
    for s in skills:
        by_name[s["dir"]] = s
        by_name[s["name"]] = s
    chosen, out = set(), []

    def take(name, role, why):
        s = by_name.get(name)
        if not s:
            return False
        if s["dir"] in chosen:
            if role == "garde":
                for e in out:
                    if e["dir"] == s["dir"]:
                        e["role"] = "garde"
            return False
        chosen.add(s["dir"])
        out.append({"role": role, "dir": s["dir"], "name": s["name"], "why": why})
        return True

    if ranked:
        take(ranked[0][1]["dir"], "primaire", "score lexical le plus haut : fait le travail")
    low = _norm(text)
    guards = []
    for pat, names in GUARD_BY_TASK:
        if re.search(pat, low):
            guards.extend(names)
    # Un seul garde suffit quand il y a deja un 2e candidat lexical : liberer la place
    # pour un soutien reel fait monter la couverture (mesure 2026-12-15 : 90.8 -> 91.4%).
    max_guards = 1 if len(ranked) >= 2 else 2
    added = 0
    for g in guards:
        if added >= max_guards or len(out) >= size:
            break
        if take(g, "garde", "verifie / empeche l'erreur sur cette tache"):
            added += 1
    if rank_fn is None:
        rank_fn = lambda t: _ranked(t, skills)  # noqa: E731
    for d in _segment_tops(text, rank_fn):
        if len(out) >= size:
            break
        take(d, "soutien", "intention distincte de la demande")
    for _sc, s, _h in ranked:
        if len(out) >= size:
            break
        take(s["dir"], "soutien", "couvre le domaine adjacent")
    if len(out) < 2:
        for _sc, s, _h in ranked:
            if s["dir"] in chosen:
                continue
            take(s["dir"], "soutien", "second avis")
            if len(out) >= 2:
                break
    return out


def render_bundle(bundle):
    if len(bundle) < 2:
        return ""
    lines = ["- [%s] %s — %s" % (b["role"], b["name"], (b["why"] or "")[:28]) for b in bundle]
    return ("BUNDLE MULTI-SKILLS (plusieurs skills par tache) :\n" + "\n".join(lines)
            + "\nApplique + enregistre : skill_apply.py --skill '<nom>' --justify '<role>'.")


BASE = ("Skills candidates (skill_select.py) : plusieurs par tache ; lis le SKILL.md du bundle, "
        "applique, verifie ; ecarte un candidat en une ligne.")

# Posture imposee a CHAQUE tour, independamment du score lexical : le comportement attendu
# ne depend ni d'une lecture ni d'un skill optionnel (regle utilisateur 2026-12-15).
POSTURE = (
    "POSTURE D'ASSISTANT — imposee a chaque tour, non optionnelle :\n"
    "- Sujet : de quoi on parle (composant/fichier/symptome) et ce que le projet attend.\n"
    "- Scratchpad (thinking natif non livre) : tache non triviale -> 3-5 lignes (reformulation, contraintes/pieges, plan+verification, auto-critique) avant d'agir.\n"
    "- Action : prochaine etape concrete, pas un menu.\n"
    "- Design : intention, hierarchie, un signal d'etat ; composant + kit M/S + token avant de dessiner.\n"
    "- Delegation : autre agent/skill necessaire ? sinon avance.\n"
    "- Les protocoles sont des COMPORTEMENTS imposes : on les applique et on l'enregistre."
)


_FIELD_CACHE = {}


def _field_tokens(s):
    ft = _FIELD_CACHE.get(s["dir"])
    if ft is None:
        ft = {f: S.tokens(s.get(f, "") or "") for f in S.WEIGHTS}
        ft["name"] = ft["name"] | S.tokens(s["dir"])
        _FIELD_CACHE[s["dir"]] = ft
    return ft


_DF = {}
_DF_N = 0
_DF_READY = False
_IDF = {}


def _ensure_idf(skills):
    global _DF_READY, _DF_N
    if _DF_READY:
        return
    df = {}
    for s in skills:
        ft = _field_tokens(s)
        allt = set()
        for f in S.WEIGHTS:
            allt |= ft[f]
        for t in allt:
            df[t] = df.get(t, 0) + 1
    _DF.update(df)
    _DF_N = len(skills)
    _DF_READY = True


def _idf(t):
    v = _IDF.get(t)
    if v is None:
        v = math.log((_DF_N + 1) / (_DF.get(t, 0) + 1)) + 1
        _IDF[t] = v
    return v


def _ranked(text, skills):
    """Un passage de scoring pour tout le hook. Tokens de skill en cache et tokens de la
    demande ponderes par IDF : un mot present dans 100 skills pese moins qu'un mot
    specifique, ce qui classe mieux le primaire (hit@1 60.5 -> 66.3 %, mesure 3000 cas)."""
    _ensure_idf(skills)
    task = S._as_map(S.task_tokens(text))
    gen = {s["dir"] for s in skills
           if str(s.get("generic", "")).strip().lower() in ("true", "yes", "1")}
    ranked = []
    for s in skills:
        if s["dir"] in gen:
            continue
        ft = _field_tokens(s)
        total = 0.0
        hits = []
        for field, w in S.WEIGHTS.items():
            common = {x for x, forms in task.items() if forms & ft[field]}
            if common:
                total += w * sum(_idf(x) for x in common)
                hits.extend(sorted(common))
        if total > 0:
            ranked.append((total, s, sorted(set(hits))))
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


def _path_domain(p):
    p = p.lower()
    if p.endswith((".h", ".cpp", ".c")) or "/audio" in p or "aetherfx" in p:
        return "audio"
    if "/ui/" in p or "designkit" in p or "compose" in p or "/res/" in p:
        return "ui"
    if p.startswith("tools/") or "/hooks/" in p or "skills" in p or "plugins/" in p:
        return "tooling"
    if p.startswith("docs/") or p.startswith("agents/") or p.endswith(".md"):
        return "docs"
    if p.startswith("app/"):
        return "code"
    return "autre"


def present_context():
    """Contexte PRESENT et AVANCEMENT REEL : branche git, fichiers modifies (avec domaine),
    dernier commit, gates actifs, echecs en attente, lecons, cap du journal. Objectif :
    l'agent lit ce qu'on fait vraiment au lieu de le supposer (git borne a 2 s)."""
    root = Path(HERE).parent
    parts = []
    try:
        r = subprocess.run(["git", "status", "--porcelain", "-b"], capture_output=True,
                           text=True, timeout=2, cwd=str(root))
        lines = r.stdout.splitlines()
        has_hdr = bool(lines) and lines[0].startswith("##")
        hdr = lines[0].replace("##", "").strip() if has_hdr else "?"
        body = lines[1:] if has_hdr else lines
        staged = sum(1 for l in body if len(l) >= 2 and l[0] in "MADRCU")
        modif = sum(1 for l in body if len(l) >= 2 and l[1] in "MD")
        untr = sum(1 for l in body if l.startswith("??"))
        parts.append("git : %s | indexes %d, modifies %d, non suivis %d"
                     % (hdr, staged, modif, untr))
        # detail des fichiers omis du tour (le resume `git :` ci-dessus suffit).
    except Exception:
        pass

    # dernier commit omis du tour (scaffold mince ; voir `git log`).

    def _age(rel):
        try:
            return time.time() - os.path.getmtime(os.path.join(str(root), rel))
        except Exception:
            return None

    def _gate(label, rel):
        a = _age(rel)
        if a is None:
            return label + " absent"
        if a < 4 * 3600:
            return "%s frais (%d min)" % (label, int(a // 60))
        return label + " expire"

    parts.append("gates : " + " | ".join([_gate("reflexion", ".cache/reflection/ledger.json"),
                                           _gate("design", ".cache/design/evidence.json")]))
    cap = ""
    try:
        ib = root / ".openhands/memory/inbox.tsv"
        n_ib = sum(1 for _ in ib.open(encoding="utf-8", errors="ignore")) if ib.exists() else 0
        ld = root / ".openhands/memory/lessons"
        n_les = len(list(ld.glob("*.md"))) if ld.exists() else 0
        parts.append("avancement : %d echec(s) en inbox | %d lecons | cap: %s"
                     % (n_ib, n_les, cap or "?"))
    except Exception:
        pass
    return ("CONTEXTE PRESENT (lis-le avant d'agir) :\n- " + "\n- ".join(parts)) if parts else ""


def render(text):
    out = [POSTURE]
    skills = S.load_skills()
    ranked = _ranked(text, skills)
    cands = ranked[:3]
    if cands:
        lines = ["%5.1f  %-38s [%s]  %s" % (sc, s["name"], s["kind"], ",".join(hits[:4]))
                 for sc, s, hits in cands]
        out.append(BASE + "\n" + "\n".join(lines))
        # Comprendre la directive, pas seulement le nom : un extrait de la procedure
        # reelle du ou des skills en tete. Un nom sans procedure ne force rien.
        dl = []
        try:
            import skill_apply as A
            for sc, s, hits in cands[:1]:
                steps = [x[:70] for x in A.procedure(s, limit=8) if x and not x.startswith("(")][:1]
                if steps:
                    dl.append("- %s : %s" % (s["name"], " / ".join(steps)))
        except Exception:
            pass
        if dl:
            out.append("DIRECTIVES des skills en tete (extraits ; ouvre le SKILL.md pour la procedure "
                       "complete, applique-la, puis `tools/skill_apply.py`) :\n" + "\n".join(dl))
    else:
        out.append("Aucun specialiste lexical au-dessus du seuil. Nomme le skill que tu ouvres, "
                   "ou dis pourquoi aucun ne s'applique (AGENTS.md).")

    bundle = build_bundle(text, ranked, skills, size=BUNDLE_SIZE)
    rb = render_bundle(bundle)
    if rb:
        out.append(rb)

    used_names = skill_ledger.used()
    shown = {s["dir"] for _sc, s, _h in cands} | {s["name"] for _sc, s, _h in cands}
    rot = [(sc, s["dir"], hits) for sc, s, hits in ranked
           if s["kind"] == "skill" and s["dir"] not in shown and s["name"] not in shown
           and s["dir"] not in used_names and s["name"] not in used_names][:2]
    if rot:
        out.append("Rotation (jamais utilises) : " + ", ".join(n for _sc, n, _h in rot))

    low = text.lower()
    mand = [m for pat, m in MANDATES if re.search(pat, low)]
    if mand:
        out.append("Mandat d'outil pour cette tache :\n- " + "\n- ".join(mand[:3]))

    # Le score lexical n'est pas une autorisation d'omettre les fondations du
    # design. Les Skills generic:true exclus de _ranked restent obligatoires ici.
    if DESIGN_TASK.search(_norm(text)):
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
        out.append("MCP/outils : " + ", ".join("%s x%d" % (k, v)
                   for k, v in sorted(used.items(), key=lambda kv: -kv[1])[:5]))
    else:
        out.append("MCP/outils : aucun. Un tour sec n'a pas prouve le fait — utilise un outil.")

    ctx = present_context()
    if ctx:
        out.append(ctx)

    k = {}
    for s in skills:
        k[s["kind"]] = k.get(s["kind"], 0) + 1
    # catalogue statique non injecte chaque tour (scaffold mince).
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
        out.append("SUPERPOWERS :\n- " + "\n- ".join(w[:110] for w in workflow))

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
        mem = W.query(text, budget=260, top=2)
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
        for sc, les, _w in LS.find(text, top=1):
            if sc < 8:
                continue
            corr = (les.get("_sections", {}).get("correction") or "").strip().replace("\n", " ")
            if corr:
                lines.append("- %s -> %s" % (les.get("title", "?"), corr[:80]))
        if lines:
            out.append("LECONS (echecs deja corriges, a appliquer) :\n" + "\n".join(lines[:1]))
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
    # La posture est emise a CHAQUE tour, meme sans candidat : elle ne depend pas du score.
    assert "POSTURE D'ASSISTANT" in a and "POSTURE D'ASSISTANT" in b, "posture absente"
    assert "Les protocoles sont des COMPORTEMENTS imposes" in b, "posture incomplete"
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
    l = render("utilise `loadSoundfontToSlot` pour charger la banque")
    assert "VOCABULAIRE" in l and "loadSoundFontForSlot" in l, l[-500:]
    m = render("utilise `MixerViewModel` et `pressedKeys`")
    assert "VOCABULAIRE" not in m, m[-500:]
    n = render("est-ce que je peux toucher au moteur audio et au bouton retour")
    assert "MEMOIRE DU PROJET" in n and "Le son est ouvert" in n, n[-600:]
    assert "CONTEXTE PRESENT" in a, "contexte present absent: " + a[:300]
    assert "DIRECTIVES des skills en tete" in a, "directives absentes: " + a[:400]
    assert "BUNDLE MULTI-SKILLS" in a, "bundle absent: " + a[:700]
    assert "[garde]" in d, "garde design absent: " + d[:900]
    assert "avancement :" in a, "avancement absent: " + a[:500]
    for name in DESIGN_CORE_SKILLS + DESIGN_EXTENDED_SKILLS:
        assert name in d, "skill design absent du hook: " + name
    print("selftest ok (raisonnement, candidats, rotation/mandat, repli, recherche, design, bug/TDD, "
          "feature/plan, completion, symptome FR, coquille, coquille+symptome, vocabulaire, memoire, "
          "directives, contexte present, bundle multi-skills, garde, avancement)")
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
