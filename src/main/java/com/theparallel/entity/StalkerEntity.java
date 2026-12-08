package com.theparallel.entity;

import com.theparallel.director.Fx;
import com.theparallel.director.VoiceLines;
import com.theparallel.network.ModNetwork;
import com.theparallel.sanity.SanityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Watches through a nearby window before beginning a pursuit. During the hunt it moves when unseen. */
public class StalkerEntity extends HauntEntity {
    protected boolean hunting;
    protected double chaseSpeed = 1.25D;
    protected float scareDamage = 4.0F;
    protected int banishTicks = 100;
    private int watchTicks;
    private boolean windowWhispered;

    public StalkerEntity(EntityType<? extends StalkerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    public void setHunting(boolean hunting) {
        this.hunting = hunting;
    }


    @Override
    public void onNoiseHeard(ServerPlayer player) {
        if (!player.getUUID().equals(getTargetUUID()) || hunting || hasLineOfSight(player)) return;
        hunting = true;
        lastKnownPos = player.blockPosition();
        lastSensedTick = level().getGameTime();
        VoiceLines.say(player, "stalker_heard", SoundEvents.SCULK_SENSOR_CLICKING, 0.8F);
    }

    @Override
    protected boolean isPhysicalThreat() {
        return hunting;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // It should be almost silent while watching.
    }

    @Override
    protected void haunt(ServerPlayer target) {
        getLookControl().setLookAt(target, 90.0F, 90.0F);
        double distance = distanceTo(target);
        boolean seen = isSeenBy(target);

        if (!hunting) {
            getNavigation().stop();
            watchTicks++;
            seenTicks = seen ? seenTicks + 1 : Math.max(0, seenTicks - 1);

            if (seen && !windowWhispered && watchTicks > 40) {
                windowWhispered = true;
                VoiceLines.say(target, "stalker_window", SoundEvents.ENDERMAN_STARE, 0.5F);
                SanityManager.add(target, -2.0F);
            }

            // Give the player time to notice the silhouette at the window before it attacks.
            if (watchTicks >= 20 * 22 || (seenTicks >= 100 && watchTicks >= 20 * 7) || distance < 4.0D) {
                hunting = true;
                seenTicks = 0;
                ModNetwork.sendFx(target, Fx.SHAKE, 18);
                VoiceLines.say(target, "stalker_hunt", SoundEvents.RAVAGER_ROAR, 0.85F);
            } else if (life > 20 * 75) {
                vanish();
            }
            return;
        }

        if (seen) {
            getNavigation().stop();
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            seenTicks++;
            if (seenTicks > banishTicks) {
                SanityManager.add(target, 2.0F);
                vanish();
                return;
            }
        } else {
            seenTicks = Math.max(0, seenTicks - 2);
            if (tickCount % 2 == 0) pursue(target, hasLineOfSight(target), chaseSpeed);
            ambientBark(target, "stalker_bark", SoundEvents.ENDERMAN_AMBIENT, 0.5F);
        }

        if (distance < 2.15D) {
            jumpscare(target, scareDamage, 16.0F);
        } else if (life > 20 * 80) {
            vanish();
        }
    }
}
