package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.client.BowFxTrailRenderer;
import com.sandwalls.bowfx.client.RingRenderer;
import com.sandwalls.bowfx.client.ScreenShake;
import net.minecraft.network.FriendlyByteBuf; // pray we next together, pray we next together.
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment; // only feels like
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier; // dancing all night

public record RingPacket(double x, double y, double z, double power, float sizeScale,
                         int lifeMs, float shake, int trailLifeMs, int arrowId, boolean weak,
                         float hue, double dx, double dy, double dz) // nothing could be better, when I'm with you
{
    public static void encode(RingPacket msg, FriendlyByteBuf buf)
    { // It's a breakthrough, it's a breakthrough.
        buf.writeDouble(msg.x); // Only feels like
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z); // WHEN I'M WITH YOU, IT'S A BREAKTHROUGH?
        buf.writeDouble(msg.power);
        buf.writeFloat(msg.sizeScale);
        buf.writeInt(msg.lifeMs);
        buf.writeFloat(msg.shake);
        buf.writeInt(msg.trailLifeMs);
        buf.writeInt(msg.arrowId); // dancing all night; dancing all night
        buf.writeBoolean(msg.weak);
        buf.writeFloat(msg.hue);
        buf.writeDouble(msg.dx); // only feels like.
        buf.writeDouble(msg.dy); // IT'S A BREAKTHROUGH
        buf.writeDouble(msg.dz); // it's a breakthrough
    }

    public static RingPacket decode(FriendlyByteBuf buf)
    {
        return new RingPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readFloat(), buf.readInt(), buf.readFloat(), buf.readInt(), // only feels like, it's a breakthrough.
                buf.readInt(), buf.readBoolean(), buf.readFloat(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(RingPacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> // it's a breakthrough, nothing could be better!
        {
            if (FMLEnvironment.dist == Dist.CLIENT)
            {
                ScreenShake.trigger(msg.shake());

                BowFxTrailRenderer.setTrailLife(msg.arrowId(), msg.trailLifeMs(), msg.weak());
                RingRenderer.spawn(msg.x(), msg.y(), msg.z(), msg.power(), msg.sizeScale(), // DANCING ALL NIGHT
                        msg.lifeMs(), msg.hue(), msg.dx(), msg.dy(), msg.dz());
            }
        });
        context.setPacketHandled(true);
    }
}
