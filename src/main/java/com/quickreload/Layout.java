package com.quickreload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Disposicion guardada de la hotbar: el NOMBRE del item de cada uno de los 9 slots ("" = vacio). */
public final class Layout {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String[] names = new String[9];

    static {
        Arrays.fill(names, "");
    }

    private Layout() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("quickreload.json");
    }

    /** Nombre visible del item (si lo has renombrado en el yunque, sale tu nombre). */
    public static String nameOf(ItemStack stack) {
        return stack.isEmpty() ? "" : stack.getName().getString();
    }

    public static void saveFrom(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            names[i] = nameOf(player.getInventory().getStack(i));
        }
        write();
    }

    /**
     * Devuelve el slot de la hotbar (0-8) donde deberia ir un item con ese nombre, o -1 si no hay que moverlo.
     * hotbarIndex = slot de la hotbar donde esta ahora el item (o -1 si esta en el inventario).
     * Nunca se elige un slot que ya tenga un item con ese nombre.
     */
    public static int findTarget(PlayerEntity player, String name, int hotbarIndex) {
        if (name.isEmpty()) return -1;
        if (hotbarIndex >= 0 && name.equals(names[hotbarIndex])) return -1; // ya esta bien colocado
        for (int i = 0; i < 9; i++) {
            if (name.equals(names[i]) && !name.equals(nameOf(player.getInventory().getStack(i)))) {
                return i;
            }
        }
        return -1;
    }

    public static void load() {
        Path p = file();
        if (!Files.exists(p)) return;
        try (Reader r = Files.newBufferedReader(p)) {
            String[] read = GSON.fromJson(r, String[].class);
            if (read != null) {
                for (int i = 0; i < 9 && i < read.length; i++) {
                    names[i] = read[i] == null ? "" : read[i];
                }
            }
        } catch (Exception e) {
            System.err.println("[QuickReload] No se pudo leer la configuracion: " + e);
        }
    }

    private static void write() {
        try (Writer w = Files.newBufferedWriter(file())) {
            GSON.toJson(names, w);
        } catch (IOException e) {
            System.err.println("[QuickReload] No se pudo guardar la configuracion: " + e);
        }
    }
}
