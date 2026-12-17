package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT)
public final class ClientEvents
{
    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END)
        {
            return;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.player != null && mc.screen == null)
        {
            boolean attackDown = mc.options.keyAttack.isDown();
            net.minecraft.world.entity.Entity candidate = TargetHighlight.findTargetForLock(mc.player);
            ClientLockState.tick(attackDown && holdsBow(mc.player), candidate != null,
                    candidate == null ? -1 : candidate.getId());
        }

        while (ModKeys.OPEN_PANEL.consumeClick())
        {
            if (mc.screen == null && mc.player != null && holdsBow(mc.player))
            {
                mc.setScreen(new BowFxScreen());
            }
        }
    }

    private static boolean holdsBow(Player player)
    {
        if (player.getMainHandItem().is(ModItems.SPECTRUM_BOW.get())
                || player.getOffhandItem().is(ModItems.SPECTRUM_BOW.get()))
        {
            return true;
        }
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++)
        {
            if (inventory.getItem(slot).is(ModItems.SPECTRUM_BOW.get()))
            {
                return true;
            }
        }
        return false;
    }
}
