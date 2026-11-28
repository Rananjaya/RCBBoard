#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
"""Checks the Google Play listing text and graphics against Play's limits.

Usage: python3 check_listing.py [docs/play-store]
"""
import os
import re
import sys

from PIL import Image

LIMITS = {"App name": 30, "Short description": 80, "Full description": 4000, "Release notes": 500}


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "docs/play-store"
    text = open(os.path.join(root, "listing-en-US.md"), encoding="utf-8").read()
    ok = True
    for heading, body in re.findall(r"^## (.+?)\n.*?```\n(.*?)\n```", text, re.S | re.M):
        name = next((k for k in LIMITS if heading.startswith(k)), None)
        if name:
            good = len(body) <= LIMITS[name]
            ok &= good
            print(f"{'ok  ' if good else 'FAIL'} {name}: {len(body)} / {LIMITS[name]}")
    assets = os.path.join(root, "assets")
    checks = [("icon-512.png", (512, 512), None)] + [("feature-graphic.png", (1024, 500), "RGB")] + [
        (os.path.join("phone-screenshots", f), (1080, 1920), "RGB")
        for f in sorted(os.listdir(os.path.join(assets, "phone-screenshots")))]
    for name, size, mode in checks:
        img = Image.open(os.path.join(assets, name))
        good = img.size == size and (mode is None or img.mode == mode)
        ok &= good
        print(f"{'ok  ' if good else 'FAIL'} {name}: {img.size} {img.mode}")
    shots = len(checks) - 2
    ok &= 2 <= shots <= 8
    return 0 if ok else 1


if __name__ == "__main__":
    raise SystemExit(main())
