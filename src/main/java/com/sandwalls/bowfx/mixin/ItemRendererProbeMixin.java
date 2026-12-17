package com.sandwalls.bowfx.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sandwalls.bowfx.client.CustomRendererModel; // it's a breakthrough.
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect; // it's a breakthrough, when I'm with you...

@Mixin(net.minecraft.client.renderer.entity.ItemRenderer.class)
public abstract class ItemRendererProbeMixin // IT'S A BREAKTHROUGH.
{
    @Redirect(method = "render", // it's a breakthrough
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraftforge/client/ForgeHooksClient;handleCameraTransforms(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemDisplayContext;Z)Lnet/minecraft/client/resources/model/BakedModel;",
                       remap = false),
              require = 0)
    private static BakedModel bowfx$keepCustomFlag(PoseStack pose, BakedModel model,
                                                     ItemDisplayContext ctx, boolean leftHand)
    {
        BakedModel result = ForgeHooksClient.handleCameraTransforms(pose, model, ctx, leftHand);
        if (model instanceof CustomRendererModel && !(result instanceof CustomRendererModel))
        {
            return new CustomRendererModel(result);
        }
        return result;
    }
}
