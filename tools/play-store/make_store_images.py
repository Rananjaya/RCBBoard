#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Builds the Google Play phone screenshots (1080 x 1920) and the feature graphic (1024 x 500) from real emulator
screenshots of RCBBoard (Pixel 9a profile, 1080 x 2424). Only the app's text field and keyboard area (or RCBBoard's
own settings screen) are used, so no other app's interface or branding appears.

Usage: python3 make_store_images.py <capture dir> <icon 512 png> <output dir>
Captures: fret-strip, fret-nextword, material-light, material-dark, sinhala-dark, learning-settings (.png)
The Fret captures are of the public build (Fret predictions off, so the words are in the suggestion strip), typed in
a message field at the bottom of the screen; the others are typed in a search field at the top.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

NAVY, NAVY2, ACCENT, WHITE, SOFT = (15, 24, 53), (27, 42, 99), (142, 162, 232), (255, 255, 255), (198, 206, 235)
BOLD = "/System/Library/Fonts/Supplemental/Arial Bold.ttf"
REGULAR = "/System/Library/Fonts/Supplemental/Arial.ttf"


def font(path, size):
    return ImageFont.truetype(path, size)


def background(w, h):
    img = Image.new("RGB", (w, h), NAVY)
    px = img.load()
    for y in range(h):
        for x in range(0, w, 1):
            t = (x / w + y / h) / 2
            px[x, y] = tuple(int(a + (b - a) * t) for a, b in zip(NAVY, NAVY2))
    return img


def rounded(img, radius):
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, img.size[0] - 1, img.size[1] - 1], radius, fill=255)
    out = Image.new("RGBA", img.size)
    out.paste(img, (0, 0), mask)
    return out


def chips(draw, y, items, w):
    f = font(BOLD, 30)
    x = 60
    for i, text in enumerate(items):
        draw.text((x, y), text, font=f, fill=ACCENT)
        x += draw.textlength(text, font=f)
        if i < len(items) - 1:
            draw.text((x + 14, y), "·", font=f, fill=SOFT)
            x += 44


# where the typed text is in each kind of capture, and the row above the keyboard to start looking for it from
TOP_FIELD = dict(field=(0, 150, 1080, 330), scan_from=1480)
BOTTOM_FIELD = dict(field=(0, 1340, 1080, 1479), scan_from=1300)


def keyboard_top(shot, scan_from=1480):
    """the first row of the keyboard: where the app's background colour above it ends"""
    background_colour = shot.getpixel((2, scan_from))
    return next(y for y in range(scan_from, 1700) if shot.getpixel((2, y)) != background_colour)


def slide(capture, title, subtitle, out, mode="keyboard", layout=TOP_FIELD):
    W, H = 1080, 1920
    img = background(W, H)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([60, 70, 330, 128], 29, fill=NAVY2)
    d.text((88, 80), "RCBBoard", font=font(BOLD, 34), fill=WHITE)
    d.text((60, 180), title, font=font(BOLD, 72), fill=WHITE)
    d.text((60, 280), subtitle, font=font(REGULAR, 40), fill=SOFT)
    shot = Image.open(capture).convert("RGB")
    if mode == "keyboard":
        field = shot.crop(layout["field"])
        keyboard = shot.crop((0, keyboard_top(shot, layout["scan_from"]), 1080, 2424))
        phone = Image.new("RGB", (1080, field.size[1] + keyboard.size[1] + 300), shot.getpixel((540, 700)))
        phone.paste(field, (0, 0))
        phone.paste(keyboard, (0, phone.size[1] - keyboard.size[1]))
    else:
        phone = shot.crop((0, 110, 1080, 1520))
    scale = 960 / phone.size[0]
    phone = phone.resize((960, int(phone.size[1] * scale)), Image.LANCZOS)
    top = 400
    if top + phone.size[1] > H - 140:
        phone = phone.crop((0, 0, 960, H - 140 - top))
    img.paste(rounded(phone, 36), (60, top), rounded(phone, 36))
    chips(d, H - 100, ["English", "Sinhala", "Offline", "No ads"], W)
    img.save(out, optimize=True)


def feature_graphic(capture, icon, out, layout=BOTTOM_FIELD):
    W, H = 1024, 500
    img = background(W, H)
    d = ImageDraw.Draw(img)
    ic = Image.open(icon).convert("RGBA").resize((150, 150), Image.LANCZOS)
    img.paste(ic, (50, 60), rounded(ic.convert("RGB"), 34))
    d.text((225, 85), "RCBBoard", font=font(BOLD, 64), fill=WHITE)
    d.text((225, 160), "English & Sinhala keyboard", font=font(REGULAR, 30), fill=SOFT)
    d.text((50, 260), "Smart offline predictions", font=font(BOLD, 34), fill=WHITE)
    d.text((50, 310), "Learns on your phone. No ads, no tracking.", font=font(REGULAR, 26), fill=SOFT)
    d.text((50, 400), "English  ·  Sinhala  ·  Works offline", font=font(BOLD, 24), fill=ACCENT)
    shot = Image.open(capture).convert("RGB")
    keyboard = shot.crop((0, keyboard_top(shot, layout["scan_from"]), 1080, 2300))
    keyboard = keyboard.resize((390, int(keyboard.size[1] * 390 / 1080)), Image.LANCZOS)
    img.paste(rounded(keyboard, 22), (W - 415, (H - keyboard.size[1]) // 2), rounded(keyboard, 22))
    img.save(out, optimize=True)


def main():
    src, icon, dst = sys.argv[1:4]
    os.makedirs(os.path.join(dst, "phone-screenshots"), exist_ok=True)
    slides = [
        ("fret-strip", "Classic Fret style", "Metallic frets and smart suggestions", "keyboard", BOTTOM_FIELD),
        ("fret-nextword", "Your next word, early", "Predicted from the words before it", "keyboard", BOTTOM_FIELD),
        ("material-light", "Smart suggestions", "Corrections and completions as you type", "keyboard", TOP_FIELD),
        ("material-dark", "Your colours", "Themes and colours that match your phone", "keyboard", TOP_FIELD),
        ("sinhala-dark", "English and Sinhala", "Sinhala, Singlish and Wijesekara layouts", "keyboard", TOP_FIELD),
        ("learning-settings", "Learns on your phone", "Nothing leaves it: no internet permission", "screen", TOP_FIELD),
    ]
    for old in os.listdir(os.path.join(dst, "phone-screenshots")):
        os.remove(os.path.join(dst, "phone-screenshots", old))
    for i, (name, title, subtitle, mode, layout) in enumerate(slides, 1):
        slide(os.path.join(src, name + ".png"), title, subtitle,
              os.path.join(dst, "phone-screenshots", f"{i}-{name}.png"), mode, layout)
    feature_graphic(os.path.join(src, "fret-strip.png"), icon, os.path.join(dst, "feature-graphic.png"))


if __name__ == "__main__":
    main()
