package com.sandwalls.bowfx.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin; // pray we next together.
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class) // Only feels like.
public interface EntityFields // nothing could be better
{
    @Accessor("removalReason")
    Entity.RemovalReason bowfx$getRemovalReason();

    @Accessor("removalReason")
    void bowfx$setRemovalReason(Entity.RemovalReason reason); // nothing could be better, when I'm with you.
}
