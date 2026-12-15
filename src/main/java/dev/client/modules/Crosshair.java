package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.EntityHitResult;

import java.awt.Color;

/** Custom crosshair. Replaces the vanilla one while enabled; turns red over an entity. */
public class Crosshair extends Module {
    private final Setting length = setting("Length", 4, 1, 20, 1);
    private final Setting gap = setting("Gap", 3, 0, 15, 1);
    private final Setting thick = setting("Thickness", 1, 1, 4, 1);
    private final Setting hue = setting("Hue", 120, 0, 360, 10);
    private final Setting dot = setting("Dot (0/1)", 0, 0, 1, 1);

    public Crosshair() { super("Crosshair", Category.VISUAL); }

    /** @return true if drawn (so the vanilla crosshair is skipped). */
    public boolean draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!isEnabled() || mc.player == null || !mc.options.getCameraType().isFirstPerson()) return false;

        int color = mc.hitResult instanceof EntityHitResult
                ? 0xFFFF3030
                : 0xFF000000 | (Color.HSBtoRGB(hue.f() / 360f, 0.8f, 1f) & 0x00FFFFFF);

        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
        int t = thick.i(), o = t / 2, len = length.i(), gp = gap.i();

        g.fill(cx + gp, cy - o, cx + gp + len, cy - o + t, color);          // right
        g.fill(cx - gp - len, cy - o, cx - gp, cy - o + t, color);          // left
        g.fill(cx - o, cy + gp, cx - o + t, cy + gp + len, color);          // down
        g.fill(cx - o, cy - gp - len, cx - o + t, cy - gp, color);          // up
        if (dot.on()) g.fill(cx - o, cy - o, cx - o + t, cy - o + t, color);
        return true;
    }
}
