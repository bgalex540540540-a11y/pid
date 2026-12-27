package com.nightmarechess.item;

import com.nightmarechess.morph.MorphManager;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;

/** Endless supply for the morphed player. */
public class TrapBlockItem extends BlockItem {
    public TrapBlockItem(Block block, Settings settings) {
        super(block, settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        if (context.getPlayer() instanceof ServerPlayerEntity player) {
            if (!MorphManager.isMorphed(player)) return ActionResult.FAIL;
            ActionResult result = super.useOnBlock(context);
            context.getStack().setCount(64);
            player.playerScreenHandler.syncState();
            return result;
        }
        return super.useOnBlock(context);
    }
}
