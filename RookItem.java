package com.nightmarechess.item;

import com.nightmarechess.entity.RookEntity;
import com.nightmarechess.registry.ModContent;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Right-click: a rook falls on the targeted block. Sneak + right-click: throw it. */
public class RookItem extends AbilityItem {
    public RookItem(Settings settings) {
        super(settings, 40);
    }

    @Override
    protected void activate(ServerPlayerEntity player) {
        ServerWorld world = player.getEntityWorld();
        ItemStack look = new ItemStack(ModContent.THE_ROOK_ITEM);
        RookEntity rook;

        if (player.isSneaking()) {
            rook = new RookEntity(ModContent.ROOK_ENTITY, player.getX(), player.getEyeY() - 0.3, player.getZ(), world, look);
            rook.setOwner(player);
            rook.setVelocity(player, player.getPitch(), player.getYaw(), 0.0f, 1.2f, 0.2f);
        } else {
            HitResult hit = player.raycast(32.0, 0.0f, false);
            if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return;
            BlockPos base = blockHit.getBlockPos().offset(blockHit.getSide());
            // Start up to 10 blocks above the target, but stay under any ceiling.
            int height = 0;
            while (height < 10 && world.getBlockState(base.up(height + 1)).getCollisionShape(world, base.up(height + 1)).isEmpty()) {
                height++;
            }
            Vec3d start = Vec3d.ofBottomCenter(base.up(height));
            rook = new RookEntity(ModContent.ROOK_ENTITY, start.x, start.y, start.z, world, look);
            rook.setOwner(player);
        }
        world.spawnEntity(rook);
    }
}
