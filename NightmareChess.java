package com.nightmarechess;

import com.nightmarechess.command.MorphCommands;
import com.nightmarechess.morph.MorphManager;
import com.nightmarechess.network.ModPayloads;
import com.nightmarechess.registry.ModContent;
import com.nightmarechess.server.Scheduler;
import com.nightmarechess.server.TrapManager;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class NightmareChess implements ModInitializer {
    public static final String MOD_ID = "nightmare_chess";

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModContent.init();
        ModPayloads.init();
        MorphManager.init();
        MorphCommands.init();
        Scheduler.init();
        TrapManager.init();
    }
}
