package com.theparallel.entity;

import com.theparallel.director.HorrorActions;
import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * Stands far away and never moves. While you look at it your sanity drains and it "influences" you
 * with fake sounds and messages. Leave its line of sight to lose it.
 */
public class InfluenceEntity extends HauntEntity {
    private int lostTicks;

    public InfluenceEntity(EntityType<? extends InfluenceEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected boolean isPhysicalThreat() {
        return false;
    }

    @Override
    protected void haunt(ServerPlayer t) {
        getLookControl().setLookAt(t, 90.0F, 90.0F);
        getNavigation().stop();
        boolean seen = isSeenBy(t);
        lostTicks = seen ? 0 : lostTicks + 1;

        if (seen) {
            SanityManager.add(t, -0.05F);
            if (life % 100 == 0) {
                switch (random.nextInt(3)) {
                    case 0 -> HorrorActions.fakeChat(t);
                    case 1 -> HorrorActions.glitch(t);
                    default -> HorrorActions.footsteps(t);
                }
            }
        }
        if (distanceTo(t) < 6.0D || lostTicks > 200 || life > 20 * 40) vanish();
    }
}
