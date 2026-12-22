package com.quickreload;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Secuencia: E (una vez) + shift mantenido; a los 2 ticks click derecho, y asi 4 clicks con 2 ticks entre cada uno.
 * tick 0: E | ticks 2, 4, 6, 8: click derecho | tick 10: fin
 */
public final class ReloadMacro {
    private static final int GAP = 2;
    private static final int CLICKS = 4;
    private static final int END_TICK = GAP * CLICKS + 2;

    private static int tick = -1;

    private ReloadMacro() {}

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(ReloadMacro::onTick);
    }

    private static void onTick(MinecraftClient mc) {
        boolean pressed = false;
        while (QuickReloadClient.reloadKey.wasPressed()) pressed = true;

        if (tick < 0) {
            if (pressed && mc.player != null && mc.currentScreen == null) {
                tick = 0;
            } else {
                return;
            }
        }

        if (mc.player == null || mc.currentScreen != null) {
            finish();
            return;
        }

        GameOptions o = mc.options;
        InputUtil.Key eKey = InputUtil.Type.KEYSYM.createFromCode(GLFW.GLFW_KEY_E);

        o.sneakKey.setPressed(true);

        if (tick == 0) {
            KeyBinding.onKeyPressed(eKey);
            KeyBinding.setKeyPressed(eKey, true);
        } else if (tick == 1) {
            KeyBinding.setKeyPressed(eKey, false);
        }

        boolean clickTick = tick >= GAP && tick <= GAP * CLICKS && tick % GAP == 0;
        o.useKey.setPressed(clickTick);

        tick++;
        if (tick > END_TICK) finish();
    }

    private static void finish() {
        tick = -1;
        // Devuelve todas las teclas a su estado fisico real
        KeyBinding.updatePressedStates();
    }
}
