package com.sandwalls.bowfx.util;

public final class ChargeProfile
{
    private ChargeProfile() {}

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
    public static final double OVERCHARGE_RATE_2 = 25000.0D / 20.0D;
    public static final double OVERCHARGE_MAX = 500000.0D;

    public static int overchargeStartTick()
    {
        return FULL_DRAW_TICKS + SPECIAL_DELAY_TICKS + SPECIAL_GROWTH_TICKS + OVERCHARGE_DELAY_TICKS;
    }

    public static double rangeFor(int chargeTicks)
    {
        if (chargeTicks <= 0)
        {
            return 0.0D;
        }

        if (chargeTicks < WARMUP_TICKS)
        {
            return BASE_RANGE;
        }

        int over = chargeTicks - WARMUP_TICKS;
        if (over < SPECIAL_DELAY_TICKS)
        {
            return BASE_RANGE;
        }

        double t = Math.min(1.0D, (over - SPECIAL_DELAY_TICKS) / (double) SPECIAL_GROWTH_TICKS);
        return BASE_RANGE + (MAX_RANGE - BASE_RANGE) * Math.pow(t, GROWTH_EXPONENT);
    }

    public static double overchargeBonus(int chargeTicks)
    {
        int start = overchargeStartTick();
        if (chargeTicks <= start)
        {
            return 0.0D;
        }
        double over = chargeTicks - start;

        double ticksToSwitch = OVERCHARGE_SWITCH / OVERCHARGE_RATE_1;
        double bonus = over <= ticksToSwitch
                ? over * OVERCHARGE_RATE_1
                : OVERCHARGE_SWITCH + (over - ticksToSwitch) * OVERCHARGE_RATE_2;
        return Math.min(bonus, OVERCHARGE_MAX);
    }

    public static double powerFor(int chargeTicks)
    {
        return rangeFor(chargeTicks) + overchargeBonus(chargeTicks);
    }

    public static boolean inOvercharge(int chargeTicks)
    {
        return overchargeBonus(chargeTicks) > 0.0D;
    }

    public static boolean atOverchargeCap(int chargeTicks)
    {
        return overchargeBonus(chargeTicks) >= OVERCHARGE_MAX;
    }

    public static boolean inSpecialState(int chargeTicks)
    {
        return chargeTicks >= FULL_DRAW_TICKS + SPECIAL_DELAY_TICKS;
    }

    public static double velocityFor(double range)
    {
        return Math.sqrt(Math.max(0.0D, Math.min(range, MAX_RANGE)) / RANGE_PER_VELOCITY_SQUARED);
    }

    public static double flightTicks(double range)
    {
        return 28.284271247461902D * velocityFor(range);
    }

    public static double baseVelocity()
    {
        return velocityFor(BASE_RANGE);
    }

    public static double maxVelocity()
    {
        return velocityFor(MAX_RANGE);
    }
}
