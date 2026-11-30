# Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
# SPDX-License-Identifier: GPL-3.0-only
# Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
# see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
"""Draws the built-in keyboard backgrounds of the Mechanical style (all original, generated here).

Run from the repository root: python3 tools/keyboard-backgrounds/make_backgrounds.py
Needs Pillow with WebP support. The images are dark, so keycaps and lettering stay readable on them.
"""
import math
import random
import re

from PIL import Image, ImageChops, ImageDraw, ImageFilter

W, H = 1600, 1000
OUT = "app/src/main/res/drawable-nodpi/mechanical_bg_{}.webp"


def gradient(top, bottom):
    img = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(img)
    for y in range(H):
        t = y / (H - 1)
        d.line([(0, y), (W, y)], fill=tuple(int(a + (b - a) * t) for a, b in zip(top, bottom)))
    return img


def _add(a, b):
    return ImageChops.add(a, b)


def lines_glow(img, draw, blur, core=True):
    """glowing lines: a blurred wide copy for the glow plus the sharp lines on top"""
    layer = Image.new("RGB", img.size)
    draw(ImageDraw.Draw(layer))
    img = _add(img, layer.filter(ImageFilter.GaussianBlur(blur)))
    img = _add(img, layer.filter(ImageFilter.GaussianBlur(blur / 3)))
    return _add(img, layer) if core else img


# the dragon of the app icon (tools/app-icon/make_symbol_icons.py), in a 108 x 108 box
DRAGON = ("M30,48 C33,43 40,40 47,38 L51,34 L52,19 L57,32 L63,16 L62,32 "
          "C67,31 71,30 75,27 C79,24 84,24 87,21 C86,27 81,31 77,34 C82,34 87,35 90,33 C89,39 84,43 80,45 "
          "C84,46 88,48 91,47 C89,54 84,57 80,58 C83,61 86,65 87,70 C83,69 80,68 77,67 "
          "C77,76 68,85 55,87 C65,89 77,86 86,78 C84,85 76,92 64,92 C52,92 42,87 40,80 "
          "C38,72 46,66 56,62 C62,59 63,55 58,54 C54,53 50,56 46,56 C42,56 38,55 35,53 L41,51 L33,51 Z")


def flatten(path, steps=16):
    """points of an SVG path made of M, L, C and Z commands"""
    tokens = re.findall(r"[MLCZ]|-?[0-9.]+", path)
    points, i, command = [], 0, None
    while i < len(tokens):
        if tokens[i] in "MLCZ":
            command = tokens[i]
            i += 1
            if command == "Z":
                continue
        if command in "ML":
            points.append((float(tokens[i]), float(tokens[i + 1])))
            i += 2
        elif command == "C":
            p0 = points[-1]
            p1, p2, p3 = [(float(tokens[i + k]), float(tokens[i + k + 1])) for k in (0, 2, 4)]
            for n in range(1, steps + 1):
                t = n / steps
                points.append(tuple((1 - t) ** 3 * a + 3 * (1 - t) ** 2 * t * b + 3 * (1 - t) * t * t * c + t ** 3 * d
                                    for a, b, c, d in zip(p0, p1, p2, p3)))
            i += 6
    return points


def dragon():
    rnd = random.Random(7)
    img = gradient((18, 4, 4), (6, 2, 3))
    # warm light from below right, like fire
    img = _add(img, _radial((1120, 760), 700, (110, 26, 8)))
    s, ox, oy = 9.5, 420, -20
    outline = [(ox + x * s, oy + y * s) for x, y in flatten(DRAGON)]
    # glowing outline, a dark body, and a sharp ember edge on top
    img = lines_glow(img, lambda d: d.line(outline + [outline[0]], fill=(255, 80, 30), width=5), 18)
    mask = Image.new("L", img.size)
    ImageDraw.Draw(mask).polygon(outline, fill=255)
    img.paste(Image.new("RGB", img.size, (38, 8, 6)), (0, 0), mask.filter(ImageFilter.GaussianBlur(2)))
    img = lines_glow(img, lambda d: d.line(outline + [outline[0]], fill=(255, 110, 40), width=3), 6)
    eye = [(ox + x * s, oy + y * s) for x, y in [(44, 43), (51, 40.5), (48.5, 44.2)]]
    img = lines_glow(img, lambda d: d.polygon(eye, fill=(255, 230, 160)), 14)

    def embers(d):
        for _ in range(170):
            x, y = rnd.uniform(0, W), rnd.uniform(0, H)
            r = rnd.uniform(1.5, 4.5)
            c = rnd.choice([(255, 110, 20), (255, 160, 40), (255, 70, 20)])
            d.ellipse([x - r, y - r, x + r, y + r], fill=c)
    return lines_glow(img, embers, 5)


def _radial(center, radius, color):
    layer = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(layer)
    steps = 60
    for i in range(steps, 0, -1):
        r = radius * i / steps
        t = (1 - i / steps) ** 1.6
        d.ellipse([center[0] - r, center[1] - r, center[0] + r, center[1] + r], fill=tuple(int(c * t) for c in color))
    return layer.filter(ImageFilter.GaussianBlur(radius / 12))


def circuit():
    rnd = random.Random(3)
    img = gradient((4, 10, 20), (2, 4, 10))
    grid = 40
    traces, pads = [], []
    for _ in range(95):
        x, y = rnd.randrange(0, W // grid) * grid, rnd.randrange(0, H // grid) * grid
        pts = [(x, y)]
        for _ in range(rnd.randint(2, 5)):
            dx, dy = rnd.choice([(1, 0), (0, 1), (1, 1), (-1, 1), (0, -1)])
            n = rnd.randint(1, 5)
            x, y = x + dx * n * grid, y + dy * n * grid
            pts.append((x, y))
        traces.append(pts)
        pads.append(pts[-1])
        pads.append(pts[0])

    def draw(d):
        for pts in traces:
            d.line(pts, fill=(20, 170, 200), width=3, joint="curve")
        for x, y in pads:
            d.ellipse([x - 7, y - 7, x + 7, y + 7], outline=(40, 220, 240), width=3)
    img = lines_glow(img, draw, 10)
    # a few chips
    d = ImageDraw.Draw(img)
    for _ in range(6):
        x, y = rnd.randrange(80, W - 200), rnd.randrange(80, H - 160)
        d.rounded_rectangle([x, y, x + 130, y + 90], 8, fill=(8, 18, 30), outline=(30, 120, 150), width=2)
    return _add(img, _radial((W // 2, H // 2), 900, (0, 30, 50))).point(lambda v: int(v * 0.75))


def hexgrid():
    img = gradient((10, 4, 20), (3, 2, 8))
    size = 46
    w, h = math.sqrt(3) * size, 1.5 * size

    def draw(d):
        for row in range(-1, int(H / h) + 2):
            for col in range(-1, int(W / w) + 2):
                cx = col * w + (w / 2 if row % 2 else 0)
                cy = row * h
                t = (cx / W)
                color = (int(230 * (1 - t) + 30 * t), int(40 + 150 * t), int(200 * (1 - t) + 240 * t))
                # brighter towards the centre bottom, fading at the top
                fade = max(0.15, min(1.0, cy / H * 1.3))
                pts = [(cx + size * math.cos(math.radians(60 * k + 30)), cy + size * math.sin(math.radians(60 * k + 30))) for k in range(6)]
                d.line(pts + [pts[0]], fill=tuple(int(c * fade * 0.55) for c in color), width=2)
    return lines_glow(img, draw, 7)


def synthwave():
    img = gradient((18, 4, 34), (40, 6, 40))
    # sun with stripes
    sun = Image.new("RGB", (W, H))
    d = ImageDraw.Draw(sun)
    cx, cy, r = W // 2, 470, 230
    for y in range(cy - r, cy + 1):
        t = (y - (cy - r)) / r
        half = math.sqrt(max(0, r * r - (y - cy) ** 2))
        if y > cy - r * 0.45 and int((y - cy) / 14) % 2 == 0 and y > cy - r * 0.45:
            continue
        d.line([(cx - half, y), (cx + half, y)], fill=(255, int(210 - 150 * t), int(60 + 120 * t)))
    img = _add(img, sun.filter(ImageFilter.GaussianBlur(26)).point(lambda v: int(v * 0.5)))
    img = _add(img, sun)
    # perspective grid floor
    horizon = 480
    floor = Image.new("RGB", (W, H))
    ImageDraw.Draw(floor).rectangle([0, horizon, W, H], fill=(12, 2, 22))
    img.paste(floor.crop((0, horizon, W, H)), (0, horizon))

    def draw(d):
        for i in range(-24, 25):
            d.line([(cx + i * 22, horizon), (cx + i * 260, H)], fill=(230, 40, 200), width=2)
        y, gap = horizon, 6
        while y < H:
            d.line([(0, y), (W, y)], fill=(230, 40, 200), width=2)
            gap *= 1.28
            y += gap
    return lines_glow(img, draw, 8)


def nebula():
    rnd = random.Random(11)
    img = gradient((4, 3, 14), (2, 2, 6))
    for color, (x, y), r in [((70, 20, 110), (420, 380), 520), ((10, 60, 110), (1150, 620), 560),
                             ((110, 20, 60), (900, 260), 380), ((20, 80, 90), (260, 820), 380)]:
        img = _add(img, _radial((x, y), r, color))

    def stars(d):
        for _ in range(420):
            x, y = rnd.uniform(0, W), rnd.uniform(0, H)
            r = rnd.choice([0.8, 1, 1.2, 1.6, 2.4])
            v = rnd.randint(150, 255)
            d.ellipse([x - r, y - r, x + r, y + r], fill=(v, v, min(255, v + 20)))
    return lines_glow(img, stars, 3)


for name, make in [("dragon", dragon), ("circuit", circuit), ("hex", hexgrid), ("synthwave", synthwave), ("nebula", nebula)]:
    make().save(OUT.format(name), "WEBP", quality=82, method=6)
    print(name)
