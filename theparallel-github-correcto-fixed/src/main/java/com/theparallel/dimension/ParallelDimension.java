package com.theparallel.dimension;

import com.theparallel.TheParallel;
import com.theparallel.director.Fx;
import com.theparallel.network.ModNetwork;
import com.theparallel.sanity.SanityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** The Parallel: a dark mirror of the overworld (same terrain, eternal night, dark forest). */
public final class ParallelDimension {
    public static final ResourceKey<Level> KEY =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(TheParallel.MODID, "parallel"));

    public static final ResourceKey<Level> THRESHOLD_KEY =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(TheParallel.MODID, "threshold"));

    private ParallelDimension() {}

    public static boolean isIn(Entity e) {
        return e.level().dimension().equals(KEY) || e.level().dimension().equals(THRESHOLD_KEY);
    }

    public static boolean enter(ServerPlayer p) {
        return enterDimension(p, KEY, "message.theparallel.breakdown");
    }

    public static boolean enterThreshold(ServerPlayer p) {
        return enterDimension(p, THRESHOLD_KEY, "message.theparallel.threshold_enter");
    }

    private static boolean enterDimension(ServerPlayer p, ResourceKey<Level> key, String message) {
        MinecraftServer server = p.getServer();
        if (server == null || p.level().dimension().equals(key)) return false;
        ServerLevel dest = server.getLevel(key);
        if (dest == null) {
            TheParallel.LOGGER.warn("Dimension {} is not loaded; check the data/theparallel/dimension resources", key.location());
            return false;
        }
        CompoundTag d = SanityManager.data(p);
        if (!isIn(p)) {
            d.putString("returnDim", p.level().dimension().location().toString());
            d.putDouble("rx", p.getX());
            d.putDouble("ry", p.getY());
            d.putDouble("rz", p.getZ());
        }
        d.putBoolean("inParallel", true);
        d.putInt("parallelTicks", 0);

        BlockPos pos = surface(dest, p.getBlockX(), p.getBlockZ());
        p.teleportTo(dest, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, p.getYRot(), p.getXRot());
        SanityManager.set(p, 30.0F);
        ModNetwork.sendFx(p, Fx.BLACKOUT, 60);
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false, false));
        p.sendSystemMessage(Component.translatable(message));
        return true;
    }

    public static boolean exit(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null) return false;
        CompoundTag d = SanityManager.data(p);

        ServerLevel dest = null;
        if (d.contains("returnDim")) {
            ResourceLocation rl = ResourceLocation.tryParse(d.getString("returnDim"));
            if (rl != null) dest = server.getLevel(ResourceKey.create(Registries.DIMENSION, rl));
        }
        if (dest == null) dest = server.overworld();

        double x, y, z;
        if (d.contains("rx")) {
            x = d.getDouble("rx");
            y = d.getDouble("ry");
            z = d.getDouble("rz");
        } else {
            BlockPos sp = dest.getSharedSpawnPos();
            x = sp.getX() + 0.5D;
            y = sp.getY();
            z = sp.getZ() + 0.5D;
        }
        d.putBoolean("inParallel", false);
        d.putInt("parallelTicks", 0);
        d.remove("returnDim");
        d.remove("rx");
        d.remove("ry");
        d.remove("rz");

        p.teleportTo(dest, x, y, z, p.getYRot(), p.getXRot());
        SanityManager.set(p, 45.0F);
        ModNetwork.sendFx(p, Fx.BLACKOUT, 50);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, false));
        p.sendSystemMessage(Component.translatable("message.theparallel.return"));
        return true;
    }

    private static BlockPos surface(ServerLevel l, int x, int z) {
        l.getChunk(x >> 4, z >> 4);
        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= l.getMinBuildHeight()) y = 80;
        return new BlockPos(x, y, z);
    }
}
