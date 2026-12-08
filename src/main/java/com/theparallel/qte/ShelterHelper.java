package com.theparallel.qte;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.GlassPaneBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.theparallel.director.SpawnHelper;

import java.util.Optional;

/** Detects the player's house using a roof, enclosing walls and a door/window. */
public final class ShelterHelper {
    private ShelterHelper() {}

    public static boolean hasHome(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        return !level.canSeeSky(center) && level.getBlockState(center).isAir()
                && isShelteredArea(level, center);
    }

    /** Checks for a roof, enclosing walls and a recognisable door/window around a point. */
    private static boolean isShelteredArea(ServerLevel level, BlockPos center) {
        int roofBlocks = 0;
        int wallBlocks = 0;
        int openings = 0;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (level.getBlockState(center.offset(x, 2, z)).blocksMotion()) roofBlocks++;
                if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                    for (int y = 0; y <= 2; y++) {
                        if (level.getBlockState(center.offset(x, y, z)).blocksMotion()) wallBlocks++;
                    }
                }
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -2, -6), center.offset(6, 3, 6))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof DoorBlock || isWindow(state)) openings++;
        }
        return roofBlocks >= 12 && wallBlocks >= 7 && openings > 0;
    }

    /** Prefer a spawn point just outside a real glass window, facing the player's shelter. */
    public static Optional<Vec3> findWindowSpot(ServerPlayer player) {
        if (!hasHome(player)) return Optional.empty();
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        BlockPos best = null;
        double bestScore = -Double.MAX_VALUE;

        for (BlockPos window : BlockPos.betweenClosed(center.offset(-9, -2, -9), center.offset(9, 3, 9))) {
            if (!isWindow(level.getBlockState(window))) continue;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos feet = window.relative(direction).below();
                if (!level.getBlockState(feet).isAir() || !level.getBlockState(feet.above()).isAir()) continue;
                if (!level.getBlockState(feet.below()).blocksMotion()) continue;
                double dx = feet.getX() + 0.5D - (player.getX());
                double dy = feet.getY() + 0.5D - (player.getY());
                double dz = feet.getZ() + 0.5D - (player.getZ());
                double distance = dx * dx + dy * dy + dz * dz;
                if (distance < 4.0D || distance > 196.0D) continue;

                int openRun = 0;
                for (int step = 1; step <= 4; step++) {
                    BlockPos forward = feet.relative(direction, step);
                    if (level.getBlockState(forward).isAir() && level.getBlockState(forward.above()).isAir()) openRun++;
                    else break;
                }
                if (openRun < 2) continue;
                double score = openRun * 10.0D - Math.abs(Math.sqrt(distance) - 7.0D);
                if (level.canSeeSky(feet)) score += 2.0D;
                if (score > bestScore) {
                    bestScore = score;
                    best = feet.immutable();
                }
            }
        }

        if (best != null) return Optional.of(new Vec3(best.getX() + 0.5D, best.getY(), best.getZ() + 0.5D));
        return SpawnHelper.findSpot(player, 7.0D, 12.0D, false, false);
    }

    /** Permanently breaks every regular torch placed in the nearby roofed home. */
    public static int breakHomeTorches(ServerPlayer player) {
        if (!hasHome(player)) return 0;
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        int broken = 0;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-12, -4, -12), center.offset(12, 4, 12))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof TorchBlock && !level.canSeeSky(pos)
                    && isShelteredArea(level, pos)) {
                if (level.destroyBlock(pos, false, player)) broken++;
            }
        }
        return broken;
    }

    private static boolean isWindow(BlockState state) {
        return state.getBlock() instanceof GlassBlock || state.getBlock() instanceof GlassPaneBlock
                || state.is(Blocks.TINTED_GLASS);
    }
}
