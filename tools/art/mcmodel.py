"""Tiny box-model toolkit for Ideal Utilities art.

- Model / Element: cuboids in Minecraft "Java Block" coordinates (1 unit = 1px, y up, north = -Z).
- Each face gets its own texture region (auto-packed), or shares a named region.
- Painters fill a face region. A painter is called with a Face and returns an RGBA Image of
  size (face.w, face.h). Face.world(i, j) gives the 3D point of texel (i, j), so painters can
  shade by position and neighbouring faces stay consistent.
- Exports: Java model JSON, Blockbench .bbmodel (texture embedded), texture PNG.
- render(): small orthographic software renderer for preview images.

Face texture orientation follows vanilla FaceBakery default UVs:
  north: left = +x side, top = +y      south: left = -x side, top = +y
  east : left = +z side, top = +y      west : left = -z side, top = +y
  up   : left = -x side, top = -z      down : left = -x side, top = +z
"""
from __future__ import annotations

import base64
import io
import json
import math
import os
import uuid as uuidlib

import numpy as np
from PIL import Image

DIRS = ["north", "east", "south", "west", "up", "down"]
SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}
NORMALS = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0),
           "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def hexc(h: str):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


CLEAR = (0, 0, 0, 0)


# ---------------------------------------------------------------- faces
class Face:
    def __init__(self, el: "Element", d: str):
        self.el, self.dir = el, d
        f, t = el.frm, el.to
        dx, dy, dz = t[0] - f[0], t[1] - f[1], t[2] - f[2]
        size = {"north": (dx, dy), "south": (dx, dy), "east": (dz, dy), "west": (dz, dy),
                "up": (dx, dz), "down": (dx, dz)}[d]
        self.w, self.h = int(round(size[0])), int(round(size[1]))
        if abs(self.w - size[0]) > 1e-6 or abs(self.h - size[1]) > 1e-6:
            raise ValueError(f"{el.name}.{d}: face size {size} is not whole pixels")
        x1, y1, z1 = f
        x2, y2, z2 = t
        # origin = 3D point at texture top-left; u/v = 3D vectors spanning the face
        self.origin, self.u, self.v = {
            "north": ((x2, y2, z1), (-dx, 0, 0), (0, -dy, 0)),
            "south": ((x1, y2, z2), (dx, 0, 0), (0, -dy, 0)),
            "east": ((x2, y2, z2), (0, 0, -dz), (0, -dy, 0)),
            "west": ((x1, y2, z1), (0, 0, dz), (0, -dy, 0)),
            "up": ((x1, y2, z1), (dx, 0, 0), (0, 0, dz)),
            "down": ((x1, y1, z2), (dx, 0, 0), (0, 0, -dz)),
        }[d]

    def world(self, i, j):
        """3D centre of texel column i, row j."""
        a = (i + 0.5) / self.w
        b = (j + 0.5) / self.h
        return tuple(self.origin[k] + a * self.u[k] + b * self.v[k] for k in range(3))


# ---------------------------------------------------------------- painters
def art(rows, pal):
    """Painter from ASCII rows. '.' = transparent. Size must match the face."""
    def paint(face):
        if len(rows) != face.h or any(len(r) != face.w for r in rows):
            raise ValueError(f"{face.el.name}.{face.dir}: art is {len(rows[0])}x{len(rows)}, "
                             f"face is {face.w}x{face.h}")
        return art_image(rows, pal)
    return paint


def art_image(rows, pal):
    im = Image.new("RGBA", (len(rows[0]), len(rows)), CLEAR)
    for j, r in enumerate(rows):
        for i, ch in enumerate(r):
            if ch != ".":
                im.putpixel((i, j), pal[ch])
    return im


def solid(c):
    c = hexc(c) if isinstance(c, str) else c
    return lambda face: Image.new("RGBA", (face.w, face.h), c)


def by_world(fn):
    """Painter from fn(face, x, y, z, i, j) -> RGBA."""
    def paint(face):
        im = Image.new("RGBA", (face.w, face.h), CLEAR)
        for j in range(face.h):
            for i in range(face.w):
                x, y, z = face.world(i, j)
                im.putpixel((i, j), fn(face, x, y, z, i, j))
        return im
    return paint


# ---------------------------------------------------------------- model
class Element:
    def __init__(self, name, frm, to, faces):
        self.name, self.frm, self.to = name, tuple(frm), tuple(to)
        for v in self.frm + self.to:
            if v < -16 or v > 32:
                raise ValueError(f"{name}: coordinate {v} outside vanilla range [-16, 32]")
        self.faces = faces  # dir -> painter | "region-name" ; missing dir = no face


class Model:
    def __init__(self, name, texture_ref):
        self.name = name
        self.texture_ref = texture_ref  # e.g. "idealutilities:curio/foo"
        self.elements: list[Element] = []
        self.regions = {}  # key -> (w, h, painter)
        self.reference = []  # non-exported helper elements (bbmodel only)

    def add(self, name, frm, to, **faces):
        e = Element(name, frm, to, faces)
        self.elements.append(e)
        return e

    def region(self, key, w, h, painter):
        self.regions[key] = (w, h, painter)

    # -- build texture atlas
    def build(self, sizes=(16, 32, 64)):
        items = []  # (key, w, h, painter, face-or-None)
        for e in self.elements:
            for d in DIRS:
                p = e.faces.get(d)
                if p is None:
                    continue
                f = Face(e, d)
                if isinstance(p, str):
                    rw, rh, _ = self.regions[p]
                    if (rw, rh) != (f.w, f.h):
                        raise ValueError(f"{e.name}.{d}: region {p} is {rw}x{rh}, face {f.w}x{f.h}")
                    continue
                items.append((f"{e.name}.{d}", f.w, f.h, p, f))
        for k, (w, h, p) in self.regions.items():
            items.append((k, w, h, p, None))
        # paint everything first, then let faces with identical pixels share one region
        painted, alias, unique = {}, {}, {}
        for k, w, h, p, f in items:
            im = p(f if f is not None else _DummyFace(w, h))
            if im.size != (w, h):
                raise ValueError(f"{k}: painter returned {im.size}, expected {(w, h)}")
            sig = (w, h, im.tobytes())
            if sig in unique:
                alias[k] = unique[sig]
            else:
                unique[sig] = k
                painted[k] = im
        for size in sizes:
            place = _shelf_pack([(k, im.width, im.height) for k, im in painted.items()], size)
            if place is not None:
                break
        else:
            raise ValueError(f"{self.name}: does not fit in {sizes[-1]}px atlas")
        for k, target in alias.items():
            place[k] = place[target]
        self.size = size
        self.place = place
        tex = Image.new("RGBA", (size, size), CLEAR)
        for k, im in painted.items():
            tex.paste(im, place[k])
        self.texture = tex
        return tex

    def uv_px(self, e, d):
        p = e.faces[d]
        key = p if isinstance(p, str) else f"{e.name}.{d}"
        f = Face(e, d)
        x, y = self.place[key]
        return [x, y, x + f.w, y + f.h]

    # -- exports
    def java_json(self, parent=None, extra=None):
        s = 16.0 / self.size
        out = {}
        if parent:
            out["parent"] = parent
        out["texture_size"] = [self.size, self.size]
        out["textures"] = {"0": self.texture_ref, "particle": self.texture_ref}
        els = []
        for e in self.elements:
            faces = {}
            for d in DIRS:
                if e.faces.get(d) is None:
                    continue
                uv = [_r(c * s) for c in self.uv_px(e, d)]
                faces[d] = {"uv": uv, "texture": "#0"}
            els.append({"name": e.name, "from": [_r(v) for v in e.frm],
                        "to": [_r(v) for v in e.to], "faces": faces})
        out["elements"] = els
        if extra:
            out.update(extra)
        return out

    def bbmodel(self, texture_rel_path):
        buf = io.BytesIO()
        self.texture.save(buf, "PNG")
        src = "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()
        def uid(seed):
            return str(uuidlib.uuid5(uuidlib.NAMESPACE_URL, f"{self.name}/{seed}"))
        elements, outliner, ref_uuids = [], [], []
        for idx, e in enumerate(self.elements + self.reference):
            is_ref = idx >= len(self.elements)
            faces = {}
            for d in DIRS:
                if not is_ref and e.faces.get(d) is not None:
                    faces[d] = {"uv": self.uv_px(e, d), "texture": 0}
                else:
                    faces[d] = {"uv": [0, 0, 0, 0], "texture": None}
            u = uid(("ref/" if is_ref else "") + e.name + str(idx))
            cx = [(a + b) / 2 for a, b in zip(e.frm, e.to)]
            elements.append({"name": e.name, "box_uv": False, "rescale": False, "locked": is_ref,
                             "render_order": "default", "allow_mirror_modeling": True,
                             "from": list(e.frm), "to": list(e.to), "autouv": 0,
                             "color": 7 if is_ref else idx % 8, "origin": cx,
                             "faces": faces, "type": "cube", "uuid": u,
                             "export": not is_ref, "visibility": not is_ref})
            (ref_uuids if is_ref else outliner).append(u)
        if ref_uuids:
            outliner.append({"name": "_reference_player (not exported)", "origin": [8, 24, 8],
                             "color": 7, "uuid": uid("refgroup"), "export": False,
                             "isOpen": False, "locked": True, "visibility": False,
                             "autouv": 0, "children": ref_uuids})
        return {
            "meta": {"format_version": "4.10", "model_format": "java_block", "box_uv": False},
            "name": self.name, "model_identifier": "", "visible_box": [1, 1, 0],
            "variable_placeholders": "", "variable_placeholder_buttons": [],
            "timeline_setups": [], "unhandled_root_fields": {},
            "resolution": {"width": self.size, "height": self.size},
            "elements": elements, "outliner": outliner,
            "textures": [{"path": "", "name": os.path.basename(texture_rel_path), "folder": "",
                          "namespace": "", "id": "0", "width": self.size, "height": self.size,
                          "uv_width": self.size, "uv_height": self.size, "particle": False,
                          "use_as_default": False, "layers_enabled": False,
                          "render_mode": "default", "render_sides": "auto", "frame_time": 1,
                          "frame_order_type": "loop", "frame_order": "", "frame_interpolate": False,
                          "visible": True, "internal": True, "saved": False,
                          "uuid": uid("texture"), "relative_path": texture_rel_path,
                          "source": src}],
        }

    # -- geometry for renderer
    def quads(self, tint=None):
        """Yield (origin, u, v, normal, texture-crop RGBA ndarray)."""
        arr = np.asarray(self.texture)
        for e in self.elements:
            for d in DIRS:
                if e.faces.get(d) is None:
                    continue
                f = Face(e, d)
                x1, y1, x2, y2 = self.uv_px(e, d)
                yield f.origin, f.u, f.v, NORMALS[d], arr[y1:y2, x1:x2], d


class _DummyFace:
    def __init__(self, w, h):
        self.w, self.h, self.dir = w, h, None

    def world(self, i, j):
        return (i, j, 0)


def _r(v):
    v = round(v, 4)
    return int(v) if v == int(v) else v


def _shelf_pack(rects, size):
    """Skyline bottom-left packing; tries a few orderings and keeps the first that fits."""
    orders = [
        sorted(rects, key=lambda r: (-r[2], -r[1], r[0])),
        sorted(rects, key=lambda r: (-r[1] * r[2], r[0])),
        sorted(rects, key=lambda r: (-max(r[1], r[2]), r[0])),
        sorted(rects, key=lambda r: (-r[1], -r[2], r[0])),
    ]
    for order in orders:
        place = _skyline(order, size)
        if place is not None:
            return place
    return None


def _skyline(order, size):
    heights = [0] * size
    place = {}
    for k, w, h in order:
        best = None
        for x in range(0, size - w + 1):
            y = max(heights[x:x + w])
            if y + h <= size and (best is None or (y, x) < best):
                best = (y, x)
        if best is None:
            return None
        y, x = best
        place[k] = (x, y)
        for i in range(x, x + w):
            heights[i] = y + h
    return place


# ---------------------------------------------------------------- reference player
PLAYER_BOXES = {  # Blockbench coords of a standing player, feet at y=0, centred on x=z=8
    "head": ((4, 24, 4), (12, 32, 12)),
    "body": ((4, 12, 6), (12, 24, 10)),
    "right_arm": ((12, 12, 6), (16, 24, 10)),  # player's right = +x
    "left_arm": ((0, 12, 6), (4, 24, 10)),
    "right_leg": ((8, 0, 6), (12, 12, 10)),
    "left_leg": ((4, 0, 6), (8, 12, 10)),
}


def player_quads(color=(150, 156, 170, 255), parts=None, face_mark=True):
    """Flat-coloured mannequin quads. Face side (north of head) gets two eye pixels."""
    for name, (f, t) in PLAYER_BOXES.items():
        if parts and name not in parts:
            continue
        e = Element(name, f, t, {})
        for d in DIRS:
            fc = Face(e, d)
            a = np.zeros((fc.h, fc.w, 4), np.uint8)
            a[:, :] = color
            if face_mark and name == "head" and d == "north":
                a[4, 1] = a[4, 2] = a[4, 5] = a[4, 6] = (60, 64, 80, 255)
            if name.endswith("leg") and d != "up":
                a[:, :, :3] = (a[:, :, :3] * 0.85).astype(np.uint8)
            yield fc.origin, fc.u, fc.v, NORMALS[d], a, d


def player_reference_elements():
    return [Element("ref_" + n, f, t, {}) for n, (f, t) in PLAYER_BOXES.items()]


# ---------------------------------------------------------------- renderer
def render(quad_lists, yaw=35, pitch=30, scale=12, center=None, size=None, bg=(46, 48, 56, 255),
           inflate=None):
    """Orthographic render. quad_lists: iterables of quads (see Model.quads).
    yaw rotates around Y (0 = looking at the north face), pitch tilts down."""
    quads = [q for ql in quad_lists for q in ql]
    cy, sy = math.cos(math.radians(yaw)), math.sin(math.radians(yaw))
    cp, sp = math.cos(math.radians(pitch)), math.sin(math.radians(pitch))

    def view(p):
        x, y, z = p
        # camera looks along +z (from north). rotate world by yaw around Y then pitch around X
        x1 = x * cy - z * sy
        z1 = x * sy + z * cy
        y2 = y * cp + z1 * sp   # camera above, looking down
        z2 = -y * sp + z1 * cp
        return np.array([x1, -y2, z2])  # screen x right, screen y down, depth into screen

    def vdir(v):
        return view(v)  # linear

    pts = []
    for o, u, v, n, tex, d in quads:
        for a in (0, 1):
            for b in (0, 1):
                pts.append(view(tuple(o[k] + a * u[k] + b * v[k] for k in range(3))))
    pts = np.array(pts)
    lo, hi = pts.min(0), pts.max(0)
    if center is None:
        center = (lo + hi) / 2
    if size is None:
        size = (int((hi[0] - lo[0]) * scale) + 2 * scale, int((hi[1] - lo[1]) * scale) + 2 * scale)
    W, H = size
    img = np.zeros((H, W, 4), np.float32)
    img[:, :] = bg
    zbuf = np.full((H, W), np.inf, np.float32)
    off = np.array([W / 2, H / 2]) - center[:2] * scale
    for o, u, v, n, tex, d in quads:
        nv = vdir(n)
        if nv[2] >= -1e-6:  # facing away from camera (camera looks +z)
            continue
        O = view(o)
        U = vdir(u)
        V = vdir(v)
        O2 = O[:2] * scale + off
        U2, V2 = U[:2] * scale, V[:2] * scale
        corners = np.array([O2, O2 + U2, O2 + V2, O2 + U2 + V2])
        x0, y0 = np.floor(corners.min(0)).astype(int)
        x1, y1 = np.ceil(corners.max(0)).astype(int)
        x0, y0 = max(x0, 0), max(y0, 0)
        x1, y1 = min(x1, W), min(y1, H)
        if x1 <= x0 or y1 <= y0:
            continue
        M = np.array([[U2[0], V2[0]], [U2[1], V2[1]]])
        if abs(np.linalg.det(M)) < 1e-9:
            continue
        Mi = np.linalg.inv(M)
        gx, gy = np.meshgrid(np.arange(x0, x1) + 0.5, np.arange(y0, y1) + 0.5)
        rx, ry = gx - O2[0], gy - O2[1]
        a = Mi[0, 0] * rx + Mi[0, 1] * ry
        b = Mi[1, 0] * rx + Mi[1, 1] * ry
        inside = (a >= 0) & (a < 1) & (b >= 0) & (b < 1)
        if not inside.any():
            continue
        th, tw = tex.shape[:2]
        ti = np.clip((a * tw).astype(int), 0, tw - 1)
        tj = np.clip((b * th).astype(int), 0, th - 1)
        col = tex[tj, ti].astype(np.float32)
        depth = O[2] + a * U[2] + b * V[2] - 1e-3  # tiny bias toward later (outer) quads
        sub = zbuf[y0:y1, x0:x1]
        ok = inside & (col[..., 3] > 127) & (depth < sub)
        shade = SHADE[d]
        sub[ok] = depth[ok]
        tgt = img[y0:y1, x0:x1]
        tgt[ok, :3] = col[ok, :3] * shade
        tgt[ok, 3] = 255
    return Image.fromarray(img.clip(0, 255).astype(np.uint8), "RGBA")


# ---------------------------------------------------------------- misc helpers
def upscale(im, k):
    return im.resize((im.width * k, im.height * k), Image.NEAREST)


def checker_bg(im, cell=8, a=(70, 72, 80, 255), b=(58, 60, 68, 255)):
    bg = Image.new("RGBA", im.size, a)
    px = bg.load()
    for y in range(im.height):
        for x in range(im.width):
            if ((x // cell) + (y // cell)) % 2:
                px[x, y] = b
    bg.alpha_composite(im)
    return bg


def hstack(images, gap=12, bg=(46, 48, 56, 255)):
    W = sum(i.width for i in images) + gap * (len(images) + 1)
    H = max(i.height for i in images) + 2 * gap
    out = Image.new("RGBA", (W, H), bg)
    x = gap
    for i in images:
        out.alpha_composite(i, (x, gap + (H - 2 * gap - i.height) // 2))
        x += i.width + gap
    return out


def vstack(images, gap=12, bg=(46, 48, 56, 255)):
    W = max(i.width for i in images) + 2 * gap
    H = sum(i.height for i in images) + gap * (len(images) + 1)
    out = Image.new("RGBA", (W, H), bg)
    y = gap
    for i in images:
        out.alpha_composite(i, (gap, y))
        y += i.height + gap
    return out


def save_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fp:
        json.dump(data, fp, indent=2, ensure_ascii=False)
        fp.write("\n")
    with open(path, encoding="utf-8") as fp:  # parse check
        json.load(fp)


def save_png(path, im):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    im.save(path, optimize=True)
