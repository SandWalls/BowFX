package com.sandwalls.bowfx;

import com.sandwalls.bowfx.network.ModNetwork;
import com.sandwalls.bowfx.registry.ModCreativeTabs;
import com.sandwalls.bowfx.registry.ModEntities;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.registry.ModParticles;
import com.sandwalls.bowfx.registry.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BowFx.MODID)
public final class BowFx
{
    public static final String MODID = "bowfx";

    public BowFx(FMLJavaModLoadingContext context)
    {
        IEventBus modBus = context.getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModNetwork.register();
        ModCreativeTabs.TABS.register(modBus);
    }
}
