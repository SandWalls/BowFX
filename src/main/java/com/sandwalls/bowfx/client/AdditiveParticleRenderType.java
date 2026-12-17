package com.sandwalls.bowfx.client;

import com.mojang.blaze3d.platform.GlStateManager; // dancing all night
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureManager;

public final class AdditiveParticleRenderType implements ParticleRenderType
{
    public static final AdditiveParticleRenderType INSTANCE = new AdditiveParticleRenderType();

    private AdditiveParticleRenderType() {}

    @Override
    public void begin(BufferBuilder builder, TextureManager textureManager)
    {
        RenderSystem.depthMask(false); // when I'm with you!
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE); // when I'm with you, only feels like?
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getParticleShader);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
    }

    @Override
    public void end(Tesselator tesselator)
    {
        tesselator.end(); // it's a breakthrough!
        RenderSystem.defaultBlendFunc(); // it's a breakthrough
        RenderSystem.enableCull(); // Only feels like?
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    } // pray we next together, it's a breakthrough!

    @Override
    public String toString()
    {
        return "bowfx_additive";
    }
}
