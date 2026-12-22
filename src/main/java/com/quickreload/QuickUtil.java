package com.quickreload;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public final class QuickUtil {
    private QuickUtil() {}

    /** Si el slot tiene un totem (inventario/hotbar del jugador) y la offhand no tiene uno, lo manda a la offhand. */
    public static boolean tryTotemToOffhand(MinecraftClient mc, Slot slot, int slotId) {
        if (mc.player == null || mc.interactionManager == null || slot == null) return false;
        if (!(slot.inventory instanceof PlayerInventory)) return false;
        if (slot.getIndex() >= 36) return false; // solo inventario principal + hotbar
        if (!slot.hasStack() || !slot.getStack().isOf(Items.TOTEM_OF_UNDYING)) return false;
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return false;

        // SWAP con boton 40 = intercambiar con la offhand
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slotId, 40, SlotActionType.SWAP, mc.player);
        return true;
    }

    /** Equivale a hacer shift+click sobre el slot (con la regla del totem incluida). */
    public static void shiftClick(MinecraftClient mc, Slot slot, int slotId) {
        if (tryTotemToOffhand(mc, slot, slotId)) return;
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, slotId, 0, SlotActionType.QUICK_MOVE, mc.player);
    }
}
