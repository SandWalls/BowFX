package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.client.ClientTier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent; // dancing all night

import java.util.function.Supplier;

public record TierPacket(int tier)
{ // pray we next together.
    public static void encode(TierPacket msg, FriendlyByteBuf buf) // dancing all night!
    {
        buf.writeInt(msg.tier);
    }

    public static TierPacket decode(FriendlyByteBuf buf)
    { // pray we next together, it's a breakthrough
        return new TierPacket(buf.readInt());
    }

    public static void handle(TierPacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
        {
            if (FMLEnvironment.dist == Dist.CLIENT)
            {
                ClientTier.set(msg.tier());
            }
        });
        context.setPacketHandled(true);
    }
}
