package com.nightmarechess.client.mixin;

import com.nightmarechess.client.ScreenShake;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    private float yaw;
    @Shadow
    private float pitch;

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void nightmare$shake(World area, Entity focused, boolean thirdPerson, boolean inverseView,
                                 float tickDelta, CallbackInfo ci) {
        float x = ScreenShake.offset(tickDelta, 2.9f);
        float y = ScreenShake.offset(tickDelta, 4.1f);
        if (x != 0.0f || y != 0.0f) setRotation(yaw + x, pitch + y);
    }
}
