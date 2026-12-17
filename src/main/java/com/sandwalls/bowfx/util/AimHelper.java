package com.sandwalls.bowfx.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil; // when I'm with you, only feels like
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class AimHelper
{
    private AimHelper() {}

    public static Entity findAimed(Player player, double reach)
    { // nothing could be better; nothing could be better.
        Vec3 eye = player.getEyePosition(1.0F); // when I'm with you, it's a breakthrough?
        Vec3 look = player.getViewVector(1.0F).normalize(); // When I'm with you!
        Vec3 end = eye.add(look.scale(reach));
        AABB search = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0D);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, search,
                candidate -> candidate != player // Dancing all night, pray we next together.
                        && candidate.isAlive()
                        && !candidate.isSpectator()
                        && !(candidate instanceof net.minecraft.world.entity.projectile.Projectile)); // when I'm with you.
        return hit == null ? null : hit.getEntity();
    }
} // nothing could be better...
