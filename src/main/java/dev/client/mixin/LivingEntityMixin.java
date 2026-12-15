package dev.client.mixin;

import dev.client.ModuleManager;
import dev.client.modules.SwingAnimation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
    private void project$swingDuration(CallbackInfoReturnable<Integer> cir) {
        if (!((Object) this instanceof LocalPlayer)) return;
        SwingAnimation m = ModuleManager.get(SwingAnimation.class);
        if (m != null && m.isEnabled()) {
            cir.setReturnValue(Math.max(1, (int) Math.round(cir.getReturnValue() / m.speed.get())));
        }
    }
}
