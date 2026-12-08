package com.theparallel.player;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

/** Per-world preference storage; contains no real-world identity data. */
public final class PlayerSetupData {
    private static final String DONE = "theparallel_setup_done";
    private static final String STYLE = "theparallel_stalker_style";

    private PlayerSetupData() {}

    public static boolean isComplete(ServerPlayer player) {
        return player.getPersistentData().getBoolean(DONE);
    }

    public static String getStalkerStyle(ServerPlayer player) {
        String value = player.getPersistentData().getString(STYLE);
        return "quad".equals(value) ? "quad" : "biped";
    }

    public static void complete(ServerPlayer player, String requestedStyle) {
        String style = "quad".equalsIgnoreCase(requestedStyle) ? "quad" : "biped";
        player.getPersistentData().putString(STYLE, style);
        player.getPersistentData().putBoolean(DONE, true);
        player.sendSystemMessage(Component.translatable("message.theparallel.setup_saved"));
    }

    public static void copy(ServerPlayer original, ServerPlayer replacement) {
        if (original.getPersistentData().contains(DONE)) {
            replacement.getPersistentData().putBoolean(DONE, original.getPersistentData().getBoolean(DONE));
            replacement.getPersistentData().putString(STYLE, original.getPersistentData().getString(STYLE));
        }
    }
}
