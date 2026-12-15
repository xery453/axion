package dev.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ClickType;

/** Inventory actions. Version-specific calls are isolated here. */
public final class Inv {
    private Inv() {}

    /** Inventory index (0-8 hotbar, 9-35 main) -> slot id in the player's inventory menu. */
    public static int menuSlot(int invIndex) { return invIndex < 9 ? invIndex + 36 : invIndex; }

    /** Swaps the given inventory slot with the offhand (same as pressing F over the slot). */
    public static void swapWithOffhand(Minecraft mc, int invIndex) {
        mc.gameMode.handleInventoryMouseClick(
                mc.player.inventoryMenu.containerId, menuSlot(invIndex), 40, ClickType.SWAP, mc.player);
    }

    public static void selectHotbar(Minecraft mc, int slot) {
        mc.player.getInventory().setSelectedSlot(slot);
    }

    public static int selectedHotbar(Minecraft mc) {
        return mc.player.getInventory().getSelectedSlot();
    }
}
