package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import net.minecraft.client.Minecraft;

/** Nudges the view very slightly every few seconds so AFK-kick timers don't trigger. */
public class AntiAFK extends Module {
    private int timer;

    public AntiAFK() { super("AntiAFK", Category.MISC); }

    @Override
    public void onEnable() { timer = 0; }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null) return;
        if (timer-- > 0) return;
        timer = 200;   // every ~10s
        mc.player.setYRot(mc.player.getYRot() + 0.01f);
    }
}
