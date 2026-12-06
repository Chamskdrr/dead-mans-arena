"""Met les planches vues de dessus sur une grille commune.

Format d'entrée : 9 colonnes (1 = repos, 2 à 9 = marche sur 8 images) × 4 lignes (bas, gauche, droite, haut).
- chaque morceau de pixels va dans la case qui contient son centre (un bras qui dépasse chez la voisine reste à sa pose) ;
- chaque planche est réduite pour que le personnage ait la taille voulue (mêmes proportions qu'en combat) ;
- chaque image garde sa position horizontale dans sa case, et ses pieds sont posés sur une ligne commune ;
- toutes les planches ont la même taille de case.
Usage : python topdown_grid.py dossier_entree dossier_sortie
"""
import sys
from collections import deque
from pathlib import Path
from PIL import Image

COLS, ROWS, MARGIN = 9, 4, 4
REVERSE_WALK = False  # True si une planche dessine la marche à l envers (colonnes 2 à 9 dans l autre ordre)
HUMAN_HEIGHT = 140  # hauteur à l'écran d'un humain dans la cellule (le lit fait 195 px de long)
# hauteur au repos en combat : humain 215, Nord 225, Sud 210, elfe 210, nain 160
RATIO = {"humain": 1, "barbare_nord": 225 / 215, "barbare_sud": 210 / 215, "elfe": 210 / 215, "nain": 160 / 215,
         "garde": 1.25}  # garde : taille humaine, plus la lance qui dépasse au-dessus du casque

src_dir, out_dir = Path(sys.argv[1]), Path(sys.argv[2])
out_dir.mkdir(parents=True, exist_ok=True)


def target_height(stem):
    """Hauteur voulue : selon la race citée dans le nom du fichier, taille humaine sinon (garde…)."""
    for race, ratio in RATIO.items():
        if race in stem:
            return HUMAN_HEIGHT * ratio
    return HUMAN_HEIGHT


def components(alpha, w, h):
    """Groupes de pixels visibles connectés (8 voisins)."""
    seen = bytearray(w * h)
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
        yield pixels


def frames(path):
    """Poses d'une planche, réduites : {(ligne, colonne): (pose, bord gauche par rapport au centre de case)}."""
    img = Image.open(path).convert("RGBA")
    w, h = img.size
    cw, ch = w / COLS, h / ROWS
    alpha = list(img.getchannel("A").getdata())
    cells = {}
    for pixels in components(alpha, w, h):
        cx = sum(i % w for i in pixels) / len(pixels)
        cy = sum(i // w for i in pixels) / len(pixels)
        cell = (min(int(cy // ch), ROWS - 1), min(int(cx // cw), COLS - 1))
        cells.setdefault(cell, []).extend(pixels)
    src = img.load()
    poses = {}
    for (r, c), pixels in cells.items():
        xs, ys = [i % w for i in pixels], [i // w for i in pixels]
        x0, y0 = min(xs), min(ys)
        pose = Image.new("RGBA", (max(xs) - x0 + 1, max(ys) - y0 + 1), (0, 0, 0, 0))
        dst = pose.load()
        for i in pixels:
            dst[i % w - x0, i // w - y0] = src[i % w, i // w]
        poses[(r, c)] = pose, x0 - (c + 0.5) * cw
    # échelle : la pose de repos face au joueur (ligne bas, colonne 1) prend la hauteur voulue
    scale = target_height(path.stem) / poses[(0, 0)][0].height
    result = {}
    for cell, (pose, off) in poses.items():
        small = pose.resize((max(1, round(pose.width * scale)), max(1, round(pose.height * scale))), Image.LANCZOS)
        small.putalpha(small.getchannel("A").point(lambda a: 0 if a < 40 else a))
        result[cell] = small, off * scale
    return result


sheets = {p.stem.replace("_9x4", ""): frames(p) for p in sorted(src_dir.glob("*.png"))}

# Case commune : assez large et haute pour toutes les poses, pieds sur la même ligne
half_w = max(max(-off, off + pose.width) for poses in sheets.values() for pose, off in poses.values())
cell_w = round(2 * half_w) + 2 * MARGIN
cell_h = max(pose.height for poses in sheets.values() for pose, _ in poses.values()) + 2 * MARGIN
ground = cell_h - MARGIN
print(f"case commune : {cell_w}x{cell_h}, pieds à y={ground} (depuis le haut de la case)")

for name, poses in sheets.items():
    out = Image.new("RGBA", (cell_w * COLS, cell_h * ROWS), (0, 0, 0, 0))
    for (r, c), (pose, off) in poses.items():
        if REVERSE_WALK and c > 0:
            c = COLS - c  # colonne 1 <-> 8, 2 <-> 7… (la colonne 0, le repos, ne bouge pas)
        out.alpha_composite(pose, (c * cell_w + round(cell_w / 2 + off), r * cell_h + ground - pose.height))
    out.save(out_dir / f"{name}.png")
    # aperçu animé : la marche (colonnes 2 à 9) dans les 4 directions côte à côte
    gif = []
    for c in range(1, COLS):
        frame = Image.new("RGBA", (cell_w * ROWS, cell_h), (60, 58, 66, 255))
        for r in range(ROWS):
            frame.alpha_composite(out.crop((c * cell_w, r * cell_h, (c + 1) * cell_w, (r + 1) * cell_h)), (r * cell_w, 0))
        gif.append(frame.convert("RGB"))
    gif[0].save(out_dir / f"{name}_preview.gif", save_all=True, append_images=gif[1:], duration=110, loop=0)
    print(name, out.size, "poses :", len(poses))
