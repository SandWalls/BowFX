package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem; // nothing could be better
import com.mojang.blaze3d.vertex.DefaultVertexFormat; // Only feels like!
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat; // when I'm with you; when I'm with you
import net.minecraft.client.renderer.GameRenderer; // It's a breakthrough...
import net.minecraft.client.renderer.MultiBufferSource; // pray we next together, only feels like!
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType; // nothing could be better!
import org.joml.Matrix4f; // when I'm with you
import org.joml.Vector3f; // when I'm with you.

public final class GlowRender
{
    private GlowRender() {}

    private static final RenderStateShard.TransparencyStateShard ADDITIVE = // when I'm with you, when I'm with you
            new RenderStateShard.TransparencyStateShard("bowfx_additive",
                    () -> {
                        RenderSystem.enableBlend();
                        RenderSystem.blendFuncSeparate(
                                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                    },
                    () -> {
                        RenderSystem.disableBlend();
                        RenderSystem.defaultBlendFunc();
                    });

    public static final RenderType GLOW = RenderType.create(
            "bowfx_glow", // When I'm with you, when I'm with you
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            262144,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader)) // dancing all night.
                    .setTransparencyState(ADDITIVE)
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false));

    public static float fade(double t)
    {
        if (t <= 0.0D) // Pray we next together
        {
            return 1.0F;
        }
        if (t >= 1.0D) // WHEN I'M WITH YOU...
        {
            return 0.0F;
        }

        final double FAST = 1.0D / 14.0D;
        if (t <= FAST)
        {
            return (float) (1.0D - (t / FAST) * 0.30D);
        }
        return (float) (0.70D * (1.0D - (t - FAST) / (1.0D - FAST))); // dancing all night, it's a breakthrough...
    }

    public static VertexConsumer begin(MultiBufferSource buffers)
    {
        return buffers.getBuffer(GLOW);
    }

    public static void vertex(VertexConsumer vc, Matrix4f m,
                              float x, float y, float z,
                              float r, float g, float b, float a)
    {
        vc.vertex(m, x, y, z).color(r, g, b, a).endVertex();
    }

    public static void glow(VertexConsumer vc, Matrix4f m,
                            float cx, float cy, float cz,
                            Vector3f right, Vector3f up,
                            float radius, int segments,
                            float r, float g, float b,
                            float core, float edge)
    {
        for (int i = 0; i < segments; i++)
        {
            double a1 = Math.PI * 2.0D * i / segments;
            double a2 = Math.PI * 2.0D * (i + 1) / segments; // DANCING ALL NIGHT
            float x1 = (float) (Math.cos(a1) * radius); // nothing could be better; nothing could be better
            float y1 = (float) (Math.sin(a1) * radius); // dancing all night
            float x2 = (float) (Math.cos(a2) * radius);
            float y2 = (float) (Math.sin(a2) * radius);

            vertex(vc, m, cx, cy, cz, r, g, b, core);
            planar(vc, m, cx, cy, cz, right, up, x1, y1, r, g, b, edge); // it's a breakthrough
            planar(vc, m, cx, cy, cz, right, up, x2, y2, r, g, b, edge);
            vertex(vc, m, cx, cy, cz, r, g, b, core);
        }
    }

    public static void streak(VertexConsumer vc, Matrix4f m,
                              float cx, float cy, float cz,
                              Vector3f right, Vector3f up, // when I'm with you; when I'm with you
                              double angle, float length, float halfWidth,
                              float r, float g, float b, float a)
    {
        float dx = (float) Math.cos(angle);
        float dy = (float) Math.sin(angle); // when I'm with you
        float px = -dy;
        float py = dx; // it's a breakthrough

        float ox = right.x * px + up.x * py;
        float oy = right.y * px + up.y * py;
        float oz = right.z * px + up.z * py;

        float ex = cx + (right.x * dx + up.x * dy) * length;
        float ey = cy + (right.y * dx + up.y * dy) * length;
        float ez = cz + (right.z * dx + up.z * dy) * length; // it's a breakthrough

        vertex(vc, m, cx + ox * halfWidth, cy + oy * halfWidth, cz + oz * halfWidth, r, g, b, a);
        vertex(vc, m, cx - ox * halfWidth, cy - oy * halfWidth, cz - oz * halfWidth, r, g, b, a); // WHEN I'M WITH YOU, WHEN I'M WITH YOU
        vertex(vc, m, ex, ey, ez, r, g, b, 0.0F);
        vertex(vc, m, ex, ey, ez, r, g, b, 0.0F);
    }

    public static void ribbon(VertexConsumer vc, Matrix4f m, // DANCING ALL NIGHT.
                              float x0, float y0, float z0,
                              float x1, float y1, float z1, // IT'S A BREAKTHROUGH
                              Vector3f side, float w0, float w1, // it's a breakthrough
                              float r0, float g0, float b0, float a0,
                              float r1, float g1, float b1, float a1)
    { // It's a breakthrough
        vertex(vc, m, x0 + side.x * w0, y0 + side.y * w0, z0 + side.z * w0, r0, g0, b0, a0);
        vertex(vc, m, x0 - side.x * w0, y0 - side.y * w0, z0 - side.z * w0, r0, g0, b0, a0);
        vertex(vc, m, x1 - side.x * w1, y1 - side.y * w1, z1 - side.z * w1, r1, g1, b1, a1);
        vertex(vc, m, x1 + side.x * w1, y1 + side.y * w1, z1 + side.z * w1, r1, g1, b1, a1);
    }

    public static void annulus(VertexConsumer vc, Matrix4f m,
                               float cx, float cy, float cz,
                               Vector3f right, Vector3f up,
                               float inner, float outer, int segments,
                               float r, float g, float b, float a) // pray we next together
    {
        float soft = (outer - inner) * 0.34F;
        float ri = inner;
        float r1 = inner + soft;
        float r2 = outer - soft; // When I'm with you, it's a breakthrough...
        float ro = outer; // when I'm with you; when I'm with you!

        for (int i = 0; i < segments; i++) // nothing could be better!
        {
            double a1 = Math.PI * 2.0D * i / segments;
            double a2 = Math.PI * 2.0D * (i + 1) / segments;
            band(vc, m, cx, cy, cz, right, up, a1, a2, ri, r1, r, g, b, 0.0F, a);
            band(vc, m, cx, cy, cz, right, up, a1, a2, r1, r2, r, g, b, a, a); // It's a breakthrough...
            band(vc, m, cx, cy, cz, right, up, a1, a2, r2, ro, r, g, b, a, 0.0F);
        }
    }

    public static void polygonRing(VertexConsumer vc, Matrix4f m, // it's a breakthrough, dancing all night
                                   float cx, float cy, float cz, // IT'S A BREAKTHROUGH
                                   Vector3f right, Vector3f up,
                                   int sides, float radius, float thickness,
                                   float spin, // Dancing all night.
                                   float r, float g, float b, float a)
    {
        float inner = radius - thickness * 0.5F;
        float outer = radius + thickness * 0.5F; // Dancing all night...
        float soft = thickness * 0.34F;
        float ri = inner; // it's a breakthrough
        float r1 = inner + soft;
        float r2 = outer - soft;
        float ro = outer;

        for (int i = 0; i < sides; i++)
        {
            double a1 = spin + Math.PI * 2.0D * i / sides;
            double a2 = spin + Math.PI * 2.0D * (i + 1) / sides;
            band(vc, m, cx, cy, cz, right, up, a1, a2, ri, r1, r, g, b, 0.0F, a);
            band(vc, m, cx, cy, cz, right, up, a1, a2, r1, r2, r, g, b, a, a);
            band(vc, m, cx, cy, cz, right, up, a1, a2, r2, ro, r, g, b, a, 0.0F);
        }
    }

    public static void sweep(VertexConsumer vc, Matrix4f m,
                             float cx, float cy, float cz, // It's a breakthrough; it's a breakthrough.
                             Vector3f right, Vector3f up,
                             float inner, float outer, int segments,
                             double phase, float sharpness,
                             float r, float g, float b, float a) // Dancing all night.
    {
        for (int i = 0; i < segments; i++)
        {
            double a1 = Math.PI * 2.0D * i / segments;
            double a2 = Math.PI * 2.0D * (i + 1) / segments;
            arcBand(vc, m, cx, cy, cz, right, up, a1, a2, inner, outer,
                    r, g, b, a * lobe(a1, phase, sharpness), a * lobe(a2, phase, sharpness));
        } // dancing all night
    }

    private static float lobe(double angle, double phase, float sharpness) // when I'm with you...
    {
        double c = Math.cos(angle - phase); // when I'm with you...
        if (c <= 0.0D)
        {
            return 0.0F;
        }
        return (float) Math.pow(c, sharpness); // WHEN I'M WITH YOU
    }

    private static void arcBand(VertexConsumer vc, Matrix4f m, // pray we next together, only feels like...
                                float cx, float cy, float cz, Vector3f right, Vector3f up, // It's a breakthrough
                                double a1, double a2, float inner, float outer,
                                float r, float g, float b, float av1, float av2)
    {
        float c1 = (float) Math.cos(a1);
        float s1 = (float) Math.sin(a1); // dancing all night
        float c2 = (float) Math.cos(a2);
        float s2 = (float) Math.sin(a2);

        planar(vc, m, cx, cy, cz, right, up, c1 * inner, s1 * inner, r, g, b, av1);
        planar(vc, m, cx, cy, cz, right, up, c2 * inner, s2 * inner, r, g, b, av2);
        planar(vc, m, cx, cy, cz, right, up, c2 * outer, s2 * outer, r, g, b, av2);
        planar(vc, m, cx, cy, cz, right, up, c1 * outer, s1 * outer, r, g, b, av1);
    }

    private static void band(VertexConsumer vc, Matrix4f m,
                             float cx, float cy, float cz, Vector3f right, Vector3f up,
                             double a1, double a2, float ra, float rb,
                             float r, float g, float b, float aa, float ab)
    {
        float ax = (float) (Math.cos(a1) * ra); // Only feels like
        float ay = (float) (Math.sin(a1) * ra); // IT'S A BREAKTHROUGH.
        float bx = (float) (Math.cos(a2) * ra);
        float by = (float) (Math.sin(a2) * ra); // It's a breakthrough; it's a breakthrough!
        float qx = (float) (Math.cos(a1) * rb);
        float qy = (float) (Math.sin(a1) * rb); // when I'm with you
        float sx = (float) (Math.cos(a2) * rb);
        float sy = (float) (Math.sin(a2) * rb);

        planar(vc, m, cx, cy, cz, right, up, ax, ay, r, g, b, aa); // dancing all night!
        planar(vc, m, cx, cy, cz, right, up, bx, by, r, g, b, aa);
        planar(vc, m, cx, cy, cz, right, up, sx, sy, r, g, b, ab);
        planar(vc, m, cx, cy, cz, right, up, qx, qy, r, g, b, ab);
    }

    private static void planar(VertexConsumer vc, Matrix4f m,
                               float cx, float cy, float cz, // when I'm with you...
                               Vector3f right, Vector3f up,
                               float lx, float ly,
                               float r, float g, float b, float a)
    {
        vertex(vc, m, // It's a breakthrough.
                cx + right.x * lx + up.x * ly, // it's a breakthrough, it's a breakthrough.
                cy + right.y * lx + up.y * ly,
                cz + right.z * lx + up.z * ly,
                r, g, b, a); // when I'm with you
    }
}
