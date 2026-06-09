package com.coreclient.titlescreen.hud.screen;

import com.coreclient.titlescreen.hud.HudConfig;
import com.coreclient.titlescreen.hud.HudManager;
import com.coreclient.titlescreen.hud.HudModule;
import com.coreclient.titlescreen.hud.HudModule.ModuleSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class HudMenuScreen extends Screen {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final int BG       = 0xDD080810;
    private static final int PANEL    = 0xCC0D0D1A;
    private static final int EDGE     = 0x55CC3333;
    private static final int EDGE_H   = 0xAACC3333;
    private static final int HDR      = 0xFFCC3333;
    private static final int TXT      = 0xFFEEEEEE;
    private static final int TXT_DIM  = 0xFF666666;
    private static final int ON_BG    = 0xCC0A2010;
    private static final int ON_EDGE  = 0x8855CC44;
    private static final int ON_TXT   = 0xFF55CC44;
    private static final int OFF_BG   = 0xCC200A0A;
    private static final int OFF_EDGE = 0x55CC3333;
    private static final int OFF_TXT  = 0xFFCC5555;
    private static final int DRAG_COL = 0x4400CCFF;
    private static final int DRAG_EDG = 0xAA00CCFF;

    // ── Layout ────────────────────────────────────────────────────────────────
    private static final int COL_W   = 200;
    private static final int ROW_H   = 22;
    private static final int PADDING = 12;
    private static final int HDR_H   = 24;

    // ── Modes ─────────────────────────────────────────────────────────────────
    /** Which tab is active: 0 = Mods list, 1 = Layout editor */
    private int activeTab = 0;

    // ── Hover / click state for mod list ─────────────────────────────────────
    private int hoveredCol = -1, hoveredRow = -1;
    private int settingsGearHovCol = -1, settingsGearHovRow = -1;

    // ── Settings panel ────────────────────────────────────────────────────────
    private HudModule settingsModule = null;   // null = no settings panel open
    private int settingsDragSlider   = -1;     // which slider is being dragged
    private int settingsPanelX, settingsPanelY, settingsPanelW, settingsPanelH;

    // Color picker sub-state
    private int colorPickerIdx = -1;           // setting index being color-edited
    private int colorPickerX, colorPickerY;

    // ── Layout / drag state ───────────────────────────────────────────────────
    private HudModule dragging        = null;
    private int       dragOffX        = 0, dragOffY = 0;

    // Column headers and module lists
    private static final String[] HEADERS = {"HUD & Information", "Combat & PvP"};
    private final List<List<HudModule>> COLS;

    public HudMenuScreen() {
        super(Text.literal("Core Client — Mods"));
        COLS = List.of(HudManager.HUD_MODULES, HudManager.COMBAT_MODULES);
    }

    @Override public boolean shouldPause() { return false; }

    // ═════════════════════════════════════════════════════════════════════════
    // RENDER
    // ═════════════════════════════════════════════════════════════════════════

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int W = this.width, H = this.height;

        // Dim background
        ctx.fill(0, 0, W, H, 0x88000000);

        if (activeTab == 1) {
            renderLayoutMode(ctx, mx, my, W, H);
        } else {
            renderModList(ctx, mx, my, W, H);
        }

        // Settings panel (overlays both modes)
        if (settingsModule != null) {
            renderSettingsPanel(ctx, mx, my, W, H);
        }
    }

    // ── Mod list tab ─────────────────────────────────────────────────────────

    private void renderModList(DrawContext ctx, int mx, int my, int W, int H) {
        int totalCols = COLS.size();
        int maxRows   = COLS.stream().mapToInt(List::size).max().orElse(0);
        int panelW    = COL_W * totalCols + PADDING * (totalCols + 1);
        int panelH    = PADDING + HDR_H + PADDING + maxRows * ROW_H + PADDING + 48;
        int px        = (W - panelW) / 2;
        int py        = (H - panelH) / 2;

        // Panel
        ctx.fill(px, py, px+panelW, py+panelH, BG);
        ctx.fill(px,   py,   px+panelW, py+1,     EDGE);
        ctx.fill(px,   py+panelH-1, px+panelW, py+panelH, EDGE);
        ctx.fill(px,   py,   px+1, py+panelH, EDGE);
        ctx.fill(px+panelW-1, py, px+panelW, py+panelH, EDGE);

        // Title bar
        ctx.fill(px, py, px+panelW, py+HDR_H+PADDING, 0xCC0A0A18);
        ctx.fill(px, py+HDR_H+PADDING-1, px+panelW, py+HDR_H+PADDING, EDGE);
        ctx.drawCenteredTextWithShadow(textRenderer,
            "§c§lCORE CLIENT §r§7— §fMods", px + panelW/2, py + PADDING/2 + 3, HDR);

        // Tab bar
        int tabY = py + HDR_H + PADDING + 2;
        drawTabBar(ctx, mx, my, px, tabY, panelW);
        int contentY = tabY + 18;

        // Reset hover
        hoveredCol = -1; hoveredRow = -1;
        settingsGearHovCol = -1; settingsGearHovRow = -1;

        // Columns
        for (int col = 0; col < totalCols; col++) {
            int colX = px + PADDING + col * (COL_W + PADDING);
            int colY = contentY + 4;

            // Column header
            ctx.fill(colX, colY, colX+COL_W, colY+HDR_H, 0xCC141428);
            ctx.fill(colX, colY+HDR_H-1, colX+COL_W, colY+HDR_H, EDGE);
            ctx.drawCenteredTextWithShadow(textRenderer, HEADERS[col],
                colX + COL_W/2, colY + 5, 0xFFCCCCFF);

            List<HudModule> mods = COLS.get(col);
            for (int row = 0; row < mods.size(); row++) {
                HudModule m = mods.get(row);
                int ry = colY + HDR_H + row * ROW_H;
                boolean hov = mx >= colX && mx < colX+COL_W && my >= ry && my < ry+ROW_H;
                if (hov) { hoveredCol = col; hoveredRow = row; }

                boolean on = m.isEnabled();
                int bg   = on ? (hov ? 0xCC143020 : ON_BG)   : (hov ? 0xCC2A1010 : OFF_BG);
                int edge = on ? ON_EDGE : OFF_EDGE;
                ctx.fill(colX, ry, colX+COL_W, ry+ROW_H-1, bg);
                if (hov) ctx.fill(colX, ry, colX+COL_W, ry+1, edge);

                // Toggle pill
                int pillX = colX + COL_W - 38, pillY = ry + 5, pillW = 32, pillH = 12;
                ctx.fill(pillX, pillY, pillX+pillW, pillY+pillH, on ? 0xCC103020 : 0xCC200A0A);
                ctx.fill(pillX, pillY, pillX+pillW, pillY+1, on ? ON_EDGE : OFF_EDGE);
                ctx.fill(pillX, pillY+pillH-1, pillX+pillW, pillY+pillH, on ? ON_EDGE : OFF_EDGE);
                ctx.fill(pillX, pillY, pillX+1, pillY+pillH, on ? ON_EDGE : OFF_EDGE);
                ctx.fill(pillX+pillW-1, pillY, pillX+pillW, pillY+pillH, on ? ON_EDGE : OFF_EDGE);
                ctx.drawCenteredTextWithShadow(textRenderer,
                    on ? "§aON" : "§cOFF", pillX + pillW/2, pillY + 2, on ? ON_TXT : OFF_TXT);

                // Gear icon (if has settings) — drawn as a pixel gear, larger hit-area
                if (m.hasSettings()) {
                    int gx = pillX - 18, gy = ry + 4;
                    int gSize = 12;
                    boolean gHov = mx >= gx - 2 && mx < gx + gSize + 2 && my >= gy - 2 && my < gy + gSize + 2;
                    if (gHov) { settingsGearHovCol = col; settingsGearHovRow = row; }
                    int gFill  = gHov ? 0xFFFFFFAA : 0xFF999977;
                    int cx = gx + gSize/2, cy = gy + gSize/2;
                    // Outer ring (8 teeth via corner fills)
                    ctx.fill(cx-1, gy,       cx+1, gy+2,       gFill); // top tooth
                    ctx.fill(cx-1, gy+gSize-2, cx+1, gy+gSize, gFill); // bottom tooth
                    ctx.fill(gx,       cy-1, gx+2,       cy+1, gFill); // left tooth
                    ctx.fill(gx+gSize-2, cy-1, gx+gSize, cy+1, gFill); // right tooth
                    // Diagonal teeth
                    ctx.fill(gx+1,       gy+1,       gx+3, gy+3,         gFill);
                    ctx.fill(gx+gSize-3, gy+1,       gx+gSize-1, gy+3,   gFill);
                    ctx.fill(gx+1,       gy+gSize-3, gx+3, gy+gSize-1,   gFill);
                    ctx.fill(gx+gSize-3, gy+gSize-3, gx+gSize-1, gy+gSize-1, gFill);
                    // Body ring
                    ctx.fill(cx-2, cy-4, cx+2, cy+4, gFill);
                    ctx.fill(cx-4, cy-2, cx+4, cy+2, gFill);
                    // Center hole (punch out with background color)
                    ctx.fill(cx-1, cy-1, cx+1, cy+1, 0xCC0A0A0A);
                }

                // Module name
                ctx.drawTextWithShadow(textRenderer, m.getName(), colX + 6, ry + 7, TXT);
            }
        }

        // Footer
        ctx.drawCenteredTextWithShadow(textRenderer,
            "§7Right Shift or §cEsc§7 to close  •  §7Click toggle  •  §eClick gear§7 for settings",
            px + panelW/2, py + panelH - 14, TXT_DIM);
    }

    private void drawTabBar(DrawContext ctx, int mx, int my, int px, int tabY, int panelW) {
        String[] tabs = {"§fMods", "§bLayout"};
        int tabW = 80, tabH = 18, gap = 4;
        int startX = px + PADDING;
        for (int i = 0; i < tabs.length; i++) {
            int tx = startX + i * (tabW + gap);
            boolean sel = i == activeTab;
            boolean hov = mx >= tx && mx < tx+tabW && my >= tabY && my < tabY+tabH;
            int bg = sel ? 0xCC141428 : (hov ? 0xCC0D0D20 : 0xCC08080F);
            int ed = sel ? HDR : (hov ? EDGE_H : EDGE);
            ctx.fill(tx, tabY, tx+tabW, tabY+tabH, bg);
            ctx.fill(tx, tabY, tx+tabW, tabY+1, ed);
            ctx.fill(tx, tabY+tabH-1, tx+tabW, tabY+tabH, sel ? 0x00000000 : ed);
            ctx.fill(tx, tabY, tx+1, tabY+tabH, ed);
            ctx.fill(tx+tabW-1, tabY, tx+tabW, tabY+tabH, ed);
            ctx.drawCenteredTextWithShadow(textRenderer, tabs[i], tx + tabW/2, tabY + 5, sel ? HDR : TXT);
        }
    }

    // ── Layout editor tab ─────────────────────────────────────────────────────

    private void renderLayoutMode(DrawContext ctx, int mx, int my, int W, int H) {
        // Instruction bar at top
        ctx.fill(0, 0, W, 22, 0xCC0A0A18);
        ctx.fill(0, 21, W, 22, EDGE);
        ctx.drawCenteredTextWithShadow(textRenderer,
            "§c§lLAYOUT MODE  §r§7— §bDrag modules to reposition  •  §7Right Shift / Esc to exit",
            W/2, 6, TXT);

        // Render all enabled modules with drag handles
        for (HudModule m : HudManager.all()) {
            if (!m.isEnabled()) continue;
            int rx = (dragging == m) ? (mx - dragOffX) : m.resolveX(W, H);
            int ry = (dragging == m) ? (my - dragOffY) : m.resolveY(W, H);
            int mw = m.getWidth(W, H);
            int mh = m.getHeight(W, H);

            // Clamp
            rx = Math.max(0, Math.min(W - mw, rx));
            ry = Math.max(0, Math.min(H - mh, ry));

            // Render module preview
            try { m.render(ctx, W, H); } catch (Exception ignored) {}

            // Drag highlight box
            boolean hov = dragging == m || (dragging == null && mx >= rx && mx < rx+mw && my >= ry && my < ry+mh);
            int edgeCol = hov ? DRAG_EDG : 0x44FFFFFF;
            ctx.fill(rx,       ry,       rx+mw,     ry+1,     edgeCol);
            ctx.fill(rx,       ry+mh-1,  rx+mw,     ry+mh,    edgeCol);
            ctx.fill(rx,       ry,       rx+1,       ry+mh,    edgeCol);
            ctx.fill(rx+mw-1,  ry,       rx+mw,      ry+mh,    edgeCol);
            if (hov) ctx.fill(rx+1, ry+1, rx+mw-1, ry+mh-1, DRAG_COL);

            // Label above box when hovered
            if (hov) {
                ctx.fill(rx, ry - 12, rx + textRenderer.getWidth(m.getName()) + 4, ry, 0xBB0A0A18);
                ctx.drawTextWithShadow(textRenderer, "§b" + m.getName(), rx + 2, ry - 10, TXT);
            }
        }

        // Done button
        int bw = 80, bh = 20, bx = W/2 - bw/2, by = H - 30;
        boolean bHov = mx >= bx && mx < bx+bw && my >= by && my < by+bh;
        ctx.fill(bx, by, bx+bw, by+bh, bHov ? 0xCCCC3333 : 0xCC881111);
        ctx.fill(bx, by, bx+bw, by+1, HDR);
        ctx.drawCenteredTextWithShadow(textRenderer, "§cDone", bx + bw/2, by + 6, TXT);
    }

    // ── Settings panel ────────────────────────────────────────────────────────

    private void renderSettingsPanel(DrawContext ctx, int mx, int my, int W, int H) {
        HudModule m = settingsModule;
        List<ModuleSetting> settings = m.getSettings();
        int rows = settings.size();

        int spW = 220, spH = rows * 24 + 52;
        int spX = (W - spW) / 2, spY = (H - spH) / 2;
        settingsPanelX = spX; settingsPanelY = spY;
        settingsPanelW = spW; settingsPanelH = spH;

        // Panel BG + border
        ctx.fill(spX, spY, spX+spW, spY+spH, 0xEE050510);
        ctx.fill(spX, spY, spX+spW, spY+1, HDR);
        ctx.fill(spX, spY+spH-1, spX+spW, spY+spH, HDR);
        ctx.fill(spX, spY, spX+1, spY+spH, HDR);
        ctx.fill(spX+spW-1, spY, spX+spW, spY+spH, HDR);

        // Title
        ctx.fill(spX, spY, spX+spW, spY+20, 0xCC0A0A18);
        ctx.fill(spX, spY+20, spX+spW, spY+21, EDGE);
        ctx.drawCenteredTextWithShadow(textRenderer,
            "§c[ §f" + m.getName() + " §7Settings §c]", spX + spW/2, spY + 6, HDR);

        // Close X
        int closeX = spX + spW - 14, closeY = spY + 4;
        boolean closeHov = mx >= closeX && mx < closeX+10 && my >= closeY && my < closeY+10;
        ctx.drawTextWithShadow(textRenderer, closeHov ? "§c✕" : "§7✕", closeX, closeY, TXT);

        // Settings rows
        for (int i = 0; i < rows; i++) {
            ModuleSetting s = settings.get(i);
            int ry = spY + 26 + i * 24;
            renderSettingRow(ctx, mx, my, s, i, spX + 8, ry, spW - 16);
        }

        // Color picker (sub-overlay)
        if (colorPickerIdx >= 0) {
            renderColorPicker(ctx, mx, my, settings.get(colorPickerIdx));
        }
    }

    private void renderSettingRow(DrawContext ctx, int mx, int my,
                                   ModuleSetting s, int idx,
                                   int x, int y, int w) {
        // Label
        ctx.drawTextWithShadow(textRenderer, "§7" + s.label, x, y + 4, TXT_DIM);
        int valX = x + 90;

        switch (s.type) {
            case TOGGLE -> {
                boolean cur = HudConfig.getBool(s.key, s.boolDef);
                int pillX = valX, pillY = y + 2, pillW = 36, pillH = 12;
                ctx.fill(pillX, pillY, pillX+pillW, pillY+pillH, cur ? 0xCC103020 : 0xCC200A0A);
                ctx.fill(pillX, pillY, pillX+pillW, pillY+1, cur ? ON_EDGE : OFF_EDGE);
                ctx.fill(pillX, pillY+pillH-1, pillX+pillW, pillY+pillH, cur ? ON_EDGE : OFF_EDGE);
                ctx.fill(pillX, pillY, pillX+1, pillY+pillH, cur ? ON_EDGE : OFF_EDGE);
                ctx.fill(pillX+pillW-1, pillY, pillX+pillW, pillY+pillH, cur ? ON_EDGE : OFF_EDGE);
                ctx.drawCenteredTextWithShadow(textRenderer,
                    cur ? "§aON" : "§cOFF", pillX + pillW/2, pillY + 2, cur ? ON_TXT : OFF_TXT);
            }

            case SLIDER_INT -> {
                int cur = HudConfig.getInt(s.key, s.intDef);
                drawSlider(ctx, mx, my, valX, y + 2, w - 90, 12, idx,
                    (float)(cur - s.intMin) / (s.intMax - s.intMin),
                    String.valueOf(cur));
            }

            case SLIDER_FLOAT -> {
                float cur = HudConfig.getFloat(s.key, s.floatDef);
                drawSlider(ctx, mx, my, valX, y + 2, w - 90, 12, idx,
                    (cur - s.floatMin) / (s.floatMax - s.floatMin),
                    String.format("%.2f", cur));
            }

            case COLOR -> {
                int cur = HudConfig.getInt(s.key, s.colorDef);
                // Color preview swatch
                int sw = 20, sh = 12;
                ctx.fill(valX, y + 2, valX+sw, y+2+sh, 0xFFFFFFFF);
                ctx.fill(valX+1, y+3, valX+sw-1, y+1+sh, cur);
                boolean hov = mx >= valX && mx < valX+sw && my >= y+2 && my < y+2+sh;
                if (hov) ctx.fill(valX, y+2, valX+sw, y+3, 0xFFFFFFAA);
                ctx.drawTextWithShadow(textRenderer, "§7#" + String.format("%06X", cur & 0xFFFFFF),
                    valX + sw + 4, y + 4, TXT_DIM);
            }

            case ENUM -> {
                String cur = HudConfig.getString(s.key, s.enumDef);
                // Prev / value / next
                int arrowW = 10;
                ctx.drawTextWithShadow(textRenderer, "§7<", valX, y + 4, TXT);
                ctx.drawCenteredTextWithShadow(textRenderer, "§f" + cur,
                    valX + (w - 90)/2, y + 4, TXT);
                ctx.drawTextWithShadow(textRenderer, "§7>",
                    valX + w - 90 - arrowW, y + 4, TXT);
            }
        }
    }

    private void drawSlider(DrawContext ctx, int mx, int my,
                             int x, int y, int w, int h,
                             int idx, float t, String label) {
        // Track
        ctx.fill(x, y, x+w, y+h, 0xCC141428);
        ctx.fill(x, y, x+w, y+1, EDGE);
        ctx.fill(x, y+h-1, x+w, y+h, EDGE);
        ctx.fill(x, y, x+1, y+h, EDGE);
        ctx.fill(x+w-1, y, x+w, y+h, EDGE);

        // Fill
        int fw = (int)(t * (w - 2));
        ctx.fill(x+1, y+1, x+1+fw, y+h-1, 0xCC441010);

        // Thumb
        int tx = x + 1 + fw - 2;
        ctx.fill(tx, y, tx+4, y+h, HDR);

        // Label
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + w/2, y + 2, TXT);
    }

    private void renderColorPicker(DrawContext ctx, int mx, int my, ModuleSetting s) {
        int cur = HudConfig.getInt(s.key, s.colorDef);
        int r = (cur >> 16) & 0xFF;
        int g = (cur >> 8)  & 0xFF;
        int b = cur & 0xFF;
        int a = (cur >> 24) & 0xFF;

        int cpW = 230, cpH = 118;
        int cpX = colorPickerX, cpY = colorPickerY;

        // Shadow / backdrop
        ctx.fill(cpX + 4, cpY + 4, cpX + cpW + 4, cpY + cpH + 4, 0x88000000);

        // Main panel
        ctx.fill(cpX, cpY, cpX + cpW, cpY + cpH, 0xF2060610);

        // Top accent bar
        ctx.fill(cpX, cpY, cpX + cpW, cpY + 3, 0xFFcc2222);

        // Border
        ctx.fill(cpX,        cpY + 3,    cpX + cpW,     cpY + 4,    0xFF441111);
        ctx.fill(cpX,        cpY + cpH - 1, cpX + cpW, cpY + cpH,   0xFF331111);
        ctx.fill(cpX,        cpY,        cpX + 1,       cpY + cpH,   0xFF441111);
        ctx.fill(cpX + cpW - 1, cpY,    cpX + cpW,     cpY + cpH,   0xFF441111);

        // Header
        ctx.fill(cpX, cpY + 3, cpX + cpW, cpY + 18, 0xCC0D0D1E);
        ctx.drawCenteredTextWithShadow(textRenderer, "§c§lColor §f§lPicker", cpX + cpW/2, cpY + 6, 0xFFFFFFFF);

        // Close button (top-right X box)
        int closeX = cpX + cpW - 16, closeY = cpY + 4;
        boolean closeHov = mx >= closeX && mx < closeX + 12 && my >= closeY && my < closeY + 10;
        ctx.fill(closeX, closeY, closeX + 12, closeY + 10, closeHov ? 0xFF8B0000 : 0xFF3A0000);
        ctx.drawCenteredTextWithShadow(textRenderer, "§f✕", closeX + 6, closeY + 1, 0xFFFFAAAA);

        // Sliders (R/G/B/A)
        String[] chLabels = {"R", "G", "B", "A"};
        int[] chVals      = {r, g, b, a};
        int[] chColors    = {0xFFCC2222, 0xFF22CC22, 0xFF2222CC, 0xFFAAAAAA};
        for (int ci = 0; ci < 4; ci++) {
            int sy = cpY + 22 + ci * 20;
            // Channel label (colored)
            ctx.fill(cpX + 6, sy, cpX + 15, sy + 9, 0xFF111122);
            ctx.drawCenteredTextWithShadow(textRenderer, "§7" + chLabels[ci], cpX + 10, sy + 1, chColors[ci]);
            // Slider track
            int slX = cpX + 18, slW = cpW - 60, slH = 10;
            ctx.fill(slX, sy, slX + slW, sy + slH, 0xFF1A1A2A);
            ctx.fill(slX, sy, slX + 1, sy + slH, 0xFF333355);
            ctx.fill(slX, sy, slX + slW, sy + 1, 0xFF333355);
            // Filled portion
            int fw = (int)((chVals[ci] / 255f) * (slW - 2));
            if (fw > 0) ctx.fill(slX + 1, sy + 1, slX + 1 + fw, sy + slH - 1, (chColors[ci] & 0x00FFFFFF) | 0xAA000000);
            // Thumb
            int tx = slX + 1 + fw - 1;
            ctx.fill(tx, sy - 1, tx + 4, sy + slH + 1, 0xFFFFFFFF);
            ctx.fill(tx + 1, sy, tx + 3, sy + slH, 0xFFCCCCCC);
            // Value label
            ctx.drawTextWithShadow(textRenderer, "§7" + chVals[ci], slX + slW + 4, sy + 1, 0xFFAAAAAA);
        }

        // Color preview swatch
        int swX = cpX + cpW - 42, swY = cpY + 24, swW = 36, swH = 70;
        // Checkerboard bg to show transparency
        for (int ty = 0; ty < swH; ty += 4) {
            for (int tx2 = 0; tx2 < swW; tx2 += 4) {
                boolean checker = ((tx2/4 + ty/4) % 2 == 0);
                ctx.fill(swX + tx2, swY + ty, swX + tx2 + 4, swY + ty + 4, checker ? 0xFF555555 : 0xFF333333);
            }
        }
        ctx.fill(swX, swY, swX + swW, swY + swH, cur);
        // Swatch border
        ctx.fill(swX - 1, swY - 1, swX + swW + 1, swY, 0xFFcc2222);
        ctx.fill(swX - 1, swY + swH, swX + swW + 1, swY + swH + 1, 0xFFcc2222);
        ctx.fill(swX - 1, swY - 1, swX, swY + swH + 1, 0xFFcc2222);
        ctx.fill(swX + swW, swY - 1, swX + swW + 1, swY + swH + 1, 0xFFcc2222);
        ctx.drawCenteredTextWithShadow(textRenderer, "§7Preview", swX + swW/2, swY + swH + 3, 0xFF666666);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // MOUSE EVENTS
    // ═════════════════════════════════════════════════════════════════════════

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int imx = (int)mx, imy = (int)my;
        int W = this.width, H = this.height;

        // Color picker close
        if (colorPickerIdx >= 0) {
            ModuleSetting s = settingsModule.getSettings().get(colorPickerIdx);
            int cpW = 230, cpH = 118;
            int cpX = colorPickerX, cpY = colorPickerY;
            // Close button (top-right X box, matches renderColorPicker)
            int closeX = cpX + cpW - 16, closeY = cpY + 4;
            if (imx >= closeX && imx < closeX + 12 && imy >= closeY && imy < closeY + 10) {
                colorPickerIdx = -1;
                return true;
            }
            // Click on R/G/B/A sliders (matches new layout: sy = cpY+22+ci*20, slX=cpX+18, slW=cpW-60, slH=10)
            for (int ci = 0; ci < 4; ci++) {
                int sy = cpY + 22 + ci * 20;
                int slX = cpX + 18, slW = cpW - 60;
                if (imx >= slX && imx < slX + slW && imy >= sy && imy < sy + 10) {
                    float t = (float)(imx - slX) / slW;
                    int newVal = Math.round(t * 255);
                    int cur = HudConfig.getInt(s.key, s.colorDef);
                    int nr = (cur >> 16) & 0xFF, ng = (cur >> 8) & 0xFF, nb = cur & 0xFF, na = (cur >> 24) & 0xFF;
                    switch (ci) { case 0 -> nr = newVal; case 1 -> ng = newVal; case 2 -> nb = newVal; case 3 -> na = newVal; }
                    HudConfig.set(s.key, (na << 24) | (nr << 16) | (ng << 8) | nb);
                    HudConfig.save();
                    return true;
                }
            }
            return true; // eat all clicks while color picker open
        }

        // Settings panel
        if (settingsModule != null) {
            // Close X
            int closeX = settingsPanelX + settingsPanelW - 14, closeY = settingsPanelY + 4;
            if (imx >= closeX && imx < closeX+10 && imy >= closeY && imy < closeY+10) {
                settingsModule = null;
                return true;
            }
            handleSettingsClick(imx, imy, W, H);
            return true;
        }

        if (activeTab == 1) {
            // Layout mode — start drag
            for (HudModule m : HudManager.all()) {
                if (!m.isEnabled()) continue;
                int rx = m.resolveX(W, H), ry = m.resolveY(W, H);
                int mw = m.getWidth(W, H), mh = m.getHeight(W, H);
                if (imx >= rx && imx < rx+mw && imy >= ry && imy < ry+mh) {
                    dragging = m;
                    dragOffX = imx - rx;
                    dragOffY = imy - ry;
                    return true;
                }
            }
            // Done button
            int bw = 80, bh = 20, bx = W/2 - bw/2, by = H - 30;
            if (imx >= bx && imx < bx+bw && imy >= by && imy < by+bh) {
                activeTab = 0;
                return true;
            }
            // Tab bar click
            return handleTabClick(imx, imy);
        }

        // Mod list tab
        // Tab bar
        if (handleTabClick(imx, imy)) return true;

        // Gear icon click
        if (settingsGearHovCol >= 0 && settingsGearHovRow >= 0) {
            List<HudModule> mods = COLS.get(settingsGearHovCol);
            if (settingsGearHovRow < mods.size()) {
                settingsModule = mods.get(settingsGearHovRow);
                return true;
            }
        }

        // Toggle click
        if (hoveredCol >= 0 && hoveredRow >= 0) {
            List<HudModule> mods = COLS.get(hoveredCol);
            if (hoveredRow < mods.size()) {
                mods.get(hoveredRow).toggle();
                return true;
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    private boolean handleTabClick(int mx, int my) {
        int startX = calcPanelX() + PADDING;
        int tabY   = calcTabBarY();
        int tabW = 80, tabH = 18, gap = 4;
        for (int i = 0; i < 2; i++) {
            int tx = startX + i * (tabW + gap);
            if (mx >= tx && mx < tx+tabW && my >= tabY && my < tabY+tabH) {
                activeTab = i;
                return true;
            }
        }
        return false;
    }

    private void handleSettingsClick(int mx, int my, int W, int H) {
        HudModule m = settingsModule;
        List<ModuleSetting> settings = m.getSettings();
        for (int i = 0; i < settings.size(); i++) {
            ModuleSetting s = settings.get(i);
            int ry = settingsPanelY + 26 + i * 24;
            int valX = settingsPanelX + 8 + 90;
            int slW = settingsPanelW - 16 - 90;

            switch (s.type) {
                case TOGGLE -> {
                    if (mx >= valX && mx < valX+36 && my >= ry+2 && my < ry+14) {
                        boolean cur = HudConfig.getBool(s.key, s.boolDef);
                        HudConfig.set(s.key, !cur);
                        HudConfig.save();
                    }
                }
                case SLIDER_INT -> {
                    if (mx >= valX && mx < valX+slW && my >= ry+2 && my < ry+14) {
                        float t = (float)(mx - valX) / slW;
                        int newVal = s.intMin + Math.round(t * (s.intMax - s.intMin));
                        newVal = Math.max(s.intMin, Math.min(s.intMax, newVal));
                        HudConfig.set(s.key, newVal);
                        HudConfig.save();
                        settingsDragSlider = i;
                    }
                }
                case SLIDER_FLOAT -> {
                    if (mx >= valX && mx < valX+slW && my >= ry+2 && my < ry+14) {
                        float t = (float)(mx - valX) / slW;
                        float newVal = s.floatMin + t * (s.floatMax - s.floatMin);
                        newVal = Math.max(s.floatMin, Math.min(s.floatMax, newVal));
                        HudConfig.set(s.key, newVal);
                        HudConfig.save();
                        settingsDragSlider = i;
                    }
                }
                case COLOR -> {
                    int sw = 20;
                    if (mx >= valX && mx < valX+sw && my >= ry+2 && my < ry+14) {
                        colorPickerIdx = i;
                        colorPickerX = Math.min(mx, W - 210);
                        colorPickerY = Math.min(my, H - 100);
                    }
                }
                case ENUM -> {
                    String cur = HudConfig.getString(s.key, s.enumDef);
                    int idx = 0;
                    for (int k = 0; k < s.enumValues.length; k++) {
                        if (s.enumValues[k].equals(cur)) { idx = k; break; }
                    }
                    if (mx >= valX && mx < valX+12) { // prev
                        idx = (idx - 1 + s.enumValues.length) % s.enumValues.length;
                        HudConfig.set(s.key, s.enumValues[idx]);
                        HudConfig.save();
                    } else if (mx >= valX + slW - 14 && mx < valX + slW) { // next
                        idx = (idx + 1) % s.enumValues.length;
                        HudConfig.set(s.key, s.enumValues[idx]);
                        HudConfig.save();
                    }
                }
            }
        }
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        int imx = (int)mx, imy = (int)my;
        int W = this.width, H = this.height;

        // Drag module in layout mode
        if (activeTab == 1 && dragging != null) {
            int nx = Math.max(0, Math.min(W - dragging.getWidth(W,H), imx - dragOffX));
            int ny = Math.max(0, Math.min(H - dragging.getHeight(W,H), imy - dragOffY));
            dragging.setPixelPos(nx, ny, W, H);
            return true;
        }

        // Drag slider in settings
        if (settingsDragSlider >= 0 && settingsModule != null) {
            List<ModuleSetting> settings = settingsModule.getSettings();
            if (settingsDragSlider < settings.size()) {
                ModuleSetting s = settings.get(settingsDragSlider);
                int valX = settingsPanelX + 8 + 90;
                int slW = settingsPanelW - 16 - 90;
                float t = Math.max(0, Math.min(1, (float)(imx - valX) / slW));
                if (s.type == ModuleSetting.Type.SLIDER_INT) {
                    int nv = s.intMin + Math.round(t * (s.intMax - s.intMin));
                    HudConfig.set(s.key, nv);
                } else if (s.type == ModuleSetting.Type.SLIDER_FLOAT) {
                    float nv = s.floatMin + t * (s.floatMax - s.floatMin);
                    HudConfig.set(s.key, nv);
                }
                HudConfig.save();
            }
            return true;
        }

        // Color picker channel drag
        if (colorPickerIdx >= 0 && settingsModule != null) {
            ModuleSetting s = settingsModule.getSettings().get(colorPickerIdx);
            int cpX = colorPickerX, cpW = 230;
            for (int ci = 0; ci < 4; ci++) {
                int sy = colorPickerY + 22 + ci * 20;
                int slX = cpX + 18, slW = cpW - 60;
                if (imy >= sy && imy < sy + 10) {
                    float t = Math.max(0, Math.min(1, (float)(imx - slX) / slW));
                    int newVal = Math.round(t * 255);
                    int cur = HudConfig.getInt(s.key, s.colorDef);
                    int nr = (cur >> 16) & 0xFF, ng = (cur >> 8) & 0xFF, nb = cur & 0xFF, na = (cur >> 24) & 0xFF;
                    switch (ci) { case 0 -> nr = newVal; case 1 -> ng = newVal; case 2 -> nb = newVal; case 3 -> na = newVal; }
                    HudConfig.set(s.key, (na << 24) | (nr << 16) | (ng << 8) | nb);
                    HudConfig.save();
                    return true;
                }
            }
        }

        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        dragging = null;
        settingsDragSlider = -1;
        return super.mouseReleased(mx, my, btn);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // KEYBOARD
    // ═════════════════════════════════════════════════════════════════════════

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 344 || keyCode == 256) { // Right Shift or Escape
            if (colorPickerIdx >= 0) { colorPickerIdx = -1; return true; }
            if (settingsModule != null) { settingsModule = null; return true; }
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private int calcPanelX() {
        int totalCols = COLS.size();
        int panelW = COL_W * totalCols + PADDING * (totalCols + 1);
        return (this.width - panelW) / 2;
    }

    private int calcPanelY() {
        int maxRows = COLS.stream().mapToInt(List::size).max().orElse(0);
        int panelH  = PADDING + HDR_H + PADDING + maxRows * ROW_H + PADDING + 48;
        return (this.height - panelH) / 2;
    }

    private int calcTabBarY() {
        return calcPanelY() + HDR_H + PADDING + 2;
    }
}
