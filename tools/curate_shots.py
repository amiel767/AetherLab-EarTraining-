#!/usr/bin/env python3
"""Ne garde qu'une poignee de captures representatives ; jette le reste.

La galerie s'etait remplie de 118 captures dont la plupart ne montraient plus
rien d'actuel (12 variantes de modele de piano, 5 variantes Goodizer, anciens
essais). Une galerie ne sert qu'a montrer un CHANGEMENT : quelques images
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

# Le peu qui reste : une capture par ecran, celles qui montrent le travail
# courant (mixer, clavier, setlists, sheets, reglages, FX, Æther).
KEEP = {
    "full_mixer",            # Mixer, vue d'ensemble
    "channel_strip",         # Mixer, une piste
    "bottom_bar_active",     # Mixer, barre du bas
    "virtual_keyboard",      # Clavier virtuel
    "setlist_8_tracks",      # Setlists
    "sheets_empty",          # Sheets (etape 1 : page vide)
    "settings_interface_card",   # Reglages
    "settings_track_colors_page",  # Reglages, couleurs de piste
    "sf_glass_loaded",       # Soundfonts
    "drumpad_page",          # DrumPad (titre simple, plus de LiveLooper)
    "drumstation_page",      # Drumstation (sequenceur de pas)
    "aether_window_list",    # Fenetre Æther Instruments
    "ae_piano_window",       # Æther Piano
    "ae_organ_window",       # Æther Organ
    "fx_rack",               # Fenetre FX
    "fxslots_filled",        # FX, cartes
    "ae_eq_flat",            # Prism (bouton retour)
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
