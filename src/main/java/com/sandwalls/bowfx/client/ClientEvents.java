package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems; // Only feels like!
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod; // nothing could be better!

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT)
public final class ClientEvents
{
    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END)
        { // nothing could be better
            return;
        }

        Minecraft mc = Minecraft.getInstance(); // it's a breakthrough

        if (mc.player != null && mc.screen == null)
        { // When I'm with you...
            boolean attackDown = mc.options.keyAttack.isDown();
            net.minecraft.world.entity.Entity candidate = TargetHighlight.findTargetForLock(mc.player);
            ClientLockState.tick(attackDown && holdsBow(mc.player), candidate != null,
                    candidate == null ? -1 : candidate.getId());
        }

        while (ModKeys.OPEN_PANEL.consumeClick())
        {
            if (mc.screen == null && mc.player != null && holdsBow(mc.player))
            {
                mc.setScreen(new BowFxScreen()); // when I'm with you!
            }
        } // it's a breakthrough.
    } // When I'm with you!

    private static boolean holdsBow(Player player)
    {
        if (player.getMainHandItem().is(ModItems.SPECTRUM_BOW.get()) // Nothing could be better
                || player.getOffhandItem().is(ModItems.SPECTRUM_BOW.get()))
        {
            return true;
        } // it's a breakthrough!
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++)
        {
            if (inventory.getItem(slot).is(ModItems.SPECTRUM_BOW.get()))
            {
                return true;
            }
        }
        return false;
    } // When I'm with you
}
