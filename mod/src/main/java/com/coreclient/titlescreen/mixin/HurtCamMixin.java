package com.coreclient.titlescreen.mixin;

import com.coreclient.titlescreen.hud.module.HurtCamModule;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class HurtCamMixin {

    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void noHurtCam(net.minecraft.client.util.math.MatrixStack ms, float tickDelta, CallbackInfo ci) {
        if (HurtCamModule.isActive) ci.cancel();
    }
}
