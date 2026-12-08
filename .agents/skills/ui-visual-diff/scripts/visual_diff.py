#!/usr/bin/env python3
"""
visual_diff.py — compare une capture (out) à une référence (ref) et rend un VERDICT PASS/FAIL
avec des corrections CHIFFRÉES. Dépendances : numpy, Pillow uniquement.

Usage:
  python visual_diff.py ref.png out.png
  python visual_diff.py ref.png out.png --ref-crop 95,15,215,650 --out-crop 0,0,296,1015
  python visual_diff.py ref.png out.png --report diff_report.json --preview diff.png
  python visual_diff.py ref.png out.png --strict      # seuils plus durs

Exit code : 0 = PASS, 1 = FAIL, 2 = erreur d'usage.
L'agent n'a PAS le droit de dire "terminé" tant que ce script ne retourne pas PASS.
"""
import argparse, json, sys
try:
    import numpy as np
    from PIL import Image, ImageDraw
except ModuleNotFoundError as e:          # le skill listait la dependance sans preflight
    sys.stderr.write("dependance manquante: %s. Installer : pip install numpy pillow\n" % e.name)
    sys.exit(2)

TH = {  # normal, strict
    "ssim": (0.82, 0.90),
    "deltaE": (9.0, 5.0),
    "profile_corr": (0.90, 0.96),
    "edge_corr": (0.55, 0.70),
    "aspect_err": (0.04, 0.02),
    "stripe_period_err": (0.12, 0.06),
}


def load(path, crop):
    im = Image.open(path).convert("RGB")
    if crop:
        x, y, w, h = crop
        im = im.crop((x, y, x + w, y + h))
    return im


def gray(a):
    return 0.2126 * a[..., 0] + 0.7152 * a[..., 1] + 0.0722 * a[..., 2]


def box(a, k):
    pad = k // 2
    ap = np.pad(a, pad, mode="reflect")
    c = np.cumsum(np.cumsum(ap, 0), 1)
    c = np.pad(c, ((1, 0), (1, 0)))
    s = c[k:, k:] - c[:-k, k:] - c[k:, :-k] + c[:-k, :-k]
    return s[: a.shape[0], : a.shape[1]] / (k * k)


def ssim_map(a, b, k=7):
    C1, C2 = (0.01 * 255) ** 2, (0.03 * 255) ** 2
    ma, mb = box(a, k), box(b, k)
    saa = box(a * a, k) - ma * ma
    sbb = box(b * b, k) - mb * mb
    sab = box(a * b, k) - ma * mb
    return ((2 * ma * mb + C1) * (2 * sab + C2)) / ((ma ** 2 + mb ** 2 + C1) * (saa + sbb + C2))


def to_lab(rgb):
    c = rgb / 255.0
    c = np.where(c > 0.04045, ((c + 0.055) / 1.055) ** 2.4, c / 12.92)
    M = np.array([[0.4124, 0.3576, 0.1805], [0.2126, 0.7152, 0.0722], [0.0193, 0.1192, 0.9505]])
    xyz = c @ M.T / np.array([0.95047, 1.0, 1.08883])
    f = np.where(xyz > 0.008856, np.cbrt(xyz), 7.787 * xyz + 16 / 116)
    return np.stack([116 * f[..., 1] - 16, 500 * (f[..., 0] - f[..., 1]), 200 * (f[..., 1] - f[..., 2])], -1)


def sobel_mag(g):
    gp = np.pad(g, 1, mode="edge")
    gx = (gp[:-2, 2:] + 2 * gp[1:-1, 2:] + gp[2:, 2:]) - (gp[:-2, :-2] + 2 * gp[1:-1, :-2] + gp[2:, :-2])
    gy = (gp[2:, :-2] + 2 * gp[2:, 1:-1] + gp[2:, 2:]) - (gp[:-2, :-2] + 2 * gp[:-2, 1:-1] + gp[:-2, 2:])
    return np.hypot(gx, gy)


def corr(a, b):
    a = a - a.mean(); b = b - b.mean()
    d = np.sqrt((a * a).sum() * (b * b).sum())
    return float((a * b).sum() / d) if d > 1e-9 else 1.0


def stripe_period(sig):
    if len(sig) < 12:
        return None
    k = max(5, len(sig) // 8) | 1
    trend = np.convolve(np.pad(sig, (k // 2, k // 2), mode="edge"), np.ones(k) / k, mode="valid")
    d = sig - trend
    if d.std() < 0.6:
        return None
    d = d - d.mean()
    ac = np.correlate(d, d, mode="full")[len(d) - 1:]
    ac /= ac[0] + 1e-9
    lo = 2
    while lo < len(ac) - 2 and ac[lo] < ac[lo - 1]:
        lo += 1
    hi = len(ac) // 2
    if lo >= hi:
        return None
    p = lo + int(np.argmax(ac[lo:hi]))
    return p if ac[p] > 0.25 else None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("ref"); ap.add_argument("out")
    ap.add_argument("--ref-crop"); ap.add_argument("--out-crop")
    ap.add_argument("--report", default="diff_report.json")
    ap.add_argument("--preview", default="diff_preview.png")
    ap.add_argument("--strict", action="store_true")
    ap.add_argument("--width", type=int, default=0, help="largeur de comparaison (def: celle de ref)")
    ap.add_argument("--bg", default="",
                    help="couleur de fond (ex. 202020) : ajoute ssim_objet + IoU sur le masque de l'objet")
    ap.add_argument("--align", type=int, default=0,
                    help="cherche le meilleur decalage de out dans +-N px avant les metriques (0 = aucun)")
    a = ap.parse_args()
    t = 1 if a.strict else 0

    pc = lambda s: tuple(int(v) for v in s.split(",")) if s else None
    ref, out = load(a.ref, pc(a.ref_crop)), load(a.out, pc(a.out_crop))

    aspect_ref, aspect_out = ref.width / ref.height, out.width / out.height
    aspect_err = abs(aspect_out - aspect_ref) / aspect_ref
    W = a.width or ref.width
    H = int(round(W / aspect_ref))
    ref_r = ref.resize((W, H), Image.LANCZOS)
    out_r = out.resize((W, H), Image.LANCZOS)  # on force le même cadre pour comparer le reste
    alignment = {"dx": 0, "dy": 0, "corr": None}
    if a.align > 0:
        # Une capture de composant n'est presque jamais alignee au pixel pres. Sans cette
        # etape, 2-3 px de decalage suffisent a faire chuter le SSIM sur une texture periodique.
        la = np.asarray(ref_r.convert("L")).astype(float)
        lb = np.asarray(out_r.convert("L")).astype(float)
        la = la - la.mean()
        best = None
        for dy in range(-a.align, a.align + 1):
            for dx in range(-a.align, a.align + 1):
                sb = np.roll(np.roll(lb, dy, 0), dx, 1)
                sb = sb - sb.mean()
                den = np.sqrt((la * la).sum() * (sb * sb).sum())
                v = float((la * sb).sum() / den) if den > 1e-9 else 0.0
                if best is None or v > best[2]:
                    best = (dx, dy, v)
        dx, dy = best[0], best[1]
        alignment = {"dx": dx, "dy": dy, "corr": round(best[2], 4)}
        # Recadrage sur la zone commune : un roll replierait la colonne de bord et creerait
        # un faux ecart la ou les deux images ne se recouvrent pas.
        ref_r = ref_r.crop((max(0, dx), max(0, dy), W - max(0, -dx), H - max(0, -dy)))
        out_r = out_r.crop((max(0, -dx), max(0, -dy), W - max(0, dx), H - max(0, dy)))
        W, H = ref_r.size
        aspect_ref = ref_r.width / ref_r.height
        aspect_out = out_r.width / out_r.height
    A, B = np.asarray(ref_r).astype(float), np.asarray(out_r).astype(float)
    gA, gB = gray(A), gray(B)

    sm = ssim_map(gA, gB)
    ssim = float(sm.mean())
    # Mesure objet : un fond uni domine la moyenne (mesure 2026-12-06 : 0,853 global
    # pour 0,728 sur l'objet). Le SKILL exige ssim_objet + IoU ; le script ne les donnait pas.
    obj = {}
    if a.bg:
        h = a.bg.lstrip("#")
        bgc = np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)], float)
        mr = np.abs(A - bgc).max(-1) > 20
        mo = np.abs(B - bgc).max(-1) > 20
        uni = mr | mo
        if uni.any():
            obj = {"ssim_objet": round(float(sm[uni].mean()), 4),
                   "iou": round(float((mr & mo).sum() / uni.sum()), 4),
                   "mask_px_ref": int(mr.sum()), "mask_px_out": int(mo.sum())}
    dE_map = np.sqrt(((to_lab(A) - to_lab(B)) ** 2).sum(-1))
    dE = float(dE_map.mean())
    px_a, px_b = gA.mean(0), gB.mean(0)   # profil en travers (gauche->droite)
    py_a, py_b = gA.mean(1), gB.mean(1)   # profil vertical
    prof_x, prof_y = corr(px_a, px_b), corr(py_a, py_b)
    edge = corr(sobel_mag(gA).ravel(), sobel_mag(gB).ravel())

    # stries : période sur la bande centrale
    def band_sig(g, vertical_signal=True):
        h, w = g.shape
        return g[:, int(w * .35):int(w * .65)].mean(1) if vertical_signal else g[int(h * .35):int(h * .65), :].mean(0)
    sp = {}
    for name, vs in (("horizontal_stripes", True), ("vertical_stripes", False)):
        pa, pb = stripe_period(band_sig(gA, vs)), stripe_period(band_sig(gB, vs))
        if pa:
            sp[name] = {"ref_period_px": pa, "out_period_px": pb,
                        "err": None if not pb else abs(pb - pa) / pa}

    # 3 zones horizontales et 3 verticales : où est l'écart ?
    zones = {}
    for i, n in enumerate(("haut", "milieu", "bas")):
        zones["y_" + n] = float(dE_map[i * H // 3:(i + 1) * H // 3].mean())
    for i, n in enumerate(("gauche", "centre", "droite")):
        zones["x_" + n] = float(dE_map[:, i * W // 3:(i + 1) * W // 3].mean())

    fails, hints = [], []
    if aspect_err > TH["aspect_err"][t]:
        fails.append(f"aspect: sortie {aspect_out:.3f} vs réf {aspect_ref:.3f} (écart {aspect_err*100:.1f}%)")
        hints.append(f"Régler le ratio largeur/hauteur du composant à {aspect_ref:.3f} (w = h × {aspect_ref:.3f}).")
    if ssim < TH["ssim"][t]:
        fails.append(f"SSIM {ssim:.3f} < {TH['ssim'][t]}")
        hints.append("Structure différente : regarder diff_preview.png (colonne de droite) et corriger la zone la plus claire.")
    if dE > TH["deltaE"][t]:
        fails.append(f"ΔE moyen {dE:.1f} > {TH['deltaE'][t]}")
        mean_lab_a, mean_lab_b = to_lab(A).reshape(-1, 3).mean(0), to_lab(B).reshape(-1, 3).mean(0)
        dl = mean_lab_b[0] - mean_lab_a[0]
        hints.append(f"Luminosité moyenne de la sortie {'trop claire' if dl>0 else 'trop sombre'} de {abs(dl):.1f} L* : "
                     f"{'assombrir' if dl>0 else 'éclaircir'} les couleurs de base ; ne pas toucher aux stries avant ça.")
    if min(prof_x, prof_y) < TH["profile_corr"][t]:
        fails.append(f"profil de luminance corr x={prof_x:.2f} y={prof_y:.2f} < {TH['profile_corr'][t]}")
        hints.append("Le dégradé de volume ne correspond pas : comparer 'lum_profile_across_x_16' de la spec "
                     "avec la sortie ; régler edgeColor/centerColor/edgeStop du cylindre (recette cylinder).")
    if edge < TH["edge_corr"][t]:
        fails.append(f"contours/arêtes corr {edge:.2f} < {TH['edge_corr'][t]}")
        hints.append("Arêtes/bords/stries mal placés : vérifier rayon de coin, épaisseur de fente, nombre et phase des stries.")
    for k, v in sp.items():
        if v["out_period_px"] is None:
            fails.append(f"{k}: stries absentes/illisibles dans la sortie (réf période {v['ref_period_px']}px)")
            hints.append("Les stries n'existent pas ou sont trop faibles : augmenter le contraste highlight/ombre (recette ridges).")
        elif v["err"] > TH["stripe_period_err"][t]:
            fails.append(f"{k}: période {v['out_period_px']}px vs réf {v['ref_period_px']}px (écart {v['err']*100:.0f}%)")
            hints.append(f"Régler le nombre de stries : count = hauteur_zone_px / {v['ref_period_px']} (arrondi) ; ne PAS changer autre chose.")

    worst = max(zones, key=zones.get)
    verdict = "PASS" if not fails else "FAIL"
    report = {"verdict": verdict, "ssim": round(ssim, 4), "deltaE": round(dE, 2), "profile_corr_x": round(prof_x, 3),
              "profile_corr_y": round(prof_y, 3), "edge_corr": round(edge, 3), "aspect_err": round(aspect_err, 4),
              "stripes": sp, "zones_deltaE": {k: round(v, 1) for k, v in zones.items()},
              "worst_zone": worst, "alignment_px": alignment, "fails": fails, "hints": hints,
              "strict": a.strict}
    report.update(obj)
    json.dump(report, open(a.report, "w"), ensure_ascii=False, indent=2, default=float)

    # preview : ref | out | heatmap(ΔE)
    hm = np.clip(dE_map / 30.0, 0, 1)
    heat = np.stack([hm * 255, (1 - np.abs(hm - .5) * 2) * 180, (1 - hm) * 120], -1).astype(np.uint8)
    canvas = Image.new("RGB", (W * 3 + 20, H + 24), (20, 20, 20))
    for i, (img, label) in enumerate(((ref_r, "REF"), (out_r, "OUT"), (Image.fromarray(heat), "dE"))):
        canvas.paste(img, (i * (W + 10), 24))
        ImageDraw.Draw(canvas).text((i * (W + 10) + 4, 6), label, fill=(255, 255, 255))
    canvas.save(a.preview)

    if obj:
        print(f"  objet: ssim_objet={obj['ssim_objet']:.4f}  IoU={obj['iou']:.4f}  (masque {obj['mask_px_ref']} px)")
    print(f"VERDICT: {verdict}   ssim={ssim:.3f}  dE={dE:.1f}  prof(x,y)=({prof_x:.2f},{prof_y:.2f})  edges={edge:.2f}  aspect_err={aspect_err*100:.1f}%")
    for k, v in sp.items():
        print(f"  {k}: ref={v['ref_period_px']}px out={v['out_period_px']}px")
    if alignment["corr"] is not None:
        print(f"  alignement: out decale de dx={alignment['dx']} dy={alignment['dy']} px (corr {alignment['corr']:.3f})")
    print(f"  zone la plus écartée: {worst} (dE={zones[worst]:.1f})")
    for f in fails: print("  ✗", f)
    for h in hints: print("  →", h)
    print(f"  rapport: {a.report}   aperçu: {a.preview}")
    return 0 if verdict == "PASS" else 1


if __name__ == "__main__":
    sys.exit(main())
