package com.nightmarechess.client.mixin;

import com.nightmarechess.NightmareChess;
import com.nightmarechess.client.ClientMorphState;
import com.nightmarechess.client.render.MorphRenderData;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Unique
    private static final Identifier nightmare$arms = NightmareChess.id("textures/entity/nightmare_arms.png");

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
            at = @At("TAIL"))
    private void nightmare$update(PlayerLikeEntity entity, PlayerEntityRenderState state, float tickDelta, CallbackInfo ci) {
        ClientMorphState.Anim anim = ClientMorphState.get(entity.getUuid());
        MorphRenderData data = null;
        if (anim != null) {
            data = new MorphRenderData(anim.run(tickDelta), anim.jumpscare(tickDelta),
                    entity.getHandSwingProgress(tickDelta));
            // Hide the nametag and the below-name scoreboard line.
            state.displayName = null;
            state.playerName = null;
        }
        ((FabricRenderState) state).setData(MorphRenderData.KEY, data);
    }

    /** First-person view: dark sleeves and pale hands for the morphed player. */
    @ModifyVariable(method = {"renderRightArm", "renderLeftArm"}, at = @At("HEAD"), argsOnly = true)
    private Identifier nightmare$armTexture(Identifier skin) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && ClientMorphState.get(client.player.getUuid()) != null) {
            return nightmare$arms;
        }
        return skin;
    }
}
