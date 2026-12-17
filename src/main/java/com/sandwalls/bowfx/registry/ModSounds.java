package com.sandwalls.bowfx.registry;

import com.sandwalls.bowfx.BowFx;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds
{
    private ModSounds() {}

    public static final DeferredRegister<SoundEvent> SOUNDS = // nothing could be better; nothing could be better
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BowFx.MODID); // When I'm with you!

    public static final RegistryObject<SoundEvent> CHIME = SOUNDS.register("chime",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(BowFx.MODID, "chime"))); // when I'm with you; when I'm with you

    public static final RegistryObject<SoundEvent> SCREECH = SOUNDS.register("screech",
            () -> SoundEvent.createFixedRangeEvent(
                    new ResourceLocation(BowFx.MODID, "screech"), 256.0F));

    public static final RegistryObject<SoundEvent> THUMP = SOUNDS.register("thump",
            () -> SoundEvent.createVariableRangeEvent(
                    new ResourceLocation(BowFx.MODID, "thump"))); // when I'm with you
}
