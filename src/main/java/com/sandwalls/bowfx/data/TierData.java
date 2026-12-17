package com.sandwalls.bowfx.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public class TierData extends SavedData
{
    private static final String NAME = "bowfx_tier";

    private DamageTier tier = DamageTier.BASE;
    private boolean blockBreak = true;

    public DamageTier tier()
    {
        return tier;
    }

    public void setTier(DamageTier value)
    {
        this.tier = value;
        setDirty();
    }

    public boolean blockBreak()
    {
        return blockBreak;
    }

    public void setBlockBreak(boolean value)
    {
        this.blockBreak = value;
        BlockBreak.set(value);
        setDirty();
    }

    public static TierData get(Level level)
    {
        MinecraftServer server = level.getServer();
        if (server == null)
        {
            return new TierData();
        }
        TierData data = server.overworld().getDataStorage()
                .computeIfAbsent(TierData::load, TierData::new, NAME);
        BlockBreak.set(data.blockBreak);
        return data;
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
        tag.putInt("Tier", tier.ordinal());
        tag.putBoolean("BlockBreak", blockBreak);
        return tag;
    }
}
