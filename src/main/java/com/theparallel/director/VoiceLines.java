package com.theparallel.director;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

import java.util.Map;

/**
 * Speaks a random variant of a scripted line so the same creature never repeats itself word for
 * word, and pairs it with a very low, slightly randomized pitch "growl" to fake a deep voice
 * without any recorded audio.
 *
 * To use REAL recorded voice lines instead of the growl: drop .ogg files under
 * assets/theparallel/sounds/voice/&lt;key&gt;_0.ogg, _1.ogg, ... add matching entries to
 * sounds.json, register them as SoundEvents, and pass one of those instead of a vanilla
 * SoundEvent to say(...). Everything else (random variant choice, pitch) keeps working.
 */
public final class VoiceLines {
    /** How many Lang variants (message.theparallel.<key>.0 .. N-1) exist for a key with more than one line. */
    private static final Map<String, Integer> VARIANTS = Map.ofEntries(
            Map.entry("stalker_window", 3),
            Map.entry("stalker_hunt", 3),
            Map.entry("stalker_heard", 2),
            Map.entry("tormentor_heard", 2),
            Map.entry("tormentor_line_1", 3),
            Map.entry("tormentor_line_2", 3),
            Map.entry("tormentor_line_3", 3),
            Map.entry("tormentor_grab", 2),
            Map.entry("tormentor_end", 3),
            Map.entry("tormentor_light", 2),
            Map.entry("tormentor_escape", 2),
            Map.entry("tormentor_pressure_0", 2),
            Map.entry("tormentor_pressure_1", 2),
            Map.entry("tormentor_pressure_2", 2),
            Map.entry("tormentor_pressure_3", 2),
            Map.entry("escape_success", 2),
            Map.entry("escape_failed", 2),
            Map.entry("home_defended", 2),
            Map.entry("home_breached", 2),
            Map.entry("stalker_bark", 3),
            Map.entry("tormentor_bark", 3),
            Map.entry("anguish_bark", 2),
            Map.entry("culler_bark", 2),
            Map.entry("tormentor_release", 2),
            Map.entry("tormentor_plea_denied", 3)
    );

    private VoiceLines() {}

    /** Speaks a random variant of `key` with no accompanying growl sound. */
    public static void say(ServerPlayer target, String key) {
        say(target, key, null, 0.0F);
    }

    /**
     * Speaks a random variant of `key`. If soundEvent is non-null it is played back at a very deep,
     * slightly randomized pitch (0.33-0.45) right alongside the text, to sell a "grave voice" line.
     */
    public static void say(ServerPlayer target, String key, SoundEvent soundEvent, float volume) {
        RandomSource r = target.getRandom();
        int count = VARIANTS.getOrDefault(key, 1);
        String id = count > 1
                ? "message.theparallel." + key + "." + r.nextInt(count)
                : "message.theparallel." + key;
        target.sendSystemMessage(Component.translatable(id));
        if (soundEvent != null) {
            Fx.grave(target, soundEvent, volume, r);
        }
    }
}
