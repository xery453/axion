package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Hops very slightly whenever a swing is ready, so hits land while falling (vanilla's crit condition). */
public class Criticals extends Module {
    public Criticals() { super("Criticals", Category.PLAYER); }

    @Override
    public void onTick(Minecraft mc) {
        var p = mc.player;
        if (p == null || !p.onGround() || mc.screen != null) return;
        if (p.getAttackStrengthScale(0.5f) < 0.95f) return;   // only hop right when a hit is about to land
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(v.x, 0.1, v.z);
    }
}
