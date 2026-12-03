package com.theparallel.registry;

import com.theparallel.TheParallel;
import com.theparallel.block.BarricadeBlock;
import com.theparallel.block.BarricadeBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheParallel.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TheParallel.MODID);

    public static final RegistryObject<Block> BARRICADE = BLOCKS.register("barricade", BarricadeBlock::new);
    public static final RegistryObject<BlockEntityType<BarricadeBlockEntity>> BARRICADE_ENTITY =
            BLOCK_ENTITIES.register("barricade", () -> BlockEntityType.Builder
                    .of(BarricadeBlockEntity::new, BARRICADE.get()).build(null));

    private ModBlocks() {}
}
