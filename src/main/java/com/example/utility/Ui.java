package com.example.utility;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Wspólny styl menu: ciemny granat, zaokrąglone karty, jasne przyciski. */
public final class Ui {
    public static final int BG_TOP = 0xF00B1226, BG_BOT = 0xF0060913;
    public static final int CARD = 0xFF0E1526, BORDER = 0xFF1D2A47, HEADER = 0xFF101A33;
    public static final int TEXT = 0xFFF2F5FF, MUTED = 0xFF8C9AB8;
    public static final int LIGHT = 0xFFDCE6FF, DARK_TEXT = 0xFF0B1020;
    public static final int GREEN = 0xFF3DDC84, ACCENT = 0xFF2B4A9E, OFF = 0xFF2A3550;
    public static final int PILL = 0xFF16213A, PILL_BORDER = 0xFF2A3A5E, PILL_TEXT = 0xFF9DB8FF;

    private Ui() {}

    static TextRenderer tr() {
        return MinecraftClient.getInstance().textRenderer;
    }

    /** Wypełniony prostokąt z zaokrąglonymi rogami. */
    public static void rect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (r <= 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void card(DrawContext c, int x, int y, int w, int h, int r, int fill, int border) {
        rect(c, x, y, w, h, r, border);
        rect(c, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
    }

    public static int hover(int col) {
        int a = col >>> 24, r = (col >> 16) & 255, g = (col >> 8) & 255, b = col & 255;
        r += (255 - r) / 5;
        g += (255 - g) / 5;
        b += (255 - b) / 5;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void text(DrawContext c, String s, int x, int y, int color) {
        c.drawText(tr(), s, x, y, color, false);
    }

    public static void textCentered(DrawContext c, String s, int cx, int y, int color) {
        c.drawText(tr(), s, cx - tr().getWidth(s) / 2, y, color, false);
    }

    private static boolean over(ClickableWidget w, int mx, int my) {
        return mx >= w.getX() && mx < w.getX() + w.getWidth() && my >= w.getY() && my < w.getY() + w.getHeight();
    }

    // ------------------------------------------------------------------ przycisk
    public static class Button extends ClickableWidget {
        private final Supplier<String> label;
        private final IntSupplier bg;
        private final int fg;
        private final boolean outline;
        private final Runnable action;

        public Button(int x, int y, int w, int h, Supplier<String> label, IntSupplier bg,
                      int fg, boolean outline, Runnable action) {
            super(x, y, w, h, Text.empty());
            this.label = label;
            this.bg = bg;
            this.fg = fg;
            this.outline = outline;
            this.action = action;
        }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            int col = over(this, mx, my) ? hover(bg.getAsInt()) : bg.getAsInt();
            if (outline) card(c, getX(), getY(), getWidth(), getHeight(), 5, col, PILL_BORDER);
            else rect(c, getX(), getY(), getWidth(), getHeight(), 5, col);
            String s = label.get();
            c.drawText(tr(), s, getX() + (getWidth() - tr().getWidth(s)) / 2,
                    getY() + (getHeight() - 8) / 2, fg, false);
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            action.run();
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}
    }

    // ------------------------------------------------------------------ link "Szczegóły ›"
    public static class Link extends ClickableWidget {
        private final String label;
        private final Runnable action;

        public Link(int x, int y, String label, Runnable action) {
            super(x, y, tr().getWidth(label) + 2, 12, Text.empty());
            this.label = label;
            this.action = action;
        }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            c.drawText(tr(), label, getX(), getY() + 2, over(this, mx, my) ? TEXT : MUTED, false);
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            action.run();
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}
    }

    // ------------------------------------------------------------------ przełącznik ON/OFF
    public static class Toggle extends ClickableWidget {
        private final String label;
        private final BooleanSupplier get;
        private final Consumer<Boolean> set;

        public Toggle(int x, int y, int w, int h, String label, BooleanSupplier get, Consumer<Boolean> set) {
            super(x, y, w, h, Text.empty());
            this.label = label;
            this.get = get;
            this.set = set;
        }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            boolean on = get.getAsBoolean();
            card(c, getX(), getY(), getWidth(), getHeight(), 5,
                    over(this, mx, my) ? 0xFF14203A : CARD, BORDER);
            c.drawText(tr(), label, getX() + 8, getY() + (getHeight() - 8) / 2, TEXT, false);
            int pw = 26, ph = 12;
            int px = getX() + getWidth() - pw - 6;
            int py = getY() + (getHeight() - ph) / 2;
            rect(c, px, py, pw, ph, 5, on ? GREEN : OFF);
            textCentered(c, on ? "ON" : "OFF", px + pw / 2, py + 2, on ? DARK_TEXT : 0xFFB8C4E0);
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            set.accept(!get.getAsBoolean());
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}
    }

    // ------------------------------------------------------------------ suwak
    public static class Slider extends ClickableWidget {
        private final String label;
        private final double min, max;
        private final boolean integer;
        private final DoubleConsumer onChange;
        private final int fill;
        private double value;

        public Slider(int x, int y, int w, int h, String label, double min, double max,
                      double current, boolean integer, int fill, DoubleConsumer onChange) {
            super(x, y, w, h, Text.empty());
            this.label = label;
            this.min = min;
            this.max = max;
            this.integer = integer;
            this.fill = fill;
            this.onChange = onChange;
            this.value = Math.max(0, Math.min(1, (current - min) / (max - min)));
        }

        public Slider(int x, int y, int w, int h, String label, double min, double max,
                      double current, boolean integer, DoubleConsumer onChange) {
            this(x, y, w, h, label, min, max, current, integer, ACCENT, onChange);
        }

        private double real() {
            double v = min + value * (max - min);
            return integer ? Math.round(v) : v;
        }

        @Override
        protected void renderWidget(DrawContext c, int mx, int my, float delta) {
            card(c, getX(), getY(), getWidth(), getHeight(), 5, CARD, BORDER);
            int fw = (int) ((getWidth() - 2) * value);
            if (fw > 0) {
                rect(c, getX() + 1, getY() + 1, fw, getHeight() - 2, Math.min(4, fw / 2), fill);
            }
            double v = real();
            String val = integer ? String.valueOf((int) v) : String.format(Locale.ROOT, "%.1f", v);
            textCentered(c, label + ": " + val, getX() + getWidth() / 2,
                    getY() + (getHeight() - 8) / 2, TEXT);
        }

        private void setFromMouse(double mx) {
            value = Math.max(0, Math.min(1, (mx - (getX() + 1)) / (double) (getWidth() - 2)));
            onChange.accept(real());
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            setFromMouse(mouseX);
        }

        @Override
        protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
            setFromMouse(mouseX);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}
    }
}
