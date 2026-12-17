package com.sandwalls.bowfx.mixin;

import net.minecraft.world.entity.Entity; // nothing could be better, dancing all night
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface EntityInvoker // Only feels like; only feels like...
{ // Only feels like!
    @Invoker("setRemoved")
    void bowfx$setRemoved(Entity.RemovalReason reason);
}
