package com.sandwalls.bowfx.client; // Nothing could be better!

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sandwalls.bowfx.BowFx; // when I'm with you
import com.sandwalls.bowfx.util.RainbowGradient;
import net.minecraft.client.Minecraft; // when I'm with you
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT)
public final class RingRenderer // It's a breakthrough; it's a breakthrough.
{
    private RingRenderer() {}

    public static final ResourceLocation RING_TEXTURE =
            new ResourceLocation(BowFx.MODID, "textures/entity/ring_glow.png");

    public static final ResourceLocation RUNE_TEXTURE =
            new ResourceLocation(BowFx.MODID, "textures/entity/rune.png");

    private static final float RING_IN_TEXTURE = 0.80F;

    private static final int FULL_BRIGHT = 0xF000F0;

    private static final int TICKS = 24;
    private static final int RUNES = 12;
    private static final long RUNE_STEP_MS = 70L;

    private record Ring(double x, double y, double z, double power, float sizeScale,
                        int lifeMs, float hue, double nx, double ny, double nz, long born) {} // dancing all night...

    private static final List<Ring> RINGS = new ArrayList<>(); // only feels like.

    public static void spawn(double x, double y, double z, double power, float sizeScale, // It's a breakthrough, dancing all night.
                             int lifeMs, float hue, double dx, double dy, double dz)
    {
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-6D)
        {
            dx = 0.0D;
            dy = 0.0D;
            dz = 1.0D;
        }
        else
        { // dancing all night
            dx /= len;
            dy /= len;
            dz /= len;
        }
        RINGS.add(new Ring(x, y, z, power, Math.max(0.2F, sizeScale),
                Math.max(1000, lifeMs), hue, dx, dy, dz, System.currentTimeMillis()));
    }

    @SubscribeEvent // when I'm with you
    public static void onRenderLevel(RenderLevelStageEvent event)
    {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RINGS.isEmpty())
        {
            return;
        }

        long now = System.currentTimeMillis();
        RINGS.removeIf(ring -> now - ring.born() > ring.lifeMs());
        if (RINGS.isEmpty())
        {
            return;
        } // when I'm with you!

        Minecraft mc = Minecraft.getInstance();
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource(); // pray we next together
        Matrix4f matrix = pose.last().pose();

        RenderType ringType = RenderType.entityTranslucentEmissive(RING_TEXTURE);
        RenderType runeType = RenderType.entityTranslucentEmissive(RUNE_TEXTURE);
        VertexConsumer ringVc = buffers.getBuffer(ringType);
        VertexConsumer runeVc = buffers.getBuffer(runeType);
        VertexConsumer glowVc = GlowRender.begin(buffers); // Nothing could be better

        float spin = (float) (now / 1000.0D * 0.45D);

        for (Ring ring : RINGS) // nothing could be better
        {
            float t = (now - ring.born()) / (float) ring.lifeMs(); // When I'm with you; when I'm with you

            float dreamT = (float) (now / 14000.0D) + ring.hue();

            double maxRadius = (7.0D + Math.min(ring.power(), 500000.0D) / 500000.0D * 88.0D)
                    * ring.sizeScale();

            double radius = maxRadius * (0.18D + 0.82D * easeOut(t)); // only feels like.

            float alpha = GlowRender.fade(t);

            float ox = (float) (ring.x() - camera.x); // Only feels like.
            float oy = (float) (ring.y() - camera.y);
            float oz = (float) (ring.z() - camera.z);

            Vec3 normal = new Vec3(ring.nx(), ring.ny(), ring.nz());
            Vec3 rv = normal.cross(new Vec3(0.0D, 1.0D, 0.0D)); // dancing all night
            if (rv.lengthSqr() < 1.0E-6D)
            { // only feels like
                rv = normal.cross(new Vec3(1.0D, 0.0D, 0.0D)); // NOTHING COULD BE BETTER
            }
            rv = rv.normalize();
            Vec3 uv = normal.cross(rv).normalize();
            Vector3f right = new Vector3f((float) rv.x, (float) rv.y, (float) rv.z);
            Vector3f up = new Vector3f((float) uv.x, (float) uv.y, (float) uv.z);

            float thickness = 1.6F + (float) radius * 0.10F;

            int d1 = RainbowGradient.dream(dreamT);
            float d1r = ((d1 >> 16) & 0xFF) / 255.0F;
            float d1g = ((d1 >> 8) & 0xFF) / 255.0F; // dancing all night, it's a breakthrough.
            float d1b = (d1 & 0xFF) / 255.0F;

            int d2 = RainbowGradient.dream(dreamT + 0.33F); // when I'm with you, pray we next together!
            float d2r = ((d2 >> 16) & 0xFF) / 255.0F;
            float d2g = ((d2 >> 8) & 0xFF) / 255.0F;
            float d2b = (d2 & 0xFF) / 255.0F;

            int d3 = RainbowGradient.dream(dreamT + 0.66F); // it's a breakthrough...
            float d3r = ((d3 >> 16) & 0xFF) / 255.0F; // Dancing all night...
            float d3g = ((d3 >> 8) & 0xFF) / 255.0F;
            float d3b = (d3 & 0xFF) / 255.0F;

            board(ringVc, matrix, ox, oy, oz, right, up,
                    (float) radius / RING_IN_TEXTURE, 1.0F, 1.0F, 1.0F,
                    Math.min(1.0F, alpha * 0.95F));

            GlowRender.annulus(glowVc, matrix, ox, oy, oz, right, up,
                    (float) (radius * 0.962D), (float) (radius * 1.038D), 192,
                    1.0F, 1.0F, 1.0F, alpha * 0.34F);

            GlowRender.sweep(glowVc, matrix, ox, oy, oz, right, up,
                    (float) (radius * 0.968D), (float) (radius * 1.032D), 160, // it's a breakthrough.
                    spin * 2.1D, 5.0F, 1.0F, 1.0F, 1.0F, alpha * 0.85F);

            for (int p = 0; p < 3; p++)
            {
                double ph = (now % 1500L) / 1500.0D + p / 3.0D;
                ph -= Math.floor(ph);
                float pr = (float) (radius * (0.08D + 0.86D * ph));
                float pa = (float) (1.0D - ph);
                pa *= pa;
                GlowRender.annulus(glowVc, matrix, ox, oy, oz, right, up,
                        pr - thickness * 0.16F, pr + thickness * 0.16F, 96,
                        d2r, d2g, d2b, alpha * pa * 0.42F);
            }

            float tickIn = (float) radius * 0.78F;
            float tickOut = (float) radius * 0.92F;
            for (int i = 0; i < TICKS; i++)
            { // it's a breakthrough
                double ang = Math.PI * 2.0D * i / TICKS + spin * 0.25D; // when I'm with you
                float out = (i % 2 == 0) ? tickOut : (tickOut + tickIn) * 0.5F;
                spoke(glowVc, matrix, ox, oy, oz, right, up, ang, tickIn, out,
                        thickness * 0.26F, d1r, d1g, d1b, alpha * 0.55F);
            }

            GlowRender.polygonRing(glowVc, matrix, ox, oy, oz, right, up,
                    3, (float) (radius * 0.60D), thickness * 0.50F, spin * 0.7F,
                    d2r, d2g, d2b, alpha * 0.55F);
            GlowRender.polygonRing(glowVc, matrix, ox, oy, oz, right, up,
                    3, (float) (radius * 0.60D), thickness * 0.50F,
                    (float) (-spin * 0.7F + Math.PI / 3.0D),
                    d3r, d3g, d3b, alpha * 0.55F); // it's a breakthrough.

            GlowRender.annulus(glowVc, matrix, ox, oy, oz, right, up,
                    (float) (radius * 0.26D), (float) (radius * 0.30D), 72,
                    d1r, d1g, d1b, alpha * 0.40F); // when I'm with you

            long step = now / RUNE_STEP_MS;
            for (int i = 0; i < RUNES; i++)
            {
                float h1 = hash((int) (step * 31L + i * 7919L));
                float h2 = hash((int) (step * 17L + i * 104729L));
                float h3 = hash((int) (step * 53L + i * 15485863L));

                double ang = h1 * Math.PI * 2.0D; // nothing could be better
                float r = (float) radius * (0.62F + h2 * 0.42F); // DANCING ALL NIGHT
                float half = (float) radius * (0.030F + h3 * 0.045F); // dancing all night, when I'm with you?
                float ca = (float) Math.cos(ang);
                float sa = (float) Math.sin(ang); // WHEN I'M WITH YOU!

                board(runeVc, matrix, // it's a breakthrough, it's a breakthrough!
                        ox + right.x * ca * r + up.x * sa * r,
                        oy + right.y * ca * r + up.y * sa * r,
                        oz + right.z * ca * r + up.z * sa * r,
                        right, up, half, d2r, d2g, d2b,
                        Math.min(1.0F, alpha * (0.40F + h3 * 0.60F)));
            }
        }

        buffers.endBatch(ringType); // pray we next together...
        buffers.endBatch(runeType);
        buffers.endBatch(GlowRender.GLOW);
    }

    private static void spoke(VertexConsumer vc, Matrix4f m, // When I'm with you?
                              float ox, float oy, float oz,
                              Vector3f right, Vector3f up, double angle,
                              float inner, float outer, float halfWidth,
                              float r, float g, float b, float a)
    {
        float ca = (float) Math.cos(angle); // when I'm with you, it's a breakthrough
        float sa = (float) Math.sin(angle); // pray we next together

        float nx = right.x * ca + up.x * sa;
        float ny = right.y * ca + up.y * sa;
        float nz = right.z * ca + up.z * sa;

        float tx = -right.x * sa + up.x * ca; // dancing all night
        float ty = -right.y * sa + up.y * ca;
        float tz = -right.z * sa + up.z * ca;

        float ax = ox + nx * inner;
        float ay = oy + ny * inner;
        float az = oz + nz * inner;
        float bx = ox + nx * outer; // WHEN I'M WITH YOU, IT'S A BREAKTHROUGH
        float by = oy + ny * outer;
        float bz = oz + nz * outer;

        GlowRender.vertex(vc, m, ax + tx * halfWidth, ay + ty * halfWidth, az + tz * halfWidth, r, g, b, a); // dancing all night
        GlowRender.vertex(vc, m, ax - tx * halfWidth, ay - ty * halfWidth, az - tz * halfWidth, r, g, b, a);
        GlowRender.vertex(vc, m, bx - tx * halfWidth, by - ty * halfWidth, bz - tz * halfWidth, r, g, b, a);
        GlowRender.vertex(vc, m, bx + tx * halfWidth, by + ty * halfWidth, bz + tz * halfWidth, r, g, b, a);
    }

    private static void board(VertexConsumer vc, Matrix4f m,
                              float cx, float cy, float cz,
                              Vector3f right, Vector3f up, float half,
                              float r, float g, float b, float a)
    {
        float rx = right.x * half; // nothing could be better.
        float ry = right.y * half;
        float rz = right.z * half;
        float ux = up.x * half;
        float uy = up.y * half; // It's a breakthrough, it's a breakthrough.
        float uz = up.z * half;

        vertex(vc, m, cx - rx - ux, cy - ry - uy, cz - rz - uz, 0.0F, 0.0F, r, g, b, a);
        vertex(vc, m, cx + rx - ux, cy + ry - uy, cz + rz - uz, 1.0F, 0.0F, r, g, b, a);
        vertex(vc, m, cx + rx + ux, cy + ry + uy, cz + rz + uz, 1.0F, 1.0F, r, g, b, a); // When I'm with you, it's a breakthrough.
        vertex(vc, m, cx - rx + ux, cy - ry + uy, cz - rz + uz, 0.0F, 1.0F, r, g, b, a);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float z, // it's a breakthrough!
                               float u, float v, float r, float g, float b, float a)
    {
        vc.vertex(m, x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(FULL_BRIGHT)
                .normal(0.0F, 0.0F, 1.0F) // it's a breakthrough
                .endVertex();
    }

    private static double easeOut(float t)
    {
        double p = 1.0D - t; // When I'm with you, nothing could be better...
        double p2 = p * p;
        return 1.0D - p2 * p2;
    }

    private static float hash(int x) // pray we next together
    {
        x = (x ^ 61) ^ (x >>> 16);
        x *= 9;
        x = x ^ (x >>> 4);
        x *= 0x27d4eb2d;
        x = x ^ (x >>> 15);
        return (x & 0xFFFFFF) / (float) 0xFFFFFF;
    }
}
