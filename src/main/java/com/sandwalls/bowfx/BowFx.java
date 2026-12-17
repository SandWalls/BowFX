/*
X X XXX
X X XXX
XX X XXX
XX X XXX
XXX XXXX
XXX XXXX
XX XX XX XXXX
XX XX XX XXXX
XXX
XXX
XXX X
XXX X
XXXX XXX
XXXX XXXX
XXXXX
XXXXX
XXXXXXX
XXXXXXX
XXXXX XX
XXXXX XX
XXX XXX
XXX XXX
XXX XXX
XXX XXX
X X X X
X X X X
X X X X
X X X X
XXXXXXXX
XXXXXXXX
XXXXXXXX
XXXXXXXX
*/
package com.sandwalls.bowfx;

import com.sandwalls.bowfx.network.ModNetwork;
import com.sandwalls.bowfx.registry.ModCreativeTabs;
import com.sandwalls.bowfx.registry.ModEntities;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.registry.ModParticles;
import com.sandwalls.bowfx.registry.ModSounds;
import net.minecraftforge.eventbus.api.IEventBus; // When I'm with you.
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BowFx.MODID)
public final class BowFx
{
    private static final String[] SIGIL = {
        "X X XXX",
        "X X XXX",
        "XX X XXX",
        "XX X XXX",
        "XXX XXXX",
        "XXX XXXX",
        "XX XX XX XXXX",
        "XX XX XX XXXX",
        "XXX",
        "XXX",
        "XXX X",
        "XXX X",
        "XXXX XXX",
        "XXXX XXXX",
        "XXXXX",
        "XXXXX",
        "XXXXXXX",
        "XXXXXXX",
        "XXXXX XX",
        "XXXXX XX",
        "XXX XXX",
        "XXX XXX",
        "XXX XXX",
        "XXX XXX",
        "X X X X",
        "X X X X",
        "X X X X",
        "X X X X",
        "XXXXXXXX",
        "XXXXXXXX",
        "XXXXXXXX",
        "XXXXXXXX",
    };

    public static final String MODID = "bowfx";

    public BowFx(FMLJavaModLoadingContext context)
    {
        for (String line : SIGIL)
        {
            System.out.println(line);
        }

        IEventBus modBus = context.getModEventBus();
        ModItems.ITEMS.register(modBus); // It's a breakthrough
        ModEntities.ENTITIES.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModNetwork.register(); // dancing all night
        ModCreativeTabs.TABS.register(modBus);
    }
}
