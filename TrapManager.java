package com.nightmarechess.server;

import com.nightmarechess.NightmareChess;
import com.nightmarechess.morph.MorphManager;
import com.nightmarechess.registry.ModContent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class TrapManager {
    private static final int LOCK_TICKS = 80;
    private static final Identifier MODIFIER = NightmareChess.id("trapped");

    private static final class Lock {
        final double x, y, z;
        int ticks = LOCK_TICKS;

        Lock(ServerPlayerEntity player) {
            x = player.getX();
            y = player.getY();
            z = player.getZ();
        }
    }

    private static final Map<UUID, Lock> LOCKED = new HashMap<>();
    /** Players must step off a trap before it can catch them again. */
    private static final Set<UUID> MUST_STEP_OFF = new HashSet<>();

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server ->
                server.getPlayerManager().getPlayerList().forEach(TrapManager::tick));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> release(handler.player));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            LOCKED.clear();
            MUST_STEP_OFF.clear();
        });
    }

    private static void tick(ServerPlayerEntity player) {
        UUID uuid = player.getUuid();
        ServerWorld world = player.getEntityWorld();
        Lock lock = LOCKED.get(uuid);

        if (lock != null) {
            if (--lock.ticks <= 0 || !player.isAlive()) {
                release(player);
                MUST_STEP_OFF.add(uuid);
                return;
            }
            double dx = player.getX() - lock.x;
            double dz = player.getZ() - lock.z;
            if (dx * dx + dz * dz > 0.36) {
                player.networkHandler.requestTeleport(lock.x, lock.y, lock.z, player.getYaw(), player.getPitch());
            }
            if (lock.ticks % 5 == 0) cage(world, lock);
            return;
        }

        BlockPos below = BlockPos.ofFloored(player.getX(), player.getY() - 0.2, player.getZ());
        if (!world.getBlockState(below).isOf(ModContent.CHESS_TRAP_BLOCK)) {
            MUST_STEP_OFF.remove(uuid);
            return;
        }
        if (MUST_STEP_OFF.contains(uuid) || player.isSpectator() || MorphManager.isMorphed(player)) return;

        Lock created = new Lock(player);
        LOCKED.put(uuid, created);
        modify(player, EntityAttributes.MOVEMENT_SPEED, true);
        modify(player, EntityAttributes.JUMP_STRENGTH, true);
        world.playSound(null, created.x, created.y, created.z, ModContent.TRAP_ALARM, SoundCategory.BLOCKS, 1.0f, 1.0f);
        cage(world, created);
    }

    private static void cage(ServerWorld world, Lock lock) {
        BlockStateParticleEffect bars =
                new BlockStateParticleEffect(ParticleTypes.BLOCK, Blocks.IRON_BARS.getDefaultState());
        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            world.spawnParticles(bars, lock.x + Math.cos(angle) * 0.8, lock.y + 1.0,
                    lock.z + Math.sin(angle) * 0.8, 6, 0.02, 0.6, 0.02, 0.0);
        }
    }

    public static void release(ServerPlayerEntity player) {
        LOCKED.remove(player.getUuid());
        modify(player, EntityAttributes.MOVEMENT_SPEED, false);
        modify(player, EntityAttributes.JUMP_STRENGTH, false);
    }

    private static void modify(ServerPlayerEntity player, RegistryEntry<EntityAttribute> attribute, boolean add) {
        EntityAttributeInstance instance = player.getAttributeInstance(attribute);
        if (instance == null) return;
        instance.removeModifier(MODIFIER);
        if (add) {
            // Temporary modifiers are never saved, so nobody can stay frozen after a restart.
            instance.addTemporaryModifier(new EntityAttributeModifier(
                    MODIFIER, -1.0, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }
}
