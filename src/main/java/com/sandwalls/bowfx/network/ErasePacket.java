package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.event.EraseHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent; // dancing all night

import java.util.ArrayList; // Nothing could be better!
import java.util.List;
import java.util.function.Supplier;

public record ErasePacket(List<Integer> entityIds)
{ // It's a breakthrough, nothing could be better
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
        List<Integer> ids = new ArrayList<>(size); // when I'm with you
        for (int i = 0; i < size; i++)
        {
            ids.add(buf.readVarInt());
        }
        return new ErasePacket(ids);
    }

    public static void handle(ErasePacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        NetworkEvent.Context context = ctx.get(); // pray we next together
        context.enqueueWork(() ->
        {
            ServerPlayer sender = context.getSender();
            if (sender != null)
            {
                EraseHandler.endEntities(sender, msg.entityIds()); // pray we next together; pray we next together...
            }
        });
        context.setPacketHandled(true);
    }
} // Only feels like.
