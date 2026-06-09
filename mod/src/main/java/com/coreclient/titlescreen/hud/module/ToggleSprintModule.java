package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class ToggleSprintModule extends HudModule {
    public static boolean sprinting = false;
    public static boolean sneaking  = false;

    public ToggleSprintModule() { super("toggle_sprint", "Toggle Sprint/Sneak", false); }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        if (!isEnabled()) return;
        var p = mc.player;
        if (p == null) return;

        // Auto-sprint: if moving forward, force sprint
        if (mc.options.forwardKey.isPressed() && !p.isInLava() && !p.isSubmergedInWater()) {
            p.setSprinting(true);
            sprinting = true;
        } else if (!mc.options.forwardKey.isPressed()) {
            sprinting = false;
        }

        var tr = mc.textRenderer;
        int py = H - 20;
        String sLabel = "Sprint: " + (sprinting ? "§aON" : "§cOFF");
        ctx.drawTextWithShadow(tr, sLabel, 4, py, 0xFFFFFFFF);
    }
}
