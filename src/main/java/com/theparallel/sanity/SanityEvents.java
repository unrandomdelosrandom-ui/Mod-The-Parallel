package com.theparallel.sanity;

import com.theparallel.TheParallel;
import com.theparallel.config.ParallelConfig;
import com.theparallel.dimension.ParallelDimension;
import com.theparallel.director.HauntRegistry;
import com.theparallel.director.HorrorDirector;
import com.theparallel.entity.HauntEntity;
import com.theparallel.network.ModNetwork;
import com.theparallel.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class SanityEvents {
    private SanityEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0 || sp.isSpectator()) return;

        CompoundTag d = SanityManager.data(sp);
        boolean inParallel = ParallelDimension.isIn(sp);
        if (!inParallel && d.getBoolean("inParallel")) {
            d.putBoolean("inParallel", false);
        }

        if (!sp.isCreative()) {
            tickSanity(sp, inParallel);
        }

        if (inParallel) {
            int t = d.getInt("parallelTicks") + 1;
            d.putInt("parallelTicks", t);
            if (t >= ParallelConfig.COMMON.parallelSeconds.get()) {
                ParallelDimension.exit(sp);
                return;
            }
        } else if (ParallelConfig.COMMON.allowBreakdown.get()
                && !sp.isCreative() && SanityManager.get(sp) <= 2.0F) {
            ParallelDimension.enter(sp);
            return;
        }

        HorrorDirector.tick(sp);
    }

    private static void tickSanity(ServerPlayer p, boolean parallel) {
        ServerLevel lvl = p.serverLevel();
        BlockPos pos = p.blockPosition();
        float d = -0.01F; // creeping dread

        int light = lvl.getMaxLocalRawBrightness(pos);
        if (light <= 3) d -= 0.12F;
        else if (light <= 7) d -= 0.04F;
        else if (light >= 11) d += 0.15F;

        if (!lvl.canSeeSky(pos) && pos.getY() < lvl.getSeaLevel() - 10) d -= 0.03F;
        if (lvl.isNight() && lvl.canSeeSky(pos)) d -= 0.03F;
        if (parallel) d -= 0.25F;
        if (p.hasEffect(ModEffects.INFECTION.get())) d -= 0.2F;

        // Reuses the cached per-player haunt registry instead of a fresh world AABB scan: this
        // already ran once a second for every player before, so this is the same check for free.
        List<HauntEntity> haunts = HauntRegistry.all(p.getUUID());
        if (!haunts.isEmpty()) d -= 0.4F;
        sendProximity(p, haunts);

        List<Player> others = lvl.getEntitiesOfClass(Player.class, p.getBoundingBox().inflate(8.0D),
                o -> o != p && !o.isSpectator());
        if (!others.isEmpty()) d += 0.12F;

        if (p.isSleeping()) d += 1.0F;

        if (d < 0) d *= ParallelConfig.COMMON.sanityDrain.get().floatValue();
        if (d != 0.0F) SanityManager.add(p, d);
    }

    /** Lets the client's CRT overlay react to how close the nearest haunt actually is, not just overall sanity. */
    private static void sendProximity(ServerPlayer p, List<HauntEntity> haunts) {
        float nearest = Float.MAX_VALUE;
        for (HauntEntity h : haunts) {
            float dist = h.distanceTo(p);
            if (dist < nearest) nearest = dist;
        }
        float value = nearest == Float.MAX_VALUE ? 0.0F
                : net.minecraft.util.Mth.clamp(1.0F - nearest / 20.0F, 0.0F, 1.0F);
        ModNetwork.sendProximity(p, value);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            ModNetwork.sendSanity(sp, SanityManager.get(sp));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        HorrorDirector.forget(e.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp) {
            ModNetwork.sendSanity(sp, SanityManager.get(sp));
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        CompoundTag old = e.getOriginal().getPersistentData().getCompound(SanityManager.ROOT);
        CompoundTag copy = old.copy();
        if (e.isWasDeath()) {
            copy.putFloat("sanity", 60.0F);
            copy.putBoolean("inParallel", false);
            copy.putInt("parallelTicks", 0);
        }
        e.getEntity().getPersistentData().put(SanityManager.ROOT, copy);
    }

    @SubscribeEvent
    public static void onWake(PlayerWakeUpEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp && !e.wakeImmediately()) {
            SanityManager.add(sp, 30.0F);
        }
    }
}
