package com.quickreload;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class KeyUtil {
    private KeyUtil() {}

    /** Mira directamente si la tecla configurada esta pulsada (funciona tambien con pantallas abiertas). */
    public static boolean isDown(MinecraftClient mc, KeyBinding binding) {
        InputUtil.Key key = KeyBindingHelper.getBoundKeyOf(binding);
        int code = key.getCode();
        if (code < 0) return false;
        long win = mc.getWindow().getHandle();
        InputUtil.Type type = key.getCategory();
        if (type == InputUtil.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(win, code) == GLFW.GLFW_PRESS;
        }
        if (type == InputUtil.Type.KEYSYM) {
            return GLFW.glfwGetKey(win, code) == GLFW.GLFW_PRESS;
        }
        return false;
    }
}
