package com.theparallel.item;

import com.theparallel.registry.ModEffects;
import com.theparallel.sanity.SanityManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PillItem extends Item {
    public PillItem(Item.Properties props) {
        super(props.food(new FoodProperties.Builder().alwaysEat().nutrition(0).saturationMod(0.0F).fast().build()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp) {
            SanityManager.add(sp, 35.0F);
            sp.removeEffect(ModEffects.INFECTION.get());
            sp.removeEffect(ModEffects.PARANOIA.get());
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 0));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
