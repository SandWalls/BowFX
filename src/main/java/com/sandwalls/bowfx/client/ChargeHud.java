package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.util.ChargeProfile;
import com.sandwalls.bowfx.util.RainbowGradient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT)
public final class ChargeHud
{
    private ChargeHud() {}

    private static final int BOTTOM_OFFSET = 72;

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event)
    {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui)
        {
            return;
        }

        ItemStack use = player.getUseItem();
        if (!use.is(ModItems.SPECTRUM_BOW.get()))
        {
            return;
        }

        int charge = use.getUseDuration() - player.getUseItemRemainingTicks();
        if (charge <= 0)
        {
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        boolean over = ChargeProfile.inOvercharge(charge);

        String text;
        int color;
        if (charge < ChargeProfile.WARMUP_TICKS)
        {
            text = "DEFAULT";
            color = 0xFFB9C8D8;
        }
        else if (over)
        {
            text = "10000+" + Math.round(ChargeProfile.overchargeBonus(charge));
            if (ChargeProfile.atOverchargeCap(charge))
            {
                text = text + " MAX";
            }
            float phase = (player.tickCount % 120) / 120.0F;
            color = 0xFF000000 | RainbowGradient.dream(phase);
        }
        else
        {
            text = String.valueOf(Math.round(ChargeProfile.rangeFor(charge)));
            float phase = (player.tickCount % 90) / 90.0F;
            color = 0xFF000000 | RainbowGradient.charge(phase);
        }

        int w = mc.font.width(text);
        int x = (g.guiWidth() - w) / 2;
        int y = g.guiHeight() - BOTTOM_OFFSET;

        if (over)
        {
            int glow = 0x60000000 | (color & 0xFFFFFF);
            g.drawString(mc.font, text, x - 1, y, glow, false);
            g.drawString(mc.font, text, x + 1, y, glow, false);
            g.drawString(mc.font, text, x, y - 1, glow, false);
            g.drawString(mc.font, text, x, y + 1, glow, false);
        }

        g.drawString(mc.font, text, x + 1, y + 1, 0xA0000000, false);
        g.drawString(mc.font, text, x, y, color, false);
    }
}
