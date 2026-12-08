package com.theparallel.effect;

import com.theparallel.director.Fx;
import com.theparallel.network.ModNetwork;
import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class InfectionEffect extends MobEffect {
    public InfectionEffect() {
        super(MobEffectCategory.HARMFUL, 0x1AFF66);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity instanceof ServerPlayer p) {
            SanityManager.add(p, -1.2F * (amplifier + 1));
            if (p.getRandom().nextInt(4) == 0) {
                ModNetwork.sendFx(p, Fx.GLITCH, 20);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 40 == 0;
    }
}
