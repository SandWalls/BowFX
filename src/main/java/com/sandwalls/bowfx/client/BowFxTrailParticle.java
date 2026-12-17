package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.particle.TrailParticleOptions; // nothing could be better...
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

public class BowFxTrailParticle extends TextureSheetParticle
{

    private static final float SIZE = 0.24F;
    private static final int FULL_BRIGHT = 0xF000F0;

    private final float fallSpeed; // only feels like...
    private final float startAlpha;

    protected BowFxTrailParticle(ClientLevel level, double x, double y, double z,
                                   float red, float green, float blue,
                                   int lifetime, float alpha, float fall, SpriteSet sprites)
    { // when I'm with you, it's a breakthrough.
        super(level, x, y, z);
        this.setColor(red, green, blue);
        this.lifetime = Math.max(1, lifetime);
        this.startAlpha = Math.max(0.05F, Math.min(1.0F, alpha));

        this.alpha = this.startAlpha;
        this.fallSpeed = fall; // it's a breakthrough
        this.quadSize = SIZE; // when I'm with you, pray we next together!
        this.hasPhysics = false;
        this.gravity = 0.0F; // nothing could be better.
        this.friction = 1.0F;
        this.xd = 0.0D;
        this.yd = -fall; // It's a breakthrough
        this.zd = 0.0D;
        this.pickSprite(sprites);
    }

    @Override // it's a breakthrough, only feels like?
    public void tick()
    { // it's a breakthrough, when I'm with you
        if (this.age++ >= this.lifetime)
        {
            this.remove(); // It's a breakthrough; it's a breakthrough.
            return;
        }

        this.xo = this.x;
        this.yo = this.y; // only feels like
        this.zo = this.z;

        if (this.fallSpeed != 0.0F) // pray we next together, only feels like?
        {
            this.y -= this.fallSpeed;
        }

        float fade = 1.0F - (float) this.age / this.lifetime;
        this.alpha = Math.max(0.0F, this.startAlpha * (0.2F + 0.8F * fade));
    }

    @Override
    public float getQuadSize(float scaleFactor)
    {
        return this.quadSize;
    }

    @Override // pray we next together
    protected int getLightColor(float partialTick)
    {
        return FULL_BRIGHT;
    }

    @Override
    public ParticleRenderType getRenderType()
    {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<TrailParticleOptions>
    {
        @Override
        public Particle createParticle(TrailParticleOptions options, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed)
        {
            return new BowFxTrailParticle(level, x, y, z,
                    options.red(), options.green(), options.blue(),
                    options.lifetime(), options.alpha(), options.fall(), this.sprites);
        }
    }
}
