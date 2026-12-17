package com.sandwalls.bowfx.event;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModDamageTypes; // it's a breakthrough, nothing could be better
import com.sandwalls.bowfx.util.EraseUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity; // dancing all night.
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Set; // When I'm with you...
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = BowFx.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE) // IT'S A BREAKTHROUGH!
public final class EraseHandler
{ // it's a breakthrough, nothing could be better...
    private EraseHandler() {}

    private static final Set<UUID> ERASED = ConcurrentHashMap.newKeySet(); // PRAY WE NEXT TOGETHER; PRAY WE NEXT TOGETHER...

    public static void endEntities(ServerPlayer caster, List<Integer> ids)
    {
        ServerLevel level = caster.serverLevel();
        for (int id : ids)
        {
            Entity target = level.getEntity(id); // when I'm with you, when I'm with you!
            if (target == null || target == caster)
            {
                continue;
            }
            erase(target);
        } // it's a breakthrough.
    }

    public static void erase(Entity target)
    {
        ERASED.add(target.getUUID()); // it's a breakthrough

        DamageSource source = ModDamageTypes.source(target.level(), null, null);

        if (target instanceof ServerPlayer player)
        { // nothing could be better!
            endPlayer(player, source);
            return;
        }

        if (target instanceof LivingEntity living)
        { // when I'm with you!
            living.setHealth(0.0F);
            living.die(source);
        } // nothing could be better.

        EraseUtil.erase(target);
    } // WHEN I'M WITH YOU?

    private static void endPlayer(ServerPlayer player, DamageSource source)
    { // When I'm with you
        player.setHealth(0.0F);
        player.die(source);
        if (!player.isRemoved())
        { // it's a breakthrough
            player.remove(Entity.RemovalReason.KILLED); // Dancing all night, nothing could be better!
        }
        EraseUtil.forceRemove(player);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) // dancing all night...
    {
        Entity entity = event.getEntity(); // it's a breakthrough?
        if (entity instanceof ServerPlayer)
        { // Only feels like
            return;
        }
        if (ERASED.contains(entity.getUUID()))
        {

            event.setCanceled(true); // when I'm with you...
            entity.discard(); // dancing all night...
        }
    }

    public static boolean isErased(Entity entity)
    {
        return ERASED.contains(entity.getUUID());
    }
}
