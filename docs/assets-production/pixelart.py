"""Filtre « pixel art » pour une planche trop lisse : couleurs réduites, contour sombre, pixels nets.
Usage : python pixelart.py entree.png sortie.png facteur"""
import sys
from PIL import Image, ImageFilter, ImageEnhance

src, dst, factor = sys.argv[1], sys.argv[2], float(sys.argv[3])
img = Image.open(src).convert("RGBA")
# 1. la moitié de l'agrandissement en lissé, l'autre moitié en pixels nets (x2) à la fin
half = factor / 2
img = img.resize((round(img.width * half), round(img.height * half)), Image.LANCZOS)
alpha = img.getchannel("A").point(lambda a: 0 if a < 40 else a)
# 2. contraste + netteté, puis palette réduite (commune à toute la planche, donc stable d'une image à l'autre)
rgb = ImageEnhance.Contrast(img.convert("RGB")).enhance(1.25)
rgb = ImageEnhance.Brightness(rgb).enhance(0.78)  # garder une armure noircie, au niveau des autres planches
rgb = rgb.filter(ImageFilter.UnsharpMask(radius=1.2, percent=160, threshold=2))
flat = rgb.quantize(colors=28, method=Image.Quantize.MEDIANCUT).convert("RGBA")
flat.putalpha(alpha)
# 3. contour sombre de 1 px autour du corps (les effets transparents n'en ont pas)
body = alpha.point(lambda a: 255 if a > 110 else 0)
outline = Image.new("RGBA", img.size, (20, 14, 18, 255))
outline.putalpha(body.filter(ImageFilter.MaxFilter(3)))
outline.alpha_composite(flat)
# 4. agrandissement x2 en pixels nets
outline.resize((outline.width * 2, outline.height * 2), Image.NEAREST).save(dst)
print(dst, outline.width * 2, outline.height * 2)
