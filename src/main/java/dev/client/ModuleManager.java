package dev.client;

import dev.client.modules.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();
    public static int guiKey = GLFW.GLFW_KEY_RIGHT_SHIFT;
    private static boolean guiWasDown;

    private ModuleManager() {}

    public static void init() {
        // Combat
        MODULES.add(new TriggerBot());
        MODULES.add(new KillAura());
        MODULES.add(new AimBot());
        MODULES.add(new AutoSwap());
        MODULES.add(new AutoTotem());
        // Visual
        MODULES.add(new FullBright());
        MODULES.add(new TargetHud());
        MODULES.add(new TargetEsp());
        MODULES.add(new GlowEsp());
        MODULES.add(new ChinaHat());
        MODULES.add(new Tracers());
        MODULES.add(new Crosshair());
        MODULES.add(new SwingAnimation());
        MODULES.add(new StorageESP());
        MODULES.add(new Nametags());
        MODULES.add(new AntiBlind());
        // Player
        MODULES.add(new FreeLook());
        MODULES.add(new Criticals());
        // Movement
        MODULES.add(new Speed());
        MODULES.add(new Step());
        MODULES.add(new Fly());
        // Misc
        MODULES.add(new ChestTimer());
        MODULES.add(new AntiAFK());
        MODULES.add(new InfoHud());
    }

    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) return;

        Targets.update(mc);

        boolean guiDown = Keys.isDown(guiKey);
        if (guiDown && !guiWasDown && mc.screen == null) mc.setScreen(new ClickGuiScreen());
        guiWasDown = guiDown;

        for (Module m : MODULES) {
            boolean down = Keys.isDown(m.key);
            if (down && !m.wasDown && mc.screen == null) m.toggle();
            m.wasDown = down;
            if (m.isEnabled()) m.onTick(mc);
        }
    }

    public static void renderHud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        for (Module m : MODULES) {
            if (m.isEnabled()) m.onHud(g, mc);
        }
    }
}
