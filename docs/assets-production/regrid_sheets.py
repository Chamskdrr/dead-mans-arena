"""Remet des planches de poses (4 colonnes x 7 lignes, cases de 237 px qui se chevauchent)
dans une grille propre, prête pour TextureRegion.split().

- chaque pose = les pixels visibles dont le centre tombe dans sa case d'origine ;
- pas de recentrage : la pose garde sa position relative à sa case ;
- une ligne de sol commune : chaque ligne (animation) est décalée d'un bloc pour poser son sol au même endroit ;
- cases de sortie toutes identiques, avec une marge.
"""
import sys
from collections import deque
from pathlib import Path
from PIL import Image

COLS, ROWS, CELL = 4, 7, 237
MARGIN = 12

src_dir, out_dir = Path(sys.argv[1]), Path(sys.argv[2])
out_dir.mkdir(parents=True, exist_ok=True)


def components(alpha, w, h):
    """Groupes de pixels visibles connectés (8 voisins)."""
    seen = bytearray(w * h)
    groups = []
    for start in range(w * h):
        if seen[start] or alpha[start] <= 40:
            continue
        seen[start] = 1
        queue, pixels = deque([start]), []
        while queue:
            i = queue.popleft()
            pixels.append(i)
            x, y = i % w, i // w
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < w and 0 <= ny < h:
                        j = ny * w + nx
                        if not seen[j] and alpha[j] > 40:
                            seen[j] = 1
                            queue.append(j)
        groups.append(pixels)
    return groups


# Lignes à jouer dans l'ordre inverse, par planche (1 = la marche, 2e ligne)
REVERSED_ROWS = {
    "guerrier_humain_riposte": [1],
    "dps_humain_brise_garde": [1],
}
SOLID_ALPHA, SOLID_COUNT = 200, 8
STANDING_ROWS = {0, 1, 2, 3, 4, 5}  # toutes sauf la mort : les pieds restent au sol, image par image
SMALL = 3000  # en dessous, un groupe de pixels n'est pas un personnage mais un petit morceau

# Cases (ligne, colonne, comptées depuis 0) dont les petits morceaux sont des restes coupés d'une case voisine
# (le haut de la flamme du bâton de la ligne 6, tranché, qui dépasse dans la ligne 5)
DEBRIS_CELLS = {
    "soigneur_nord": [(4, 2)],
    "soigneur_nain": [(4, 1), (4, 2)],
}


def is_debris(stem, cell, height_in_cell):
    """Petit morceau à jeter :
    - tout en haut d'une case : ombre ou reste de la pose du dessus, qui a débordé ;
    - dans la moitié haute de la ligne « mort », où le corps est couché en bas ;
    - dans une case listée dans DEBRIS_CELLS."""
    if height_in_cell < 0.1 or (cell[0] == ROWS - 1 and height_in_cell < 0.5):
        return True
    return cell in DEBRIS_CELLS.get(stem, [])


def is_body(rgba):
    """Pixel du corps : opaque et sombre (bottes, pantalon). Les effets (halo, éclair) sont clairs."""
    r, g, b, a = rgba
    return a >= SOLID_ALPHA and r < 140 and g < 110 and b < 90


def solid_foot(pts, data):
    """Ligne la plus basse de la pose qui contient au moins SOLID_COUNT pixels du corps
    (à défaut, de pixels bien opaques)."""
    for test in (is_body, lambda p: p[3] >= SOLID_ALPHA):
        counts = {}
        for _, y, i in pts:
            if test(data[i]):
                counts[y] = counts.get(y, 0) + 1
        solid = [y for y, n in counts.items() if n >= SOLID_COUNT]
        if solid:
            return max(solid)
    return max(y for _, y, _ in pts)


def analyse(path):
    """Retrouve les poses d'une planche et leur décalage de sol (sans rien écrire)."""
    img = Image.open(path).convert("RGBA")
    w, h = img.size
    # taille de case de cette planche (237 × 237 d'origine ; autre chose si la planche a été agrandie ou réduite)
    cw, ch = w / COLS, h / ROWS
    alpha = list(img.getchannel("A").getdata())
    data = list(img.getdata())
    src = img.load()

    # 1. rattacher chaque groupe de pixels à la case qui contient son centre
    poses = {}
    for pixels in components(alpha, w, h):
        cx = sum(i % w for i in pixels) / len(pixels)
        cy = sum(i // w for i in pixels) / len(pixels)
        cell = (min(int(cy // ch), ROWS - 1), min(int(cx // cw), COLS - 1))
        if len(pixels) < SMALL and is_debris(path.stem, cell, cy % ch / ch):
            continue
        poses.setdefault(cell, []).extend(pixels)

    # 2. coordonnées de chaque pose relatives à sa case d'origine
    rel = {}
    for (r, c), pixels in poses.items():
        rel[(r, c)] = [(i % w - round(c * cw), i // w - round(r * ch), i) for i in pixels]

    # La marche est dessinée dans l'ordre inverse : on remet ses images à l'endroit
    for r in REVERSED_ROWS.get(path.stem, []):
        row = [rel.get((r, c)) for c in range(COLS)]
        for c, pts in enumerate(reversed(row)):
            if pts is not None:
                rel[(r, c)] = pts

    # 3. pieds de chaque image = la ligne la plus basse avec une masse de pixels bien opaques
    #    (les effets, fins ou semi-transparents, ne comptent pas).
    #    Toutes les animations sauf la mort : chaque image est posée au sol (corrige une image dessinée trop haut).
    #    Mort : la ligne entière est décalée d un bloc (médiane), pour garder la chute.
    shift = {}
    for r in range(ROWS):
        feet = {c: solid_foot(rel[(r, c)], data) for c in range(COLS) if (r, c) in rel}
        median = sorted(feet.values())[len(feet) // 2] if feet else ch
        for c, foot in feet.items():
            shift[(r, c)] = GROUND_REF - (foot if r in STANDING_ROWS else median)
        print(f"   {path.stem} ligne {r + 1} : pieds {list(feet.values())}")
    return path, src, w, rel, shift


GROUND_REF = 300  # sol de référence, dans le repère des cases d'origine
sheets = [analyse(p) for p in sorted(src_dir.rglob("*.png"))]

# 4. taille de case commune à TOUTES les planches, avec marge
xs = [x for *_, rel, shift in sheets for pts in rel.values() for x, _, _ in pts]
ys = [y + shift[cell] for *_, rel, shift in sheets for cell, pts in rel.items() for _, y, _ in pts]
min_x, max_x, min_y, max_y = min(xs), max(xs), min(ys), max(ys)
cell_w = max_x - min_x + 1 + 2 * MARGIN
cell_h = max_y - min_y + 1 + 2 * MARGIN
ground_in_cell = GROUND_REF - min_y + MARGIN
print(f"case commune : {cell_w}x{cell_h}, sol à y={ground_in_cell} (depuis le haut de la case)")

for path, src, w, rel, shift in sheets:
    out = Image.new("RGBA", (cell_w * COLS, cell_h * ROWS), (0, 0, 0, 0))
    dst = out.load()
    for (r, c), pts in rel.items():
        ox = c * cell_w + MARGIN - min_x
        oy = r * cell_h + MARGIN - min_y + shift[(r, c)]
        for x, y, i in pts:
            dst[ox + x, oy + y] = src[i % w, i // w]
    out.save(out_dir / f"{path.stem}_grid.png")

    # Aperçu animé : les 7 animations côte à côte, avec la ligne de sol en rouge
    frames = []
    for c in range(COLS):
        frame = Image.new("RGBA", (cell_w * ROWS, cell_h), (40, 38, 44, 255))
        for r in range(ROWS):
            pose = out.crop((c * cell_w, r * cell_h, (c + 1) * cell_w, (r + 1) * cell_h))
            frame.alpha_composite(pose, (r * cell_w, 0))
        for x in range(frame.width):
            frame.putpixel((x, ground_in_cell), (220, 40, 40, 255))
        frames.append(frame.convert("RGB"))
    frames[0].save(out_dir / f"{path.stem}_preview.gif", save_all=True, append_images=frames[1:], duration=180, loop=0)
    missing = [(r + 1, c + 1) for r in range(ROWS) for c in range(COLS) if (r, c) not in rel]
    print(f"{path.name} -> planche {out.size}, poses vides : {missing or 'aucune'}, "
          f"décalage de la 1re image par ligne : {[shift.get((r, 0)) for r in range(ROWS)]}")
