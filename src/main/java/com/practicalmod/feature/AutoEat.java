package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import com.practicalmod.util.InventoryHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerInventory;
//#if MC >= 1.20.5
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
//#else
import net.minecraft.item.FoodComponent;
//#endif
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

/**
 * Automatically eats the best food from the hotbar when the hunger bar is low.
 */
public final class AutoEat {
    private static boolean eating = false;
    private static int previousSlot = -1;
    private static int foodSlot = -1;
    private static int retryTicks = 0;

    private AutoEat() {
    }

    public static void tick(MinecraftClient client) {
        if (retryTicks > 0) {
            retryTicks--;
        }
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) {
            reset();
            return;
        }
        if (!config.autoEat) {
            if (eating) {
                restore(client);
            }
            reset();
            return;
        }
        if (eating) {
            if (player.isUsingItem()) {
                return;
            }
            // Finished or interrupted: go back to the previously selected slot.
            restore(client);
            reset();
            return;
        }
        if (client.currentScreen != null || BlockBreaker.isActive() || player.isUsingItem()) {
            return;
        }
        if (retryTicks > 0) {
            return;
        }
        if (player.isCreative() || player.isSpectator() || !player.isAlive()) {
            return;
        }
        HungerManager hunger = player.getHungerManager();
        if (hunger.getFoodLevel() > config.autoEatThreshold || !player.canConsume(false)) {
            return;
        }
        int slot = findBestFood(player);
        if (slot < 0) {
            return;
        }
        previousSlot = player.getInventory().selectedSlot;
        foodSlot = slot;
        InventoryHelper.selectSlot(client, slot);
        ActionResult result = client.interactionManager.interactItem(player, Hand.MAIN_HAND);
        if (result.isAccepted() && player.isUsingItem()) {
            eating = true;
        } else {
            InventoryHelper.selectSlot(client, previousSlot);
            reset();
            // Do not spam interaction packets when the food is on cooldown.
            retryTicks = 20;
        }
    }

    private static int findBestFood(ClientPlayerEntity player) {
        PlayerInventory inventory = player.getInventory();
        int best = -1;
        int bestScore = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = inventory.getStack(i);
//#if MC >= 1.20.5
            FoodComponent food = stack.get(DataComponentTypes.FOOD);
            if (stack.isEmpty() || food == null) {
                continue;
            }
            int score = food.nutrition() * 100 + Math.round(food.saturation() * 100.0f);
//#else
            if (stack.isEmpty() || !stack.isFood()) {
                continue;
            }
            FoodComponent food = stack.getItem().getFoodComponent();
            if (food == null) {
                continue;
            }
            int score = food.getHunger() * 100 + Math.round(food.getSaturationModifier() * 100.0f);
//#endif
            if (score > bestScore) {
                bestScore = score;
                best = i;
            }
        }
        return best;
    }

    private static void restore(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player != null && previousSlot >= 0 && foodSlot >= 0
                && player.getInventory().selectedSlot == foodSlot) {
            InventoryHelper.selectSlot(client, previousSlot);
        }
    }

    public static void reset() {
        eating = false;
        previousSlot = -1;
        foodSlot = -1;
    }

    public static void onWorldChange(MinecraftClient client) {
        if (eating) {
            restore(client);
        }
        reset();
        retryTicks = 0;
    }
}
