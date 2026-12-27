package com.nightmarechess.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

/** Per-frame animation input, attached to the player's render state. */
public record MorphRenderData(float run, float jumpscare, float attack) {
    public static final RenderStateDataKey<MorphRenderData> KEY =
            RenderStateDataKey.create(() -> "nightmare_chess:morph");
}
