package dev.client.modules;

import dev.client.Category;

import dev.client.Module;
import dev.client.Targets;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

/** Small panel next to the crosshair: target name, health bar and distance. */
public class TargetHud extends Module {
    public TargetHud() { super("TargetHUD", Category.VISUAL); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        LivingEntity t = Targets.get();
        if (t == null || mc.player == null) return;

        int w = 140, h = 36;
        int x = g.guiWidth() / 2 + 30;
        int y = g.guiHeight() / 2 + 30;

        float hp = Math.max(0f, t.getHealth());
        float max = Math.max(1f, t.getMaxHealth());
        float ratio = Math.min(1f, hp / max);

        g.fill(x, y, x + w, y + h, 0xAA000000);
        g.drawString(mc.font, t.getName().getString(), x + 5, y + 4, 0xFFFFFFFF);

        int barX = x + 5, barY = y + 16, barW = w - 10, barH = 6;
        g.fill(barX, barY, barX + barW, barY + barH, 0xFF333333);
        int r = (int) (255 * (1f - ratio)), gr = (int) (255 * ratio);
        int color = 0xFF000000 | (r << 16) | (gr << 8);
        g.fill(barX, barY, barX + (int) (barW * ratio), barY + barH, color);

        String info = String.format("%.1f / %.0f   %.1fm", hp, max, mc.player.distanceTo(t));
        g.drawString(mc.font, info, x + 5, y + 25, 0xFFCCCCCC);
    }
}
