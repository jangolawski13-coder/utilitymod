package com.example.utility;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ConfigScreen extends Screen {
    private int tab = 0;

    public ConfigScreen() {
        super(Text.literal("Utility Mod"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        String[] names = {"Ogólne", "Tracers", "Nametagi", "HUD"};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            ButtonWidget b = ButtonWidget.builder(Text.literal(names[i]), btn -> {
                tab = idx;
                clearAndInit();
            }).dimensions(cx - 156 + i * 79, 28, 75, 20).build();
            b.active = tab != i;
            addDrawableChild(b);
        }

        int y0 = 62;
        switch (tab) {
            case 0 -> initGeneral(cx, y0);
            case 1 -> initTracers(cx, y0);
            case 3 -> initHud(cx, y0);
            default -> initNametags(cx, y0);
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(cx - 100, height - 30, 200, 20).build());
    }

    private void initGeneral(int cx, int y0) {
        int l = cx - 155, r = cx + 5;
        toggle(l, y0, 150, "NoPush", () -> Modules.noPush, v -> Modules.noPush = v);
        toggle(r, y0, 150, "NoPlaceDelay", () -> Modules.noPlaceDelay, v -> Modules.noPlaceDelay = v);
        toggle(l, y0 + 24, 150, "Tracers", () -> Modules.tracers, v -> Modules.tracers = v);
        toggle(r, y0 + 24, 150, "Nametags", () -> Modules.nametags, v -> Modules.nametags = v);
        toggle(l, y0 + 48, 150, "ToggleSprint", () -> Modules.toggleSprint, v -> Modules.toggleSprint = v);
    }

    private void initHud(int cx, int y0) {
        int l = cx - 155, r = cx + 5;
        toggle(l, y0, 150, "HUD", () -> Modules.hud, v -> Modules.hud = v);
        toggle(r, y0, 150, "Pokaż XYZ", () -> Modules.hudCoords, v -> Modules.hudCoords = v);
        addDrawableChild(new ConfigSlider(l, y0 + 24, 150, 20, "Rozmiar", 0.5, 3,
                Modules.hudScale, false, v -> Modules.hudScale = v));
        addDrawableChild(new ConfigSlider(l, y0 + 48, 150, 20, "Pozycja X", 0, width,
                Modules.hudX, true, v -> Modules.hudX = v));
        addDrawableChild(new ConfigSlider(r, y0 + 48, 150, 20, "Pozycja Y", 0, height,
                Modules.hudY, true, v -> Modules.hudY = v));
    }

    private void initTracers(int cx, int y0) {
        String[] cat = {"Gracze", "Moby", "Inne"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            int y = y0 + i * 24;
            toggle(cx - 155, y, 96, cat[i], () -> Modules.tracerTargets[idx], v -> Modules.tracerTargets[idx] = v);
            colorSlider(cx - 57, y, 54, "R", 16, idx);
            colorSlider(cx - 1, y, 54, "G", 8, idx);
            colorSlider(cx + 55, y, 54, "B", 0, idx);
        }
        int y = y0 + 86;
        addDrawableChild(new ConfigSlider(cx - 155, y, 150, 20, "Zasięg", 5, 512,
                Modules.tracerMaxDist, true, v -> Modules.tracerMaxDist = v));
        addDrawableChild(new ConfigSlider(cx + 5, y, 150, 20, "Grubość", 0.5, 6,
                Modules.tracerWidth, false, v -> Modules.tracerWidth = v));
        y += 24;
        addDrawableChild(new ConfigSlider(cx - 155, y, 150, 20, "Krycie %", 10, 100,
                Modules.tracerOpacity, true, v -> Modules.tracerOpacity = v));
        addDrawableChild(ButtonWidget.builder(originText(), btn -> {
            Modules.tracerFromBottom = !Modules.tracerFromBottom;
            btn.setMessage(originText());
        }).dimensions(cx + 5, y, 150, 20).build());
    }

    private void initNametags(int cx, int y0) {
        int l = cx - 155, r = cx + 5;
        addDrawableChild(new ConfigSlider(l, y0, 150, 20, "Rozmiar", 0.5, 3,
                Modules.nametagScale, false, v -> Modules.nametagScale = v));
        addDrawableChild(new ConfigSlider(r, y0, 150, 20, "Zasięg", 5, 512,
                Modules.nametagMaxDist, true, v -> Modules.nametagMaxDist = v));
        toggle(l, y0 + 24, 150, "Pancerz i itemy", () -> Modules.ntItems, v -> Modules.ntItems = v);
        toggle(r, y0 + 24, 150, "Enchanty", () -> Modules.ntEnchants, v -> Modules.ntEnchants = v);
        toggle(l, y0 + 48, 150, "Zdrowie", () -> Modules.ntHealth, v -> Modules.ntHealth = v);
        toggle(r, y0 + 48, 150, "Tło", () -> Modules.ntBackground, v -> Modules.ntBackground = v);
        toggle(l, y0 + 72, 150, "Nazwa setu", () -> Modules.ntSet, v -> Modules.ntSet = v);
    }

    private static Text originText() {
        return Text.literal("Start linii: " + (Modules.tracerFromBottom ? "dół ekranu" : "celownik"));
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": ")
                .append(Text.literal(on ? "ON" : "OFF").formatted(on ? Formatting.GREEN : Formatting.RED));
    }

    private void toggle(int x, int y, int w, String name, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), btn -> {
            set.accept(!get.getAsBoolean());
            btn.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, w, 20).build());
    }

    private void colorSlider(int x, int y, int w, String ch, int shift, int idx) {
        double cur = (Modules.tracerColors[idx] >> shift) & 0xFF;
        addDrawableChild(new ConfigSlider(x, y, w, 20, ch, 0, 255, cur, true, v ->
                Modules.tracerColors[idx] =
                        (Modules.tracerColors[idx] & ~(0xFF << shift)) | (((int) v & 0xFF) << shift)));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        int cx = width / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, "Utility Mod", cx, 12, 0xFFFFFFFF);
        if (tab == 0) {
            ctx.drawCenteredTextWithShadow(textRenderer,
                    "Numpad 1-5 przełącza funkcje, Prawy Shift otwiera/zamyka menu", cx, 62 + 84, 0xFFAAAAAA);
        } else if (tab == 3) {
            if (Modules.hud && client != null) HudRenderer.drawInfo(ctx, client);
        } else if (tab == 1) {
            for (int i = 0; i < 3; i++) {
                int y = 62 + i * 24;
                ctx.fill(cx + 113, y, cx + 133, y + 20, 0xFF000000 | Modules.tracerColors[i]);
            }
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
