"""Drawing page item texture (16x16), used for particles / break effects.

The item itself is drawn by client/renderer/DrawingPageRenderer (the picture on a sheet of paper),
so this texture is only the blank sheet: paper with a brown edge and a folded corner, same palette
as the notebook GUI.

Output: src/main/resources/assets/idealutilities/textures/item/drawing_page.png
        art/previews/drawing_page.png
Usage : python3 tools/art/gen_drawing_page.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import mcmodel as mc  # noqa: E402
from mcmodel import art_image, hexc  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "src/main/resources/assets/idealutilities/textures/item/drawing_page.png")

PAL = {k: hexc(v) for k, v in dict(
    o="#3a2410",  # outline
    B="#b88a58",  # edge shade
    p="#f4ead0",  # paper
    P="#fffaf0",  # paper light
    l="#e0e8f0",  # faint line
).items()}

ROWS = [
    "................",
    ".oooooooooooo...",
    ".oPPPPPPPPPPoo..",
    ".oPPPPPPPPPPpBo.",
    ".oPPPPPPPPPPoooo",
    ".oPlllllllllPPBo",
    ".oPPPPPPPPPPPPBo",
    ".oPlllllllllllBo",
    ".oPPPPPPPPPPPPBo",
    ".oPlllllllllllBo",
    ".oPPPPPPPPPPPPBo",
    ".oPlllllllllllBo",
    ".oPPPPPPPPPPPPBo",
    ".opBBBBBBBBBBBBo",
    ".oooooooooooooo.",
    "................",
]


def main():
    im = art_image(ROWS, PAL)
    mc.save_png(OUT, im)
    mc.save_png(os.path.join(ROOT, "art/previews/drawing_page.png"), mc.checker_bg(mc.upscale(im, 16), cell=16))
    print("wrote", OUT)


if __name__ == "__main__":
    main()
