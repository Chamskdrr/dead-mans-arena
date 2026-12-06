"""Découpe l'interface de combat dans la maquette (docs/assets-production/maquette_combat.webp).

La maquette a exactement le même fond que assets/backgrounds/arena_background.png (1672 x 941) : chaque
morceau est découpé en rectangle opaque et le jeu le redessine à la même place, il se raccorde donc au décor.
Les textes qui changent (noms, nombres, tour) sont effacés en recopiant une partie vide du même cadre.
Lancer depuis la racine du projet : python docs/assets-production/combat_ui.py
"""
from pathlib import Path
from PIL import Image

SRC = Path("docs/assets-production/maquette_combat.webp")
OUT = Path("assets/ui/combat")
OUT.mkdir(parents=True, exist_ok=True)
m = Image.open(SRC).convert("RGB")


def tile(img, src_box, dst_box):
    """Remplit dst_box en répétant horizontalement la bande src_box (même hauteur)."""
    strip = img.crop(src_box)
    x0, y0, x1, y1 = dst_box
    x = x0
    while x < x1:
        w = min(strip.width, x1 - x)
        img.paste(strip.crop((0, 0, w, strip.height)), (x, y0))
        x += w


work = m.copy()
# Barres vides : on recopie la partie sombre (vide) de chaque barre du joueur
red_empty, blue_empty = (440, 59, 480, 87), (440, 99, 480, 126)
# Les remplissages (début des barres, sans texte), étirés par le jeu
m.crop((162, 61, 262, 85)).save(OUT / "bar_red.png")
m.crop((162, 101, 262, 124)).save(OUT / "bar_blue.png")
tile(work, red_empty, (157, 59, 486, 87))
tile(work, blue_empty, (157, 99, 486, 126))
tile(work, red_empty, (1193, 68, 1522, 96))
# Plaques de nom : on recouvre « JOUEUR » / « ENNEMI » avec la texture vide de la même plaque
tile(work, (320, 16, 440, 48), (160, 16, 318, 48))
tile(work, (1225, 20, 1345, 52), (1370, 20, 1520, 52))
# Plaque du tour : on recouvre « TOUR 1 » avec le fond sombre de la plaque
tile(work, (748, 28, 766, 58), (766, 28, 912, 58))

work.crop((0, 0, 512, 135)).save(OUT / "panel_player.png")
work.crop((1160, 0, 1672, 135)).save(OUT / "panel_enemy.png")
work.crop((670, 0, 1000, 110)).save(OUT / "turn_plate.png")
work.crop((0, 790, 1672, 941)).save(OUT / "action_bar.png")
print("ok:", sorted(p.name for p in OUT.iterdir()))
