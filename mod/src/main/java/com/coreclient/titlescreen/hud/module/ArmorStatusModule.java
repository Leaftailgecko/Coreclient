package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.Collection;

public class ArmorStatusModule extends HudModule {
    public ArmorStatusModule() { super("armor_status", "Armor & Status", true); }

    @Override public int getDefaultX(int w, int h) { return w - 72; }
    @Override public int getDefaultY(int w, int h) { return 4; }
    @Override public int getWidth(int w, int h)    { return 70; }
    @Override public int getHeight(int w, int h)   { return 4 * 12 + 6; }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        var p = mc.player;
        if (p == null) return;
        var tr = mc.textRenderer;

        ItemStack[] slots = {
            p.getInventory().getArmorStack(3),
            p.getInventory().getArmorStack(2),
            p.getInventory().getArmorStack(1),
            p.getInventory().getArmorStack(0)
        };
        String[] names = {"H","C","L","B"};

        int rx = resolveX(W, H), ry = resolveY(W, H);
        drawPanel(ctx, rx - 2, ry - 2, 70, 4 * 12 + 6);
        for (int i = 0; i < 4; i++) {
            ItemStack s = slots[i];
            String label = names[i] + ": ";
            int lineY = ry + i * 12;
            if (s.isEmpty()) {
                ctx.drawTextWithShadow(tr, label + "---", rx, lineY, 0x55FFFFFF);
            } else {
                int dur = s.getMaxDamage() - s.getDamage();
                int max = s.getMaxDamage();
                float pct = max > 0 ? (float) dur / max : 1f;
                int col = pct > 0.5f ? 0xFF55FF55 : pct > 0.25f ? 0xFFFFFF55 : 0xFFFF5555;
                ctx.drawTextWithShadow(tr, label + dur + "/" + max, rx, lineY, col);
            }
        }

        Collection<StatusEffectInstance> effects = p.getStatusEffects();
        if (!effects.isEmpty()) {
            int ey = ry + 4 * 12 + 10;
            int eIdx = 0;
            for (StatusEffectInstance eff : effects) {
                if (eIdx >= 5) break;
                String name = eff.getEffectType().value().getName().getString();
                int ticks = eff.getDuration();
                String time = ticks > 20 ? (ticks / 20) + "s" : "<1s";
                int col = eff.getEffectType().value().getColor() | 0xFF000000;
                ctx.drawTextWithShadow(tr, name + " " + time, rx, ey + eIdx * 10, col);
                eIdx++;
            }
        }
    }
}
