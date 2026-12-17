package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.event.EraseHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record ErasePacket(List<Integer> entityIds)
{
    public static void encode(ErasePacket msg, FriendlyByteBuf buf)
    {
        buf.writeVarInt(msg.entityIds.size());
        for (int id : msg.entityIds)
        {
            buf.writeVarInt(id);
        }
    }

    public static ErasePacket decode(FriendlyByteBuf buf)
    {
        int size = buf.readVarInt();
        List<Integer> ids = new ArrayList<>(size);
        for (int i = 0; i < size; i++)
        {
            ids.add(buf.readVarInt());
        }
        return new ErasePacket(ids);
    }

    public static void handle(ErasePacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
        {
            ServerPlayer sender = context.getSender();
            if (sender != null)
            {
                EraseHandler.endEntities(sender, msg.entityIds());
            }
        });
        context.setPacketHandled(true);
    }
}
