package com.theparallel.registry;

import com.theparallel.TheParallel;
import com.theparallel.entity.AnguishEntity;
import com.theparallel.entity.DespairCullerEntity;
import com.theparallel.entity.InfluenceEntity;
import com.theparallel.entity.QuadStalkerEntity;
import com.theparallel.entity.StalkerEntity;
import com.theparallel.entity.TormentorEntity;
import com.theparallel.entity.VirusEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheParallel.MODID);

    public static final RegistryObject<EntityType<StalkerEntity>> STALKER = ENTITIES.register("stalker",
            () -> EntityType.Builder.of(StalkerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.1F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":stalker"));

    public static final RegistryObject<EntityType<TormentorEntity>> TORMENTOR = ENTITIES.register("tormentor",
            () -> EntityType.Builder.of(TormentorEntity::new, MobCategory.MISC)
                    .sized(0.7F, 2.4F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":tormentor"));

    public static final RegistryObject<EntityType<VirusEntity>> VIRUS = ENTITIES.register("virus",
            () -> EntityType.Builder.of(VirusEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":virus"));

    public static final RegistryObject<EntityType<QuadStalkerEntity>> QUAD_STALKER = ENTITIES.register("quadrupedal_stalker",
            () -> EntityType.Builder.of(QuadStalkerEntity::new, MobCategory.MISC)
                    .sized(0.9F, 1.5F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":quadrupedal_stalker"));

    public static final RegistryObject<EntityType<InfluenceEntity>> INFLUENCE = ENTITIES.register("entity_of_influence",
            () -> EntityType.Builder.of(InfluenceEntity::new, MobCategory.MISC)
                    .sized(0.6F, 3.2F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":entity_of_influence"));

    public static final RegistryObject<EntityType<DespairCullerEntity>> CULLER = ENTITIES.register("despair_culler",
            () -> EntityType.Builder.of(DespairCullerEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.55F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":despair_culler"));

    public static final RegistryObject<EntityType<AnguishEntity>> ANGUISH = ENTITIES.register("anguish",
            () -> EntityType.Builder.of(AnguishEntity::new, MobCategory.MISC)
                    .sized(0.7F, 2.6F).clientTrackingRange(8).updateInterval(2)
                    .build(TheParallel.MODID + ":anguish"));

    private ModEntities() {}

    @Mod.EventBusSubscriber(modid = TheParallel.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Attributes {
        @SubscribeEvent
        public static void onAttributes(EntityAttributeCreationEvent e) {
            e.put(STALKER.get(), StalkerEntity.createAttributes().build());
            e.put(TORMENTOR.get(), TormentorEntity.createAttributes().build());
            e.put(VIRUS.get(), VirusEntity.createAttributes().build());
            e.put(QUAD_STALKER.get(), QuadStalkerEntity.createAttributes().build());
            e.put(INFLUENCE.get(), InfluenceEntity.createAttributes().build());
            e.put(CULLER.get(), DespairCullerEntity.createAttributes().build());
            e.put(ANGUISH.get(), AnguishEntity.createAttributes().build());
        }
    }
}
