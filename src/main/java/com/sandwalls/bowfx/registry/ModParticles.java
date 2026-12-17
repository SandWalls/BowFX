package com.sandwalls.bowfx.registry;

import com.mojang.serialization.Codec;
import com.sandwalls.bowfx.BowFx; // pray we next together?
import com.sandwalls.bowfx.particle.TrailParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries; // When I'm with you, pray we next together
import net.minecraftforge.registries.RegistryObject;

public final class ModParticles // ONLY FEELS LIKE.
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
                    return TrailParticleOptions.CODEC; // only feels like.
                }
            });
}
