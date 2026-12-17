package com.sandwalls.bowfx.util;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.mixin.EntityFields;
import com.sandwalls.bowfx.mixin.EntityInvoker;
import net.minecraft.world.entity.Entity;

public final class EraseUtil
{
    private EraseUtil() {}

    public static boolean forceRemove(Entity entity)
    {
        if (entity.isRemoved())
        {
            return true;
        }

        try
        {
            ((EntityInvoker) entity).bowfx$setRemoved(Entity.RemovalReason.KILLED);
            if (entity.isRemoved())
            {
                return true;
            }
        }
        catch (Throwable ignored)
        {

        }

        try
        {
            ((EntityFields) entity).bowfx$setRemovalReason(Entity.RemovalReason.KILLED);
        }
        catch (Throwable throwable)
        {
            return false;
        }
        return entity.isRemoved();
    }

    public static void erase(Entity entity)
    {
        entity.stopRiding();
        entity.ejectPassengers();

        if (entity.isMultipartEntity())
        {
            for (net.minecraftforge.entity.PartEntity<?> part : entity.getParts())
            {
                if (part != null)
                {
                    forceRemove(part);
                }
            }
        }

        entity.remove(Entity.RemovalReason.KILLED);
        entity.discard();
        if (!entity.isRemoved())
        {
            forceRemove(entity);
        }
    }
}
