package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Direction;

public class CoordinatesModule extends HudModule {
    public CoordinatesModule() { super("coordinates", "Coordinates", true); }

    @Override public int getDefaultX(int w, int h) { return 4; }
    @Override public int getDefaultY(int w, int h) { return 4; }
    @Override public int getWidth(int w, int h) {
        return mc.textRenderer != null ? mc.textRenderer.getWidth("X: -9999  Y: 255  Z: -9999  [NW]") + 6 : 120;
    }
    @Override public int getHeight(int w, int h) { return 13; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        var p = mc.player;
        if (p == null) return;
        int x = (int) p.getX(), y = (int) p.getY(), z = (int) p.getZ();
        Direction dir = p.getHorizontalFacing();
        String coords = String.format("X: %d  Y: %d  Z: %d  [%s]", x, y, z, dir.getName().toUpperCase());

        var tr = mc.textRenderer;
        int pw = tr.getWidth(coords) + 6;
        int rx = resolveX(W, H), ry = resolveY(W, H);
        drawPanel(ctx, rx, ry, pw, 13);
        ctx.drawTextWithShadow(tr, coords, rx + 3, ry + 3, 0xFFFFFFFF);
    }
}
