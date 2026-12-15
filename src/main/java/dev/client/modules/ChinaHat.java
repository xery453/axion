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

/** Rainbow cone above the head. You see it on yourself in third person, and on other players. */
public class ChinaHat extends Module {
    private final Setting others = setting("Others (0/1)", 1, 0, 1, 1);
    private final Setting size = setting("Size", 1.0, 0.5, 2.0, 0.1);
    private static final int RING = 36, SPOKES = 8;

    public ChinaHat() { super("ChinaHat", Category.VISUAL); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Projector.begin(mc);
        double time = (System.currentTimeMillis() % 4000L) / 4000.0;

        for (Player p : mc.level.players()) {
            boolean self = p == mc.player;
            if (self && mc.options.getCameraType().isFirstPerson()) continue;
            if (!self && !others.on()) continue;
            if (!self && mc.player.distanceToSqr(p) > 48 * 48) continue;
            hat(g, p.getPosition(pt).add(0, p.getBbHeight() + 0.02, 0), time);
        }
    }

    private void hat(GuiGraphics g, Vec3 base, double time) {
        double r = 0.55 * size.get(), h = 0.4 * size.get();
        Vec3 apex = base.add(0, h, 0);

        for (int i = 0; i < RING; i++) {
            double a = i / (double) RING * Math.PI * 2;
            Vec3 p = base.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            int c = rainbow(i / (double) RING + time);
            Projector.dot(g, p, c, 2);
            // inner ring for volume
            Projector.dot(g, apex.lerp(p, 0.5), c & 0x99FFFFFF, 1);
            if (i % (RING / SPOKES) == 0) {
                for (int j = 1; j < 8; j++) Projector.dot(g, p.lerp(apex, j / 8.0), c, 1);
            }
        }
    }

    private static int rainbow(double t) {
        return 0xFF000000 | (Color.HSBtoRGB((float) (t % 1.0), 0.65f, 1f) & 0x00FFFFFF);
    }
}
