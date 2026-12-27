package com.nightmarechess.client;

public final class ScreenShake {
    private static float strength;
    private static int duration;
    private static int remaining;

    public static void start(float newStrength, int ticks) {
        strength = newStrength;
        duration = Math.max(1, ticks);
        remaining = duration;
    }

    public static void tick() {
        if (remaining > 0) remaining--;
    }

    /** Camera offset in degrees, fading out. */
    public static float offset(float tickDelta, float speed) {
        if (remaining <= 0) return 0.0f;
        float time = duration - remaining + tickDelta;
        return (float) Math.sin(time * speed) * strength * remaining / duration;
    }
}
