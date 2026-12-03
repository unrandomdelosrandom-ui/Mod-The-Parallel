package com.theparallel.client;

/** Client-side mirror of what the server tells us (sanity + active screen effects). */
public final class ClientState {
    public static float sanity = 100.0F;
    public static int shake, shakeMax = 1;
    public static int glitch;
    public static int blackout, blackoutMax = 1;
    public static int jumpscare;

    private ClientState() {}

    public static void tick() {
        if (shake > 0) shake--;
        if (glitch > 0) glitch--;
        if (blackout > 0) blackout--;
        if (jumpscare > 0) jumpscare--;
    }
}
