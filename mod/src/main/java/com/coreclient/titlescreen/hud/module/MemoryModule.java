package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class MemoryModule extends HudModule {
    public MemoryModule() { super("memory", "Memory Usage", false); }

    @Override public int getDefaultX(int w, int h) { return 4; }
    @Override public int getDefaultY(int w, int h) { return 52; }
    @Override public int getWidth(int w, int h)    { return 130; }
    @Override public int getHeight(int w, int h)   { return 13; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        Runtime rt = Runtime.getRuntime();
        long used  = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
        long total = rt.maxMemory() / 1048576L;
        float pct  = (float) used / total;
        int col    = pct < 0.6f ? 0xFF55FF55 : pct < 0.8f ? 0xFFFFFF55 : 0xFFFF5555;

        var tr = mc.textRenderer;
        String line = String.format("RAM: %dMB / %dMB", used, total);
        int pw = tr.getWidth(line) + 6;
        int rx = resolveX(W, H), ry = resolveY(W, H);
        drawPanel(ctx, rx, ry, pw, 13);
        ctx.drawTextWithShadow(tr, "RAM: ", rx + 3, ry + 3, 0xFFAAAAAA);
        ctx.drawTextWithShadow(tr, used + "MB / " + total + "MB",
            rx + 3 + tr.getWidth("RAM: "), ry + 3, col);
    }
}
