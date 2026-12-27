package com.nightmarechess.client.render;

import com.nightmarechess.NightmareChess;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Draws the horror model in place of a morphed player's normal model. */
public final class NightmareLevyRenderer {
    public static final Identifier TEXTURE = NightmareChess.id("textures/entity/nightmare_levy.png");
    private static final Identifier GLOW = NightmareChess.id("textures/entity/nightmare_levy_glow.png");
    private static final int FULL_BRIGHT = 0xF000F0;

    private static NightmareLevyModel model;

    public static void render(LivingEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue) {
        if (state.invisible) return;
        if (model == null) model = new NightmareLevyModel();

        matrices.push();
        matrices.scale(state.baseScale, state.baseScale, state.baseScale);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - state.bodyYaw));
        matrices.scale(-1.0f, -1.0f, 1.0f);
        matrices.translate(0.0f, -1.501f, 0.0f);

        queue.submitModel(model, state, matrices, model.getLayer(TEXTURE), state.light,
                OverlayTexture.getUv(0.0f, state.hurt), state.outlineColor, null);
        // Emissive pass: only the glasses are opaque in the glow texture.
        queue.getBatchingQueue(1).submitModel(model, state, matrices, RenderLayers.eyes(GLOW), FULL_BRIGHT,
                OverlayTexture.DEFAULT_UV, 0, null);

        matrices.pop();
    }
}
