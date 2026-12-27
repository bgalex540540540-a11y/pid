package com.nightmarechess.client.mixin;

import com.nightmarechess.client.render.MorphRenderData;
import com.nightmarechess.client.render.NightmareLevyRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true)
    private void nightmare$render(LivingEntityRenderState state, MatrixStack matrices,
                                  OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        if (((FabricRenderState) state).getData(MorphRenderData.KEY) != null) {
            NightmareLevyRenderer.render(state, matrices, queue);
            ci.cancel(); // no vanilla body, armor, held item or label
        }
    }
}
