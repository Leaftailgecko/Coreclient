package com.coreclient.titlescreen.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CoreBtn extends ButtonWidget {

    final int bg, hov, edge, edgeH, fg, r;

    public CoreBtn(int x, int y, int w, int h, Text lbl, PressAction act,
                   int bg, int hov, int edge, int edgeH, int fg, int r) {
        super(x, y, w, h, lbl, act, DEFAULT_NARRATION_SUPPLIER);
        this.bg = bg; this.hov = hov; this.edge = edge;
        this.edgeH = edgeH; this.fg = fg; this.r = r;
    }

    @Override
    public void renderWidget(DrawContext ctx, int mx, int my, float delta) {
        boolean h = isHovered();
        int x1 = getX(), y1 = getY(), x2 = x1 + getWidth(), y2 = y1 + getHeight();

        roundFill(ctx, x1, y1, x2, y2, r, h ? hov : bg);
        roundBorder(ctx, x1, y1, x2, y2, r, h ? edgeH : edge);

        // Subtle top sheen
        ctx.fill(x1 + r, y1 + 1, x2 - r, y1 + 2, 0x10FFFFFF);

        ctx.drawCenteredTextWithShadow(
            MinecraftClient.getInstance().textRenderer,
            getMessage(),
            x1 + getWidth() / 2,
            y1 + (getHeight() - 8) / 2,
            fg);
    }

    // Smooth rounded fill using per-row coverage
    public static void roundFill(DrawContext c, int x1, int y1, int x2, int y2, int r, int col) {
        int w = x2 - x1, h = y2 - y1;
        int clampR = Math.min(r, Math.min(w, h) / 2);

        for (int row = 0; row < h; row++) {
            int py = y1 + row;
            int left, right;

            if (row < clampR) {
                // Top rounded zone
                int dy = clampR - row;
                int dx = (int) Math.round(Math.sqrt((double) clampR * clampR - (double) dy * dy));
                left  = x1 + clampR - dx;
                right = x2 - clampR + dx;
            } else if (row >= h - clampR) {
                // Bottom rounded zone
                int dy = clampR - (h - 1 - row);
                int dx = (int) Math.round(Math.sqrt((double) clampR * clampR - (double) dy * dy));
                left  = x1 + clampR - dx;
                right = x2 - clampR + dx;
            } else {
                left  = x1;
                right = x2;
            }

            if (right > left) c.fill(left, py, right, py + 1, col);
        }
    }

    // Smooth rounded border (1px outline following the fill shape)
    public static void roundBorder(DrawContext c, int x1, int y1, int x2, int y2, int r, int col) {
        int w = x2 - x1, h = y2 - y1;
        int clampR = Math.min(r, Math.min(w, h) / 2);

        for (int row = 0; row < h; row++) {
            int py = y1 + row;
            int left, right;

            if (row < clampR) {
                int dy = clampR - row;
                int dx = (int) Math.round(Math.sqrt((double) clampR * clampR - (double) dy * dy));
                left  = x1 + clampR - dx;
                right = x2 - clampR + dx - 1;
            } else if (row >= h - clampR) {
                int dy = clampR - (h - 1 - row);
                int dx = (int) Math.round(Math.sqrt((double) clampR * clampR - (double) dy * dy));
                left  = x1 + clampR - dx;
                right = x2 - clampR + dx - 1;
            } else {
                left  = x1;
                right = x2 - 1;
            }

            c.fill(left,  py, left  + 1, py + 1, col);
            c.fill(right, py, right + 1, py + 1, col);
        }

        // Top and bottom flat edges
        if (clampR < w / 2) {
            c.fill(x1 + clampR, y1,     x2 - clampR, y1 + 1, col);
            c.fill(x1 + clampR, y2 - 1, x2 - clampR, y2,     col);
        }
    }
}
