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

        Client(ForgeConfigSpec.Builder b) {
            b.push("client");
            showSanityHud = b.comment("Show a numeric sanity readout (debug).").define("showSanityHud", false);
            screenShake = b.comment("Enable camera shake.").define("screenShake", true);
            shakeIntensity = b.defineInRange("shakeIntensity", 1.0D, 0.0D, 3.0D);
            flashingEffects = b.comment("Set to false to replace white flashes with dark red fades (photosensitivity).")
                    .define("flashingEffects", true);
            b.pop();
        }
    }
}
