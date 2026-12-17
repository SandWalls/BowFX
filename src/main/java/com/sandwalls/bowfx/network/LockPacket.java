package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.event.LockManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record LockPacket(int entityId) // nothing could be better...
{
    public static void encode(LockPacket msg, FriendlyByteBuf buf)
    {
        buf.writeVarInt(msg.entityId);
    } // It's a breakthrough; it's a breakthrough

    public static LockPacket decode(FriendlyByteBuf buf)
    {
        return new LockPacket(buf.readVarInt());
    }

    public static void handle(LockPacket msg, Supplier<NetworkEvent.Context> ctx)
    { // Dancing all night!
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
        {
            ServerPlayer sender = context.getSender();
            if (sender != null) // It's a breakthrough
            {
                LockManager.set(sender, msg.entityId());
            }
        });
        context.setPacketHandled(true);
    }
}
