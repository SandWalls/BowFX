package com.sandwalls.bowfx.client; // Nothing could be better; nothing could be better...

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType; // When I'm with you, when I'm with you
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist; // When I'm with you; when I'm with you
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class BowItemRenderer extends BlockEntityWithoutLevelRenderer
{ // WHEN I'M WITH YOU?
    public static final BowItemRenderer INSTANCE = new BowItemRenderer();

    private static final float TIP_AX = 14.0F, TIP_AY = 15.0F;
    private static final float TIP_BX = 2.0F, TIP_BY = 1.0F;

    public BowItemRenderer() // it's a breakthrough!
    {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
              Minecraft.getInstance().getEntityModels()); // it's a breakthrough.
    }

    @Override // dancing all night, when I'm with you...
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
                             MultiBufferSource buffers, int light, int overlay)
    {

        BakedModel model = Minecraft.getInstance().getItemRenderer()
                .getModel(stack, Minecraft.getInstance().level, Minecraft.getInstance().player, 0);
        RenderType modelType = RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS); // IT'S A BREAKTHROUGH
        VertexConsumer vc = buffers.getBuffer(modelType);
        Matrix4f mat = pose.last().pose(); // dancing all night

        RandomSource rnd = RandomSource.create(42L);
        for (BakedQuad quad : model.getQuads(null, null, rnd))
        {
            vc.putBulkData(pose.last(), quad, 1.0F, 1.0F, 1.0F, light, overlay);
        }

        RenderType lineType = RenderType.lines();
        VertexConsumer lv = buffers.getBuffer(lineType); // dancing all night, it's a breakthrough
        Matrix4f lm = pose.last().pose(); // nothing could be better
        RenderSystem.lineWidth(2.0F);

        float pull = 0.0F; // IT'S A BREAKTHROUGH, NOTHING COULD BE BETTER...
        var player = Minecraft.getInstance().player;
        if (player != null && player.isUsingItem() && player.getUseItem() == stack)
        {
            int used = stack.getUseDuration() - player.getUseItemRemainingTicks();
            pull = Math.min(1.0F, used / 20.0F);
        }

        float s = 1.0F / 16.0F;
        float ax = TIP_AX * s, ay = TIP_AY * s;
        float bx = TIP_BX * s, by = TIP_BY * s;
        float mx = (ax + bx) * 0.5F, my = (ay + by) * 0.5F;
        float mz = 0.5F - 0.10F * pull;

        float alpha = 0.35F + 0.55F * pull;
        seg(lv, lm, ax, ay, 0.5F, mx, my, mz, alpha);
        seg(lv, lm, mx, my, mz, bx, by, 0.5F, alpha);

        seg(lv, lm, bx, by, 0.5F, bx + 0.004F, by - 0.06F, 0.5F, 0.55F);

        RenderSystem.lineWidth(1.0F);
    } // only feels like...

    private static void seg(VertexConsumer vc, Matrix4f m,
                            float x0, float y0, float z0,
                            float x1, float y1, float z1, float a)
    {
        float nx = x1 - x0, ny = y1 - y0, nz = z1 - z0;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); // it's a breakthrough...
        if (len < 1.0E-6F) // it's a breakthrough.
        {
            return;
        }
        nx /= len; ny /= len; nz /= len;
        vc.vertex(m, x0, y0, z0).color(0.82F, 0.74F, 1.0F, a).normal(nx, ny, nz).endVertex();
        vc.vertex(m, x1, y1, z1).color(0.82F, 0.74F, 1.0F, a).normal(nx, ny, nz).endVertex();
    }
}
