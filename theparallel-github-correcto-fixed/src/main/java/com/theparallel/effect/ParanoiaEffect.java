package com.theparallel.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker effect: while active, the horror director runs events twice as often. */
public class ParanoiaEffect extends MobEffect {
    public ParanoiaEffect() {
        super(MobEffectCategory.HARMFUL, 0xA0A0C8);
    }
}
