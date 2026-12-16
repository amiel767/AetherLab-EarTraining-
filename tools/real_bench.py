#!/usr/bin/env python3
"""Mini-banc de messages REELS : verifie le routage sur des demandes francaises fixes.
Le corpus genere (context_bench) se regenere a partir des triggers ; ce banc, lui, est
stable : il protege le routage reel contre les reglages qui gonflent le synthetique.

    python3 tools/real_bench.py            # mesure + liste des rates
    python3 tools/real_bench.py --check    # gate (baseline docs/REAL_BASELINE.json)
"""
import argparse
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import hook_context as HC  # noqa: E402

ROOT = HERE.parent

# (message reel terse, {skills acceptables}) — l'ensemble tolere les cas ambigus.
TASKS = [
    ("le son craque quand je monte le volume", {"audio-artifacts-debug", "audio-numerics-review"}),
    ("revois le DSP du moteur temps reel", {"audio-dsp-review"}),
    ("le reverb explose en NaN", {"audio-numerics-review"}),
    ("xruns et coupures quand beaucoup de voix", {"audio-performance-debug"}),
    ("le scroll de la setlist rame", {"optimizing-lazy-layouts", "auditing-compose-performance"}),
    ("la liste des soundfonts saccade au defilement", {"optimizing-lazy-layouts", "configuring-lazy-prefetch"}),
    ("ajoute un ecran de reglages de la piste", {"compose-feature"}),
    ("structure le module et l injection", {"compose-architecture"}),
    ("mets a jour la version gradle et le catalogue", {"compose-project"}),
    ("le bouton clignote et bave visuellement", {"compose-visuals-footguns", "compose-ui"}),
    ("ajoute une animation d ouverture du panneau", {"compose-animations"}),
    ("corrige la fuite memoire au demarrage", {"debugging-and-error-recovery", "compose-performance"}),
    ("ecris la doc et un ADR pour l architecture", {"documentation-and-adrs"}),
    ("prepare la release de la lib kotlin", {"release-kotlin-library"}),
    ("capture l ecran du mixer avec roborazzi", {"sandbox-capture-workflow"}),
    ("fais un audit de performance compose", {"auditing-compose-performance"}),
    ("choisis une palette et une typo", {"ui-ux-pro-max", "design-system"}),
    ("verifie l accessibilite et le contraste", {"accessibility-engineering", "ui-ux-pro-max"}),
    ("le commit et les branches sont mal propres", {"git-workflow-and-versioning"}),
    ("verifie la securite des entrees", {"security", "security-auditor"}),
    ("la lecture audio coupe au changement de piste", {"media-playback-footguns"}),
    ("un coroutine scope fuit au retrait de l ecran", {"kotlin-concurrency-and-flow", "compose-state-and-effects"}),
    ("converti l icone svg en vector drawable", {"svg-to-android-vector"}),
    ("dessine un potard skeuomorphe", {"compose-skeuo-recipes", "ui-spec-extract"}),
]


def evaluate():
    skills = HC.S.load_skills()
    hit = cov = 0
    miss = []
    for text, exp in TASKS:
        r = HC._ranked(text, skills)
        top = r[0][1]["dir"] if r else None
        b = HC.build_bundle(text, r, skills, size=HC.BUNDLE_SIZE)
        dirs = {x["dir"] for x in b}
        if top in exp:
            hit += 1
        else:
            miss.append((text, top))
        if exp & dirs:
            cov += 1
    n = len(TASKS)
    return {"n": n, "hit1": 100.0 * hit / n, "cov": 100.0 * cov / n, "miss": miss}


def main(argv=None):
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--reset-baseline", action="store_true")
    ap.add_argument("--tolerance", type=float, default=5.0)
    a = ap.parse_args(argv)
    if a.reset_baseline:
        (ROOT / "docs/REAL_BASELINE.json").unlink(missing_ok=True)
        a.check = True
    r = evaluate()
    print("real tasks %d | hit@1 %.1f%% | coverage %.1f%%" % (r["n"], r["hit1"], r["cov"]))
    for text, top in r["miss"]:
        print("  miss:", top, "|", text)
    if not a.check:
        return 0
    path = ROOT / "docs/REAL_BASELINE.json"
    if not path.exists():
        path.write_text(json.dumps({"hit1": round(r["hit1"], 2), "cov": round(r["cov"], 2)}, indent=2) + "\n",
                        encoding="utf-8")
        print("real baseline ecrite")
        return 0
    base = json.loads(path.read_text(encoding="utf-8"))
    bad = []
    if r["hit1"] < base["hit1"] - a.tolerance:
        bad.append("hit@1 %.1f < baseline %.1f" % (r["hit1"], base["hit1"]))
    if r["cov"] < base["cov"] - a.tolerance:
        bad.append("coverage %.1f < baseline %.1f" % (r["cov"], base["cov"]))
    if bad:
        print("REAL REGRESSION : " + " ; ".join(bad))
        return 1
    print("real ok")
    return 0


if __name__ == "__main__":
    sys.exit(main())
