package com.coreclient.titlescreen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class CoreWorldRenderer {

    // ── Screenshot texture identifiers ───────────────────────────────────────
    private static final Identifier BG_REALISM_DARK  =
        Identifier.of("core-titlescreen", "textures/gui/bg_realism_dark.png");
    private static final Identifier BG_REALISM_LIGHT =
        Identifier.of("core-titlescreen", "textures/gui/bg_realism_light.png");

    // ── Dark mode (night jungle) colours ────────────────────────────────────
    private static final int D_SKY_TOP  = 0xFF050810;
    private static final int D_SKY_BOT  = 0xFF0D1520;
    private static final int D_GRASS    = 0xFF1A3A10;
    private static final int D_GRASS_S  = 0xFF102808;
    private static final int D_DIRT     = 0xFF3A2010;
    private static final int D_STONE    = 0xFF252525;
    private static final int D_LEAF_A   = 0xFF0D2A08;
    private static final int D_LEAF_B   = 0xFF142E0A;
    private static final int D_LOG      = 0xFF2A1A08;
    private static final int D_WATER    = 0xCC102040;
    private static final int D_BEDROCK  = 0xFF0A0A0A;
    private static final int D_FIRE_A   = 0xFFFF6600;
    private static final int D_FIRE_B   = 0xFFFFAA00;
    private static final int D_PORTAL_A = 0xFF6600CC;
    private static final int D_PORTAL_B = 0xFF9933FF;

    // ── Light mode (day landscape) colours ──────────────────────────────────
    private static final int L_SKY_TOP  = 0xFF5B8DD9;
    private static final int L_SKY_BOT  = 0xFF87CEEB;
    private static final int L_SUN      = 0xFFFFFFAA;
    private static final int L_SUN_GLOW = 0x33FFFFCC;
    private static final int L_CLOUD    = 0xFFFFFFFF;
    private static final int L_CLOUD_S  = 0xFFCCCCCC;
    private static final int L_GRASS    = 0xFF5D9E3F;
    private static final int L_GRASS_S  = 0xFF4A7D2E;
    private static final int L_DIRT_A   = 0xFF8B5E3C;
    private static final int L_DIRT_B   = 0xFF7D5230;
    private static final int L_DIRT_C   = 0xFF6B4423;
    private static final int L_STONE    = 0xFF888888;
    private static final int L_LOG      = 0xFF5C3D1A;
    private static final int L_LOG_RING = 0xFF3D2810;
    private static final int L_LEAF_A   = 0xFF2D6E1E;
    private static final int L_LEAF_B   = 0xFF3A8A28;
    private static final int L_WATER    = 0xD12A5FAA;
    private static final int L_BEDROCK  = 0xFF222222;

    private static final int BS      = 12;
    private static final int[] HEIGHTS = genHeights(100);

    private static int[] genHeights(int n) {
        int[] h = new int[n]; long s = 42L; int cur = 7;
        for (int i = 0; i < n; i++) {
            s = (s * 1664525L + 1013904223L) & 0xFFFFFFFFL;
            double r = (s & 0xFFFFFFFFL) / (double)0xFFFFFFFFL;
            cur = MathHelper.clamp(cur + (int)((r - 0.5) * 2.5), 4, 12);
            h[i] = cur;
        }
        return h;
    }

    private static int rng(int seed) {
        seed ^= seed << 13; seed ^= seed >> 17; seed ^= seed << 5;
        return seed & 0x7FFFFFFF;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Primary render entry — called by title screen and CoreThemedScreen
    // blurPasses: 0 = title screen (light blur added separately per mode),
    //             5 = sub-screens (heavy frosted glass)
    // ─────────────────────────────────────────────────────────────────────────
    public static void render(DrawContext ctx, int W, int H, float panOffset, int blurPasses) {
        ThemeConfig.Theme theme = ThemeConfig.get();

        if (theme == ThemeConfig.Theme.REALISM_DARK || theme == ThemeConfig.Theme.REALISM_LIGHT) {
            renderRealismScreenshot(ctx, W, H, theme, blurPasses);
        } else {
            if (theme == ThemeConfig.Theme.DARK) {
                renderDark(ctx, W, H, panOffset);
            } else {
                renderLight(ctx, W, H, panOffset);
            }
            applyBlur(ctx, W, H, blurPasses, theme == ThemeConfig.Theme.DARK);
        }
    }

    public static void render(DrawContext ctx, int W, int H, float panOffset) {
        render(ctx, W, H, panOffset, 0);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // REALISM — draw screenshot texture + blur overlay
    // ─────────────────────────────────────────────────────────────────────────
    private static void renderRealismScreenshot(DrawContext ctx, int W, int H,
                                                 ThemeConfig.Theme theme, int blurPasses) {
        boolean dark = (theme == ThemeConfig.Theme.REALISM_DARK);
        Identifier tex = dark ? BG_REALISM_DARK : BG_REALISM_LIGHT;

        // Solid black base so no animated background shows through
        ctx.fill(0, 0, W, H, 0xFF000000);

        // Draw screenshot texture filling the screen.
        // 9-arg DrawContext.drawTexture (MC 1.21.4):
        //   drawTexture(layerFactory, id, x, y, u, v, width, height, texWidth, texHeight)
        // Setting texWidth=texHeight=W/H forces UV range 0..1 exactly.
        ctx.drawTexture(RenderLayer::getGuiTextured, tex, 0, 0, 0f, 0f, W, H, W, H);

        // ── Blur passes — simulate frosted/smeared glass ──────────────────────
        // Always apply at least a base blur on the title screen
        int totalPasses = Math.max(blurPasses, 3);

        // Tinted dark overlay to desaturate
        int baseOverlay = dark ? 0x55000008 : 0x33001020;
        ctx.fill(0, 0, W, H, baseOverlay);

        // Stacked semi-transparent fills that simulate gaussian blur
        for (int i = 0; i < totalPasses; i++) {
            int alpha = 0x18 + (i * 0x08);
            int col   = dark
                ? (alpha << 24) | 0x000005
                : (alpha << 24) | 0x8AAECC;
            ctx.fill(0, 0, W, H, col);
        }

        // Gradient overlays top/bottom/sides to smear edges further
        ctx.fillGradient(0, 0,     W, H/3,   dark ? 0x55000000 : 0x33000000, 0x00000000);
        ctx.fillGradient(0, H*2/3, W, H,     0x00000000, dark ? 0x77000000 : 0x55000000);
        ctx.fillGradient(0, 0,     W/5, H,   dark ? 0x55000000 : 0x33000000, 0x00000000);
        ctx.fillGradient(W*4/5, 0, W,   H,   0x00000000, dark ? 0x55000000 : 0x33000000);

        // Extra heavy passes if this is a sub-screen (blurPasses >= 5)
        if (blurPasses >= 5) {
            int heavyCol = dark ? 0xAA000008 : 0x998AAECC;
            ctx.fill(0, 0, W, H, heavyCol);
            ctx.fillGradient(0, 0, W, H/2, dark ? 0x220A0A15 : 0x22C0D4E8, 0x00000000);
            ctx.fillGradient(0, H/2, W, H, 0x00000000, dark ? 0x220A0A15 : 0x22C0D4E8);
        }
    }

    private static void applyBlur(DrawContext ctx, int W, int H, int blurPasses, boolean dark) {
        if (blurPasses <= 0) return;
        int alpha = Math.min(blurPasses * 0x28, 0xCC);
        int blurCol = dark
            ? (alpha << 24) | 0x000005
            : (alpha << 24) | 0x8AAED6;
        ctx.fill(0, 0, W, H, blurCol);
        ctx.fillGradient(0, 0,   W, H/2, (blurCol & 0x00FFFFFF) | ((alpha/2) << 24), 0x00000000);
        ctx.fillGradient(0, H/2, W, H,   0x00000000, (blurCol & 0x00FFFFFF) | ((alpha/2) << 24));
    }

    // ── DARK MODE — night jungle pixel art ──────────────────────────────────
    private static void renderDark(DrawContext ctx, int W, int H, float panOffset) {
        ctx.fillGradient(0, 0, W, H, D_SKY_TOP, D_SKY_BOT);

        for (int i = 0; i < 60; i++) {
            int sx = rng(i * 137 + 7) % W;
            int sy = rng(i * 251 + 13) % (H / 3);
            int bright = 0x44 + (rng(i * 17) % 0x88);
            ctx.fill(sx, sy, sx+1, sy+1, (bright << 24) | 0xFFFFFF);
        }

        int moonX = (int)(W * 0.15f);
        int moonY = (int)(H * 0.1f);
        ctx.fill(moonX-8, moonY-8, moonX+8, moonY+8, 0xCCDDDDCC);
        ctx.fill(moonX-5, moonY-5, moonX+5, moonY+5, 0xFFEEEEDD);
        ctx.fill(moonX, moonY-6, moonX+7, moonY+6, D_SKY_TOP);

        float ff = panOffset * 0.3f;
        for (int i = 0; i < 8; i++) {
            int fx = (int)((rng(i*73) % W + ff * (0.5f + i * 0.1f)) % W);
            int fy = H/3 + rng(i*41) % (H/3);
            ctx.fill(fx-1, fy-1, fx+2, fy+2, 0x55AAFF44 + (i%3)*0x110000);
            ctx.fill(fx,   fy,   fx+1, fy+1, 0xFFCCFF44);
        }

        int groundRow = H / BS - 3;
        int groundY   = groundRow * BS;
        int cols      = W / BS + 4;
        int panCols   = (int)(panOffset / BS);
        int panRem    = (int)panOffset % BS;

        for (int col = -1; col < cols + 1; col++) {
            int hIdx  = ((col+panCols) % HEIGHTS.length + HEIGHTS.length) % HEIGHTS.length;
            int terrH = HEIGHTS[hIdx];
            int px    = col*BS - panRem;
            int topY  = groundY - (terrH-7)*BS;

            if (terrH <= 5) {
                ctx.fillGradient(px, topY, px+BS, H, D_WATER, 0xCC051525);
                continue;
            }
            ctx.fill(px, topY, px+BS, topY+BS, D_GRASS);
            ctx.fill(px, topY+(int)(BS*0.75f), px+BS, topY+BS, D_GRASS_S);
            for (int dy=1; dy<=2; dy++) { int by=topY+dy*BS; if(by>=H) break; ctx.fill(px,by,px+BS,by+BS,D_DIRT); }
            for (int dy=3; dy<=terrH+3; dy++) { int by=topY+dy*BS; if(by>=H) break; ctx.fill(px,by,px+BS,by+BS,D_STONE); }

            int tr = rng(col+panCols+1000);
            if (tr%100 < 25) drawDarkTree(ctx, px, topY, rng(tr));
            if (tr%100 < 8) {
                int fy = topY - 2;
                ctx.fill(px+3, fy, px+9, fy+4, D_FIRE_A);
                ctx.fill(px+5, fy-2, px+8, fy, D_FIRE_B);
            }
        }

        int portalX = (int)(W * 0.4f - panOffset * 0.02f) % W;
        int portalY = groundY - 3*BS - (HEIGHTS[20] - 7)*BS;
        drawPortal(ctx, portalX, portalY, panOffset);

        ctx.fill(0, H-BS, W, H, D_BEDROCK);
        ctx.fillGradient(0, 0,     W,     H/2,   0x66000000, 0x00000000);
        ctx.fillGradient(0, H/2,   W,     H,     0x00000000, 0x88000000);
        ctx.fillGradient(0, 0,     W/4,   H,     0x66000000, 0x00000000);
        ctx.fillGradient(W*3/4, 0, W,     H,     0x00000000, 0x66000000);
        ctx.fill(0, 0, W, H, 0x33000000);
    }

    private static void drawDarkTree(DrawContext ctx, int px, int topY, int seed) {
        int trunkH = 4 + seed%3;
        for (int ti=0; ti<trunkH; ti++) {
            int ty = topY-(ti+1)*BS;
            ctx.fill(px+BS/4, ty, px+BS*3/4, ty+BS, D_LOG);
        }
        int lby = topY-(trunkH+1)*BS;
        for (int dy=-3; dy<=1; dy++)
            for (int dx=-2; dx<=2; dx++) {
                if (Math.abs(dx)+Math.abs(dy) > 3) continue;
                int lc = (dx+dy)%2==0 ? D_LEAF_A : D_LEAF_B;
                if (Math.abs(dx)+Math.abs(dy)==3) lc = (lc & 0x00FFFFFF)|0xBB000000;
                ctx.fill(px+dx*BS, lby+dy*BS, px+dx*BS+BS, lby+dy*BS+BS, lc);
            }
    }

    private static void drawPortal(DrawContext ctx, int x, int y, float t) {
        int pw = BS*2, ph = BS*3;
        ctx.fill(x-2, y-2, x+pw+2, y+ph+2, 0xFF1A0033);
        int shimmer = (int)(Math.abs(Math.sin(t * 0.04f)) * 0x44);
        ctx.fill(x, y, x+pw, y+ph, (0x88 + shimmer) << 24 | 0x6600CC);
        ctx.fillGradient(x, y, x+pw, y+ph/2, 0xAA9933FF, 0x886600CC);
        ctx.fillGradient(x, y+ph/2, x+pw, y+ph, 0x886600CC, 0xAA9933FF);
        ctx.fill(x-3, y, x-1, y+ph, 0x336600CC);
        ctx.fill(x+pw+1, y, x+pw+3, y+ph, 0x336600CC);
    }

    // ── LIGHT MODE — bright day pixel art ───────────────────────────────────
    private static void renderLight(DrawContext ctx, int W, int H, float panOffset) {
        ctx.fillGradient(0, 0, W, H, L_SKY_TOP, L_SKY_BOT);

        int sunX = (int)(W * 0.78f - panOffset * 0.05f);
        int sunY = (int)(H * 0.12f);
        ctx.fill(sunX-12, sunY-12, sunX+12, sunY+12, L_SUN_GLOW);
        ctx.fill(sunX-8,  sunY-8,  sunX+8,  sunY+8,  0x55FFFFCC);
        ctx.fill(sunX-5,  sunY-5,  sunX+5,  sunY+5,  L_SUN);

        float cp = panOffset * 0.12f;
        int[][] clouds = {
            {(int)(W*0.08f),(int)(H*0.07f),90,8},
            {(int)(W*0.32f),(int)(H*0.06f),126,8},
            {(int)(W*0.58f),(int)(H*0.09f),72,8},
            {(int)(W*0.80f),(int)(H*0.065f),108,8}
        };
        for (int[] c : clouds) {
            int cw=c[2], ch=c[3];
            int cx2=(int)(c[0]-cp);
            cx2=((cx2%(W+cw))+W+cw)%(W+cw)-cw;
            int cy2=c[1];
            ctx.fill(cx2+4,    cy2,      cx2+cw-4, cy2+1,    0x88FFFFFF);
            ctx.fill(cx2+2,    cy2+1,    cx2+cw-2, cy2+ch-1, L_CLOUD);
            ctx.fill(cx2+4,    cy2+ch-1, cx2+cw-4, cy2+ch,   L_CLOUD_S);
            ctx.fill(cx2,      cy2+2,    cx2+2,    cy2+ch-2, 0xAAFFFFFF);
            ctx.fill(cx2+cw-2, cy2+2,    cx2+cw,   cy2+ch-2, 0xAAFFFFFF);
        }

        int groundRow = H / BS - 3;
        int groundY   = groundRow * BS;
        int cols      = W / BS + 4;
        int panCols   = (int)(panOffset / BS);
        int panRem    = (int)panOffset % BS;

        for (int col = -1; col < cols+1; col++) {
            int hIdx  = ((col+panCols) % HEIGHTS.length + HEIGHTS.length) % HEIGHTS.length;
            int terrH = HEIGHTS[hIdx];
            int px    = col*BS - panRem;
            int topY  = groundY - (terrH-7)*BS;

            if (terrH <= 5) { ctx.fillGradient(px, topY, px+BS, H, L_WATER, 0xD13A6FBA); continue; }
            ctx.fill(px, topY,              px+BS, topY+1,  0xCC5D9E3F);
            ctx.fill(px, topY+1,            px+BS, topY+BS, L_GRASS);
            ctx.fill(px, topY+(int)(BS*0.75f), px+BS, topY+BS, L_GRASS_S);
            for (int dy=1; dy<=3; dy++) {
                int by=topY+dy*BS; if(by>=H) break;
                ctx.fill(px,by,px+BS,by+BS, dy==1?L_DIRT_A:dy==2?L_DIRT_B:L_DIRT_C);
                if(dy>1){ctx.fill(px+4,by+4,px+7,by+7,0x1E000000);ctx.fill(px+13,by+9,px+15,by+11,0x1E000000);}
            }
            for (int dy=4; dy<=terrH+4; dy++) {
                int by=topY+dy*BS; if(by>=H) break;
                ctx.fill(px,by,px+BS,by+BS,L_STONE);
                ctx.fill(px,by+BS-1,px+BS,by+BS,0x0F000000);
            }
            int tr=rng(col+panCols+1000);
            if(tr%100<18) drawLightTree(ctx,px,topY,rng(tr));
        }

        ctx.fill(0, H-BS, W, H, L_BEDROCK);
        ctx.fillGradient(0, 0,     W, H/3,   0x44000000, 0x00000000);
        ctx.fillGradient(0, H*2/3, W, H,     0x00000000, 0x66000000);
        ctx.fillGradient(0, 0,     W/6, H,   0x44000000, 0x00000000);
        ctx.fillGradient(W*5/6, 0, W,   H,   0x00000000, 0x44000000);
        ctx.fill(0, 0, W, H, 0x22000000);
    }

    private static void drawLightTree(DrawContext ctx, int px, int topY, int seed) {
        int trunkH = 3+seed%2;
        for (int ti=0; ti<trunkH; ti++) {
            int ty=topY-(ti+1)*BS;
            ctx.fill(px+BS/4,ty,px+BS*3/4,ty+BS,L_LOG);
            ctx.fill(px+(int)(BS*0.4f),ty,px+(int)(BS*0.6f),ty+BS,L_LOG_RING);
        }
        int lby=topY-(trunkH+1)*BS;
        for (int dy=-2; dy<=1; dy++)
            for (int dx=-2; dx<=2; dx++) {
                if(Math.abs(dx)+Math.abs(dy)>3) continue;
                int lc=(dx+dy)%2==0?L_LEAF_A:L_LEAF_B;
                if(Math.abs(dx)+Math.abs(dy)==3) lc=(lc&0x00FFFFFF)|0xBB000000;
                ctx.fill(px+dx*BS,lby+dy*BS,px+dx*BS+BS,lby+dy*BS+BS,lc);
            }
    }
}
