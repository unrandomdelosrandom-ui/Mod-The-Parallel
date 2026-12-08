package com.theparallel.director;

import com.theparallel.config.ParallelConfig;
import com.theparallel.entity.HauntEntity;
import com.theparallel.entity.StalkerEntity;
import com.theparallel.entity.TormentorEntity;
import com.theparallel.entity.VirusEntity;
import com.theparallel.network.ModNetwork;
import com.theparallel.registry.ModEntities;
import com.theparallel.sanity.SanityManager;
import com.theparallel.player.PlayerSetupData;
import com.theparallel.qte.ShelterHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** Every scripted scare. Each returns true if it actually happened. */
public final class HorrorActions {
    private HorrorActions() {}

    // ---------------------------------------------------------------- helpers

    private static boolean hasHaunt(ServerPlayer p) {
        return !p.serverLevel().getEntitiesOfClass(HauntEntity.class, p.getBoundingBox().inflate(96.0D),
                h -> p.getUUID().equals(h.getTargetUUID())).isEmpty();
    }

    private static List<BlockPos> scan(ServerPlayer p, int r, Predicate<BlockState> filter, int limit) {
        List<BlockPos> out = new ArrayList<>();
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int x = -r; x <= r; x++) {
            for (int y = -r / 2; y <= r / 2; y++) {
                for (int z = -r; z <= r; z++) {
                    m.set(c.getX() + x, c.getY() + y, c.getZ() + z);
                    if (!l.hasChunkAt(m)) continue;
                    if (filter.test(l.getBlockState(m))) {
                        out.add(m.immutable());
                        if (out.size() >= limit) return out;
                    }
                }
            }
        }
        return out;
    }

    private static boolean isLight(BlockState s) {
        return s.getBlock() instanceof TorchBlock || s.getBlock() instanceof LanternBlock || s.is(Blocks.CAMPFIRE);
    }

    // ---------------------------------------------------------------- ambient

    public static boolean distantSound(ServerPlayer p) {
        RandomSource r = p.getRandom();
        SoundEvent[] pool = {
                SoundEvents.ZOMBIE_AMBIENT, SoundEvents.WARDEN_AMBIENT, SoundEvents.ENDERMAN_AMBIENT,
                SoundEvents.PHANTOM_AMBIENT, SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.GRAVEL_STEP
        };
        double a = r.nextDouble() * Math.PI * 2.0D;
        double dist = 16.0D + r.nextDouble() * 14.0D;
        Fx.sound(p, pool[r.nextInt(pool.length)], p.getX() + Math.cos(a) * dist, p.getY(),
                p.getZ() + Math.sin(a) * dist, 0.6F, 0.5F + r.nextFloat() * 0.3F);
        SanityManager.add(p, -0.5F);
        return true;
    }

    public static boolean footsteps(ServerPlayer p) {
        ServerLevel lvl = p.serverLevel();
        RandomSource r = p.getRandom();
        double yaw = Math.toRadians(p.getYRot() + 180.0D + (r.nextDouble() - 0.5D) * 90.0D);
        int steps = 6 + r.nextInt(5);
        double start = 9.0D;
        for (int i = 0; i < steps; i++) {
            final double dist = start - i * (start - 3.5D) / steps;
            Scheduler.later(1 + i * 9, () -> {
                if (!Fx.online(p)) return;
                Vec3 off = Fx.offset(yaw, dist);
                BlockState under = lvl.getBlockState(p.blockPosition().below());
                SoundEvent s = under.getSoundType().getStepSound();
                Fx.sound(p, s, p.getX() + off.x, p.getY(), p.getZ() + off.z, 0.9F, 0.85F);
            });
        }
        SanityManager.add(p, -1.0F);
        return true;
    }

    public static boolean fakeDoor(ServerPlayer p) {
        if (!ParallelConfig.COMMON.fakeBlocks.get()) return false;
        List<BlockPos> doors = scan(p, 12,
                s -> s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER, 24);
        if (doors.isEmpty()) return false;
        ServerLevel lvl = p.serverLevel();
        BlockPos pos = doors.get(p.getRandom().nextInt(doors.size()));
        BlockState low = lvl.getBlockState(pos);
        BlockState up = lvl.getBlockState(pos.above());
        if (!(up.getBlock() instanceof DoorBlock)) return false;
        boolean open = low.getValue(DoorBlock.OPEN);
        Fx.fakeBlock(p, pos, low.setValue(DoorBlock.OPEN, !open));
        Fx.fakeBlock(p, pos.above(), up.setValue(DoorBlock.OPEN, !open));
        Fx.sound(p, open ? SoundEvents.WOODEN_DOOR_CLOSE : SoundEvents.WOODEN_DOOR_OPEN,
                pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 1.0F, 0.9F);
        Scheduler.later(60 + p.getRandom().nextInt(80), () -> {
            Fx.restoreBlock(p, pos);
            Fx.restoreBlock(p, pos.above());
            Fx.sound(p, open ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE,
                    pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 1.0F, 0.9F);
        });
        SanityManager.add(p, -1.5F);
        return true;
    }

    public static boolean fakeChat(ServerPlayer p) {
        if (!ParallelConfig.COMMON.fakeChat.get()) return false;
        int n = p.getRandom().nextInt(8);
        p.sendSystemMessage(Component.translatable("message.theparallel.whisper." + n,
                p.getGameProfile().getName()));
        Fx.soundAt(p, SoundEvents.WARDEN_NEARBY_CLOSE, 0.4F, 0.6F);
        SanityManager.add(p, -1.0F);
        return true;
    }

    public static boolean fakeJoin(ServerPlayer p) {
        if (!ParallelConfig.COMMON.fakeChat.get()) return false;
        String[] names = {"Stalker", "Tormentor", p.getGameProfile().getName(), "null"};
        String name = names[p.getRandom().nextInt(names.length)];
        p.sendSystemMessage(Component.translatable("multiplayer.player.joined", name).withStyle(ChatFormatting.YELLOW));
        Scheduler.later(120 + p.getRandom().nextInt(200), () -> {
            if (Fx.online(p)) {
                p.sendSystemMessage(Component.translatable("multiplayer.player.left", name).withStyle(ChatFormatting.YELLOW));
            }
        });
        SanityManager.add(p, -2.0F);
        return true;
    }

    // ---------------------------------------------------------------- lights

    public static boolean torchFlicker(ServerPlayer p) {
        if (!ParallelConfig.COMMON.fakeBlocks.get()) return false;
        List<BlockPos> lights = scan(p, 14, HorrorActions::isLight, 30);
        if (lights.isEmpty()) return false;
        flicker(p, lights, 4);
        SanityManager.add(p, -1.0F);
        return true;
    }

    public static boolean lightsOut(ServerPlayer p) {
        if (!ParallelConfig.COMMON.fakeBlocks.get()) return false;
        List<BlockPos> lights = scan(p, 16, HorrorActions::isLight, 80);
        if (lights.isEmpty()) return false;
        flicker(p, lights, 3);
        int hold = 20 * (6 + p.getRandom().nextInt(6));
        Scheduler.later(60, () -> lights.forEach(b -> Fx.fakeBlock(p, b, Blocks.AIR.defaultBlockState())));
        Scheduler.later(60 + hold, () -> lights.forEach(b -> Fx.restoreBlock(p, b)));
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, false));
        Fx.soundAt(p, SoundEvents.WARDEN_HEARTBEAT, 1.0F, 0.8F);
        SanityManager.add(p, -3.0F);
        return true;
    }

    private static void flicker(ServerPlayer p, List<BlockPos> pos, int cycles) {
        RandomSource r = p.getRandom();
        int t = 0;
        for (int i = 0; i < cycles; i++) {
            Scheduler.later(t, () -> pos.forEach(b -> Fx.fakeBlock(p, b, Blocks.AIR.defaultBlockState())));
            t += 2 + r.nextInt(4);
            Scheduler.later(t, () -> pos.forEach(b -> Fx.restoreBlock(p, b)));
            t += 2 + r.nextInt(6);
        }
    }

    public static boolean watchingPumpkin(ServerPlayer p) {
        if (!ParallelConfig.COMMON.fakeBlocks.get()) return false;
        Optional<Vec3> spot = SpawnHelper.findSpot(p, 6.0D, 10.0D, false, false);
        if (spot.isEmpty()) return false;
        BlockPos pos = BlockPos.containing(spot.get());
        Direction face = Direction.getNearest(p.getX() - pos.getX(), 0.0D, p.getZ() - pos.getZ());
        Fx.fakeBlock(p, pos, Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, face));
        Scheduler.later(20 * 12, () -> Fx.restoreBlock(p, pos));
        SanityManager.add(p, -2.0F);
        return true;
    }

    // ---------------------------------------------------------------- screen

    public static boolean glitch(ServerPlayer p) {
        ModNetwork.sendFx(p, Fx.GLITCH, 40 + p.getRandom().nextInt(40));
        Fx.soundAt(p, SoundEvents.WARDEN_AMBIENT, 0.7F, 0.5F);
        SanityManager.add(p, -1.5F);
        return true;
    }

    // ---------------------------------------------------------------- entities

    public static boolean spawnStalker(ServerPlayer p, boolean hunting) {
        if (!PlayerSetupData.isComplete(p) || hasHaunt(p) || !ShelterHelper.hasHome(p)) return false;
        Optional<Vec3> spot = ShelterHelper.findWindowSpot(p);
        if (spot.isEmpty()) return false;

        // The player chooses a creature style in the first-world setup; no age or ID is collected.
        if ("quad".equals(PlayerSetupData.getStalkerStyle(p))) {
            var stalker = SpawnHelper.spawn(ModEntities.QUAD_STALKER.get(), p, spot.get());
            if (stalker == null) return false;
            stalker.setHunting(false);
            return true;
        }
        StalkerEntity stalker = SpawnHelper.spawn(ModEntities.STALKER.get(), p, spot.get());
        if (stalker == null) return false;
        // Both watch and hunt events begin with the window-watching phase.
        stalker.setHunting(false);
        return true;
    }

    public static boolean stalkerWatch(ServerPlayer p) {
        return spawnStalker(p, false);
    }

    public static boolean stalkerHunt(ServerPlayer p) {
        return spawnStalker(p, false);
    }

    public static boolean virus(ServerPlayer p) {
        if (hasHaunt(p)) return false;
        Optional<Vec3> spot = SpawnHelper.findSpot(p, 9.0D, 15.0D, true, true);
        return spot.isPresent() && SpawnHelper.spawn(ModEntities.VIRUS.get(), p, spot.get()) != null;
    }

    private static <T extends HauntEntity> boolean spawnPrivate(EntityType<T> type, ServerPlayer p,
                                                                double min, double max, boolean dark, boolean behind) {
        if (hasHaunt(p)) return false;
        Optional<Vec3> spot = SpawnHelper.findSpot(p, min, max, dark, behind);
        return spot.isPresent() && SpawnHelper.spawn(type, p, spot.get()) != null;
    }

    public static boolean quadStalker(ServerPlayer p) {
        return spawnStalker(p, false);
    }

    public static boolean influence(ServerPlayer p) {
        return spawnPrivate(ModEntities.INFLUENCE.get(), p, 18.0D, 26.0D, false, false);
    }

    public static boolean despairCuller(ServerPlayer p) {
        if (p.serverLevel().getMaxLocalRawBrightness(p.blockPosition()) > 6) return false;
        return spawnPrivate(ModEntities.CULLER.get(), p, 8.0D, 14.0D, true, true);
    }

    public static boolean anguish(ServerPlayer p) {
        boolean ok = spawnPrivate(ModEntities.ANGUISH.get(), p, 28.0D, 38.0D, true, false);
        if (ok) Fx.soundAt(p, SoundEvents.GHAST_SCREAM, 0.6F, 0.5F);
        return ok;
    }

    public static boolean tormentor(ServerPlayer p) {
        if (hasHaunt(p)) return false;
        ServerLevel lvl = p.serverLevel();
        if (lvl.getMaxLocalRawBrightness(p.blockPosition()) > 9) return false;
        CompoundTag d = SanityManager.data(p);
        long now = lvl.getGameTime();
        if (d.contains("lastTormentor") && now - d.getLong("lastTormentor") < 3600L) return false;
        Optional<Vec3> spot = SpawnHelper.findSpot(p, 22.0D, 32.0D, true, false);
        if (spot.isEmpty()) return false;
        TormentorEntity t = SpawnHelper.spawn(ModEntities.TORMENTOR.get(), p, spot.get());
        if (t == null) return false;
        d.putLong("lastTormentor", now);
        Fx.soundAt(p, SoundEvents.ENDERMAN_STARE, 1.0F, 0.6F);
        ModNetwork.sendFx(p, Fx.SHAKE, 40);
        return true;
    }
}
