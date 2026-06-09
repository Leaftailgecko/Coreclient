package com.coreclient.titlescreen.mixin;

import com.coreclient.titlescreen.hud.module.CpsModule;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void trackClicks(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1) { // PRESS
            long now = System.currentTimeMillis();
            if (button == 0) CpsModule.LEFT_CLICKS.addLast(now);
            if (button == 1) CpsModule.RIGHT_CLICKS.addLast(now);
        }
    }
}
