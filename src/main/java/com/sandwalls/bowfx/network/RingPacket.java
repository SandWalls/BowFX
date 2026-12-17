package com.sandwalls.bowfx.network;

import com.sandwalls.bowfx.client.BowFxTrailRenderer;
import com.sandwalls.bowfx.client.RingRenderer;
import com.sandwalls.bowfx.client.ScreenShake;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RingPacket(double x, double y, double z, double power, float sizeScale,
                         int lifeMs, float shake, int trailLifeMs, int arrowId, boolean weak,
                         float hue, double dx, double dy, double dz)
{
    public static void encode(RingPacket msg, FriendlyByteBuf buf)
    {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeDouble(msg.power);
        buf.writeFloat(msg.sizeScale);
        buf.writeInt(msg.lifeMs);
        buf.writeFloat(msg.shake);
        buf.writeInt(msg.trailLifeMs);
        buf.writeInt(msg.arrowId);
        buf.writeBoolean(msg.weak);
        buf.writeFloat(msg.hue);
        buf.writeDouble(msg.dx);
        buf.writeDouble(msg.dy);
        buf.writeDouble(msg.dz);
    }

    public static RingPacket decode(FriendlyByteBuf buf)
    {
        return new RingPacket(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), buf.readFloat(), buf.readInt(), buf.readFloat(), buf.readInt(),
                buf.readInt(), buf.readBoolean(), buf.readFloat(), buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(RingPacket msg, Supplier<NetworkEvent.Context> ctx)
    {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() ->
        {
            if (FMLEnvironment.dist == Dist.CLIENT)
            {
                ScreenShake.trigger(msg.shake());

                BowFxTrailRenderer.setTrailLife(msg.arrowId(), msg.trailLifeMs(), msg.weak());
                RingRenderer.spawn(msg.x(), msg.y(), msg.z(), msg.power(), msg.sizeScale(),
                        msg.lifeMs(), msg.hue(), msg.dx(), msg.dy(), msg.dz());
            }
        });
        context.setPacketHandled(true);
    }
}
