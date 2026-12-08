#!/usr/bin/env python3
"""Extrait du dump de conversation les messages UTILISATEUR qui parlent d'un sujet.

    python3 tools/eco_grep.py tools/.eco/stream_<CID>.json "sine|tac|pacpac" [--ctx 1]

Le dump fait jusqu'a 200 Mo : on le charge une fois, on n'imprime que les extraits
qui matchent (jamais le fichier). Chaque extrait est borne en octets.
"""
import argparse
import json
import re
import sys

ap = argparse.ArgumentParser()
ap.add_argument("dump")
ap.add_argument("pattern")
ap.add_argument("--ctx", type=int, default=0, help="evenements voisins a imprimer")
ap.add_argument("--max", type=int, default=40, help="nombre max d'extraits")
ap.add_argument("--chars", type=int, default=400, help="octets max par extrait")
a = ap.parse_args()

d = json.load(open(a.dump))
rx = re.compile(a.pattern, re.I)


def text_of(ev):
    # Deux formes selon l'evenement : `value.llm_message` (agent) et
    # `llm_message` a la racine (user). Le texte vit dans `content`, liste de dicts.
    for v in (ev.get("value"), ev):
        if not isinstance(v, dict):
            continue
        m = v.get("llm_message")
        if isinstance(m, dict):
            c = m.get("content")
            if isinstance(c, str):
                return c
            if isinstance(c, list):
                return " ".join(p.get("text", "") for p in c if isinstance(p, dict))
        if isinstance(m, str):
            return m
    return ""


hits = 0
for i, ev in enumerate(d):
    if ev.get("source") != "user":
        continue
    t = text_of(ev)
    if not t or not rx.search(t):
        continue
    hits += 1
    ts = ev.get("timestamp", "")[:19]
    print(f"--- [{i}] {ts} ---")
    print(t[: a.chars].replace("\n", " "))
    if a.ctx:
        for j in range(max(0, i - a.ctx), min(len(d), i + a.ctx + 1)):
            if j == i:
                continue
            ot = text_of(d[j])
            if ot:
                print(f"    ({d[j].get('source')}) {ot[:160]}".replace("\n", " "))
    if hits >= a.max:
        print("... (limite atteinte)")
        break
print(f"\n{hits} message(s) utilisateur correspondant(s) sur {len(d)} evenements")
