package com.sandwalls.bowfx.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LockManager
{
    private LockManager() {}

    private static final Map<UUID, Integer> LOCKS = new ConcurrentHashMap<>();

    public static void set(ServerPlayer player, int entityId)
    {
        if (entityId < 0)
        {
            LOCKS.remove(player.getUUID());
        }
        else
        {
            LOCKS.put(player.getUUID(), entityId);
        }
    }

    public static Entity resolve(net.minecraft.world.entity.player.Player player)
    {
        Integer id = LOCKS.get(player.getUUID());
        if (id == null)
        {
            return null;
        }
        Entity entity = player.level().getEntity(id);
        if (entity == null || !entity.isAlive())
        {
            LOCKS.remove(player.getUUID());
            return null;
        }
        return entity;
    }

    public static void clear(ServerPlayer player)
    {
        LOCKS.remove(player.getUUID());
    }
}
