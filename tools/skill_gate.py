#!/usr/bin/env python3
"""Refuse un commit sans skill enregistre pour la tache courante.

Appele par `.git/hooks/pre-commit` (installe par tools/agents_restore.sh).
Echappement : SKILLS_OK=1 git commit ...
"""
import argparse
import json
import os
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import skill_apply as A  # noqa: E402


def check():
    if os.environ.get("SKILLS_OK") == "1":
        return 0
    if not os.path.exists(A.DECISION):
        return fail("aucun skill enregistre pour cette tache")
    try:
        d = json.load(open(A.DECISION, encoding="utf-8"))
    except Exception as e:                                       # noqa: BLE001
        return fail(f"decision illisible ({type(e).__name__}) : relancer tools/skill_apply.py")
    age = int(time.time() - d.get("ts", 0))
    if age > A.MAX_AGE:
        return fail(f"decision expiree ({age // 60} min > {A.MAX_AGE // 60} min)", d)
    # Horodatage dans le futur : horloge fausse ou fichier fabrique a la main. Sans ce
    # garde, une decision ecrite avec ts=now+10 ans passait pour toujours (mesure 2026-11-27).
    if age < -60:
        return fail(f"decision horodatee dans le futur ({-age // 60} min) : horloge ou fichier suspect")
    rc = check_ledger(d)
    if rc:
        return rc
    rc = check_code_reflection()
    if rc:
        return rc
    rc = check_router()
    if rc:
        return rc
    rc = check_real_router()
    if rc:
        return rc
    print(f"skill applique : {d.get('skill')} ({age // 60} min)")
    check_tools()
    rc = check_design_lookup()
    if rc:
        return rc
    rc = check_design_evidence()
    if rc:
        return rc
    return check_fidelity()


# Fichiers visuels : un dessin ne part pas de la memoire de l'agent. Regle utilisateur
# du 2026-11-27 : il cherche d'abord dans les kits, references et skills de design
# (tools/design_lookup.py), et le temoin de cette recherche est un fichier date.
VISUAL_PREFIXES = (
    "app/src/main/java/com/eartraining/",
    "app/src/main/java/com/eartraining/ui/",
    "app/src/main/java/com/eartraining/ui/",
    "app/src/main/res/drawable/",
)
LOOKUP = os.path.join(".cache", "design", "lookup.json")
EVIDENCE = os.path.join(".cache", "design", "evidence.json")


def is_visual(path):
    if path.startswith(VISUAL_PREFIXES):
        return True
    # Sous design/ : le code, les assets et les index de kit sont du rendu ; une note
    # de documentation (SOURCES.md, README.md) n'est pas un dessin et ne se gate pas.
    if path.startswith("design/"):
        return not (path.endswith(".md") and not path.endswith("INDEX.md"))
    return False


def check_design_lookup():
    if os.environ.get("DESIGN_OK") == "1":
        return 0
    files = [f for f in staged_files() if is_visual(f)]
    if not files:
        return 0
    if not os.path.exists(LOOKUP):
        return fail_design("aucune recherche de source de design")
    age = time.time() - os.path.getmtime(LOOKUP)
    if age < -60 or age > 4 * 60 * 60:
        return fail_design("la recherche de design est future ou date de plus de 4 heures")
    newest = max((os.path.getmtime(f) for f in files if os.path.exists(f)), default=0)
    if os.path.getmtime(LOOKUP) + 1 < newest:
        return fail_design("la recherche de design est plus ancienne que le fichier visuel")
    return 0


def check_design_evidence():
    if os.environ.get("DESIGN_OK") == "1":
        return 0
    files = [f for f in staged_files() if is_visual(f)]
    if not files:
        return 0
    try:
        import design_evidence as E
        data = E.load(EVIDENCE)
        ok, errors, metrics = E.validate(data, root=E.ROOT, staged_visuals=files,
                                         ledger_path=EVIDENCE)
    except Exception as exc:  # fail closed: an unavailable validator is not a pass
        return fail_design_evidence(f"validateur indisponible ({type(exc).__name__}: {exc})")
    if not ok:
        return fail_design_evidence("; ".join(errors[:8]))
    print("preuves design valides : %s | %d evenements | %d sources inspectees" %
          (metrics.get("scope"), metrics.get("events", 0), metrics.get("inspected_sources", 0)))
    return 0


def fail_design_evidence(why):
    print(f"COMMIT REFUSE : preuve design insuffisante : {why}.", file=sys.stderr)
    print("  initialiser : python3 tools/design_evidence.py init --scope <micro|component|screen|system> --task '<brief>'", file=sys.stderr)
    print("  ajouter les preuves : tools/design_evidence.py record --type <lookup|inspect|skill|decision|ux|model|agent|verify> --json '<objet>'", file=sys.stderr)
    print("  verifier : python3 tools/design_evidence.py check", file=sys.stderr)
    print("  echappement conscient : DESIGN_OK=1 git commit ...", file=sys.stderr)
    return 1


def fail_design(why):
    print(f"COMMIT REFUSE : {why}.", file=sys.stderr)
    print('  python3 tools/design_lookup.py --text "<ce que tu dessines>"', file=sys.stderr)
    print("  puis : entree de kit (M/S), reference locale ou skill de design", file=sys.stderr)
    print("  echappement : DESIGN_OK=1 git commit ...", file=sys.stderr)
    return 1


def check_ledger(d):
    """Le registre suivi par git doit contenir ce skill aujourd'hui : une decision
    dans `.cache/` (ignore) ne prouve rien pour les sessions suivantes."""
    if os.environ.get("SKILLS_OK") == "1":
        return 0
    try:
        import skill_ledger
    except Exception:
        return 0
    today = time.strftime("%Y-%m-%d")
    rows = [r for r in skill_ledger._read() if r["date"].startswith(today)]
    if not rows:
        return fail("le registre d'usage (suivi) n'a aucune entree aujourd'hui")
    if d.get("skill") not in {r["skill"] for r in rows}:
        return fail(f"{d.get('skill')} absent du registre d'usage suivi")
    return 0


def check_router():
    """Gate de non-regression du routeur multi-skills : le banc (context_bench) doit
    rester au-dessus du baseline versionne (docs/ROUTER_BASELINE.json). Un skill ajoute
    sans triggers fait chuter la couverture : le commit est refuse avant que la
    regression ne parte. Echappement : ROUTER_OK=1."""
    if os.environ.get("ROUTER_OK") == "1":
        return 0
    try:
        import context_bench as B
    except Exception as exc:  # noqa: BLE001
        print(f"router gate indisponible ({type(exc).__name__}) : ignore", file=sys.stderr)
        return 0
    return B.main(["--check", "--n", "2000"]) or 0


def check_real_router():
    """Gate du routage REEL : real_bench verifie des messages francais fixes. Le corpus
    genere (context_bench) se regenere a partir des triggers ; ce banc, non. Baseline
    docs/REAL_BASELINE.json. Echappement : ROUTER_OK=1."""
    if os.environ.get("ROUTER_OK") == "1":
        return 0
    try:
        import real_bench
    except Exception as exc:  # noqa: BLE001
        print(f"real gate indisponible ({type(exc).__name__}) : ignore", file=sys.stderr)
        return 0
    return real_bench.main(["--check"]) or 0


def check_code_reflection():
    """Gate de reflexion sur le CODE : un commit qui touche du code source non visuel
    exige un ledger de critique frais (tools/reflection_gate.py). Le visuel est couvert
    par design_evidence. Test de FAIT : fichiers indexes + hashes. Aucune intention."""
    if os.environ.get("REFLECT_OK") == "1":
        return 0
    try:
        import reflection_gate as R
    except Exception as exc:  # fail closed : un validateur absent n'est pas un passe
        return fail_reflection([f"validateur indisponible ({type(exc).__name__}: {exc})"])
    staged = [f for f in staged_files()
              if not is_visual(f) and os.path.splitext(f)[1].lower() in R.CODE_EXTS]
    if not staged:
        return 0
    ok, errors = R.validate(R.load(), staged)
    if ok:
        print(f"reflexion code valide : {len(staged)} fichier(s) couverts")
        return 0
    return fail_reflection(errors)


def fail_reflection(errors):
    print("COMMIT REFUSE : reflexion insuffisante sur le code.", file=sys.stderr)
    for e in errors[:6]:
        print(f"  - {e}", file=sys.stderr)
    print("  init   : python3 tools/reflection_gate.py init --task '<brief>' --scope code", file=sys.stderr)
    print("  record : python3 tools/reflection_gate.py record --files <f,...> "
          "--critique 'Q|A' --criteria '<critere>' --verify 'L2|<cmd>|<result>'", file=sys.stderr)
    print("  echappement : REFLECT_OK=1 git commit ...", file=sys.stderr)
    return 1


def check_tools():
    """Avertissement, jamais blocage : un commit de documentation n'a pas besoin
    d'un MCP. Mais le silence laisserait croire que l'outillage a servi."""
    try:
        import tool_usage
    except Exception:
        return
    used = tool_usage.summary()
    if not used:
        print("  note : aucun outil MCP enregistre aujourd'hui (tools/tool_usage.py --summary)",
              file=sys.stderr)


# Pages portees d'une maquette HTML : une modification de leur code visuel doit
# venir avec une mesure fraiche (tools/fxcomp/diff.py). Test de FAIT : git index
# + mtime du rapport. Aucune intention, aucun avis.
MOCKUP_PAGES = (
    "app/src/main/java/com/eartraining/ui/grip/",
)
REPORT = os.path.join("app", "src", "test", "screenshots", "fxcomp_report.json")


def staged_files():
    import subprocess
    try:
        out = subprocess.run(["git", "diff", "--cached", "--name-only"],
                             capture_output=True, text=True, timeout=10).stdout
    except Exception:
        return []
    return [l for l in out.splitlines() if l.strip()]


def check_fidelity():
    if os.environ.get("FIDELITY_OK") == "1":
        return 0
    files = [f for f in staged_files() if f.startswith(MOCKUP_PAGES)]
    if not files:
        return 0
    if not os.path.exists(REPORT):
        return fail_fidelity("aucune mesure de fidelite pour cette page")
    newest = max(os.path.getmtime(f) for f in files if os.path.exists(f))
    if os.path.getmtime(REPORT) < newest:
        return fail_fidelity("la mesure de fidelite est plus ancienne que le code")
    return 0


def fail_fidelity(why):
    print(f"COMMIT REFUSE : {why}.", file=sys.stderr)
    print("  python3 tools/fxcomp/diff.py   (tableau par zone + profils)", file=sys.stderr)
    print("  echappement : FIDELITY_OK=1 git commit ...", file=sys.stderr)
    return 1


def fail(why, d=None):
    print(f"COMMIT REFUSE : {why}.", file=sys.stderr)
    # Message copiable : le texte de la tache est deja dans la decision, le redonner
    # evite de le reconstruire de memoire en fin de session longue (mesure : 154 min).
    if d and d.get("task"):
        print(f'  rafraichir : python3 tools/skill_apply.py --text "{d["task"][:140]}"', file=sys.stderr)
        if d.get("skill"):
            print(f'  (skill precedent : {d["skill"]} — le routeur peut en choisir un autre)', file=sys.stderr)
    else:
        print('  python3 tools/skill_apply.py --text "<tache>" --skill <nom>', file=sys.stderr)
    print('  liste : python3 tools/skill_select.py --text "<tache>"', file=sys.stderr)
    print("  echappement : SKILLS_OK=1 git commit ...", file=sys.stderr)
    return 1


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    ap.add_argument("--commit", action="store_true")
    ap.parse_args()
    sys.exit(check())
