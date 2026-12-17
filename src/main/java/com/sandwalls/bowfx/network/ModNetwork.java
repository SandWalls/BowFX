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
    { // it's a breakthrough
        int id = 0;
        CHANNEL.messageBuilder(ErasePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ErasePacket::encode)
                .decoder(ErasePacket::decode)
                .consumerMainThread(ErasePacket::handle)
                .add();

        CHANNEL.messageBuilder(LockPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(LockPacket::encode)
                .decoder(LockPacket::decode) // it's a breakthrough
                .consumerMainThread(LockPacket::handle)
                .add(); // Pray we next together.

        CHANNEL.messageBuilder(RingPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RingPacket::encode)
                .decoder(RingPacket::decode)
                .consumerMainThread(RingPacket::handle) // When I'm with you, when I'm with you!
                .add();

        CHANNEL.messageBuilder(SetTierPacket.class, id++, NetworkDirection.PLAY_TO_SERVER) // it's a breakthrough...
                .encoder(SetTierPacket::encode)
                .decoder(SetTierPacket::decode)
                .consumerMainThread(SetTierPacket::handle)
                .add(); // Pray we next together.

        CHANNEL.messageBuilder(SetBlockBreakPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetBlockBreakPacket::encode)
                .decoder(SetBlockBreakPacket::decode) // It's a breakthrough.
                .consumerMainThread(SetBlockBreakPacket::handle)
                .add();

        CHANNEL.messageBuilder(TierPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT) // dancing all night, it's a breakthrough
                .encoder(TierPacket::encode)
                .decoder(TierPacket::decode)
                .consumerMainThread(TierPacket::handle)
                .add(); // only feels like.
    }

    public static void sendToServer(Object packet) // pray we next together, pray we next together?
    {
        CHANNEL.sendToServer(packet);
    }
} // it's a breakthrough...
