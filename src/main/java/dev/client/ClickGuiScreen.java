package dev.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Tabs: Combat / Movement / Visual / Player / Misc.
 * Module: LMB toggle, RMB bind key (ESC cancel, DEL clear), MMB show settings.
 * Setting: LMB +, RMB -.
 */
public class ClickGuiScreen extends Screen {
    private static final int X = 20, TAB_Y = 24, W = 170, H = 18, GAP = 3;
    private static final int TAB = 0, MODULE = 1, SETTING = 2, SAVE = 3, LOAD = 4;
    private static Category selected = Category.COMBAT;
    private Module binding;

    private static final class Row {
        final int kind, x, y, w, h;
        final String label;
        Category cat; Module m; Setting s;
        Row(int kind, String label, int x, int y, int w, int h) {
            this.kind = kind; this.label = label; this.x = x; this.y = y; this.w = w; this.h = h;
        }
        boolean hit(double mx, double my) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }
    }

    public ClickGuiScreen() { super(Component.literal(ClientMod.NAME)); }

    @Override
    public boolean isPauseScreen() { return false; }

    private List<Row> layout() {
        List<Row> rows = new ArrayList<>();
        int tx = X;
        for (Category c : Category.values()) {
            Row r = new Row(TAB, c.title, tx, TAB_Y, 64, 16);
            r.cat = c;
            rows.add(r);
            tx += 66;
        }
        rows.add(new Row(SAVE, "Save", tx + 8, TAB_Y, 38, 16));
        rows.add(new Row(LOAD, "Load", tx + 50, TAB_Y, 38, 16));

        int y = TAB_Y + 16 + 8;
        for (Module m : ModuleManager.MODULES) {
            if (m.category != selected) continue;
            Row mr = new Row(MODULE, m.name, X, y, W, H);
            mr.m = m;
            rows.add(mr);
            y += H + GAP;
            if (m.expanded) {
                for (Setting s : m.settings) {
                    Row sr = new Row(SETTING, s.name, X + 8, y, W - 8, 14);
                    sr.m = m; sr.s = s;
                    rows.add(sr);
                    y += 14 + 2;
                }
            }
        }
        return rows;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.drawString(font, ClientMod.NAME + "   LMB toggle | RMB bind | MMB settings", X, 8, 0xFFFFFFFF);

        for (Row r : layout()) {
            switch (r.kind) {
                case TAB -> {
                    g.fill(r.x, r.y, r.x + r.w, r.y + r.h, r.cat == selected ? 0xCC7B3FE4 : 0xCC333333);
                    g.drawString(font, r.label, r.x + (r.w - font.width(r.label)) / 2, r.y + 4, 0xFFFFFFFF);
                }
                case SAVE, LOAD -> {
                    g.fill(r.x, r.y, r.x + r.w, r.y + r.h, 0xCC444444);
                    g.drawString(font, r.label, r.x + (r.w - font.width(r.label)) / 2, r.y + 4, 0xFFFFFFFF);
                }
                case MODULE -> {
                    int bg = r.m.isEnabled() ? 0xCC2E9E4F : 0xCC333333;
                    if (r.hit(mouseX, mouseY)) bg |= 0x00202020;
                    g.fill(r.x, r.y, r.x + r.w, r.y + r.h, bg);
                    g.drawString(font, r.label, r.x + 5, r.y + 5, 0xFFFFFFFF);
                    String k = (binding == r.m) ? "..." : "[" + Keys.name(r.m.key) + "]";
                    g.drawString(font, k, r.x + r.w - 5 - font.width(k), r.y + 5, 0xFFCCCCCC);
                }
                case SETTING -> {
                    g.fill(r.x, r.y, r.x + r.w, r.y + r.h, r.hit(mouseX, mouseY) ? 0xAA3A3A3A : 0xAA222222);
                    g.drawString(font, r.label + ": " + r.s.display(), r.x + 5, r.y + 3, 0xFFDDDDDD);
                }
                default -> {}
            }
        }
        super.render(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int b = event.button();
        for (Row r : layout()) {
            if (!r.hit(event.x(), event.y())) continue;
            switch (r.kind) {
                case TAB -> selected = r.cat;
                case SAVE -> Config.save();
                case LOAD -> Config.load();
                case MODULE -> {
                    if (b == 0) r.m.toggle();
                    else if (b == 1) binding = r.m;
                    else if (b == 2) r.m.expanded = !r.m.expanded;
                }
                case SETTING -> {
                    if (b == 0) r.s.inc();
                    else if (b == 1) r.s.dec();
                }
                default -> {}
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (binding != null) {
            int k = event.key();
            if (k == GLFW.GLFW_KEY_ESCAPE) { /* cancel */ }
            else if (k == GLFW.GLFW_KEY_DELETE || k == GLFW.GLFW_KEY_BACKSPACE) binding.key = GLFW.GLFW_KEY_UNKNOWN;
            else binding.key = k;
            binding = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        Config.save();
        super.removed();
    }
}
