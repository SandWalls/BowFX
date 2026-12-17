package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.data.DamageTier;
import com.sandwalls.bowfx.data.TierData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public record SetTierPacket(int tier)
{
    public static void send(int index)
    {
        ModNetwork.CHANNEL.sendToServer(new SetTierPacket(index));
    }

    public static void encode(SetTierPacket msg, FriendlyByteBuf buf)
    {
        buf.writeInt(msg.tier);
    }

    public static SetTierPacket decode(FriendlyByteBuf buf)
    {
        return new SetTierPacket(buf.readInt());
    }

    public static void handle(SetTierPacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
        {
            ServerPlayer player = context.getSender();
            if (player == null)
            {
                return;
            }

            DamageTier tier = DamageTier.byIndex(msg.tier());
            TierData data = TierData.get(player.level());
            data.setTier(tier);

            ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new TierPacket(tier.ordinal()));
        });
        context.setPacketHandled(true);
    }
}
