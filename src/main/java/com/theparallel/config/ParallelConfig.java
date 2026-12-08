package com.theparallel.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class ParallelConfig {
    public static final Common COMMON;
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Client CLIENT;
    public static final ForgeConfigSpec CLIENT_SPEC;

    static {
        Pair<Common, ForgeConfigSpec> c = new ForgeConfigSpec.Builder().configure(Common::new);
        COMMON = c.getLeft();
        COMMON_SPEC = c.getRight();
        Pair<Client, ForgeConfigSpec> cl = new ForgeConfigSpec.Builder().configure(Client::new);
        CLIENT = cl.getLeft();
        CLIENT_SPEC = cl.getRight();
    }

    private ParallelConfig() {}

    public static class Common {
        public final ForgeConfigSpec.DoubleValue eventFrequency;
        public final ForgeConfigSpec.DoubleValue sanityDrain;
        public final ForgeConfigSpec.DoubleValue damageMultiplier;
        public final ForgeConfigSpec.BooleanValue fakeChat;
        public final ForgeConfigSpec.BooleanValue fakeBlocks;
        public final ForgeConfigSpec.BooleanValue allowBreakdown;
        public final ForgeConfigSpec.IntValue parallelSeconds;

        Common(ForgeConfigSpec.Builder b) {
            b.push("horror");
            eventFrequency = b.comment("Multiplier for how often horror events happen (1.0 = default).")
                    .defineInRange("eventFrequency", 1.0D, 0.1D, 5.0D);
            sanityDrain = b.comment("Multiplier for how fast sanity drains (1.0 = default).")
                    .defineInRange("sanityDrain", 1.0D, 0.0D, 5.0D);
            damageMultiplier = b.comment("Multiplier for damage dealt by entities (0 = they only scare you).")
                    .defineInRange("damageMultiplier", 1.0D, 0.0D, 5.0D);
            fakeChat = b.comment("Allow fake chat messages.").define("fakeChat", true);
            fakeBlocks = b.comment("Allow fake (client-side) block changes: doors, torches, pumpkins.")
                    .define("fakeBlocks", true);
            allowBreakdown = b.comment("When sanity hits ~0 the player is dragged into the Parallel dimension.")
                    .define("allowBreakdown", true);
            parallelSeconds = b.comment("Seconds the player stays in the Parallel after a breakdown.")
                    .defineInRange("parallelSeconds", 180, 30, 3600);
            b.pop();
        }
    }

    public static class Client {
        public final ForgeConfigSpec.BooleanValue showSanityHud;
        public final ForgeConfigSpec.BooleanValue screenShake;
        public final ForgeConfigSpec.DoubleValue shakeIntensity;
        public final ForgeConfigSpec.BooleanValue flashingEffects;
        public final ForgeConfigSpec.BooleanValue microphoneHearing;
        public final ForgeConfigSpec.DoubleValue microphoneThreshold;
        public final ForgeConfigSpec.ConfigValue<String> microphoneDevice;
        public final ForgeConfigSpec.BooleanValue crtEffect;
        public final ForgeConfigSpec.DoubleValue crtIntensity;
        public final ForgeConfigSpec.BooleanValue crtReactsToSanity;

        Client(ForgeConfigSpec.Builder b) {
            b.push("client");
            showSanityHud = b.comment("Show a numeric sanity readout (debug).").define("showSanityHud", false);
            screenShake = b.comment("Enable camera shake.").define("screenShake", true);
            shakeIntensity = b.defineInRange("shakeIntensity", 1.0D, 0.0D, 3.0D);
            flashingEffects = b.comment("Set to false to replace white flashes with dark red fades (photosensitivity).")
                    .define("flashingEffects", true);
            microphoneHearing = b.comment("OPT-IN: automatically detect and use a compatible local microphone after the player enables this setting. Audio is never recorded or sent; only a noise-threshold event is sent.")
                    .define("microphoneHearing", false);
            microphoneThreshold = b.comment("Microphone RMS threshold from 0.03 (sensitive) to 0.80 (loud only).")
                    .defineInRange("microphoneThreshold", 0.10D, 0.03D, 0.80D);
            microphoneDevice = b.comment("Name of the input device to use (from the in-game microphone picker). "
                    + "Empty = let the game pick the first compatible one automatically.")
                    .define("microphoneDevice", "");
            crtEffect = b.comment("Enable the CRT HUD presentation overlay (scanlines, shadow mask, vignette, fringe).")
                    .define("crtEffect", true);
            crtIntensity = b.comment("Overall strength of the CRT overlay, 0 (barely there) to 1.5 (heavy). 1.0 = default look.")
                    .defineInRange("crtIntensity", 1.0D, 0.0D, 1.5D);
            crtReactsToSanity = b.comment("If true, the tape gets noisier and the fringe gets worse as sanity drops. "
                    + "If false, the CRT look stays constant regardless of sanity.")
                    .define("crtReactsToSanity", true);
            b.pop();
        }
    }
}
