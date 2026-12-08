package com.theparallel.block;

import com.theparallel.TheParallel;
import com.theparallel.registry.ModBlocks;
import com.theparallel.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Breaking a barricade restores its original door instead of deleting the doorway. */
@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class BarricadeEvents {
    private BarricadeEvents() {}

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!event.getState().is(ModBlocks.BARRICADE.get())) return;
        if (!(level.getBlockEntity(event.getPos()) instanceof BarricadeBlockEntity barricade)) return;

        event.setCanceled(true);
        var pos = event.getPos();
        level.setBlock(pos, barricade.getLowerDoor(), 2);
        level.setBlock(pos.above(), barricade.getUpperDoor(), 3);

        if (event.getPlayer() instanceof ServerPlayer player && !player.isCreative()) {
            ItemStack returned = new ItemStack(ModItems.BARRICADE_PLANKS.get());
            if (!player.getInventory().add(returned)) {
                player.drop(returned, false);
            }
        }
    }
}
