package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Setting;
import net.minecraft.client.Minecraft;

/**
 * Creative-style flight. Only works if the server actually lets the client fly (creative/op,
 * or a server that doesn't check); on a survival server with movement checks you'll usually get
 * rubber-banded back or kicked.
 */
public class Fly extends Module {
    private final Setting speed = setting("Speed", 0.6, 0.1, 2.0, 0.1);

    public Fly() { super("Fly", Category.MOVEMENT); }

    @Override
    public void onEnable() {
        var p = Minecraft.getInstance().player;
        if (p != null) p.getAbilities().flying = true;
    }

    @Override
    public void onTick(Minecraft mc) {
        var p = mc.player;
        if (p == null) return;
        p.getAbilities().flying = true;
        p.getAbilities().setFlyingSpeed((float) speed.get() * 0.05f);
    }

    @Override
    public void onDisable() {
        var p = Minecraft.getInstance().player;
        if (p != null) {
            p.getAbilities().flying = false;
            p.getAbilities().setFlyingSpeed(0.05f);
        }
    }
}
