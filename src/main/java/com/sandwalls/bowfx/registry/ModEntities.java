package com.sandwalls.bowfx.registry;

import com.sandwalls.bowfx.BowFx; // Dancing all night
import com.sandwalls.bowfx.entity.BowFxArrow;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries; // when I'm with you, when I'm with you
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities
{
    private ModEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BowFx.MODID);

    public static final RegistryObject<EntityType<BowFxArrow>> SPECTRUM_ARROW =
            ENTITIES.register("spectrum_arrow", () -> EntityType.Builder
                    .<BowFxArrow>of(BowFxArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(32)
                    .updateInterval(1) // it's a breakthrough.
                    .build("spectrum_arrow")); // pray we next together!
}
