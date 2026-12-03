package com.theparallel.qte;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Shared cold-biome rules for natural spawns, movement speed and QTE difficulty. */
public final class ColdBiomeHelper {
    private static final float COLD_TEMPERATURE = 0.25F;

    private ColdBiomeHelper() {}

    public static boolean isColdBiome(Level level, BlockPos pos) {
        return level.getBiome(pos).value().getBaseTemperature() <= COLD_TEMPERATURE;
    }
}
