package com.coreclient.titlescreen.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class BarTab extends ButtonWidget {

    private static final String[] ICONS = {"\u2699", "\u25CE", "\u2295", "\u2328"};
    private static final int C_TAB_BG  = 0x8D08080C;
    private static final int C_TAB_BH  = 0xC7192D1E;
    private static final int C_TAB_ED  = 0x1AFFFFFF;
    private static final int C_TAB_EDH = 0x55E03030;
    private static final int C_TAB_N   = 0xBED2CACA;
    private static final int C_TAB_H2  = 0xFFFF8888;

    private final String label;
    private final int idx;

    public BarTab(int x, int y, int w, int h, String label, int idx, PressAction act) {
        super(x, y, w, h, Text.literal(label), act, DEFAULT_NARRATION_SUPPLIER);
        this.label = label;
        this.idx = idx;
    }

    @Override
    public void renderWidget(DrawContext ctx, int mx, int my, float delta) {
        boolean h = isHovered();
        int x1 = getX(), y1 = getY(), x2 = x1 + getWidth(), y2 = y1 + getHeight();
        CoreBtn.roundFill(ctx, x1, y1, x2, y2, 6, h ? C_TAB_BH : C_TAB_BG);
        CoreBtn.roundBorder(ctx, x1, y1, x2, y2, 6, h ? C_TAB_EDH : C_TAB_ED);
        int cx2 = x1 + getWidth() / 2;
        int col = h ? C_TAB_H2 : C_TAB_N;
        var tr = MinecraftClient.getInstance().textRenderer;
        // Icon
        ctx.drawCenteredTextWithShadow(tr, Text.literal(ICONS[idx]), cx2, y1 + 4, col);
        // Label at 70% scale
        var ms = ctx.getMatrices();
        ms.push();
        ms.scale(0.7f, 0.7f, 1f);
        ctx.drawCenteredTextWithShadow(tr, Text.literal(label),
            (int)(cx2 / 0.7f), (int)((y1 + 15) / 0.7f), col);
        ms.pop();
    }
}
