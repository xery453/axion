package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;

/** Removes blindness and darkness every tick - the same re-apply trick FullBright uses, in reverse. */
public class AntiBlind extends Module {
    public AntiBlind() { super("AntiBlind", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null) return;
        mc.player.removeEffect(MobEffects.BLINDNESS);
        mc.player.removeEffect(MobEffects.DARKNESS);
    }
}
