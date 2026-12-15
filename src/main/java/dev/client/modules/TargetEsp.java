package dev.client.modules;

import dev.client.Category;

import dev.client.Module;
import dev.client.Projector;
import dev.client.Targets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;

/**
 * Nursultan/Celestial-style target marker:
 *  - faint ring on the ground around the target,
 *  - a bright ring sweeping up and down the body,
 *  - a white diamond rotating around the torso.
 * Drawn on the HUD layer, so it is visible through walls.
 */
public class TargetEsp extends Module {
    private static final int SEGMENTS = 48;

    public TargetEsp() { super("TargetESP", Category.VISUAL); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        LivingEntity t = Targets.get();
        if (t == null || mc.player == null) return;

        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Projector.begin(mc);
        int sw = g.guiWidth(), sh = g.guiHeight();

        Vec3 pos = t.getPosition(pt);
        double height = t.getBbHeight();
        double radius = t.getBbWidth() * 0.9;
        double time = (System.currentTimeMillis() % 3000L) / 3000.0;   // 0..1 loop

        ring(g, pos.add(0, 0.02, 0), radius, time, 0.55f, sw, sh);

        double k = 0.5 + 0.5 * Math.sin(time * Math.PI * 2);
        ring(g, pos.add(0, height * k, 0), radius, time, 1.0f, sw, sh);

        diamond(g, pos.add(0, height * 0.55, 0), 0.35, time * Math.PI * 2, sw, sh);
    }

    private void ring(GuiGraphics g, Vec3 center, double r, double time, float alpha, int sw, int sh) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i / (double) SEGMENTS * Math.PI * 2;
            Vec3 p = center.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            // purple <-> pink gradient that slowly rotates around the ring
            float hue = (float) (0.78 + 0.08 * Math.sin(a * 2 + time * Math.PI * 2));
            dot(g, p, color(hue, alpha), sw, sh);
        }
    }

    private void diamond(GuiGraphics g, Vec3 c, double s, double angle, int sw, int sh) {
        Vec3 h = new Vec3(Math.cos(angle), 0, Math.sin(angle));   // horizontal axis of the rotating plane
        Vec3 up = new Vec3(0, 1, 0);
        Vec3[] corners = {
                c.add(h.scale(s)), c.add(up.scale(s)), c.add(h.scale(-s)), c.add(up.scale(-s))
        };
        for (int i = 0; i < 4; i++) {
            Vec3 a = corners[i], b = corners[(i + 1) % 4];
            for (int j = 0; j < 10; j++) {
                dot(g, a.lerp(b, j / 10.0), 0xFFFFFFFF, sw, sh);
            }
        }
    }

    private void dot(GuiGraphics g, Vec3 world, int argb, int sw, int sh) {
        double[] p = Projector.project(world, sw, sh);
        if (p == null) return;
        int x = (int) Math.round(p[0]), y = (int) Math.round(p[1]);
        g.fill(x - 1, y - 1, x + 1, y + 1, argb);
    }

    private static int color(float hue, float alpha) {
        int rgb = Color.HSBtoRGB(hue, 0.7f, 1.0f) & 0x00FFFFFF;
        return ((int) (alpha * 255) << 24) | rgb;
    }
}
