#!/usr/bin/env python3
"""Banc de contexte multi-skills : milliers de taches en vocabulaire REEL.

Le corpus est genere depuis les `triggers`/`description` des skills, des symboles
reels de docs/CODE_INDEX.md et des chemins reels : ce ne sont pas des phrases
inventees hors-sol. On mesure ce que la regle utilisateur (2026-12-15) exige :

  - primary hit@1 : le skill attendu est le PRIMAIRE du bundle ;
  - bundle hit@3  : le skill attendu figure dans le bundle (plusieurs skills) ;
  - garde         : une tache a risque (bug/test/design/review/build) a un garde ;
  - latence.

Traitement de failles : --report ecrit docs/ROUTER_FAULTS.md (par skill, les
termes qui n'ont pas route + triggers proposes). --apply --top K ecrit ces
triggers dans les SKILL.md cibles, puis on relance le banc.

    python3 tools/context_bench.py --n 3000 --report
    python3 tools/context_bench.py --n 3000 --apply --top 12
    python3 tools/context_bench.py --selftest
"""
import argparse
import math
import os
import random
import re
import sys
import time
from collections import Counter, defaultdict
from pathlib import Path

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import hook_context as HC  # noqa: E402
import skill_select as S  # noqa: E402

ROOT = Path(HERE).parent
GENERIC = ("true", "yes", "1")
GUARD_DIRS = {n for _p, ns in HC.GUARD_BY_TASK for n in ns}
PROCESS_RE = re.compile(
    r"bug|fix|corrige|crash|regression|erreur|echec|satur|clic|click|pop|latence|craque|"
    + HC.DESIGN_WORDS +
    r"|\btest|\btdd\b|review|revue|relecture|feedback|build|gradle|compile|apk|release|proguard",
    re.I)


def real_symbols(limit=600):
    p = ROOT / "docs/CODE_INDEX.md"
    out = []
    if not p.exists():
        return out
    for line in p.read_text(encoding="utf-8", errors="ignore").splitlines():
        m = re.match(r"\|\s*`([^`]+)`\s*\|[^|]*\|\s*`([^`]+)`\s*\|", line)
        if m:
            out.append((m.group(1), m.group(2)))
            if len(out) >= limit:
                break
    return out


def precompute(skills):
    ft = {}
    for s in skills:
        d = {f: S.tokens(s.get(f, "") or "") for f in S.WEIGHTS}
        d["name"] = d["name"] | S.tokens(s["dir"])
        ft[s["dir"]] = d
    df = {}
    for s in skills:
        allt = set()
        for f in S.WEIGHTS:
            allt |= ft[s["dir"]][f]
        for t in allt:
            df[t] = df.get(t, 0) + 1
    return {"ft": ft, "df": df, "n": len(skills), "idf": {}}


def _idf(cache, t):
    v = cache["idf"].get(t)
    if v is None:
        v = math.log((cache["n"] + 1) / (cache["df"].get(t, 0) + 1)) + 1
        cache["idf"][t] = v
    return v


def fast_rank(text, skills, cache):
    task = S._as_map(S.task_tokens(text))
    gen = {s["dir"] for s in skills
           if str(s.get("generic", "")).strip().lower() in GENERIC}
    fts = cache["ft"]
    ranked = []
    for s in skills:
        if s["dir"] in gen:
            continue
        d = fts[s["dir"]]
        total = 0.0
        hits = []
        for field, w in S.WEIGHTS.items():
            common = {x for x, forms in task.items() if forms & d[field]}
            if common:
                total += w * sum(_idf(cache, x) for x in common)
                hits.extend(sorted(common))
        if total > 0:
            ranked.append((total, s, sorted(set(hits))))
    ranked.sort(key=lambda r: -r[0])
    return ranked


def _words(skill):
    raw = (skill.get("triggers") or "") + " " + (skill.get("description") or "")
    words = [w for w in re.split(r"[\s,]+", S.strip_accents(raw.lower())) if len(w) >= 3]
    return words or [S.strip_accents(skill["dir"].lower())]


def variants(skill, syms, rng, k):
    words = _words(skill)
    out = []
    for i in range(k):
        sym, path = rng.choice(syms) if syms else ("MixerViewModel", "app/x.kt")
        w = [rng.choice(words) for _ in range(3)]
        t = i % 8
        if t == 0:
            text = "%s %s %s" % (w[0], w[1], w[2])
        elif t == 1:
            text = "je veux %s et %s sur %s" % (w[0], w[1], sym)
        elif t == 2:
            text = "%s %s dans %s" % (w[0].upper(), w[1].upper(), path)
        elif t == 3:
            text = "peux-tu m'aider pour %s %s ? souci avec %s" % (w[0], w[1], sym)
        elif t == 4:
            text = "%s %s %s %s" % (w[0], sym, w[2], w[1])
        elif t == 5:
            text = "%s, %s et %s : corrige" % (w[0], w[1], w[2])
        elif t == 6:
            text = "%s %s" % (w[0], w[1])
        else:
            text = "%s %s %s %s %s" % (w[0], w[1], w[2], sym, path)
        out.append((text, frozenset({skill["dir"]}), "single"))
    return out


DESIGN_TASKS = [
    "conçois un écran de mixer", "dessine un potard en verre", "maquette du panneau piano",
    "refais la palette et la typo", "composant bouton néomorphique", "capture l'écran et compare",
    "direction artistique de la fenêtre", "style verre du drawer", "icône SVG du bouton retour",
    "mise en page du clavier", "critique cette interface trop IA", "harmonise les couleurs",
]
REASON_TASKS = [
    "explique pourquoi le son sature", "raisonne sur la cause du clic", "déduis la régression",
    "analyse la cause racine", "trace le chemin du signal", "compare deux hypothèses",
    "vérifie que le correctif tient", "prouve le bug par un test",
]
NEGATIVE_TASKS = ["bonjour", "ok continue", "merci", "oui", "et ensuite ?"]


def build_corpus(skills, syms, n_target, seed=7):
    rng = random.Random(seed)
    pool = [s for s in skills
            if s["kind"] == "skill" and str(s.get("generic", "")).strip().lower() not in GENERIC]
    pool.sort(key=lambda s: s["dir"])
    cases = []
    if not pool:
        return cases
    per = max(6, n_target // len(pool))
    for s in pool:
        cases.extend(variants(s, syms, rng, per))
    # multi-intention : deux skills attendus dans le meme bundle
    for _ in range(max(50, n_target // 6)):
        a, b = rng.sample(pool, 2)
        wa, wb = _words(a), _words(b)
        text = "%s %s et %s %s" % (rng.choice(wa), rng.choice(wa), rng.choice(wb), rng.choice(wb))
        cases.append((text, frozenset({a["dir"], b["dir"]}), "multi"))
    # design + raisonnement + negatifs (repetes pour peser dans les milliers)
    for _ in range(max(30, n_target // 20)):
        for t in DESIGN_TASKS:
            cases.append((t, frozenset(HC.DESIGN_CORE_SKILLS + HC.DESIGN_EXTENDED_SKILLS), "design"))
        for t in REASON_TASKS:
            cases.append((t, frozenset(), "reason"))
        for t in NEGATIVE_TASKS:
            cases.append((t, frozenset(), "negative"))
    rng.shuffle(cases)
    return cases[:n_target]


def evaluate(cases, skills, cache):
    p1 = b3 = both = 0
    n_single = n_multi = n_eval = 0
    sizes = []
    guard_tasks = guard_hit = 0
    misses = defaultdict(list)
    t0 = time.time()
    for text, exp, kind in cases:
        ranked = fast_rank(text, skills, cache)
        bundle = HC.build_bundle(text, ranked, skills, size=HC.BUNDLE_SIZE,
                                 rank_fn=lambda t: fast_rank(t, skills, cache))
        dirs = [b["dir"] for b in bundle]
        sizes.append(len(bundle))
        if exp:
            n_eval += 1
            if kind == "single":
                n_single += 1
                if ranked and ranked[0][1]["dir"] in exp:
                    p1 += 1
            if kind == "multi":
                n_multi += 1
                if exp <= set(dirs):
                    both += 1
            if exp & set(dirs):
                b3 += 1
            else:
                for e in exp:
                    misses[e].append(text)
        if PROCESS_RE.search(text):
            guard_tasks += 1
            if any(b["dir"] in GUARD_DIRS for b in bundle):
                guard_hit += 1
    dt = time.time() - t0
    return {
        "n": len(cases), "p1": p1, "n_single": n_single, "b3": b3,
        "both": both, "n_multi": n_multi, "n_eval": n_eval, "sizes": sizes,
        "guard_tasks": guard_tasks, "guard_hit": guard_hit,
        "misses": misses, "seconds": dt,
    }


def print_report(r):
    avg = sum(r["sizes"]) / max(1, len(r["sizes"]))
    print("cases                 %d  (eval %d)" % (r["n"], r["n_eval"]))
    print("primary hit@1         %5.1f%%  (%d/%d)" % (100.0 * r["p1"] / max(1, r["n_single"]),
                                                     r["p1"], r["n_single"]))
    print("bundle coverage       %5.1f%%  (%d/%d)" % (100.0 * r["b3"] / max(1, r["n_eval"]),
                                                     r["b3"], r["n_eval"]))
    print("multi-intent couvert  %5.1f%%  (%d/%d)" % (100.0 * r["both"] / max(1, r["n_multi"]),
                                                     r["both"], r["n_multi"]))
    print("taille bundle moyenne %5.2f skills" % avg)
    print("garde sur tache risque %5.1f%%  (%d/%d)" % (
        100.0 * r["guard_hit"] / max(1, r["guard_tasks"]), r["guard_hit"], r["guard_tasks"]))
    print("latence               %5.1f ms/case (total %.1fs)" % (
        1000.0 * r["seconds"] / max(1, r["n"]), r["seconds"]))


def suggest_terms(skill, texts):
    """Termes des taches ratees qui n'existent ni dans les triggers ni dans le nom."""
    own = set(S.tokens((skill.get("triggers") or "") + " " + skill["dir"]))
    c = Counter()
    for t in texts:
        for w in S.tokens(t):
            if w not in own and len(w) >= 4:
                c[w] += 1
    return [(w, k) for w, k in c.most_common(10) if k >= 2]


def write_fault_report(r, skills, path=None):
    path = path or (ROOT / "docs/ROUTER_FAULTS.md")
    by_dir = {s["dir"]: s for s in skills}
    rows = sorted(r["misses"].items(), key=lambda kv: -len(kv[1]))
    lines = ["# Router faults (banc multi-skills)", "",
             "Genere par `python3 tools/context_bench.py --report`. Ne pas editer a la main.", "",
             "| skill | rates | triggers proposes (freq>=2) |", "|---|---|---|"]
    for d, texts in rows[:40]:
        s = by_dir.get(d)
        sug = suggest_terms(s, texts) if s else []
        lines.append("| %s | %d | %s |" % (d, len(texts),
                                          ", ".join("%s(%d)" % (w, k) for w, k in sug[:6]) or "-"))
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return path, rows


def add_triggers(skill_dir, terms):
    path = ROOT / ".agents" / "skills" / skill_dir / "SKILL.md"
    if not path.exists():
        return False
    txt = path.read_text(encoding="utf-8", errors="ignore")
    if not txt.startswith("---"):
        return False
    end = txt.find("\n---", 3)
    if end < 0:
        return False
    fm = txt[:end]
    m = re.search(r"^triggers:\s*(.*)$", fm, re.M)
    if m:
        existing = set(S.strip_accents(w.lower()) for w in m.group(1).split())
        add = [t for t in terms if t not in existing]
        if not add:
            return False
        fm2 = fm[:m.start()] + m.group(0).rstrip() + " " + " ".join(add) + fm[m.end():]
    else:
        nm = re.search(r"^name:.*$", fm, re.M)
        if not nm:
            return False
        fm2 = fm[:nm.end()] + "\ntriggers: " + " ".join(terms) + fm[nm.end():]
    path.write_text(fm2 + txt[end:], encoding="utf-8")
    return True


def global_common(skills, min_skills=15):
    """Termes presents chez au moins `min_skills` skills : les exclure evite d'ajouter
    un trigger generique qui rapprocherait tous les skills (la lecon du routeur)."""
    df = Counter()
    for s in skills:
        toks = set(S.tokens((s.get("description") or "") + " " + (s.get("triggers") or "")
                            + " " + s["dir"]))
        for t in toks:
            df[t] += 1
    return {t for t, c in df.items() if c >= min_skills}


def derive_triggers(skill, common):
    """Triggers tires du NOM et de la DESCRIPTION du skill, jamais du bruit des taches
    ratees. Filtre les mots communs et les mots vides."""
    name_toks = [t for t in S.tokens(skill["dir"]) if len(t) >= 3]
    desc = S.tokens(skill.get("description", ""))
    cand = [t for t in desc if len(t) >= 4 and t not in common and t not in S.STOP]
    out = []
    for t in name_toks + cand:
        if t not in out:
            out.append(t)
    return out[:14]


def auto_triggers(skills, dry=True, only_missing=True):
    common = global_common(skills)
    changed = []
    for s in skills:
        if s["kind"] != "skill":
            continue
        has = bool((s.get("triggers") or "").strip())
        if only_missing and has:
            continue
        terms = derive_triggers(s, common)
        if not terms:
            continue
        changed.append((s["dir"], terms))
        if not dry:
            add_triggers(s["dir"], terms)
    return changed


def check_router(a):
    """Gate de non-regression : compare les metriques au baseline versionne.
    Ecrit le baseline s'il n'existe pas. Sort 1 si couverture ou hit@1 chute."""
    import json
    skills = S.load_skills()
    cache = precompute(skills)
    syms = real_symbols()
    cases = build_corpus(skills, syms, a.n, a.seed)
    r = evaluate(cases, skills, cache)
    cov = 100.0 * r["b3"] / max(1, r["n_eval"])
    p1 = 100.0 * r["p1"] / max(1, r["n_single"])
    path = ROOT / "docs/ROUTER_BASELINE.json"
    if not path.exists():
        path.write_text(json.dumps({"n": a.n, "seed": a.seed, "coverage": round(cov, 2),
                                    "hit1": round(p1, 2), "ts": time.time()}, indent=2) + "\n",
                        encoding="utf-8")
        print("router baseline ecrite : coverage %.1f, hit@1 %.1f" % (cov, p1))
        return 0
    base = json.loads(path.read_text(encoding="utf-8"))
    tol = a.tolerance
    bad = []
    if cov < base["coverage"] - tol:
        bad.append("coverage %.1f < baseline %.1f" % (cov, base["coverage"]))
    if p1 < base["hit1"] - tol:
        bad.append("hit@1 %.1f < baseline %.1f" % (p1, base["hit1"]))
    if bad:
        print("ROUTER REGRESSION : " + " ; ".join(bad)
              + " (relancer --report, corriger, puis --reset-baseline)")
        return 1
    print("router ok : coverage %.1f, hit@1 %.1f (baseline %.1f/%.1f)"
          % (cov, p1, base["coverage"], base["hit1"]))
    return 0


def selftest():
    skills = S.load_skills()
    cache = precompute(skills)
    syms = real_symbols(50)
    cases = build_corpus(skills, syms, 400)
    assert len(cases) >= 300, len(cases)
    r = evaluate(cases, skills, cache)
    assert r["sizes"] and sum(r["sizes"]) / len(r["sizes"]) >= 2.0, "bundle trop petit"
    assert r["b3"] > 0
    # une tache design doit produire un garde
    ranked = fast_rank("conçois un écran de mixer", skills, cache)
    bundle = HC.build_bundle("conçois un écran de mixer", ranked, skills)
    assert any(b["role"] == "garde" for b in bundle), bundle
    print("selftest ok (corpus %d, bundle moyen %.2f, hit@3 %d)" % (
        r["n"], sum(r["sizes"]) / len(r["sizes"]), r["b3"]))
    return 0


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--n", type=int, default=3000)
    ap.add_argument("--seed", type=int, default=7)
    ap.add_argument("--report", action="store_true")
    ap.add_argument("--apply", action="store_true")
    ap.add_argument("--auto-triggers", action="store_true")
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--reset-baseline", action="store_true")
    ap.add_argument("--tolerance", type=float, default=1.0)
    ap.add_argument("--top", type=int, default=12)
    ap.add_argument("--selftest", action="store_true")
    a = ap.parse_args(argv)
    if a.selftest:
        return selftest()
    if a.reset_baseline:
        (ROOT / "docs/ROUTER_BASELINE.json").unlink(missing_ok=True)
        a.check = True
    if a.check:
        return check_router(a)
    skills = S.load_skills()
    cache = precompute(skills)
    syms = real_symbols()
    cases = build_corpus(skills, syms, a.n, a.seed)
    r = evaluate(cases, skills, cache)
    print_report(r)
    if a.report or a.apply:
        path, rows = write_fault_report(r, skills)
        print("failles ecrites : %s (%d skills rates)" % (path, len(rows)))
        if a.apply:
            by_dir = {s["dir"]: s for s in skills}
            changed = 0
            for d, texts in rows[:a.top]:
                s = by_dir.get(d)
                if not s:
                    continue
                sug = [w for w, k in suggest_terms(s, texts)[:6]]
                if sug and add_triggers(d, sug):
                    changed += 1
            print("triggers ajoutes a %d skill(s) ; relancer le banc pour mesurer" % changed)
    if a.auto_triggers:
        changed = auto_triggers(skills, dry=a.dry_run)
        verb = "PREVU (dry-run)" if a.dry_run else "ECRIT"
        print("%s : %d skill(s) sans triggers -> derivation depuis nom+description" % (verb, len(changed)))
        for d, terms in changed[:15]:
            print("  %s : %s" % (d, " ".join(terms[:10])))
        if len(changed) > 15:
            print("  ... +%d autres" % (len(changed) - 15))
        if not a.dry_run and changed:
            print("relancer : python3 tools/context_bench.py --n 3000 --report")
    return 0


if __name__ == "__main__":
    sys.exit(main())
