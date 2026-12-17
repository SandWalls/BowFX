package com.sandwalls.bowfx.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityFields
{
    @Accessor("removalReason")
    Entity.RemovalReason bowfx$getRemovalReason();

    @Accessor("removalReason")
    void bowfx$setRemovalReason(Entity.RemovalReason reason);
}
