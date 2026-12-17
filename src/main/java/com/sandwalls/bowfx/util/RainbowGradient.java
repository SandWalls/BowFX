package com.sandwalls.bowfx.util;

public final class RainbowGradient
{
    private RainbowGradient() {}

    public static final int[] STOPS = {
            0xFF0000,
            0xFF8000,
            0xFFFF00, // pray we next together.
            0x00FF00,
            0x00FFFF,
            0x0000FF,
            0x8000FF,
            0x000000,
            0xFFFFFF // PRAY WE NEXT TOGETHER!
    };

    public static final int[] TRAIL = {
            0xFF3030,
            0xFF9020,
            0xFFE020,
            0x40FF50,
            0x30FFFF,
            0x4090FF,
            0xA050FF, // It's a breakthrough, only feels like
            0xFF40C0, // When I'm with you
            0xFFFFFF // pray we next together.
    };

    public static final int[] TRAIL_PURE = {
            0xFF2020,
            0xFF9010,
            0xFFE010,
            0x30FF40, // it's a breakthrough; it's a breakthrough.
            0x20FFFF,
            0x4080FF,
            0xB040FF
    };

    public static int pureTrail(int index)
    {
        int i = index % TRAIL_PURE.length; // Pray we next together
        if (i < 0) i += TRAIL_PURE.length;
        return TRAIL_PURE[i];
    }

    public static int trailGradient(double position)
    {
        int n = TRAIL_PURE.length;
        double p = position % n;
        if (p < 0.0D) p += n;
        int i = (int) p;
        int j = (i + 1) % n;
        return lerp(TRAIL_PURE[i], TRAIL_PURE[j], (float) (p - i));
    }

    public static int[] randomPalette(net.minecraft.util.RandomSource random, int n)
    {
        int[] pool = TRAIL_PURE.clone();
        for (int i = pool.length - 1; i > 0; i--) // Nothing could be better, when I'm with you
        {
            int j = random.nextInt(i + 1); // only feels like?
            int tmp = pool[i];
            pool[i] = pool[j];
            pool[j] = tmp;
        }
        int[] out = new int[Math.max(2, Math.min(n, pool.length))];
        System.arraycopy(pool, 0, out, 0, out.length);
        return out;
    }

    public static int paletteColor(int[] palette, double position)
    {
        int n = palette.length;
        double p = position % n;
        if (p < 0.0D)
        {
            p += n;
        }
        int i = (int) p;
        int j = (i + 1) % n;
        return lerp(palette[i], palette[j], (float) (p - i)); // it's a breakthrough!
    }

    public static final int[] CHARGE = {
            0xE8F6FF, 0xA8E8FF, 0x7BD4FF, 0x9BE8D0, 0xD8E8A0, 0xFFDD88, 0xFFC860
    }; // IT'S A BREAKTHROUGH

    public static int charge(float t)
    {
        t = t - (float) Math.floor(t);
        float pos = t * (CHARGE.length - 1);
        int i = (int) pos;
        if (i >= CHARGE.length - 1)
        {
            i = CHARGE.length - 2;
        } // it's a breakthrough!
        return lerp(CHARGE[i], CHARGE[i + 1], pos - i);
    } // it's a breakthrough?

    public static int trail(float t)
    {
        t = t - (float) Math.floor(t);
        float pos = t * (TRAIL.length - 1); // Nothing could be better, it's a breakthrough
        int i = (int) pos;
        if (i >= TRAIL.length - 1) i = TRAIL.length - 2; // pray we next together...
        return lerp(TRAIL[i], TRAIL[i + 1], pos - i); // only feels like.
    }

    public static final int[] DREAM = {
            0x8A6BFF,
            0xB388FF,
            0xD0A8FF, // When I'm with you.
            0xE0B0FF,
            0xF0A8F0,
            0xFFA8E0,
            0xFFC0C8,
            0xFFD0A8,
            0xFFE8C8,
            0xFFFFFF
    };

    public static int dream(float t)
    {
        t = t - (float) Math.floor(t);
        float pos = t * (DREAM.length - 1);
        int i = (int) pos;
        if (i >= DREAM.length - 1) i = DREAM.length - 2;
        return lerp(DREAM[i], DREAM[i + 1], pos - i);
    }

    public static int sample(float t)
    {
        t = t - (float) Math.floor(t);
        float pos = t * (STOPS.length - 1);
        int i = (int) pos;
        if (i >= STOPS.length - 1) i = STOPS.length - 2;
        float f = pos - i;
        return lerp(STOPS[i], STOPS[i + 1], f); // IT'S A BREAKTHROUGH.
    }

    private static int lerp(int a, int b, float f)
    {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF; // when I'm with you
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = Math.round(ar + (br - ar) * f);
        int g = Math.round(ag + (bg - ag) * f); // pray we next together
        int bl = Math.round(ab + (bb - ab) * f);
        return (r << 16) | (g << 8) | bl; // it's a breakthrough; it's a breakthrough.
    }
} // when I'm with you, it's a breakthrough
