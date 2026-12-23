#!/usr/bin/env python3
"""
Draws the project icon in the style of Create and its addons: one chunky object with cel shading
and a white outline on a blue blueprint disc. Everything is original art, rendered by the tiny
rasteriser below. Writes the project icon and the mod list logo inside the jar.

    python3 tools/draw_icon.py
"""
import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SIZE, SS = 512, 4
W = SIZE * SS

# colour ramps from deep shadow to highlight
WOOD = [(58, 24, 38), (104, 42, 56), (156, 66, 62), (206, 100, 68), (238, 148, 84), (255, 196, 122), (255, 232, 180)]
SPLIT = [(214, 150, 102), (228, 170, 116), (240, 192, 134), (250, 212, 156), (255, 228, 180), (255, 240, 206), (255, 249, 230)]
ANDESITE = [(34, 42, 54), (54, 66, 78), (82, 97, 106), (118, 134, 138), (156, 170, 168), (196, 206, 198), (232, 236, 226)]
RAMPS = np.array([WOOD, SPLIT, ANDESITE], np.float32)
CRACK = (46, 18, 32)

TEETH, BROKEN, PHASE = 8, 1, 8
R_IN, R_OUT, R_TIP, HALF, BREAK = 4.5, 6.8, 9.8, 1.8, 7.2
Z_RIM, Z_WEB, Z_TOOTH, Z_SHAFT = 1.8, .9, 1.4, 3.4


def rot(yaw, tilt, roll):
    y, t, r = map(math.radians, (yaw, tilt, roll))
    ry = np.array([[math.cos(y), 0, math.sin(y)], [0, 1, 0], [-math.sin(y), 0, math.cos(y)]])
    rx = np.array([[1, 0, 0], [0, math.cos(t), -math.sin(t)], [0, math.sin(t), math.cos(t)]])
    rz = np.array([[math.cos(r), -math.sin(r), 0], [math.sin(r), math.cos(r), 0], [0, 0, 1]])
    return rz @ rx @ ry


def polar(a, r, t=0.0):
    """Point at radius r along angle a (degrees), shifted t sideways."""
    c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
    return c * r - s * t, s * r + c * t


def ngon(n, r, a):
    return [polar(a + k * 360 / n, r) for k in range(n)]


def inset(poly, d):
    """Moves every edge of a CCW polygon inwards by d."""
    p = np.array(poly, float)
    e = np.roll(p, -1, 0) - p
    n = np.column_stack([-e[:, 1], e[:, 0]]) / np.linalg.norm(e, axis=1)[:, None]
    m = np.roll(n, 1, 0)
    return p + (n + m) * d / (1 + (n * m).sum(1))[:, None]


def wall(low, z0, high, z1, ramp, split=()):
    k = len(low)
    return [([(*low[i], z0), (*low[(i + 1) % k], z0), (*high[(i + 1) % k], z1), (*high[i], z1)], 1 if i in split else ramp) for i in range(k)]


def block(poly, z0, z1, ramp=0, bevel=.28, split=()):
    """An extruded polygon with a bevelled front; walls listed in `split` show fresh wood."""
    top = inset(poly, bevel)
    return wall(poly, z0, poly, z1 - bevel, ramp, split) + wall(poly, z1 - bevel, top, z1, ramp, split) + [([(*p, z1) for p in top], ramp)]


JAG = [(-.5, -.75), (.55, -.1), (-.35, .6), (.3, 1.05)]   # the break across a tooth: (radial, sideways)


def tooth(k, r0, r1, z=Z_TOOTH, **style):
    a = PHASE + k * 360 / TEETH
    return block([polar(a, r0, -HALF), polar(a, r1, -HALF), polar(a, r1, HALF), polar(a, r0, HALF)], -z, z, **style)


def gear():
    outer, hole = ngon(16, R_OUT, PHASE + 11.25), ngon(16, R_IN, PHASE + 11.25)
    bevel_out, bevel_in = inset(outer, .3), ngon(16, R_IN + .3, PHASE + 11.25)
    faces = wall(outer, -Z_RIM, outer, Z_RIM - .3, 0) + wall(outer, Z_RIM - .3, bevel_out, Z_RIM, 0)
    faces += wall(bevel_out, Z_RIM, bevel_in, Z_RIM, 0) + wall(bevel_in, Z_RIM, hole, Z_RIM - .3, 0) + wall(hole, Z_RIM - .3, hole, Z_WEB, 0)
    faces += [([(*p, Z_WEB) for p in hole], 0)]
    for k in range(TEETH):
        if k != BROKEN:
            faces += tooth(k, R_OUT - .7, R_TIP)
    a = PHASE + BROKEN * 45
    faces += block([polar(a, R_OUT - .7, -HALF), polar(a, BREAK, -HALF), *(polar(a, BREAK + r, t) for r, t in JAG), polar(a, BREAK, HALF),
                    polar(a, R_OUT - .7, HALF)], -Z_TOOTH, Z_TOOTH, bevel=.12, split=range(1, 6))
    faces += block(ngon(4, 3.9, PHASE + 45), Z_WEB, Z_RIM, bevel=.2)
    return faces + block(ngon(4, 2, PHASE + 45), Z_WEB, Z_SHAFT, 2, .22)


def fragment(turn, to):
    a = PHASE + BROKEN * 45
    piece = [polar(a, BREAK, -HALF), polar(a, R_TIP, -HALF), polar(a, R_TIP, HALF), polar(a, BREAK, HALF),
             *(polar(a, BREAK + r, t) for r, t in JAG[::-1])]
    pivot = np.array((*polar(a, (BREAK + R_TIP) / 2), 0))
    back = [([(x, y, -Z_TOOTH) for x, y in piece[::-1]], 0)]
    return [((np.array(f) - pivot) @ turn.T * 1.2 + to, ramp) for f, ramp in block(piece, -Z_TOOTH, Z_TOOTH, bevel=.2, split=range(3, 8)) + back]


def raster(faces, size, scale, centre):
    """Orthographic z-buffer: depth, face normal, ramp index and position of every pixel."""
    depth, info = np.full((size, size), -1e9), np.zeros((size, size, 7), np.float32)
    for pts, ramp in faces:
        p = np.asarray(pts, float)
        normal = sum(np.cross(a, b) for a, b in zip(p, np.roll(p, -1, 0)))
        normal = normal / np.linalg.norm(normal)
        if normal[2] <= 1e-6:
            continue
        s = p[:, :2] * (scale, -scale) + centre
        x0, y0 = np.maximum(s.min(0).astype(int), 0)
        x1, y1 = np.minimum(s.max(0).astype(int) + 2, size)
        if x0 >= x1 or y0 >= y1:
            continue
        mask = Image.new("1", (int(x1 - x0), int(y1 - y0)))
        ImageDraw.Draw(mask).polygon([tuple(q) for q in s - (x0, y0)], fill=1)
        gy, gx = np.mgrid[y0:y1, x0:x1]
        wx, wy = (gx - centre[0]) / scale, (centre[1] - gy) / scale
        z = p[0, 2] - ((wx - p[0, 0]) * normal[0] + (wy - p[0, 1]) * normal[1]) / normal[2]
        win = np.asarray(mask) & (z > depth[y0:y1, x0:x1])
        depth[y0:y1, x0:x1][win] = z[win]
        info[y0:y1, x0:x1][win] = np.column_stack([np.broadcast_to([*normal, ramp], (win.sum(), 4)), wx[win], wy[win], z[win]])
    return depth, info


LAMP = np.array([-13., 24., 19.])


def shade(depth, info, faces):
    """Cel shading: a near lamp gives soft steps along a face, a shadow map drops two tones."""
    pos, normal = info[..., 4:7], info[..., :3]
    to = LAMP - pos
    lit = (normal * to).sum(-1) / np.linalg.norm(to, axis=-1)
    f = LAMP / np.linalg.norm(LAMP)
    r = np.cross((0, 1, 0), f); r /= np.linalg.norm(r)
    view = np.array([r, np.cross(f, r), f])
    n, k = 1400, 48
    lamp_depth, _ = raster([(np.asarray(p, float) @ view.T, ramp) for p, ramp in faces], n, k, (n / 2, n / 2))
    q = pos @ view.T
    ix, iy = ((q[..., i] * s * k + n / 2).round().astype(int).clip(0, n - 1) for i, s in ((0, 1), (1, -1)))
    shadow = (lamp_depth[iy, ix] > q[..., 2] + .15) & (lit > .12)
    tone = np.clip(lit * 5.4 + 1.2, 0, 6) - 1.7 * shadow
    return RAMPS[info[..., 3].astype(int), tone.round().astype(int).clip(0, 6)]


def ribbon(path, width):
    """A tapered crack along `path` as a polygon."""
    p = np.array(path, float)
    t = np.gradient(p, axis=0)
    n = np.column_stack([-t[:, 1], t[:, 0]]) / np.linalg.norm(t, axis=1)[:, None] * width / 2 * np.linspace(1, .2, len(p))[:, None]
    return np.vstack([p + n, (p - n)[::-1]])


# (distance from the centre, sideways), along the gap between two teeth
CRACK_ANGLE = PHASE + 202.5
CRACKS = [([(7.0, 0), (6.2, -.6), (5.2, .6), (4.2, -.4), (3.3, .7), (2.5, -.2), (1.7, .5)], 1.7),
          ([(5.2, .6), (5.6, 1.9), (5.1, 3.0)], .9)]


def cracks(colour, info, m, scale, centre):
    """Paints the cracks on the rim and hub, then on the web below, each at its own height."""
    facing, height = info[..., :3] @ m[:, 2], info[..., 4:7] @ m[:, 2]
    for z, reach in ((Z_RIM, .31), (Z_WEB, .01)):
        level = (facing > .5) & (np.abs(height - z) < reach) & (info[..., 3] == 0)
        for shift, ink in ((.22, WOOD[6]), (0, CRACK)):
            layer = Image.new("1", (W, W))
            for path, width in CRACKS:
                p = np.array([(*polar(CRACK_ANGLE, r, t + shift), z) for r, t in ribbon(path, width)]) @ m.T
                ImageDraw.Draw(layer).polygon([tuple(q) for q in p[:, :2] * (scale, -scale) + centre], fill=1)
            colour[np.asarray(layer) & level] = ink


def disc():
    """Blueprint disc in the proportions of Create's icon (measured on a 250 px copy)."""
    k = SIZE / 250
    y, x = np.mgrid[0:SIZE, 0:SIZE] + .5 - SIZE / 2
    d = np.hypot(x, y)
    step = 61 * k
    rgb = np.full((SIZE, SIZE, 3), (83., 151., 210.))
    rgb[(np.abs((x + step / 2) % step - step / 2) < 3 * k) | (np.abs((y + step / 2) % step - step / 2) < 3 * k)] = (91, 161, 217)
    rgb[(np.abs(x + step) < 6.5 * k) | (np.abs(y + step) < 6.5 * k)] = (114, 188, 238)
    t = np.clip((d / (113.5 * k) - .64) / .36, 0, 1)
    rgb *= 1 - .32 * (t * t * (3 - 2 * t))[..., None]
    return rgb, np.clip(113.5 * k - d + .5, 0, 1)[..., None], np.clip(120 * k - d + .5, 0, 1)[..., None]


def grow(mask, r):
    """Widens a mask by r pixels in small round steps, so that the outline stays smooth."""
    for _ in range(r // 4):
        mask = np.any([np.roll(mask, (dy, dx), (0, 1)) for dy in range(-4, 5) for dx in range(-4, 5) if dx * dx + dy * dy <= 17], axis=0)
    return mask


def shrink(image):
    return image.reshape(SIZE, SS, SIZE, SS, -1).mean((1, 3))


POSE, SCALE, CENTRE = rot(-26, 24, -6), 18.6 * SS, (W * .435, W * .565)
FLY = rot(35, 25, -35), np.array([7.6, 8.4, 1.5])


def main():
    faces = [(np.asarray(p, float) @ POSE.T, ramp) for p, ramp in gear()] + fragment(FLY[0] @ POSE, FLY[1])
    depth, info = raster(faces, W, SCALE, CENTRE)
    colour = shade(depth, info, faces)
    cracks(colour, info, POSE, SCALE, CENTRE)
    solid = depth > -1e8
    body, outline = shrink(solid), shrink(grow(solid, 9 * SS))
    blue, inner, edge = disc()
    rgb = blue * (1 - outline) + 255 * (outline - body) + shrink(colour * solid[..., None])
    rgb = rgb * inner + 255 * (1 - inner)
    icon = Image.fromarray(np.dstack([rgb, edge * 255]).clip(0, 255).round().astype(np.uint8), "RGBA")
    icon.save(ROOT / "docs/icon.png", optimize=True)
    icon.resize((256, 256), Image.LANCZOS).save(ROOT / "src/main/resources/logo.png", optimize=True)


if __name__ == "__main__":
    main()
