package com.coreclient.titlescreen.hud;

import com.coreclient.titlescreen.hud.module.*;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class HudManager {
    private static final List<HudModule> MODULES = new ArrayList<>();

    public static final List<HudModule> HUD_MODULES    = new ArrayList<>();
    public static final List<HudModule> COMBAT_MODULES = new ArrayList<>();

    public static void init() {
        HudConfig.load();

        register(new CoordinatesModule(),     HUD_MODULES);
        register(new KeyStrokesModule(),      HUD_MODULES);
        register(new FpsPingModule(),         HUD_MODULES);
        register(new CpsModule(),             HUD_MODULES);
        register(new ArmorStatusModule(),     HUD_MODULES);
        register(new ComboReachModule(),      HUD_MODULES);
        register(new MemoryModule(),          HUD_MODULES);

        register(new CrosshairModule(),       COMBAT_MODULES);
        register(new HurtCamModule(),         COMBAT_MODULES);
        register(new ToggleSprintModule(),    COMBAT_MODULES);
        register(new BlockOutlineModule(),    COMBAT_MODULES);
        register(new ParticleChangerModule(), COMBAT_MODULES);
        register(new TntCountdownModule(),    COMBAT_MODULES);
        register(new HitColorModule(),        COMBAT_MODULES);
    }

    private static void register(HudModule m, List<HudModule> category) {
        m.setEnabled(HudConfig.get(m.getId(), m.isEnabled()));
        m.loadPos();
        MODULES.add(m);
        category.add(m);
    }

    public static List<HudModule> all() { return MODULES; }

    public static void renderAll(DrawContext ctx, int w, int h) {
        for (HudModule m : MODULES) {
            if (m.isEnabled()) {
                try { m.render(ctx, w, h); } catch (Exception ignored) {}
            }
        }
    }
}
