package dev.client.modules;

import dev.client.Category;

import dev.client.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;

/** Vanilla glow outline on every other player, visible through walls. Client-side only. */
public class GlowEsp extends Module {
    private final Set<Entity> glowing = new HashSet<>();

    public GlowEsp() { super("GlowESP", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;

        Set<Entity> now = new HashSet<>();
        for (Player p : mc.level.players()) {
            if (p == mc.player) continue;
            p.setGlowingTag(true);          // re-applied every tick: the server may reset the flag
            now.add(p);
        }
        for (Entity e : glowing) {          // players who left render distance / died / respawned
            if (!now.contains(e)) e.setGlowingTag(false);
        }
        glowing.clear();
        glowing.addAll(now);
    }

    @Override
    public void onDisable() {
        for (Entity e : glowing) e.setGlowingTag(false);
        glowing.clear();
    }
}
