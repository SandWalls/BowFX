package com.sandwalls.bowfx.registry;

import com.sandwalls.bowfx.BowFx;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class ModDamageTypes
{
    private ModDamageTypes() {}

    public static final ResourceKey<DamageType> FX = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            new ResourceLocation(BowFx.MODID, "bowfx"));

    public static DamageSource source(Level level, Entity directEntity, Entity causingEntity)
    {
        Registry<DamageType> registry = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE);
        return new DamageSource(registry.getHolderOrThrow(FX), directEntity, causingEntity);
    }
}
