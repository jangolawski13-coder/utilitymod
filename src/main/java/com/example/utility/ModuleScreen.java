package com.example.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

/** Ustawienia pojedynczego modułu (Tracers / NameTags / HUD). */
public class ModuleScreen extends Screen {
    private final int idx;
    private int cw, left, bodyTop, bodyH, prevX;

    public ModuleScreen(int idx) {
        super(Text.literal(ConfigScreen.MODS[idx].name()));
        this.idx = idx;
    }

    @Override
    protected void init() {
        cw = Math.min(width - 24, 480);
        left = (width - cw) / 2;
        bodyTop = 66;
        ConfigScreen.Mod m = ConfigScreen.MODS[idx];

        addDrawableChild(new Ui.Button(left + 10, 21, 56, 18, () -> "‹ Wróć",
                () -> Ui.LIGHT, Ui.DARK_TEXT, false, () -> client.setScreen(new ConfigScreen())));
        addDrawableChild(new Ui.Toggle(left + cw - 122, 19, 112, 22, "Włączony", m.on(), m.set()));

        int xL = left + 12;
        int colW = (cw - 24 - 8) / 2;
        int xR = xL + colW + 8;

        switch (idx) {
            case 3 -> { // Tracers
                bodyH = 5 * 26 + 14;
                String[] cat = {"Gracze", "Moby", "Inne"};
                int[] fills = {0xFFB03030, 0xFF2E8B57, 0xFF3355BB};
                int[] shifts = {16, 8, 0};
                int toggleW = 100, prevW = 20;
                int sw = (cw - 24 - toggleW - prevW - 16) / 3;
                for (int i = 0; i < 3; i++) {
                    final int ci = i;
                    int y = bodyTop + i * 26;
                    addDrawableChild(new Ui.Toggle(xL, y, toggleW, 20, cat[i],
                            () -> Modules.tracerTargets[ci], v -> Modules.tracerTargets[ci] = v));
                    for (int k = 0; k < 3; k++) {
                        final int shift = shifts[k];
                        double cur = (Modules.tracerColors[ci] >> shift) & 0xFF;
                        addDrawableChild(new Ui.Slider(xL + toggleW + 4 + k * (sw + 4), y, sw, 20,
                                "RGB".substring(k, k + 1), 0, 255, cur, true, fills[k], v ->
                                Modules.tracerColors[ci] = (Modules.tracerColors[ci] & ~(0xFF << shift))
                                        | (((int) v & 0xFF) << shift)));
                    }
                }
                prevX = xL + toggleW + 4 + 3 * (sw + 4);
                int y = bodyTop + 3 * 26 + 6;
                addDrawableChild(new Ui.Slider(xL, y, colW, 20, "Zasięg", 5, 512,
                        Modules.tracerMaxDist, true, v -> Modules.tracerMaxDist = v));
                addDrawableChild(new Ui.Slider(xR, y, colW, 20, "Grubość", 0.5, 6,
                        Modules.tracerWidth, false, v -> Modules.tracerWidth = v));
                y += 26;
                addDrawableChild(new Ui.Slider(xL, y, colW, 20, "Krycie %", 10, 100,
                        Modules.tracerOpacity, true, v -> Modules.tracerOpacity = v));
                addDrawableChild(new Ui.Button(xR, y, colW, 20,
                        () -> "Start linii: " + (Modules.tracerFromBottom ? "dół ekranu" : "celownik"),
                        () -> 0xFF16213A, Ui.TEXT, true,
                        () -> Modules.tracerFromBottom = !Modules.tracerFromBottom));
            }
            case 4 -> { // NameTags
                bodyH = 5 * 26 + 8;
                int y = bodyTop;
                addDrawableChild(new Ui.Slider(xL, y, colW, 20, "Rozmiar", 0.5, 3,
                        Modules.nametagScale, false, v -> Modules.nametagScale = v));
                addDrawableChild(new Ui.Slider(xR, y, colW, 20, "Zasięg", 5, 512,
                        Modules.nametagMaxDist, true, v -> Modules.nametagMaxDist = v));
                y += 26;
                addDrawableChild(new Ui.Toggle(xL, y, colW, 20, "Pancerz i itemy", () -> Modules.ntItems, v -> Modules.ntItems = v));
                addDrawableChild(new Ui.Toggle(xR, y, colW, 20, "Enchanty", () -> Modules.ntEnchants, v -> Modules.ntEnchants = v));
                y += 26;
                addDrawableChild(new Ui.Toggle(xL, y, colW, 20, "Zdrowie", () -> Modules.ntHealth, v -> Modules.ntHealth = v));
                addDrawableChild(new Ui.Toggle(xR, y, colW, 20, "Ping", () -> Modules.ntPing, v -> Modules.ntPing = v));
                y += 26;
                addDrawableChild(new Ui.Toggle(xL, y, colW, 20, "Dystans", () -> Modules.ntDistance, v -> Modules.ntDistance = v));
                addDrawableChild(new Ui.Toggle(xR, y, colW, 20, "Tło", () -> Modules.ntBackground, v -> Modules.ntBackground = v));
                y += 26;
                addDrawableChild(new Ui.Toggle(xL, y, colW, 20, "Nazwa setu", () -> Modules.ntSet, v -> Modules.ntSet = v));
                addDrawableChild(new Ui.Toggle(xR, y, colW, 20, "Skaluj z dystansem", () -> Modules.ntScaleDist, v -> Modules.ntScaleDist = v));
            }
            default -> { // HUD
                bodyH = 4 * 26 + 8;
                int y = bodyTop;
                addDrawableChild(new Ui.Toggle(xL, y, colW, 20, "Lista modułów", () -> Modules.hudList, v -> Modules.hudList = v));
                addDrawableChild(new Ui.Toggle(xR, y, colW, 20, "FPS", () -> Modules.hudFps, v -> Modules.hudFps = v));
                y += 26;
                addDrawableChild(new Ui.Toggle(xL, y, colW, 20, "Koordynaty XYZ", () -> Modules.hudCoords, v -> Modules.hudCoords = v));
                addDrawableChild(new Ui.Slider(xR, y, colW, 20, "Rozmiar", 0.5, 3,
                        Modules.hudScale, false, v -> Modules.hudScale = v));
                y += 26;
                addDrawableChild(new Ui.Slider(xL, y, colW, 20, "FPS/XYZ: X", 0, width,
                        Modules.hudX, true, v -> Modules.hudX = v));
                addDrawableChild(new Ui.Slider(xR, y, colW, 20, "FPS/XYZ: Y", 0, height,
                        Modules.hudY, true, v -> Modules.hudY = v));
                y += 26;
                addDrawableChild(new Ui.Slider(xL, y, colW, 20, "Lista: od prawej", 0, width,
                        Modules.listRight, true, v -> Modules.listRight = v));
                addDrawableChild(new Ui.Slider(xR, y, colW, 20, "Lista: Y", 0, height,
                        Modules.listY, true, v -> Modules.listY = v));
            }
        }
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fillGradient(0, 0, width, height, Ui.BG_TOP, Ui.BG_BOT);
        ConfigScreen.Mod m = ConfigScreen.MODS[idx];

        Ui.card(c, left, 10, cw, 40, 8, Ui.HEADER, Ui.BORDER);
        Ui.rect(c, left + 76, 18, 24, 24, 6, m.catColor());
        Ui.textCentered(c, m.name().substring(0, 1), left + 88, 26, 0xFF0B1020);
        c.drawText(textRenderer, Ui.bold(m.name()), left + 108, 17, Ui.TEXT, false);
        Ui.text(c, m.category() + " · ustawienia", left + 108, 30, Ui.MUTED);

        Ui.card(c, left, 58, cw, bodyTop - 58 + bodyH + 4, 8, Ui.CARD, Ui.BORDER);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        if (idx == 3) {
            int xs = prevX;
            for (int i = 0; i < 3; i++) {
                int y = bodyTop + i * 26;
                Ui.card(c, xs, y, 20, 20, 4, 0xFF000000 | Modules.tracerColors[i], Ui.PILL_BORDER);
            }
        } else if (idx == 5 && client != null) {
            HudRenderer.drawInfo(c, client); // podgląd na żywo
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
