#!/usr/bin/env python3
"""Ne garde qu'une poignee de captures representatives ; jette le reste.

La galerie s'etait remplie de captures dont la plupart ne montraient plus rien
d'actuel. Une galerie ne sert qu'a montrer un CHANGEMENT : quelques images
suffisent, et une liste blanche explicite vaut mieux qu'un nettoyage au jugé
qu'il faudrait refaire a chaque session.

Usage:
    python3 tools/curate_shots.py            # liste ce qui partirait
    python3 tools/curate_shots.py --apply    # supprime reellement
"""
import glob
import os
import sys

SRC = "app/src/test/screenshots"

# Le peu qui reste : une capture par espace produit, celles qui montrent le
# travail courant (home, training, drone, pocket, assessments, library, profile).
KEEP = {
    "home_journey",          # Home et carte de progression
    "training_exercise",     # Training, un exercice
    "training_answer",       # Training, etat de reponse
    "drone_studio",          # Drone Studio
    "pocket_mode",           # Pocket Mode audio-first
    "assessments_result",    # Assessments, resultat
    "library_color",         # Library, une couleur
    "profile_ear_map",       # Profile, Ear Profile
    "mascot_states",         # Les trois coachs
    "settings_audio",        # Reglages audio
}


def main() -> int:
    apply = "--apply" in sys.argv
    srcs = sorted(glob.glob(os.path.join(SRC, "*.png")))
    drop = [s for s in srcs if os.path.basename(s)[:-4] not in KEEP]
    keep = [s for s in srcs if os.path.basename(s)[:-4] in KEEP]
    print(f"gardees : {len(keep)}   jettees : {len(drop)}   (total {len(srcs)})")
    for s in drop:
        if apply:
            os.remove(s)
    if not apply:
        print("(liste seule — relancer avec --apply)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
