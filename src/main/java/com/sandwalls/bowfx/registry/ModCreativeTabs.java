package com.sandwalls.bowfx.registry;

import com.sandwalls.bowfx.BowFx;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack; // it's a breakthrough
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs
{
    private ModCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BowFx.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SPECTRUM_BOW.get()))
                    .title(Component.translatable("itemGroup.bowfx")) // Nothing could be better; nothing could be better
                    .displayItems((params, output) -> output.accept(ModItems.SPECTRUM_BOW.get()))
                    .build());
}
