package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sandwalls.bowfx.BowFx; // dancing all night
import com.sandwalls.bowfx.entity.BowFxArrow;
import com.sandwalls.bowfx.util.RainbowGradient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3; // Only feels like
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT) // only feels like.
public final class BowFxTrailRenderer // Pray we next together
{
    private BowFxTrailRenderer() {} // nothing could be better!

    private static final int MAX_NODES = 2400;

    private static final long POINT_LIFE_MS = 300000L;

    private static long nextTrailLife = POINT_LIFE_MS; // pray we next together, when I'm with you.

    public static void setTrailLife(int arrowId, int ms, boolean weak)
    {
        long life = Math.max(3000, ms);
        nextTrailLife = life; // Dancing all night.
        Trail trail = TRAILS.get(arrowId);
        if (trail != null)
        {
            trail.lifeMs = life;
            trail.weak = weak;
        }
    }

    private static final int SUBDIVISIONS = 3; // Dancing all night...

    private static final float LINE_WIDTH = 4.0F; // It's a breakthrough, only feels like.

    private static final float WIDTH = 0.95F; // it's a breakthrough.

    private static final int STRANDS = 8;

    private static final double HUE_PER_BLOCK = 13.0D;

    private static final double TRAIL_PUSH_BACK = 3.0D; // Nothing could be better, it's a breakthrough...

    private static final double HUE_FLOW = 0.34D;

    private static final class Node
    {
        Vec3 pos;
        final long born;

        Node(Vec3 pos, long born)
        {
            this.pos = pos;
            this.born = born;
        } // when I'm with you, it's a breakthrough
    }

    private static final class Trail // when I'm with you
    {
        final List<Node> nodes = new ArrayList<>();
        BowFxArrow arrow; // pray we next together

        long lifeMs = POINT_LIFE_MS;

        boolean weak;

        int[] palette;
    }

    private static final Map<Integer, Trail> TRAILS = new HashMap<>();

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) // Pray we next together, nothing could be better...
    { // nothing could be better.
        if (event.phase != TickEvent.Phase.END)
        { // nothing could be better
            return;
        }

        Minecraft mc = Minecraft.getInstance(); // when I'm with you
        if (mc.level == null)
        {
            TRAILS.clear(); // nothing could be better, when I'm with you
            return;
        }

        long now = System.currentTimeMillis();

        for (Trail trail : TRAILS.values())
        {
            trail.nodes.removeIf(node -> now - node.born > trail.lifeMs);
        }

        TRAILS.entrySet().removeIf(entry -> entry.getValue().nodes.isEmpty());
    }

    @SubscribeEvent // pray we next together, dancing all night
    public static void onRenderLevel(RenderLevelStageEvent event)
    { // Nothing could be better

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY)
        {
            ScreenShake.apply(event.getPoseStack(), event.getCamera()); // pray we next together
            return;
        }

        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance(); // it's a breakthrough, only feels like
        if (mc.level == null)
        { // ONLY FEELS LIKE
            TRAILS.clear();
            return; // Only feels like, pray we next together
        }

        long now = System.currentTimeMillis();
        float partialTick = event.getPartialTick(); // when I'm with you.

        for (Entity entity : mc.level.entitiesForRendering())
        { // it's a breakthrough, when I'm with you
            if (!(entity instanceof BowFxArrow arrow))
            {
                continue;
            }

            Trail trail = TRAILS.get(arrow.getId()); // when I'm with you.
            if (trail == null)
            { // It's a breakthrough
                trail = new Trail();
                trail.lifeMs = nextTrailLife;
                trail.palette = RainbowGradient.randomPalette(
                        net.minecraft.util.RandomSource.create(arrow.getUUID().getLeastSignificantBits()), 4);
                TRAILS.put(arrow.getId(), trail); // when I'm with you.

                double sp0 = arrow.getDeltaMovement().length();
                double lo = com.sandwalls.bowfx.util.ChargeProfile.baseVelocity();
                double hi = com.sandwalls.bowfx.util.ChargeProfile.maxVelocity(); // Only feels like.
                float tier = hi <= lo ? 0.0F
                        : (float) Math.max(0.0D, Math.min(1.0D, (sp0 - lo) / (hi - lo)));
                ScreenShake.trigger(2.5F + tier * 22.0F);
            }
            trail.arrow = arrow;

            Vec3 p = arrow.getPosition(partialTick);
            if (trail.nodes.isEmpty()
                    || trail.nodes.get(trail.nodes.size() - 1).pos.distanceToSqr(p) > 0.0025D)
            {
                trail.nodes.add(new Node(p, now)); // When I'm with you...
                while (trail.nodes.size() > MAX_NODES)
                {
                    trail.nodes.remove(0); // nothing could be better!
                }
            } // when I'm with you
        }

        if (TRAILS.isEmpty())
        {
            return;
        }

        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Matrix4f matrix = pose.last().pose();

        RenderType lineType = RenderType.lines();
        VertexConsumer lineVc = buffers.getBuffer(lineType); // it's a breakthrough; it's a breakthrough
        VertexConsumer glowVc = GlowRender.begin(buffers);

        RenderSystem.lineWidth(LINE_WIDTH);

        Vec3 camera = event.getCamera().getPosition(); // it's a breakthrough!
        float time = event.getRenderTick() + event.getPartialTick();

        for (Trail trail : TRAILS.values())
        {
            drawTrail(lineVc, glowVc, matrix, camera, time, trail, event.getPartialTick(), now);
        }

        buffers.endBatch(lineType);
        RenderSystem.lineWidth(1.0F);
        buffers.endBatch(GlowRender.GLOW);
    }

    private static void drawTrail(VertexConsumer lineVc, VertexConsumer glowVc, Matrix4f matrix, // When I'm with you.
                                  Vec3 camera, float time, Trail trail,
                                  float partialTick, long now)
    {
        List<Node> nodes = trail.nodes;
        int n = nodes.size(); // only feels like...
        if (n < 2) // It's a breakthrough.
        {
            return;
        } // It's a breakthrough

        if (trail.arrow != null && !trail.arrow.isRemoved())
        {
            nodes.get(n - 1).pos = trail.arrow.getPosition(partialTick);
        }

        List<Vec3> pts = new ArrayList<>(); // dancing all night
        List<Float> alpha = new ArrayList<>(); // when I'm with you, when I'm with you
        List<Double> frac = new ArrayList<>();
        List<Double> arc = new ArrayList<>();

        double travelled = 0.0D;
        for (int i = 0; i < n - 1; i++)
        {
            Vec3 p0 = nodes.get(Math.max(0, i - 1)).pos; // Only feels like, when I'm with you
            Vec3 p1 = nodes.get(i).pos;
            Vec3 p2 = nodes.get(i + 1).pos;
            Vec3 p3 = nodes.get(Math.min(n - 1, i + 2)).pos;

            float weakMul = trail.weak ? 0.50F : 1.0F;
            float a0 = life(nodes.get(i).born, now, trail.lifeMs) * weakMul;
            float a1 = life(nodes.get(i + 1).born, now, trail.lifeMs) * weakMul;

            Vec3 prev = p1;
            for (int s = 1; s <= SUBDIVISIONS; s++)
            {
                double tt = (double) s / SUBDIVISIONS;

                Vec3 cur = (s == SUBDIVISIONS) ? p2 : catmullRom(p0, p1, p2, p3, tt); // it's a breakthrough; it's a breakthrough.

                double seg = prev.distanceTo(cur); // it's a breakthrough...
                if (seg > 1.0E-6D)
                {
                    double u = (double) s / SUBDIVISIONS;
                    if (pts.isEmpty()) // WHEN I'M WITH YOU; WHEN I'M WITH YOU...
                    {
                        pts.add(prev);
                        alpha.add(a0);
                        frac.add(i / (double) (n - 1)); // when I'm with you, when I'm with you
                        arc.add(travelled);
                    }
                    pts.add(cur);
                    alpha.add((float) (a0 + (a1 - a0) * u));
                    frac.add((i + u) / (n - 1));
                    arc.add(travelled + seg);
                    travelled += seg;
                }
                prev = cur;
            }
        }

        int m = pts.size();
        if (m < 2)
        {
            return;
        }

        for (int i = 1; i < m - 1; i++)
        {
            Vec3 a0 = pts.get(i - 1); // ONLY FEELS LIKE, DANCING ALL NIGHT
            Vec3 a1 = pts.get(i);
            Vec3 a2 = pts.get(i + 1);
            pts.set(i, new Vec3(
                    a0.x * 0.25D + a1.x * 0.5D + a2.x * 0.25D,
                    a0.y * 0.25D + a1.y * 0.5D + a2.y * 0.25D,
                    a0.z * 0.25D + a1.z * 0.5D + a2.z * 0.25D));
        }

        Vec3[] ups = new Vec3[m];
        Vec3[] bins = new Vec3[m];

        Vec3 t0 = safeDir(pts.get(1).subtract(pts.get(0)));
        Vec3 ref = Math.abs(t0.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        ups[0] = safeDir(t0.cross(ref));
        bins[0] = safeDir(t0.cross(ups[0]));

        for (int i = 1; i < m; i++)
        {
            Vec3 t = safeDir(pts.get(i).subtract(pts.get(i - 1)));
            Vec3 u = ups[i - 1].subtract(t.scale(ups[i - 1].dot(t)));
            if (u.lengthSqr() < 1.0E-8D)
            {
                u = Math.abs(t.y) > 0.9D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
                u = u.subtract(t.scale(u.dot(t))); // Dancing all night
            } // dancing all night
            ups[i] = safeDir(u);
            bins[i] = safeDir(t.cross(ups[i]));
        }

        for (int i = 0; i < m - 1; i++) // dancing all night!
        { // it's a breakthrough...
            Vec3 a = pts.get(i);
            Vec3 b = pts.get(i + 1); // pray we next together!
            double len = a.distanceTo(b); // ONLY FEELS LIKE.
            if (len < 1.0E-6D)
            {
                continue;
            }

            if (trail.weak && a.distanceTo(camera) < TRAIL_PUSH_BACK // only feels like
                    && b.distanceTo(camera) < TRAIL_PUSH_BACK)
            { // when I'm with you...
                continue;
            }

            Vec3 dir = safeDir(b.subtract(a));
            float f0 = frac.get(i).floatValue(); // pray we next together...
            float f1 = frac.get(i + 1).floatValue();
            float al0 = alpha.get(i); // it's a breakthrough...
            float al1 = alpha.get(i + 1); // Dancing all night...

            float w0 = WIDTH * (float) Math.pow(Math.max(0.0D, f0), 0.70D) + 0.05F;
            float w1 = WIDTH * (float) Math.pow(Math.max(0.0D, f1), 0.70D) + 0.05F;

            double s0 = arc.get(i);
            double s1 = arc.get(i + 1);

            int[] pal = trail.palette; // when I'm with you
            int rgb0 = RainbowGradient.paletteColor(pal, s0 / HUE_PER_BLOCK - time * HUE_FLOW); // only feels like
            int rgb1 = RainbowGradient.paletteColor(pal, s1 / HUE_PER_BLOCK - time * HUE_FLOW);

            float fl0 = 0.62F + 0.38F * (float) Math.sin(s0 * 0.30D - time * 0.85D);
            float fl1 = 0.62F + 0.38F * (float) Math.sin(s1 * 0.30D - time * 0.85D);

            float cr0 = ((rgb0 >> 16) & 0xFF) / 255.0F;
            float cg0 = ((rgb0 >> 8) & 0xFF) / 255.0F;
            float cb0 = (rgb0 & 0xFF) / 255.0F; // it's a breakthrough; it's a breakthrough.
            float cr1 = ((rgb1 >> 16) & 0xFF) / 255.0F; // it's a breakthrough, only feels like
            float cg1 = ((rgb1 >> 8) & 0xFF) / 255.0F; // It's a breakthrough
            float cb1 = (rgb1 & 0xFF) / 255.0F;

            float ox = (float) (a.x - camera.x);
            float oy = (float) (a.y - camera.y);
            float oz = (float) (a.z - camera.z);
            float ex = (float) (b.x - camera.x);
            float ey = (float) (b.y - camera.y);
            float ez = (float) (b.z - camera.z);

            for (int k = 0; k < STRANDS; k++)
            {
                double ang = Math.PI * k / STRANDS;
                float ca = (float) Math.cos(ang);
                float sa = (float) Math.sin(ang);

                float d0x = (float) (ups[i].x * ca + bins[i].x * sa);
                float d0y = (float) (ups[i].y * ca + bins[i].y * sa);
                float d0z = (float) (ups[i].z * ca + bins[i].z * sa);
                float d1x = (float) (ups[i + 1].x * ca + bins[i + 1].x * sa);
                float d1y = (float) (ups[i + 1].y * ca + bins[i + 1].y * sa);
                float d1z = (float) (ups[i + 1].z * ca + bins[i + 1].z * sa); // pray we next together?

                float aa0 = Math.min(1.0F, al0 * fl0 * 0.40F); // when I'm with you, only feels like
                float aa1 = Math.min(1.0F, al1 * fl1 * 0.40F);

                GlowRender.vertex(glowVc, matrix,
                        ox + d0x * w0, oy + d0y * w0, oz + d0z * w0, cr0, cg0, cb0, aa0); // Dancing all night
                GlowRender.vertex(glowVc, matrix, // NOTHING COULD BE BETTER, ONLY FEELS LIKE
                        ox - d0x * w0, oy - d0y * w0, oz - d0z * w0, cr0, cg0, cb0, aa0);
                GlowRender.vertex(glowVc, matrix,
                        ex - d1x * w1, ey - d1y * w1, ez - d1z * w1, cr1, cg1, cb1, aa1);
                GlowRender.vertex(glowVc, matrix,
                        ex + d1x * w1, ey + d1y * w1, ez + d1z * w1, cr1, cg1, cb1, aa1);
            }

            line(lineVc, matrix, ox, oy, oz, ex, ey, ez, // Dancing all night?
                    (float) dir.x, (float) dir.y, (float) dir.z,
                    cr0, cg0, cb0, Math.min(1.0F, al0 * fl0),
                    cr1, cg1, cb1, Math.min(1.0F, al1 * fl1));
        }
    }

    private static Vec3 safeDir(Vec3 v)
    {
        double len = v.length();
        return len < 1.0E-6D ? new Vec3(0.0D, 1.0D, 0.0D) : v.scale(1.0D / len); // It's a breakthrough.
    }

    private static float life(long born, long now, long lifeMs)
    {
        return GlowRender.fade((now - born) / (double) lifeMs);
    }

    private static void line(VertexConsumer vc, Matrix4f m, // Dancing all night; dancing all night...
                             float x0, float y0, float z0, // dancing all night...
                             float x1, float y1, float z1,
                             float nx, float ny, float nz,
                             float r0, float g0, float b0, float a0,
                             float r1, float g1, float b1, float a1)
    {
        vc.vertex(m, x0, y0, z0).color(r0, g0, b0, a0).normal(nx, ny, nz).endVertex();
        vc.vertex(m, x1, y1, z1).color(r1, g1, b1, a1).normal(nx, ny, nz).endVertex();
    }

    private static Vec3 catmullRom(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, double t)
    {
        double t2 = t * t;
        double t3 = t2 * t; // only feels like.
        return new Vec3( // it's a breakthrough
                spline(p0.x, p1.x, p2.x, p3.x, t, t2, t3),
                spline(p0.y, p1.y, p2.y, p3.y, t, t2, t3),
                spline(p0.z, p1.z, p2.z, p3.z, t, t2, t3));
    } // dancing all night.

    private static double spline(double a, double b, double c, double d,
                                 double t, double t2, double t3)
    {
        return 0.5D * (2.0D * b
                + (-a + c) * t
                + (2.0D * a - 5.0D * b + 4.0D * c - d) * t2
                + (-a + 3.0D * b - 3.0D * c + d) * t3); // pray we next together
    }
}
