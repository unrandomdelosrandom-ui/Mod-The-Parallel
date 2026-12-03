package com.theparallel.director;

import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;
import java.util.function.Predicate;

public enum HorrorEvent {
    DISTANT_SOUND(0, 5, HorrorActions::distantSound),
    FOOTSTEPS(1, 4, HorrorActions::footsteps),
    FAKE_DOOR(1, 3, HorrorActions::fakeDoor),
    FAKE_CHAT(1, 3, HorrorActions::fakeChat),
    TORCH_FLICKER(1, 3, HorrorActions::torchFlicker),
    STALKER_WATCH(1, 5, HorrorActions::stalkerWatch),
    FAKE_JOIN(2, 2, HorrorActions::fakeJoin),
    LIGHTS_OUT(2, 3, HorrorActions::lightsOut),
    WATCHING_PUMPKIN(2, 2, HorrorActions::watchingPumpkin),
    VIRUS(2, 3, HorrorActions::virus),
    GLITCH(2, 3, HorrorActions::glitch),
    STALKER_HUNT(2, 2, HorrorActions::stalkerHunt),
    QUAD_STALKER(2, 2, HorrorActions::quadStalker),
    INFLUENCE(2, 2, HorrorActions::influence),
    DESPAIR_CULLER(2, 3, HorrorActions::despairCuller),
    ANGUISH(3, 3, HorrorActions::anguish),
    TORMENTOR(3, 4, HorrorActions::tormentor);

    public final int minTier;
    public final int weight;
    private final Predicate<ServerPlayer> action;

    HorrorEvent(int minTier, int weight, Predicate<ServerPlayer> action) {
        this.minTier = minTier;
        this.weight = weight;
        this.action = action;
    }

    public boolean run(ServerPlayer p) {
        return action.test(p);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static HorrorEvent byId(String id) {
        for (HorrorEvent e : values()) {
            if (e.id().equals(id)) return e;
        }
        return null;
    }
}
