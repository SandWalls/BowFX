package com.sandwalls.bowfx.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.sandwalls.bowfx.registry.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class TrailParticleOptions implements ParticleOptions
{
    public static final Codec<TrailParticleOptions> CODEC =
            Codec.unit(new TrailParticleOptions(1.0F, 1.0F, 1.0F, 100, 0.6F, 0.0F));

    public static final ParticleOptions.Deserializer<TrailParticleOptions> DESERIALIZER =
            new ParticleOptions.Deserializer<TrailParticleOptions>()
            {
                @Override
                public TrailParticleOptions fromCommand(ParticleType<TrailParticleOptions> type, StringReader reader)
                {
                    return new TrailParticleOptions(1.0F, 1.0F, 1.0F, 100, 0.6F, 0.0F);
                }

                @Override
                public TrailParticleOptions fromNetwork(ParticleType<TrailParticleOptions> type, FriendlyByteBuf buffer)
                {
                    return new TrailParticleOptions(
                            buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                            buffer.readVarInt(), buffer.readFloat(), buffer.readFloat());
                }
            };

    private final float red;
    private final float green;
    private final float blue;
    private final int lifetime;

    private final float alpha;

    private final float fall;

    public TrailParticleOptions(float red, float green, float blue, int lifetime, float alpha, float fall)
    {
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.lifetime = lifetime;
        this.alpha = alpha;
        this.fall = fall;
    }

    public float red() { return this.red; }
    public float green() { return this.green; }
    public float blue() { return this.blue; }
    public int lifetime() { return this.lifetime; }
    public float alpha() { return this.alpha; }
    public float fall() { return this.fall; }

    @Override
    public ParticleType<?> getType()
    {
        return ModParticles.SPECTRUM_TRAIL.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer)
    {
        buffer.writeFloat(this.red);
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeVarInt(this.lifetime);
        buffer.writeFloat(this.alpha);
        buffer.writeFloat(this.fall);
    }

    @Override
    public String writeToString()
    {
        return "spectrum_trail";
    }
}
