package com.sandwalls.bowfx.registry;

import com.mojang.serialization.Codec;
import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.particle.TrailParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles
{
    private ModParticles() {}

    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, BowFx.MODID);

    public static final RegistryObject<ParticleType<TrailParticleOptions>> SPECTRUM_TRAIL =
            PARTICLES.register("spectrum_trail", () -> new ParticleType<>(false, TrailParticleOptions.DESERIALIZER)
            {
                @Override
                public Codec<TrailParticleOptions> codec()
                {
                    return TrailParticleOptions.CODEC;
                }
            });
}
