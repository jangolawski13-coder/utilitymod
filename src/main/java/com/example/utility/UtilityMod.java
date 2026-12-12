package com.example.utility;

import com.example.utility.mixin.MinecraftClientAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class UtilityMod implements ClientModInitializer {
    private static final String CATEGORY = "Utility Mod";

    private KeyBinding keyNoPush, keyNoPlaceDelay, keyTracers, keyNametags, keyToggleSprint, keyGui;

    @Override
    public void onInitializeClient() {
        Modules.load();

        keyNoPush       = reg("key.utilitymod.nopush",       GLFW.GLFW_KEY_KP_1);
        keyNoPlaceDelay = reg("key.utilitymod.noplacedelay", GLFW.GLFW_KEY_KP_2);
        keyTracers      = reg("key.utilitymod.tracers",      GLFW.GLFW_KEY_KP_3);
        keyNametags     = reg("key.utilitymod.nametags",     GLFW.GLFW_KEY_KP_4);
        keyToggleSprint = reg("key.utilitymod.togglesprint", GLFW.GLFW_KEY_KP_5);
        keyGui          = reg("key.utilitymod.gui",          GLFW.GLFW_KEY_RIGHT_SHIFT);

        // ToggleSprint: wciśnięcie klawisza sprintu włącza/wyłącza stały sprint
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            int presses = 0;
            while (mc.options.sprintKey.wasPressed()) presses++;
            if (!Modules.toggleSprint) {
                Modules.sprintActive = false;
                return;
            }
            if (mc.currentScreen == null) {
                for (int i = 0; i < presses; i++) {
                    Modules.sprintActive = !Modules.sprintActive;
                    mc.player.sendMessage(Text.literal("Sprint: " + (Modules.sprintActive ? "§aON" : "§cOFF")), true);
                }
                if (Modules.sprintActive) mc.options.sprintKey.setPressed(true);
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (keyGui.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new ConfigScreen());
            }
            toggle(mc, keyNoPush,       "NoPush",       () -> Modules.noPush,       v -> Modules.noPush = v);
            toggle(mc, keyNoPlaceDelay, "NoPlaceDelay", () -> Modules.noPlaceDelay, v -> Modules.noPlaceDelay = v);
            toggle(mc, keyTracers,      "Tracers",      () -> Modules.tracers,      v -> Modules.tracers = v);
            toggle(mc, keyNametags,     "Nametags",     () -> Modules.nametags,     v -> Modules.nametags = v);
            toggle(mc, keyToggleSprint, "ToggleSprint", () -> Modules.toggleSprint, v -> Modules.toggleSprint = v);

            if (Modules.noPlaceDelay && mc.player != null) {
                ((MinecraftClientAccessor) mc).setItemUseCooldown(0);
            }
        });

        // macierz projekcji z ostatniej klatki świata (potrzebna do rzutowania na ekran)
        WorldRenderEvents.LAST.register(ctx -> HudRenderer.captureProjection());
        HudRenderCallback.EVENT.register(HudRenderer::render);
        HudRenderCallback.EVENT.register(HudRenderer::renderInfo);
    }

    private static KeyBinding reg(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, key, CATEGORY));
    }

    private static void toggle(MinecraftClient mc, KeyBinding key, String name,
                               BooleanSupplier get, Consumer<Boolean> set) {
        while (key.wasPressed()) {
            boolean now = !get.getAsBoolean();
            set.accept(now);
            Modules.save();
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal(name + ": " + (now ? "§aON" : "§cOFF")), true);
            }
        }
    }
}
