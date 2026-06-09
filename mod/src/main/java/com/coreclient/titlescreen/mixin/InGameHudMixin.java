package com.coreclient.titlescreen.mixin;

import com.coreclient.titlescreen.hud.HudManager;
import com.coreclient.titlescreen.hud.screen.HudMenuScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Unique private boolean rShiftWasDown = false;

    @Inject(method = "render", at = @At("TAIL"))
    private void coreHudRender(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        // Render all enabled HUD modules
        HudManager.renderAll(ctx, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight());

        // Right Shift toggles mod menu (rising edge detection)
        long win = mc.getWindow().getHandle();
        boolean rShiftDown = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (rShiftDown && !rShiftWasDown && mc.currentScreen == null) {
            mc.setScreen(new HudMenuScreen());
        }
        rShiftWasDown = rShiftDown;
    }
}
