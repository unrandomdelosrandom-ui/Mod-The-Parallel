package com.theparallel.director;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Helpers that send things to ONE player only (fake sounds, fake blocks). */
public final class Fx {
    public static final int SHAKE = 0;
    public static final int GLITCH = 1;
    public static final int JUMPSCARE = 2;
    public static final int BLACKOUT = 3;

    private Fx() {}

    public static boolean online(ServerPlayer p) {
        return p != null && p.connection != null && p.connection.connection.isConnected() && p.isAlive();
    }

    public static void sound(ServerPlayer p, SoundEvent s, double x, double y, double z, float vol, float pitch) {
        if (!online(p)) return;
        p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(s),
                SoundSource.AMBIENT, x, y, z, vol, pitch, p.getRandom().nextLong()));
    }

    public static void soundAt(ServerPlayer p, SoundEvent s, float vol, float pitch) {
        sound(p, s, p.getX(), p.getY(), p.getZ(), vol, pitch);
    }

    /** Plays a sound at a very deep, slightly randomized pitch (0.33-0.45) to fake a grave, guttural voice. */
    public static void grave(ServerPlayer p, SoundEvent s, float vol, RandomSource r) {
        float pitch = 0.33F + r.nextFloat() * 0.12F;
        soundAt(p, s, vol, pitch);
    }

    public static void fakeBlock(ServerPlayer p, BlockPos pos, BlockState state) {
        if (!online(p)) return;
        p.connection.send(new ClientboundBlockUpdatePacket(pos, state));
    }

    /** Re-sends the real server state of a block, undoing any fake change. */
    public static void restoreBlock(ServerPlayer p, BlockPos pos) {
        if (!online(p)) return;
        fakeBlock(p, pos, p.serverLevel().getBlockState(pos));
    }

    /** Horizontal offset for a yaw angle in radians (Minecraft convention). */
    public static Vec3 offset(double yawRad, double dist) {
        return new Vec3(-Math.sin(yawRad) * dist, 0.0D, Math.cos(yawRad) * dist);
    }
}
