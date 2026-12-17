package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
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
    private static RenderType type;
    private static final Matrix3f ROT = new Matrix3f();

    public static void setShader(ShaderInstance s)
    {
        shader = s;
        type = null;
    }

    public static ShaderInstance shader()
    {
        return shader;
    }

    public static void updateUniforms()
    {
        if (shader == null)
        {
            return;
        }
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        ROT.set(cam.rotation().conjugate());
        try
        {
            shader.safeGetUniform("ViewRot").set(ROT);
        }
        catch (Exception ignored)
        {
        }
    }

    public static RenderType type()
    {
        if (shader == null)
        {
            return null;
        }
        if (type == null)
        {
            type = create();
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
                }, () -> {
                    RenderSystem.depthMask(true);
                    RenderSystem.disableBlend();
                });

        return RenderType.create(
                "bowfx_starfield",
                DefaultVertexFormat.POSITION_COLOR,
                VertexFormat.Mode.QUADS,
                256,
                false,
                true,
                RenderType.CompositeState.builder()
                        .setShaderState(new RenderStateShard.ShaderStateShard(StarfieldRender::shader))
                        .setTextureState(new RenderStateShard.TextureStateShard(STAR_TEXTURE, false, false))
                        .setTransparencyState(translucent)
                        .setCullState(new RenderStateShard.CullStateShard(false))
                        .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                        .setLightmapState(new RenderStateShard.LightmapStateShard(false))
                        .setOverlayState(new RenderStateShard.OverlayStateShard(false))
                        .createCompositeState(false));
    }
}
