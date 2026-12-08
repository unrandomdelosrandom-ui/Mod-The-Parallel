package com.theparallel.entity;

import com.theparallel.config.ParallelConfig;
import com.theparallel.director.Fx;
import com.theparallel.director.VoiceLines;
import com.theparallel.network.ModNetwork;
import com.theparallel.qte.QteManager;
import com.theparallel.sanity.SanityManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;

/** A direct pursuer that speaks, offers one escape QTE, then performs a slow non-graphic attack sequence. */
public class TormentorEntity extends HauntEntity {
    private int lightTicks;
    private boolean spokeAtRange;
    private boolean spokeAtClose;
    private boolean escapeStarted;
    private int executionTicks = -1;
    private int executionBeat;
    private boolean heardNoise;

    public TormentorEntity(EntityType<? extends TormentorEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 72.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
    }

    @Override
    public void onNoiseHeard(ServerPlayer player) {
        if (!player.getUUID().equals(getTargetUUID()) || hasLineOfSight(player) || heardNoise) return;
        heardNoise = true;
        lastKnownPos = player.blockPosition();
        lastSensedTick = level().getGameTime();
        VoiceLines.say(player, "tormentor_heard", SoundEvents.SCULK_SENSOR_CLICKING, 1.0F);
    }

    @Override
    protected void haunt(ServerPlayer target) {
        getLookControl().setLookAt(target, 90.0F, 90.0F);
        if (!heardNoise && !hasLineOfSight(target)) {
            getNavigation().stop();
            return;
        }

        if (executionTicks >= 0) {
            tickExecution(target);
            return;
        }

        int light = level().getMaxLocalRawBrightness(target.blockPosition());
        if (light >= 12) {
            lightTicks++;
            if (lightTicks > 60) {
                VoiceLines.say(target, "tormentor_light", null, 0.0F);
                SanityManager.add(target, 4.0F);
                vanish();
                return;
            }
        } else {
            lightTicks = Math.max(0, lightTicks - 1);
        }

        double distance = distanceTo(target);
        if (!spokeAtRange && distance < 14.0D) {
            spokeAtRange = true;
            VoiceLines.say(target, "tormentor_line_1", SoundEvents.ENDERMAN_AMBIENT, 1.0F);
        }
        if (!spokeAtClose && distance < 6.0D) {
            spokeAtClose = true;
            ModNetwork.sendFx(target, Fx.SHAKE, 24);
            VoiceLines.say(target, "tormentor_line_2", SoundEvents.WARDEN_HEARTBEAT, 1.4F);
        }

        // Chase its last known trail instead of beelining through walls when it can't actually see you.
        if (tickCount % 2 == 0) pursue(target, hasLineOfSight(target), 1.5D);
        ambientBark(target, "tormentor_bark", SoundEvents.ENDERMAN_AMBIENT, 0.55F);

        if (distance < 2.35D && !escapeStarted) {
            escapeStarted = true;
            VoiceLines.say(target, "tormentor_grab", null, 0.0F);
            ModNetwork.sendFx(target, Fx.SHAKE, 32);
            if (!QteManager.startEscape(this, target, 0.0F, 0.0F)) beginExecution(target);
        }

        if (life > 20 * 90) vanish();
    }

    @Override
    /** True while this Tormentor is in its slow, non-graphic execution sequence on its target. */
    public boolean isExecuting() {
        return executionTicks >= 0;
    }

    /** Called when the player manages to talk their way out of the execution sequence (see PleaListener). */
    public void releaseFromExecution(ServerPlayer target) {
        if (executionTicks < 0) return;
        executionTicks = -1;
        VoiceLines.say(target, "tormentor_release", SoundEvents.ENDERMAN_TELEPORT, 1.0F);
        SanityManager.add(target, 6.0F);
        vanish();
    }

    public void onEscapeResult(boolean success, ServerPlayer player, float damage, float sanityLoss) {
        if (success) {
            VoiceLines.say(player, "tormentor_escape", null, 0.0F);
            SanityManager.add(player, 3.0F);
            vanish();
        } else {
            beginExecution(player);
        }
    }

    private void beginExecution(ServerPlayer target) {
        if (executionTicks >= 0) return;
        executionTicks = 0;
        executionBeat = 0;
        getNavigation().stop();
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 150, 2, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false, true));
        ModNetwork.sendFx(target, Fx.BLACKOUT, 24);
        VoiceLines.say(target, "tormentor_line_3", SoundEvents.WARDEN_ROAR, 1.6F);
    }

    private void tickExecution(ServerPlayer target) {
        getNavigation().stop();
        getLookControl().setLookAt(target, 90.0F, 90.0F);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 2, false, false, true));
        if (executionTicks % 20 == 0 && executionBeat < 6) {
            if (executionBeat > 0) {
                float damage = 3.0F * ParallelConfig.COMMON.damageMultiplier.get().floatValue();
                if (damage > 0.0F) target.hurt(damageSources().mobAttack(this), damage);
                ModNetwork.sendFx(target, Fx.SHAKE, 9);
                Fx.soundAt(target, SoundEvents.WARDEN_HEARTBEAT, 1.4F, 0.45F + executionBeat * 0.04F);
            }
            VoiceLines.say(target, "tormentor_pressure_" + Math.min(executionBeat, 3), null, 0.0F);
            executionBeat++;
        }
        executionTicks++;
        if (!target.isAlive()) {
            vanish();
            return;
        }
        if (executionTicks >= 140) {
            float finalDamage = 7.0F * ParallelConfig.COMMON.damageMultiplier.get().floatValue();
            if (finalDamage > 0.0F) target.hurt(damageSources().mobAttack(this), finalDamage);
            VoiceLines.say(target, "tormentor_end", SoundEvents.WARDEN_DEATH, 1.0F);
            vanish();
        }
    }
}
