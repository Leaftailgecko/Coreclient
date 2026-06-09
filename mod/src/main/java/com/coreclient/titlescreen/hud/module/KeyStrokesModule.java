package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class KeyStrokesModule extends HudModule {
    public KeyStrokesModule() { super("keystrokes", "Key Strokes", true); }

    private static final int KW = 16, KH = 14, KG = 2;

    @Override public int getDefaultX(int w, int h) { return 4; }
    @Override public int getDefaultY(int w, int h) { return h - 80; }
    @Override public int getWidth(int w, int h)    { return KW*3 + KG*2 + 2; }
    @Override public int getHeight(int w, int h)   { return (KH+KG)*4; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        int bx = resolveX(W, H), by = resolveY(W, H);
        var tr = mc.textRenderer;
        var opts = mc.options;

        drawKey(ctx, tr, bx + KW + KG, by,              "W",     opts.forwardKey.isPressed());
        drawKey(ctx, tr, bx,           by + KH + KG,     "A",     opts.leftKey.isPressed());
        drawKey(ctx, tr, bx + KW + KG, by + KH + KG,     "S",     opts.backKey.isPressed());
        drawKey(ctx, tr, bx+(KW+KG)*2, by + KH + KG,     "D",     opts.rightKey.isPressed());

        int spaceW = KW * 3 + KG * 2;
        drawKeyW(ctx, tr, bx, by + (KH + KG) * 2, spaceW, KH, "SPACE", opts.jumpKey.isPressed());

        int lCps = CpsModule.LEFT_CLICKS.size(), rCps = CpsModule.RIGHT_CLICKS.size();
        boolean lDown = mc.options.attackKey.isPressed();
        boolean rDown = mc.options.useKey.isPressed();
        drawKeyW(ctx, tr, bx,            by + (KH+KG)*3, (spaceW/2)-1, KH, "LMB " + lCps, lDown);
        drawKeyW(ctx, tr, bx+spaceW/2+1, by + (KH+KG)*3, spaceW - (spaceW/2) - 1, KH, "RMB " + rCps, rDown);
    }

    private void drawKey(DrawContext ctx, net.minecraft.client.font.TextRenderer tr,
                         int x, int y, String label, boolean pressed) {
        drawKeyW(ctx, tr, x, y, KW, KH, label, pressed);
    }

    private void drawKeyW(DrawContext ctx, net.minecraft.client.font.TextRenderer tr,
                          int x, int y, int w, int h, String label, boolean pressed) {
        int bg   = pressed ? 0xCCCC3333 : 0xAA111111;
        int edge = pressed ? 0xFFFF6666 : 0x55FFFFFF;
        ctx.fill(x, y, x+w, y+h, bg);
        ctx.fill(x, y, x+w, y+1, edge);
        ctx.fill(x, y+h-1, x+w, y+h, edge);
        ctx.fill(x, y, x+1, y+h, edge);
        ctx.fill(x+w-1, y, x+w, y+h, edge);

        var ms = ctx.getMatrices();
        ms.push(); ms.scale(0.75f, 0.75f, 1f);
        int lx = (int)((x + w/2f - tr.getWidth(label)*0.375f) / 0.75f);
        int ly = (int)((y + h/2f - 3f) / 0.75f);
        ctx.drawTextWithShadow(tr, label, lx, ly, pressed ? 0xFFFFFFFF : 0xFFAAAAAA);
        ms.pop();
    }
}
