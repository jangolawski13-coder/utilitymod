package com.example.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Główne menu: siatka kart modułów. */
public class ConfigScreen extends Screen {
    record Mod(String name, String category, int catColor, String desc,
               BooleanSupplier on, Consumer<Boolean> set, boolean settings) {}

    static final Mod[] MODS = {
            new Mod("NoPush", "Ruch", 0xFF3DDC84, "Nikt cię nie odpycha: gracze, moby, woda.",
                    () -> Modules.noPush, v -> Modules.noPush = v, false),
            new Mod("NoPlaceDelay", "Budowanie", 0xFFFFB020, "Stawianie bloków bez opóźnienia.",
                    () -> Modules.noPlaceDelay, v -> Modules.noPlaceDelay = v, false),
            new Mod("ToggleSprint", "Ruch", 0xFF3DDC84, "Klawisz sprintu włącza stały sprint.",
                    () -> Modules.toggleSprint, v -> Modules.toggleSprint = v, false),
            new Mod("Tracers", "Wizualne", 0xFF4DA3FF, "Linie do celów przez ściany, własne kolory.",
                    () -> Modules.tracers, v -> Modules.tracers = v, true),
            new Mod("NameTags", "Wizualne", 0xFF4DA3FF, "Nick, HP, dystans, pancerz i enchanty.",
                    () -> Modules.nametags, v -> Modules.nametags = v, true),
            new Mod("HUD", "HUD", 0xFFFF5C9E, "Lista modułów, FPS i XYZ w wybranym miejscu.",
                    () -> Modules.hud, v -> Modules.hud = v, true),
    };

    private int cw, left, cardW, cardH, gridTop;
    private boolean compact;

    public ConfigScreen() {
        super(Text.literal("Utility Mod"));
    }

    @Override
    protected void init() {
        cw = Math.min(width - 24, 480);
        left = (width - cw) / 2;
        cardW = (cw - 16) / 3;
        compact = height < 256;
        cardH = compact ? 72 : 88;
        gridTop = 58;

        addDrawableChild(new Ui.Button(left + cw - 70, 21, 60, 18, () -> "Zamknij",
                () -> Ui.LIGHT, Ui.DARK_TEXT, false, this::close));

        for (int i = 0; i < MODS.length; i++) {
            final int idx = i;
            Mod m = MODS[i];
            int x = left + (i % 3) * (cardW + 8);
            int y = gridTop + (i / 3) * (cardH + 8);

            if (m.settings()) {
                addDrawableChild(new Ui.Link(x + 8, y + cardH - 18, "Szczegóły ›",
                        () -> client.setScreen(new ModuleScreen(idx))));
            }
            addDrawableChild(new Ui.Button(x + cardW - 8 - 60, y + cardH - 21, 60, 16,
                    () -> m.on().getAsBoolean() ? "Włączony" : "Włącz",
                    () -> m.on().getAsBoolean() ? Ui.GREEN : Ui.LIGHT, Ui.DARK_TEXT, false,
                    () -> m.set().accept(!m.on().getAsBoolean())));
        }
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fillGradient(0, 0, width, height, Ui.BG_TOP, Ui.BG_BOT);

        // nagłówek
        Ui.card(c, left, 10, cw, 40, 8, Ui.HEADER, Ui.BORDER);
        Ui.rect(c, left + 10, 18, 24, 24, 6, 0xFF3B5BDB);
        Ui.textCentered(c, "U", left + 22, 26, Ui.TEXT);
        Text title = Text.literal("Utility Mod").formatted(Formatting.BOLD);
        c.drawText(textRenderer, title, left + 42, 17, Ui.TEXT, false);
        Ui.text(c, "v1.1.0", left + 42 + textRenderer.getWidth(title) + 6, 17, Ui.MUTED);
        Ui.text(c, "Wszystko w jednym: ruch, wizualne i HUD", left + 42, 30, Ui.MUTED);

        // karty modułów
        for (int i = 0; i < MODS.length; i++) {
            Mod m = MODS[i];
            int x = left + (i % 3) * (cardW + 8);
            int y = gridTop + (i / 3) * (cardH + 8);
            Ui.card(c, x, y, cardW, cardH, 6, Ui.CARD, Ui.BORDER);

            Ui.rect(c, x + 8, y + 8, 20, 20, 5, m.catColor() & 0x00FFFFFF | 0xFF000000);
            Ui.textCentered(c, m.name().substring(0, 1), x + 18, y + 14, 0xFF0B1020);

            c.drawText(textRenderer, Text.literal(m.name()).formatted(Formatting.BOLD),
                    x + 34, y + 9, Ui.TEXT, false);
            Ui.rect(c, x + 34, y + 21, 5, 5, 2, m.catColor());
            Ui.text(c, m.category() + " · v1.1", x + 43, y + 19, Ui.MUTED);

            List<OrderedText> lines = textRenderer.wrapLines(Text.literal(m.desc()), cardW - 16);
            for (int l = 0; l < Math.min(2, lines.size()); l++) {
                c.drawText(textRenderer, lines.get(l), x + 8, y + 33 + l * 9, Ui.MUTED, false);
            }

            if (!compact) {
                String tag = "w Utility: " + m.name();
                int tw = textRenderer.getWidth(tag) + 8;
                Ui.card(c, x + 8, y + 53, tw, 11, 3, Ui.PILL, Ui.PILL_BORDER);
                Ui.text(c, tag, x + 12, y + 55, Ui.PILL_TEXT);
            }
            c.fill(x + 8, y + cardH - 24, x + cardW - 8, y + cardH - 23, Ui.BORDER);
        }
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int footerY = gridTop + 2 * (cardH + 8) + 2;
        if (footerY < height - 10) {
            Ui.textCentered(c, "Numpad 1-5: szybkie przełączanie · Prawy Shift: otwórz/zamknij menu",
                    width / 2, footerY, 0xFF5C6B8C);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Modules.save();
    }
}
