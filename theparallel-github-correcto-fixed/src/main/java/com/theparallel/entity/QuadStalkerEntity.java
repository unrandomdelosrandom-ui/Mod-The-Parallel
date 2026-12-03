package com.theparallel.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Faster, tougher hunting stalker: only moves when you are not looking, but covers ground much faster. */
public class QuadStalkerEntity extends StalkerEntity {
    public QuadStalkerEntity(EntityType<? extends QuadStalkerEntity> type, Level level) {
        super(type, level);
        this.hunting = true;
        this.chaseSpeed = 1.9D;
        this.scareDamage = 6.0F;
        this.banishTicks = 140;
    }
}
