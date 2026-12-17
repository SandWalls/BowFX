package com.sandwalls.bowfx.event;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.util.CarveQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = BowFx.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents
{
    private CommonEvents() {}

    private static final int PLAYER_LIGHT_LEVEL = 15;

    private static final BlockPos[] LIGHT_OFFSETS = buildLights();

    private static BlockPos[] buildLights()
    {
        java.util.List<BlockPos> out = new java.util.ArrayList<>();
        int r = 40;
        int step = 20;
        for (int x = -r; x <= r; x += step)
        {
            for (int y = -r; y <= r; y += step)
            {
                for (int z = -r; z <= r; z += step)
                {
                    if (x * x + y * y + z * z <= r * r)
                    {
                        out.add(new BlockPos(x, y, z));
                    }
                }
            }
        }
        return out.toArray(new BlockPos[0]);
    }

    private static final Map<UUID, java.util.List<BlockPos>> PLAYER_LIGHTS = new HashMap<>();

    private static final Map<UUID, BlockPos> LIGHT_ANCHORS = new HashMap<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event)
    {
        if (event.phase == TickEvent.Phase.END)
        {
            CarveQueue.tick();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player))
        {
            return;
        }

        UUID id = player.getUUID();
        boolean holding = player.getMainHandItem().is(ModItems.SPECTRUM_BOW.get())
                || player.getOffhandItem().is(ModItems.SPECTRUM_BOW.get());

        if (!holding)
        {
            BlockPos solo = BlockPos.containing(player.getX(), player.getY() + 1.0D, player.getZ());
            BlockPos lastSolo = LIGHT_ANCHORS.get(id);
            if (lastSolo != null && lastSolo.distSqr(solo) < 4.0D)
            {
                return;
            }
            release(player, id);
            java.util.List<BlockPos> one = new java.util.ArrayList<>();
            if (placeLight(player, solo))
            {
                one.add(solo);
            }
            PLAYER_LIGHTS.put(id, one);
            LIGHT_ANCHORS.put(id, solo);
            return;
        }

        BlockPos anchor = BlockPos.containing(player.getX(), player.getY() + 1.0D, player.getZ());
        BlockPos last = LIGHT_ANCHORS.get(id);
        if (last != null && last.distSqr(anchor) < 4.0D)
        {
            return;
        }

        release(player, id);
        java.util.List<BlockPos> placed = new java.util.ArrayList<>();
        for (BlockPos offset : LIGHT_OFFSETS)
        {
            BlockPos target = anchor.offset(offset);
            if (placeLight(player, target))
            {
                placed.add(target);
            }
        }
        PLAYER_LIGHTS.put(id, placed);
        LIGHT_ANCHORS.put(id, anchor);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
        {
            release(player, player.getUUID());
        }
    }

    private static void release(ServerPlayer player, UUID id)
    {
        java.util.List<BlockPos> placed = PLAYER_LIGHTS.remove(id);
        LIGHT_ANCHORS.remove(id);
        if (placed == null)
        {
            return;
        }
        Level level = player.level();
        for (BlockPos pos : placed)
        {
            if (level.hasChunkAt(pos) && level.getBlockState(pos).is(Blocks.LIGHT))
            {
                level.removeBlock(pos, false);
            }
        }
    }

    private static boolean placeLight(ServerPlayer player, BlockPos pos)
    {
        Level level = player.level();
        if (!level.hasChunkAt(pos) || !level.getBlockState(pos).isAir())
        {
            return false;
        }
        level.setBlock(pos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, PLAYER_LIGHT_LEVEL), 3);
        return true;
    }
}
