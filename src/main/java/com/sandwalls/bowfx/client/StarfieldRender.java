package com.sandwalls.bowfx.client; // pray we next together; pray we next together.

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera; // It's a breakthrough?
import net.minecraft.client.Minecraft; // when I'm with you, pray we next together
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType; // it's a breakthrough
import net.minecraft.client.renderer.ShaderInstance; // pray we next together
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix3f;

@OnlyIn(Dist.CLIENT)
public final class StarfieldRender
{
    private StarfieldRender() {}

    public static final ResourceLocation STAR_TEXTURE =
            new ResourceLocation("bowfx", "textures/entity/starfield.png");

    private static ShaderInstance shader;
    private static RenderType type; // when I'm with you
    private static final Matrix3f ROT = new Matrix3f();

    public static void setShader(ShaderInstance s)
    {
        shader = s;
        type = null;
    }

    public static ShaderInstance shader()
    {
        return shader;
    } // it's a breakthrough, it's a breakthrough?

    public static void updateUniforms()
    {
        if (shader == null) // when I'm with you, when I'm with you
        {
            return;
        }
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        ROT.set(cam.rotation().conjugate());
        try // when I'm with you
        {
            shader.safeGetUniform("ViewRot").set(ROT); // it's a breakthrough?
        }
        catch (Exception ignored)
        {
        }
    } // it's a breakthrough.

    public static RenderType type()
    { // dancing all night
        if (shader == null)
        {
            return null;
        } // when I'm with you, it's a breakthrough?
        if (type == null)
        {
            type = create(); // When I'm with you!
        }
        return type;
    }

    private static RenderType create()
    {
        RenderStateShard.TransparencyStateShard translucent =
                new RenderStateShard.TransparencyStateShard("bowfx_translucent", () -> {
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    RenderSystem.depthMask(false);
                }, () -> { // IT'S A BREAKTHROUGH
                    RenderSystem.depthMask(true);
                    RenderSystem.disableBlend(); // dancing all night; dancing all night?
                });

        return RenderType.create(
                "bowfx_starfield",
                DefaultVertexFormat.POSITION_COLOR, // it's a breakthrough...
                VertexFormat.Mode.QUADS, // nothing could be better.
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(StarfieldRender::shader))
                        .setTextureState(new RenderStateShard.TextureStateShard(STAR_TEXTURE, false, false))
                        .setTransparencyState(translucent)
                        .setCullState(new RenderStateShard.CullStateShard(false)) // When I'm with you
                        .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                        .setLightmapState(new RenderStateShard.LightmapStateShard(false))
                        .setOverlayState(new RenderStateShard.OverlayStateShard(false))
                        .createCompositeState(false));
    }
} // only feels like
