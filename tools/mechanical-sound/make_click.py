#!/usr/bin/env python3
# Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
# SPDX-License-Identifier: GPL-3.0-only
# Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
# see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
"""Synthesises the Mechanical style's switch sounds into app/src/main/res/raw/.

Original sounds, made only from code (no recordings), modelled on a tactile mechanical switch:
- a sharp plastic "click" (filtered noise, a few ms) when the stem hits bottom,
- a hollow "thock" (decaying low-mid resonance of the keycap and case),
- a short high "tick" of the plastic keycap.
Letter keys get three slightly different variants; space is deeper and longer with a little stabiliser
rattle; enter and delete are heavier.
Usage: python3 tools/mechanical-sound/make_click.py
"""
import math
import random
import struct
import wave

RATE = 44100
OUT = "app/src/main/res/raw/"


def biquad_bandpass(samples, freq, q):
    w = 2 * math.pi * freq / RATE
    alpha = math.sin(w) / (2 * q)
    b0, b1, b2 = alpha, 0.0, -alpha
    a0, a1, a2 = 1 + alpha, -2 * math.cos(w), 1 - alpha
    x1 = x2 = y1 = y2 = 0.0
    out = []
    for x in samples:
        y = (b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2) / a0
        x2, x1, y2, y1 = x1, x, y1, y
        out.append(y)
    return out


def switch(seed, length, thock_freq, thock_decay, click_freq, tick_freq, rattle=0.0, gain=1.0):
    rnd = random.Random(seed)
    n = int(RATE * length)
    noise = [rnd.uniform(-1, 1) for _ in range(n)]
    click = biquad_bandpass(noise, click_freq, 1.2)
    body = biquad_bandpass(noise, thock_freq, 6.0)
    out = []
    for i in range(n):
        t = i / RATE
        s = click[i] * math.exp(-t / 0.0018) * 2.2                      # bottom-out click
        s += body[i] * math.exp(-t / thock_decay) * 7.0                  # hollow thock
        s += math.sin(2 * math.pi * thock_freq * t) * math.exp(-t / thock_decay) * 0.35
        s += math.sin(2 * math.pi * tick_freq * t) * math.exp(-t / 0.0025) * 0.25  # keycap tick
        if rattle:  # stabiliser wire rattle of long keys, a second small hit
            t2 = t - 0.012
            if t2 > 0:
                s += click[i] * math.exp(-t2 / 0.003) * rattle
        out.append(s)
    peak = max(abs(s) for s in out) or 1
    fade = int(RATE * 0.004)
    return [s / peak * gain * min(1.0, (n - i) / fade) for i, s in enumerate(out)]


def write(name, samples):
    with wave.open(OUT + name + ".wav", "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 30000)) for s in samples))


def main():
    for i, (thock, click) in enumerate([(520, 3800), (560, 4200), (490, 3500)], start=1):
        write(f"mechanical_key_{i}", switch(1134 + i, 0.06, thock, 0.012, click, 2600 + 150 * i, gain=0.85))
    write("mechanical_space", switch(2001, 0.09, 300, 0.02, 2800, 1900, rattle=0.9, gain=0.95))
    write("mechanical_enter", switch(3001, 0.075, 380, 0.016, 3200, 2200, rattle=0.5, gain=0.95))
    write("mechanical_delete", switch(4001, 0.065, 430, 0.014, 3400, 2400, gain=0.9))


if __name__ == "__main__":
    main()
