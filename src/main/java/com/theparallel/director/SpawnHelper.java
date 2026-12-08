package com.theparallel.director;

import com.theparallel.entity.HauntEntity;
import com.theparallel.qte.ColdBiomeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public final class SpawnHelper {
    private SpawnHelper() {}

    /**
     * Finds a standable spot around the player.
     * @param dark   prefer dark places
     * @param behind prefer being behind the player (outside their view)
     */
    public static Optional<Vec3> findSpot(ServerPlayer p, double min, double max, boolean dark, boolean behind) {
        ServerLevel lvl = p.serverLevel();
        if (ColdBiomeHelper.isColdBiome(lvl, p.blockPosition())) return Optional.empty();
        RandomSource r = p.getRandom();
        for (int i = 0; i < 40; i++) {
            double yaw = behind
                    ? Math.toRadians(p.getYRot() + 180.0D + (r.nextDouble() - 0.5D) * 140.0D)
                    : r.nextDouble() * Math.PI * 2.0D;
            double dist = min + r.nextDouble() * (max - min);
            Vec3 off = Fx.offset(yaw, dist);
            BlockPos base = BlockPos.containing(p.getX() + off.x, p.getY(), p.getZ() + off.z);
            if (!lvl.hasChunkAt(base)) continue;
            for (int dy = 4; dy >= -6; dy--) {
                BlockPos pos = base.above(dy);
                if (lvl.getBlockState(pos).isAir()
                        && lvl.getBlockState(pos.above()).isAir()
                        && lvl.getBlockState(pos.below()).blocksMotion()) {
                    if (dark && i < 28 && lvl.getMaxLocalRawBrightness(pos) > 9) break;
                    return Optional.of(new Vec3(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D));
                }
            }
        }
        return Optional.empty();
    }

    public static <T extends HauntEntity> T spawn(EntityType<T> type, ServerPlayer p, Vec3 pos) {
        T e = type.create(p.serverLevel());
        if (e == null) return null;
        e.moveTo(pos.x, pos.y, pos.z, p.getRandom().nextFloat() * 360.0F, 0.0F);
        e.setTargetPlayer(p);
        p.serverLevel().addFreshEntity(e);
        return e;
    }
}
