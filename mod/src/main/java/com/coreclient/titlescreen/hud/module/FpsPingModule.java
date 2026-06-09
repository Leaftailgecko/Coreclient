package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class FpsPingModule extends HudModule {
    public FpsPingModule() { super("fps_ping", "FPS & Ping", true); }

    @Override public int getDefaultX(int w, int h) { return 4; }
    @Override public int getDefaultY(int w, int h) { return 20; }
    @Override public int getWidth(int w, int h)    { return 110; }
    @Override public int getHeight(int w, int h)   { return 13; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        int fps = mc.getCurrentFps();
        int ping = 0;
        if (mc.player != null && mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        int fpsColor  = fps  >= 60 ? 0xFF55FF55 : fps  >= 30 ? 0xFFFFFF55 : 0xFFFF5555;
        int pingColor = ping <= 50 ? 0xFF55FF55 : ping <= 100 ? 0xFFFFFF55 : 0xFFFF5555;

        var tr = mc.textRenderer;
        int rx = resolveX(W, H), ry = resolveY(W, H);
        String fpsStr  = String.valueOf(fps);
        String pingStr = ping + "ms";
        int pw = tr.getWidth("FPS: " + fpsStr + "  Ping: " + pingStr) + 6;
        drawPanel(ctx, rx, ry, pw, 13);

        int tx = rx + 3;
        ctx.drawTextWithShadow(tr, "FPS: ", tx, ry + 3, 0xFFAAAAAA);
        tx += tr.getWidth("FPS: ");
        ctx.drawTextWithShadow(tr, fpsStr, tx, ry + 3, fpsColor);
        tx += tr.getWidth(fpsStr);
        ctx.drawTextWithShadow(tr, "  Ping: ", tx, ry + 3, 0xFFAAAAAA);
        tx += tr.getWidth("  Ping: ");
        ctx.drawTextWithShadow(tr, pingStr, tx, ry + 3, pingColor);
    }
}
