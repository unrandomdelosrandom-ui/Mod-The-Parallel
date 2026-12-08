package com.theparallel.client;

import com.theparallel.director.Fx;
import net.minecraft.client.Minecraft;

/** Called from network packets (client side only). */
public final class ClientHooks {
    private ClientHooks() {}

    public static void showPlayerSetup() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !(mc.screen instanceof PlayerSetupScreen)) {
            mc.setScreen(new PlayerSetupScreen());
        }
    }

    public static void setSanity(float value) {
        ClientState.sanity = value;
    }

    public static void setProximity(float value) {
        ClientState.setProximityTarget(value);
    }

    public static void startQte(String type, String sequence, int durationTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setScreen(new QteScreen(type, sequence, durationTicks));
    }

    public static void updateQte(int progress, int total, int ticksLeft, boolean finished, boolean success) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof QteScreen screen) {
            screen.updateState(progress, ticksLeft);
            if (finished) mc.setScreen(null);
        }
    }

    public static void fx(int type, int ticks) {
        switch (type) {
            case Fx.SHAKE -> {
                ClientState.shake = ticks;
                ClientState.shakeMax = Math.max(1, ticks);
            }
            case Fx.GLITCH -> ClientState.glitch = ticks;
            case Fx.JUMPSCARE -> {
                ClientState.jumpscare = ticks;
                ClientState.shake = 25;
                ClientState.shakeMax = 25;
            }
            case Fx.BLACKOUT -> {
                ClientState.blackout = ticks;
                ClientState.blackoutMax = Math.max(1, ticks);
            }
            default -> { }
        }
    }
}
