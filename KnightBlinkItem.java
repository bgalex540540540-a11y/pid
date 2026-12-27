package com.nightmarechess.item;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Right-click: straight dash, up to 12 blocks. Sneak + right-click: knight's L (8 along the grid, 4 sideways).
 * Stays on the same height, stops before walls and makes no sound.
 */
public class KnightBlinkItem extends AbilityItem {
    public KnightBlinkItem(Settings settings) {
        super(settings, 30);
    }

    @Override
    protected void activate(ServerPlayerEntity player) {
        ServerWorld world = player.getEntityWorld();
        Vec3d from = new Vec3d(player.getX(), player.getY(), player.getZ());
        Vec3d forward = Vec3d.fromPolar(0.0f, player.getYaw());
        Vec3d to;

        if (player.isSneaking()) {
            // Like a knight on a board: along the nearest compass direction, then sideways
            // toward whichever side of that direction you are looking.
            float facing = Math.round(player.getYaw() / 90.0f) * 90.0f;
            Vec3d ahead = Vec3d.fromPolar(0.0f, facing);
            Vec3d right = new Vec3d(-ahead.z, 0.0, ahead.x);
            Vec3d side = MathHelper.wrapDegrees(player.getYaw() - facing) < 0.0f ? right.negate() : right;
            to = walk(player, walk(player, from, ahead, 8.0), side, 4.0);
        } else {
            to = walk(player, from, forward, 12.0);
        }
        if (to.squaredDistanceTo(from) < 0.25) return;

        smoke(world, from);
        player.networkHandler.requestTeleport(to.x, to.y, to.z, player.getYaw(), player.getPitch());
        player.fallDistance = 0;
        smoke(world, to);
    }

    /** Moves in half-block steps and returns the last position where the player still fits. */
    private static Vec3d walk(ServerPlayerEntity player, Vec3d start, Vec3d direction, double distance) {
        Vec3d current = new Vec3d(player.getX(), player.getY(), player.getZ());
        Box box = player.getBoundingBox().offset(start.subtract(current));
        Vec3d best = start;
        for (double d = 0.5; d <= distance; d += 0.5) {
            Vec3d step = direction.multiply(d);
            if (!player.getEntityWorld().isSpaceEmpty(player, box.offset(step))) break;
            best = start.add(step);
        }
        return best;
    }

    private static void smoke(ServerWorld world, Vec3d pos) {
        world.spawnParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 1.0, pos.z, 40, 0.3, 0.8, 0.3, 0.01);
        world.spawnParticles(ParticleTypes.SQUID_INK, pos.x, pos.y + 1.0, pos.z, 15, 0.2, 0.6, 0.2, 0.01);
    }
}
