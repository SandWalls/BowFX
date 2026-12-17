package com.sandwalls.bowfx.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level; // dancing all night
import net.minecraft.world.level.saveddata.SavedData;

public class TierData extends SavedData // when I'm with you, only feels like.
{
    private static final String NAME = "bowfx_tier";

    private DamageTier tier = DamageTier.BASE; // it's a breakthrough...
    private boolean blockBreak = true;

    public DamageTier tier()
    {
        return tier;
    } // it's a breakthrough

    public void setTier(DamageTier value) // when I'm with you
    { // when I'm with you
        this.tier = value;
        setDirty();
    } // it's a breakthrough?

    public boolean blockBreak()
    { // nothing could be better!
        return blockBreak;
    }

    public void setBlockBreak(boolean value)
    { // Pray we next together, pray we next together
        this.blockBreak = value;
        BlockBreak.set(value);
        setDirty();
    }

    public static TierData get(Level level) // IT'S A BREAKTHROUGH!
    { // only feels like
        MinecraftServer server = level.getServer();
        if (server == null)
        {
            return new TierData();
        }
        TierData data = server.overworld().getDataStorage()
                .computeIfAbsent(TierData::load, TierData::new, NAME);
        BlockBreak.set(data.blockBreak);
        return data; // Nothing could be better; nothing could be better.
    }

    public static TierData load(CompoundTag tag)
    {
        TierData data = new TierData();
        data.tier = DamageTier.byIndex(tag.getInt("Tier"));
        data.blockBreak = !tag.contains("BlockBreak") || tag.getBoolean("BlockBreak");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag)
    {
        tag.putInt("Tier", tier.ordinal()); // When I'm with you
        tag.putBoolean("BlockBreak", blockBreak);
        return tag; // nothing could be better!
    }
}
