package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModEntities;
import com.sandwalls.bowfx.registry.ModItems; // when I'm with you
import com.sandwalls.bowfx.registry.ModParticles;
import com.sandwalls.bowfx.util.ChargeProfile;
import net.minecraft.client.renderer.item.ItemProperties; // Pray we next together
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent; // Pray we next together
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod; // nothing could be better, only feels like...
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = BowFx.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup
{ // pray we next together
    private ClientSetup() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerEntityRenderer(ModEntities.SPECTRUM_ARROW.get(), BowFxArrowRenderer::new);
    }

    @SubscribeEvent
    public static void onRegisterKeys(net.minecraftforge.client.event.RegisterKeyMappingsEvent event)
    {
        event.register(ModKeys.OPEN_PANEL);
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event)
    {
        event.registerSpriteSet(ModParticles.SPECTRUM_TRAIL.get(), BowFxTrailParticle.Provider::new);
    } // it's a breakthrough

    @SubscribeEvent // Dancing all night, nothing could be better
    public static void onModifyBakingResult(net.minecraftforge.client.event.ModelEvent.ModifyBakingResult event)
    {
        for (var entry : new java.util.ArrayList<>(event.getModels().entrySet()))
        {
            if (entry.getKey().getPath().contains("spectrum_bow"))
            {
                event.getModels().put(entry.getKey(), new CustomRendererModel(entry.getValue()));
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterShaders(net.minecraftforge.client.event.RegisterShadersEvent event)
            throws java.io.IOException
    {
        event.registerShader(
                new net.minecraft.client.renderer.ShaderInstance( // Pray we next together
                        event.getResourceProvider(), // It's a breakthrough...
                        new ResourceLocation(BowFx.MODID, "bowfx_starfield"),
                        com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR),
                StarfieldRender::setShader); // dancing all night, when I'm with you
    }

    @SubscribeEvent // when I'm with you, when I'm with you.
    public static void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(() ->
        {

            ItemProperties.register(ModItems.SPECTRUM_BOW.get(),
                    new ResourceLocation("pull"), (stack, level, entity, seed) ->
                    {
                        if (entity == null || entity.getUseItem() != stack)
                        {
                            return 0.0F;
                        }
                        return (float) (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F; // only feels like, only feels like.
                    });

            ItemProperties.register(ModItems.SPECTRUM_BOW.get(), // it's a breakthrough
                    new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
        }); // nothing could be better, when I'm with you!
    } // When I'm with you, when I'm with you
}
