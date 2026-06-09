package com.coreclient.titlescreen.hud.module;

import com.coreclient.titlescreen.hud.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class TntCountdownModule extends HudModule {
    public TntCountdownModule() { super("tnt_countdown", "TNT Countdown", false); }

    @Override
    public void render(DrawContext ctx, int W, int H) {
        if (mc.world == null || mc.player == null || mc.gameRenderer == null) return;
        List<TntEntity> tnts = mc.world.getEntitiesByClass(TntEntity.class,
            mc.player.getBoundingBox().expand(32), e -> true);

        var tr = mc.textRenderer;
        for (TntEntity tnt : tnts) {
            int fuse = tnt.getFuse();
            float secs = fuse / 20f;
            int col = fuse > 40 ? 0xFF55FF55 : fuse > 20 ? 0xFFFFFF55 : 0xFFFF4444;
            String label = String.format("%.1fs", secs);

            // Project to screen
            Vec3d pos = tnt.getPos().add(0, 0.5, 0);
            Vec3d cam = mc.gameRenderer.getCamera().getPos();
            double[] sc = project(pos, cam, W, H);
            if (sc == null) continue;
            int sx = (int) sc[0], sy = (int) sc[1];
            ctx.drawCenteredTextWithShadow(tr, label, sx, sy, col);
        }
    }

    private double[] project(Vec3d world, Vec3d cam, int W, int H) {
        // Simple rough projection based on yaw/pitch
        if (mc.player == null) return null;
        double dx = world.x - cam.x, dy = world.y - cam.y, dz = world.z - cam.z;
        double dist = Math.sqrt(dx*dx + dy*dy + dz*dz);
        if (dist < 0.1 || dist > 64) return null;

        float yaw  = (float) Math.toRadians(mc.player.getYaw());
        float pitch = (float) Math.toRadians(mc.player.getPitch());

        double nx = dx * Math.cos(-yaw) - dz * Math.sin(-yaw);
        double nz = dz * Math.cos(-yaw) + dx * Math.sin(-yaw);
        double ny = dy;
        // nz must be positive (in front)
        if (nz <= 0.1) return null;

        double fov = Math.toRadians(mc.options.getFov().getValue());
        double sx = (nx / nz) * (W / (2 * Math.tan(fov/2))) + W / 2.0;
        double sy = (-ny / nz) * (H / (2 * Math.tan(fov/2))) + H / 2.0;
        return new double[]{sx, sy};
    }
}
