package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Rot;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Standalone, fully configurable aimbot: pulls the crosshair toward a target inside the FOV cone.
 * Unlike KillAura it never attacks by itself - use it with TriggerBot or left-click manually.
 */
public class AimBot extends Module {
    private final Setting range = setting("Range", 5.0, 2.0, 10.0, 0.1);
    private final Setting fov = setting("FOV", 90, 5, 360, 5);
    private final Setting smoothness = setting("Smoothness (1=snap, 20=slow)", 4, 1, 20, 1);
    private final Setting priority = setting("Priority (0=closest,1=lowest HP,2=crosshair)", 0, 0, 2, 1);
    private final Setting activation = setting("Activation (0=always,1=hold attack,2=hold use)", 1, 0, 2, 1);
    private final Setting playersOnly = setting("Players only (0/1)", 1, 0, 1, 1);
    private final Setting walls = setting("Through walls (0/1)", 0, 0, 1, 1);

    public AimBot() { super("AimBot", Category.COMBAT); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.screen != null) return;

        boolean active = switch (activation.i()) {
            case 1 -> mc.options.keyAttack.isDown();
            case 2 -> mc.options.keyUse.isDown();
            default -> true;
        };
        if (!active) return;

        LivingEntity target = findTarget(mc, p);
        if (target == null) return;

        float[] want = Rot.to(p.getEyePosition(), Rot.aimPoint(target));
        float dt = mc.getDeltaTracker().getRealtimeDeltaTicks();
        double f = smoothness.i() <= 1 ? 1.0 : 1.0 - Math.pow(1.0 - 1.0 / smoothness.get(), dt);
        p.setYRot(p.getYRot() + Mth.wrapDegrees(want[0] - p.getYRot()) * (float) f);
        p.setXRot(Mth.clamp(p.getXRot() + (want[1] - p.getXRot()) * (float) f, -90f, 90f));
    }

    private LivingEntity findTarget(Minecraft mc, LocalPlayer p) {
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        double halfFov = fov.get() / 2.0;

        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || le == p || !le.isAlive()) continue;
            if (playersOnly.on() && !(le instanceof Player)) continue;
            if (le instanceof Player pl && pl.isSpectator()) continue;
            if (p.distanceTo(le) > range.get()) continue;
            if (!walls.on() && !p.hasLineOfSight(le)) continue;

            float[] r = Rot.to(p.getEyePosition(), Rot.aimPoint(le));
            double angle = Math.abs(Mth.wrapDegrees(r[0] - p.getYRot()));
            double vAngle = Math.abs(r[1] - p.getXRot());
            if (Math.max(angle, vAngle) > halfFov) continue;

            double score = switch (priority.i()) {
                case 1 -> le.getHealth();
                case 2 -> angle + vAngle;
                default -> p.distanceTo(le);
            };
            if (score < bestScore) { bestScore = score; best = le; }
        }
        return best;
    }
}
