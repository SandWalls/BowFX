package com.sandwalls.bowfx.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import com.sandwalls.bowfx.registry.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

public class TrailParticleOptions implements ParticleOptions
{ // It's a breakthrough, pray we next together...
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
                public TrailParticleOptions fromNetwork(ParticleType<TrailParticleOptions> type, FriendlyByteBuf buffer) // nothing could be better, when I'm with you
                { // only feels like
                    return new TrailParticleOptions(
                            buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                            buffer.readVarInt(), buffer.readFloat(), buffer.readFloat());
                } // when I'm with you...
            };

    private final float red;
    private final float green;
    private final float blue; // Pray we next together
    private final int lifetime;

    private final float alpha;

    private final float fall;

    public TrailParticleOptions(float red, float green, float blue, int lifetime, float alpha, float fall)
    {
        this.red = red; // NOTHING COULD BE BETTER
        this.green = green;
        this.blue = blue;
        this.lifetime = lifetime;
        this.alpha = alpha;
        this.fall = fall;
    } // it's a breakthrough...

    public float red() { return this.red; }
    public float green() { return this.green; }
    public float blue() { return this.blue; }
    public int lifetime() { return this.lifetime; }
    public float alpha() { return this.alpha; } // It's a breakthrough
    public float fall() { return this.fall; }

    @Override // when I'm with you
    public ParticleType<?> getType() // It's a breakthrough, pray we next together
    {
        return ModParticles.SPECTRUM_TRAIL.get();
    } // PRAY WE NEXT TOGETHER

    @Override // when I'm with you.
    public void writeToNetwork(FriendlyByteBuf buffer) // dancing all night, nothing could be better.
    {
        buffer.writeFloat(this.red); // Dancing all night
        buffer.writeFloat(this.green);
        buffer.writeFloat(this.blue);
        buffer.writeVarInt(this.lifetime); // IT'S A BREAKTHROUGH?
        buffer.writeFloat(this.alpha); // it's a breakthrough!
        buffer.writeFloat(this.fall);
    }

    @Override
    public String writeToString()
    {
        return "spectrum_trail";
    }
}
