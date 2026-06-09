package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsModule extends HudModule {
    public static final Deque<Long> LEFT_CLICKS  = new ArrayDeque<>();
    public static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();

    public CpsModule() { super("cps", "CPS Counter", true); }

    @Override public int getDefaultX(int w, int h) { return 4; }
    @Override public int getDefaultY(int w, int h) { return 36; }
    @Override public int getWidth(int w, int h)    { return 100; }
    @Override public int getHeight(int w, int h)   { return 13; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        long now = System.currentTimeMillis();
        LEFT_CLICKS.removeIf(t  -> now - t > 1000);
        RIGHT_CLICKS.removeIf(t -> now - t > 1000);
        int lCps = LEFT_CLICKS.size(), rCps = RIGHT_CLICKS.size();

        var tr = mc.textRenderer;
        String line = String.format("L: %d CPS  R: %d CPS", lCps, rCps);
        int pw = tr.getWidth(line) + 6;
        int rx = resolveX(W, H), ry = resolveY(W, H);
        drawPanel(ctx, rx, ry, pw, 13);
        ctx.drawTextWithShadow(tr, line, rx + 3, ry + 3, 0xFFFFD700);
    }
}
