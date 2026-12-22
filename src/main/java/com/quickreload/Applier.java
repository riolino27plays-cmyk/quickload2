package com.quickreload;

import com.quickreload.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Con el inventario abierto: mantener la tecla "apply" y pasar el raton por un item (o pulsarla encima de uno)
 * lo manda a su slot guardado de la hotbar, igual que pulsar la tecla 1-9 sobre el.
 * Si en ese slot habia otro item, queda en el hueco donde estaba el tuyo y, 0,2 s despues, se manda a SU slot guardado, etc.
 */
public final class Applier {
    private static final long DELAY_NS = 200_000_000L; // 0,2 segundos
    private static final int MAX_DEPTH = 9;

    private record Task(Slot slot, String expected, int depth, long due) {}

    private static final Deque<Task> tasks = new ArrayDeque<>();
    private static boolean wasDown = false;
    private static Slot lastHovered = null;

    private Applier() {}

    public static void init() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof InventoryScreen inv) {
                ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> onRender(inv));
                ScreenEvents.remove(screen).register(s -> reset());
            }
        });
    }

    private static void reset() {
        tasks.clear();
        wasDown = false;
        lastHovered = null;
    }

    private static void onRender(InventoryScreen screen) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null) { reset(); return; }

        long now = System.nanoTime();
        boolean down = KeyUtil.isDown(mc, QuickReloadClient.applyKey);
        Slot hovered = ((HandledScreenAccessor) screen).quickreload$getFocusedSlot();

        if (down && hovered != null && (!wasDown || hovered != lastHovered)) {
            apply(mc, hovered, 0, now);
        }
        wasDown = down;
        lastHovered = hovered;

        while (!tasks.isEmpty() && tasks.peek().due() <= now) {
            Task t = tasks.poll();
            if (!(mc.currentScreen instanceof InventoryScreen)) { tasks.clear(); return; }
            if (t.slot().hasStack() && Layout.nameOf(t.slot().getStack()).equals(t.expected())) {
                apply(mc, t.slot(), t.depth(), now);
            }
        }
    }

    private static void apply(MinecraftClient mc, Slot slot, int depth, long now) {
        ScreenHandler handler = mc.player.currentScreenHandler;
        int slotId = handler.slots.indexOf(slot);
        if (slotId < 0) return;
        if (!(slot.inventory instanceof PlayerInventory) || slot.getIndex() >= 36) return; // solo inventario + hotbar
        if (!handler.getCursorStack().isEmpty()) return;

        ItemStack stack = slot.getStack();
        if (stack.isEmpty()) return;

        int hotbarIndex = slot.getIndex() < 9 ? slot.getIndex() : -1;
        int target = Layout.findTarget(mc.player, Layout.nameOf(stack), hotbarIndex);
        if (target < 0) return;

        // Igual que pulsar la tecla numerica (target+1) con el raton sobre el slot
        mc.interactionManager.clickSlot(handler.syncId, slotId, target, SlotActionType.SWAP, mc.player);

        // El item que estaba en el slot de destino ha quedado en este slot: si tambien tiene sitio guardado, se mueve tras el delay
        if (depth < MAX_DEPTH) {
            ItemStack displaced = slot.getStack();
            if (!displaced.isEmpty()) {
                String dn = Layout.nameOf(displaced);
                if (Layout.findTarget(mc.player, dn, hotbarIndex) >= 0) {
                    tasks.add(new Task(slot, dn, depth + 1, now + DELAY_NS));
                }
            }
        }
    }
}
