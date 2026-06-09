package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudConfig;
import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

import java.util.List;

public class CrosshairModule extends HudModule {

    // Config keys
    public static final String KEY_COLOR   = "crosshair_color";
    public static final String KEY_LENGTH  = "crosshair_length";
    public static final String KEY_THICK   = "crosshair_thick";
    public static final String KEY_GAP     = "crosshair_gap";
    public static final String KEY_DOT     = "crosshair_dot";
    public static final String KEY_STYLE   = "crosshair_style";  // CROSS / CIRCLE / DOT_ONLY / T_SHAPE

    // Defaults
    public static final int   DEF_COLOR  = 0xFFFF4444;
    public static final int   DEF_LENGTH = 6;
    public static final int   DEF_THICK  = 1;
    public static final int   DEF_GAP    = 0;
    public static final boolean DEF_DOT  = false;
    public static final String DEF_STYLE = "CROSS";

    public CrosshairModule() { super("crosshair", "Crosshair", false); }

    // ── Settings descriptors ─────────────────────────────────────────────────
    @Override public boolean hasSettings() { return true; }

    @Override
    public List<ModuleSetting> getSettings() {
        return List.of(
            ModuleSetting.enumSetting(KEY_STYLE,  "Style",     new String[]{"CROSS","CIRCLE","DOT_ONLY","T_SHAPE"}, DEF_STYLE),
            ModuleSetting.color      (KEY_COLOR,  "Color",     DEF_COLOR),
            ModuleSetting.sliderInt  (KEY_LENGTH, "Length",    2, 20, DEF_LENGTH),
            ModuleSetting.sliderInt  (KEY_THICK,  "Thickness", 1,  6, DEF_THICK),
            ModuleSetting.sliderInt  (KEY_GAP,    "Gap",       0, 10, DEF_GAP),
            ModuleSetting.toggle     (KEY_DOT,    "Center Dot",DEF_DOT)
        );
    }

    // ── Render ───────────────────────────────────────────────────────────────
    @Override
    public void render(DrawContext ctx, int W, int H) {
        int   color  = HudConfig.getInt   (KEY_COLOR,  DEF_COLOR);
        int   len    = HudConfig.getInt   (KEY_LENGTH, DEF_LENGTH);
        int   thick  = HudConfig.getInt   (KEY_THICK,  DEF_THICK);
        int   gap    = HudConfig.getInt   (KEY_GAP,    DEF_GAP);
        boolean dot  = HudConfig.getBool  (KEY_DOT,    DEF_DOT);
        String style = HudConfig.getString(KEY_STYLE,  DEF_STYLE);

        int cx = W / 2, cy = H / 2;

        switch (style) {
            case "CIRCLE"   -> drawCircle(ctx, cx, cy, len + thick, thick, color);
            case "DOT_ONLY" -> drawDot(ctx, cx, cy, thick + 2, color);
            case "T_SHAPE"  -> drawTShape(ctx, cx, cy, len, thick, gap, color);
            default         -> drawCross(ctx, cx, cy, len, thick, gap, color); // CROSS
        }

        if (dot && !style.equals("DOT_ONLY")) {
            drawDot(ctx, cx, cy, thick, color);
        }
    }

    // ── Drawing helpers ──────────────────────────────────────────────────────

    private void drawCross(DrawContext ctx, int cx, int cy, int len, int thick, int gap, int col) {
        int h = thick / 2;
        // Horizontal arms
        ctx.fill(cx - len - gap, cy - h, cx - gap,       cy + h + 1, col); // left
        ctx.fill(cx + gap,       cy - h, cx + len + gap + 1, cy + h + 1, col); // right
        // Vertical arms
        ctx.fill(cx - h, cy - len - gap, cx + h + 1, cy - gap,       col); // top
        ctx.fill(cx - h, cy + gap,       cx + h + 1, cy + len + gap + 1, col); // bottom
    }

    private void drawTShape(DrawContext ctx, int cx, int cy, int len, int thick, int gap, int col) {
        int h = thick / 2;
        // Horizontal full
        ctx.fill(cx - len - gap, cy - h, cx + len + gap + 1, cy + h + 1, col);
        // Top arm only (no bottom — T shape)
        ctx.fill(cx - h, cy - len - gap, cx + h + 1, cy - gap, col);
    }

    private void drawCircle(DrawContext ctx, int cx, int cy, int radius, int thick, int col) {
        // Rasterize a hollow circle using filled squares
        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                double dist = Math.sqrt(x * x + y * y);
                if (dist >= radius - thick && dist <= radius) {
                    ctx.fill(cx + x, cy + y, cx + x + 1, cy + y + 1, col);
                }
            }
        }
    }

    private void drawDot(DrawContext ctx, int cx, int cy, int size, int col) {
        ctx.fill(cx - size, cy - size, cx + size + 1, cy + size + 1, col);
    }

    // Width/height used by drag system — crosshair lives at center so minimal
    @Override public int getDefaultX(int w, int h) { return w / 2 - 10; }
    @Override public int getDefaultY(int w, int h) { return h / 2 - 10; }
    @Override public int getWidth(int w, int h)    { return 20; }
    @Override public int getHeight(int w, int h)   { return 20; }
}
