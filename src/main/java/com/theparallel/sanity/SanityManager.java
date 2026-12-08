package com.theparallel.sanity;

import com.theparallel.network.ModNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

/** Stores sanity (0-100) in the player's persistent data. */
public final class SanityManager {
    public static final String ROOT = "theparallel";
    private static final String SANITY = "sanity";

    private SanityManager() {}

    public static CompoundTag data(Player p) {
        CompoundTag persistent = p.getPersistentData();
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persistent.put(ROOT, new CompoundTag());
        }
        return persistent.getCompound(ROOT);
    }

    public static float get(Player p) {
        CompoundTag d = data(p);
        return d.contains(SANITY) ? d.getFloat(SANITY) : 100.0F;
    }

    public static void set(ServerPlayer p, float value) {
        float v = Mth.clamp(value, 0.0F, 100.0F);
        data(p).putFloat(SANITY, v);
        ModNetwork.sendSanity(p, v);
    }

    public static void add(ServerPlayer p, float delta) {
        set(p, get(p) + delta);
    }

    /** 0 = calm, 1 = uneasy, 2 = disturbed, 3 = breaking. */
    public static int tier(float s) {
        if (s >= 75.0F) return 0;
        if (s >= 50.0F) return 1;
        if (s >= 25.0F) return 2;
        return 3;
    }
}
