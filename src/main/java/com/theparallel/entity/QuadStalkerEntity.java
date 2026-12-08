package com.theparallel.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Low, fast variant; it also waits at a window before starting its hunt. */
public class QuadStalkerEntity extends StalkerEntity {
    public QuadStalkerEntity(EntityType<? extends QuadStalkerEntity> type, Level level) {
        super(type, level);
        this.hunting = false;
        this.chaseSpeed = 1.72D;
        this.scareDamage = 5.0F;
        this.banishTicks = 115;
    }

    @Override
    public void setHunting(boolean hunting) {
        super.setHunting(hunting);
    }
}
