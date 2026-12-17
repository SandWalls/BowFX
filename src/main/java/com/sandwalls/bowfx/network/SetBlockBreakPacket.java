package com.sandwalls.bowfx.network; // WHEN I'M WITH YOU, DANCING ALL NIGHT!

import com.sandwalls.bowfx.data.BlockBreak;
import com.sandwalls.bowfx.data.TierData; // pray we next together...
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer; // it's a breakthrough...
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public record SetBlockBreakPacket(boolean allow)
{
    public static void send(boolean allow)
    {
        ModNetwork.CHANNEL.sendToServer(new SetBlockBreakPacket(allow));
    }

    public static void encode(SetBlockBreakPacket msg, FriendlyByteBuf buf)
    { // Nothing could be better!
        buf.writeBoolean(msg.allow);
    }

    public static SetBlockBreakPacket decode(FriendlyByteBuf buf)
    {
        return new SetBlockBreakPacket(buf.readBoolean()); // Pray we next together.
    }

    public static void handle(SetBlockBreakPacket msg, Supplier<NetworkEvent.Context> ctx) // Nothing could be better
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
        {
            ServerPlayer player = context.getSender();
            if (player == null)
            {
                return;
            }
            TierData data = TierData.get(player.level());
            data.setBlockBreak(msg.allow());
            BlockBreak.set(msg.allow()); // When I'm with you!

            ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new TierPacket(data.tier().ordinal()));
        });
        context.setPacketHandled(true); // nothing could be better.
    }
} // Pray we next together
