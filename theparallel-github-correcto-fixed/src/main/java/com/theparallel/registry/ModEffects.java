package com.theparallel.registry;

import com.theparallel.TheParallel;
import com.theparallel.effect.InfectionEffect;
import com.theparallel.effect.ParanoiaEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, TheParallel.MODID);

    public static final RegistryObject<MobEffect> INFECTION = EFFECTS.register("infection", InfectionEffect::new);
    public static final RegistryObject<MobEffect> PARANOIA = EFFECTS.register("paranoia", ParanoiaEffect::new);

    private ModEffects() {}
}
