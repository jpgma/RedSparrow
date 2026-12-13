"""Makes the files in src/assets and src/fonts. Only needed when the art, the fonts or the address change.

Needs: pip install pillow fonttools brotli segno
Usage: python tools/prepare_assets.py <folder with bodoni.ttf and bodoni-i.ttf> <folder with the screenshots>
"""
import json
import math
import pathlib
import sys

import segno
from fontTools import subset
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer
from PIL import Image

SITE = pathlib.Path(__file__).resolve().parent.parent
RES = SITE.parent / "RedSparrow/app/src/main/res"
HDPI = RES / "drawable-hdpi"
OUT = SITE / "src/assets"
FONTS = SITE / "src/fonts"
SHOTS = {"r1-08": "demo-1", "r2-03": "demo-2", "r2-07": "demo-3"}

REDS = [(22, 3, 6), (46, 5, 10), (84, 8, 14), (126, 10, 14), (170, 13, 14), (206, 26, 18)]
BAYER = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


def shade(value, x, y, ramp):
    """Picks a colour for a 0..1 brightness, dithered like the rest of the pixel art."""
    level = max(0, min(0.999, value)) * (len(ramp) - 1)
    step = int(level)
    return ramp[min(len(ramp) - 1, step + (level - step > (BAYER[y % 4][x % 4] + 0.5) / 16))]


def valance():
    """One swag of curtain with a gold fringe; repeats sideways."""
    w, h = 80, 36
    im = Image.new("RGBA", (w, h))
    for x in range(w):
        t = (x + 0.5) / w
        depth = 11 + round(17 * math.sin(math.pi * t) ** 0.8)
        for y in range(depth):
            v = y / depth
            fold = 0.5 + 0.5 * math.sin(v * 13 + abs(t - 0.5) * 5)
            im.putpixel((x, y), shade(0.12 + 0.75 * fold * (0.45 + 0.55 * v), x, y, REDS) + (255,))
        im.putpixel((x, depth), (255, 204, 0, 255))
        im.putpixel((x, depth + 1), (181, 108, 0, 255))
        for y in range(depth + 2, depth + (6 if x % 3 == 0 else 5)):
            if x % 3 != 2:
                im.putpixel((x, y), ((229, 160, 30) if x % 3 == 0 else (140, 78, 6)) + (255,))
    im.save(OUT / "valance.png", optimize=True)


def drape():
    """Hanging folds behind Act II; repeats both ways. Dark on purpose: text sits on it."""
    w, h = 56, 4
    im = Image.new("RGB", (w, h))
    for x in range(w):
        a = 2 * math.pi * x / w
        v = 0.5 + 0.3 * math.sin(a) + 0.2 * math.sin(3 * a + 1)
        for y in range(h):
            im.putpixel((x, y), shade(v, x, y, REDS[:3]))
    im.save(OUT / "drape.png", optimize=True)


def sprites():
    def save(im, name):
        im.crop(im.getchannel("A").getbbox()).save(OUT / name, optimize=True)

    def sheet(name):
        return Image.open(HDPI / name).convert("RGBA")

    save(sheet("splash_logo_1.png"), "logo.png")
    save(sheet("red_sparrow_test_2.png").crop((0, 0, 32, 32)), "ship.png")
    save(sheet("nave_f.png"), "zamooni-1.png")
    save(sheet("basic_enemy_ship_dark.png"), "zamooni-2.png")
    save(sheet("nave_f_b.png"), "zamooni-3.png")
    save(sheet("eyes_test.png").crop((0, 0, 16, 16)), "zamooni-4.png")
    icon = Image.new("RGB", (192, 192), "#DB9900")
    ship = Image.open(RES / "drawable-nodpi/ic_launcher_ship.png").convert("RGBA")
    icon.paste(ship, (24, 24), ship)
    icon.save(OUT / "icon.png", optimize=True)


def pictures(shots):
    hero = Image.open(SITE / "art-direction/assets/hero-portrait.png").convert("RGB")
    hero.save(OUT / "hero.webp", quality=82, method=6)
    for source, name in SHOTS.items():
        im = Image.open(shots / f"{source}.png").convert("RGB")
        im.resize((540, 1204), Image.LANCZOS).save(OUT / f"{name}.webp", quality=74, method=6)

    # Picture shown when the link is shared
    card = Image.new("RGB", (1200, 630), "#080607")
    card.paste(hero.resize((630, 788), Image.NEAREST).crop((0, 80, 630, 710)), (0, 0))
    logo = Image.open(OUT / "logo.png")
    logo = logo.resize((logo.width * 5 // 4, logo.height * 5 // 4), Image.NEAREST)
    card.paste(logo, (630 + (570 - logo.width) // 2, (630 - logo.height) // 2), logo)
    card.save(OUT / "share.jpg", quality=84, optimize=True)


def fonts(source):
    options = subset.Options(flavor="woff2", layout_features=["*"])
    text = "".join(map(chr, [*range(0x20, 0x7F), *range(0xA0, 0x100), 0x2013, 0x2014, 0x2018, 0x2019, 0x201C, 0x201D, 0x2026]))
    for file, name in ((source / "bodoni.ttf", "bodoni"), (source / "bodoni-i.ttf", "bodoni-italic"), (RES / "font/vt323.ttf", "vt323")):
        font = TTFont(file)
        if "fvar" in font:
            font = instancer.instantiateVariableFont(font, {"wght": 500, "opsz": 28})
        job = subset.Subsetter(options)
        job.populate(text=text)
        job.subset(font)
        font.flavor = "woff2"
        font.save(FONTS / f"{name}.woff2")


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    FONTS.mkdir(parents=True, exist_ok=True)
    valance()
    drape()
    sprites()
    pictures(pathlib.Path(sys.argv[2]))
    fonts(pathlib.Path(sys.argv[1]))
    url = json.loads((SITE / "site.json").read_text("utf-8"))["url"]
    segno.make(url, error="m").save(str(OUT / "qr.svg"), border=4, dark="#080607", light="#F5E9D2", xmldecl=False, svgclass=None, lineclass=None, omitsize=True)
