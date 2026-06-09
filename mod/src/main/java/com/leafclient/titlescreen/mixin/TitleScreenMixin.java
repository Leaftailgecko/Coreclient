package com.coreclient.titlescreen.mixin;

import com.coreclient.titlescreen.CoreThemedScreen;
import com.coreclient.titlescreen.CoreWorldRenderer;
import com.coreclient.titlescreen.ThemeConfig;
import com.coreclient.titlescreen.widget.BarTab;
import com.coreclient.titlescreen.widget.CoreBtn;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.gui.screen.option.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screen.option.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import com.coreclient.titlescreen.hud.screen.HudMenuScreen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    // ── Button dimensions — 30% smaller than original ───────────────────────
    @Unique private static final int BTN_W   = 140;
    @Unique private static final int BTN_H   = 15;
    @Unique private static final int BTN_GAP = 3;
    @Unique private static final int BTN_R   = 3;

    // ── Bottom tab bar ──────────────────────────────────────────────────────
    @Unique private static final int TAB_W   = 36;
    @Unique private static final int TAB_H   = 28;
    @Unique private static final int TAB_GAP = 3;
    @Unique private static final int BAR_PAD = 8;

    // ── Top-right: Dark/Light toggle ────────────────────────────────────────
    @Unique private static final int CUS_W   = 70;
    @Unique private static final int CUS_H   = 13;
    @Unique private static final int CUS_PAD = 6;

    // ── Top-left: Realism toggle ─────────────────────────────────────────────
    @Unique private static final int RLM_W   = 84;
    @Unique private static final int RLM_H   = 13;
    @Unique private static final int RLM_PAD = 6;

    // ── Button colours ───────────────────────────────────────────────────────
    @Unique private static final int C_BG     = 0xCC080608;
    @Unique private static final int C_HOV    = 0xDD1A0C0C;
    @Unique private static final int C_EDGE   = 0x22FFFFFF;
    @Unique private static final int C_EDGE_H = 0x44FFFFFF;
    @Unique private static final int C_TXT    = 0xFFEEE8E8;

    // ── Store button — green ─────────────────────────────────────────────────
    @Unique private static final int C_F_BG   = 0xCC0A2410;
    @Unique private static final int C_F_HOV  = 0xDD143020;
    @Unique private static final int C_F_EDGE = 0x7755CC44;
    @Unique private static final int C_F_EH   = 0xAA55CC44;
    @Unique private static final int C_F_TXT  = 0xFF55CC44;

    // ── Dark/Light button — subtle purple accent ─────────────────────────────
    @Unique private static final int C_CUS_BG   = 0xCC0A0818;
    @Unique private static final int C_CUS_HOV  = 0xCC1A0A30;
    @Unique private static final int C_CUS_EDGE = 0x558855CC;
    @Unique private static final int C_CUS_EH   = 0xAA8855CC;
    @Unique private static final int C_CUS_TXT  = 0xFFCC99FF;

    // ── Realism button — amber/gold accent ───────────────────────────────────
    @Unique private static final int C_RLM_BG   = 0xCC180E00;
    @Unique private static final int C_RLM_HOV  = 0xCC2A1800;
    @Unique private static final int C_RLM_EDGE = 0x55CC8822;
    @Unique private static final int C_RLM_EH   = 0xAACC8822;
    @Unique private static final int C_RLM_TXT  = 0xFFFFCC66;
    // When realism is ON, brighter gold
    @Unique private static final int C_RLM_ON_BG   = 0xCC201400;
    @Unique private static final int C_RLM_ON_HOV  = 0xCC3A2400;
    @Unique private static final int C_RLM_ON_EDGE = 0x99FFAA00;
    @Unique private static final int C_RLM_ON_EH   = 0xCCFFAA00;
    @Unique private static final int C_RLM_ON_TXT  = 0xFFFFEE88;

    @Unique private float panOffset = 0f;
    @Unique private long  lastMs    = -1L;

    @Unique private static final String SERVER_IP   = "updates-technological.gl.joinmc.link";
    @Unique private static final String SERVER_NAME = "Core Client Featured";

    protected TitleScreenMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void coreInit(CallbackInfo ci) {
        List<ClickableWidget> rem = new ArrayList<>();
        for (var c : this.children()) if (c instanceof ClickableWidget w) rem.add(w);
        rem.forEach(this::remove);

        int cx = this.width / 2;
        int logoH   = 48;
        int totalBH = BTN_H * 4 + BTN_GAP * 3;
        int blockH  = logoH + 12 + totalBH;
        int btnY    = this.height / 2 - blockH / 2 + logoH + 12;

        // ── Main buttons ─────────────────────────────────────────────────────
        addDrawableChild(new CoreBtn(cx - BTN_W/2, btnY, BTN_W, BTN_H,
            Text.literal("Singleplayer"),
            b -> client.setScreen(wrapScreen(new SelectWorldScreen(getTitleScreen()))),
            C_BG, C_HOV, C_EDGE, C_EDGE_H, C_TXT, BTN_R));

        addDrawableChild(new CoreBtn(cx - BTN_W/2, btnY + BTN_H + BTN_GAP, BTN_W, BTN_H,
            Text.literal("Multiplayer"),
            b -> client.setScreen(wrapScreen(new MultiplayerScreen(getTitleScreen()))),
            C_BG, C_HOV, C_EDGE, C_EDGE_H, C_TXT, BTN_R));

        addDrawableChild(new CoreBtn(cx - BTN_W/2, btnY + (BTN_H + BTN_GAP)*2, BTN_W, BTN_H,
            Text.literal("Featured"),
            b -> joinServer(),
            C_F_BG, C_F_HOV, C_F_EDGE, C_F_EH, C_F_TXT, BTN_R));

        addDrawableChild(new CoreBtn(cx - BTN_W/2, btnY + (BTN_H + BTN_GAP)*3, BTN_W, BTN_H,
            Text.literal("Mods"),
            b -> client.setScreen(new HudMenuScreen()),
            C_CUS_BG, C_CUS_HOV, C_CUS_EDGE, C_CUS_EH, C_CUS_TXT, BTN_R));

        // ── Top-right: Dark / Light toggle ───────────────────────────────────
        addDrawableChild(new CoreBtn(
            this.width - CUS_W - CUS_PAD, CUS_PAD, CUS_W, CUS_H,
            Text.literal(ThemeConfig.darkLightLabel()),
            b -> {
                ThemeConfig.toggleDarkLight();
                client.setScreen(getTitleScreen());
            },
            C_CUS_BG, C_CUS_HOV, C_CUS_EDGE, C_CUS_EH, C_CUS_TXT, 3));

        // ── Top-left: Realism toggle ──────────────────────────────────────────
        boolean realismOn = ThemeConfig.isRealism();
        addDrawableChild(new CoreBtn(
            RLM_PAD, CUS_PAD, RLM_W, RLM_H,
            Text.literal(ThemeConfig.realismLabel()),
            b -> {
                ThemeConfig.toggleRealism();
                client.setScreen(getTitleScreen());
            },
            realismOn ? C_RLM_ON_BG   : C_RLM_BG,
            realismOn ? C_RLM_ON_HOV  : C_RLM_HOV,
            realismOn ? C_RLM_ON_EDGE : C_RLM_EDGE,
            realismOn ? C_RLM_ON_EH   : C_RLM_EH,
            realismOn ? C_RLM_ON_TXT  : C_RLM_TXT,
            3));

        // ── Bottom tab bar ────────────────────────────────────────────────────
        String[] labels = {"Settings", "Access.", "Realms", "Language"};
        int totalTabW = TAB_W * 4 + TAB_GAP * 3;
        int tabX = cx - totalTabW / 2;
        int tabY = this.height - TAB_H - BAR_PAD;
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            addDrawableChild(new BarTab(
                tabX + (TAB_W + TAB_GAP) * i, tabY, TAB_W, TAB_H,
                labels[i], i, b -> handleTab(idx)));
        }
    }

    @Unique
    private Screen wrapScreen(Screen inner) {
        return new CoreThemedScreen(inner, this);
    }

    @Unique
    private Screen getTitleScreen() {
        return (Screen)(Object)this;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.currentTimeMillis();
        if (lastMs < 0) lastMs = now;
        float dt = Math.min((now - lastMs) / 1000f, 0.05f);
        lastMs = now;
        panOffset += dt * 38f;

        int W = this.width, H = this.height;

        CoreWorldRenderer.render(ctx, W, H, panOffset, 0);

        int lcx    = W / 2;
        int logoH  = 48;
        int totalBH = BTN_H*3+BTN_GAP*2;
        int blockH  = logoH+12+totalBH;
        int blockY  = H/2-blockH/2;

        drawCoreShield(ctx, lcx - 42, blockY + 4, 32);

        var ms = ctx.getMatrices();
        ms.push(); ms.scale(1.6f, 1.6f, 1f);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("CORE"),
            (int)((lcx + 16) / 1.6f), (int)(blockY / 1.6f) + 1, 0xFFFFFFFF);
        ms.pop();

        ms.push(); ms.scale(0.8f, 0.8f, 1f);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("CLIENT"),
            (int)((lcx + 16) / 0.8f), (int)((blockY + 18) / 0.8f), 0xFFFFAAAA);
        ms.pop();

        ms.push(); ms.scale(0.75f, 0.75f, 1f);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Core Client  v1.0.0"),
            8, (int)((H - 10) / 0.75f), 0x40FFFFFF);
        ms.pop();

        super.render(ctx, mx, my, delta);
    }

    @Unique
    private void drawCoreShield(DrawContext ctx, int x, int y, int size) {
        int redTop = 0xFFE03030, redMid = 0xFFCC2020, redBot = 0xFF8B1010;
        for (int row = 0; row < size; row++) {
            float t = (float) row / size;
            int halfW;
            if (row < size/5) {
                halfW = (int)(size*0.42f*(0.7f+0.3f*(row/(size/5f))));
            } else if (row < size*4/5) {
                halfW = (int)(size*0.42f);
            } else {
                float prog = (row - size*4f/5)/(size/5f);
                halfW = (int)(size*0.42f*(1f-prog));
            }
            if (halfW <= 0) continue;
            int rowColor = t < 0.4f ? redTop : t < 0.7f ? redMid : redBot;
            int cx2 = x + size/2;
            ctx.fill(cx2-halfW, y+row, cx2+halfW, y+row+1, rowColor);
        }
        for (int row=2; row<size/3; row++) {
            int hw = Math.min(row-1, size/6);
            ctx.fill(x+size/2-size/4, y+row, x+size/2-size/4+hw, y+row+1, 0x22FFFFFF);
        }
        int lx=x+size/2-3, ly=y+size/2-4, lw=7, lh=9, thick=2;
        ctx.fill(lx, ly,          lx+lw, ly+thick, 0xFFFFFFFF);
        ctx.fill(lx, ly+lh-thick, lx+lw, ly+lh,    0xFFFFFFFF);
        ctx.fill(lx, ly,          lx+thick, ly+lh,  0xFFFFFFFF);
    }

    @Unique
    private void handleTab(int i) {
        Screen ts = getTitleScreen();
        switch(i) {
            case 0 -> client.setScreen(wrapScreen(new OptionsScreen(ts, client.options)));
            case 1 -> client.setScreen(wrapScreen(new AccessibilityOptionsScreen(ts, client.options)));
            case 2 -> client.setScreen(wrapScreen(new MultiplayerScreen(ts)));
            case 3 -> client.setScreen(wrapScreen(new LanguageOptionsScreen(ts, client.options, client.getLanguageManager())));
        }
    }


    @Unique
    private void joinServer() {
        ServerList list = new ServerList(client);
        list.loadFile();
        boolean found = false;
        for (int i = 0; i < list.size(); i++)
            if (list.get(i).address.equals(SERVER_IP)) { found = true; break; }
        if (!found) {
            list.add(new ServerInfo(SERVER_NAME, SERVER_IP, ServerInfo.ServerType.OTHER), true);
            list.saveFile();
        }
        ConnectScreen.connect(getTitleScreen(), client,
            ServerAddress.parse(SERVER_IP),
            new ServerInfo(SERVER_NAME, SERVER_IP, ServerInfo.ServerType.OTHER),
            false, null);
    }
}
