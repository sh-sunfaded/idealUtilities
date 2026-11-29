"""Pig Dream Piggy Bank block model + texture.

Output: src/main/resources/assets/idealutilities/models/block/pig_dream_piggy_bank.json
        src/main/resources/assets/idealutilities/textures/block/pig_dream_piggy_bank.png (32x32)
        art/models/pig_dream_piggy_bank.bbmodel
        art/previews/pig_dream_piggy_bank.png
Usage : python3 tools/art/gen_piggy_bank.py [--out DIR]   (--out writes json/png to DIR instead)

The body is a core box wrapped by four 1px slabs (flanks / face / rump), so the silhouette is
rounded with 1px steps on every edge. Faces are shaded from their 3D position, so the visible
strips of partly hidden faces line up with their neighbours. Facing north (blockstate rotates).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
import mcmodel as mc  # noqa: E402
from mcmodel import art, by_world, hexc  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/idealutilities")

C = {k: hexc(v) for k, v in dict(
    B="#f3a9be",  # base pink
    L="#ffc4d2",  # light
    H="#ffd6e0",  # highlight
    m="#e88aa3",  # mid shade
    s="#d9728f",  # shade
    k="#b8566f",  # dark (hooves, nostrils)
    e="#4a1a2c",  # outline / eyes / slot
    y="#ffd34a",  # coin
    G="#5cc05a",  # ribbon
    g="#3f8a34",  # ribbon shade
    l="#9be5bb",  # ribbon highlight
).items()}


def inr(v, a, b):
    return a <= v < b


def body_color(face, x, y, z, i, j):
    d = face.dir
    if d == "up":
        if y > 9.5:  # core top: coin slot across the back
            if inr(z, 7, 8) and inr(x, 6, 10):
                return C["y"] if inr(x, 8, 9) else C["e"]
            if inr(z, 8, 9) and inr(x, 6, 10):
                return C["m"]
            edge = x < 6 or x > 10 or z < 5 or z > 11
            return C["L"] if edge else C["H"]
        return C["L"]
    if d == "down":
        return C["s"] if y > 2.5 else C["m"]
    # vertical faces: shade by height
    if d == "north" and z < 3.5:  # face
        if inr(y, 7, 8) and (inr(x, 6, 7) or inr(x, 9, 10)):
            return C["e"]
        if inr(y, 8, 9) and (inr(x, 6, 7) or inr(x, 9, 10)):
            return C["H"]  # brow highlight
        if inr(y, 5, 6) and (inr(x, 5, 6) or inr(x, 10, 11)):
            return C["m"]  # blush
    if y > 9:
        c = C["L"]
    elif y > 8:
        c = C["L"] if d in ("north", "south") else C["B"]
    elif y < 3:
        c = C["s"]
    elif y < 4:
        c = C["m"]
    else:
        c = C["B"]
    # soft highlight dabs on the flanks
    if d in ("east", "west") and x in (4, 12) or d in ("east", "west"):
        if inr(y, 7, 8) and (inr(z, 5, 6) or inr(z, 6, 7)):
            c = C["L"]
    if d == "south" and inr(y, 3, 4):
        c = C["s"]
    return c


def build():
    m = mc.Model("pig_dream_piggy_bank", "idealutilities:block/pig_dream_piggy_bank")
    body = by_world(body_color)
    all6 = {d: body for d in mc.DIRS}
    m.add("core", (5, 2, 4), (11, 10, 12), **all6)
    # 1px slabs around the core round off every edge (inner faces touch the core: omitted)
    side = {d: body for d in ("north", "south", "up", "down")}
    m.add("flank_right", (11, 3, 4), (12, 9, 12), east=body, **side)
    m.add("flank_left", (4, 3, 4), (5, 9, 12), west=body, **side)
    cap = {d: body for d in ("east", "west", "up", "down")}
    m.add("face", (5, 3, 3), (11, 9, 4), north=body, **cap)
    m.add("rump", (5, 3, 12), (11, 9, 13), south=body, **cap)
    m.add("snout", (6, 4, 2), (10, 7, 3),
          north=art(["LBBL", "kBBk", "mmmm"], C), east=art(["L", "B", "m"], C),
          west=art(["L", "B", "m"], C), up=art(["LLLL"], C), down=art(["mmmm"], C))
    for name, x in (("ear_right", 9), ("ear_left", 5)):
        inner = ["Lm", "mm"] if x == 9 else ["mL", "mm"]
        m.add(name, (x, 10, 4), (x + 2, 12, 5),
              north=art(inner, C), south=art(["BB", "mm"], C), up=art(["LL"], C),
              east=art(["B", "m"], C), west=art(["B", "m"], C))
    # green ribbon bow between the ears
    for name, x in (("ribbon_loop_left", 6.5), ("ribbon_loop_right", 8.5)):
        m.add(name, (x, 10, 5), (x + 1, 12, 6),
              north=art(["l", "G"], C), south=art(["G", "g"], C), up=art(["l"], C),
              east=art(["G", "g"], C), west=art(["G", "g"], C))
    m.add("ribbon_knot", (7.5, 10, 4), (8.5, 11, 6),
          north=art(["g"], C), up=art(["G", "G"], C))
    m.add("tail", (7.5, 6, 13), (8.5, 7, 14),
          east=art(["m"], C), west=art(["m"], C), south=art(["m"], C), down=art(["s"], C))
    m.add("tail_curl", (7.5, 7, 14), (8.5, 8, 15),
          north=art(["s"], C), east=art(["m"], C), west=art(["m"], C), south=art(["B"], C),
          up=art(["L"], C), down=art(["s"], C))
    for name, x, z in (("leg_fr", 9, 4), ("leg_fl", 5, 4), ("leg_br", 9, 10), ("leg_bl", 5, 10)):
        side = art(["mm", "kk"], C)
        m.add(name, (x, 0, z), (x + 2, 2, z + 2),
              north=side, south=side, east=side, west=side, down=art(["kk", "kk"], C))
    return m


def preview(m):
    tex = mc.checker_bg(mc.upscale(m.texture, 8), cell=8)
    views = [mc.render([m.quads()], yaw=y, pitch=p, scale=22)
             for y, p in ((-35, 28), (35, 28), (150, 28), (-90, 60))]
    return mc.vstack([mc.hstack([tex] + views[:2]), mc.hstack(views[2:])])


def main():
    out_dir = None
    if "--out" in sys.argv:
        out_dir = sys.argv[sys.argv.index("--out") + 1]
    m = build()
    m.build(sizes=(32, 64))
    model = m.java_json(parent="minecraft:block/block")
    tex_path = os.path.join(ASSETS, "textures/block/pig_dream_piggy_bank.png")
    json_path = os.path.join(ASSETS, "models/block/pig_dream_piggy_bank.json")
    if out_dir:
        tex_path = os.path.join(out_dir, "pig_dream_piggy_bank.png")
        json_path = os.path.join(out_dir, "pig_dream_piggy_bank.json")
    mc.save_png(tex_path, m.texture)
    mc.save_json(json_path, model)
    rel = "../../src/main/resources/assets/idealutilities/textures/block/pig_dream_piggy_bank.png"
    mc.save_json(os.path.join(ROOT, "art/models/pig_dream_piggy_bank.bbmodel"), m.bbmodel(rel))
    mc.save_png(os.path.join(ROOT, "art/previews/pig_dream_piggy_bank.png"), preview(m))
    print("wrote", json_path, tex_path, f"({m.size}x{m.size}, {len(m.elements)} elements)")


if __name__ == "__main__":
    main()
