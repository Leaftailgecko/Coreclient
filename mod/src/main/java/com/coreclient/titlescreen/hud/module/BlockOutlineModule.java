package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class BlockOutlineModule extends HudModule {
    public static boolean isActive = false;

    public BlockOutlineModule() { super("block_outline", "Block Outline", false); }

    @Override
    public void setEnabled(boolean v) {
        super.setEnabled(v);
        isActive = v;
    }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        // Logic handled via WorldRendererMixin; nothing to draw on HUD
    }
}
