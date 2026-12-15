package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Projector;
import dev.client.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Outlines chests, trapped chests and ender chests through walls.
 * Rescans the area every "Rescan" ticks instead of every frame - scanning the full radius
 * each frame would be far too slow.
 */
public class StorageESP extends Module {
    private final Setting range = setting("Range", 16, 4, 32, 4);
    private final Setting rescan = setting("Rescan (ticks)", 20, 5, 100, 5);

    private final List<Found> found = new ArrayList<>();
    private int timer;

    public StorageESP() { super("StorageESP", Category.VISUAL); }

    private record Found(BlockPos pos, int color) {}

    @Override
    public void onTick(Minecraft mc) {
        if (timer-- > 0 || mc.player == null || mc.level == null) return;
        timer = rescan.i();

        found.clear();
        BlockPos c = mc.player.blockPosition();
        int r = range.i();
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = c.offset(x, y, z);
                    int color = color(mc.level.getBlockState(pos).getBlock());
                    if (color != 0) found.add(new Found(pos.immutable(), color));
                }
            }
        }
    }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        if (mc.player == null) return;
        Projector.begin(mc);
        for (Found f : found) Projector.dot(g, Vec3.atCenterOf(f.pos()), f.color(), 3);
    }

    private int color(Block block) {
        if (block == Blocks.ENDER_CHEST) return 0xFF9933FF;
        if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) return 0xFF55FF55;
        return 0;
    }
}
