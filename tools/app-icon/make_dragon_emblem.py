# Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
# SPDX-License-Identifier: GPL-3.0-only
# Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
# see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
"""Makes the Dragon app icon and the Mechanical style's Dragon keyboard background from the dragon emblem
artwork by Rananjaya Bandara (Ranger Apps): a 1536 x 1024 image with the dragon in a glowing RGB ring.

Run from the repository root: python3 tools/app-icon/make_dragon_emblem.py "Fiery Dragon RGB Gaming Emblem.png"
"""
import sys

from PIL import Image, ImageDraw, ImageFilter

RES = "app/src/main/res/drawable-nodpi"
# centre and radius of the ring in the 1536 x 1024 artwork
CX, CY, RING = 762, 528, 470

art = Image.open(sys.argv[1]).convert("RGB")
scale = art.width / 1536

# app icon: a square around the ring, fading to transparent outside it, so it sits cleanly on the black background
half = int(520 * scale)
square = Image.new("RGB", (2 * half, 2 * half))
square.paste(art, (half - int(CX * scale), half - int(CY * scale)))
fade = Image.new("L", square.size)
inner = int(RING * scale)
ImageDraw.Draw(fade).ellipse([half - inner, half - inner, half + inner, half + inner], fill=255)
fade = fade.filter(ImageFilter.GaussianBlur(int(28 * scale)))
icon = square.convert("RGBA")
icon.putalpha(fade)
icon.resize((432, 432), Image.LANCZOS).save(f"{RES}/ic_launcher_dragon_art.webp", "WEBP", quality=90, method=6)

# keyboard background: the whole artwork, a little darker so keycaps and lettering stay readable
background = art.resize((1600, int(1600 * art.height / art.width)), Image.LANCZOS).point(lambda v: int(v * 0.8))
background.save(f"{RES}/mechanical_bg_dragon.webp", "WEBP", quality=82, method=6)
print("done")
