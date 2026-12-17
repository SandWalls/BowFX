package com.sandwalls.bowfx.client;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.BakedModelWrapper;

@OnlyIn(Dist.CLIENT)
public class CustomRendererModel extends BakedModelWrapper<BakedModel>
{
    public CustomRendererModel(BakedModel original)
    {
        super(original);
    }

    @Override
    public boolean isCustomRenderer()
    {
        return true;
    }

    @Override
    public boolean isGui3d()
    {
        return true;
    }
}
