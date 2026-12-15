package dev.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Picks the current target: entity under the crosshair, otherwise the nearest player within RANGE blocks. */
public final class Targets {
    public static final double RANGE = 32.0;
    private static LivingEntity current;

    private Targets() {}

    public static LivingEntity get() { return current; }

    public static void update(Minecraft mc) {
        current = null;
        if (mc.player == null || mc.level == null) return;

        if (mc.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living && living.isAlive()) {
            current = living;
            return;
        }

        double best = RANGE * RANGE;
        for (Player p : mc.level.players()) {
            if (p == mc.player || !p.isAlive() || p.isSpectator()) continue;
            double d = mc.player.distanceToSqr(p);
            if (d < best) { best = d; current = p; }
        }
    }
}
