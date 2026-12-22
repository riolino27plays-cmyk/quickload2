package com.quickreload;

import com.quickreload.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Mantener shift + click derecho y mover el raton por los slots = shift+click en cada slot (estilo Mouse Tweaks).
 * Maximo 14 clics por segundo. Los slots por los que pasas se ponen en cola para no saltarse ninguno.
 */
public final class DragMove {
    // 72 ms entre clics -> ~13.9 CPS, nunca mas de 14
    private static final long INTERVAL_NS = 72_000_000L;

    private static boolean active = false;
    private static long lastClick = 0;
    private static Slot lastHovered = null;
    private static final Queue<Slot> pending = new ArrayDeque<>();

    private DragMove() {}

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof HandledScreen<?> hs) {
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> onRender(hs));
                ScreenEvents.remove(screen).register(s -> reset());
            }
        });
    }

    private static void reset() {
        active = false;
        lastHovered = null;
        pending.clear();
    }

    private static void onRender(HandledScreen<?> screen) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null) { reset(); return; }

        long win = mc.getWindow().getHandle();
        boolean shift = GLFW.glfwGetKey(win, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(win, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        boolean rmb = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        if (!(shift && rmb)) { reset(); return; }

        long now = System.nanoTime();
        Slot hovered = ((HandledScreenAccessor) screen).quickreload$getFocusedSlot();

        if (!active) {
            // El primer slot ya lo ha movido el juego con el click normal: lo marcamos como hecho
            active = true;
            pending.clear();
            lastClick = now;
            lastHovered = hovered;
            return;
        }

        // Cada vez que ENTRAS en un slot se pone en cola (aunque ya hayas pasado antes por el:
        // los items cambian de sitio y ese slot puede tener cosas nuevas)
        if (hovered != lastHovered) {
            lastHovered = hovered;
            if (hovered != null && !pending.contains(hovered) && pending.size() < 30) {
                pending.add(hovered);
            }
        }

        if (!pending.isEmpty() && now - lastClick >= INTERVAL_NS) {
            Slot s = pending.poll();
            ScreenHandler handler = mc.player.currentScreenHandler;
            int slotId = handler.slots.indexOf(s);
            if (slotId >= 0
                    && handler.getCursorStack().isEmpty()
                    && s.hasStack()
                    && s.canTakeItems(mc.player)) {
                QuickUtil.shiftClick(mc, s, slotId);
                lastClick = now;
            }
        }
    }
}
