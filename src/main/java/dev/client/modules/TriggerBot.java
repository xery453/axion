package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

import java.util.Random;

/** Attacks automatically while the crosshair is on a valid entity. Fully configurable. */
public class TriggerBot extends Module {
    private final Setting minDelay = setting("Min delay (ticks)", 0, 0, 20, 1);
    private final Setting maxDelay = setting("Max delay (ticks)", 1, 0, 20, 1);
    private final Setting requireFullCharge = setting("Require full charge (0/1)", 1, 0, 1, 1);
    private final Setting playersOnly = setting("Players only (0/1)", 0, 0, 1, 1);
    private final Setting activation = setting("Activation (0=always,1=hold attack,2=hold use)", 0, 0, 2, 1);

    private final Random rng = new Random();
    private int cooldown;

    public TriggerBot() { super("TriggerBot", Category.COMBAT); }

    @Override
    public void onEnable() { cooldown = 0; }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.gameMode == null || mc.screen != null) return;

        boolean active = switch (activation.i()) {
            case 1 -> mc.options.keyAttack.isDown();
            case 2 -> mc.options.keyUse.isDown();
            default -> true;
        };
        if (!active) return;

        if (cooldown > 0) { cooldown--; return; }
        if (!(mc.hitResult instanceof EntityHitResult hit)) return;

        Entity e = hit.getEntity();
        if (!(e instanceof LivingEntity living) || !living.isAlive()) return;
        if (playersOnly.on() && !(living instanceof Player)) return;
        if (requireFullCharge.on() && p.getAttackStrengthScale(0.0f) < 1.0f) return;

        mc.gameMode.attack(p, e);
        p.swing(InteractionHand.MAIN_HAND);

        int lo = minDelay.i(), hi = Math.max(lo, maxDelay.i());
        cooldown = lo + rng.nextInt(hi - lo + 1);
    }
}
