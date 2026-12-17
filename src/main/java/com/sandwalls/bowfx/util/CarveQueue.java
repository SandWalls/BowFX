package com.sandwalls.bowfx.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;

public final class CarveQueue
{
    private CarveQueue() {}

    private static final int QUOTA_PER_TICK = 50000;

    private static final Deque<Pending> QUEUE = new ArrayDeque<>();

    private record Pending(ServerLevel level, BlockPos pos) {}

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public static void submit(ServerLevel level, Collection<BlockPos> positions)
    {
        if (positions.isEmpty())
        {
            return;
        }

        if (!com.sandwalls.bowfx.data.BlockBreak.allow())
        {
            return;
        }
        for (BlockPos pos : positions)
        {
            QUEUE.addLast(new Pending(level, pos.immutable()));
        }
    }

    public static void tick()
    {
        int budget = QUOTA_PER_TICK;
        int misses = 0;
        while (budget-- > 0)
        {
            Pending pending = QUEUE.pollFirst();
            if (pending == null)
            {
                return;
            }
            if (!pending.level().hasChunkAt(pending.pos()))
            {

                pending.level().getChunk(pending.pos().getX() >> 4, pending.pos().getZ() >> 4);
                if (pending.level().hasChunkAt(pending.pos()))
                {

                }
                else
                {

                QUEUE.addLast(pending);
                if (++misses > 512)
                {
                    return;
                }
                continue;
            }
            }
            BlockState state = pending.level().getBlockState(pending.pos());

            if (state.isAir())
            {
                continue;
            }

            pending.level().setBlock(pending.pos(), AIR, 3);

            if (!pending.level().getFluidState(pending.pos()).isEmpty())
            {
                pending.level().scheduleTick(pending.pos(), pending.level().getFluidState(pending.pos()).getType(), 1);
            }
        }
    }

    public static int pending()
    {
        return QUEUE.size();
    }
}
