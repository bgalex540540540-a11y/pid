package com.nightmarechess.client;

import com.nightmarechess.network.ModPayloads;
import com.nightmarechess.registry.ModContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;

public class NightmareChessClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModContent.ROOK_ENTITY,
                context -> new FlyingItemEntityRenderer<>(context, 3.0f, false));

        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.Morph.ID,
                (payload, context) -> ClientMorphState.set(payload.player(), payload.morphed()));
        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.Jumpscare.ID,
                (payload, context) -> ClientMorphState.jumpscare(payload.player()));
        ClientPlayNetworking.registerGlobalReceiver(ModPayloads.Shake.ID,
                (payload, context) -> ScreenShake.start(payload.strength(), payload.ticks()));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientMorphState.tick(client);
            ScreenShake.tick();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientMorphState.clear());
    }
}
