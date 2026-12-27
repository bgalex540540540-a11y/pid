package com.nightmarechess.item;

import com.nightmarechess.morph.MorphManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Base class: server-side, morphed players only, with a cooldown. */
public abstract class AbilityItem extends Item {
    private final int cooldown;

    protected AbilityItem(Settings settings, int cooldown) {
        super(settings.maxCount(1));
        this.cooldown = cooldown;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        if (user instanceof ServerPlayerEntity player) {
            ItemStack stack = player.getStackInHand(hand);
            if (!MorphManager.isMorphed(player)) return ActionResult.FAIL;
            activate(player);
            player.getItemCooldownManager().set(stack, cooldown);
        }
        // CONSUME = no arm swing, so using an ability never gives the player away on camera.
        return ActionResult.CONSUME;
    }

    protected abstract void activate(ServerPlayerEntity player);
}
