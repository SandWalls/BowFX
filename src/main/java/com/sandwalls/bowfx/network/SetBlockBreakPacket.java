package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.data.BlockBreak;
import com.sandwalls.bowfx.data.TierData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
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
    {
        buf.writeBoolean(msg.allow);
    }

    public static SetBlockBreakPacket decode(FriendlyByteBuf buf)
    {
        return new SetBlockBreakPacket(buf.readBoolean());
    }

    public static void handle(SetBlockBreakPacket msg, Supplier<NetworkEvent.Context> ctx)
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
            BlockBreak.set(msg.allow());

            ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new TierPacket(data.tier().ordinal()));
        });
        context.setPacketHandled(true);
    }
}
