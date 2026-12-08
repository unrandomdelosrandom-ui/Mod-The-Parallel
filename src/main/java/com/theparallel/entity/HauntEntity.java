package com.theparallel.entity;

import com.theparallel.director.Fx;
import com.theparallel.director.VoiceLines;
import com.theparallel.network.ModNetwork;
import com.theparallel.registry.ModEffects;
import com.theparallel.sanity.SanityManager;
import com.theparallel.config.ParallelConfig;
import com.theparallel.qte.ColdBiomeHelper;
import com.theparallel.qte.QteManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * Base class for entities that only exist for ONE player: only that player can see them
 * (the renderer checks isVisibleTo) and only that player is ever their target.
 * They are never saved to disk.
 */
public abstract class HauntEntity extends PathfinderMob {
    private static final EntityDataAccessor<Optional<UUID>> TARGET =
            SynchedEntityData.defineId(HauntEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    protected int life;
    protected int seenTicks;
    private boolean homeDefenseAttempted;
    private boolean coldSpeedApplied;

    /** Last position this creature actually saw or heard its target at (not a live, omniscient lock). */
    protected BlockPos lastKnownPos;
    protected long lastSensedTick = Long.MIN_VALUE;
    /** Rolled once per spawn so no two haunts behave in lock-step; 0.75-1.25. */
    protected final float temperament = 0.75F + this.random.nextFloat() * 0.5F;

    protected HauntEntity(EntityType<? extends HauntEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TARGET, Optional.empty());
    }

    public void setTargetPlayer(Player p) {
        UUID previous = getTargetUUID();
        if (previous != null && previous.equals(p.getUUID())) return;
        if (previous != null) com.theparallel.director.HauntRegistry.unregister(previous, this);
        this.entityData.set(TARGET, Optional.of(p.getUUID()));
        if (!level().isClientSide) com.theparallel.director.HauntRegistry.register(p.getUUID(), this);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        UUID id = getTargetUUID();
        if (id != null && !level().isClientSide) com.theparallel.director.HauntRegistry.unregister(id, this);
        super.remove(reason);
    }

    @Nullable
    public UUID getTargetUUID() {
        return this.entityData.get(TARGET).orElse(null);
    }

    public boolean isVisibleTo(Player viewer) {
        UUID id = getTargetUUID();
        return id != null && id.equals(viewer.getUUID());
    }

    @Nullable
    protected ServerPlayer targetPlayer() {
        UUID id = getTargetUUID();
        if (id == null) return null;
        Player p = level().getPlayerByUUID(id);
        return p instanceof ServerPlayer sp ? sp : null;
    }

    /** Called every tick on the server while the target exists. */
    protected abstract void haunt(ServerPlayer target);

    /**
     * Smarter pursuit: while the target is actually sensed (seen or recently heard) it chases the
     * live position and remembers it; once it loses the trail it walks to the last known spot
     * instead of tracking through walls, and gives up once it searches that spot and finds nothing.
     * Returns true while it is still actively on the trail (sensed or searching).
     */
    protected boolean pursue(ServerPlayer target, boolean sensed, double speed) {
        if (sensed) {
            // Lead the target a little in the direction it's currently moving, instead of just
            // remembering the exact spot it stood in: the instant it breaks line of sight, this
            // creature is already heading toward where the player is likely running to next, not
            // where they used to be.
            Vec3 vel = target.getDeltaMovement();
            double leadX = Mth.clamp(vel.x * 20.0D, -4.0D, 4.0D);
            double leadZ = Mth.clamp(vel.z * 20.0D, -4.0D, 4.0D);
            lastKnownPos = BlockPos.containing(target.getX() + leadX, target.getY(), target.getZ() + leadZ);
            lastSensedTick = level().getGameTime();
            getNavigation().moveTo(target, speed * temperament);
            return true;
        }
        boolean stillFresh = level().getGameTime() - lastSensedTick < 70L;
        if (lastKnownPos != null) {
            if (blockPosition().distSqr(lastKnownPos) > 3.0D) {
                getNavigation().moveTo(lastKnownPos.getX() + 0.5D, lastKnownPos.getY(), lastKnownPos.getZ() + 0.5D,
                        speed * temperament);
                return stillFresh;
            }
            lastKnownPos = null;
        }
        getNavigation().stop();
        return false;
    }

    /** A short, non-recording microphone noise event reached this entity. */
    public void onNoiseHeard(ServerPlayer player) { }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        life++;
        UUID id = getTargetUUID();
        if (id == null) {
            // spawned by egg or /summon: adopt the nearest player
            Player near = level().getNearestPlayer(this, 40.0D);
            if (near == null) {
                discard();
                return;
            }
            setTargetPlayer(near);
            return;
        }
        ServerPlayer target = targetPlayer();
        if (target == null || !target.isAlive()) {
            discard();
            return;
        }

        if (!coldSpeedApplied && ColdBiomeHelper.isColdBiome(level(), blockPosition())) {
            AttributeInstance speed = getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) speed.setBaseValue(speed.getBaseValue() * 0.65D);
            coldSpeedApplied = true;
        }

        if (QteManager.isBusy(target)) {
            getNavigation().stop();
            return;
        }

        boolean playerIsIndoors = !target.serverLevel().canSeeSky(target.blockPosition());
        if (!homeDefenseAttempted && isPhysicalThreat() && playerIsIndoors && distanceTo(target) <= 5.0D) {
            getNavigation().stop();
            if (QteManager.startHomeDefense(this, target)) {
                homeDefenseAttempted = true;
                return;
            }
        }
        haunt(target);
    }

    /** Whether this haunt can physically force its way into the player's shelter. */
    protected boolean isPhysicalThreat() {
        return true;
    }

    public void onHomeDefenseResult(boolean success, ServerPlayer player) {
        if (success) {
            VoiceLines.say(player, "home_defended");
            vanish();
        } else {
            VoiceLines.say(player, "home_breached");
        }
    }

    public void onEscapeResult(boolean success, ServerPlayer player, float damage, float sanityLoss) {
        if (success) {
            VoiceLines.say(player, "escape_success");
            SanityManager.add(player, 4.0F);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, false, false, true));
            vanish();
        } else {
            VoiceLines.say(player, "escape_failed");
            applyJumpscare(player, damage, sanityLoss);
        }
    }

    /** True if the player is looking roughly at this entity with a clear line of sight. */
    protected boolean isSeenBy(Player p) {
        Vec3 view = p.getViewVector(1.0F);
        Vec3 to = getEyePosition().subtract(p.getEyePosition());
        double d = to.length();
        if (d < 0.001D) return true;
        double dot = view.dot(to.scale(1.0D / d));
        return dot > 0.92D && p.hasLineOfSight(this);
    }

    public void vanish() {
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0D, getZ(), 20, 0.3D, 0.8D, 0.3D, 0.01D);
        }
        discard();
    }

    /**
     * Small, flavor-only lines said while actively hunting - a breath, a word, nothing that
     * changes anything. Rolled on a loose cadence so creatures don't all bark in lockstep, and
     * skipped more often than not so it stays unpredictable instead of being a metronome.
     */
    protected void ambientBark(ServerPlayer target, String key, net.minecraft.sounds.SoundEvent sound, float volume) {
        if (life < 40 || life % 140 != 0) return;
        if (random.nextFloat() > 0.4F) return;
        VoiceLines.say(target, key, sound, volume);
    }

    protected void jumpscare(ServerPlayer t, float damage, float sanityLoss) {
        if (QteManager.isBusy(t)) return;
        if (QteManager.startEscape(this, t, damage, sanityLoss)) return;
        applyJumpscare(t, damage, sanityLoss);
    }

    private void applyJumpscare(ServerPlayer t, float damage, float sanityLoss) {
        ModNetwork.sendFx(t, Fx.JUMPSCARE, 30);
        Fx.soundAt(t, SoundEvents.ENDERMAN_SCREAM, 1.0F, 0.55F);
        SanityManager.add(t, -sanityLoss);
        t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, false));
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false, false));
        t.addEffect(new MobEffectInstance(ModEffects.PARANOIA.get(), 1200, 0, false, true, true));
        float dmg = damage * ParallelConfig.COMMON.damageMultiplier.get().floatValue();
        if (dmg > 0.0F) {
            t.hurt(damageSources().mobAttack(this), dmg);
        }
        vanish();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        return false;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }
}
