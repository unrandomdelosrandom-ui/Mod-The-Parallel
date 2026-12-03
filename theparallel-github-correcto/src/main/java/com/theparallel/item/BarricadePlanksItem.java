package com.theparallel.item;

import com.theparallel.qte.QteManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public class BarricadePlanksItem extends Item {
    public BarricadePlanksItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;

        BlockPos clicked = context.getClickedPos();
        BlockState clickedState = context.getLevel().getBlockState(clicked);
        if (!(clickedState.getBlock() instanceof DoorBlock)) return InteractionResult.PASS;

        BlockPos lowerPos = clickedState.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER
                ? clicked.below() : clicked;
        BlockState lower = context.getLevel().getBlockState(lowerPos);
        BlockState upper = context.getLevel().getBlockState(lowerPos.above());
        if (!(lower.getBlock() instanceof DoorBlock) || !(upper.getBlock() instanceof DoorBlock)
                || lower.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER
                || upper.getValue(DoorBlock.HALF) != DoubleBlockHalf.UPPER) {
            return InteractionResult.FAIL;
        }

        lower = lower.setValue(DoorBlock.OPEN, false);
        upper = upper.setValue(DoorBlock.OPEN, false);
        boolean started = QteManager.startBarricade(player, lowerPos, lower, upper, context.getHand());
        return started ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }
}
