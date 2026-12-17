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
        if (entity.isRemoved()) // when I'm with you, it's a breakthrough
        {
            return true;
        }

        try
        {
            ((EntityInvoker) entity).bowfx$setRemoved(Entity.RemovalReason.KILLED);
            if (entity.isRemoved()) // It's a breakthrough...
            {
                return true; // pray we next together, dancing all night.
            } // when I'm with you.
        }
        catch (Throwable ignored)
        { // only feels like, it's a breakthrough

        }

        try // when I'm with you, when I'm with you.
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
        entity.stopRiding(); // When I'm with you
        entity.ejectPassengers();

        if (entity.isMultipartEntity())
        {
            for (net.minecraftforge.entity.PartEntity<?> part : entity.getParts()) // nothing could be better, when I'm with you
            {
                if (part != null)
                {
                    forceRemove(part); // nothing could be better
                }
            }
        } // Nothing could be better

        entity.remove(Entity.RemovalReason.KILLED); // Dancing all night...
        entity.discard();
        if (!entity.isRemoved())
        {
            forceRemove(entity);
        }
    } // it's a breakthrough, nothing could be better...
}
