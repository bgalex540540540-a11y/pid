package com.nightmarechess.command;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.nightmarechess.morph.MorphManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class MorphCommands {
    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("morph_gotham")
                    .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                    .then(CommandManager.argument("player", EntityArgumentType.player())
                            .executes(ctx -> run(ctx, EntityArgumentType.getPlayer(ctx, "player"), true))));

            dispatcher.register(CommandManager.literal("unmorph_gotham")
                    .requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK))
                    .executes(ctx -> run(ctx, ctx.getSource().getPlayerOrThrow(), false))
                    .then(CommandManager.argument("player", EntityArgumentType.player())
                            .executes(ctx -> run(ctx, EntityArgumentType.getPlayer(ctx, "player"), false))));
        });
    }

    private static int run(CommandContext<ServerCommandSource> ctx, ServerPlayerEntity target, boolean morph)
            throws CommandSyntaxException {
        boolean changed = morph ? MorphManager.morph(target) : MorphManager.unmorph(target);
        String name = target.getName().getString();
        if (!changed) {
            ctx.getSource().sendError(Text.literal(name + (morph ? " is already morphed" : " is not morphed")));
            return 0;
        }
        // false = do not announce to other ops, so nothing pops up in their recordings
        ctx.getSource().sendFeedback(() -> Text.literal((morph ? "Morphed " : "Unmorphed ") + name), false);
        return 1;
    }
}
