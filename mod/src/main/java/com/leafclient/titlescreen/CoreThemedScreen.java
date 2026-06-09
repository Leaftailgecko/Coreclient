package com.coreclient.titlescreen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Wraps any Minecraft sub-screen (Singleplayer, Multiplayer, Options, etc.)
 * with the Core Client themed background.
 *
 * Background behaviour:
 *   DARK          — animated pixel-art night scene
 *   LIGHT         — animated pixel-art day scene
 *   REALISM_DARK  — blurred portal/jungle screenshot
 *   REALISM_LIGHT — blurred river-valley screenshot
 *
 * The inner screen is initialised as a proper child so all its widgets
 * (buttons, lists, text fields) are fully interactive.
 */
public class CoreThemedScreen extends Screen {

    private final Screen inner;
    private final Screen parent;

    private float panOffset = 0f;
    private long  lastMs    = -1L;

    // Red edge accent matching the Core Client brand
    private static final int PANEL_EDGE = 0x55E03030;

    public CoreThemedScreen(Screen inner, Screen parent) {
        super(Text.literal("Core Client"));
        this.inner  = inner;
        this.parent = parent;
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    protected void init() {
        // Fully initialise the inner screen so its widgets work correctly.
        // We do NOT call addDrawableChild for inner because the inner screen
        // manages its own widget list; we delegate all input calls manually.
        inner.init(client, width, height);
    }

    @Override
    public void tick() {
        inner.tick();
    }

    @Override
    public void resize(net.minecraft.client.MinecraftClient mc, int w, int h) {
        super.resize(mc, w, h);
        inner.resize(mc, w, h);
    }

    // ── Rendering ───────────────────────────────────────────────────────────

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        if (lastMs < 0) lastMs = now;
        float dt = Math.min((now - lastMs) / 1000f, 0.05f);
        lastMs = now;
        panOffset += dt * 38f;

        int W = width, H = height;

        // ── Background (heavy blur = blurPasses 5) ────────────────────────────
        CoreWorldRenderer.render(ctx, W, H, panOffset, 5);

        // ── Additional frosted-glass overlay ─────────────────────────────────
        ThemeConfig.Theme theme = ThemeConfig.get();
        boolean dark = ThemeConfig.isDark();

        // Base tint layer
        int glassBase = switch (theme) {
            case REALISM_DARK  -> 0xCC000208;
            case REALISM_LIGHT -> 0xBB7A9EC0;
            case LIGHT         -> 0xBB8AAED6;
            default            -> 0xBB000005;    // DARK
        };
        ctx.fill(0, 0, W, H, glassBase);

        // Gradient depth
        ctx.fillGradient(0, 0,   W, H/2, dark ? 0x220A0A15 : 0x22C8DCF0, 0x00000000);
        ctx.fillGradient(0, H/2, W, H,   0x00000000, dark ? 0x220A0A15 : 0x22C8DCF0);

        // ── Content panel ─────────────────────────────────────────────────────
        int padX = 20, padY = 16;
        int px1 = padX, py1 = padY, px2 = W - padX, py2 = H - padY;

        switch (theme) {
            case DARK          -> ctx.fillGradient(px1, py1, px2, py2, 0xCC0A0808, 0xDD0D0A0A);
            case LIGHT         -> ctx.fillGradient(px1, py1, px2, py2, 0xCCD8E8F4, 0xDDC8DCF0);
            case REALISM_DARK  -> ctx.fillGradient(px1, py1, px2, py2, 0xCC060408, 0xDD080508);
            case REALISM_LIGHT -> ctx.fillGradient(px1, py1, px2, py2, 0xCCC8DCF0, 0xDDB8CDE0);
        }

        // Red top accent strip
        ctx.fill(px1 + 6, py1, px2 - 6, py1 + 1, 0xAAE03030);

        // Panel border
        ctx.fill(px1,   py1,   px2,   py1 + 1, PANEL_EDGE);
        ctx.fill(px1,   py2-1, px2,   py2,     PANEL_EDGE);
        ctx.fill(px1,   py1,   px1+1, py2,     PANEL_EDGE);
        ctx.fill(px2-1, py1,   px2,   py2,     PANEL_EDGE);

        // ── Inner screen content ──────────────────────────────────────────────
        // Pass hovered coordinates so tooltips/highlights work
        inner.render(ctx, mx, my, delta);
    }

    // ── Input delegation ────────────────────────────────────────────────────
    // Every input must be forwarded to the inner screen so its widgets respond.

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        return inner.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        return inner.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        return inner.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmt, double vAmt) {
        return inner.mouseScrolled(mx, my, hAmt, vAmt);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        // Escape returns to title screen
        if (key == 256) { client.setScreen(parent); return true; }
        return inner.keyPressed(key, scan, mods);
    }

    @Override
    public boolean keyReleased(int key, int scan, int mods) {
        return inner.keyReleased(key, scan, mods);
    }

    @Override
    public boolean charTyped(char chr, int mods) {
        return inner.charTyped(chr, mods);
    }

    // ── Navigation ──────────────────────────────────────────────────────────

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
