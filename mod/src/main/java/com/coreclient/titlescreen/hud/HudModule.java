package com.coreclient.titlescreen.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class HudModule {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String id;
    private final String name;
    private boolean enabled;

    // Screen-relative position (0-1 range for persistence; resolved to pixels at render time)
    private float posX = -1; // -1 = use default
    private float posY = -1;

    public HudModule(String id, String name, boolean enabledByDefault) {
        this.id = id;
        this.name = name;
        this.enabled = enabledByDefault;
    }

    public String getId()   { return id; }
    public String getName() { return name; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean v) { enabled = v; HudConfig.save(); }
    public void toggle() { setEnabled(!enabled); }

    // ── Position ─────────────────────────────────────────────────────────────

    /** Override to provide a sensible default pixel X for this module. */
    public int getDefaultX(int screenW, int screenH) { return 4; }
    /** Override to provide a sensible default pixel Y for this module. */
    public int getDefaultY(int screenW, int screenH) { return 4; }

    /** Returns pixel X, using saved fractional position or default. */
    public int resolveX(int screenW, int screenH) {
        if (posX < 0) return getDefaultX(screenW, screenH);
        return Math.max(0, Math.min(screenW - getWidth(screenW, screenH), (int)(posX * screenW)));
    }

    /** Returns pixel Y, using saved fractional position or default. */
    public int resolveY(int screenW, int screenH) {
        if (posY < 0) return getDefaultY(screenW, screenH);
        return Math.max(0, Math.min(screenH - getHeight(screenW, screenH), (int)(posY * screenH)));
    }

    /** Approximate width of this module in pixels (for drag bounds). Override for accuracy. */
    public int getWidth(int screenW, int screenH)  { return 80; }
    /** Approximate height of this module in pixels (for drag bounds). Override for accuracy. */
    public int getHeight(int screenW, int screenH) { return 13; }

    /** Save fractional position from pixel coords. */
    public void setPixelPos(int px, int py, int screenW, int screenH) {
        this.posX = (float) px / screenW;
        this.posY = (float) py / screenH;
        HudConfig.set(id + "_px", this.posX);
        HudConfig.set(id + "_py", this.posY);
        HudConfig.save();
    }

    /** Restore position from config. */
    public void loadPos() {
        float lx = HudConfig.getFloat(id + "_px", -1f);
        float ly = HudConfig.getFloat(id + "_py", -1f);
        if (lx >= 0) posX = lx;
        if (ly >= 0) posY = ly;
    }

    // ── Settings API ─────────────────────────────────────────────────────────

    /** Return true if this module has configurable settings. */
    public boolean hasSettings() { return false; }

    /** List of settings descriptors for the settings panel. */
    public List<ModuleSetting> getSettings() { return new ArrayList<>(); }

    // ── Render ───────────────────────────────────────────────────────────────

    /** Called every frame while in-game. Draw your overlay here. */
    public abstract void render(DrawContext ctx, int screenW, int screenH);

    // ── Shared helpers ───────────────────────────────────────────────────────
    protected static final int BG   = 0xAA000000;
    protected static final int EDGE = 0x55FFFFFF;

    protected void drawPanel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x,   y,   x+w, y+h, BG);
        ctx.fill(x,   y,   x+w, y+1, EDGE);
        ctx.fill(x,   y+h-1, x+w, y+h, EDGE);
        ctx.fill(x,   y,   x+1, y+h, EDGE);
        ctx.fill(x+w-1, y, x+w, y+h, EDGE);
    }

    protected void drawLabel(DrawContext ctx, int x, int y, String label, String value) {
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawTextWithShadow(tr, label, x, y, 0xFFAAAAAA);
        ctx.drawTextWithShadow(tr, value, x + tr.getWidth(label), y, 0xFFFFFFFF);
    }

    // ── Setting descriptor ────────────────────────────────────────────────────

    public static class ModuleSetting {
        public enum Type { TOGGLE, SLIDER_INT, SLIDER_FLOAT, COLOR, ENUM }

        public final String key;
        public final String label;
        public final Type type;
        // For SLIDER_INT
        public int    intMin, intMax, intDef;
        // For SLIDER_FLOAT
        public float  floatMin, floatMax, floatDef;
        // For COLOR
        public int    colorDef;
        // For TOGGLE
        public boolean boolDef;
        // For ENUM
        public String[] enumValues;
        public String   enumDef;

        private ModuleSetting(String key, String label, Type type) {
            this.key = key; this.label = label; this.type = type;
        }

        public static ModuleSetting toggle(String key, String label, boolean def) {
            var s = new ModuleSetting(key, label, Type.TOGGLE); s.boolDef = def; return s;
        }
        public static ModuleSetting sliderInt(String key, String label, int min, int max, int def) {
            var s = new ModuleSetting(key, label, Type.SLIDER_INT);
            s.intMin = min; s.intMax = max; s.intDef = def; return s;
        }
        public static ModuleSetting sliderFloat(String key, String label, float min, float max, float def) {
            var s = new ModuleSetting(key, label, Type.SLIDER_FLOAT);
            s.floatMin = min; s.floatMax = max; s.floatDef = def; return s;
        }
        public static ModuleSetting color(String key, String label, int def) {
            var s = new ModuleSetting(key, label, Type.COLOR); s.colorDef = def; return s;
        }
        public static ModuleSetting enumSetting(String key, String label, String[] values, String def) {
            var s = new ModuleSetting(key, label, Type.ENUM);
            s.enumValues = values; s.enumDef = def; return s;
        }
    }
}
