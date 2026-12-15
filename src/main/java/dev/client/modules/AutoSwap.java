package dev.client.modules;

import dev.client.Category;
import dev.client.Inv;
import dev.client.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

/** When the crosshair is on a living entity, switches the hotbar to the best sword/axe. */
public class AutoSwap extends Module {
    public AutoSwap() { super("AutoSwap", Category.COMBAT); }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.player == null || mc.screen != null) return;
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity)) return;

        int best = -1;
        double bestScore = score(mc.player.getInventory().getItem(Inv.selectedHotbar(mc)));
        for (int i = 0; i < 9; i++) {
            double s = score(mc.player.getInventory().getItem(i));
            if (s > bestScore) { bestScore = s; best = i; }
        }
        if (best >= 0) Inv.selectHotbar(mc, best);
    }

    /** Max durability is a good tier proxy: netherite > diamond > iron > stone. Swords slightly preferred over axes. */
    private double score(ItemStack s) {
        if (s.isEmpty()) return -1;
        if (s.is(ItemTags.SWORDS)) return s.getMaxDamage() + 0.5;
        if (s.is(ItemTags.AXES)) return s.getMaxDamage();
        return -1;
    }
}
