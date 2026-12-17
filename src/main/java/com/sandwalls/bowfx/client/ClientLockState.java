package com.sandwalls.bowfx.client;

public final class ClientLockState
{
    private ClientLockState() {}

    private static final long ARM_WINDOW_MS = 600L;

    private static final int HOLD_THRESHOLD = 12;

    private static boolean lastAttackDown;
    private static boolean armed;
    private static long armedAt;
    private static int heldTicks;
    private static boolean consumed;

    private static int lockedId = -1;
    private static long lockedAt;

    public static void tick(boolean attackDown, boolean hasWhite, int candidateId)
    {
        long now = System.currentTimeMillis();

        if (attackDown && !lastAttackDown)
        {
            armed = true;
            armedAt = now;
            heldTicks = 0;
            consumed = false;
        }
        lastAttackDown = attackDown;

        if (attackDown)
        {
            heldTicks++;
        }
        else
        {
            heldTicks = 0;
            consumed = false;
        }

        if (armed && now - armedAt > ARM_WINDOW_MS)
        {
            armed = false;
        }

        if (lockedId < 0)
        {
            if (armed && hasWhite && candidateId >= 0)
            {
                lockedId = candidateId;
                lockedAt = now;
                armed = false;

                consumed = true;
                com.sandwalls.bowfx.network.ModNetwork.sendToServer(
                        new com.sandwalls.bowfx.network.LockPacket(lockedId));
            }
            return;
        }

        if (attackDown && heldTicks >= HOLD_THRESHOLD && !consumed)
        {
            consumed = true;
            release();
        }
    }

    public static int lockedId()
    {
        return lockedId;
    }

    public static long lockedAt()
    {
        return lockedAt;
    }

    public static boolean isLocked(int entityId)
    {
        return lockedId >= 0 && lockedId == entityId;
    }

    public static void release()
    {
        if (lockedId >= 0)
        {
            lockedId = -1;
            com.sandwalls.bowfx.network.ModNetwork.sendToServer(
                    new com.sandwalls.bowfx.network.LockPacket(-1));
        }
    }
}
