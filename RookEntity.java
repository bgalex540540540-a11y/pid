package com.nightmarechess.entity;

import com.nightmarechess.network.ModPayloads;
import com.nightmarechess.registry.ModContent;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** Cosmetic heavy rook: sound, smoke and screen shake. No damage and no block damage. */
public class RookEntity extends ThrownItemEntity {
    public RookEntity(EntityType<? extends RookEntity> type, World world) {
        super(type, world);
    }

    public RookEntity(EntityType<? extends RookEntity> type, double x, double y, double z, World world, ItemStack stack) {
        super(type, x, y, z, world, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return ModContent.THE_ROOK_ITEM;
    }

    @Override
    protected double getGravity() {
        return 0.09;
    }

    @Override
    protected void onCollision(HitResult hit) {
        // super.onCollision is skipped on purpose: nothing should react to the rook as a weapon.
        if (getEntityWorld() instanceof ServerWorld world) {
            double x = hit.getPos().x;
            double y = hit.getPos().y;
            double z = hit.getPos().z;
            world.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.BLOCKS, 2.0f, 0.6f);
            world.spawnParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.5, z, 80, 1.0, 0.6, 1.0, 0.05);
            world.spawnParticles(ParticleTypes.SQUID_INK, x, y + 0.3, z, 30, 0.8, 0.3, 0.8, 0.05);
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (player.squaredDistanceTo(x, y, z) < 20 * 20) {
                    ServerPlayNetworking.send(player, new ModPayloads.Shake(2.5f, 20));
                }
            }
            discard();
        }
    }
}
