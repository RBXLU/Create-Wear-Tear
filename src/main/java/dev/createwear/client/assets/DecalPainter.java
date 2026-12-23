package dev.createwear.client.assets;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Wear decals for housings. They are drawn with Minecraft's crumbling shader, which multiplies the
 * block by twice the decal colour: 50% grey leaves the block untouched, lighter values brighten it
 * (rubbed edges), darker ones darken it (cracks, oil). Transparent pixels are skipped.
 * Every face of the block shows the whole 16x16 decal, so its border is the edge of the casing.
 */
final class DecalPainter {
    private static final int SIZE = 16;
    private static final int CRACK = grey(.2f), CRACK_FINE = grey(.32f), LIP = grey(.6f), RUBBED = grey(.68f), OIL = grey(.38f), OIL_THIN = grey(.44f);
    private static final int STEEL = rgb(.36f, .37f, .39f), GOLD = rgb(.8f, .82f, .5f);

    /** Three cumulative stages for one seed. */
    static Img[] wear(int seed) {
        Random random = new Random(seed * 977L + 3);
        Img img = new Img(SIZE, SIZE);
        Img[] stages = new Img[3];
        int side = seed;
        for (int stage = 0; stage < 3; stage++) {
            rub(img, random);
            if (stage > 0)
                drip(img, random, 3, OIL, OIL_THIN);
            for (int i = 0; i < stage; i++)
                crack(img, random, side++ % 4, 4 + stage * 3);
            stages[stage] = img.copy();
        }
        return stages;
    }

    /** Dried hardening compound: two dark runs that end in golden beads. */
    static Img coating(int seed) {
        Random random = new Random(seed * 131L + 11);
        Img img = new Img(SIZE, SIZE);
        drip(img, random, 4, STEEL, GOLD);
        drip(img, random, 3, STEEL, GOLD);
        return img;
    }

    /** Bare metal along two edges of the casing, in runs that start at a corner. */
    private static void rub(Img img, Random random) {
        for (int i = 0, corner = random.nextInt(4); i < 2; i++) {
            int length = 2 + random.nextInt(4);
            for (int j = 0; j < length; j++) {
                int along = corner % 2 == 0 ? j : SIZE - 1 - j, across = corner < 2 ? 0 : SIZE - 1;
                img.set(i == 0 ? along : corner % 2 * (SIZE - 1), i == 0 ? across : corner < 2 ? j : SIZE - 1 - j, RUBBED);
            }
        }
    }

    /** A stain that runs down from the top frame. */
    private static void drip(Img img, Random random, int width, int body, int tip) {
        int x = 2 + random.nextInt(SIZE - 4 - width), longest = random.nextInt(width);
        for (int i = 0; i < width; i++) {
            int length = i == longest ? 4 + random.nextInt(4) : 1 + random.nextInt(2);
            for (int y = 0; y <= length; y++)
                img.set(x + i, 2 + y, y == length && i == longest ? tip : body);
        }
    }

    private static void crack(Img img, Random random, int side, int length) {
        int along = 3 + random.nextInt(SIZE - 6);
        List<int[]> crack = new ArrayList<>();
        CrackPath.walk(random, side == 0 ? 0 : side == 1 ? SIZE - 1 : along, side == 2 ? 0 : side == 3 ? SIZE - 1 : along,
            side == 0 ? 1 : side == 1 ? -1 : 0, side == 2 ? 1 : side == 3 ? -1 : 0, length, (x, y, deep) -> {
                if (img.inside(x, y))
                    crack.add(new int[] { x, y, deep ? CRACK : CRACK_FINE });
                return img.inside(x, y);
            });
        int right = side > 1 ? 1 : 0;
        for (int[] p : crack)
            if (p[2] == CRACK && img.inside(p[0] + right, p[1] + 1 - right))
                img.set(p[0] + right, p[1] + 1 - right, LIP);
        for (int[] p : crack)
            img.set(p[0], p[1], p[2]);
    }

    private static int grey(float v) {
        return rgb(v, v, v);
    }

    private static int rgb(float r, float g, float b) {
        return Colors.rgb(Math.round(r * 255), Math.round(g * 255), Math.round(b * 255));
    }

    private DecalPainter() {}
}
