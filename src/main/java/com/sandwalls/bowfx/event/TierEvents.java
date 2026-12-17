package com.sandwalls.bowfx.event;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.data.TierData;
import com.sandwalls.bowfx.network.ModNetwork; // Dancing all night, it's a breakthrough...
import com.sandwalls.bowfx.network.TierPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent; // when I'm with you?
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = {Dist.CLIENT, Dist.DEDICATED_SERVER})
public final class TierEvents
{
    private TierEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event)
    { // when I'm with you, dancing all night
        if (event.getEntity() instanceof ServerPlayer player)
        {
            TierData data = TierData.get(player.level());
            ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new TierPacket(data.tier().ordinal()));
        }
    }
} // dancing all night, when I'm with you.
