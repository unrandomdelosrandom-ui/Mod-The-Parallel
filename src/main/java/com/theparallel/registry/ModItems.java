package com.theparallel.registry;

import com.theparallel.TheParallel;
import com.theparallel.item.PillItem;
import com.theparallel.item.BarricadePlanksItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheParallel.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheParallel.MODID);

    public static final RegistryObject<Item> SEDATIVE_PILLS =
            ITEMS.register("sedative_pills", () -> new PillItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> BARRICADE_PLANKS =
            ITEMS.register("barricade_planks", () -> new BarricadePlanksItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> STALKER_EGG = ITEMS.register("stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.STALKER, 0x0C0C0E, 0xCDCDCD, new Item.Properties()));
    public static final RegistryObject<Item> TORMENTOR_EGG = ITEMS.register("tormentor_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.TORMENTOR, 0x1E0606, 0xFF1E1E, new Item.Properties()));
    public static final RegistryObject<Item> VIRUS_EGG = ITEMS.register("virus_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VIRUS, 0x040A06, 0x00FF5A, new Item.Properties()));

    public static final RegistryObject<Item> QUAD_STALKER_EGG = ITEMS.register("quadrupedal_stalker_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.QUAD_STALKER, 0x0E0E0E, 0xE0D8B0, new Item.Properties()));
    public static final RegistryObject<Item> INFLUENCE_EGG = ITEMS.register("entity_of_influence_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.INFLUENCE, 0xD2D2CD, 0x101010, new Item.Properties()));
    public static final RegistryObject<Item> CULLER_EGG = ITEMS.register("despair_culler_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CULLER, 0x160C08, 0xFFFFFF, new Item.Properties()));
    public static final RegistryObject<Item> ANGUISH_EGG = ITEMS.register("anguish_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ANGUISH, 0x701622, 0xDDDDDD, new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.theparallel"))
                    .icon(() -> new ItemStack(SEDATIVE_PILLS.get()))
                    .displayItems((params, out) -> {
                        out.accept(SEDATIVE_PILLS.get());
                        out.accept(BARRICADE_PLANKS.get());
                        out.accept(STALKER_EGG.get());
                        out.accept(TORMENTOR_EGG.get());
                        out.accept(VIRUS_EGG.get());
                        out.accept(QUAD_STALKER_EGG.get());
                        out.accept(INFLUENCE_EGG.get());
                        out.accept(CULLER_EGG.get());
                        out.accept(ANGUISH_EGG.get());
                    })
                    .build());

    private ModItems() {}
}
