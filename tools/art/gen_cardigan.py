"""Secret Training Cardigan: Curios clothing layer, 64x32 (vanilla armor layer UV layout).

Output: src/main/resources/assets/idealutilities/textures/models/curios/secret_training_cardigan.png
        art/previews/cardigan.png
Usage : python3 tools/art/gen_cardigan.py [--out DIR]   (--out writes the PNG to DIR instead)

UV layout (64x32 armor layer, box UV):
  body  (16,16) size 8x12x4: top(20,16) bottom(28,16) right(16,20) front(20,20) left(28,20) back(32,20)
  arm   (40,16) size 4x12x4: top(44,16) bottom(48,16) outer(40,20) front(44,20) inner(48,20) back(52,20)
  The left arm mirrors the right arm (vanilla armor behaviour). Head area stays transparent.
"""
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(__file__))
import mcmodel as mc  # noqa: E402
from mcmodel import art_image, hexc  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
REL = "src/main/resources/assets/idealutilities/textures/models/curios/secret_training_cardigan.png"

P = {k: hexc(v) for k, v in dict(
    m="#9be5bb",  # mint base
    h="#c4f2d6",  # highlight
    H="#d9f7e6",  # top highlight
    M="#5fc08a",  # shade
    D="#4fa878",  # deep shade / rib
    W="#ffffff",  # placket / collar
    g="#d8e8e0",  # buttons
    o="#173d28",  # dark outline (seams, used sparingly)
).items()}

BODY_FRONT = [  # viewer-left = player's right
    "hhW..Whh",
    "mhhWWhhm",
    "mmmWWmmm",
    "mmmgWmmM",
    "mmmWWmmM",
    "mmmWWmmM",
    "mmmgWmmM",
    "DDmWWmDD",
    "MMmWWmMM",
    "mmmgWmmM",
    "MDMWWDMD",
    "DMDWWMDM",
]
BODY_BACK = [
    "hHHHHHHh",
    "hhhhhhhm",
    "mmmmmmmm",
    "mmmmmmmM",
    "mmmMmmmM",
    "mmmMmmmM",
    "mmmmMmmM",
    "mmmmMmmM",
    "mmmmmmmM",
    "MmmmmmMM",
    "MDMDMDMD",
    "DMDMDMDM",
]
BODY_SIDE_R = [  # left col = back, right col = front
    "hhhh", "mmmh", "mmmm", "Mmmm", "Mmmm", "Mmmm",
    "MMmm", "MMmm", "Mmmm", "MMmM", "DMDM", "MDMD",
]
BODY_SIDE_L = [row[::-1] for row in BODY_SIDE_R]  # left col = front
BODY_TOP = ["HHHHHHHH", "hHHHHHHh", "hhhhhhhh", "hhhhhhhh"]
BODY_BOTTOM = ["DDDDDDDD"] * 4

ARM_OUTER = [  # left col = back, right col = front (right arm)
    "hhhh", "hhhm", "mmmm", "Mmmm", "Mmmm", "MMmm",
    "MmmM", "Mmmm", "Mmmm", "MMmm", "DMDM", "MDMD",
]
ARM_FRONT = ["Hhhh", "hmmm", "hmmm", "mmmm", "mmmm", "mmmM",
             "MmmM", "mmmm", "mmmm", "mmmM", "MDMD", "DMDM"]
ARM_INNER = ["mmmm", "MMMM", "MMMM", "MMMD", "MMMD", "MMDD",
             "DMMD", "MMMD", "MMMD", "MMDD", "DMDM", "MDMD"]
ARM_BACK = ["hhhh", "mmmm", "mmmM", "mmmM", "mmMM", "mmMM",
            "MmMM", "mmMM", "mmmM", "mmMM", "DMDM", "MDMD"]
ARM_TOP = ["HHHh", "Hhhh", "hhhm", "hhmm"]
ARM_BOTTOM = ["DDDD", "D..D", "D..D", "DDDD"]  # open cuff: the hand shows through


def build():
    tex = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    for (x, y), rows in {
        (20, 16): BODY_TOP, (28, 16): BODY_BOTTOM, (16, 20): BODY_SIDE_R,
        (20, 20): BODY_FRONT, (28, 20): BODY_SIDE_L, (32, 20): BODY_BACK,
        (44, 16): ARM_TOP, (48, 16): ARM_BOTTOM, (40, 20): ARM_OUTER,
        (44, 20): ARM_FRONT, (48, 20): ARM_INNER, (52, 20): ARM_BACK,
    }.items():
        tex.paste(art_image(rows, P), (x, y))
    return tex


def crop(a, x, y, w, h, flip=False, vflip=False):
    c = a[y:y + h, x:x + w]
    if flip:
        c = c[:, ::-1]
    if vflip:
        c = c[::-1]
    return c


def worn_quads(tex):
    """Map the 64x32 layout onto the reference player boxes (no inflation)."""
    a = np.asarray(tex)
    maps = {
        "body": {"north": (20, 20, 8, 12), "east": (16, 20, 4, 12), "west": (28, 20, 4, 12),
                 "south": (32, 20, 8, 12), "up": (20, 16, 8, 4, False, True),
                 "down": (28, 16, 8, 4)},
        "right_arm": {"north": (44, 20, 4, 12), "east": (40, 20, 4, 12),
                      "west": (48, 20, 4, 12), "south": (52, 20, 4, 12),
                      "up": (44, 16, 4, 4, False, True), "down": (48, 16, 4, 4)},
        "left_arm": {"north": (44, 20, 4, 12, True), "west": (40, 20, 4, 12, True),
                     "east": (48, 20, 4, 12, True), "south": (52, 20, 4, 12, True),
                     "up": (44, 16, 4, 4, True, True), "down": (48, 16, 4, 4, True)},
    }
    for part, faces in maps.items():
        f, t = mc.PLAYER_BOXES[part]
        e = mc.Element(part, f, t, {})
        for d, spec in faces.items():
            fc = mc.Face(e, d)
            yield fc.origin, fc.u, fc.v, mc.NORMALS[d], crop(a, *spec), d


def preview(tex):
    sheet = mc.checker_bg(mc.upscale(tex, 8), cell=8)
    views = [mc.render([mc.player_quads(parts={"head", "right_leg", "left_leg"}), worn_quads(tex)], yaw=y, pitch=15, scale=10)
             for y in (-30, 30, 150, -150)]
    return mc.vstack([sheet, mc.hstack(views)])


def main():
    out_dir = None
    if "--out" in sys.argv:
        out_dir = sys.argv[sys.argv.index("--out") + 1]
    tex = build()
    path = os.path.join(out_dir, os.path.basename(REL)) if out_dir else os.path.join(ROOT, REL)
    mc.save_png(path, tex)
    mc.save_png(os.path.join(ROOT, "art/previews/cardigan.png"), preview(tex))
    print("wrote", path)


if __name__ == "__main__":
    main()
