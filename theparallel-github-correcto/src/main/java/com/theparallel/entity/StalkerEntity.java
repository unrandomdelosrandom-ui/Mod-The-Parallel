package com.theparallel.entity;

import com.theparallel.director.Fx;
import com.theparallel.network.ModNetwork;
import com.theparallel.sanity.SanityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Two modes:
 *  - watcher: stands far away and stares. Vanishes if you stare back too long or get close.
 *  - hunting: moves only while you are NOT looking at it. Reaching you = jumpscare.
 */
public class StalkerEntity extends HauntEntity {
    protected boolean hunting;
    protected double chaseSpeed = 1.35D;
    protected float scareDamage = 4.0F;
    protected int banishTicks = 100;
    private boolean noticed;

    public StalkerEntity(EntityType<? extends StalkerEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    public void setHunting(boolean hunting) {
        this.hunting = hunting;
    }

    @Override
    protected boolean isPhysicalThreat() {
        return hunting;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // silent
    }

    @Override
    protected void haunt(ServerPlayer t) {
        getLookControl().setLookAt(t, 90.0F, 90.0F);
        boolean seen = isSeenBy(t);
        double dist = distanceTo(t);
        seenTicks = seen ? seenTicks + 1 : Math.max(0, seenTicks - 2);

        if (seen && !noticed) {
            noticed = true;
            SanityManager.add(t, -2.0F);
            ModNetwork.sendFx(t, Fx.SHAKE, 12);
        }

        if (!hunting) {
            getNavigation().stop();
            boolean stareLost = seenTicks > 60 || dist < 7.0D;
            if (stareLost) SanityManager.add(t, -3.0F);
            if (stareLost || life > 20 * 40) vanish();
            return;
        }

        if (seen) {
            getNavigation().stop();
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            if (seenTicks > banishTicks) {
                SanityManager.add(t, 3.0F);
                vanish();
                return;
            }
        } else if (tickCount % 4 == 0) {
            getNavigation().moveTo(t, chaseSpeed);
        }

        if (dist < 2.2D) {
            jumpscare(t, scareDamage, 18.0F);
        } else if (life > 20 * 70) {
            vanish();
        }
    }
}
