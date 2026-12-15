package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Setting;
import net.minecraft.client.Minecraft;

/**
 * Lets you walk up full blocks without jumping. Sets the player's step height while enabled.
 * If setMaxUpStep/maxUpStep don't compile on your version, check Entity for the renamed equivalent.
 */
public class Step extends Module {
    private final Setting height = setting("Height", 1.0, 0.6, 1.5, 0.1);
    private float original = 0.6f;

    public Step() { super("Step", Category.MOVEMENT); }

    @Override
    public void onEnable() {
        if (Minecraft.getInstance().player != null) original = Minecraft.getInstance().player.maxUpStep();
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player != null) mc.player.setMaxUpStep(height.f());
    }

    @Override
    public void onDisable() {
        if (Minecraft.getInstance().player != null) Minecraft.getInstance().player.setMaxUpStep(original);
    }
}
