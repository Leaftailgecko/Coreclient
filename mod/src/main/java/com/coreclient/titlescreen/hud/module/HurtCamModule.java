package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;

public class HurtCamModule extends HudModule {
    public static boolean isActive = false;

    public HurtCamModule() { super("hurt_cam", "No Hurt Cam", false); }

    @Override
    public void setEnabled(boolean v) {
        super.setEnabled(v);
        isActive = v;
    }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        // No visual; logic applied via HurtCamMixin
    }
}
