package dev.client.modules;

import dev.client.Category;
import dev.client.Inv;
import dev.client.Module;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Items;

/** Keeps a Totem of Undying in the offhand. */
public class AutoTotem extends Module {
    private final Setting delay = setting("Delay (ticks)", 2, 0, 10, 1);
    private int cooldown;

    public AutoTotem() { super("AutoTotem", Category.COMBAT); }

    @Override
    public void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.gameMode == null) return;
        if (p.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;
        if (cooldown > 0) { cooldown--; return; }

        for (int i = 0; i < 36; i++) {
            if (p.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                Inv.swapWithOffhand(mc, i);
                cooldown = delay.i();
                return;
            }
        }
    }
}
