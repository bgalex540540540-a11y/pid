package com.nightmarechess.morph;

import com.nightmarechess.NightmareChess;
import com.nightmarechess.network.ModPayloads;
import com.nightmarechess.registry.ModContent;
import com.nightmarechess.server.TrapManager;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * A player is morphed while the STASH attachment exists. It holds the hotbar items that were
 * replaced, is saved with the player (survives relog, restart and death) and is restored on unmorph.
 */
public final class MorphManager {
    private static final AttachmentType<List<ItemStack>> STASH = AttachmentRegistry.create(
            NightmareChess.id("stash"),
            builder -> builder.persistent(ItemStack.OPTIONAL_CODEC.listOf()).copyOnDeath());

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity joined = handler.player;
            for (ServerPlayerEntity other : server.getPlayerManager().getPlayerList()) {
                if (isMorphed(other)) {
                    ServerPlayNetworking.send(joined, new ModPayloads.Morph(other.getUuid(), true));
                }
            }
            if (isMorphed(joined)) {
                broadcast(server, new ModPayloads.Morph(joined.getUuid(), true));
            }
        });

        // Stop ability items from dropping on death, then hand them back on respawn.
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayerEntity player && isMorphed(player)) {
                removeAbilityItems(player);
            }
            return true;
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            if (!alive && isMorphed(newPlayer)) {
                giveAbilityItems(newPlayer);
            }
        });
    }

    public static boolean isMorphed(PlayerEntity player) {
        return player.hasAttached(STASH);
    }

    public static boolean morph(ServerPlayerEntity player) {
        if (isMorphed(player)) return false;
        PlayerInventory inventory = player.getInventory();
        List<ItemStack> stash = new ArrayList<>();
        for (int slot = 0; slot < ModContent.abilities().size(); slot++) {
            stash.add(inventory.getStack(slot).copy());
            inventory.setStack(slot, ItemStack.EMPTY);
        }
        player.setAttached(STASH, List.copyOf(stash));
        giveAbilityItems(player);
        TrapManager.release(player);
        broadcast(player.getEntityWorld().getServer(), new ModPayloads.Morph(player.getUuid(), true));
        return true;
    }

    public static boolean unmorph(ServerPlayerEntity player) {
        if (!isMorphed(player)) return false;
        removeAbilityItems(player);
        List<ItemStack> stash = player.getAttached(STASH);
        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < stash.size(); slot++) {
            ItemStack stack = stash.get(slot).copy();
            if (stack.isEmpty()) continue;
            if (inventory.getStack(slot).isEmpty()) {
                inventory.setStack(slot, stack);
            } else {
                inventory.offerOrDrop(stack);
            }
        }
        player.removeAttached(STASH);
        player.playerScreenHandler.syncState();
        broadcast(player.getEntityWorld().getServer(), new ModPayloads.Morph(player.getUuid(), false));
        return true;
    }

    private static void giveAbilityItems(ServerPlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        List<Item> items = ModContent.abilities();
        for (int slot = 0; slot < items.size(); slot++) {
            Item item = items.get(slot);
            ItemStack stack = new ItemStack(item, item == ModContent.TRAP_ITEM ? 64 : 1);
            if (inventory.getStack(slot).isEmpty()) {
                inventory.setStack(slot, stack);
            } else {
                inventory.offerOrDrop(stack);
            }
        }
        player.playerScreenHandler.syncState();
    }

    private static void removeAbilityItems(ServerPlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.size(); slot++) {
            if (ModContent.abilities().contains(inventory.getStack(slot).getItem())) {
                inventory.setStack(slot, ItemStack.EMPTY);
            }
        }
    }

    public static void broadcast(MinecraftServer server, CustomPayload payload) {
        for (ServerPlayerEntity target : PlayerLookup.all(server)) {
            ServerPlayNetworking.send(target, payload);
        }
    }
}
