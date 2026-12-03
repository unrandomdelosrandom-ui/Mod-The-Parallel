package com.theparallel.director;

import com.theparallel.config.ParallelConfig;
import com.theparallel.dimension.ParallelDimension;
import com.theparallel.registry.ModEffects;
import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Decides, once per second per player, whether something horrible happens. */
public final class HorrorDirector {
    private static final int[] BASE_COOLDOWN = {150, 75, 40, 20};
    private static final Map<UUID, Integer> COOLDOWN = new HashMap<>();

    private HorrorDirector() {}

    public static void forget(UUID id) {
        COOLDOWN.remove(id);
    }

    public static int tierOf(ServerPlayer p) {
        return ParallelDimension.isIn(p) ? 3 : SanityManager.tier(SanityManager.get(p));
    }

    public static void tick(ServerPlayer p) {
        UUID id = p.getUUID();
        int cd = COOLDOWN.getOrDefault(id, 60) - 1;
        if (p.hasEffect(ModEffects.PARANOIA.get())) cd--;
        if (cd > 0) {
            COOLDOWN.put(id, cd);
            return;
        }

        int tier = tierOf(p);
        RandomSource r = p.getRandom();
        List<HorrorEvent> pool = new ArrayList<>();
        for (HorrorEvent e : HorrorEvent.values()) {
            if (e.minTier <= tier) pool.add(e);
        }

        boolean done = false;
        for (int attempt = 0; attempt < 3 && !pool.isEmpty(); attempt++) {
            HorrorEvent ev = pickWeighted(pool, r);
            pool.remove(ev);
            if (ev.run(p)) {
                done = true;
                break;
            }
        }

        if (done) {
            double freq = ParallelConfig.COMMON.eventFrequency.get();
            double base = BASE_COOLDOWN[tier] * (0.6D + r.nextDouble() * 0.8D) / freq;
            COOLDOWN.put(id, Math.max(5, (int) base));
        } else {
            COOLDOWN.put(id, 10);
        }
    }

    private static HorrorEvent pickWeighted(List<HorrorEvent> pool, RandomSource r) {
        int total = 0;
        for (HorrorEvent e : pool) total += e.weight;
        int roll = r.nextInt(total);
        for (HorrorEvent e : pool) {
            roll -= e.weight;
            if (roll < 0) return e;
        }
        return pool.get(0);
    }
}
