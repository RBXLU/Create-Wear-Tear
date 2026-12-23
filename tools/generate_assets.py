#!/usr/bin/env python3
"""
Draws the original art of Create: Wear & Tear: the hardening compound fluid, the compound layer
of its bucket and mechanical scrap. Worn part textures are not drawn here: the mod generates them
in game from the player's own Create install (see client/assets/WornAssets).

    python3 tools/generate_assets.py
"""
import json
from pathlib import Path

import numpy as np
from PIL import Image

TEXTURES = Path(__file__).resolve().parent.parent / "src/main/resources/assets/create_wear/textures"
FRAMES = 32

STEEL = np.array([(50, 54, 63), (59, 64, 74), (70, 76, 86), (83, 90, 99), (100, 107, 114)])
BRASS, GOLD = (206, 158, 70), (250, 218, 126)

PALETTE = {
    "#": (58, 34, 20), "d": (92, 60, 34), "m": (128, 88, 50), "l": (162, 117, 68), "h": (199, 153, 96), "s": (228, 192, 138),
    "X": (40, 46, 47), "g": (90, 99, 97), "G": (138, 148, 142), "W": (204, 212, 202),
    "0": STEEL[0], "1": STEEL[1], "2": STEEL[2], "3": STEEL[3], "4": STEEL[4], "b": BRASS, "y": GOLD,
}

# drawn over the vanilla bucket by the item model, so no vanilla pixels are copied
BUCKET = """
................
................
.....011110.....
...0123443210...
...124byyb321...
...01234byb20...
....0123320.....
......21.12.....
......21.13.....
......1..2b.....
.........y......
"""

# a cogwheel with a third of it gone, one of the lost teeth and a nut
SCRAP = """
.....####.......
.###.#hl#.###...
.#hl##hl##hl#...
.#llhhllhhlm#...
..#hllllllm#....
..#hXXXXXXm#....
###lXWGGgXs#....
#hllXGGggXm#....
#llmXGgggXs#....
###mXXXXXs#.....
..#mmmdms#..##..
.#lmdddm#..#hl#.
.#mm##ms#..#lmd#
.###..##.XX.#d#.
........XWgX.#..
.........XX.....
"""


def save(pixels, name):
    path = TEXTURES / name
    path.parent.mkdir(parents=True, exist_ok=True)
    Image.fromarray(np.asarray(pixels, np.uint8)).save(path, optimize=True)


def draw(art, name):
    rows = [row.ljust(16, ".") for row in art.strip("\n").split("\n")]
    rows += ["." * 16] * (16 - len(rows))
    save([[(*PALETTE[c], 255) if c != "." else (0, 0, 0, 0) for c in row] for row in rows], name)


def compound(size, wave, vein):
    """Even bands of dark steel; a golden vein follows the crest of a band and breaks up along the way."""
    height = np.arcsin(np.clip(wave, -1, 1)) / np.pi + .5
    pixels = np.full((size, size, 4), 255)
    pixels[..., :3] = STEEL[np.clip(height * len(STEEL), 0, len(STEEL) - 1).astype(int)]
    crest = height + vein * .16
    pixels[crest > 1, :3] = BRASS
    pixels[crest > 1.07, :3] = GOLD
    return pixels


def fluid(name, size, frame, frametime):
    save(np.concatenate([frame(i / FRAMES) for i in range(FRAMES)]), f"fluid/{name}.png")
    (TEXTURES / f"fluid/{name}.png.mcmeta").write_text(json.dumps({"animation": {"frametime": frametime}}, indent=2) + "\n")


def still(t):
    y, x = np.mgrid[0:16, 0:16] / 16 * 2 * np.pi
    t *= 2 * np.pi
    return compound(16, np.sin(x + y + 1.1 * np.sin(y - x + t) + .5 * np.sin(2 * x + t)), np.sin(2 * x - y - t))


def flow(t):
    y, x = np.mgrid[0:32, 0:32] / 32 * 2 * np.pi
    y = y - t * 2 * np.pi  # slides down one pixel per frame
    return compound(32, np.sin(3 * x + 1.2 * np.sin(y) + .6 * np.sin(2 * y + x)), np.sin(3 * y + x))


if __name__ == "__main__":
    fluid("hardening_compound_still", 16, still, 3)
    fluid("hardening_compound_flow", 32, flow, 1)
    draw(BUCKET, "item/hardening_compound_bucket_fluid.png")
    draw(SCRAP, "item/mechanical_scrap.png")
    print("textures written to", TEXTURES)
