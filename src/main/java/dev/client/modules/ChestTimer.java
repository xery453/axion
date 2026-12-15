package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import dev.client.Projector;
import dev.client.Setting;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * FunTime / Warden helper: remembers when you opened a chest and shows a countdown above it
 * until it should respawn its loot again. "Respawn (s)" must be set to match the server's
 * actual chest respawn timer - the client has no way to know the server's real value.
 */
public class ChestTimer extends Module {
    private final Setting respawnSeconds = setting("Respawn (s)", 300, 5, 3600, 5);
    private final Setting showReady = setting("Show when ready (0/1)", 1, 0, 1, 1);
    private final Setting maxEntries = setting("Max tracked", 40, 5, 200, 5);

    // position -> time (ms) the chest was opened
    private final Map<BlockPos, Long> opened = new LinkedHashMap<>();

    public ChestTimer() { super("ChestTimer", Category.MISC); }

    @Override
    public void onEnable() {
        UseBlockCallback.EVENT.register(this::onUseBlock);
    }

    private InteractionResult onUseBlock(net.minecraft.world.entity.player.Player player,
                                          net.minecraft.world.level.Level level,
                                          net.minecraft.world.InteractionHand hand,
                                          net.minecraft.world.phys.BlockHitResult hit) {
        if (!isEnabled() || !level.isClientSide) return InteractionResult.PASS;

        BlockPos pos = hit.getBlockPos();
        if (level.getBlockState(pos).getBlock() instanceof AbstractChestBlock<?>) {
            opened.put(pos, System.currentTimeMillis());
            if (opened.size() > maxEntries.i()) {
                opened.remove(opened.keySet().iterator().next());   // drop oldest
            }
        }
        return InteractionResult.PASS;   // never blocks the real chest interaction
    }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        Projector.begin(mc);
        long now = System.currentTimeMillis();
        long totalMs = respawnSeconds.i() * 1000L;

        var it = opened.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            BlockPos pos = e.getKey();
            if (!(mc.level.getBlockEntity(pos) instanceof ChestBlockEntity)) {
                it.remove();        // chest broke / unloaded: stop tracking it
                continue;
            }
            long elapsed = now - e.getValue();
            long left = totalMs - elapsed;
            if (left <= 0 && !showReady.on()) continue;

            Vec3 above = Vec3.atCenterOf(pos).add(0, 1.0, 0);
            String text = left <= 0 ? "READY" : format(left);
            int color = left <= 0 ? 0xFF55FF55 : (left < totalMs * 0.2 ? 0xFFFFCC33 : 0xFFFF5555);
            draw(g, mc, above, text, color);
        }
    }

    private void draw(GuiGraphics g, Minecraft mc, Vec3 world, String text, int color) {
        double[] p = Projector.project(world, g.guiWidth(), g.guiHeight());
        if (p == null) return;
        int x = (int) Math.round(p[0]) - mc.font.width(text) / 2;
        int y = (int) Math.round(p[1]);
        g.fill(x - 2, y - 1, x + mc.font.width(text) + 2, y + 9, 0x99000000);
        g.drawString(mc.font, text, x, y, color);
    }

    private static String format(long ms) {
        long s = ms / 1000;
        return s >= 60 ? (s / 60) + "m " + (s % 60) + "s" : s + "s";
    }
}
