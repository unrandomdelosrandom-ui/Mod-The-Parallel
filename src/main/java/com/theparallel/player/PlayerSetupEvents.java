package com.theparallel.player;

import com.theparallel.TheParallel;
import com.theparallel.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TheParallel.MODID)
public final class PlayerSetupEvents {
    private PlayerSetupEvents() {}

    @SubscribeEvent
    public static void onLogin(PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !PlayerSetupData.isComplete(player)) {
            ModNetwork.sendSetupOpen(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original
                && event.getEntity() instanceof ServerPlayer replacement) {
            PlayerSetupData.copy(original, replacement);
        }
    }
}
