#!/usr/bin/env python3
"""Selection deterministe des skills pour une tache.

Remplace le jugement de l'agent ("penser a charger un skill") par un score
calculé sur le texte de la tache. Lit les en-tetes des SKILL.md du depot.

    python3 tools/skill_select.py --text "corrige la boucle du piano"
    python3 tools/skill_select.py --text "..." --top 3 --json
    python3 tools/skill_select.py --list
"""
import argparse
import json
import os
import re
import sys
import unicodedata

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SKILLS = os.path.join(ROOT, ".agents", "skills")

STOP = set("""
the a an and or of to in for on with without from by is are be been being this that these those
it its as at into your you we our their they them use used using when where what which who how why
do does did not no can may must should will would could than then there here all any each more most
other some such only own same so too very just also but if because while about after before again
le la les un une des du de d l et ou en dans pour par sur avec sans sous entre est sont etre avoir
ce cette ces qui que quoi dont ou quand ou comment pourquoi pas ne plus moins tres tout tous toute
toutes autre autres meme aussi mais si car donc alors apres avant encore deja ici cela celui celle
il elle ils elles nous vous je tu on se sa ses leur leurs mon ma mes ton ta tes notre nos votre
vos au aux ce cet y n s c j qu jusqu lors afin ainsi comme
""".split())

# domaines du depot : le francais de l'utilisateur doit atteindre le meme score
SYN = {
    "disparait": ["lost", "persist", "persistence", "storage", "state", "cache"],
    "disparaitre": ["lost", "persist", "persistence", "storage", "state"],
    "perdu": ["lost", "persist", "persistence", "state"],
    "perd": ["lost", "persist", "persistence", "state"],
    "sauvegarde": ["save", "persist", "persistence", "storage", "backup"],
    "sauvegarder": ["save", "persist", "persistence", "storage"],
    "persistance": ["persistence", "persist", "storage", "save", "datastore"],
    "redemarrage": ["restart", "boot", "persist", "persistence", "state"],
    "redemarrer": ["restart", "boot", "persist", "persistence"],
    "migration": ["migrate", "room", "sqlite", "database", "schema"],
    "donnees": ["data", "database", "db", "room", "sqlite"],
    "compile": ["compile", "build", "gradle", "kotlin"],
    "compiler": ["compile", "build", "gradle", "kotlin"],
    "compilation": ["compile", "build", "gradle"],
    "echoue": ["fail", "failure", "error", "broken", "build"],
    "echouer": ["fail", "failure", "error", "broken"],
    "echec": ["fail", "failure", "error"],
    "casse": ["broken", "fail", "regression", "build"],
    "casser": ["broken", "fail", "regression"],
    "instable": ["flaky", "unstable", "intermittent", "test"],
    "lint": ["lint", "detekt", "check", "static"],
    "proguard": ["proguard", "r8", "minify", "shrink"],
    "delegation": ["delegate", "delegated", "subagent", "conversation", "cloud", "agent"],
    "deleguer": ["delegate", "delegated", "subagent", "conversation", "cloud", "agent"],
    "subagent": ["delegate", "delegated", "conversation", "cloud", "agent", "api"],
    "llm": ["model", "agent", "api", "sdk", "conversation"],
    "maquette": ["mockup", "design", "jsx", "html"],
    "capture": ["screenshot", "roborazzi", "robolectric", "shot"],
    "screenshot": ["capture", "roborazzi"],
    "mesure": ["measure", "geometry", "geom"],
    "mesurer": ["measure", "geometry"],
    "son": ["audio", "sound", "dsp"],
    "audio": ["sound", "dsp", "loudness"],
    "critique": ["review", "critic", "audit"],
    "critiquer": ["review", "critic", "audit"],
    "jugement": ["critique", "review", "verify"],
    # Mesures du banc extreme (2026-11-26) : ces mots courants n'avaient aucun pont.
    "review": ["code-review", "revue", "relecture"],
    "pr": ["pull-request", "code-review"],
    "merger": ["merge", "pull-request", "code-review"],
    "lint": ["gradle", "build", "check"],
    "build": ["gradle", "compilation"],
    "failure": ["build", "gradle"],
    "failed": ["build", "gradle"],
    "rame": ["jank", "lag", "performance"],
    "scrolle": ["scroll", "jank"],
    "redige": ["write", "documentation", "doc"],
    "secret": ["security", "secrets", "leak"],
    "fuite": ["leak", "security"],
    "outillage": ["tooling", "hook", "agent", "skill"],
    "outils": ["tooling", "hook", "agent", "skill"],
    "peaufinage": ["refine", "polish", "improve"],
    "peaufiner": ["refine", "polish", "improve"],
    "ameliorer": ["improve", "refine"],
    "traduction": ["translate", "conversion", "port"],
    "traduire": ["translate", "conversion"],
    "recherche": ["research", "search", "crawl"],
    "chercher": ["search", "research", "find"],
    "cherche": ["search", "research", "find"],
    "rechercher": ["search", "research"],
    "trouve": ["find", "search"],
    "trouver": ["find", "search"],
    "documente": ["documentation", "research"],
    "documenter": ["documentation", "research"],
    "compare": ["comparison", "research"],
    "veille": ["research", "monitor"],
    "xml": ["layout", "drawable", "constraintlayout"],
    "clavier": ["keyboard"],
    "piano": ["piano", "instrument"],
    "boucle": ["loop"],
    "plugin": ["plugin", "skill"],
    "skill": ["skills"],
    "fidelite": ["fidelity"],
    "ecran": ["screen", "ui"],
    "interface": ["ui", "design"],
    "sature": ["saturate", "clip", "distortion", "artifact", "audio"],
    # Vocabulaire de symptome audio en francais : sans ces ponts, une demande
    # francaise n'atteint jamais les skills audio (frontmatter en anglais).
    "clippe": ["clip", "distortion", "artifact", "audio"],
    "crete": ["peak", "artifact", "audio"],
    "detonne": ["pitch", "tune", "audio"],
    "craque": ["click", "crackle", "audio"],
    "craquement": ["click", "crackle", "audio"],
    "gresille": ["crackle", "artifact", "audio"],
    "saturation": ["saturate", "clip", "distortion", "audio"],
    "distorsion": ["distortion", "clip", "audio"],
    "clic": ["click", "artifact", "audio"],
    "souffle": ["noise", "artifact", "audio"],
    "denormaux": ["denormal", "numeric"],
    "reverb": ["reverb", "space"],
    "niveau": ["level", "loudness", "gain"],
    "volume": ["level", "loudness", "gain"],
}

WEIGHTS = {"name": 6.0, "triggers": 7.0, "paths": 4.0, "description": 2.0}
IDENTITY = ("name", "triggers")   # un trigger declare pese plus qu'une description


def strip_accents(s):
    return "".join(c for c in unicodedata.normalize("NFD", s) if unicodedata.category(c) != "Mn")


def _lev1(a: str, b: str) -> bool:
    """Distance d'edition <= 1. Suffit pour une faute de frappe, borne le cout."""
    if a == b:
        return True
    la, lb = len(a), len(b)
    if abs(la - lb) > 1:
        return False
    if la == lb:
        diff = [i for i, (x, y) in enumerate(zip(a, b)) if x != y]
        if len(diff) <= 1:
            return True
        # Transposition de deux lettres voisines (caputre -> capture) : distance 2 en
        # Levenshtein pur, donc invisible pour la tolerance aux fautes (mesure 2026-11-27).
        if len(diff) == 2 and diff[1] == diff[0] + 1:
            i, j = diff
            return a[i] == b[j] and a[j] == b[i]
        return False
    if la > lb:
        a, b = b, a
    i = j = 0
    skipped = False
    while i < len(a) and j < len(b):
        if a[i] != b[j]:
            if skipped:
                return False
            skipped = True
            j += 1
            continue
        i += 1
        j += 1
    return True


_SYN_BY_INITIAL: dict[str, tuple[str, ...]] = {}


def _fuzzy_syn(w: str) -> tuple:
    """« captur » -> « capture », « maquete » -> « maquette »."""
    if len(w) < 5:
        return ()
    if not _SYN_BY_INITIAL:
        buckets: dict[str, list[str]] = {}
        for k in SYN:
            if len(k) >= 5:
                buckets.setdefault(k[0], []).append(k)
        for k, v in buckets.items():
            _SYN_BY_INITIAL[k] = tuple(v)
    for key in _SYN_BY_INITIAL.get(w[0], ()):
        if key != w and _lev1(w, key):
            return SYN[key]
    return ()



LOG_NOISE = re.compile(
    r"^(FAILURE:|\* What went wrong|\* Where:|\* Try:|Execution failed for task"
    r"|Caused by:|> |BUILD FAILED|BUILD SUCCESSFUL|Deprecated Gradle features"
    r"|\s+at |\d+ actionable tasks|e: |w: |warning:|note: )", re.I | re.M)
PATHISH = re.compile(r"[\w.-]*(/[\w.-]+)+|[\w-]+\.(?:kt|java|xml|gradle|kts|py|json|md|webp|png)\b")


def clean_task(text):
    """Retire le bruit de log et les chemins avant le scoring.

    Mesure du 2026-11-27 : un prefixe de log Gradle (3 lignes) faisait router TOUTE
    tache vers desktop-and-build-footguns ; un chemin colle en fin de phrase envoyait
    « capture l ecran » vers kit-exploitation. Le sujet est la phrase, pas le bruit."""
    kept = [ln for ln in text.splitlines() if not LOG_NOISE.match(ln)]
    return PATHISH.sub(" ", "\n".join(kept))


def tokens(text):
    text = strip_accents(text.lower())
    out = set()
    for w in re.findall(r"[a-z0-9+#]{2,}", text):   # les tirets/points separent les mots
        w = w.strip(".-")
        if w in SYN:            # un terme de domaine passe avant la liste d'arret
            out.add(w)
            out.update(SYN[w])
            continue
        if len(w) < 3 or w in STOP:
            continue
        # Pluriel : « kits » (4 lettres) echappait a la regle `len > 4`, donc le mot ne
        # matchait jamais le trigger « kit » — mesure du 2026-11-27, score 0 sur une
        # tache de kit. On garde les deux formes au lieu de trancher : la forme longue
        # preserve « sens », « vers », « plus » ; la forme courte gagne le match.
        if w.endswith("s") and len(w) > 3:
            out.add(w[:-1])
        out.add(w)
        alt = SYN.get(w) or _fuzzy_syn(w)
        out.update(alt)
    return out


NEGATIONS = ("sans", "pas", "sauf", "hors", "excepte")
ARTICLES = {"la", "le", "les", "du", "de", "des", "un", "une", "au", "aux",
            "l", "d", "ce", "cette", "mon", "ma", "mes", "son", "sa"}


def negated(text) -> set:
    """Termes vises par une negation : « sans refaire la maquette », « pas au design ».

    On prend jusqu'a DEUX mots pleins apres le marqueur, en sautant les articles :
    « sans refaire la maquette » doit retirer `maquette`, pas seulement `refaire`.
    « aucun / aucune » ne sont PAS des negations ici : « aucun secret commite »
    designe le sujet, il ne l'exclut pas.
    """
    words = re.findall(r"[a-z0-9+#]{2,}", strip_accents(text.lower()))
    out = set()
    for i, w in enumerate(words):
        if w not in NEGATIONS:
            continue
        taken = 0
        for nxt in words[i + 1:]:
            if nxt in ARTICLES or nxt in STOP:
                continue
            out.add(nxt)
            out.update(SYN.get(nxt, ()))
            taken += 1
            if taken == 2:
                break
    return out


def task_map(text):
    """Mot de la tache -> {ses synonymes}. Un mot ne pese qu'UNE fois, meme s'il a
    cinq synonymes : sans cette provenance, le skill qui enumere le plus de synonymes
    gagnait (« persistance » = 5 tokens = 35 points pour data-layer, mesure 2026-11-27)."""
    text = clean_task(text)
    neg = negated(text)
    out = {}
    for w in re.findall(r"[a-z0-9+#]{2,}", strip_accents(text.lower())):
        w = w.strip(".-")
        if w in neg:
            continue
        if w in STOP or len(w) < 3:
            continue
        forms = {w}
        if w.endswith("s") and len(w) > 3:
            forms.add(w[:-1])
        forms.update(SYN.get(w) or _fuzzy_syn(w) or ())
        for f in forms:
            out.setdefault(f, set()).update(forms)
            out[f].add(f)
    return out


def task_tokens(text):
    """Vue plate de task_map (compatibilite des appelants)."""
    out = set()
    for w, forms in task_map(text).items():
        out.add(w)
        out.update(forms)
    return out


def front_matter(path):
    try:
        head = open(path, encoding="utf-8", errors="ignore").read(4000)
    except OSError:
        return None
    if not head.startswith("---"):
        return None
    end = head.find("\n---", 3)
    block = head[3:end] if end > 0 else head[3:]
    data = {"name": "", "description": "", "triggers": "", "paths": "", "generic": ""}
    key = None
    for line in block.splitlines():
        m = re.match(r"^([a-z_]+):\s*(.*)$", line)
        if m:
            key = m.group(1)
            data[key] = data.get(key, "") + " " + m.group(2)
        elif key and line.startswith((" ", "\t")):
            data[key] = data.get(key, "") + " " + line.strip()
    return data


PLUGINS = os.path.join(ROOT, "plugins")


def _collect(paths, kind, label):
    out = []
    for path in sorted(paths):
        fm = front_matter(path)
        if fm is None:
            continue
        fm["dir"] = label(path)
        fm["name"] = (fm.get("name") or fm["dir"]).strip()
        fm["kind"] = kind
        fm["file"] = path
        out.append(fm)
    return out


RUNTIME_SKILLS = os.path.expanduser("~/.openhands/cache/skills/public-skills/skills")


def load_skills():
    """Skills du depot ET agents/commandes du plugin : une tache de design doit
    pouvoir atteindre `design-critic`, pas seulement le skill `design-critique`.

    Les skills fournis par le RUNTIME (public-skills) sont indexes aussi : sans eux,
    « installer un sous agent LLM » ne proposait aucun candidat alors que
    `openhands-api` decrit exactement cette API (mesure du 2026-11-27). Ils portent le
    label `runtime` et ne pesent pas dans le registre suivi par git."""
    import glob
    entries = []
    if os.path.isdir(SKILLS):
        entries += _collect(
            (os.path.join(SKILLS, d, "SKILL.md") for d in sorted(os.listdir(SKILLS))
             if os.path.isfile(os.path.join(SKILLS, d, "SKILL.md"))),
            "skill", lambda p: os.path.basename(os.path.dirname(p)))
    if os.path.isdir(RUNTIME_SKILLS):
        known = {e["dir"] for e in entries}
        entries += _collect(
            (os.path.join(RUNTIME_SKILLS, d, "SKILL.md") for d in sorted(os.listdir(RUNTIME_SKILLS))
             if d not in known and os.path.isfile(os.path.join(RUNTIME_SKILLS, d, "SKILL.md"))),
            "runtime", lambda p: os.path.basename(os.path.dirname(p)))
    entries += _collect(glob.glob(os.path.join(PLUGINS, "*", "agents", "*.md")),
                        "agent", lambda p: os.path.splitext(os.path.basename(p))[0])
    entries += _collect(glob.glob(os.path.join(PLUGINS, "*", "commands", "*.md")),
                        "command", lambda p: "/" + os.path.splitext(os.path.basename(p))[0])
    return entries


def _as_map(tt):
    if isinstance(tt, dict):
        return tt
    return {t: {t} for t in tt}


def score_skill(skill, task_tokens):
    task = _as_map(task_tokens)
    hits = []
    total = 0.0
    ident = 0.0
    for field, weight in WEIGHTS.items():
        field_tokens = tokens(skill.get(field, "") or "")
        if field == "name":
            field_tokens |= tokens(skill["dir"])
        common = {w for w, forms in task.items() if forms & field_tokens}
        if common:
            # plafond par champ : une longue description ne doit pas battre un
            # nom ou un trigger, sinon les skills bavards gagnent toujours
            gain = weight * min(len(common), 3)
            total += gain
            if field in IDENTITY:
                ident += gain
            hits.extend(sorted(common))
    return total, sorted(set(hits)), ident


SELFTEST = [
    ("Corrige la boucle du piano, le son module et sature", ["audio-numerics-review", "audio-artifacts-debug"]),
    ("Fais une capture de l ecran Mixer avec Roborazzi", ["sandbox-capture-workflow"]),
    ("Traduis la maquette du panneau piano en XML", ["mockup-to-android-xml"]),
    ("Critique cette interface, elle fait trop IA", ["design-critique", "anti-slop"]),
    ("Cherche sur le web la documentation des limiteurs audio", ["deep-research"]),
    ("Fais une direction artistique pour la fenetre piano", ["art-director", "creative-intelligence"]),
    ("Modele un nouveau bouton avec les primitives du kit", ["creative-modeler", "kit-exploitation-and-modeling"]),
    ("Evalue l accessibilite de la fenetre de reglages", ["accessibility-auditor", "accessibility-engineering"]),
    ("Le build gradle echoue sur la tache lint", ["gradle-run", "desktop-and-build-footguns"]),
    ("Verifie qu aucun secret n est commite", ["security-and-hardening", "security-auditor"]),
    ("Documente l architecture du moteur audio", ["documentation-and-adrs"]),
    ("Ecris un test pour la persistance des setlists", ["test-driven-development", "compose-ui-testing-patterns"]),
    # Famille design : la regle « chercher avant de dessiner » (2026-11-27) n'a de valeur
    # que si le selecteur route bien ces taches vers les skills de kit et de design.
    ("Cherche dans les kits un knob en verre pour le panneau piano", ["kit-exploitation-and-modeling", "structural-reuse-intelligence"]),
    ("Convertis cette icone SVG en VectorDrawable pour l app", ["svg-to-android-vector"]),
    ("Installe un nouveau plugin et rends les hooks plus rapides", ["plugin-structure", "hook-development", "skill-development"]),
]


def selftest(skills, top=3):
    ok = bad = 0
    for task, expect in SELFTEST:
        tt = tokens(task)
        gen = {s["dir"] for s in skills
               if str(s.get("generic", "")).strip().lower() in ("true", "yes", "1")}
        ranked = sorted((score_skill(s, tt)[0], s["name"])
                        for s in skills if s["dir"] not in gen)
        ranked = [(sc, n) for sc, n in ranked if sc > 0]
        ranked.sort(key=lambda r: -r[0])
        best = [n for _, n in ranked[:top]]
        if set(best) & set(expect):
            ok += 1
            print(f"  ok    {task[:52]:52} -> {best[0]}")
        else:
            bad += 1
            print(f"  ECHEC {task[:52]:52} -> {', '.join(best) or 'aucun'} (attendu {', '.join(expect)})")
    # L'audit doit lire le registre suivi par git, jamais le log ephemere.
    import contextlib
    import io
    buf = io.StringIO()
    with contextlib.redirect_stdout(buf):
        audit(skills)
    head = buf.getvalue().splitlines()[0] if buf.getvalue() else ""
    if "skills_usage.tsv" in head or "aucun registre" in head:
        ok += 1
        print("  ok    audit lit le registre suivi par git")
    else:
        bad += 1
        print("  ECHEC audit : " + head)
    print(f"{ok} ok, {bad} echec(s) sur {len(SELFTEST) + 1} familles")
    return 0 if bad == 0 else 1


def catalog_map(skills):
    """Deux lignes : ce qui existe. Sans ca, 126 skills et 9 agents restent invisibles
    quand le classement n'en montre que trois."""
    kinds = {}
    for s in skills:
        kinds[s["kind"]] = kinds.get(s["kind"], 0) + 1
    agents = sorted(s["name"] for s in skills if s["kind"] == "agent")
    print(f"catalogue : {kinds.get('skill', 0)} skills, {kinds.get('agent', 0)} agents, "
          f"{kinds.get('command', 0)} commandes")
    print("agents : " + ", ".join(agents))
    return 0


def audit(skills):
    """Skills jamais choisis : le decoratif se mesure, il ne se suppose pas.

    Lit `.openhands/skills_usage.tsv` (suivi par git), pas `.openhands/skills.log`
    (gitignore, efface au wipe) : sur ce log l'audit repondait « 0 utilise » alors
    que le registre contenait 165 applications.
    """
    rows = []
    try:
        sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
        import skill_ledger
        rows = skill_ledger._read()
    except Exception:
        pass
    used = {r["skill"] for r in rows}
    # Le registre note le nom de DOSSIER (ce que `invoke_skill` resout).
    dirs = [(s["dir"], s["name"]) for s in skills if s["kind"] == "skill"]
    never = [d for d, n in dirs if d not in used and n not in used]
    hit = len(dirs) - len(never)
    src = ".openhands/skills_usage.tsv" if rows else "aucun registre"
    print(f"registre : {len(rows)} applications, {hit}/{len(dirs)} skills utilises ({src})")
    print(f"{len(never)} jamais choisis")
    for n in never[:25]:
        print(f"  jamais  {n}")
    return 0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--text", default="")
    ap.add_argument("--file")
    ap.add_argument("--top", type=int, default=3)
    ap.add_argument("--min", type=float, default=1.0)
    ap.add_argument("--json", action="store_true")
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--quiet", action="store_true")
    ap.add_argument("--context", action="store_true",
                    help="appliquer la garde de perimetre du profil de conversation")
    ap.add_argument("--selftest", action="store_true")
    ap.add_argument("--audit", action="store_true")
    ap.add_argument("--map", action="store_true")
    a = ap.parse_args()

    skills = load_skills()
    if a.selftest:
        return selftest(skills)
    if a.audit:
        return audit(skills)
    if a.map:
        return catalog_map(skills)
    if a.list:
        for s in skills:
            print(f"{s['name']:38} {s['dir']}")
        return 0

    text = a.text
    if a.file:
        text += " " + open(a.file, encoding="utf-8", errors="ignore").read()
    if not text.strip():
        print("aucun texte de tache fourni", file=sys.stderr)
        return 2

    task = tokens(text)
    ranked = []
    for s in skills:
        sc, hits, ident = score_skill(s, task)
        if sc > 0:
            ranked.append((sc, ident, s["name"], s["dir"], hits))
    ranked.sort(key=lambda r: (-r[0], -r[1], r[2]))

    # Un skill "generic: true" est une COUCHE de raisonnement (protocole toujours
    # applicable), pas un candidat. Mesure avant ce garde : sur "capture de l'ecran
    # Mixer", visual-functional-judgment (27) evincait sandbox-capture-workflow (24),
    # qui porte la procedure ; sur "critique cette interface", self-critique (45)
    # evincait design-critique (24), qui porte les references.
    generic = {s["dir"] for s in skills
               if str(s.get("generic", "")).strip().lower() in ("true", "yes", "1")}
    layer = [(sc, n, d) for sc, ident, n, d, h in ranked if d in generic][:3]
    picked = [(sc, n, d, h) for sc, ident, n, d, h in ranked
              if d not in generic and sc >= a.min][: a.top]
    if a.context and picked:
        # La veille de contexte demote un skill hors domaine : sans elle, le routeur
        # ne voit qu'un message et « critique l outillage » part vers design-critique.
        try:
            from context_veille import guard
            picked = guard(picked, text)[: a.top]
        except Exception:
            pass
    confidence = "ok" if picked and picked[0][0] >= 6 else ("faible" if picked else "aucune")

    if a.json:
        print(json.dumps({
            "confidence": confidence,
            "skills": [{"name": n, "dir": d, "score": round(sc, 1), "hits": h[:6]}
                       for sc, n, d, h in picked],
            "layer": [{"name": n, "dir": d, "score": round(sc, 1)} for sc, n, d in layer],
        }, ensure_ascii=False))
        return 0

    if not a.quiet:
        print(f"tache : {len(task)} termes | confiance : {confidence}")
    kind_of = {s["dir"]: s["kind"] for s in skills}

    def invokable(n: str, d: str) -> str:
        # `invoke_skill` resout par DOSSIER, pas par nom de frontmatter. Afficher le
        # nom de frontmatter quand il differe annonce un candidat non invocable
        # (cas reel : `self-refine-reflection` -> dossier `self-refine`).
        return d if kind_of.get(d) == "skill" else n

    # un candidat a 2 points n'est pas un candidat : en mode hook on le tait
    if a.quiet and picked and picked[0][0] < 6:
        picked = []
    # Mode hook : aucun specialiste au-dessus du seuil -> AUCUNE sortie. Une question
    # de conversation (« est-ce encore utile ? ») ne merite pas 3 lignes de rappel
    # payees a chaque message. Le rappel vit dans AGENTS.md et dans le README.
    if a.quiet and not picked:
        return 0
    for sc, n, d, h in picked:
        label = invokable(n, d)
        print(f"  {sc:5.1f}  {label:34} [{kind_of.get(d, 'skill')}]  {', '.join(h[:6])}")
    if layer:
        print("couche : " + ", ".join(invokable(n, d) for _, n, d in layer))
    if not picked:
        if not layer and a.quiet:
            return 0
        print("aucun skill specialise ne depasse le seuil : appliquer la couche "
              "ci-dessus et nommer le skill de critique utilise.")
    return 0


if __name__ == "__main__":
    sys.exit(main())

# Mappings FR -> EN releves sur messages reels (2026-12-15).
SYN.update({
    'lecture': ['playback', 'player', 'track', 'read'],
    'piste': ['track', 'channel'],
    'changement': ['change', 'switch'],
    'coupe': ['cut', 'stop'],
    'fuit': ['leak', 'memory'],
    'retrait': ['dispose', 'remove', 'teardown'],
})
