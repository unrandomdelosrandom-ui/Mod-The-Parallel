package com.theparallel.entity;

import com.theparallel.director.Fx;
import com.theparallel.network.ModNetwork;
import com.theparallel.registry.ModEffects;
import com.theparallel.sanity.SanityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Stands still. If you make eye contact for ~1.5s it infects you (Infection effect + glitching), then vanishes. */
public class VirusEntity extends HauntEntity {
    private boolean infected;

    public VirusEntity(EntityType<? extends VirusEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // silent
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
        seenTicks = seen ? seenTicks + 1 : Math.max(0, seenTicks - 1);

        if (seenTicks >= 30 && !infected) {
            infected = true;
            t.addEffect(new MobEffectInstance(ModEffects.INFECTION.get(), 20 * 30, 0, false, true, true));
            ModNetwork.sendFx(t, Fx.GLITCH, 80);
            SanityManager.add(t, -6.0F);
            Fx.soundAt(t, SoundEvents.WARDEN_NEARBY_CLOSE, 1.0F, 0.5F);
        }
        if (seenTicks > 45 || life > 20 * 35) vanish();
    }
}
