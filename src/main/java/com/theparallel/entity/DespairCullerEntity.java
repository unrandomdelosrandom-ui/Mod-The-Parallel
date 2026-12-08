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
 * A hunter. Closes in when your sanity is low AND you are in the dark, OR when your health is
 * low regardless of light. Growls a clear warning a couple of seconds before it can actually
 * hit you, so a death from it is always something the player had a moment to react to.
 */
public class DespairCullerEntity extends HauntEntity {
    private static final int WARNING_TICKS = 40;
    private int closeTicks;
    private boolean warned;

    public DespairCullerEntity(EntityType<? extends DespairCullerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    /** A noise means it now knows roughly where you are, even in the dark where it couldn't see you. */
    public void onNoiseHeard(ServerPlayer player) {
        if (!player.getUUID().equals(getTargetUUID()) || hasLineOfSight(player)) return;
        lastKnownPos = player.blockPosition();
        lastSensedTick = level().getGameTime();
    }

    private boolean preyingOnDespair(ServerPlayer t) {
        float sanity = SanityManager.get(t);
        int light = level().getMaxLocalRawBrightness(t.blockPosition());
        boolean lowSanity = sanity < 40.0F && light <= 4;
        boolean lowHealth = t.getHealth() <= t.getMaxHealth() * 0.3F;
        return lowSanity || lowHealth;
    }

    @Override
    protected void haunt(ServerPlayer t) {
        getLookControl().setLookAt(t, 90.0F, 90.0F);
        boolean despairing = preyingOnDespair(t);
        double dist = distanceTo(t);

        if (despairing) {
            if (tickCount % 4 == 0) pursue(t, hasLineOfSight(t), 1.25D);
            ambientBark(t, "culler_bark", SoundEvents.WOLF_GROWL, 0.45F);
            if (dist < 9.0D) {
                closeTicks++;
                if (!warned && closeTicks >= WARNING_TICKS - 20) {
                    warned = true;
                    ModNetwork.sendFx(t, Fx.SHAKE, 14);
                    Fx.soundAt(t, SoundEvents.WOLF_GROWL, 1.0F, 0.4F);
                }
            } else {
                closeTicks = Math.max(0, closeTicks - 2);
                warned = false;
            }
        } else {
            getNavigation().stop();
            closeTicks = 0;
            warned = false;
        }

        // Only an actual attack once it has been close and growling for a beat: never a silent,
        // unavoidable hit out of nowhere.
        if (dist < 2.0D && closeTicks >= WARNING_TICKS) {
            jumpscare(t, 5.0F, 12.0F);
        } else if (life > 20 * 50 || (!despairing && life > 20 * 20)) {
            vanish();
        }
    }
}
