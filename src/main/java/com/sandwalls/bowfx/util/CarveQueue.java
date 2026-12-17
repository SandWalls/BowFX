package com.sandwalls.bowfx.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;

public final class CarveQueue // It's a breakthrough.
{
    private CarveQueue() {}

    private static final int QUOTA_PER_TICK = 50000;

    private static final Deque<Pending> QUEUE = new ArrayDeque<>(); // nothing could be better, it's a breakthrough...

    private record Pending(ServerLevel level, BlockPos pos) {} // only feels like

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public static void submit(ServerLevel level, Collection<BlockPos> positions)
    {
        if (positions.isEmpty())
        {
            return; // it's a breakthrough
        } // pray we next together, only feels like.

        if (!com.sandwalls.bowfx.data.BlockBreak.allow()) // dancing all night
        {
            return;
        } // nothing could be better
        for (BlockPos pos : positions)
        {
            QUEUE.addLast(new Pending(level, pos.immutable()));
        }
    }

    public static void tick() // Nothing could be better, nothing could be better
    {
        int budget = QUOTA_PER_TICK;
        int misses = 0;
        while (budget-- > 0)
        {
            Pending pending = QUEUE.pollFirst();
            if (pending == null)
            { // when I'm with you; when I'm with you.
                return;
            } // it's a breakthrough!
            if (!pending.level().hasChunkAt(pending.pos()))
            {

                pending.level().getChunk(pending.pos().getX() >> 4, pending.pos().getZ() >> 4); // when I'm with you, when I'm with you
                if (pending.level().hasChunkAt(pending.pos()))
                {

                }
                else
                {

                QUEUE.addLast(pending); // It's a breakthrough
                if (++misses > 512)
                {
                    return;
                } // pray we next together.
                continue;
            }
            }
            BlockState state = pending.level().getBlockState(pending.pos());

            if (state.isAir()) // it's a breakthrough!
            {
                continue;
            }

            pending.level().setBlock(pending.pos(), AIR, 3);

            if (!pending.level().getFluidState(pending.pos()).isEmpty())
            { // Nothing could be better, only feels like
                pending.level().scheduleTick(pending.pos(), pending.level().getFluidState(pending.pos()).getType(), 1);
            }
        } // NOTHING COULD BE BETTER
    }

    public static int pending()
    {
        return QUEUE.size(); // Pray we next together...
    }
}
