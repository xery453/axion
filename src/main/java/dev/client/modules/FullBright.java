package dev.client.modules;

import dev.client.Category;

import dev.client.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/** Client-side night vision. Re-applied each tick so it never runs out. */
public class FullBright extends Module {
    public FullBright() { super("FullBright", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null) return;
        mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false, false));
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
    }
}
