#!/usr/bin/env python3
"""
extract_spec.py — transforme une image de référence en SPEC CHIFFRÉE (JSON).
Dépendances : numpy, Pillow uniquement.

Usage:
  python extract_spec.py ref.png --out spec.json
  python extract_spec.py ref.png --crop 100,40,210,640 --out spec.json   # x,y,w,h
  python extract_spec.py ref.png --axis vertical        # sens des stries (auto par défaut)

Ce que ça mesure (aucune interprétation "à l'œil") :
  - bbox de l'objet vs fond, ratio w/h
  - palette réelle (k-means) en hex + part de surface
  - profil de luminance en travers (cylindre : bords sombres/centre clair ?)
  - stries : période en px, nombre, contraste highlight/ombre
  - rayon de coin estimé, direction de lumière (haut/bas, gauche/droite)
"""
import argparse, json, sys
import numpy as np
from PIL import Image


def load(path, crop=None):
    im = Image.open(path).convert("RGB")
    if crop:
        x, y, w, h = crop
        im = im.crop((x, y, x + w, y + h))
    return im


def luminance(a):
    return 0.2126 * a[..., 0] + 0.7152 * a[..., 1] + 0.0722 * a[..., 2]


def bg_color(a):
    h, w, _ = a.shape
    pts = np.concatenate([a[0:4, :].reshape(-1, 3), a[-4:, :].reshape(-1, 3),
                          a[:, 0:4].reshape(-1, 3), a[:, -4:].reshape(-1, 3)])
    return np.median(pts, axis=0)


def object_bbox(a, tol=14):  # tol = seuil de différence au fond (somme RGB)
    bg = bg_color(a)
    d = np.abs(a.astype(float) - bg).sum(axis=2)
    mask = d > tol
    if mask.sum() < 20:
        return (0, 0, a.shape[1], a.shape[0]), mask, bg
    ys, xs = np.where(mask)
    return (int(xs.min()), int(ys.min()), int(xs.max() - xs.min() + 1), int(ys.max() - ys.min() + 1)), mask, bg


def kmeans(px, k=6, iters=12, seed=0):
    rng = np.random.default_rng(seed)
    if len(px) > 20000:
        px = px[rng.choice(len(px), 20000, replace=False)]
    px = px.astype(float)
    c = px[rng.choice(len(px), k, replace=False)]
    for _ in range(iters):
        lab = np.argmin(((px[:, None, :] - c[None]) ** 2).sum(2), axis=1)
        for i in range(k):
            m = px[lab == i]
            if len(m):
                c[i] = m.mean(0)
    lab = np.argmin(((px[:, None, :] - c[None]) ** 2).sum(2), axis=1)
    share = np.bincount(lab, minlength=k) / len(px)
    order = np.argsort(-share)
    return c[order], share[order]


def hexc(c):
    return "#%02X%02X%02X" % tuple(int(round(v)) for v in c)


def profile(lum, mask, axis, n=16):
    """Luminance moyenne en travers : axis='x' => n valeurs de gauche à droite."""
    ys, xs = np.where(mask)
    y0, y1, x0, x1 = ys.min(), ys.max() + 1, xs.min(), xs.max() + 1
    sub = lum[y0:y1, x0:x1]
    m = mask[y0:y1, x0:x1]
    sub = np.where(m, sub, np.nan)
    if axis == "x":
        col = np.nanmean(sub, axis=0)
    else:
        col = np.nanmean(sub, axis=1)
    idx = np.linspace(0, len(col) - 1, n).astype(int)
    return [round(float(col[i]), 1) for i in idx]


def stripe_analysis(lum, bbox, direction):
    """direction='horizontal' => stries horizontales (on regarde le profil vertical)."""
    x, y, w, h = bbox
    # bande centrale, loin des bords (évite les effets de cylindre/coins)
    if direction == "horizontal":
        band = lum[y:y + h, x + int(w * 0.35): x + int(w * 0.65) + 1]
        sig = band.mean(axis=1)
    else:
        band = lum[y + int(h * 0.35): y + int(h * 0.65) + 1, x:x + w]
        sig = band.mean(axis=0)
    if len(sig) < 12:
        return None
    # détrend (enlève le dégradé large) par moyenne glissante
    k = max(5, len(sig) // 8) | 1
    ker = np.ones(k) / k
    trend = np.convolve(np.pad(sig, (k // 2, k // 2), mode="edge"), ker, mode="valid")
    d = sig - trend
    amp = float(d.std())
    if amp < 0.6:
        return {"present": False, "amplitude": round(amp, 2)}
    d = d - d.mean()
    ac = np.correlate(d, d, mode="full")[len(d) - 1:]
    ac /= ac[0] + 1e-9
    # premier pic local significatif après le premier creux
    lo = 2
    while lo < len(ac) - 2 and ac[lo] < ac[lo - 1]:
        lo += 1
    hi = len(ac) // 2
    if lo >= hi:
        return {"present": False, "amplitude": round(amp, 2)}
    p = lo + int(np.argmax(ac[lo:hi]))
    strength = float(ac[p])
    if strength < 0.25:
        return {"present": False, "amplitude": round(amp, 2), "note": "pas de périodicité claire"}
    # affinage sub-pixel simple
    period = float(p)
    length = len(sig)
    return {
        "present": True,
        "direction": direction,
        "period_px": round(period, 2),
        "count": int(round(length / period)),
        "periodicity_strength": round(strength, 2),
        "amplitude_lum": round(amp, 2),
        "peak_to_valley_lum": round(float(np.percentile(d, 95) - np.percentile(d, 5)), 1),
    }


def corner_radius(mask, bbox):
    x, y, w, h = bbox
    sub = mask[y:y + h, x:x + w]
    r_max = min(w, h) // 2
    radii = []
    for corner in ("tl", "tr", "bl", "br"):
        s = sub
        if corner[0] == "b":
            s = s[::-1]
        if corner[1] == "r":
            s = s[:, ::-1]
        r = 0
        for i in range(r_max):
            row = s[i]
            if row.any():
                off = int(np.argmax(row))
            else:
                off = r_max
            if off <= 0:
                break
            r = i + 1
        radii.append(r)
    return int(np.median(radii))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("image")
    ap.add_argument("--crop", help="x,y,w,h")
    ap.add_argument("--axis", choices=["auto", "vertical", "horizontal"], default="auto",
                    help="sens des stries ; horizontal = lignes horizontales (molette verticale)")
    ap.add_argument("--k", type=int, default=6)
    ap.add_argument("--tol", type=int, default=14, help="seuil objet/fond ; monter si le halo/ombre est compté dans la bbox")
    ap.add_argument("--out", default="spec.json")
    a = ap.parse_args()

    crop = tuple(int(v) for v in a.crop.split(",")) if a.crop else None
    im = load(a.image, crop)
    arr = np.asarray(im)
    lum = luminance(arr.astype(float))
    bbox, mask, bg = object_bbox(arr, a.tol)
    x, y, w, h = bbox

    pal, share = kmeans(arr[mask] if mask.any() else arr.reshape(-1, 3), a.k)
    palette = [{"hex": hexc(c), "share": round(float(s), 3),
                "lum": round(float(luminance(c[None, None, :])[0, 0]), 1)} for c, s in zip(pal, share)]

    dirs = ["horizontal", "vertical"] if a.axis == "auto" else [a.axis]
    stripes = [s for s in (stripe_analysis(lum, bbox, d) for d in dirs) if s]
    best = None
    for s in stripes:
        if s.get("present") and (best is None or s["periodicity_strength"] > best["periodicity_strength"]):
            best = s

    px = profile(lum, mask, "x")
    py = profile(lum, mask, "y")
    sub = lum[y:y + h, x:x + w]
    top, bot = float(sub[: h // 2].mean()), float(sub[h // 2:].mean())
    left, right = float(sub[:, : w // 2].mean()), float(sub[:, w // 2:].mean())

    spec = {
        "source": a.image,
        "crop": crop,
        "image_size_px": [im.width, im.height],
        "background_hex": hexc(bg),
        "object_bbox_px": {"x": x, "y": y, "w": w, "h": h},
        "aspect_w_over_h": round(w / h, 4),
        "corner_radius_px": corner_radius(mask, bbox),
        "corner_radius_over_min_side": round(corner_radius(mask, bbox) / max(1, min(w, h)), 4),
        "corner_radius_reliable": 0 < corner_radius(mask, bbox) < min(w, h) // 2 - 1,
        "palette": palette,
        "lum_profile_across_x_16": px,
        "lum_profile_across_y_16": py,
        "cylinder_hint": {
            "edge_vs_center_lum_x": round(float(np.mean([px[0], px[-1]]) - np.mean(px[6:10])), 1),
            "edge_vs_center_lum_y": round(float(np.mean([py[0], py[-1]]) - np.mean(py[6:10])), 1),
            "reading": "négatif = bords plus sombres que le centre (effet cylindre), ~0 = plat",
        },
        "light": {
            "top_minus_bottom_lum": round(top - bot, 1),
            "left_minus_right_lum": round(left - right, 1),
            "reading": "positif = lumière venant du haut / de la gauche",
        },
        "stripes": best or {"present": False},
        "stripes_all_directions": stripes,
        "WARNING": "Mesures sur image fournie. Si la photo est en perspective, recadrer de face avant extraction.",
    }
    json.dump(spec, open(a.out, "w"), ensure_ascii=False, indent=2)

    print(f"bbox {w}x{h}px  ratio={spec['aspect_w_over_h']}  radius≈{spec['corner_radius_px']}px")
    print("palette:", ", ".join(f"{p['hex']}({int(p['share']*100)}%)" for p in palette))
    print("cylindre x/y:", spec["cylinder_hint"]["edge_vs_center_lum_x"], spec["cylinder_hint"]["edge_vs_center_lum_y"])
    print("lumière haut-bas / gauche-droite:", spec["light"]["top_minus_bottom_lum"], spec["light"]["left_minus_right_lum"])
    print("stries:", json.dumps(spec["stripes"], ensure_ascii=False))
    print("->", a.out)


if __name__ == "__main__":
    sys.exit(main())
