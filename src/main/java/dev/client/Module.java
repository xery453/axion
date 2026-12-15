package dev.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public int key = GLFW.GLFW_KEY_UNKNOWN;
    public boolean expanded;          // GUI: settings visible
    boolean wasDown;
    private boolean enabled;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected Setting setting(String name, double def, double min, double max, double step) {
        Setting s = new Setting(name, def, min, max, step);
        settings.add(s);
        return s;
    }

    public boolean isEnabled() { return enabled; }
    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(Minecraft mc) {}
    public void onHud(GuiGraphics g, Minecraft mc) {}
}
