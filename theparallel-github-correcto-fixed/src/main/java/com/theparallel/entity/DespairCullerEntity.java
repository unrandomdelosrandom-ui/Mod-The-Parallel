package com.theparallel.entity;

import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Preys on the despairing: only closes in when your sanity is low AND you are in the dark. Light holds it back. */
public class DespairCullerEntity extends HauntEntity {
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

    @Override
    protected void haunt(ServerPlayer t) {
        getLookControl().setLookAt(t, 90.0F, 90.0F);
        float sanity = SanityManager.get(t);
        int light = level().getMaxLocalRawBrightness(t.blockPosition());
        boolean despairing = sanity < 40.0F && light <= 4;

        if (despairing) {
            if (tickCount % 4 == 0) getNavigation().moveTo(t, 1.25D);
        } else {
            getNavigation().stop();
        }

        if (distanceTo(t) < 2.0D && sanity < 40.0F) {
            jumpscare(t, 5.0F, 12.0F);
        } else if (life > 20 * 50 || (sanity >= 40.0F && life > 20 * 20)) {
            vanish();
        }
    }
}
