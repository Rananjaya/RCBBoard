#!/usr/bin/env python3
# Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
# SPDX-License-Identifier: GPL-3.0-only
"""Synthesises the Mechanical style's switch click (app/src/main/res/raw/mechanical_click.wav).

Original sound, made only from code: a short bright click (filtered noise) followed by a low "thock"
(decaying sine), like a tactile mechanical switch bottoming out. No recorded audio is used.
Usage: python3 tools/mechanical-sound/make_click.py
"""
import math
import random
import struct
import wave

RATE = 44100
LENGTH = 0.045  # seconds

def main():
    random.seed(1134)
    n = int(RATE * LENGTH)
    samples = []
    prev = 0.0
    for i in range(n):
        t = i / RATE
        noise = random.uniform(-1, 1)
        hp = noise - prev  # crude high-pass: bright click
        prev = noise
        click = hp * math.exp(-t / 0.0025) * 0.55
        thock = math.sin(2 * math.pi * 190 * t) * math.exp(-t / 0.011) * 0.6
        body = math.sin(2 * math.pi * 1250 * t) * math.exp(-t / 0.004) * 0.18
        fade = min(1.0, (n - i) / (RATE * 0.004))
        samples.append(max(-1.0, min(1.0, (click + thock + body) * fade)))
    with wave.open("app/src/main/res/raw/mechanical_click.wav", "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(s * 26000)) for s in samples))

if __name__ == "__main__":
    main()
