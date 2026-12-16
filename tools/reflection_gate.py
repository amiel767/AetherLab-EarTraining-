#!/usr/bin/env python3
"""Force une reflexion ECRITE avant de committer du code.

Le gate design (`tools/design_evidence.py`) couvre les fichiers visuels. Celui-ci couvre
le CODE : avant un commit qui touche du code source, l'agent doit avoir enregistre une
critique reelle (questions/answers), les criteres utilisateur vises et une verification
(build/test/statique) ou un ecart assume. C'est un temoin de PROCESSUS, pas une preuve de
cognition : les hashes prouvent quels octets ont ete vises, pas que le modele les a compris.

Echappement conscient : REFLECT_OK=1 git commit ...

Commandes :
  init     --task "<brief>" --scope code|design|mixed
  record   --files a.kt,b.kt --critique "Q|A" ... --criteria "..." \
           --per-element "element|decision|pourquoi" ... --verify "L2|cmd|result" | --gap "..."
  check    (lit l'index git ; code de sortie 1 = refus)
  status
  stress   (auto-test : verifie que le gate refuse et accepte les bons cas)
"""
import argparse
import hashlib
import json
import os
import subprocess
import sys
import tempfile
import time

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LEDGER = os.path.join(ROOT, ".cache", "reflection", "ledger.json")
MAX_AGE = 4 * 60 * 60

# Code source qui exige une reflexion. On exclut le Markdown (docs) et les configs
# d'outillage ; le visuel est gere par design_evidence, pas ici.
CODE_EXTS = {
    ".kt", ".kts", ".java", ".py", ".cpp", ".cc", ".cxx", ".c", ".h", ".hpp", ".hh",
    ".gradle", ".sh", ".bash", ".js", ".ts", ".tsx", ".jsx", ".m", ".mm", ".rs",
    ".go", ".swift", ".rb", ".php", ".cs", ".scala", ".lua",
}
VISUAL_PREFIXES = (
    "app/src/main/java/com/eartraining/",
    "app/src/main/java/com/eartraining/ui/",
    "app/src/main/java/com/eartraining/ui/",
    "app/src/main/res/drawable/",
)
MIN_CRITIQUE = 3
MIN_ANSWER = 30


def is_visual(path):
    if path.startswith(VISUAL_PREFIXES):
        return True
    if path.startswith("design/"):
        return not (path.endswith(".md") and not path.endswith("INDEX.md"))
    return False


def is_code(path):
    if is_visual(path):
        return False
    return os.path.splitext(path)[1].lower() in CODE_EXTS


def sha(path):
    try:
        with open(os.path.join(ROOT, path), "rb") as f:
            return hashlib.sha256(f.read()).hexdigest()
    except OSError:
        return None


def load():
    try:
        with open(LEDGER, encoding="utf-8") as f:
            return json.load(f)
    except (OSError, ValueError):
        return None


def save(d):
    os.makedirs(os.path.dirname(LEDGER), exist_ok=True)
    with open(LEDGER, "w", encoding="utf-8") as f:
        json.dump(d, f, ensure_ascii=False, indent=2)


def staged_files():
    try:
        out = subprocess.run(["git", "diff", "--cached", "--name-only"],
                             capture_output=True, text=True, timeout=10, cwd=ROOT).stdout
    except Exception:                                            # noqa: BLE001
        return []
    return [l.strip() for l in out.splitlines() if l.strip()]


def validate(d, staged, now=None):
    """Rend (ok, [erreurs]). `staged` = fichiers de l'index git a couvrir."""
    now = time.time() if now is None else now
    errors = []
    if not d:
        return False, ["aucun ledger de reflexion (.cache/reflection/ledger.json)"]
    age = now - d.get("ts", 0)
    if age < -60:
        errors.append("ledger horodate dans le futur (horloge ou fichier suspect)")
    elif age > MAX_AGE:
        errors.append(f"ledger expire ({int(age // 60)} min > {MAX_AGE // 60} min)")
    files = d.get("files") or {}
    for path in staged:
        if not os.path.exists(os.path.join(ROOT, path)):
            continue  # suppression : rien a relire
        if path not in files:
            errors.append(f"fichier non couvert par la reflexion : {path}")
        elif files[path] != sha(path):
            errors.append(f"fichier modifie apres la reflexion (hash) : {path}")
    critique = [c for c in (d.get("critique") or []) if isinstance(c, dict)]
    good = [c for c in critique if len(str(c.get("answer", "")).strip()) >= MIN_ANSWER]
    if len(good) < MIN_CRITIQUE:
        errors.append(f"critique insuffisante : {len(good)}/{MIN_CRITIQUE} reponses "
                      f"de plus de {MIN_ANSWER} caracteres")
    if not [x for x in (d.get("user_criteria") or []) if str(x).strip()]:
        errors.append("aucun critere utilisateur vise (user_criteria vide)")
    scope = d.get("scope", "code")
    if scope in ("design", "mixed"):
        pe = [p for p in (d.get("per_element") or []) if str(p.get("decision", "")).strip()]
        if not pe:
            errors.append("scope design/mixed : aucune note element-par-element (bouton par bouton)")
    v = d.get("verification") or {}
    if not (v.get("level") in ("L1", "L2", "L3", "L4") or str(v.get("gap", "")).strip()):
        errors.append("aucune verification (niveau L1-L4) ni ecart assume (gap)")
    return (not errors), errors


def cmd_init(a):
    d = {"ts": time.time(), "task": a.task, "scope": a.scope, "files": {},
         "critique": [], "user_criteria": [], "per_element": [], "verification": {}}
    save(d)
    print(f"ledger initialise : scope={a.scope} — {a.task[:80]}")
    return 0


def cmd_record(a):
    d = load() or {"ts": time.time(), "task": "", "scope": "code", "files": {},
                   "critique": [], "user_criteria": [], "per_element": [], "verification": {}}
    d["ts"] = time.time()
    if a.task:
        d["task"] = a.task
    if a.scope:
        d["scope"] = a.scope
    for path in (a.files or []):
        h = sha(path)
        if h is None:
            print(f"  ignore (introuvable) : {path}", file=sys.stderr)
        else:
            d.setdefault("files", {})[path] = h
    for c in (a.critique or []):
        if "|" not in c:
            print(f"  critique ignoree (format Q|A attendu) : {c}", file=sys.stderr)
            continue
        q, ans = c.split("|", 1)
        d.setdefault("critique", []).append({"question": q.strip(), "answer": ans.strip()})
    for x in (a.criteria or []):
        d.setdefault("user_criteria", []).append(x.strip())
    for p in (a.per_element or []):
        parts = p.split("|")
        if len(parts) < 2:
            print(f"  per-element ignore (element|decision[|pourquoi]) : {p}", file=sys.stderr)
            continue
        d.setdefault("per_element", []).append({
            "element": parts[0].strip(),
            "decision": parts[1].strip(),
            "why": (parts[2].strip() if len(parts) > 2 else ""),
        })
    if a.verify:
        parts = a.verify.split("|")
        d["verification"] = {"level": parts[0].strip(),
                             "command": (parts[1].strip() if len(parts) > 1 else ""),
                             "result": (parts[2].strip() if len(parts) > 2 else "")}
    if a.gap:
        d["verification"] = {"gap": a.gap.strip()}
    save(d)
    print(f"ledger mis a jour : {len(d['critique'])} critiques, "
          f"{len(d['files'])} fichiers, verification={d.get('verification')}")
    return 0


def cmd_check(a):
    if os.environ.get("REFLECT_OK") == "1":
        print("REFLECT_OK=1 : gate de reflexion contourne (conscient)")
        return 0
    staged = [f for f in staged_files() if is_code(f)]
    if not staged:
        print("aucun fichier de code indexe : reflexion non requise")
        return 0
    ok, errors = validate(load(), staged)
    if ok:
        print(f"reflexion valide : {len(staged)} fichier(s) de code couverts")
        return 0
    print("COMMIT REFUSE : reflexion insuffisante sur le code.", file=sys.stderr)
    for e in errors[:8]:
        print(f"  - {e}", file=sys.stderr)
    print("  init   : python3 tools/reflection_gate.py init --task '<brief>' --scope code", file=sys.stderr)
    print("  record : python3 tools/reflection_gate.py record --files <f,...> "
          "--critique 'Q|A' --criteria '<critere>' --verify 'L2|<cmd>|<result>'", file=sys.stderr)
    print("  echappement : REFLECT_OK=1 git commit ...", file=sys.stderr)
    return 1


def cmd_status(a):
    d = load()
    if not d:
        print("aucun ledger de reflexion")
        return 1
    age = int(time.time() - d.get("ts", 0))
    print(f"ledger : scope={d.get('scope')} age={age // 60} min "
          f"critiques={len(d.get('critique', []))} fichiers={len(d.get('files', {}))} "
          f"verification={d.get('verification')}")
    print(f"  tache : {d.get('task', '')[:100]}")
    return 0 if age <= MAX_AGE else 1


def cmd_stress(a):
    """Auto-test : le gate doit refuser l'insuffisant et accepter le suffisant."""
    now = time.time()
    good = {
        "ts": now, "task": "t", "scope": "code", "files": {},
        "critique": [{"question": f"q{i}", "answer": "x" * 40} for i in range(3)],
        "user_criteria": ["l'utilisateur veut un rendu correct"],
        "per_element": [], "verification": {"level": "L2", "command": "c", "result": "r"},
    }
    # Fichier reel : un fichier indexe qui existe doit etre couvert ; son hash doit correspondre.
    tmp = os.path.join("tools", "_reflect_stress_tmp.py")
    abs_tmp = os.path.join(ROOT, tmp)
    with open(abs_tmp, "w") as f:
        f.write("# stress\n")
    try:
        covered = {**good, "files": {tmp: sha(tmp)}}
        cases = [
            ("ledger absent refuse", validate(None, [tmp])[0] is False),
            ("suffisant accepte", validate(good, [])[0] is True),
            ("fichier non couvert refuse", validate(good, [tmp])[0] is False),
            ("fichier couvert accepte", validate(covered, [tmp])[0] is True),
            ("hash change refuse",
             validate({**covered, "files": {tmp: "deadbeef"}}, [tmp])[0] is False),
            ("suppression (fichier absent) toleree",
             validate(good, ["tools/_absent_supprime.py"])[0] is True),
            ("critique trop courte refusee",
             validate({**good, "critique": good["critique"][:1]}, [])[0] is False),
            ("critere vide refuse", validate({**good, "user_criteria": []}, [])[0] is False),
            ("sans verification refuse",
             validate({**good, "verification": {}}, [])[0] is False),
            ("gap assume accepte", validate({**good, "verification": {"gap": "pas de build"}}, [])[0] is True),
            ("expire refuse", validate({**good, "ts": now - MAX_AGE - 10}, [])[0] is False),
            ("scope design sans per-element refuse",
             validate({**good, "scope": "design"}, [])[0] is False),
            ("scope design avec per-element accepte",
             validate({**good, "scope": "design",
                       "per_element": [{"element": "b", "decision": "d", "why": "w"}]}, [])[0] is True),
            ("is_code(.kt) vrai", is_code("app/src/main/java/com/soundstage/mixer/viewmodel/X.kt")),
            ("is_code(.md) faux", not is_code("AGENTS/docs/x.md")),
            ("is_code(ui/.kt) faux (visuel)", not is_code("app/src/main/java/com/eartraining/ui/Y.kt")),
        ]
    finally:
        try:
            os.remove(abs_tmp)
        except OSError:
            pass
    bad = [name for name, ok in cases if not ok]
    for name, ok in cases:
        print(f"  [{'ok' if ok else 'ECHEC'}] {name}")
    if bad:
        print(f"stress : {len(bad)} echec(s)", file=sys.stderr)
        return 1
    print(f"stress : {len(cases)}/{len(cases)} ok")
    return 0


def main():
    ap = argparse.ArgumentParser(description="Gate de reflexion avant commit de code.")
    sub = ap.add_subparsers(dest="cmd", required=True)
    p = sub.add_parser("init"); p.add_argument("--task", required=True)
    p.add_argument("--scope", default="code", choices=["code", "design", "mixed"]); p.set_defaults(fn=cmd_init)
    p = sub.add_parser("record")
    p.add_argument("--task"); p.add_argument("--scope", choices=["code", "design", "mixed"])
    p.add_argument("--files", help="liste separee par des virgules")
    p.add_argument("--critique", action="append", help="Q|A (repetable)")
    p.add_argument("--criteria", action="append", help="critere utilisateur (repetable)")
    p.add_argument("--per-element", dest="per_element", action="append", help="element|decision[|pourquoi]")
    p.add_argument("--verify", help="NIVEAU|commande|resultat")
    p.add_argument("--gap", help="ecart assume a la place d'une verification")
    p.set_defaults(fn=cmd_record)
    p = sub.add_parser("check"); p.set_defaults(fn=cmd_check)
    p = sub.add_parser("status"); p.set_defaults(fn=cmd_status)
    p = sub.add_parser("stress"); p.set_defaults(fn=cmd_stress)
    a = ap.parse_args()
    if getattr(a, "files", None):
        a.files = [x.strip() for x in a.files.split(",") if x.strip()]
    return a.fn(a)


if __name__ == "__main__":
    sys.exit(main())
