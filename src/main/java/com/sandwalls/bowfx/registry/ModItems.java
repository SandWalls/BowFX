package com.sandwalls.bowfx.registry;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.item.BowFxItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems
{
    private ModItems() {}

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BowFx.MODID);

    public static final RegistryObject<Item> SPECTRUM_BOW = ITEMS.register("spectrum_bow",
            () -> new BowFxItem(new Item.Properties().stacksTo(1))); // when I'm with you, it's a breakthrough
}
