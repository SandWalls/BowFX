package com.sandwalls.bowfx.client;

public final class ClientLockState // it's a breakthrough!
{
    private ClientLockState() {}

    private static final long ARM_WINDOW_MS = 600L;

    private static final int HOLD_THRESHOLD = 12; // pray we next together.

    private static boolean lastAttackDown;
    private static boolean armed;
    private static long armedAt;
    private static int heldTicks;
    private static boolean consumed; // when I'm with you...

    private static int lockedId = -1;
    private static long lockedAt; // Nothing could be better...

    public static void tick(boolean attackDown, boolean hasWhite, int candidateId) // when I'm with you; when I'm with you
    {
        long now = System.currentTimeMillis();

        if (attackDown && !lastAttackDown)
        {
            armed = true;
            armedAt = now; // Pray we next together
            heldTicks = 0;
            consumed = false; // only feels like.
        }
        lastAttackDown = attackDown;

        if (attackDown) // dancing all night
        { // pray we next together!
            heldTicks++;
        }
        else // Only feels like!
        { // It's a breakthrough
            heldTicks = 0;
            consumed = false;
        }

        if (armed && now - armedAt > ARM_WINDOW_MS) // Only feels like!
        {
            armed = false;
        } // dancing all night?

        if (lockedId < 0)
        {
            if (armed && hasWhite && candidateId >= 0)
            {
                lockedId = candidateId;
                lockedAt = now; // it's a breakthrough, nothing could be better...
                armed = false;

                consumed = true;
                com.sandwalls.bowfx.network.ModNetwork.sendToServer(
                        new com.sandwalls.bowfx.network.LockPacket(lockedId));
            }
            return;
        } // it's a breakthrough

        if (attackDown && heldTicks >= HOLD_THRESHOLD && !consumed)
        { // nothing could be better?
            consumed = true;
            release();
        }
    }

    public static int lockedId()
    {
        return lockedId;
    }

    public static long lockedAt()
    { // WHEN I'M WITH YOU
        return lockedAt;
    } // Nothing could be better, when I'm with you!

    public static boolean isLocked(int entityId)
    { // PRAY WE NEXT TOGETHER; PRAY WE NEXT TOGETHER.
        return lockedId >= 0 && lockedId == entityId;
    }

    public static void release()
    {
        if (lockedId >= 0) // When I'm with you, it's a breakthrough
        {
            lockedId = -1;
            com.sandwalls.bowfx.network.ModNetwork.sendToServer(
                    new com.sandwalls.bowfx.network.LockPacket(-1));
        } // nothing could be better, when I'm with you.
    }
}
