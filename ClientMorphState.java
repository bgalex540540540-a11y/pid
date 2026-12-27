package com.nightmarechess.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Who is morphed, plus the smoothed animation values for each of them. */
public final class ClientMorphState {
    public static final int JUMPSCARE_TICKS = 30;

    public static final class Anim {
        private float run;
        private float previousRun;
        private int jumpscare; // ticks remaining

        public float run(float tickDelta) {
            return MathHelper.lerp(tickDelta, previousRun, run);
        }

        /** 0..1 while the jumpscare plays, otherwise -1. */
        public float jumpscare(float tickDelta) {
            if (jumpscare <= 0) return -1.0f;
            return MathHelper.clamp((JUMPSCARE_TICKS - jumpscare + tickDelta) / JUMPSCARE_TICKS, 0.0f, 1.0f);
        }
    }

    private static final Map<UUID, Anim> MORPHED = new HashMap<>();

    public static Anim get(UUID uuid) {
        return MORPHED.get(uuid);
    }

    public static void set(UUID uuid, boolean morphed) {
        if (morphed) {
            MORPHED.computeIfAbsent(uuid, key -> new Anim());
        } else {
            MORPHED.remove(uuid);
        }
    }

    public static void jumpscare(UUID uuid) {
        Anim anim = MORPHED.get(uuid);
        if (anim != null) anim.jumpscare = JUMPSCARE_TICKS;
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.isPaused()) return;
        MORPHED.forEach((uuid, anim) -> {
            PlayerEntity player = client.world.getPlayerByUuid(uuid);
            anim.previousRun = anim.run;
            float target = player != null && player.isSprinting() ? 1.0f : 0.0f;
            anim.run += MathHelper.clamp(target - anim.run, -0.2f, 0.2f);
            if (anim.jumpscare > 0) anim.jumpscare--;
        });
    }

    public static void clear() {
        MORPHED.clear();
    }
}
