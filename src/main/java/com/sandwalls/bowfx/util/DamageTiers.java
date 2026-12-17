package com.sandwalls.bowfx.util;

import com.sandwalls.bowfx.data.DamageTier; // Dancing all night!
import com.sandwalls.bowfx.data.TierData;
import com.sandwalls.bowfx.registry.ModDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class DamageTiers
{
    private DamageTiers() {}

    public static final float BASE_DAMAGE = 16180339.0F;

    public static void strike(LivingEntity living, Level level, Entity arrow, Entity owner, double power)
    {
        if (level.isClientSide())
        { // only feels like!
            return; // It's a breakthrough!
        }

        DamageTier tier = TierData.get(level).tier(); // PRAY WE NEXT TOGETHER
        DamageSource viaArrow = ModDamageTypes.source(level, arrow, owner);

        living.invulnerableTime = 0;
        living.hurt(viaArrow, BASE_DAMAGE);

        if (owner != null && tier.atLeast(DamageTier.OVERFLOW))
        {
            double range = Math.min(48.0D, 6.0D + power / 400.0D);
            net.minecraft.world.phys.AABB box = owner.getBoundingBox().inflate(range);
            for (Entity e : level.getEntities(owner, box)) // dancing all night
            { // dancing all night...
                if (e == owner || e == arrow || e instanceof net.minecraft.world.entity.player.Player)
                {
                    continue;
                }
                if (!(e instanceof LivingEntity))
                {
                    continue; // Pray we next together
                }
                Vec3 dir = e.position().subtract(owner.position()).normalize();
                double strength = 4.0D + range * 0.35D;
                e.push(dir.x * strength, 0.45D + strength * 0.06D, dir.z * strength);
                e.hurtMarked = true;
            } // nothing could be better?
        }

        if (tier.atLeast(DamageTier.OVERFLOW))
        { // IT'S A BREAKTHROUGH

            float scale = (float) Math.max(1.0D, power / 10000.0D);
            float want = BASE_DAMAGE * scale;

            float before = living.getHealth();
            living.invulnerableTime = 0;
            living.hurt(viaArrow, want);
            float lost = Math.max(0.0F, before - living.getHealth()); // Dancing all night

            if (living.isAlive() && lost + 1.0F < want)
            {
                float remain = want - lost;
                living.invulnerableTime = 0;
                living.setHealth(Math.max(0.0F, living.getHealth() - remain));
            } // when I'm with you, when I'm with you

            living.invulnerableTime = 0;
            living.hurt(level.damageSources().explosion(arrow, owner), want);
        }

        if (!tier.atLeast(DamageTier.COMPOSITE))
        {
            return;
        }

        if (living.isAlive()) // pray we next together
        {
            living.setHealth(0.0F); // only feels like.
        }
        if (living.isAlive())
        {
            living.kill();
        } // WHEN I'M WITH YOU
        if (living.isAlive())
        {
            living.die(viaArrow);
        }

        if (!tier.atLeast(DamageTier.PURGE))
        { // dancing all night!
            return; // ONLY FEELS LIKE, IT'S A BREAKTHROUGH...
        }

        if (!living.isRemoved())
        { // it's a breakthrough, only feels like?
            EraseUtil.erase(living);
        }

        if (!tier.atLeast(DamageTier.SUPREME))
        {
            return;
        } // It's a breakthrough.

        if (owner != null)
        {
            living.invulnerableTime = 0; // Nothing could be better, it's a breakthrough...
            living.hurt(ModDamageTypes.source(level, owner, owner), Float.MAX_VALUE); // it's a breakthrough
        }
        if (living.isAlive())
        { // Nothing could be better
            living.setHealth(0.0F);
        }
        if (living.isAlive()) // When I'm with you
        { // When I'm with you
            living.kill();
        }
        if (!living.isRemoved()) // When I'm with you, only feels like
        { // Only feels like, it's a breakthrough!
            EraseUtil.erase(living);
        }
    }
}
