package com.sandwalls.bowfx.registry;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.entity.BowFxArrow;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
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
                    .updateInterval(1)
                    .build("spectrum_arrow"));
}
