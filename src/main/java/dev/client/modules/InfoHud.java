package dev.client.modules;

import dev.client.Category;
import dev.client.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;

/** Small corner panel: FPS, ping, coordinates, facing direction. */
public class InfoHud extends Module {
    public InfoHud() { super("InfoHUD", Category.MISC); }

    @Override
    public void onHud(GuiGraphics g, Minecraft mc) {
        if (mc.player == null) return;
        int x = 6, y = 6;
        String[] lines = {
                "FPS: " + mc.getFps(),
                "Ping: " + ping(mc),
                String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()),
                "Facing: " + facing(mc.player.getYRot())
        };
        for (String line : lines) {
            g.drawString(mc.font, line, x, y, 0xFFFFFFFF);
            y += 10;
        }
    }

    private int ping(Minecraft mc) {
        if (mc.getConnection() == null) return 0;
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getGameProfile().getId());
        return info != null ? info.getLatency() : 0;
    }

    private String facing(float yaw) {
        String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int i = Math.floorMod(Math.round(yaw / 45f), 8);
        return dirs[i];
    }
}
