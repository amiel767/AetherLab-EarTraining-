#!/usr/bin/env python3
"""Task-scoped evidence ledger and scope-aware gate for ÆTHER design work.

This is an auditable process record, NOT proof of an agent's cognition. Hashes
prove which bytes were referenced; they cannot prove that a model understood them.
"""
import argparse
import hashlib
import json
import math
import os
import random
import re
import shutil
import subprocess
import sys
import tempfile
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_PATH = ROOT / ".cache" / "design" / "evidence.json"
SCOPES = ("micro", "component", "screen", "system")
CORE = {"structural-reuse-intelligence", "kit-exploitation-and-modeling",
        "visual-functional-judgment"}
EXTENDED = {"design-system", "creative-intelligence", "compose-component-design",
            "compose-visuals-footguns", "ui-ux-pro-max"}
KINDS = {"lookup", "inspect", "skill", "agent", "decision", "ux", "model", "verify"}
AGENT_ROLES = {
    "component": ("designer", "design-critic"),
    "screen": ("ux-architect", "art-director", "designer", "design-critic",
               "accessibility-auditor", "test-engineer"),
    "system": ("ux-architect", "art-director", "designer", "design-critic",
               "accessibility-auditor", "test-engineer", "architect"),
}
MAX_BYTES = 2_000_000
MAX_EVENTS = 3_000
MAX_AGE_SECONDS = 4 * 60 * 60


def digest(data):
    return hashlib.sha256(data).hexdigest()


def safe_file(root, rel):
    if not isinstance(rel, str) or not rel or "\x00" in rel:
        raise ValueError("chemin vide/invalide")
    root = Path(root).resolve()
    path = (root / rel).resolve()
    if path != root and root not in path.parents:
        raise ValueError("chemin hors du depot")
    if not path.is_file():
        raise ValueError("fichier introuvable")
    return path


def load(path=DEFAULT_PATH):
    try:
        source = Path(path)
        if source.stat().st_size > MAX_BYTES:
            return {"_corrupt": True}
        value = json.loads(source.read_text(encoding="utf-8"))
    except FileNotFoundError:
        return None
    except (OSError, ValueError, TypeError):
        return {"_corrupt": True}
    return value if isinstance(value, dict) and isinstance(value.get("events"), list) else {"_corrupt": True}


def save(data, path=DEFAULT_PATH):
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    tmp = path.with_name(path.name + ".tmp")
    tmp.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    os.replace(tmp, path)


def init_task(task, scope, path=DEFAULT_PATH):
    if scope not in SCOPES or not isinstance(task, str) or not task.strip():
        raise ValueError("brief vide ou scope invalide")
    now = time.time()
    data = {"schema": 1, "task": task.strip()[:2000], "scope": scope,
            "created_at": now, "updated_at": now, "events": []}
    save(data, path)
    return data


def add_event(kind, fields, root=ROOT, path=DEFAULT_PATH):
    if kind not in KINDS:
        raise ValueError("type d'evenement inconnu")
    data = load(path)
    if not data or data.get("_corrupt"):
        raise ValueError("initialiser une tache design avant d'ajouter des preuves")
    f = dict(fields or {})
    event = {"type": kind, "at": time.time()}
    if kind == "lookup":
        if not str(f.get("query", "")).strip() or not str(f.get("result", "")).strip():
            raise ValueError("lookup exige query et result")
        stamp = safe_file(root, ".cache/design/lookup.json")
        stamp_data = json.loads(stamp.read_text(encoding="utf-8"))
        if stamp_data.get("query") != f["query"]:
            raise ValueError("requete du stamp lookup differente de la requete enregistree")
        event.update(query=str(f["query"])[:1000], result=str(f["result"])[:2000],
                     result_sha256=digest(str(f["result"]).encode()),
                     lookup_path=".cache/design/lookup.json", lookup_sha256=digest(stamp.read_bytes()))
    elif kind == "inspect":
        rel = f.get("path", "")
        p = safe_file(root, rel)
        lines = p.read_text(encoding="utf-8", errors="replace").splitlines()
        start = int(f.get("line_start", 1))
        end = int(f.get("line_end", min(start + 30, len(lines))))
        if start < 1 or end < start or end > len(lines):
            raise ValueError("plage de lignes invalide")
        event.update(path=rel, line_start=start, line_end=end,
                     sha256=digest(p.read_bytes()),
                     excerpt_sha256=digest("\n".join(lines[start-1:end]).encode()))
    elif kind == "skill":
        name, rel = str(f.get("name", "")).strip(), f.get("path", "")
        if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{0,100}", name):
            raise ValueError("nom de skill invalide")
        p = safe_file(root, rel)
        if p.name != "SKILL.md" or p.parent.name != name:
            raise ValueError("chemin du skill doit etre <nom>/SKILL.md")
        event.update(name=name, applied=f.get("applied") is True,
                     path=rel, skill_sha256=digest(p.read_bytes()))
    elif kind == "agent":
        name, status = str(f.get("name", "")).strip(), f.get("status")
        evidence = str(f.get("evidence", "")).strip()
        if not name or status not in ("invoked", "unavailable", "analysis_fallback") or len(evidence) < 8:
            raise ValueError("agent/status/evidence invalide: evidence >= 8 caracteres requis")
        event.update(name=name, status=status, evidence=evidence[:500])
    elif kind == "decision":
        candidate, action, reason = str(f.get("candidate", "")).strip(), f.get("action"), str(f.get("reason", "")).strip()
        if not candidate or action not in ("reuse", "adapt", "compose", "transform", "reject") or len(reason) < 8:
            raise ValueError("decision exige candidat, action valide et raison (8 caracteres)")
        event.update(candidate=candidate, action=action, reason=reason[:500],
                     source_path=str(f.get("source_path", "")))
    elif kind == "ux":
        keys = ("job", "success", "flow", "states", "acceptance")
        if any(not str(f.get(k, "")).strip() for k in keys):
            raise ValueError("contrat UX incomplet")
        event.update({k: str(f[k])[:2000] for k in keys})
    elif kind == "model":
        keys = ("source", "geometry", "semantics", "surface", "behavior", "composition", "implementation")
        if any(not str(f.get(k, "")).strip() for k in keys):
            raise ValueError("modelage incomplet")
        event.update({k: str(f[k])[:1000] for k in keys})
        event["strategies"] = f.get("strategies", [])
    else:
        if not str(f.get("command", "")).strip() or not str(f.get("result", "")).strip():
            raise ValueError("verification exige command et result")
        capture = str(f.get("capture", "")).strip()
        if not capture:
            raise ValueError("verification exige une capture reelle")
        capture_file = safe_file(root, capture)
        event.update(command=str(f["command"])[:500], result=str(f["result"])[:1000],
                     capture=capture, capture_sha256=digest(capture_file.read_bytes()),
                     interactions=str(f.get("interactions", ""))[:1000],
                     critic=str(f.get("critic", ""))[:1000])
    data["events"].append(event)
    data["updated_at"] = time.time()
    save(data, path)
    return event


def required(scope):
    r = {"lookup": 1, "inspect": 1, "skill": 3, "decision": 1, "verify": 1}
    if scope in ("component", "screen", "system"):
        r.update(skill=8, ux=1)
    if scope in AGENT_ROLES:
        r["agent"] = len(AGENT_ROLES[scope])
    if scope == "system":
        r["verify"] = 2
    return r


def validate(data, root=ROOT, staged_visuals=None, now=None, ledger_path=None):
    now = time.time() if now is None else now
    errors = []
    if not isinstance(data, dict) or data.get("_corrupt"):
        return False, ["preuve absente ou JSON corrompu"], {"events": 0}
    if type(data.get("schema")) is not int or data.get("schema") != 1:
        errors.append("version de schema absente/inconnue")
    if not str(data.get("task", "")).strip():
        errors.append("brief/tache absent")
    scope = data.get("scope")
    if scope not in SCOPES:
        return False, errors + ["scope absent/invalide"], {"events": len(data.get("events", []))}
    created, updated = data.get("created_at"), data.get("updated_at")
    valid_num = lambda x: type(x) in (int, float) and math.isfinite(x)
    if not valid_num(created) or not valid_num(updated):
        errors.append("horodatage absent/invalide")
    elif created > now + 60 or updated > now + 60 or updated < created:
        errors.append("horodatages incoherents/dans le futur")
    events = data.get("events")
    if not isinstance(events, list):
        return False, errors + ["liste evenements invalide"], {"events": 0}
    if len(events) > MAX_EVENTS:
        return False, errors + ["trop d'evenements dans le ledger"], {"events": len(events)}
    counts = {k: 0 for k in KINDS}
    skills, decisions, inspected_paths = set(), [], set()
    for i, e in enumerate(events):
        if not isinstance(e, dict) or e.get("type") not in KINDS:
            errors.append("evenement %d: format/type invalide" % i)
            continue
        kind = e["type"]
        errors_before = len(errors)
        at = e.get("at")
        if not valid_num(at) or at > now + 60 or (valid_num(created) and at < created - 1):
            errors.append("evenement %d: horodatage invalide" % i)
        if kind == "lookup":
            if not str(e.get("query", "")).strip() or not str(e.get("result", "")).strip():
                errors.append("evenement %d: lookup incomplet" % i)
            elif e.get("result_sha256") and digest(str(e.get("result")).encode()) != e.get("result_sha256"):
                errors.append("evenement %d: resultat de lookup altere" % i)
        elif kind == "inspect":
            try:
                p = safe_file(root, e.get("path", ""))
                raw = p.read_bytes()
                lines = raw.decode("utf-8", errors="replace").splitlines()
                start, end = int(e.get("line_start", 0)), int(e.get("line_end", 0))
                if not re.fullmatch(r"[0-9a-f]{64}", str(e.get("sha256", ""))) or digest(raw) != e.get("sha256"):
                    errors.append("evenement %d: source modifiee/empreinte invalide" % i)
                elif not (1 <= start <= end <= len(lines)):
                    errors.append("evenement %d: plage source invalide" % i)
                elif digest("\n".join(lines[start-1:end]).encode()) != e.get("excerpt_sha256"):
                    errors.append("evenement %d: empreinte extrait invalide" % i)
                else:
                    inspected_paths.add(e.get("path"))
            except (ValueError, OSError, TypeError):
                errors.append("evenement %d: source introuvable/invalide" % i)
        elif kind == "skill":
            name, rel = e.get("name"), e.get("path")
            if not isinstance(name, str) or not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]{0,100}", name) or type(e.get("applied")) is not bool:
                errors.append("evenement %d: skill invalide" % i)
                continue
            try:
                p = safe_file(root, rel)
                if p.name != "SKILL.md" or p.parent.name != name or digest(p.read_bytes()) != e.get("skill_sha256"):
                    errors.append("evenement %d: fichier skill absent/modifie" % i)
                elif e["applied"]:
                    skills.add(name)
            except (ValueError, OSError, TypeError):
                errors.append("evenement %d: chemin skill invalide" % i)
        elif kind == "agent":
            if (not str(e.get("name", "")).strip()
                    or e.get("status") not in ("invoked", "unavailable", "analysis_fallback")
                    or len(str(e.get("evidence", "")).strip()) < 8):
                errors.append("evenement %d: trace agent/evidence invalide" % i)
        elif kind == "decision":
            valid = (str(e.get("candidate", "")).strip()
                     and e.get("action") in ("reuse", "adapt", "compose", "transform", "reject")
                     and len(str(e.get("reason", "")).strip()) >= 8
                     and (e.get("candidate") == "modeling-not-applicable" or str(e.get("source_path", "")).strip()))
            if not valid:
                errors.append("evenement %d: decision invalide" % i)
            else:
                decisions.append(e)
        elif kind == "ux":
            if any(not str(e.get(k, "")).strip() for k in ("job", "success", "flow", "states", "acceptance")):
                errors.append("evenement %d: contrat UX incomplet" % i)
        elif kind == "model":
            if any(not str(e.get(k, "")).strip() for k in ("source", "geometry", "semantics", "surface", "behavior", "composition", "implementation")):
                errors.append("evenement %d: modelage incomplet" % i)
        elif kind == "verify":
            if not str(e.get("command", "")).strip() or not str(e.get("result", "")).strip():
                errors.append("evenement %d: verification incomplete" % i)
            try:
                capture = safe_file(root, e.get("capture", ""))
                if digest(capture.read_bytes()) != e.get("capture_sha256"):
                    errors.append("evenement %d: capture absente/modifiee" % i)
            except (ValueError, OSError, TypeError):
                errors.append("evenement %d: capture absente/invalide" % i)
            if scope in ("component", "screen", "system") and (
                    not str(e.get("interactions", "")).strip() or not str(e.get("critic", "")).strip()):
                errors.append("evenement %d: interactions/critique independante absentes" % i)
        if len(errors) == errors_before:
            counts[kind] += 1
    lookups = [e for e in events if isinstance(e, dict) and e.get("type") == "lookup"]
    if lookups:
        latest = lookups[-1]
        try:
            stamp = safe_file(root, latest.get("lookup_path", ""))
            stamp_data = json.loads(stamp.read_text(encoding="utf-8"))
            if digest(stamp.read_bytes()) != latest.get("lookup_sha256") or stamp_data.get("query") != latest.get("query"):
                errors.append("dernier stamp lookup modifie/incoherent")
        except (ValueError, OSError, TypeError, json.JSONDecodeError):
            errors.append("dernier stamp lookup absent/invalide")
    if valid_num(updated):
        if now - updated > MAX_AGE_SECONDS:
            errors.append("ledger design expire (plus de 4 heures sans mise a jour)")
        for i, e in enumerate(events):
            if isinstance(e, dict) and valid_num(e.get("at")) and e["at"] > updated + 1:
                errors.append("evenement %d posterieur a updated_at" % i)
    for kind, minimum in required(scope).items():
        if counts[kind] < minimum:
            errors.append("%s: %d/%d preuve(s) requise(s)" % (kind, counts[kind], minimum))
    missing = CORE - skills
    if missing:
        errors.append("skills fondamentaux non appliques: " + ", ".join(sorted(missing)))
    if scope in ("component", "screen", "system") and EXTENDED - skills:
        errors.append("skills etendus non appliques: " + ", ".join(sorted(EXTENDED - skills)))
    if not decisions:
        errors.append("aucune decision de reuse/adapt/compose/transform/reject justifiee")
    for decision in decisions:
        if decision.get("candidate") != "modeling-not-applicable" and decision.get("source_path") not in inspected_paths:
            errors.append("decision %s sans source correspondante inspectee" % decision.get("candidate"))
    if scope in ("component", "screen", "system") and not counts["ux"]:
        errors.append("contrat UX absent")
    if scope in ("component", "screen", "system") and not counts["model"]:
        if not any(d.get("candidate") == "modeling-not-applicable" for d in decisions):
            errors.append("modelage absent (ou exemption motivee)")
    if scope in AGENT_ROLES:
        recorded = {e.get("name") for e in events if isinstance(e, dict)
                    and e.get("type") == "agent" and e.get("status") in ("invoked", "analysis_fallback")}
        missing_roles = set(AGENT_ROLES[scope]) - recorded
        if missing_roles:
            errors.append("roles specialises sans invocation/fallback: " + ", ".join(sorted(missing_roles)))
    if staged_visuals:
        newest = max((Path(root, p).stat().st_mtime for p in staged_visuals if Path(root, p).exists()), default=0)
        ledger = Path(ledger_path or DEFAULT_PATH)
        if ledger.exists() and ledger.stat().st_mtime + 1 < newest:
            errors.append("preuves plus anciennes que le code visuel staged")
        lookup_at = [e.get("at") for e in events
                     if isinstance(e, dict) and e.get("type") == "lookup" and valid_num(e.get("at"))]
        if not lookup_at:
            errors.append("aucune recherche de design enregistree avant le code visuel")
        elif max(lookup_at) + 1 < newest:
            errors.append("recherche de design anterieure au fichier visuel staged")
    return not errors, errors, {"events": len(events), "counts": counts, "skills": sorted(skills),
                                "inspected_sources": counts["inspect"], "decisions": len(decisions), "scope": scope}


def _stress():
    """10,504 deterministic synthetic scenarios plus positive scope matrix."""
    rng = random.Random(20261127)
    total = 0
    with tempfile.TemporaryDirectory(prefix="eartraining-design-evidence-") as td:
        root = Path(td)
        def valid(scope="micro"):
            src = root / "source.kt"; src.write_text("package test\nfun Widget() = Unit\n")
            now = 1800000000.0
            d = {"schema": 1, "task": "Build a reusable control", "scope": scope,
                 "created_at": now-20, "updated_at": now-1, "events": []}
            def ev(kind, **kw): d["events"].append({"type": kind, "at": now-10, **kw})
            stamp = root / ".cache" / "design" / "lookup.json"; stamp.parent.mkdir(parents=True, exist_ok=True); stamp.write_text('{"ts": 1800000000, "query": "knob state"}')
            ev("lookup", query="knob state", result="M048 S009",
               result_sha256=digest(b"M048 S009"),
               lookup_path=".cache/design/lookup.json", lookup_sha256=digest(stamp.read_bytes()))
            lines = src.read_text().splitlines()
            ev("inspect", path="source.kt", line_start=1, line_end=2,
               sha256=digest(src.read_bytes()), excerpt_sha256=digest("\n".join(lines).encode()))
            for name in CORE | (EXTENDED if scope != "micro" else set()):
                sf = root / "skills" / name / "SKILL.md"; sf.parent.mkdir(parents=True, exist_ok=True); sf.write_text("# "+name+"\n")
                ev("skill", name=name, applied=True, path="skills/"+name+"/SKILL.md", skill_sha256=digest(sf.read_bytes()))
            ev("decision", candidate="M048", action="adapt", reason="API fits; adapt state contract", source_path="source.kt")
            capture = root / "capture.png"; capture.write_bytes(b"synthetic-capture")
            ev("verify", command="./gradlew test", result="BUILD SUCCESSFUL",
               capture="capture.png", capture_sha256=digest(capture.read_bytes()),
               interactions="drag updated value" if scope != "micro" else "",
               critic="no blocking findings" if scope != "micro" else "")
            if scope != "micro":
                ev("ux", job="Adjust volume", success="value changes", flow="drag->update", states="idle/drag/error", acceptance="persist value")
                ev("model", source="M048", geometry="radial", semantics="gain", surface="matte", behavior="drag", composition="dial", implementation="Canvas")
            for role in AGENT_ROLES.get(scope, ()):
                ev("agent", name=role, status="analysis_fallback",
                   evidence="labelled specialist analysis simulation")
            if scope == "system":
                ev("verify", command="./gradlew connectedCheck", result="2 device suites passed",
                   capture="capture.png", capture_sha256=digest(capture.read_bytes()),
                   interactions="navigation and state persistence passed",
                   critic="no blocking findings")
            return d
        for scope in SCOPES:
            ok, errors, _ = validate(valid(scope), root=root, now=1800000000.0)
            assert ok, (scope, errors)
            total += 1
        # 3,000 omissions across required evidence types
        base = valid("component")
        for i in range(3000):
            d = json.loads(json.dumps(base))
            kind = rng.choice(["lookup", "inspect", "skill", "decision", "verify", "ux", "model", "agent"])
            ix = [j for j, e in enumerate(d["events"]) if e["type"] == kind]
            if ix: del d["events"][rng.choice(ix)]
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok, (i, kind)
            # causal : le refus doit nommer la preuve retiree, pas n'importe quelle autre erreur
            assert any(x.startswith(kind + ":") or kind in x.lower() for x in errors), (i, kind, errors)
            total += 1
        # 2,000 schema, timestamp and event-shape corruptions
        base = valid("screen")
        for i in range(2000):
            d = json.loads(json.dumps(base))
            attack = rng.randrange(6)
            if attack == 0: d["schema"] = rng.choice([None, -1, "1", 999])
            elif attack == 1: d["created_at"] = float("nan")
            elif attack == 2: d["updated_at"] = 1800000100.0
            elif attack == 3: d["scope"] = rng.choice(["", "enterprise", None, 1])
            elif attack == 4: d["events"].append(rng.choice([None, [], "x", {"type": "evil"}]))
            else: d["events"][0]["at"] = 1900000000.0
            assert not validate(d, root=root, now=1800000000.0)[0], (i, attack)
            total += 1
        # 1,000 forged skill/decision attestations
        for i in range(1000):
            d = valid("component")
            if i % 3 == 0:
                ix = next(j for j, e in enumerate(d["events"]) if e["type"] == "skill")
                d["events"][ix]["applied"] = "true"
            elif i % 3 == 1:
                ix = next(j for j, e in enumerate(d["events"]) if e["type"] == "decision")
                d["events"][ix]["action"] = "approve"
            else:
                ix = next(j for j, e in enumerate(d["events"]) if e["type"] == "agent")
                d["events"][ix]["status"] = "unavailable"
            assert not validate(d, root=root, now=1800000000.0)[0], i
            total += 1
        # 1,500 source mutation checks
        for i in range(1500):
            d = valid("micro"); (root / "source.kt").write_text("// mutated "+str(i))
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("source modifiee" in x for x in errors)
            total += 1
        # 500 repeated lookup updates: only the newest stamp must match the newest event.
        for i in range(500):
            d = valid("micro")
            stamp = root / ".cache" / "design" / "lookup.json"
            query = "repeat lookup " + str(i)
            stamp.write_text(json.dumps({"ts": 1800000000, "query": query}))
            d["events"].append({"type": "lookup", "at": 1799999990, "query": query,
                                "result": "M048", "lookup_path": ".cache/design/lookup.json",
                                "lookup_sha256": digest(stamp.read_bytes())})
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert ok, (i, errors)
            total += 1
        # 500 lookup-stamp tampering checks
        for i in range(500):
            d = valid("micro")
            (root / ".cache" / "design" / "lookup.json").write_text("forged lookup " + str(i))
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("stamp lookup" in x for x in errors)
            total += 1
        # 500 capture tampering checks
        for i in range(500):
            d = valid("micro")
            (root / "capture.png").write_bytes(b"tampered capture " + str(i).encode())
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("capture absente/modifiee" in x for x in errors)
            total += 1
        # 1,500 traversal/missing-file checks
        base = valid("micro")
        bad = ["../secret", "/etc/passwd", "", "..", "source.kt/child", "\x00"]
        for _ in range(1500):
            d = json.loads(json.dumps(base))
            d["events"][1]["path"] = rng.choice(bad)
            assert not validate(d, root=root, now=1800000000.0)[0]
            total += 1
        # --- regles qui n'avaient aucun scenario (test de mutation, 2026-11-27) ---
        for i in range(300):
            d = valid("component")
            d["events"] = [e for e in d["events"] if not (e["type"] == "skill" and e["name"] in CORE)]
            for name in ("design-critique", "accessibility-engineering", "test-engineer"):
                sf = root / "skills" / name / "SKILL.md"
                sf.parent.mkdir(parents=True, exist_ok=True); sf.write_text("# " + name + "\n")
                d["events"].append({"type": "skill", "at": 1799999990, "name": name, "applied": True,
                                    "path": "skills/" + name + "/SKILL.md",
                                    "skill_sha256": digest(sf.read_bytes())})
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("fondamentaux" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):
            d = valid("micro")
            d["created_at"] = 1800000000.0 - 6 * 3600
            d["updated_at"] = 1800000000.0 - 5 * 3600
            for e in d["events"]:
                e["at"] = 1800000000.0 - 5.5 * 3600
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("expire" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):
            d = valid("micro")
            stamp = root / ".cache" / "design" / "lookup.json"
            stamp.write_text(json.dumps({"ts": 1800000000, "query": "knob state", "pad": i}))
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("stamp lookup" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):
            d = valid("micro")
            (root / "skills" / "kit-exploitation-and-modeling" / "SKILL.md").write_text("# mutated " + str(i))
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("skill absent/modifie" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):
            d = valid("micro")
            (root / "other.kt").write_text("package other\n")
            next(e for e in d["events"] if e["type"] == "decision")["source_path"] = "other.kt"
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("sans source correspondante" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):
            d = valid("micro")
            e = next(x for x in d["events"] if x["type"] == "lookup")
            e["result"] = "M999 invente"
            ok, errors, _ = validate(d, root=root, now=1800000000.0)
            assert not ok and any("resultat de lookup altere" in x for x in errors), (i, errors)
            total += 1
        outside = root.parent / "eartraining-outside-probe.txt"
        outside.write_text("outside the repository\n")
        for i in range(200):
            try:
                safe_file(root, "../" + outside.name)
                raise AssertionError("traversee acceptee: %d" % i)
            except ValueError as exc:
                assert "hors du depot" in str(exc), (i, exc)
            d = valid("micro")
            d["events"][1].update(path="../" + outside.name, line_start=1, line_end=1,
                                  sha256=digest(outside.read_bytes()),
                                  excerpt_sha256=digest(outside.read_text().splitlines()[0].encode()))
            assert not validate(d, root=root, now=1800000000.0)[0]
            total += 1
        # fraicheur : la recherche doit precede la derniere modification visuelle
        ledger = root / "ledger.json"
        vis = root / "Visual.kt"; vis.write_text("// visual\n")
        vis2 = root / "Visual2.kt"; vis2.write_text("// visual 2\n")
        for i in range(200):                      # lookup posterieur : accepte
            d = valid("micro"); ledger.write_text("{}")
            os.utime(ledger, (1799999999, 1799999999)); os.utime(vis, (1799999900, 1799999900))
            ok, errors, _ = validate(d, root=root, now=1800000000.0,
                                     staged_visuals=["Visual.kt"], ledger_path=ledger)
            assert ok, (i, errors)
            total += 1
        for i in range(200):                      # lookup anterieur : refuse
            d = valid("micro"); ledger.write_text("{}")
            os.utime(ledger, (1799999995, 1799999995)); os.utime(vis, (1800000000, 1800000000))
            ok, errors, _ = validate(d, root=root, now=1800000000.0,
                                     staged_visuals=["Visual.kt"], ledger_path=ledger)
            assert not ok and any("recherche de design anterieure" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):                      # lot de fichiers : le plus recent decide
            d = valid("micro"); ledger.write_text("{}")
            os.utime(ledger, (1799999995, 1799999995))
            os.utime(vis, (1799999900, 1799999900)); os.utime(vis2, (1800000000, 1800000000))
            ok, errors, _ = validate(d, root=root, now=1800000000.0,
                                     staged_visuals=["Visual.kt", "Visual2.kt"], ledger_path=ledger)
            assert not ok and any("recherche de design anterieure" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):                      # ledger plus vieux que le visuel, lookup a jour
            d = valid("micro"); ledger.write_text("{}")
            d["created_at"] = 1799999980.0
            d["updated_at"] = 1800000000.0
            for e in d["events"]:
                e["at"] = 1800000000.0
            os.utime(ledger, (1799999900, 1799999900)); os.utime(vis, (1800000000, 1800000000))
            ok, errors, _ = validate(d, root=root, now=1800000000.0,
                                     staged_visuals=["Visual.kt"], ledger_path=ledger)
            assert not ok and any("plus anciennes que le code visuel" in x for x in errors), (i, errors)
            total += 1
        for i in range(200):                      # aucune recherche enregistree
            d = valid("micro"); ledger.write_text("{}")
            d["events"] = [e for e in d["events"] if e["type"] != "lookup"]
            os.utime(ledger, (1800000000, 1800000000)); os.utime(vis, (1799999900, 1799999900))
            ok, errors, _ = validate(d, root=root, now=1800000000.0,
                                     staged_visuals=["Visual.kt"], ledger_path=ledger)
            assert not ok and any("aucune recherche de design" in x for x in errors), (i, errors)
            total += 1
    print("design evidence stress: %d scenarios PASS (seed=20261127)" % total)
    return 0


MUTATIONS = (
    ("empreinte de la source inspectee", 'digest(raw) != e.get("sha256")', "False"),
    ("horodatage dans le futur", "elif created > now + 60 or updated > now + 60 or updated < created:", "elif False:"),
    ("roles specialises manquants", "missing_roles = set(AGENT_ROLES[scope]) - recorded", "missing_roles = set()"),
    ("empreinte de la capture", 'if digest(capture.read_bytes()) != e.get("capture_sha256"):', "if False:"),
    ("skills fondamentaux", "missing = CORE - skills", "missing = set()"),
    ("expiration du ledger", "if now - updated > MAX_AGE_SECONDS:", "if False:"),
    ("empreinte du stamp lookup", 'if digest(stamp.read_bytes()) != latest.get("lookup_sha256") or stamp_data.get("query") != latest.get("query"):', "if False:"),
    ("empreinte du SKILL.md", 'or digest(p.read_bytes()) != e.get("skill_sha256")', "or False"),
    ("preuves plus anciennes que le visuel", "if ledger.exists() and ledger.stat().st_mtime + 1 < newest:", "if False:"),
    ("recherche anterieure au visuel", "elif max(lookup_at) + 1 < newest:", "elif False:"),
    ("aucune recherche enregistree", 'errors.append("aucune recherche de design enregistree avant le code visuel")', "pass"),
    ("resultat de lookup altere", 'elif e.get("result_sha256") and digest(str(e.get("result")).encode()) != e.get("result_sha256"):', "elif False:"),
    ("decision sans source inspectee", 'if decision.get("candidate") != "modeling-not-applicable" and decision.get("source_path") not in inspected_paths:', "if False:"),
    ("traversee hors du depot", "if path != root and root not in path.parents:", "if False:"),
)


def _mutate(limit=None):
    """Test de mutation du validateur : neutraliser une regle doit faire echouer _stress().

    Chaque mutation s'applique a une COPIE du fichier dans un dossier temporaire :
    le fichier du depot n'est jamais ecrit, donc la restauration est garantie par
    construction (aucun try/finally ne peut echouer).
    """
    source = Path(__file__).read_text(encoding="utf-8")
    rows, survivors = [], []
    with tempfile.TemporaryDirectory(prefix="eartraining-design-mutate-") as td:
        target = Path(td) / "tools" / "design_evidence.py"
        target.parent.mkdir(parents=True, exist_ok=True)
        for name, old, new in MUTATIONS[:limit]:
            if old not in source:
                rows.append((name, "motif introuvable", "DETECTED", "ECHEC"))
                survivors.append(name)
                continue
            target.write_text(source.replace(old, new, 1), encoding="utf-8")
            run = subprocess.run([sys.executable, str(target), "stress"],
                                 cwd=td, capture_output=True, text=True)
            observed = "DETECTED" if run.returncode != 0 else "SURVIVED"
            verdict = "ok" if observed == "DETECTED" else "ECHEC"
            rows.append((name, observed, "DETECTED", verdict))
            if observed != "DETECTED":
                survivors.append(name)
    print("%-36s %-10s %-10s %s" % ("regle neutralisee", "observe", "attendu", "verdict"))
    for row in rows:
        print("%-36s %-10s %-10s %s" % row)
    print("mutations: %d | detectees: %d | survivantes: %d"
          % (len(rows), len(rows) - len(survivors), len(survivors)))
    if survivors:
        print("REGRESSION : ces regles ne sont couvertes par aucun scenario : "
              + ", ".join(survivors), file=sys.stderr)
        return 1
    return 0


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    sub = ap.add_subparsers(dest="cmd", required=True)
    p = sub.add_parser("init"); p.add_argument("--task", required=True); p.add_argument("--scope", required=True, choices=SCOPES)
    p = sub.add_parser("record"); p.add_argument("--type", required=True, choices=sorted(KINDS)); p.add_argument("--json", required=True)
    sub.add_parser("check"); sub.add_parser("status"); sub.add_parser("stress")
    p = sub.add_parser("mutate"); p.add_argument("--limit", type=int, default=None)
    a = ap.parse_args()
    try:
        if a.cmd == "init":
            init_task(a.task, a.scope); print("tache design initialisee"); return 0
        if a.cmd == "record":
            add_event(a.type, json.loads(a.json)); print("preuve ajoutee: "+a.type); return 0
        if a.cmd == "status":
            print(json.dumps(load() or {"status": "absent"}, ensure_ascii=False, indent=2)); return 0
        if a.cmd == "stress": return _stress()
        if a.cmd == "mutate": return _mutate(a.limit)
        ok, errors, metrics = validate(load())
        print(json.dumps({"ok": ok, "metrics": metrics, "errors": errors}, ensure_ascii=False, indent=2))
        return 0 if ok else 1
    except (ValueError, OSError, json.JSONDecodeError) as exc:
        print("refus: "+str(exc), file=sys.stderr); return 2


if __name__ == "__main__":
    sys.exit(main())
