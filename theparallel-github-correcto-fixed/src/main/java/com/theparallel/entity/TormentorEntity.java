package com.theparallel.entity;

import com.theparallel.director.SpawnHelper;
import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.level.Level;

/**
 * A relentless hunter, slightly faster than a sprinting player.
 * Counterplay: bright light (>=12) for 3 seconds makes it recoil; hitting it makes it blink away.
 * It only ever attacks its own target and vanishes after hitting.
 */
public class TormentorEntity extends HauntEntity {
    private int lightTicks;

    public TormentorEntity(EntityType<? extends TormentorEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
    }

    @Override
    protected void haunt(ServerPlayer t) {
        if (tickCount % 10 == 0) setTarget(t);

        int light = level().getMaxLocalRawBrightness(t.blockPosition());
        if (light >= 12) {
            lightTicks++;
            if (lightTicks > 60) {
                SanityManager.add(t, 4.0F);
                vanish();
                return;
            }
        } else {
            lightTicks = Math.max(0, lightTicks - 1);
        }

        if (life > 20 * 45) vanish();
    }

    @Override
    public boolean doHurtTarget(Entity victim) {
        if (victim instanceof ServerPlayer sp && sp.getUUID().equals(getTargetUUID())) {
            jumpscare(sp, 6.0F, 16.0F);
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurt(source, amount);
        }
        ServerPlayer t = targetPlayer();
        if (!level().isClientSide && t != null) {
            SpawnHelper.findSpot(t, 10.0D, 16.0D, false, true).ifPresent(v -> {
                moveTo(v.x, v.y, v.z);
                getNavigation().stop();
            });
        }
        return false;
    }
}
