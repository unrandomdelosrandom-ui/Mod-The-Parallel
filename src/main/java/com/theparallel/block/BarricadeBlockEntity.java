package com.theparallel.block;

import com.theparallel.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Stores both halves of the door so dismantling the barricade restores it. */
public class BarricadeBlockEntity extends BlockEntity {
    private BlockState lowerDoor = Blocks.OAK_DOOR.defaultBlockState()
            .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER)
            .setValue(DoorBlock.OPEN, false);
    private BlockState upperDoor = Blocks.OAK_DOOR.defaultBlockState()
            .setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER)
            .setValue(DoorBlock.OPEN, false);

    public BarricadeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.BARRICADE_ENTITY.get(), pos, state);
    }

    public void setDoorStates(BlockState lower, BlockState upper) {
        this.lowerDoor = lower;
        this.upperDoor = upper;
        setChanged();
    }

    public BlockState getLowerDoor() {
        return lowerDoor;
    }

    public BlockState getUpperDoor() {
        return upperDoor;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("LowerDoor", 10)) {
            lowerDoor = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("LowerDoor"));
        }
        if (tag.contains("UpperDoor", 10)) {
            upperDoor = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("UpperDoor"));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("LowerDoor", NbtUtils.writeBlockState(lowerDoor));
        tag.put("UpperDoor", NbtUtils.writeBlockState(upperDoor));
    }
}
