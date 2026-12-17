package com.sandwalls.bowfx.event;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModDamageTypes;
import com.sandwalls.bowfx.util.EraseUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = BowFx.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EraseHandler
{
    private EraseHandler() {}

    private static final Set<UUID> ERASED = ConcurrentHashMap.newKeySet();

    public static void endEntities(ServerPlayer caster, List<Integer> ids)
    {
        ServerLevel level = caster.serverLevel();
        for (int id : ids)
        {
            Entity target = level.getEntity(id);
            if (target == null || target == caster)
            {
                continue;
            }
            erase(target);
        }
    }

    public static void erase(Entity target)
    {
        ERASED.add(target.getUUID());

        DamageSource source = ModDamageTypes.source(target.level(), null, null);

        if (target instanceof ServerPlayer player)
        {
            endPlayer(player, source);
            return;
        }

        if (target instanceof LivingEntity living)
        {
            living.setHealth(0.0F);
            living.die(source);
        }

        EraseUtil.erase(target);
    }

    private static void endPlayer(ServerPlayer player, DamageSource source)
    {
        player.setHealth(0.0F);
        player.die(source);
        if (!player.isRemoved())
        {
            player.remove(Entity.RemovalReason.KILLED);
        }
        EraseUtil.forceRemove(player);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event)
    {
        Entity entity = event.getEntity();
        if (entity instanceof ServerPlayer)
        {
            return;
        }
        if (ERASED.contains(entity.getUUID()))
        {

            event.setCanceled(true);
            entity.discard();
        }
    }

    public static boolean isErased(Entity entity)
    {
        return ERASED.contains(entity.getUUID());
    }
}
