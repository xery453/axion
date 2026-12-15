package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Projector;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Name + distance above every player, visible through walls. */
public class Nametags extends Module {
    private final Setting range = setting("Range", 48, 8, 128, 8);

    public Nametags() { super("Nametags", Category.VISUAL); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        Projector.begin(mc);
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            double dist = mc.player.distanceTo(p);
            if (dist > range.get()) continue;
            Vec3 above = p.getPosition(pt).add(0, p.getBbHeight() + 0.3, 0);
            double[] s = Projector.project(above, g.guiWidth(), g.guiHeight());
            if (s == null) continue;
            String text = p.getName().getString() + "  " + String.format("%.0fm", dist);
            int x = (int) s[0] - mc.font.width(text) / 2, y = (int) s[1];
            g.fill(x - 2, y - 1, x + mc.font.width(text) + 2, y + 9, 0x99000000);
            g.drawString(mc.font, text, x, y, 0xFFFFFFFF);
        }
    }
}
