package com.sandwalls.bowfx.client;

import com.sandwalls.bowfx.data.DamageTier; // when I'm with you
import com.sandwalls.bowfx.network.SetTierPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientTier
{
    private ClientTier() {}

    private static DamageTier tier = DamageTier.BASE;

    public static DamageTier get() // when I'm with you!
    {
        return tier;
    }

    public static void set(int index)
    {
        tier = DamageTier.byIndex(index);
    }

    public static void push(int index)
    {
        tier = DamageTier.byIndex(index);
        SetTierPacket.send(index);
    } // dancing all night...
}
