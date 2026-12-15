package dev.client;

import java.util.Locale;

public class Setting {
    public final String name;
    public final double min, max, step;
    private double value;

    public Setting(String name, double def, double min, double max, double step) {
        this.name = name; this.min = min; this.max = max; this.step = step;
        set(def);
    }

    public double get() { return value; }
    public int i() { return (int) Math.round(value); }
    public float f() { return (float) value; }
    public boolean on() { return value >= 0.5; }

    public void set(double v) {
        v = Math.max(min, Math.min(max, v));
        value = Math.round(v / step) * step;          // snap to step, kills float noise
        value = Math.round(value * 1000.0) / 1000.0;
    }

    public void inc() { set(value + step); }
    public void dec() { set(value - step); }

    public String display() {
        return step >= 1 ? String.valueOf((int) value) : String.format(Locale.ROOT, "%.1f", value);
    }
}
