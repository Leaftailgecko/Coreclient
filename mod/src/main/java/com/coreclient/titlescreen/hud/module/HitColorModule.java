package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class HitColorModule extends HudModule {
    public static boolean isActive = false;

    public HitColorModule() { super("hit_color", "Hit Color", false); }

    @Override
    public void setEnabled(boolean v) { super.setEnabled(v); isActive = v; }

    @Override
    public void render(DrawContext ctx, int W, int H) {}
}
