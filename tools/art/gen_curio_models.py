"""Generate the 7 Curios body-display models.

Outputs (relative to repo root):
  src/main/resources/assets/idealutilities/models/curio/<id>.json   Java Block/Item model
  src/main/resources/assets/idealutilities/textures/curio/<id>.png  its texture
  art/models/<id>.bbmodel                                            Blockbench project
  art/previews/curio_<id>.png                                        preview sheet

Coordinate convention (see PARTS.md "身体表示モデルの座標"):
  Models are authored on a standing player in Blockbench coordinates: feet at y=0, centred on
  x=z=8, facing north (-Z). The player's RIGHT side is +X. The neck point (8, 24, 8) is the
  pivot of both the head and body ModelParts.

Usage: python3 tools/art/gen_curio_models.py [item_id ...]
"""
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(__file__))
import mcmodel as mc  # noqa: E402
from mcmodel import art, hexc  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/idealutilities")


def pal(**kw):
    return {k: hexc(v) for k, v in kw.items()}


def flip(p):
    return lambda face: p(face).transpose(Image.FLIP_LEFT_RIGHT)


def mirror_x(model, src_names, rename):
    """Mirror elements across x=8 (player's right <-> left). Only for art() painters."""
    for e in list(model.elements):
        if e.name not in src_names:
            continue
        f, t = e.frm, e.to
        nf = (16 - t[0], f[1], f[2])
        nt = (16 - f[0], t[1], t[2])
        faces = {}
        for d, p in e.faces.items():
            if p is None:
                continue
            nd = {"east": "west", "west": "east"}.get(d, d)
            faces[nd] = flip(p)
        model.add(rename(e.name), nf, nt, **faces)


# ===================================================================== 1 towel (necklace / body)
def towel():
    m = mc.Model("towel_that_fights_with_me", "idealutilities:curio/towel_that_fights_with_me")
    P = pal(a="#9ae6ee", h="#e4fdfd", s="#5cbccf", S="#3a92a8", r="#e0414d", W="#ffffff",
            n="#24406a", o="#12303d")
    # right end (player's right = +x). north face: left column = outer edge (x=12)
    front_r = ["sah", "aah", "saa", "saa", "aah", "saa", "nWr", "nWr", "SsS"]
    outer = ["s", "s", "S", "s", "s", "S", "n", "n", "S"]
    inner = ["a", "a", "a", "s", "a", "a", "r", "r", "S"]
    m.add("end_right", (9, 15, 5), (12, 24, 6),
          north=art(front_r, P), east=art(outer, P), west=art(inner, P), down=art(["SsS"], P))
    mirror_x(m, {"end_right"}, lambda n: "end_left")
    m.add("back_band", (4, 21, 10), (12, 24, 11),
          south=art(["ahhaaaah", "aaaaaaaa", "ssSsssSs"], P),
          east=art(["a", "s", "S"], P), west=art(["a", "s", "S"], P),
          down=art(["ssssssss"], P))
    return m, "body"


# ===================================================================== 2 earphones (head)
def earphones():
    m = mc.Model("earphones_that_shield_me", "idealutilities:curio/earphones_that_shield_me")
    P = pal(w="#ffffff", l="#dfe3ec", g="#a3a9b8", d="#646a7c", B="#6a8af0", k="#26262f")
    m.add("bud_right", (12, 28, 7), (14, 30, 9),
          north=art(["wl", "lg"], P), south=art(["lg", "gd"], P),
          east=art(["lw", "gB"], P), up=art(["ww", "wl"], P), down=art(["gg", "dd"], P))
    m.add("stem_right", (13, 26, 7), (14, 28, 8),
          north=art(["w", "l"], P), south=art(["l", "g"], P), east=art(["l", "g"], P),
          west=art(["g", "d"], P), down=art(["d"], P))
    mirror_x(m, {"bud_right", "stem_right"}, lambda n: n.replace("right", "left"))
    return m, "head"


# ===================================================================== 3 earrings (head)
def earrings():
    m = mc.Model("earrings_of_inner_light", "idealutilities:curio/earrings_of_inner_light")
    P = pal(s="#e8ecf4", S="#9aa2b4", h="#e2c6ff", p="#a974f2", q="#6f33c8", d="#4a1d98",
            k="#2a1248")
    # hook -> narrow gem top -> wide gem bottom = drop shape (sits behind the earphone stem)
    m.add("hook_right", (12.5, 26, 8), (13.5, 27, 9),
          north=art(["S"], P), south=art(["S"], P), east=art(["s"], P), up=art(["s"], P))
    m.add("gem_top_right", (12.5, 25, 8), (13.5, 26, 9),
          north=art(["h"], P), south=art(["p"], P), east=art(["h"], P), up=art(["h"], P))
    m.add("gem_right", (12.5, 24, 7.5), (13.5, 25, 9.5),
          north=art(["q"], P), south=art(["d"], P), east=art(["pq"], P),
          up=art(["p", "p"], P), down=art(["d", "d"], P))
    mirror_x(m, {"hook_right", "gem_top_right", "gem_right"}, lambda n: n.replace("right", "left"))
    return m, "head"


# ===================================================================== 4 arcade prize (charm)
def arcade_prize():
    m = mc.Model("arcade_prize", "idealutilities:curio/arcade_prize")
    P = pal(p="#e8506e", l="#ff9fb4", d="#a52a47", W="#ffe0ea", k="#3b1020", c="#fbf3dc",
            C="#c9b78a", b="#4a8ae0", B="#4a74d8")
    m.add("strap_top", (9, 14, 4.5), (12, 15, 5.5),
          north=art(["bbb"], P), up=art(["bbb"], P), down=art(["BBB"], P),
          east=art(["B"], P), west=art(["b"], P))
    for name, x in (("strap_right", 11), ("strap_left", 9)):
        m.add(name, (x, 12, 4.5), (x + 1, 14, 5.5),
              north=art(["b", "B"], P), east=art(["B", "B"], P), west=art(["b", "b"], P),
              down=art(["B"], P))
    m.add("cap", (10, 11, 4), (11, 13, 5),
          north=art(["c", "C"], P), south=art(["C", "C"], P), east=art(["C", "C"], P),
          west=art(["c", "C"], P), up=art(["c"], P))
    m.add("bottle", (9, 8, 3.5), (12, 11, 5.5),
          north=art(["llp", "lWp", "pdd"], P), east=art(["dp", "dp", "dd"], P),
          west=art(["lp", "pp", "dd"], P), up=art(["llp", "ppd"], P),
          down=art(["ddd", "ddd"], P))
    return m, "charm"


# ===================================================================== 5 lipstick (charm)
def lipstick():
    m = mc.Model("true_to_self_lady_lipstick", "idealutilities:curio/true_to_self_lady_lipstick")
    P = pal(G="#e0c08a", g="#f4ddb0", D="#9a6f2a", c="#c8a878", y="#e8c36a", r="#e5484d",
            R="#a82a33", L="#ff9a9a", k="#3a1a1c")
    m.add("chain_top", (10, 14, 4), (13, 15, 5),
          north=art(["GGG"], P), south=art(["DDD"], P), up=art(["ggg"], P),
          down=art(["DDD"], P), east=art(["D"], P), west=art(["G"], P))
    m.add("chain_link", (11.5, 11, 4), (12.5, 14, 5),
          north=art(["G", "D", "G"], P), south=art(["D", "D", "D"], P),
          east=art(["D", "D", "D"], P), west=art(["G", "G", "G"], P))
    m.add("tube", (9, 8, 3.5), (11, 11, 5.5),
          north=art(["gy", "Gc", "DD"], P), west=art(["gy", "Gc", "DD"], P),
          up=art(["gG", "GG"], P), down=art(["DD", "DD"], P))
    m.add("bullet", (9.5, 11, 4), (10.5, 13, 5),
          north=art(["L", "r"], P), south=art(["r", "R"], P), east=art(["r", "R"], P),
          west=art(["L", "r"], P), up=art(["L"], P))
    m.add("cap", (11, 8, 3.5), (13, 11, 5.5),
          north=art(["gy", "GG", "DD"], P), east=art(["GD", "GD", "DD"], P),
          up=art(["yy", "yG"], P), down=art(["kk", "kk"], P))
    return m, "charm"


# ===================================================================== 10 rice ball (charm)
def onigiri():
    m = mc.Model("ever_rolling_source_of_energy",
                 "idealutilities:curio/ever_rolling_source_of_energy")
    P = pal(w="#f2f2ea", W="#ffffff", g="#cdcdc2", G="#a8a89c", n="#2c3a30", N="#1c261f",
            m="#4a5e4c", r="#e8566a", R="#b83048", k="#34343c")
    m.add("string_top", (9, 14, 4), (11, 15, 5),
          north=art(["rr"], P), south=art(["RR"], P), up=art(["rr"], P),
          down=art(["RR"], P), east=art(["R"], P), west=art(["r"], P))
    m.add("string", (9.5, 12, 4), (10.5, 14, 5),
          north=art(["r", "R"], P), south=art(["R", "R"], P), east=art(["R", "R"], P),
          west=art(["r", "r"], P))
    m.add("rice_top", (9, 10, 3.5), (11, 12, 5.5),
          north=art(["Ww", "wg"], P), east=art(["gw", "Gg"], P), west=art(["Ww", "wg"], P),
          up=art(["Ww", "wg"], P))
    m.add("rice_bottom", (8, 8, 3.5), (12, 10, 5.5),
          north=art(["wmnw", "gnNg"], P), east=art(["gw", "Gg"], P),
          west=art(["wg", "gG"], P), up=art(["Wwww", "wwwg"], P),
          down=art(["GnnG", "GNNG"], P))
    return m, "charm"


# ===================================================================== 12 pouch (belt / body)
def pouch():
    m = mc.Model("everyday_belongings", "idealutilities:curio/everyday_belongings")
    P = pal(o="#243a52", e="#eaf4fc", b="#a8c4dc", g="#8090a8", m="#9ad0a8", p="#c9a0e8",
            k="#f0a0b8", y="#f6df7e", c="#fff6c0", Y="#c8a848", B="#4a74d8")
    m.add("belt", (3.5, 12, 5.5), (12.5, 13, 10.5),
          north=art(["BBBBYBBBB"], P), south=art(["BBBBBBBBB"], P),
          east=art(["BBBBB"], P), west=art(["BBBBB"], P))
    m.add("pouch", (5, 11, 10.5), (11, 15, 12.5),
          south=art(["ggggog", "epeeke", "eemyye", "bbbbbb"], P),
          east=art(["gg", "eb", "eb", "bb"], P), west=art(["gg", "be", "be", "bb"], P),
          up=art(["bggggb", "bggggb"], P), down=art(["bbbbbb", "gggggg"], P))
    m.add("towel_roll", (6, 15, 10.5), (10, 17, 12.5),
          south=art(["ccyy", "yyYY"], P), north=art(["yycc", "YYyy"], P),
          up=art(["cccc", "cyyc"], P), east=art(["Yy", "cY"], P), west=art(["yY", "Yc"], P))
    return m, "body"


BUILDERS = {
    "towel_that_fights_with_me": towel,
    "earphones_that_shield_me": earphones,
    "earrings_of_inner_light": earrings,
    "arcade_prize": arcade_prize,
    "true_to_self_lady_lipstick": lipstick,
    "ever_rolling_source_of_energy": onigiri,
    "everyday_belongings": pouch,
}


def preview(m, part):
    tex = mc.checker_bg(mc.upscale(m.texture, 256 // m.size), cell=16)
    close = [mc.render([m.quads()], yaw=y, pitch=28, scale=28) for y in (-35, 35, 145, 215)]
    body = [mc.render([mc.player_quads(), m.quads()], yaw=y, pitch=18, scale=9)
            for y in (-25, -90, 160)]
    if part == "head":  # zoom on head
        zoom = [mc.render([mc.player_quads(parts={"head", "body", "right_arm", "left_arm"}),
                           m.quads()], yaw=y, pitch=15, scale=22, center=None)
                for y in (0, -60)]
        body = body + zoom
    return mc.vstack([mc.hstack([tex] + close), mc.hstack(body)])


def main(ids):
    for item_id in ids:
        m, part = BUILDERS[item_id]()
        m.reference = mc.player_reference_elements()
        m.build()
        mc.save_png(os.path.join(ASSETS, "textures/curio", item_id + ".png"), m.texture)
        mc.save_json(os.path.join(ASSETS, "models/curio", item_id + ".json"), m.java_json())
        rel = "../../src/main/resources/assets/idealutilities/textures/curio/" + item_id + ".png"
        mc.save_json(os.path.join(ROOT, "art/models", item_id + ".bbmodel"), m.bbmodel(rel))
        mc.save_png(os.path.join(ROOT, "art/previews", "curio_" + item_id + ".png"),
                    preview(m, part))
        lo = [min(e.frm[k] for e in m.elements) for k in range(3)]
        hi = [max(e.to[k] for e in m.elements) for k in range(3)]
        print(f"{item_id:32s} part={part:5s} tex={m.size}x{m.size} elements={len(m.elements):2d} "
              f"bbox from {lo} to {hi}")


if __name__ == "__main__":
    main(sys.argv[1:] or list(BUILDERS))
