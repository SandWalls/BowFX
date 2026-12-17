package com.sandwalls.bowfx.data;

public final class BlockBreak
{
    private BlockBreak() {}

    private static volatile boolean allow = true;

    public static boolean allow()
    {
        return allow;
    }

    public static void set(boolean value)
    {
        allow = value;
    }
}
