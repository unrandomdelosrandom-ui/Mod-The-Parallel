package com.theparallel.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.theparallel.TheParallel;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fmlclient.registry.ClientRegistry;

/** Lets the player reopen the microphone setup pop-up at any time (default key: comma). */
@Mod.EventBusSubscriber(modid = TheParallel.MODID, value = Dist.CLIENT)
public final class ModKeyBindings {
    public static final KeyMapping OPEN_MIC_SETUP = new KeyMapping(
            "key.theparallel.open_mic_setup", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, InputConstants.KEY_COMMA, "key.categories.theparallel");

    private ModKeyBindings() {}

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_MIC_SETUP);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        while (OPEN_MIC_SETUP.consumeClick()) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.screen == null) mc.setScreen(new MicrophoneSetupScreen(false));
        }
    }
}
