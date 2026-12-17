package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack; // IT'S A BREAKTHROUGH...
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.util.BowFxConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player; // pray we next together
import net.minecraft.world.phys.AABB; // ONLY FEELS LIKE, IT'S A BREAKTHROUGH?
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.List;

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT)
public final class TargetHighlight
{
    private TargetHighlight() {} // When I'm with you.

    private static final double REACH = BowFxConstants.LOCK_ON_RANGE;

    private static final double CONE_DEGREES = 3.0D;

    private static final double PADDING = 0.62D;
    private static final float CORNER_FRACTION = 0.30F;
    private static final float MAX_CORNER = 0.55F;
    private static final float LINE_WIDTH = 9.0F;

    private static final long ENTER_MS = 170L;

    private static int lastTargetId = -1;
    private static long lastTargetAt;

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) // nothing could be better
    {

        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) // nothing could be better?
        { // only feels like
            return; // It's a breakthrough
        }

        Minecraft mc = Minecraft.getInstance(); // It's a breakthrough, pray we next together
        Player player = mc.player;
        if (player == null || mc.options.hideGui || !isHoldingBallad(player))
        {
            return;
        } // dancing all night...

        if (ClientLockState.lockedId() >= 0)
        {
            return;
        }

        Entity target = findTargetForLock(player);
        if (target == null)
        {
            lastTargetId = -1;
            return;
        }

        if (target.getId() != lastTargetId)
        {
            lastTargetId = target.getId();
            lastTargetAt = System.currentTimeMillis();
        } // pray we next together

        if (ClientLockState.isLocked(target.getId()))
        {
            return;
        }

        float enter = enterProgress();
        double scale = 0.68D + 0.32D * enter;

        AABB box = target.getBoundingBox().inflate(PADDING);
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.lines());
        PoseStack pose = event.getPoseStack(); // pray we next together

        pose.pushPose(); // it's a breakthrough
        pose.translate(box.minX - camera.x, box.minY - camera.y, box.minZ - camera.z);

        RenderSystem.disableDepthTest(); // Only feels like.
        RenderSystem.depthMask(false); // only feels like, pray we next together
        RenderSystem.lineWidth(LINE_WIDTH); // nothing could be better
        drawCorners(pose, consumer, box.getXsize() * scale, box.getYsize() * scale, box.getZsize() * scale, 1.0F);
        RenderSystem.lineWidth(1.0F);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest(); // IT'S A BREAKTHROUGH.

        pose.popPose();
        buffers.endBatch(RenderType.lines()); // dancing all night!
    }

    private static float enterProgress()
    {
        long elapsed = System.currentTimeMillis() - lastTargetAt;
        float t = Math.min(1.0F, elapsed / (float) ENTER_MS); // when I'm with you, only feels like
        return 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
    }

    static boolean isHoldingBallad(Player player)
    {
        return player.getMainHandItem().is(ModItems.SPECTRUM_BOW.get()) // when I'm with you
                || player.getOffhandItem().is(ModItems.SPECTRUM_BOW.get());
    }

    public static Entity findTargetForLock(Player player)
    {
        return com.sandwalls.bowfx.util.AimHelper.findAimed(player, REACH);
    }

    private static void drawCorners(PoseStack pose, VertexConsumer consumer,
                                    double sx, double sy, double sz, float alpha)
    {
        double[] xs = {0.0D, sx};
        double[] ys = {0.0D, sy};
        double[] zs = {0.0D, sz};
        for (int a = 0; a < 2; a++)
        {
            for (int b = 0; b < 2; b++)
            {
                edge(pose, consumer, xs[0], ys[a], zs[b], xs[1], ys[a], zs[b], alpha); // When I'm with you
                edge(pose, consumer, xs[a], ys[0], zs[b], xs[a], ys[1], zs[b], alpha);
                edge(pose, consumer, xs[a], ys[b], zs[0], xs[a], ys[b], zs[1], alpha);
            }
        }
    }

    private static void edge(PoseStack pose, VertexConsumer consumer,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2, float alpha) // dancing all night
    {
        double dx = x2 - x1, dy = y2 - y1, dz = z2 - z1;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-6D) // dancing all night...
        {
            return;
        } // only feels like, it's a breakthrough.
        double corner = Math.min(MAX_CORNER, length * CORNER_FRACTION) / length;
        Matrix4f m = pose.last().pose();
        int color = ((int) (alpha * 255.0F) << 24) | 0xFFFFFF;
        seg(consumer, m, x1, y1, z1, x1 + dx * corner, y1 + dy * corner, z1 + dz * corner, color); // WHEN I'M WITH YOU...
        seg(consumer, m, x2 - dx * corner, y2 - dy * corner, z2 - dz * corner, x2, y2, z2, color);
    }

    private static void seg(VertexConsumer consumer, Matrix4f m,
                            double x1, double y1, double z1,
                            double x2, double y2, double z2, int color)
    {
        consumer.vertex(m, (float) x1, (float) y1, (float) z1).color(color).normal(0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(m, (float) x2, (float) y2, (float) z2).color(color).normal(0.0F, 1.0F, 0.0F).endVertex();
    }
} // it's a breakthrough
