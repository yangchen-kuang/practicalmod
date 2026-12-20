package com.practicalmod.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;

public final class InventoryHelper {
    private InventoryHelper() {
    }

    /** Select a hotbar slot (0-8) and tell the server about it. */
    public static void selectSlot(MinecraftClient client, int slot) {
        ClientPlayerEntity player = client.player;
        if (player == null || slot < 0 || slot > 8) {
            return;
        }
        PlayerInventory inventory = player.getInventory();
        if (inventory.selectedSlot == slot) {
            return;
        }
        inventory.selectedSlot = slot;
        if (player.networkHandler != null) {
            player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
        }
    }

    /** Find an item in the hotbar (inventory index 0-8), or -1. */
    public static int findInHotbar(ClientPlayerEntity player, Item item) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                return i;
            }
        }
        return -1;
    }

    /** Find an item anywhere in the main inventory + hotbar (inventory index 0-35), or -1. */
    public static int findInInventory(ClientPlayerEntity player, Item item) {
        PlayerInventory inventory = player.getInventory();
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inventory.getStack(i);
            if (!stack.isEmpty() && stack.isOf(item)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Maps a PlayerInventory index (0-8 hotbar, 9-35 main, 40 offhand) to the slot id
     * used by the vanilla PlayerScreenHandler.
     */
    public static int invIndexToPlayerHandlerSlot(int inventoryIndex) {
        if (inventoryIndex >= 0 && inventoryIndex <= 8) {
            return 36 + inventoryIndex;
        }
        if (inventoryIndex >= 9 && inventoryIndex <= 35) {
            return inventoryIndex;
        }
        if (inventoryIndex == 40) {
            return 45;
        }
        return -1;
    }
}
