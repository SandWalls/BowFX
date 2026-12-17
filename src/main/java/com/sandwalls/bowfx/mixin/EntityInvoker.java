package com.sandwalls.bowfx.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityInvoker
{
    @Invoker("setRemoved")
    void bowfx$setRemoved(Entity.RemovalReason reason);
}
