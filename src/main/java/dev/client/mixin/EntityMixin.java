package dev.client.mixin;

import dev.client.modules.FreeLook;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /** Mouse movement: while FreeLook is active it turns the camera instead of the player. */
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void project$turn(double yRot, double xRot, CallbackInfo ci) {
        if (!FreeLook.active || (Object) this != Minecraft.getInstance().player) return;
        FreeLook.yaw += (float) yRot * 0.15f;
        FreeLook.pitch = Mth.clamp(FreeLook.pitch + (float) xRot * 0.15f, -90f, 90f);
        ci.cancel();
    }
}
