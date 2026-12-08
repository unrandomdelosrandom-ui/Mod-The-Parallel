package com.theparallel.entity;

import com.theparallel.director.Fx;
import com.theparallel.network.ModNetwork;
import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * Red, humanoid. Drains the player's health while they look directly at it; stops the instant
 * they look away or break line of sight. It still creeps closer the whole time, slowly and
 * relentlessly, following its last known trail rather than teleport-tracking through walls.
 */
public class AnguishEntity extends HauntEntity {
    /** Set by a nearby Entity of Influence to make this Anguish drain faster while it's active. */
    private float influenceMultiplier = 1.0F;
    private int watchedTicks;

    public AnguishEntity(EntityType<? extends AnguishEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    /** A noise means it now knows roughly where you are, even without a clear line of sight. */
    public void onNoiseHeard(ServerPlayer player) {
        if (!player.getUUID().equals(getTargetUUID()) || hasLineOfSight(player)) return;
        lastKnownPos = player.blockPosition();
        lastSensedTick = level().getGameTime();
    }

    public void setInfluenced(float multiplier) {
        this.influenceMultiplier = Math.max(this.influenceMultiplier, multiplier);
    }

    @Override
    protected void haunt(ServerPlayer t) {
        getLookControl().setLookAt(t, 90.0F, 90.0F);
        double dist = distanceTo(t);

        // The player's gaze is what hurts them here, not this creature's: isSeenBy(t) is true
        // whenever t is looking roughly at this entity with a clear line of sight.
        boolean watched = isSeenBy(t);
        if (watched) {
            watchedTicks++;
            float drain = 0.6F * influenceMultiplier;
            t.hurt(damageSources().magic(), drain);
            if (watchedTicks % 20 == 0) {
                SanityManager.add(t, -1.5F * influenceMultiplier);
            }
            if (watchedTicks % 60 == 0) {
                ModNetwork.sendFx(t, Fx.SHAKE, 24);
                Fx.soundAt(t, SoundEvents.GHAST_SCREAM, 0.7F * influenceMultiplier, 0.5F);
            }
        } else {
            watchedTicks = Math.max(0, watchedTicks - 2);
        }

        if (tickCount % 6 == 0) pursue(t, hasLineOfSight(t), 0.85D);
        ambientBark(t, "anguish_bark", SoundEvents.GHAST_AMBIENT, 0.5F);

        if (dist < 2.5D) {
            jumpscare(t, 3.0F, 20.0F);
        } else if (life > 20 * 50) {
            vanish();
        }

        // Reset per-tick so a one-time influence boost from a passing Entity of Influence fades
        // out instead of staying permanently stacked.
        influenceMultiplier = Math.max(1.0F, influenceMultiplier - 0.01F);
    }
}
