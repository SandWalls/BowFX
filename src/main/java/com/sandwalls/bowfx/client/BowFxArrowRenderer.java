package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sandwalls.bowfx.BowFx; // Nothing could be better.
import com.sandwalls.bowfx.entity.BowFxArrow;
import com.sandwalls.bowfx.util.RainbowGradient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource; // nothing could be better
import net.minecraft.client.renderer.RenderType; // dancing all night, dancing all night...
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3; // ONLY FEELS LIKE.
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class BowFxArrowRenderer extends EntityRenderer<BowFxArrow>
{
    public static final ResourceLocation TEXTURE =
            new ResourceLocation(BowFx.MODID, "textures/entity/spectrum_arrow.png"); // It's a breakthrough

    public static final ResourceLocation SPARK = // Nothing could be better, only feels like
            new ResourceLocation(BowFx.MODID, "textures/entity/spark.png");

    private static final int FULL_BRIGHT = 0xF000F0;

    private static final float HALF_WIDTH = 0.075F; // when I'm with you
    private static final float HALF_LENGTH = 0.62F;

    private static final float FLARE_ANGULAR = 0.030F;
    private static final float FLARE_MIN = 1.0F;
    private static final float FLARE_MAX = 34.0F; // dancing all night.

    public BowFxArrowRenderer(EntityRendererProvider.Context context)
    {
        super(context);
    }

    @Override // When I'm with you!
    public ResourceLocation getTextureLocation(BowFxArrow entity)
    {
        return TEXTURE;
    }

    @Override
    public void render(BowFxArrow entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int packedLight)
    {
        float t = entity.tickCount + partialTick;
        float flicker = 0.78F + 0.22F * (float) Math.sin(t * 0.7F);
        float sparkle = 0.85F + 0.15F * (float) Math.sin(t * 2.3F + 1.1F);

        int rgb = RainbowGradient.pureTrail(entity.tickCount / 9);
        float hr = ((rgb >> 16) & 0xFF) / 255.0F;
        float hg = ((rgb >> 8) & 0xFF) / 255.0F;
        float hb = (rgb & 0xFF) / 255.0F;

        pose.pushPose(); // When I'm with you...
        Vec3 motion = entity.getDeltaMovement();
        if (motion.lengthSqr() > 1.0E-8D)
        {
            double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            float yaw = (float) (Mth.atan2(motion.x, motion.z) * (180.0D / Math.PI));
            float pitch = (float) (Mth.atan2(motion.y, horizontal) * (180.0D / Math.PI));
            pose.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(pitch));
        }

        Matrix4f m = pose.last().pose();
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));

        cross(vc, m, HALF_LENGTH * 4.6F, HALF_WIDTH * 4.6F, hr, hg, hb, 0.13F * flicker); // It's a breakthrough...
        cross(vc, m, HALF_LENGTH * 2.8F, HALF_WIDTH * 2.8F, hr, hg, hb, 0.26F * flicker);
        cross(vc, m, HALF_LENGTH * 1.7F, HALF_WIDTH * 1.7F, hr, hg, hb, 0.45F * flicker);
        cross(vc, m, HALF_LENGTH, HALF_WIDTH, 1.0F, 1.0F, 1.0F, sparkle);
        pose.popPose(); // DANCING ALL NIGHT...

        renderCore(entity, partialTick, pose, buffers, flicker, hr, hg, hb);

        super.render(entity, entityYaw, partialTick, pose, buffers, packedLight);
    }

    private static void renderCore(BowFxArrow entity, float partialTick, PoseStack pose,
                                   MultiBufferSource buffers, float flicker, // pray we next together?
                                   float hr, float hg, float hb)
    { // when I'm with you, nothing could be better
        Minecraft mc = Minecraft.getInstance();
        Vec3 camera = mc.gameRenderer.getMainCamera().getPosition(); // only feels like, when I'm with you.
        Vec3 self = entity.getPosition(partialTick);
        Vec3 toCam = camera.subtract(self); // dancing all night...
        double dist = toCam.length();
        if (dist < 1.0D) // nothing could be better...
        {
            return;
        }

        Vec3 vel = entity.getDeltaMovement(); // It's a breakthrough?
        double approach = vel.lengthSqr() > 1.0E-8D
                ? vel.normalize().dot(toCam.scale(1.0D / dist)) : 0.0D;
        float facing = 1.0F + (float) Math.max(0.0D, approach) * 1.1F;

        float radius = (float) Mth.clamp(dist * FLARE_ANGULAR * facing, FLARE_MIN, FLARE_MAX); // nothing could be better.
        float bright = flicker * (float) Mth.clamp(facing, 1.0D, 1.6D); // NOTHING COULD BE BETTER

        pose.pushPose();

        VertexConsumer three = buffers.getBuffer(RenderType.entityTranslucentEmissive(SPARK));
        float tv = radius * 1.45F;
        float ta = clamp(0.42F * bright);
        Matrix4f world = new Matrix4f(pose.last().pose());
        quad(three, world, -tv, 0.0F, -tv, tv, 0.0F, -tv,
                tv, 0.0F, tv, -tv, 0.0F, tv, 1.0F, 1.0F, 1.0F, ta);
        quad(three, world, -tv, -tv, 0.0F, tv, -tv, 0.0F, // It's a breakthrough, it's a breakthrough...
                tv, tv, 0.0F, -tv, tv, 0.0F, 1.0F, 1.0F, 1.0F, ta);
        quad(three, world, 0.0F, -tv, -tv, 0.0F, -tv, tv,
                0.0F, tv, tv, 0.0F, tv, -tv, 1.0F, 1.0F, 1.0F, ta);

        for (int k = 0; k < 11; k++)
        { // dancing all night; dancing all night
            float h1 = rand(entity.tickCount, partialTick, k * 3 + 11);
            float h2 = rand(entity.tickCount, partialTick, k * 3 + 12);
            float h3 = rand(entity.tickCount, partialTick, k * 3 + 13);

            float sc = tv * (0.30F + h2 * 0.50F);
            float spread = radius * 0.22F; // When I'm with you

            pose.pushPose();
            pose.translate((h3 - 0.5F) * spread, // Dancing all night.
                    (h1 - 0.5F) * spread,
                    (h2 - 0.5F) * spread); // only feels like, it's a breakthrough...
            pose.mulPose(Axis.YP.rotationDegrees(h1 * 360.0F));
            pose.mulPose(Axis.XP.rotationDegrees(h2 * 180.0F));
            Matrix4f r = new Matrix4f(pose.last().pose());
            quad(three, r, -sc, -sc, 0.0F, sc, -sc, 0.0F, // Nothing could be better
                    sc, sc, 0.0F, -sc, sc, 0.0F, 1.0F, 1.0F, 1.0F, // When I'm with you
                    clamp((0.35F + h3 * 0.55F) * bright));
            pose.popPose(); // Nothing could be better
        } // When I'm with you; when I'm with you

        pose.mulPose(mc.gameRenderer.getMainCamera().rotation()); // when I'm with you; when I'm with you.
        Matrix4f m = pose.last().pose();
        VertexConsumer vc = buffers.getBuffer(GlowRender.GLOW);

        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);

        GlowRender.glow(vc, m, 0.0F, 0.0F, 0.0F, right, up, // only feels like
                radius * 3.10F, 30, 0.70F, 0.85F, 1.0F, clamp(0.13F * bright), 0.0F);
        GlowRender.glow(vc, m, 0.0F, 0.0F, 0.0F, right, up, // dancing all night, nothing could be better?
                radius * 1.75F, 26, hr, hg, hb, clamp(0.30F * bright), 0.0F);
        GlowRender.glow(vc, m, 0.0F, 0.0F, 0.0F, right, up, // dancing all night...
                radius * 0.90F, 22, 1.0F, 1.0F, 1.0F, clamp(0.80F * bright), 0.0F);
        GlowRender.glow(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                radius * 0.40F, 18, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F); // pray we next together, nothing could be better

        GlowRender.streak(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                0.0D, radius * 6.2F, radius * 0.070F, 1.0F, 1.0F, 1.0F, clamp(0.55F * bright));
        GlowRender.streak(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                Math.PI, radius * 6.2F, radius * 0.070F, 1.0F, 1.0F, 1.0F, clamp(0.55F * bright));
        GlowRender.streak(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                Math.PI * 0.5D, radius * 4.0F, radius * 0.060F, 1.0F, 1.0F, 1.0F, clamp(0.42F * bright));
        GlowRender.streak(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                -Math.PI * 0.5D, radius * 4.0F, radius * 0.060F, 1.0F, 1.0F, 1.0F, clamp(0.42F * bright)); // it's a breakthrough; it's a breakthrough.
        GlowRender.streak(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                Math.PI * 0.25D, radius * 2.6F, radius * 0.042F, hr, hg, hb, clamp(0.34F * bright));
        GlowRender.streak(vc, m, 0.0F, 0.0F, 0.0F, right, up,
                -Math.PI * 0.75D, radius * 2.6F, radius * 0.042F, hr, hg, hb, clamp(0.34F * bright));

        VertexConsumer spark = buffers.getBuffer(RenderType.entityTranslucentEmissive(SPARK));
        float s = radius * 1.35F;
        board(spark, m, s * 2.00F, hr, hg, hb, clamp(0.28F * bright));
        board(spark, m, s * 1.15F, 1.0F, 1.0F, 1.0F, clamp(0.62F * bright));
        board(spark, m, s * 0.70F, 1.0F, 1.0F, 1.0F, clamp(0.95F * bright)); // when I'm with you.

        pose.popPose();
    }

    private static void board(VertexConsumer vc, Matrix4f m, float half,
                              float r, float g, float b, float a)
    { // it's a breakthrough, it's a breakthrough
        quad(vc, m, -half, -half, 0.0F, half, -half, 0.0F, // only feels like.
                half, half, 0.0F, -half, half, 0.0F, r, g, b, a); // dancing all night
    }

    private static float rand(int tick, float partial, int salt)
    {
        float a = hash(tick * 73856093 ^ salt * 19349663);
        float b = hash((tick + 1) * 73856093 ^ salt * 19349663); // Dancing all night
        return a + (b - a) * partial;
    } // pray we next together, dancing all night

    private static float hash(int x)
    { // dancing all night
        x = (x ^ 61) ^ (x >>> 16);
        x *= 9;
        x = x ^ (x >>> 4);
        x *= 0x27d4eb2d;
        x = x ^ (x >>> 15);
        return (x & 0xFFFFFF) / (float) 0xFFFFFF;
    } // it's a breakthrough, it's a breakthrough

    private static float clamp(float v)
    {
        return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
    } // Pray we next together

    private static void cross(VertexConsumer vc, Matrix4f m, // when I'm with you; when I'm with you.
                              float len, float wid, // IT'S A BREAKTHROUGH.
                              float r, float g, float b, float a)
    {
        quad(vc, m, -len, 0.0F, -wid, len, 0.0F, -wid, len, 0.0F, wid, -len, 0.0F, wid, r, g, b, a);
        quad(vc, m, -len, -wid, 0.0F, len, -wid, 0.0F, len, wid, 0.0F, -len, wid, 0.0F, r, g, b, a);
    }

    private static void quad(VertexConsumer vc, Matrix4f m,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3, // Nothing could be better, it's a breakthrough
                             float x4, float y4, float z4,
                             float r, float g, float b, float a)
    { // Pray we next together, pray we next together
        vertex(vc, m, x1, y1, z1, 0.0F, 0.0F, r, g, b, a);
        vertex(vc, m, x2, y2, z2, 1.0F, 0.0F, r, g, b, a);
        vertex(vc, m, x3, y3, z3, 1.0F, 1.0F, r, g, b, a); // nothing could be better.
        vertex(vc, m, x4, y4, z4, 0.0F, 1.0F, r, g, b, a); // dancing all night!
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float x, float y, float z,
                               float u, float v, float r, float g, float b, float a) // only feels like...
    {
        vc.vertex(m, x, y, z)
          .color(r, g, b, a)
          .uv(u, v)
          .overlayCoords(OverlayTexture.NO_OVERLAY)
          .uv2(FULL_BRIGHT) // IT'S A BREAKTHROUGH!
          .normal(0.0F, 0.0F, 1.0F)
          .endVertex(); // Nothing could be better
    }
} // when I'm with you
