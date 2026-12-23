package dev.createwear.client.assets;

import java.util.Random;

/** The course of a crack: one unbroken line that drifts sideways, forks once and thins out. */
final class CrackPath {
    interface Pen {
        /** Draws a pixel; false stops the line. */
        boolean at(int x, int y, boolean deep);
    }

    static void walk(Random random, int x, int y, int dx, int dy, int length, Pen pen) {
        walk(random, x, y, dx, dy, length, random.nextBoolean() ? 1 : -1, length > 5, pen);
    }

    private static void walk(Random random, int x, int y, int dx, int dy, int length, int side, boolean forks, Pen pen) {
        int fork = forks ? length / 3 + random.nextInt(length / 3) : -1;
        boolean stepped = false; // never two side steps in a row: a pure diagonal falls apart into dots
        for (int i = 0; i < length; i++) {
            if (!pen.at(x, y, forks ? i < length * 2 / 3 : length < 5 && i == 0))
                return;
            if (i == fork)
                walk(random, x + dx - side * Math.abs(dy), y + dy - side * Math.abs(dx), dx, dy, length / 3 + 1, -side, false, pen);
            x += dx;
            y += dy;
            stepped = !stepped && random.nextFloat() < .7f;
            if (stepped) {
                x += side * Math.abs(dy);
                y += side * Math.abs(dx);
            }
            if (forks && random.nextFloat() < .2f)
                side = -side;
        }
    }

    private CrackPath() {}
}
