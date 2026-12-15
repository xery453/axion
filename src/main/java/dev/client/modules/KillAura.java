package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Rot;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * One KillAura with selectable modes instead of several modules:
 *   Mode 0 - HvH:    instant snap, hits every tick, can ignore cooldown and hit several targets.
 *   Mode 1 - FOV:    smooth turn inside an FOV cone, waits for the swing cooldown, one target, small jitter.
 *   Mode 2 - Switch: picks HvH or FOV behaviour at random each time it (re)acquires a target,
 *                     so consecutive fights don't all look identical.
 * Settings below are shared; a mode only reads the ones it needs.
 */
public class KillAura extends Module {
    private final Setting mode = setting("Mode (0=HvH,1=FOV,2=Switch)", 0, 0, 2, 1);

    private final Setting range = setting("Range", 4.0, 2.0, 6.0, 0.1);
    private final Setting fov = setting("FOV (mode 1/2)", 60, 10, 180, 5);
    private final Setting maxTargets = setting("Max targets (mode 0)", 1, 1, 5, 1);
    private final Setting minDelay = setting("Min delay (ticks)", 0, 0, 20, 1);
    private final Setting maxDelay = setting("Max delay (ticks)", 0, 0, 20, 1);
    private final Setting ignoreCooldown = setting("Ignore cooldown (mode 0)", 1, 0, 1, 1);
    private final Setting turnSpeed = setting("Turn speed (mode 1/2)", 6, 1, 20, 1);
    private final Setting aimJitter = setting("Aim jitter deg (mode 1/2)", 1.5, 0, 10, 0.5);
    private final Setting playersOnly = setting("Players only (0/1)", 1, 0, 1, 1);
    private final Setting walls = setting("Through walls (0/1)", 0, 0, 1, 1);

    private final Random rng = new Random();
    private LivingEntity target;
    private boolean currentHvh;        // for mode 2: which behaviour this target cycle uses
    private int cooldown;

    public KillAura() { super("KillAura", Category.COMBAT); }

    @Override
    public void onEnable() { target = null; cooldown = 0; }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.gameMode == null || mc.screen != null) return;

        int m = mode.i();
        boolean hvh = m == 0 || (m == 2 && currentHvh);

        if (target == null || !valid(p, target)) {
            target = hvh ? closest(mc, p) : inFov(mc, p);
            if (m == 2) currentHvh = rng.nextBoolean();
            if (target == null) return;
        }

        if (hvh) {
            tickHvh(mc, p);
        } else {
            tickFov(mc, p);
        }
    }

    private void tickHvh(Minecraft mc, LocalPlayer p) {
        if (cooldown > 0) { cooldown--; return; }

        List<LivingEntity> targets = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof LivingEntity le && le != p && valid(p, le)) targets.add(le);
        }
        if (targets.isEmpty()) { target = null; return; }
        targets.sort(Comparator.comparingDouble(p::distanceTo));
        List<LivingEntity> chosen = targets.subList(0, Math.min(maxTargets.i(), targets.size()));
        target = chosen.get(0);

        float[] r = Rot.to(p.getEyePosition(), Rot.aimPoint(target));
        p.setYRot(r[0]);
        p.setXRot(r[1]);

        if (!ignoreCooldown.on() && p.getAttackStrengthScale(0.5f) < 1.0f) return;
        for (LivingEntity t : chosen) mc.gameMode.attack(p, t);
        p.swing(InteractionHand.MAIN_HAND);
        cooldown = randomDelay();
    }

    private void tickFov(Minecraft mc, LocalPlayer p) {
        float[] want = Rot.to(p.getEyePosition(), Rot.aimPoint(target));
        want[0] += (rng.nextFloat() * 2 - 1) * aimJitter.f();
        want[1] += (rng.nextFloat() * 2 - 1) * aimJitter.f();

        float f = turnSpeed.f() / 20f;
        p.setYRot(p.getYRot() + Mth.wrapDegrees(want[0] - p.getYRot()) * f);
        p.setXRot(Mth.clamp(p.getXRot() + (want[1] - p.getXRot()) * f, -90f, 90f));

        boolean looking = mc.hitResult instanceof EntityHitResult hit && hit.getEntity() == target;
        boolean aligned = Math.abs(Mth.wrapDegrees(want[0] - p.getYRot())) < 4f
                && Math.abs(want[1] - p.getXRot()) < 4f;
        if (!looking && !aligned) return;

        if (cooldown > 0) { cooldown--; return; }
        if (p.getAttackStrengthScale(0.5f) < 1.0f) return;

        mc.gameMode.attack(mc.player, target);
        p.swing(InteractionHand.MAIN_HAND);
        cooldown = randomDelay();
    }

    private int randomDelay() {
        int lo = minDelay.i(), hi = Math.max(lo, maxDelay.i());
        return lo + rng.nextInt(hi - lo + 1);
    }

    private boolean valid(LocalPlayer p, LivingEntity e) {
        if (!e.isAlive() || p.distanceTo(e) > range.get()) return false;
        if (playersOnly.on() && !(e instanceof Player)) return false;
        if (e instanceof Player pl && pl.isSpectator()) return false;
        return walls.on() || p.hasLineOfSight(e);
    }

    private LivingEntity closest(Minecraft mc, LocalPlayer p) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof LivingEntity le && le != p && valid(p, le)) {
                double d = p.distanceTo(le);
                if (d < bestDist) { bestDist = d; best = le; }
            }
        }
        return best;
    }

    private LivingEntity inFov(Minecraft mc, LocalPlayer p) {
        LivingEntity best = null;
        double bestAngle = fov.get() / 2.0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || le == p || !valid(p, le)) continue;
            float[] r = Rot.to(p.getEyePosition(), Rot.aimPoint(le));
            double diff = Math.abs(Mth.wrapDegrees(r[0] - p.getYRot()));
            if (diff < bestAngle) { bestAngle = diff; best = le; }
        }
        return best;
    }
}
