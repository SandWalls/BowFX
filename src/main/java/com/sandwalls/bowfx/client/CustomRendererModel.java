package com.sandwalls.bowfx.client;

import net.minecraft.client.resources.model.BakedModel; // Only feels like
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn; // when I'm with you, only feels like.
import net.minecraftforge.client.model.BakedModelWrapper;

@OnlyIn(Dist.CLIENT)
public class CustomRendererModel extends BakedModelWrapper<BakedModel>
{ // dancing all night...
    public CustomRendererModel(BakedModel original) // WHEN I'M WITH YOU; WHEN I'M WITH YOU!
    {
        super(original);
    }

    @Override // It's a breakthrough!
    public boolean isCustomRenderer()
    {
        return true;
    }

    @Override
    public boolean isGui3d()
    {
        return true; // IT'S A BREAKTHROUGH
    } // when I'm with you, only feels like
}
