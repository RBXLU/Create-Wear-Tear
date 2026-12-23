package dev.createwear.client.assets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/**
 * Paints wear onto a part texture face by face, in the manner of Create's own art: few deliberate
 * marks in solid clusters, every colour mixed from the pixel underneath, no loose dots.
 * Marks are seeded per stage, so stage N shows everything stages 1..N-1 had and adds to it.
 */
public final class WearPainter {

    public enum Material {
        WOOD(Colors.rgb(226, 186, 128), Colors.rgb(42, 24, 13)),
        METAL(Colors.rgb(216, 224, 214), Colors.rgb(36, 40, 41)),
        STONE(Colors.rgb(230, 230, 222), Colors.rgb(46, 46, 54));

        final int light, dark;

        Material(int light, int dark) {
            this.light = light;
            this.dark = dark;
        }
    }

    /** A face of the model on its texture, in pixels. */
    public record Face(int x, int y, int w, int h) {
        boolean has(int px, int py) {
            return px >= x && py >= y && px < x + w && py < y + h;
        }

        boolean big() {
            return Math.min(w, h) >= 7;
        }
    }

    private static final int RUST = Colors.rgb(122, 72, 38);
    private static final int STEEL = Colors.rgb(58, 63, 73), STEEL_LIGHT = Colors.rgb(112, 118, 124);
    private static final int GOLD = Colors.rgb(250, 218, 126), BRASS = Colors.rgb(206, 158, 70), BRASS_DARK = Colors.rgb(138, 96, 44);

    private final Img base, out;
    private final Material material;
    private final Collection<Face> faces;
    private final List<int[]> cracks = new ArrayList<>();

    private WearPainter(Img base, Material material, Collection<Face> faces) {
        this.base = base;
        this.out = base.copy();
        this.material = material;
        this.faces = faces;
    }

    /** Paints one variant. Stage 0 leaves the texture untouched apart from the coating. */
    public static Img paint(Img src, Material material, Collection<Face> faces, int stage, boolean reinforced, long seed) {
        Img base = material == Material.STONE && stage > 1 ? polish(src, stage) : src;
        WearPainter painter = new WearPainter(base, material, faces);
        int index = 0;
        for (Face face : faces) {
            long faceSeed = seed + 7_907L * index++;
            if (material == Material.WOOD && stage > 1)
                painter.grease(face, stage);
            for (int s = 1; s <= stage; s++)
                painter.rub(face, s, random(faceSeed, s));
            for (int s = 1; s <= stage; s++)
                painter.marks(face, s, random(faceSeed, 10 + s));
            if (reinforced)
                painter.coat(face, random(faceSeed, 20));
        }
        if (reinforced)
            painter.fillCracks();
        return painter.out;
    }

    /** Close seeds give nearly the same first numbers, so the streams are spread apart. */
    private static Random random(long seed, int stream) {
        return new Random(seed + 104_729L * stream);
    }

    // ------------------------------------------------------------------ brushes

    /** Bores are painted near-black and stay as they are. */
    private boolean solid(int x, int y) {
        return base.inside(x, y) && Colors.a(base.get(x, y)) > 127 && Colors.lum(base.get(x, y)) > .1f;
    }

    private void tint(int x, int y, int colour, float t) {
        if (solid(x, y))
            out.set(x, y, Colors.mix(base.get(x, y), colour, t));
    }

    /** Lightens (t > 0) or darkens (t < 0) a pixel of the original texture. */
    private void shade(int x, int y, float t) {
        tint(x, y, t > 0 ? material.light : material.dark, Math.abs(t));
    }

    /** A pixel belongs to the smallest face around it: gear cases reuse the middle of a larger face. */
    private boolean owns(Face face, int x, int y) {
        return face.has(x, y) && solid(x, y)
            && faces.stream().noneMatch(f -> f.w * f.h < face.w * face.h && f.has(x, y));
    }

    /** A point counted from an edge of the face: 0 top, 1 left, 2 bottom, 3 right. */
    private static int[] from(Face f, int edge, int along, int depth) {
        return switch (edge) {
            case 0 -> new int[] { f.x + along, f.y + depth };
            case 1 -> new int[] { f.x + depth, f.y + along };
            case 2 -> new int[] { f.x + along, f.y + f.h - 1 - depth };
            default -> new int[] { f.x + f.w - 1 - depth, f.y + along };
        };
    }

    // ------------------------------------------------------------------ wear

    /** Corners and edges rub bare first: solid runs that grow out of the corners, brightest where the light falls. */
    private void rub(Face f, int stage, Random random) {
        if (Math.min(f.w, f.h) < 3)
            return;
        for (int edge = 0; edge < 4; edge++) {
            int length = edge % 2 == 0 ? f.w : f.h, start = 1 + random.nextInt(stage), end = length - 1 - random.nextInt(stage);
            for (int i = 0; i < length; i++)
                if (i < start || i >= end) {
                    int[] p = from(f, edge, i, 0);
                    shade(p[0], p[1], edge < 2 ? .36f : .2f);
                }
        }
    }

    private void marks(Face f, int stage, Random random) {
        if (material == Material.METAL) {
            metal(f, stage, random);
            return;
        }
        if (!f.big())
            return;
        boolean plate = material == Material.STONE && f.w < 16;
        if (plate && stage == 2)
            groove(f, f.y + 5, .24f); // the same row on every plate: the groove runs around the wheel
        if (stage < 3)
            scratch(f, random);
        int count = stage < 2 ? 0 : f.w > (stage == 3 ? 12 : 20) ? 2 : plate && stage == 2 ? random.nextInt(2) : 1;
        for (int i = 0; i < count; i++) {
            int edge = plate ? 2 * random.nextInt(2) : random.nextInt(4);
            int across = edge % 2 == 0 ? f.w : f.h, depth = edge % 2 == 0 ? f.h : f.w;
            int reach = plate && stage == 2 ? 4 : Math.min(depth * (stage == 2 ? 5 : 9) / 10, stage * 5);
            crack(f, edge, across * (2 + random.nextInt(4)) / 8, reach, random);
        }
        if (stage == 3 && !plate)
            chip(f, random);
    }

    /** One clean stroke, two pixels along for one across, with a shadow in the groove. */
    private void scratch(Face f, Random random) {
        boolean steep = random.nextBoolean();
        int length = 4 + random.nextInt(2), lean = random.nextBoolean() ? 1 : -1;
        int x = f.x + 1 + random.nextInt(f.w - 5), y = f.y + 1 + random.nextInt(f.h - 5);
        for (int i = 0; i < length; i++) {
            int px = x + (steep ? lean * (i / 2) : i), py = y + (steep ? i : lean * (i / 2));
            if (owns(f, px, py) && owns(f, px + (steep ? 1 : 0), py + (steep ? 0 : 1))) {
                shade(px, py, i == length - 1 ? .22f : .42f);
                shade(px + (steep ? 1 : 0), py + (steep ? 0 : 1), -.2f);
            }
        }
    }

    private void crack(Face f, int edge, int along, int length, Random random) {
        int first = cracks.size(), right = edge % 2 == 0 ? 1 : 0;
        int[] start = from(f, edge, along, 0), next = from(f, edge, along, 1);
        CrackPath.walk(random, start[0], start[1], next[0] - start[0], next[1] - start[1], length, (px, py, deep) -> {
            if (!owns(f, px, py))
                return false;
            cracks.add(new int[] { px, py, deep ? 1 : 0 });
            return true;
        });
        List<int[]> crack = cracks.subList(first, cracks.size());
        // the far edge of the split catches the light
        for (int[] p : crack)
            if (p[2] == 1 && owns(f, p[0] + right, p[1] + 1 - right))
                shade(p[0] + right, p[1] + 1 - right, .34f);
        for (int[] p : crack)
            shade(p[0], p[1], p[2] == 1 ? -.78f : -.46f);
    }

    /** A knocked-off corner with a fresh, pale break behind it. */
    private void chip(Face f, Random random) {
        boolean right = random.nextBoolean(), low = random.nextBoolean();
        int x = right ? f.x + f.w - 1 : f.x, y = low ? f.y + f.h - 1 : f.y, ix = right ? -1 : 1, iy = low ? -1 : 1;
        shade(x, y, -.7f);
        shade(x + ix, y, -.5f);
        shade(x, y + iy, -.5f);
        shade(x + ix, y + iy, .4f);
    }

    /** Old oil: a dark ring around the axle, and a band behind the tips where the teeth mesh. */
    private void grease(Face f, int stage) {
        if (!f.big() && f.w <= 8)
            return;
        for (int y = f.y; y < f.y + f.h; y++)
            for (int x = f.x; x < f.x + f.w; x++) {
                float fromAxle = Math.max(Math.abs(x + .5f - f.x - f.w / 2f), Math.abs(y + .5f - f.y - f.h / 2f)) - 2;
                int fromTip = Math.min(x - f.x, f.x + f.w - 1 - x) - 3;
                float d = f.big() ? fromAxle : fromTip;
                if (d >= 0 && d < stage - 1 || f.big() && d >= 0 && d < stage && (x / 2 + y / 2) % 3 == 0)
                    shade(x, y, -.3f);
            }
    }

    /** Shafts wear in rings where they sit in a bearing, then rust, then crack right around. */
    private void metal(Face f, int stage, Random random) {
        if (stage > 1)
            rust(f, f.h / 2 + stage, random);
        if (f.h == f.w)
            return;
        int y = f.y + (stage * 5 + random.nextInt(3)) % (f.h - 3);
        if (stage < 3) {
            groove(f, y, .4f);
            return;
        }
        int bend = random.nextInt(4);
        for (int i = 0; i < f.w; i++) {
            int py = y + ((i + bend) / 2 % 2); // ends meet, so the crack closes around the shaft
            shade(f.x + i, py, -.85f);
            shade(f.x + i, py + 1, .4f);
            cracks.add(new int[] { f.x + i, py, 1 });
        }
        shade(f.x + bend, y - 1, -.5f);
    }

    /** A ring worn into the surface: polished rim, shadow below. */
    private void groove(Face f, int y, float depth) {
        for (int x = f.x; x < f.x + f.w; x++) {
            shade(x, y, depth);
            shade(x, y + 1, -depth);
        }
    }

    /** A stain grown pixel by pixel from one spot; it wraps around the shaft. */
    private void rust(Face f, int size, Random random) {
        int x = random.nextInt(f.w), y = random.nextInt(f.h);
        for (int i = 0; i < size; i++) {
            tint(f.x + Math.floorMod(x, f.w), f.y + Math.floorMod(y, f.h), RUST, i < size / 2 ? .7f : .42f);
            if (random.nextBoolean())
                x += random.nextBoolean() ? 1 : -1;
            else
                y++;
        }
    }

    /** Grinding evens the stone out: pixels move towards neighbours of a similar colour, which flattens the relief but keeps its outlines. */
    private static Img polish(Img src, int passes) {
        Img from = src;
        for (int pass = 1; pass < passes; pass++) {
            Img to = from.copy();
            for (int y = 0; y < src.h; y++)
                for (int x = 0; x < src.w; x++) {
                    int c = from.get(x, y), r = 0, g = 0, b = 0, n = 0;
                    if (Colors.r(c) - Colors.b(c) > 30)
                        continue; // wooden braces are not ground
                    for (int i = 0; i < 9; i++) {
                        int nx = x + i % 3 - 1, ny = y + i / 3 - 1;
                        if (!src.inside(nx, ny) || Colors.distance(c, from.get(nx, ny)) > 12_000)
                            continue;
                        int o = from.get(nx, ny);
                        r += Colors.r(o);
                        g += Colors.g(o);
                        b += Colors.b(o);
                        n++;
                    }
                    to.set(x, y, Colors.argb(Colors.a(c), r / n, g / n, b / n));
                }
            from = to;
        }
        return from;
    }

    // ------------------------------------------------------------------ hardening compound

    /** Dried compound: a band around a shaft, or a spill over an edge of the face. It is fringed with gold. */
    private void coat(Face f, Random random) {
        boolean band = material == Material.METAL && f.h > f.w;
        if (!band && !f.big() || f.w < f.h && !band && random.nextBoolean())
            return;
        int edge = f.w == f.h ? random.nextInt(4) : 0, width = band ? f.w : 4 + random.nextInt(f.w / 3);
        int start = random.nextInt(f.w - width + 1), top = band ? 1 + random.nextInt(Math.max(1, f.h - 7)) : 0, drip = random.nextInt(width);
        for (int i = 0; i < width; i++) {
            int length = i == drip ? 4 : band || i > 0 && i < width - 1 ? 2 : 1;
            for (int j = 0; j < length; j++) {
                int[] p = from(f, edge, start + i, top + j);
                tint(p[0], p[1], j == length - 1 ? i == drip ? GOLD : BRASS : j == 0 ? STEEL_LIGHT : STEEL, .9f);
            }
        }
    }

    /** The compound sets inside cracks as thin golden seams. */
    private void fillCracks() {
        for (int i = 0; i < cracks.size(); i++) {
            int[] p = cracks.get(i);
            tint(p[0], p[1], p[2] == 0 ? BRASS_DARK : i % 4 == 1 ? GOLD : BRASS, .9f);
        }
    }
}
