package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import net.minecraft.client.Minecraft;

/** Look around freely: the camera turns, your player (and where you hit/walk) does not. See EntityMixin/CameraMixin. */
public class FreeLook extends Module {
    public static boolean active;
    public static float yaw, pitch;
    private boolean init;

    public FreeLook() { super("FreeLook", Category.PLAYER); }

    @Override
    public void onEnable() { init = false; }

    @Override
    public void onTick(Minecraft mc) {
        if (!init && mc.player != null) {
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
            init = true;
            active = true;
        }
    }

    @Override
    public void onDisable() { active = false; }
}
