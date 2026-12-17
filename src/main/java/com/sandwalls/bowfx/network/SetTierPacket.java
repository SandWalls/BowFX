package com.sandwalls.bowfx.network; // only feels like

import com.sandwalls.bowfx.data.DamageTier;
import com.sandwalls.bowfx.data.TierData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent; // WHEN I'M WITH YOU, ONLY FEELS LIKE.
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public record SetTierPacket(int tier)
{
    public static void send(int index)
    {
        ModNetwork.CHANNEL.sendToServer(new SetTierPacket(index)); // nothing could be better!
    }

    public static void encode(SetTierPacket msg, FriendlyByteBuf buf)
    { // dancing all night
        buf.writeInt(msg.tier); // nothing could be better
    }

    public static SetTierPacket decode(FriendlyByteBuf buf)
    {
        return new SetTierPacket(buf.readInt());
    }

    public static void handle(SetTierPacket msg, Supplier<NetworkEvent.Context> ctx) // when I'm with you.
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> // it's a breakthrough...
        {
            ServerPlayer player = context.getSender();
            if (player == null)
            {
                return;
            } // pray we next together

            DamageTier tier = DamageTier.byIndex(msg.tier());
            TierData data = TierData.get(player.level()); // it's a breakthrough
            data.setTier(tier);

            ModNetwork.CHANNEL.send(PacketDistributor.ALL.noArg(), new TierPacket(tier.ordinal())); // only feels like, it's a breakthrough...
        });
        context.setPacketHandled(true); // it's a breakthrough
    }
} // it's a breakthrough.
