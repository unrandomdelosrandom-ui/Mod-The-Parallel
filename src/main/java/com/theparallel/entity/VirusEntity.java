package com.theparallel.entity;

import com.theparallel.director.Fx;
import com.theparallel.network.ModNetwork;
import com.theparallel.qte.ShelterHelper;
import com.theparallel.registry.ModEffects;
import com.theparallel.sanity.SanityManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A still, infected apparition that attacks the shelter's light before infecting its watcher.
 * If a Stalker is also hunting the same player nearby, the Virus feeds it anomalies: extra
 * screen glitches and a brief shake, as if its presence is corrupting the other haunt too.
 */
public class VirusEntity extends HauntEntity {
    private boolean infected;
    private boolean homeAttackDone;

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
    protected void playStepSound(BlockPos pos, BlockState state) { }

    @Override
    protected boolean isPhysicalThreat() { return false; }

    @Override
    protected void haunt(ServerPlayer target) {
        getLookControl().setLookAt(target, 90.0F, 90.0F);
        getNavigation().stop();

        if (!homeAttackDone && ShelterHelper.hasHome(target)) {
            homeAttackDone = true;
            target.sendSystemMessage(Component.translatable("message.theparallel.virus_whisper"));
            int torchesBroken = ShelterHelper.breakHomeTorches(target);
            Fx.soundAt(target, SoundEvents.WARDEN_ROAR, 3.8F, 0.58F);
            ModNetwork.sendFx(target, Fx.SHAKE, 48);
            ModNetwork.sendFx(target, Fx.GLITCH, 55);
            if (torchesBroken > 0) {
                target.sendSystemMessage(Component.translatable("message.theparallel.virus_torches", torchesBroken));
                SanityManager.add(target, -4.0F);
            } else {
                target.sendSystemMessage(Component.translatable("message.theparallel.virus_roar"));
            }
        }

        if (life % 80 == 0) corruptNearbyStalker(target);

        boolean seen = isSeenBy(target);
        seenTicks = seen ? seenTicks + 1 : Math.max(0, seenTicks - 1);
        if (seenTicks >= 30 && !infected) {
            infected = true;
            target.addEffect(new MobEffectInstance(ModEffects.INFECTION.get(), 20 * 30, 0, false, true, true));
            ModNetwork.sendFx(target, Fx.GLITCH, 80);
            SanityManager.add(target, -6.0F);
            Fx.soundAt(target, SoundEvents.WARDEN_NEARBY_CLOSE, 1.2F, 0.5F);
        }
        if (seenTicks > 45 || life > 20 * 40) vanish();
    }

    /** The Virus's presence corrupts a nearby Stalker hunting the same player, if there is one. */
    private void corruptNearbyStalker(ServerPlayer target) {
        for (StalkerEntity stalker : com.theparallel.director.HauntRegistry.ofType(target.getUUID(), StalkerEntity.class)) {
            if (distanceTo(stalker) > 28.0D) continue;
            ModNetwork.sendFx(target, Fx.GLITCH, 30);
            ModNetwork.sendFx(target, Fx.SHAKE, 10);
            break;
        }
    }
}
