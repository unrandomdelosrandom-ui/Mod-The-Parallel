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

/** Slow, relentless. Cries out every few seconds (shaking your screen and draining sanity) while it creeps closer. */
public class AnguishEntity extends HauntEntity {
    public AnguishEntity(EntityType<? extends AnguishEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void haunt(ServerPlayer t) {
        getLookControl().setLookAt(t, 90.0F, 90.0F);
        double dist = distanceTo(t);

        if (tickCount % 60 == 0 && dist < 40.0D) {
            ModNetwork.sendFx(t, Fx.SHAKE, 30);
            Fx.soundAt(t, SoundEvents.GHAST_SCREAM, 0.8F, 0.5F);
            SanityManager.add(t, -2.0F);
        }
        if (tickCount % 6 == 0) getNavigation().moveTo(t, 0.85D);

        if (dist < 2.5D) {
            jumpscare(t, 3.0F, 20.0F);
        } else if (life > 20 * 50) {
            vanish();
        }
    }
}
