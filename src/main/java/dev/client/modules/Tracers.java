package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Projector;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;

/**
 * Lines from YOUR BACK to every other player (colour by distance: red near, green far).
 * In first person your back is behind the camera, so lines start at the bottom centre of the screen.
 */
public class Tracers extends Module {
    private final Setting range = setting("Range", 64, 16, 256, 16);

    public Tracers() { super("Tracers", Category.VISUAL); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Projector.begin(mc);
        int sw = g.guiWidth(), sh = g.guiHeight();

        // origin: middle of our back
        Vec3 me = mc.player.getPosition(pt);
        double yaw = Math.toRadians(mc.player.getViewYRot(pt));
        Vec3 back = me.add(Math.sin(yaw) * 0.3, mc.player.getBbHeight() * 0.6, -Math.cos(yaw) * 0.3);
        double[] o = Projector.project(back, sw, sh);
        double ox = o != null ? o[0] : sw / 2.0;
        double oy = o != null ? o[1] : sh;

        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            double dist = mc.player.distanceTo(p);
            if (dist > range.get()) continue;
            double[] t = Projector.project(p.getPosition(pt).add(0, p.getBbHeight() * 0.5, 0), sw, sh);
            if (t == null) continue;
            float hue = (float) Math.min(1.0, dist / range.get()) * 0.33f;
            int color = 0xCC000000 | (Color.HSBtoRGB(hue, 0.9f, 1f) & 0x00FFFFFF);
            line(g, ox, oy, t[0], t[1], color);
        }
    }

    private static void line(GuiGraphics g, double x1, double y1, double x2, double y2, int color) {
        double dx = x2 - x1, dy = y2 - y1;
        int n = (int) Math.min(1500, Math.max(1, Math.hypot(dx, dy) / 1.5));
        for (int i = 0; i <= n; i++) {
            int x = (int) Math.round(x1 + dx * i / n), y = (int) Math.round(y1 + dy * i / n);
            g.fill(x, y, x + 2, y + 2, color);
        }
    }
}
