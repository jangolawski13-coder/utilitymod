package com.example.utility;

import com.example.utility.mixin.MinecraftClientAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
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

    private KeyBinding keyNoPush, keyNoPlaceDelay, keyTracers, keyNametags;

    @Override
    public void onInitializeClient() {
        keyNoPush       = reg("key.utilitymod.nopush",       GLFW.GLFW_KEY_KP_1);
        keyNoPlaceDelay = reg("key.utilitymod.noplacedelay", GLFW.GLFW_KEY_KP_2);
        keyTracers      = reg("key.utilitymod.tracers",      GLFW.GLFW_KEY_KP_3);
        keyNametags     = reg("key.utilitymod.nametags",     GLFW.GLFW_KEY_KP_4);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            toggle(mc, keyNoPush,       "NoPush",       () -> Modules.noPush,       v -> Modules.noPush = v);
            toggle(mc, keyNoPlaceDelay, "NoPlaceDelay", () -> Modules.noPlaceDelay, v -> Modules.noPlaceDelay = v);
            toggle(mc, keyTracers,      "Tracers",      () -> Modules.tracers,      v -> Modules.tracers = v);
            toggle(mc, keyNametags,     "Nametags",     () -> Modules.nametags,     v -> Modules.nametags = v);

            if (Modules.noPlaceDelay && mc.player != null) {
                ((MinecraftClientAccessor) mc).setItemUseCooldown(0);
            }
        });

        WorldRenderEvents.LAST.register(TracerRenderer::render);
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
            if (mc.player != null) {
                mc.player.sendMessage(Text.literal(name + ": " + (now ? "§aON" : "§cOFF")), true);
            }
        }
    }
}
