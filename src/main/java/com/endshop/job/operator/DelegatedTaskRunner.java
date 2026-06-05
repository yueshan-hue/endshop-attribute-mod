package com.endshop.job.operator;

import com.endshop.job.task.TaskType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 玩家角色在工位代为执行干员原任务（简化版）
 */
public final class DelegatedTaskRunner {

    private static final int WORK_INTERVAL = 20;
    private static final int WORK_RADIUS = 6;

    private DelegatedTaskRunner() {}

    public static void tick(ServerPlayer player, BlockPos anchor, TaskType task) {
        if (task == null || task == TaskType.NONE || anchor == null || anchor.equals(BlockPos.ZERO)) {
            return;
        }
        if (player.level().getGameTime() % WORK_INTERVAL != 0) {
            return;
        }

        switch (task) {
            case WOODCUTTING -> breakNearestLog(player, anchor);
            case MINING -> breakNearestStone(player, anchor);
            default -> { }
        }
    }

    private static void breakNearestLog(ServerPlayer player, BlockPos anchor) {
        BlockPos target = findBlock(player, anchor, DelegatedTaskRunner::isLog);
        if (target != null) {
            player.level().destroyBlock(target, true, player);
        }
    }

    private static void breakNearestStone(ServerPlayer player, BlockPos anchor) {
        BlockPos target = findBlock(player, anchor, DelegatedTaskRunner::isMineableStone);
        if (target != null) {
            player.level().destroyBlock(target, true, player);
        }
    }

    private static BlockPos findBlock(ServerPlayer player, BlockPos anchor,
                                      java.util.function.Predicate<BlockState> predicate) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;

        for (int dx = -WORK_RADIUS; dx <= WORK_RADIUS; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -WORK_RADIUS; dz <= WORK_RADIUS; dz++) {
                    mutable.set(anchor.getX() + dx, anchor.getY() + dy, anchor.getZ() + dz);
                    BlockState state = player.level().getBlockState(mutable);
                    if (!predicate.test(state)) {
                        continue;
                    }
                    double dist = anchor.distSqr(mutable);
                    if (dist < bestDist) {
                        bestDist = dist;
                        best = mutable.immutable();
                    }
                }
            }
        }
        return best;
    }

    private static boolean isLog(BlockState state) {
        return state.is(BlockTags.LOGS);
    }

    private static boolean isMineableStone(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE)
            || state.is(Blocks.COBBLESTONE) || state.is(Blocks.IRON_ORE)
            || state.is(Blocks.DEEPSLATE_IRON_ORE) || state.is(Blocks.COAL_ORE);
    }
}
