"""GUI atlases (256x256) for the Detour Research Notebook and the Life Log screens.

Output: src/main/resources/assets/idealutilities/textures/gui/detour_research_notebook.png
        src/main/resources/assets/idealutilities/textures/gui/life_log.png
        art/previews/gui_<name>.png   (x2, sprite rectangles outlined + numbered)
Usage : python3 tools/art/gen_gui.py [--table]   (--table prints the PARTS.md coordinate tables)
"""
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(__file__))
import mcmodel as mc  # noqa: E402
from mcmodel import hexc  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
GUI = os.path.join(ROOT, "src/main/resources/assets/idealutilities/textures/gui")


def rect(img, x, y, w, h, c):
    if w > 0 and h > 0:
        ImageDraw.Draw(img).rectangle([x, y, x + w - 1, y + h - 1], fill=c)


def frame(img, x, y, w, h, c):
    d = ImageDraw.Draw(img)
    d.rectangle([x, y, x + w - 1, y + h - 1], outline=c)


def bevel(img, x, y, w, h, outline, fill, light, dark):
    rect(img, x, y, w, h, fill)
    frame(img, x, y, w, h, outline)
    rect(img, x + 1, y + 1, w - 2, 1, light)
    rect(img, x + 1, y + 1, 1, h - 2, light)
    rect(img, x + 1, y + h - 2, w - 2, 1, dark)
    rect(img, x + w - 2, y + 1, 1, h - 2, dark)


def checker(img, x, y, w, h, cell, a, b):
    for j in range(h):
        for i in range(w):
            img.putpixel((x + i, y + j), a if ((i // cell) + (j // cell)) % 2 == 0 else b)


def icon(img, x, y, rows, pal, size):
    rows = [r.ljust(size, ".") for r in rows] + ["." * size] * (size - len(rows))
    for j, r in enumerate(rows[:size]):
        if len(r) != size:
            raise ValueError(f"icon row too long: {r!r}")
        for i, ch in enumerate(r):
            if ch != ".":
                img.putpixel((x + i, y + j), pal[ch])


# ===================================================================== notebook
NB = {k: hexc(v) for k, v in dict(
    o="#3a2410",  # outline
    b="#9a6a3a",  # cover brown
    B="#b88a58",  # cover light
    p="#f4ead0",  # paper
    P="#fffaf0",  # paper light
    l="#e0e8f0",  # ruled line / checker
    y="#e8c040",  # accent yellow
    Y="#b8a050",  # olive (pencil wood shade)
    g="#6cc04a",  # green
    G="#3f8a34",  # green dark
    s="#e8ecf4",  # ring silver
    S="#9aa2b4",  # ring silver dark
    w="#ffffff",
    k="#f0a0b8",  # eraser pink
    u="#4a74d8",  # paint blue
).items()}

DYES = ["#f9fffe", "#f9801d", "#c74ebd", "#3ab3da", "#fed83d", "#80c71f", "#f38baa", "#474f52",
        "#9d9d97", "#169c9c", "#8932b8", "#3c44aa", "#835432", "#5e7c16", "#b02e26", "#1d1d21"]
DYE_NAMES = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
             "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"]

NB_ICONS = {
    "pen": ["........oo", ".......oyyo", "......oyyYo", ".....oyyYo", "....oyyYo",
            "...oyyYo", "..oyyYo", "..opYo", ".oppo", ".ooo"],
    "eraser": ["", "......oooo", ".....okkkko", "....okkkkko", "...okkkkko", "..owwwkko",
               ".owwwwwo", ".owwwwo", "..oooo"],
    "bucket": ["", "...oooooo", "..o......o", "..oooooooo", "..owuuuuwo", "..owuuuuwo.u",
               "..owuuuuwo.u", "...owwwwo", "...owwwwo", "....oooo"],
    "trash": ["....oooo", ".oooooooooo", ".owwwwwwwwo", "..oooooooo", "..owpwpwpo",
              "..owpwpwpo", "..owpwpwpo", "..owpwpwpo", "..owwwwwwo", "...oooooo"],
    "save": ["", "..........oo", ".........ogo", "........ogo", ".oo....ogo", "oggo..ogo",
             ".oggoogo", "..oggggo", "...oggo", "....oo"],
    "undo": ["", "...o", "..oyo", ".oyyooooo", "oyyyyyyyyo", ".oyyoooooyo", "..oyo....oyo",
             "...o.....oyo", ".........oyo", "......ooyyo", "......oyyo", "......ooo"],
    "picker": [".........oo", "........oooo", ".......ooooo", "......owoooo", ".....owwoo",
               "....owwo", "...owwo", "..ouwo", ".ouuo", ".ouo", "o.o"],
    # copy the page onto a drawing page item (a picture in a frame)
    "copy_page": ["", ".oooooooooo", ".obbbbbbbbo", ".obPPPPPPbo", ".obPgPPuPbo", ".obPggPuPbo",
                  ".obPPPyPPbo", ".obPPPPPPbo", ".obbbbbbbbo", ".oooooooooo"],
}

NOTEBOOK_SPRITES = []  # (name, x, y, w, h, note)


def notebook():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    S = NOTEBOOK_SPRITES
    S.clear()
    # --- main panel
    PW, PH = 212, 166
    bevel(img, 0, 0, PW, PH, NB["o"], NB["b"], NB["B"], NB["o"])
    rect(img, 5, 4, PW - 9, PH - 8, NB["p"])  # paper
    frame(img, 5, 4, PW - 9, PH - 8, NB["o"])
    rect(img, 6, 5, PW - 11, 1, NB["P"])
    for yy in range(20, PH - 6, 8):  # ruled lines
        rect(img, 16, yy, PW - 22, 1, NB["l"])
    rect(img, 14, 5, 1, PH - 10, NB["k"])  # margin line
    for yy in range(10, PH - 10, 12):  # spiral rings
        rect(img, 9, yy + 1, 3, 3, NB["o"])  # punch hole on paper
        rect(img, 1, yy, 10, 2, NB["S"])
        rect(img, 1, yy, 9, 1, NB["s"])
        rect(img, 0, yy, 1, 2, NB["o"])
    S.append(("panel", 0, 0, PW, PH, "画面全体。タイトルは (20,8) 付近に文字描画"))
    # canvas well 130x130 -> 16x16 cells of 8px
    frame(img, 20, 20, 130, 130, NB["o"])
    checker(img, 21, 21, 128, 128, 8, NB["P"], NB["l"])
    S.append(("canvas", 21, 21, 128, 128, "16×16 マス × 8px。(21+8x, 21+8y) が (x,y) マス。市松 = 透明"))
    # palette 2 x 8, cell pitch 13, swatch 12x12 incl. outline
    for idx, col in enumerate(DYES):
        c, r = idx // 8, idx % 8
        x, y = 158 + c * 13, 21 + r * 13
        frame(img, x, y, 12, 12, NB["o"])
        rect(img, x + 1, y + 1, 10, 10, hexc(col))
        rect(img, x + 1, y + 1, 10, 1, tuple(min(255, v + 40) for v in hexc(col)[:3]) + (255,))
    S.append(("palette", 158, 21, 25, 103,
              "染料16色。色 i は (158+13*(i//8), 21+13*(i%8)) の 12×12。i = DyeColor id"))
    frame(img, 158, 126, 25, 12, NB["o"])
    checker(img, 159, 127, 23, 10, 2, NB["w"], NB["l"])
    S.append(("eraser_swatch", 158, 126, 25, 12, "透明(消しゴム色)"))
    S.append(("button_area", 156, 142, 50, 18, "ボタン置き場(コードで下のスプライトを描く)"))
    # --- sprites (y >= 168)
    y0 = 168
    for i, (fill, light, dark, label) in enumerate([
            (NB["p"], NB["P"], NB["B"], "normal"), (NB["P"], NB["w"], NB["y"], "hover"),
            (NB["B"], NB["b"], NB["P"], "pressed")]):
        bevel(img, i * 18, y0, 18, 18, NB["o"], fill, light, dark)
        S.append((f"icon_button_{label}", i * 18, y0, 18, 18, "アイコンボタン地"))
    for i, (fill, light, dark, label) in enumerate([
            (NB["p"], NB["P"], NB["B"], "normal"), (NB["P"], NB["w"], NB["y"], "hover"),
            (NB["l"], NB["l"], NB["S"], "disabled")]):
        x = 54 + i * 56
        bevel(img, x, y0, 56, 18, NB["o"] if label != "disabled" else NB["S"], fill, light, dark)
        S.append((f"text_button_{label}", x, y0, 56, 18, "文字ボタン地"))
    y1 = 188
    # selected swatch frame (14x14 ring, draw at swatch -1,-1)
    frame(img, 0, y1, 14, 14, NB["o"])
    frame(img, 1, y1 + 1, 12, 12, NB["y"])
    frame(img, 2, y1 + 2, 10, 10, NB["y"])
    S.append(("swatch_selected", 0, y1, 14, 14, "選択中の色の枠。色マスの (-1,-1) に重ねる"))
    frame(img, 14, y1, 14, 14, NB["o"])
    frame(img, 15, y1 + 1, 12, 12, NB["w"])
    S.append(("swatch_hover", 14, y1, 14, 14, "カーソル下の色の枠"))
    frame(img, 28, y1, 10, 10, NB["o"])
    frame(img, 29, y1 + 1, 8, 8, NB["w"])
    S.append(("cell_cursor", 28, y1, 10, 10, "キャンバスのカーソル。マスの (-1,-1) に重ねる"))
    for i, (name, rows) in enumerate(NB_ICONS.items()):
        x = 40 + i * 12
        icon(img, x, y1, rows, NB, 12)
        S.append((f"icon_{name}", x, y1, 12, 12, "ボタン地の (3,3) に重ねる"))
    return img


# ===================================================================== life log
LL = {k: hexc(v) for k, v in dict(
    t="#86dccf",  # cover teal
    T="#3fa39a",  # teal shade
    d="#0f3a3a",  # outline
    L="#d0faf4",  # light
    h="#e4fdfd",  # alt row
    W="#ffffff",
    r="#c0504a",  # red band / flag
    y="#f0d048",  # yellow
    o="#f09058",  # orange
    p="#f0a0c0",  # pink
).items()}

LL_ICONS = {
    "first_spawn": ["", "...dd", "...dWddddddd", "...dWdrrrrrrd", "...dWdrrrrrrrd",
                    "...dWdWWWWWWWd", "...dWdrrrrrrd", "...dWdrrrrrrd", "...dWdddddddd",
                    "...dWd", "...dWd", "...dWd", "..ddWdd", ".dttttttd", ".dTTTTTTTd", ".ddddddddd"],
    "death": ["", ".....dddddd", "....dLLLLLTd", "...dLLLdLLLTd", "...dLLdddLLTd",
              "...dLLLdLLLTd", "...dLLLdLLLTd", "...dLLLLLLLTd", "...dLLLLLLLTd", "...dLLLLLLLTd",
              "...dTTTTTTTTd", "..dddddddddddd", "..dttttttttttd", "..dTTTTTTTTTTd",
              "..dddddddddddd"],
    "sleep": ["", ".....dddd", "...ddyyd...dddd", "..dyyyd......d", "..dyyd......d",
              ".dyyyd.....dddd", ".dyyd", ".dyyd", ".dyyyd", "..dyyyd....ddd", "..dyyyydd...d",
              "...ddyyyyyd.ddd", ".....ddddd"],
    "all": ["", "", ".dd.dddddddddd", ".dd.dLLLLLLLLd", "....dddddddddd", "",
            ".dd.dddddddddd", ".dd.dLLLLLLLLd", "....dddddddddd", "",
            ".dd.dddddddddd", ".dd.dLLLLLLLLd", "....dddddddddd"],
}

LIFELOG_SPRITES = []


def life_log():
    img = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    S = LIFELOG_SPRITES
    S.clear()
    PW, PH = 224, 184
    bevel(img, 0, 0, PW, PH, LL["d"], LL["t"], LL["L"], LL["T"])
    rect(img, 1, PH - 8, PW - 2, 4, LL["r"])  # red band like the item
    rect(img, 1, PH - 8, PW - 2, 1, LL["p"])
    for x in range(10, PW - 10, 16):  # polka dots of the cover
        for y in (3,):
            rect(img, x, y, 2, 2, LL["L"])
    # page
    rect(img, 7, 7, PW - 14, PH - 17, LL["W"])
    frame(img, 7, 7, PW - 14, PH - 17, LL["d"])
    rect(img, 8, 28, PW - 16, 1, LL["T"])  # header separator
    S.append(("panel", 0, 0, PW, PH, "画面全体。タイトルは (12,12) 付近に文字描画"))
    S.append(("header", 8, 8, 208, 20, "見出し欄。右側 (118,9) から絞り込みタブを4つ並べる"))
    S.append(("list_area", 12, 32, 186, 132, "行 186×22 を6行(y = 32 + 22*n)"))
    frame(img, 202, 32, 8, 132, LL["d"])
    rect(img, 203, 33, 6, 130, LL["L"])
    S.append(("scroll_track", 202, 32, 8, 132, "スクロールバーの溝"))
    S.append(("footer", 8, 165, 208, 10, "件数などの文字欄"))
    # rows
    for i, (fill, line, label) in enumerate([(LL["W"], LL["L"], "normal"),
                                             (LL["h"], LL["L"], "alt"),
                                             (LL["L"], LL["T"], "hover")]):
        y = 186 + i * 22
        rect(img, 0, y, 186, 22, fill)
        rect(img, 0, y + 21, 186, 1, line)
        if label == "hover":
            frame(img, 0, y, 186, 22, LL["T"])
        frame(img, 2, y + 2, 18, 18, LL["T"])  # icon slot
        rect(img, 3, y + 3, 16, 16, LL["W"])
        S.append((f"row_{label}", 0, y, 186, 22, "アイコン枠 (3,3) 16×16、文字は x=24 から"))
    # icons
    for i, (name, rows) in enumerate(LL_ICONS.items()):
        icon(img, 226, i * 16, rows, LL, 16)
        S.append((f"icon_{name}", 226, i * 16, 16, 16, "種類アイコン" if name != "all" else "絞り込み「すべて」"))
    # scroll thumb
    for i, (fill, label) in enumerate([(LL["t"], "normal"), (LL["L"], "hover")]):
        x = 226 + i * 10
        bevel(img, x, 64, 8, 15, LL["d"], fill, LL["W"], LL["T"])
        S.append((f"scroll_thumb_{label}", x, 64, 8, 15, ""))
    # tabs
    for i, (fill, light, dark, label) in enumerate([(LL["T"], LL["t"], LL["d"], "normal"),
                                                    (LL["W"], LL["W"], LL["L"], "selected")]):
        y = 82 + i * 20
        bevel(img, 226, y, 22, 20, LL["d"], fill, light, dark)
        S.append((f"tab_{label}", 226, y, 22, 20, "アイコンを (3,2) に重ねる"))
    return img


# ===================================================================== preview / table
def annotated(img, sprites, k=2):
    big = mc.checker_bg(mc.upscale(img, k), cell=8)
    d = ImageDraw.Draw(big)
    for n, (name, x, y, w, h, _) in enumerate(sprites):
        d.rectangle([x * k, y * k, (x + w) * k - 1, (y + h) * k - 1], outline=(255, 64, 160, 255))
        d.text((x * k + 2, y * k + 1), str(n + 1), fill=(255, 64, 160, 255))
    return big


def table(title, sprites):
    lines = [f"#### {title}", "", "| # | 名前 | x | y | 幅 | 高さ | メモ |", "|---|---|---|---|---|---|---|"]
    for n, (name, x, y, w, h, note) in enumerate(sprites):
        lines.append(f"| {n + 1} | `{name}` | {x} | {y} | {w} | {h} | {note} |")
    return "\n".join(lines)


def main():
    for name, fn, sprites in (("detour_research_notebook", notebook, NOTEBOOK_SPRITES),
                              ("life_log", life_log, LIFELOG_SPRITES)):
        img = fn()
        mc.save_png(os.path.join(GUI, name + ".png"), img)
        mc.save_png(os.path.join(ROOT, "art/previews", f"gui_{name}.png"), annotated(img, sprites))
        if "--table" in sys.argv:
            print(table(f"`textures/gui/{name}.png`(256×256)", sprites))
            print()
    print("ok")


if __name__ == "__main__":
    main()
