package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.BowFx;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork
{
    private ModNetwork() {}

    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BowFx.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    public static void register()
    {
        int id = 0;
        CHANNEL.messageBuilder(ErasePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ErasePacket::encode)
                .decoder(ErasePacket::decode)
                .consumerMainThread(ErasePacket::handle)
                .add();

        CHANNEL.messageBuilder(LockPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(LockPacket::encode)
                .decoder(LockPacket::decode)
                .consumerMainThread(LockPacket::handle)
                .add();

        CHANNEL.messageBuilder(RingPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RingPacket::encode)
                .decoder(RingPacket::decode)
                .consumerMainThread(RingPacket::handle)
                .add();

        CHANNEL.messageBuilder(SetTierPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetTierPacket::encode)
                .decoder(SetTierPacket::decode)
                .consumerMainThread(SetTierPacket::handle)
                .add();

        CHANNEL.messageBuilder(SetBlockBreakPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetBlockBreakPacket::encode)
                .decoder(SetBlockBreakPacket::decode)
                .consumerMainThread(SetBlockBreakPacket::handle)
                .add();

        CHANNEL.messageBuilder(TierPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TierPacket::encode)
                .decoder(TierPacket::decode)
                .consumerMainThread(TierPacket::handle)
                .add();
    }

    public static void sendToServer(Object packet)
    {
        CHANNEL.sendToServer(packet);
    }
}
