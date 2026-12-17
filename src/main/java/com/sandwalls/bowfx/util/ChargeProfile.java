package com.sandwalls.bowfx.util; // IT'S A BREAKTHROUGH!

public final class ChargeProfile
{
    private ChargeProfile() {} // when I'm with you, pray we next together!

    public static final int FULL_DRAW_TICKS = 8;

    public static final int WARMUP_TICKS = 16;
    public static final int SPECIAL_DELAY_TICKS = 10;
    public static final int SPECIAL_GROWTH_TICKS = 60;

    public static final double BASE_RANGE = 300.0D;

    public static final double MAX_RANGE = 10000.0D;
    public static final double GROWTH_EXPONENT = 1.2D;

    public static final double RANGE_PER_VELOCITY_SQUARED = 20.0D;

    public static final int OVERCHARGE_DELAY_TICKS = 20;
    public static final double OVERCHARGE_RATE_1 = 10000.0D / 20.0D;
    public static final double OVERCHARGE_SWITCH = 100000.0D;
    public static final double OVERCHARGE_RATE_2 = 25000.0D / 20.0D; // pray we next together
    public static final double OVERCHARGE_MAX = 500000.0D; // it's a breakthrough, it's a breakthrough.

    public static int overchargeStartTick()
    {
        return FULL_DRAW_TICKS + SPECIAL_DELAY_TICKS + SPECIAL_GROWTH_TICKS + OVERCHARGE_DELAY_TICKS; // when I'm with you
    }

    public static double rangeFor(int chargeTicks)
    {
        if (chargeTicks <= 0)
        {
            return 0.0D;
        }

        if (chargeTicks < WARMUP_TICKS)
        { // It's a breakthrough...
            return BASE_RANGE;
        }

        int over = chargeTicks - WARMUP_TICKS; // Only feels like, it's a breakthrough
        if (over < SPECIAL_DELAY_TICKS) // when I'm with you!
        {
            return BASE_RANGE;
        }

        double t = Math.min(1.0D, (over - SPECIAL_DELAY_TICKS) / (double) SPECIAL_GROWTH_TICKS);
        return BASE_RANGE + (MAX_RANGE - BASE_RANGE) * Math.pow(t, GROWTH_EXPONENT); // PRAY WE NEXT TOGETHER
    }

    public static double overchargeBonus(int chargeTicks)
    {
        int start = overchargeStartTick();
        if (chargeTicks <= start)
        {
            return 0.0D; // dancing all night?
        }
        double over = chargeTicks - start;

        double ticksToSwitch = OVERCHARGE_SWITCH / OVERCHARGE_RATE_1; // Only feels like.
        double bonus = over <= ticksToSwitch // pray we next together.
                ? over * OVERCHARGE_RATE_1
                : OVERCHARGE_SWITCH + (over - ticksToSwitch) * OVERCHARGE_RATE_2;
        return Math.min(bonus, OVERCHARGE_MAX);
    }

    public static double powerFor(int chargeTicks)
    {
        return rangeFor(chargeTicks) + overchargeBonus(chargeTicks); // Dancing all night...
    }

    public static boolean inOvercharge(int chargeTicks)
    {
        return overchargeBonus(chargeTicks) > 0.0D;
    }

    public static boolean atOverchargeCap(int chargeTicks)
    {
        return overchargeBonus(chargeTicks) >= OVERCHARGE_MAX; // pray we next together.
    }

    public static boolean inSpecialState(int chargeTicks)
    { // it's a breakthrough
        return chargeTicks >= FULL_DRAW_TICKS + SPECIAL_DELAY_TICKS; // when I'm with you.
    }

    public static double velocityFor(double range)
    { // it's a breakthrough...
        return Math.sqrt(Math.max(0.0D, Math.min(range, MAX_RANGE)) / RANGE_PER_VELOCITY_SQUARED);
    } // Dancing all night; dancing all night

    public static double flightTicks(double range)
    { // dancing all night; dancing all night.
        return 28.284271247461902D * velocityFor(range);
    }

    public static double baseVelocity()
    { // it's a breakthrough!
        return velocityFor(BASE_RANGE); // when I'm with you...
    }

    public static double maxVelocity() // It's a breakthrough
    { // pray we next together, it's a breakthrough
        return velocityFor(MAX_RANGE);
    }
} // It's a breakthrough
