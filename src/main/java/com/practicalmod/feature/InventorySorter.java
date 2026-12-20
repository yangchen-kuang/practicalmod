package com.practicalmod.feature;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Client-side inventory sorting.
 *
 * The sorted arrangement is a permutation of the current stacks. Every cycle of
 * that permutation is rotated with SWAP clicks using one hotbar slot as a buffer.
 * SWAP never merges stacks, so duplicate items cannot break the permutation, and
 * the buffer slot is restored at the end of every cycle.
 */
public final class InventorySorter {
    private InventorySorter() {
    }

    /** Sort the main inventory (slots 9-35) while no screen is open. */
    public static void sortPlayerInventory(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || player.currentScreenHandler == null) {
            return;
        }
        ScreenHandler handler = player.currentScreenHandler;
        if (!(handler instanceof PlayerScreenHandler) || !handler.getCursorStack().isEmpty()) {
            return;
        }
        int[] slots = new int[27];
        for (int i = 0; i < 27; i++) {
            slots[i] = 9 + i;
        }
        sort(client, handler, slots);
    }

    /** Sort the container (or main inventory) of the currently open screen. */
    public static boolean sortOpenScreen(MinecraftClient client, HandledScreen<?> screen) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return false;
        }
        ScreenHandler handler = screen.getScreenHandler();
        if (handler == null || !handler.getCursorStack().isEmpty()) {
            return false;
        }
        if (handler instanceof PlayerScreenHandler) {
            int[] slots = new int[27];
            for (int i = 0; i < 27; i++) {
                slots[i] = 9 + i;
            }
            sort(client, handler, slots);
            return true;
        }
        boolean supported = handler instanceof GenericContainerScreenHandler
                || handler instanceof ShulkerBoxScreenHandler
                || handler instanceof Generic3x3ContainerScreenHandler;
        if (!supported) {
            return false;
        }
        List<Integer> containerSlots = new ArrayList<>();
        for (Slot slot : handler.slots) {
            if (slot.inventory != player.getInventory()) {
                containerSlots.add(slot.id);
            }
        }
        if (containerSlots.size() < 2) {
            return false;
        }
        int[] slots = new int[containerSlots.size()];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = containerSlots.get(i);
        }
        sort(client, handler, slots);
        return true;
    }

    private static void sort(MinecraftClient client, ScreenHandler handler, int[] slotIds) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.interactionManager == null) {
            return;
        }
        int n = slotIds.length;
        ItemStack[] current = new ItemStack[n];
        int nonEmpty = 0;
        for (int i = 0; i < n; i++) {
            current[i] = handler.getSlot(slotIds[i]).getStack().copy();
            if (!current[i].isEmpty()) {
                nonEmpty++;
            }
        }
        if (nonEmpty <= 1) {
            return;
        }
        // Indices of the non-empty stacks, sorted by our comparator.
        Integer[] order = new Integer[nonEmpty];
        int k = 0;
        for (int i = 0; i < n; i++) {
            if (!current[i].isEmpty()) {
                order[k++] = i;
            }
        }
        Arrays.sort(order, (a, b) -> compareStacks(current[a], current[b]));

        // Permutation P with target[k] == current[P[k]].
        int[] permutation = new int[n];
        for (int i = 0; i < nonEmpty; i++) {
            permutation[i] = order[i];
        }
        int emptyCursor = 0;
        for (int i = nonEmpty; i < n; i++) {
            while (!current[emptyCursor].isEmpty()) {
                emptyCursor++;
            }
            permutation[i] = emptyCursor++;
        }

        int buffer = player.getInventory().selectedSlot;
        boolean[] visited = new boolean[n];
        for (int start = 0; start < n; start++) {
            if (visited[start]) {
                continue;
            }
            List<Integer> cycle = new ArrayList<>();
            int cursor = start;
            while (!visited[cursor]) {
                visited[cursor] = true;
                cycle.add(cursor);
                cursor = permutation[cursor];
            }
            if (cycle.size() <= 1) {
                continue;
            }
            // cycle[0] -> cycle[1] -> ... -> cycle[0] (P[cycle[i]] == cycle[i + 1])
            int first = cycle.get(0);
            swap(client, handler, slotIds[first], buffer);
            for (int i = cycle.size() - 1; i >= 1; i--) {
                swap(client, handler, slotIds[cycle.get(i)], buffer);
            }
            swap(client, handler, slotIds[first], buffer);
        }
        player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.35f, 1.4f);
    }

    private static void swap(MinecraftClient client, ScreenHandler handler, int slotId, int hotbarButton) {
        client.interactionManager.clickSlot(handler.syncId, slotId, hotbarButton, SlotActionType.SWAP, client.player);
    }

    private static int compareStacks(ItemStack a, ItemStack b) {
        int result = Registries.ITEM.getId(a.getItem()).toString().compareTo(Registries.ITEM.getId(b.getItem()).toString());
        if (result != 0) {
            return result;
        }
        result = Integer.compare(b.getCount(), a.getCount());
        if (result != 0) {
            return result;
        }
//#if MC >= 1.20.5
        String nbtA = a.getComponents().toString();
        String nbtB = b.getComponents().toString();
//#else
        String nbtA = a.hasNbt() && a.getNbt() != null ? a.getNbt().toString() : "";
        String nbtB = b.hasNbt() && b.getNbt() != null ? b.getNbt().toString() : "";
//#endif
        return nbtA.compareTo(nbtB);
    }
}
