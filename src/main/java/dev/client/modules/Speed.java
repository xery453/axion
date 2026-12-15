package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Scales horizontal ground speed. Most servers run their own movement checks and will rubber-band you back. */
public class Speed extends Module {
    private final Setting multiplier = setting("Multiplier", 1.3, 1.0, 3.0, 0.1);

    public Speed() { super("Speed", Category.MOVEMENT); }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || !p.onGround() || mc.screen != null) return;
        Vec3 v = p.getDeltaMovement();
        if (Math.hypot(v.x, v.z) < 0.005) return;   // not moving: nothing to scale
        p.setDeltaMovement(v.x * multiplier.get(), v.y, v.z * multiplier.get());
    }
}
