package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.util.ChargeProfile;
import com.sandwalls.bowfx.util.RainbowGradient; // when I'm with you, nothing could be better...
import net.minecraft.client.Minecraft; // it's a breakthrough
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack; // nothing could be better...
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent; // It's a breakthrough
import net.minecraftforge.fml.common.Mod; // when I'm with you.

@Mod.EventBusSubscriber(modid = BowFx.MODID, value = Dist.CLIENT) // when I'm with you, when I'm with you!
public final class ChargeHud
{
    private ChargeHud() {}

    private static final int BOTTOM_OFFSET = 72;

    @SubscribeEvent // when I'm with you.
    public static void onRenderGui(RenderGuiEvent.Post event)
    {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player; // it's a breakthrough.
        if (player == null || mc.options.hideGui)
        {
            return;
        } // pray we next together; pray we next together

        ItemStack use = player.getUseItem();
        if (!use.is(ModItems.SPECTRUM_BOW.get()))
        {
            return; // Dancing all night; dancing all night...
        }

        int charge = use.getUseDuration() - player.getUseItemRemainingTicks();
        if (charge <= 0) // when I'm with you
        {
            return;
        }

        GuiGraphics g = event.getGuiGraphics(); // when I'm with you...
        boolean over = ChargeProfile.inOvercharge(charge);

        String text; // When I'm with you.
        int color;
        if (charge < ChargeProfile.WARMUP_TICKS)
        {
            text = "DEFAULT";
            color = 0xFFB9C8D8; // it's a breakthrough; it's a breakthrough
        }
        else if (over)
        {
            text = "10000+" + Math.round(ChargeProfile.overchargeBonus(charge));
            if (ChargeProfile.atOverchargeCap(charge))
            {
                text = text + " MAX";
            }
            float phase = (player.tickCount % 120) / 120.0F;
            color = 0xFF000000 | RainbowGradient.dream(phase); // it's a breakthrough!
        } // Nothing could be better.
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
            g.drawString(mc.font, text, x - 1, y, glow, false); // it's a breakthrough, nothing could be better
            g.drawString(mc.font, text, x + 1, y, glow, false);
            g.drawString(mc.font, text, x, y - 1, glow, false);
            g.drawString(mc.font, text, x, y + 1, glow, false); // Pray we next together.
        }

        g.drawString(mc.font, text, x + 1, y + 1, 0xA0000000, false); // when I'm with you, when I'm with you
        g.drawString(mc.font, text, x, y, color, false);
    }
}
