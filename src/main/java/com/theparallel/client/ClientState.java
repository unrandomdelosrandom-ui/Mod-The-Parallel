package com.theparallel.client;

/** Client-side mirror of what the server tells us (sanity + active screen effects). */
public final class ClientState {
    public static float sanity = 100.0F;
    public static int shake, shakeMax = 1;
    public static int glitch;
    public static int blackout, blackoutMax = 1;
    public static int jumpscare;
    /** 0 (nothing nearby) to 1 (right on top of you); updated roughly once a second from the server, smoothed here so it doesn't jump. */
    public static float proximity;
    private static float proximityTarget;

    private ClientState() {}

    public static void tick() {
        if (shake > 0) shake--;
        if (glitch > 0) glitch--;
        if (blackout > 0) blackout--;
        if (jumpscare > 0) jumpscare--;
        // Ease toward the last value the server reported instead of snapping, since updates only arrive ~1/sec.
        proximity += (proximityTarget - proximity) * 0.1F;
    }

    public static void setProximityTarget(float value) {
        proximityTarget = value;
    }
}
