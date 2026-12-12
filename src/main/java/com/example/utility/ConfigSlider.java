package com.example.utility;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.DoubleConsumer;

public class ConfigSlider extends SliderWidget {
    private final String label;
    private final double min, max;
    private final boolean integer;
    private final DoubleConsumer onChange;

    public ConfigSlider(int x, int y, int w, int h, String label, double min, double max,
                        double current, boolean integer, DoubleConsumer onChange) {
        super(x, y, w, h, Text.empty(), Math.max(0, Math.min(1, (current - min) / (max - min))));
        this.label = label;
        this.min = min;
        this.max = max;
        this.integer = integer;
        this.onChange = onChange;
        updateMessage();
    }

    private double real() {
        double v = min + value * (max - min);
        return integer ? Math.round(v) : v;
    }

    @Override
    protected void updateMessage() {
        double v = real();
        String txt = integer ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
        setMessage(Text.literal(label + ": " + txt));
    }

    @Override
    protected void applyValue() {
        onChange.accept(real());
    }
}
