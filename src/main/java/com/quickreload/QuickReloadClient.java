package com.quickreload;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.mob.SkeletonHorseEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class QuickReloadClient implements ClientModInitializer {
    public static KeyBinding reloadKey;   // "Reload": macro E + shift + 4 clics
    public static KeyBinding applyKey;    // "ReloadH": colocar items en su slot guardado de la hotbar
    public static KeyBinding saveKey;     // "Save Reload": guardar la hotbar
    private static boolean saveWasDown = false;

    @Override
    public void onInitializeClient() {
        // Las 3 teclas en Controles, en la categoria "Reload" (sin tecla por defecto)
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("quickreload", "reload"));

        reloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.quickreload.reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        applyKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.quickreload.reloadh", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
        saveKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.quickreload.savereload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));

        Layout.load();
        ReloadMacro.init();
        DragMove.init();
        Applier.init();
        ClientTickEvents.END_CLIENT_TICK.register(QuickReloadClient::onTick);

        // Sin ninguna interaccion con caballos ni caballos esqueleto.
        // FAIL cancela la interaccion con la entidad; el uso del objeto sigue (te comes la manzana tu).
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (entity instanceof HorseEntity || entity instanceof SkeletonHorseEntity) {
                return ActionResult.FAIL;
            }
            return ActionResult.PASS;
        });
    }

    private static void onTick(MinecraftClient mc) {
        boolean down = KeyUtil.isDown(mc, saveKey);
        boolean allowed = mc.player != null
                && (mc.currentScreen == null || mc.currentScreen instanceof InventoryScreen);
        if (down && !saveWasDown && allowed) {
            Layout.saveFrom(mc.player);
            mc.player.sendMessage(Text.translatable("message.quickreload.saved"), true);
        }
        saveWasDown = down;
    }
}
