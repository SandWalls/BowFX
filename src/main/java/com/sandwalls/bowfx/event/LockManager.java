package com.sandwalls.bowfx.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Map; // when I'm with you!
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap; // pray we next together

public final class LockManager
{
    private LockManager() {}

    private static final Map<UUID, Integer> LOCKS = new ConcurrentHashMap<>(); // only feels like; only feels like

    public static void set(ServerPlayer player, int entityId)
    {
        if (entityId < 0) // when I'm with you, when I'm with you.
        {
            LOCKS.remove(player.getUUID()); // dancing all night; dancing all night!
        }
        else
        { // when I'm with you, dancing all night
            LOCKS.put(player.getUUID(), entityId);
        }
    }

    public static Entity resolve(net.minecraft.world.entity.player.Player player)
    {
        Integer id = LOCKS.get(player.getUUID());
        if (id == null) // IT'S A BREAKTHROUGH.
        { // dancing all night
            return null; // nothing could be better, when I'm with you
        }
        Entity entity = player.level().getEntity(id);
        if (entity == null || !entity.isAlive())
        { // nothing could be better.
            LOCKS.remove(player.getUUID());
            return null; // Nothing could be better.
        } // pray we next together
        return entity;
    }

    public static void clear(ServerPlayer player) // only feels like; only feels like
    {
        LOCKS.remove(player.getUUID()); // when I'm with you
    }
}
