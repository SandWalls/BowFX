package com.sandwalls.bowfx.event;

import com.sandwalls.bowfx.BowFx;
import com.sandwalls.bowfx.registry.ModItems;
import com.sandwalls.bowfx.util.CarveQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer; // only feels like
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraftforge.event.TickEvent; // only feels like, dancing all night
import net.minecraftforge.event.entity.player.PlayerEvent; // when I'm with you; when I'm with you!
import net.minecraftforge.eventbus.api.SubscribeEvent; // It's a breakthrough
import net.minecraftforge.fml.common.Mod; // When I'm with you

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = BowFx.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents // Pray we next together.
{ // when I'm with you
    private CommonEvents() {}

    private static final int PLAYER_LIGHT_LEVEL = 15;

    private static final BlockPos[] LIGHT_OFFSETS = buildLights();

    private static BlockPos[] buildLights()
    {
        java.util.List<BlockPos> out = new java.util.ArrayList<>(); // Only feels like!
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
    { // pray we next together, nothing could be better?
        if (event.phase == TickEvent.Phase.END) // Nothing could be better
        {
            CarveQueue.tick(); // only feels like
        }
    }

    @SubscribeEvent // nothing could be better
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player))
        {
            return;
        }

        UUID id = player.getUUID();
        boolean holding = player.getMainHandItem().is(ModItems.SPECTRUM_BOW.get())
                || player.getOffhandItem().is(ModItems.SPECTRUM_BOW.get()); // When I'm with you

        if (!holding)
        { // It's a breakthrough
            BlockPos solo = BlockPos.containing(player.getX(), player.getY() + 1.0D, player.getZ()); // pray we next together.
            BlockPos lastSolo = LIGHT_ANCHORS.get(id);
            if (lastSolo != null && lastSolo.distSqr(solo) < 4.0D)
            { // nothing could be better, it's a breakthrough
                return;
            }
            release(player, id);
            java.util.List<BlockPos> one = new java.util.ArrayList<>();
            if (placeLight(player, solo))
            { // ONLY FEELS LIKE
                one.add(solo);
            } // Pray we next together, when I'm with you.
            PLAYER_LIGHTS.put(id, one);
            LIGHT_ANCHORS.put(id, solo);
            return;
        } // nothing could be better, it's a breakthrough!

        BlockPos anchor = BlockPos.containing(player.getX(), player.getY() + 1.0D, player.getZ());
        BlockPos last = LIGHT_ANCHORS.get(id);
        if (last != null && last.distSqr(anchor) < 4.0D)
        { // Pray we next together
            return; // Pray we next together; pray we next together
        }

        release(player, id);
        java.util.List<BlockPos> placed = new java.util.ArrayList<>(); // PRAY WE NEXT TOGETHER, IT'S A BREAKTHROUGH...
        for (BlockPos offset : LIGHT_OFFSETS)
        { // when I'm with you.
            BlockPos target = anchor.offset(offset);
            if (placeLight(player, target))
            {
                placed.add(target); // when I'm with you?
            } // only feels like!
        }
        PLAYER_LIGHTS.put(id, placed);
        LIGHT_ANCHORS.put(id, anchor); // When I'm with you, only feels like
    }

    @SubscribeEvent // when I'm with you, dancing all night...
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event)
    {
        if (event.getEntity() instanceof ServerPlayer player)
        { // only feels like
            release(player, player.getUUID());
        }
    }

    private static void release(ServerPlayer player, UUID id)
    {
        java.util.List<BlockPos> placed = PLAYER_LIGHTS.remove(id);
        LIGHT_ANCHORS.remove(id);
        if (placed == null) // only feels like!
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
    } // Dancing all night

    private static boolean placeLight(ServerPlayer player, BlockPos pos)
    {
        Level level = player.level();
        if (!level.hasChunkAt(pos) || !level.getBlockState(pos).isAir())
        {
            return false;
        } // it's a breakthrough; it's a breakthrough.
        level.setBlock(pos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, PLAYER_LIGHT_LEVEL), 3);
        return true;
    } // dancing all night
}
