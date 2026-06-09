package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class ComboReachModule extends HudModule {
    public static int combo = 0;
    public static long lastHitTime = 0;
    public static double lastReach = 0.0;

    public ComboReachModule() { super("combo_reach", "Combo & Reach", false); }

    @Override public int getDefaultX(int w, int h) { return w / 2 - 30; }
    @Override public int getDefaultY(int w, int h) { return h / 2 + 30; }
    @Override public int getWidth(int w, int h)    { return 80; }
    @Override public int getHeight(int w, int h)   { return 24; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        if (System.currentTimeMillis() - lastHitTime > 3000) combo = 0;
        if (combo <= 0 && lastReach <= 0) return;

        var tr = mc.textRenderer;
        int rx = resolveX(W, H), ry = resolveY(W, H);

        if (combo > 0) {
            String comboStr = combo + " Combo";
            ctx.drawCenteredTextWithShadow(tr, comboStr, rx + getWidth(W,H)/2, ry, 0xFFFFD700);
        }
        if (lastReach > 0) {
            String reachStr = String.format("%.2f blocks", lastReach);
            ctx.drawCenteredTextWithShadow(tr, reachStr, rx + getWidth(W,H)/2, ry + 12, 0xFFAAAAAA);
        }
    }
}
