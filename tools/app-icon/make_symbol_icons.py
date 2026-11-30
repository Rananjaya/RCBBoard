# Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
# SPDX-License-Identifier: GPL-3.0-only
# Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
# see licenses/MECHANICAL_GAMING_TERMS.md. Mechanical Gaming keyboard style by Rananjaya Bandara (Ranger Apps).
"""Makes the app icons without letters (Dragon, RGB keys, Bolt), all original drawings.

Run from the repository root: python3 tools/app-icon/make_symbol_icons.py [preview dir]
With a preview dir, SVG files of the icons are written there too.
"""
import sys

RES = "app/src/main/res"
RGB = ["#FFFF2D3C", "#FFFF8A00", "#FFFFE600", "#FF22E36B", "#FF22D3EE", "#FF4F7BFF", "#FFA855F7"]
FIRE = ["#FFFF2D1E", "#FFFF6A1A", "#FFFFC21A"]
NEON = ["#FF22D3EE", "#FFA855F7", "#FFFF2DAA"]


def poly(*points):
    return "M" + "L".join(f"{x:g},{y:g}" for x, y in points) + "Z"


def rrect(x, y, w, h, r):
    return (f"M{x + r:g},{y:g}H{x + w - r:g}A{r:g},{r:g} 0 0 1 {x + w:g},{y + r:g}V{y + h - r:g}"
            f"A{r:g},{r:g} 0 0 1 {x + w - r:g},{y + h:g}H{x + r:g}A{r:g},{r:g} 0 0 1 {x:g},{y + h - r:g}"
            f"V{y + r:g}A{r:g},{r:g} 0 0 1 {x + r:g},{y:g}Z")


SQUARE = "M0,0H108V108H0Z"

# shapes: (path data, fill, fill alpha); fill is a colour or ("linear", x1, y1, x2, y2, colours) / ("radial", cx, cy, r, colours)
# strokes: add ("stroke", width, alpha) as 4th item
def dragon():
    """an angular dragon head in profile: swept-back horns, open jaws with fangs and a glowing eye"""
    head = poly((28, 86), (25, 68), (30, 54), (38, 45), (58, 36), (66, 29), (70, 40), (84, 46), (91, 52), (88, 56),
                (66, 58), (66, 60), (85, 64), (79, 72), (62, 72), (50, 78), (48, 86))
    horn = ("linear", 12, 30, 50, 42, ["#FFFFE08A", "#FFFF9A1A"])
    background = [(SQUARE, "#FF0B0507", None), (SQUARE, ("radial", 56, 54, 54, ["#FF6A1408", "#FF0B0507"]), None)]
    foreground = [
        (poly((36, 49), (10, 33), (44, 42)), horn, None),  # horns, behind the head
        (poly((45, 41), (26, 15), (55, 37)), horn, None),
        (poly((26, 70), (13, 67), (27, 63)), ("linear", 13, 0, 28, 0, FIRE[:2]), None),  # neck spikes
        (poly((27, 80), (15, 82), (28, 75)), ("linear", 15, 0, 28, 0, FIRE[:2]), None),
        (poly((44, 68), (33, 79), (50, 74)), ("linear", 33, 0, 50, 0, FIRE[:2]), None),  # cheek frill
        (head, ("linear", 28, 86, 88, 36, FIRE), None),
        (poly((38, 45), (58, 36), (70, 40), (60, 50), (44, 54)), "#FFFFE9A8", "0.28"),  # lit forehead facet
        (poly((70, 40), (84, 46), (91, 52), (72, 50)), "#FFFFE9A8", "0.4"),  # lit snout facet
        (poly((62, 72), (79, 72), (85, 64), (66, 60), (50, 78), (48, 86), (40, 86), (44, 70)), "#FF7A0C06", "0.5"),  # jaw shade
        (poly((66, 58), (88, 56), (85, 64), (66, 60)), "#FF2A0503", None),  # open mouth
        (poly((82, 56.5), (80.5, 61.5), (78.5, 56.8)), "#FFFFF6E0", None),  # fangs
        (poly((74, 57.2), (72.6, 61), (71, 57.4)), "#FFFFF6E0", None),
        (poly((78, 63.6), (79.6, 59.6), (81.4, 64)), "#FFFFF6E0", None),
        (poly((56, 45), (68, 41.5), (63, 47.5)), "#FFFFF6C8", None),  # eye
        (poly((86.5, 49.5), (89, 50.5), (87, 51.6)), "#FF2A0503", None),  # nostril
    ]
    return background, foreground


def rgb_keys():
    background = [(SQUARE, "#FF07080C", None)]
    glow, base, top = [], [], []
    for row, (offset, count) in enumerate([(0, 4), (5, 4), (0, 4)]):
        for i in range(count):
            x = 27 + offset + i * 13.5 - (2.5 if row == 1 else 0)
            y = 33 + row * 14
            glow.append(rrect(x - 1.5, y - 1, 14, 14.5, 4))
            base.append(rrect(x, y + 1.6, 11, 11, 2.6))
            top.append(rrect(x, y, 11, 10.4, 2.6))
    foreground = [(" ".join(glow), ("linear", 25, 0, 83, 0, RGB), "0.3"),
                  (" ".join(base), ("linear", 27, 0, 81, 0, RGB), None),
                  (" ".join(top), ("linear", 0, 33, 0, 76, ["#FF3A3E4A", "#FF1C1E25"]), None)]
    return background, foreground


def bolt():
    cap = rrect(29, 28, 50, 50, 11)
    shape = poly((60, 30), (40, 57), (52, 57), (46, 80), (69, 50), (57, 50), (64, 30))
    background = [(SQUARE, "#FF050510", None)]
    foreground = [(rrect(29, 31, 50, 50, 11), ("linear", 29, 0, 79, 0, NEON), None),
                  (cap, ("linear", 0, 28, 0, 78, ["#FF2E323C", "#FF15171D"]), None),
                  (shape, ("linear", 40, 30, 69, 80, NEON), None, ("stroke", 3.5, "0.35")),
                  (shape, ("linear", 40, 30, 69, 80, NEON), None)]
    return background, foreground


ICONS = {"dragon": ("Dragon", dragon, 0.82), "rgb_keys": ("RGB keys", rgb_keys, 1.0), "bolt": ("Bolt", bolt, 0.9)}


def android_fill(fill, attr):
    if isinstance(fill, str):
        return f' {attr}="{fill}"', ""
    stops = "".join(f'\n                <item android:offset="{i / (len(fill[-1]) - 1):.3f}" android:color="{c}" />'
                    for i, c in enumerate(fill[-1]))
    if fill[0] == "linear":
        g = (f'android:type="linear" android:startX="{fill[1]}" android:startY="{fill[2]}" '
             f'android:endX="{fill[3]}" android:endY="{fill[4]}"')
    else:
        g = f'android:type="radial" android:centerX="{fill[1]}" android:centerY="{fill[2]}" android:gradientRadius="{fill[3]}"'
    return "", f'\n        <aapt:attr name="{attr}">\n            <gradient {g}>{stops}\n            </gradient>\n        </aapt:attr>'


def android(shapes, name, scale):
    out = [f"""<?xml version="1.0" encoding="utf-8"?>
<!--
    Copyright (C) 2026 Rananjaya Bandara (Ranger Apps)
    SPDX-License-Identifier: GPL-3.0-only
    Additional terms (GPL-3.0 section 7): the copyright line and author attribution must be kept unchanged,
    see licenses/MECHANICAL_GAMING_TERMS.md.
    RCBBoard {name} app icon, generated by tools/app-icon/make_symbol_icons.py, see docs/APP_ICON.md. Do not edit by hand.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <group android:pivotX="54" android:pivotY="54" android:scaleX="{scale}" android:scaleY="{scale}">
"""]
    for shape in shapes:
        data, fill, alpha = shape[:3]
        stroke = shape[3] if len(shape) > 3 else None
        attr = "android:strokeColor" if stroke else "android:fillColor"
        inline, element = android_fill(fill, attr)
        extra = ""
        if alpha: extra += f'\n        android:fillAlpha="{alpha}"'
        if stroke: extra += f'\n        android:strokeWidth="{stroke[1]}"\n        android:strokeAlpha="{stroke[2]}"\n        android:strokeLineJoin="round"'
        body = f">{element}\n    </path>" if element else " />"
        out.append(f'    <path{inline}\n        android:pathData="{data}"{extra}{body}\n'.replace("    <path", "        <path", 1))
    out.append("    </group>\n</vector>\n")
    return "".join(out)


def svg(background, foreground, scale):
    defs, body = [], []
    def paint(fill, n):
        if isinstance(fill, str):
            return "#" + fill[3:]
        stops = "".join(f'<stop offset="{i / (len(fill[-1]) - 1):.3f}" stop-color="#{c[3:]}"/>' for i, c in enumerate(fill[-1]))
        if fill[0] == "linear":
            defs.append(f'<linearGradient id="g{n}" gradientUnits="userSpaceOnUse" x1="{fill[1]}" y1="{fill[2]}" x2="{fill[3]}" y2="{fill[4]}">{stops}</linearGradient>')
        else:
            defs.append(f'<radialGradient id="g{n}" gradientUnits="userSpaceOnUse" cx="{fill[1]}" cy="{fill[2]}" r="{fill[3]}">{stops}</radialGradient>')
        return f"url(#g{n})"
    for layer, shapes in (("bg", background), ("fg", foreground)):
        group = []
        for n, shape in enumerate(shapes):
            data, fill, alpha = shape[:3]
            p = paint(fill, f"{layer}{n}")
            if len(shape) > 3:
                group.append(f'<path d="{data}" fill="none" stroke="{p}" stroke-width="{shape[3][1]}" stroke-opacity="{shape[3][2]}" stroke-linejoin="round"/>')
            else:
                group.append(f'<path d="{data}" fill="{p}" fill-opacity="{alpha or 1}"/>')
        body.append("".join(group) if layer == "bg" else f'<g transform="translate(54 54) scale({scale}) translate(-54 -54)">{"".join(group)}</g>')
    # the launcher's circular mask
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="432" height="432" viewBox="0 0 108 108"><defs>{"".join(defs)}'
            f'<clipPath id="m"><circle cx="54" cy="54" r="40"/></clipPath></defs><g clip-path="url(#m)">{"".join(body)}</g></svg>')


preview = sys.argv[1] if len(sys.argv) > 1 else None
for key, (name, make, scale) in ICONS.items():
    background, foreground = make()
    open(f"{RES}/drawable/ic_launcher_{key}_background.xml", "w").write(android(background, name, 1))
    open(f"{RES}/drawable/ic_launcher_{key}_foreground.xml", "w").write(android(foreground, name, scale))
    open(f"{RES}/mipmap-anydpi-v26/ic_launcher_{key}.xml", "w").write(
        f'<?xml version="1.0" encoding="utf-8"?>\n<!-- RCBBoard {name} app icon (Android 8+), see docs/APP_ICON.md -->\n'
        '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
        f'    <background android:drawable="@drawable/ic_launcher_{key}_background" />\n'
        f'    <foreground android:drawable="@drawable/ic_launcher_{key}_foreground" />\n'
        '</adaptive-icon>\n')
    open(f"{RES}/mipmap-anydpi/ic_launcher_{key}.xml", "w").write(
        f'<?xml version="1.0" encoding="utf-8"?>\n<!-- RCBBoard {name} app icon (Android 7), see docs/APP_ICON.md -->\n'
        '<layer-list xmlns:android="http://schemas.android.com/apk/res/android">\n'
        f'    <item android:drawable="@drawable/ic_launcher_{key}_background" />\n'
        f'    <item android:drawable="@drawable/ic_launcher_{key}_foreground" />\n'
        '</layer-list>\n')
    if preview:
        open(f"{preview}/{key}.svg", "w").write(svg(background, foreground, scale))
print("done")
