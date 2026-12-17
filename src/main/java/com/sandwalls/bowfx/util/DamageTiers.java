package com.sandwalls.bowfx.util;

import com.sandwalls.bowfx.data.DamageTier;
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
        {
            return;
        }

        DamageTier tier = TierData.get(level).tier();
        DamageSource viaArrow = ModDamageTypes.source(level, arrow, owner);

        living.invulnerableTime = 0;
        living.hurt(viaArrow, BASE_DAMAGE);

        if (owner != null && tier.atLeast(DamageTier.OVERFLOW))
        {
            double range = Math.min(48.0D, 6.0D + power / 400.0D);
            net.minecraft.world.phys.AABB box = owner.getBoundingBox().inflate(range);
            for (Entity e : level.getEntities(owner, box))
            {
                if (e == owner || e == arrow || e instanceof net.minecraft.world.entity.player.Player)
                {
                    continue;
                }
                if (!(e instanceof LivingEntity))
                {
                    continue;
                }
                Vec3 dir = e.position().subtract(owner.position()).normalize();
                double strength = 4.0D + range * 0.35D;
                e.push(dir.x * strength, 0.45D + strength * 0.06D, dir.z * strength);
                e.hurtMarked = true;
            }
        }

        if (tier.atLeast(DamageTier.OVERFLOW))
        {

            float scale = (float) Math.max(1.0D, power / 10000.0D);
            float want = BASE_DAMAGE * scale;

            float before = living.getHealth();
            living.invulnerableTime = 0;
            living.hurt(viaArrow, want);
            float lost = Math.max(0.0F, before - living.getHealth());

            if (living.isAlive() && lost + 1.0F < want)
            {
                float remain = want - lost;
                living.invulnerableTime = 0;
                living.setHealth(Math.max(0.0F, living.getHealth() - remain));
            }

            living.invulnerableTime = 0;
            living.hurt(level.damageSources().explosion(arrow, owner), want);
        }

        if (!tier.atLeast(DamageTier.COMPOSITE))
        {
            return;
        }

        if (living.isAlive())
        {
            living.setHealth(0.0F);
        }
        if (living.isAlive())
        {
            living.kill();
        }
        if (living.isAlive())
        {
            living.die(viaArrow);
        }

        if (!tier.atLeast(DamageTier.PURGE))
        {
            return;
        }

        if (!living.isRemoved())
        {
            EraseUtil.erase(living);
        }

        if (!tier.atLeast(DamageTier.SUPREME))
        {
            return;
        }

        if (owner != null)
        {
            living.invulnerableTime = 0;
            living.hurt(ModDamageTypes.source(level, owner, owner), Float.MAX_VALUE);
        }
        if (living.isAlive())
        {
            living.setHealth(0.0F);
        }
        if (living.isAlive())
        {
            living.kill();
        }
        if (!living.isRemoved())
        {
            EraseUtil.erase(living);
        }
    }
}
