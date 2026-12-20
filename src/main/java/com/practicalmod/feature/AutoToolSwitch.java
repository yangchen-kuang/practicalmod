package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import com.practicalmod.util.InventoryHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;

/**
 * Switches to the best tool in the hotbar while the player is mining.
 */
public final class AutoToolSwitch {
    private AutoToolSwitch() {
    }

    public static void tick(MinecraftClient client) {
        if (!ModConfig.get().autoToolSwitch) {
            return;
        }
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) {
            return;
        }
        if (client.currentScreen != null || player.isUsingItem() || BlockBreaker.isActive()) {
            return;
        }
        if (!client.options.attackKey.isPressed()) {
            return;
        }
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) {
            return;
        }
        BlockState state = client.world.getBlockState(hit.getBlockPos());
        if (state.isAir()) {
            return;
        }
        switchToBest(client, state);
    }

    public static void switchToBest(MinecraftClient client, BlockState state) {
        if (!ModConfig.get().autoToolSwitch) {
            return;
        }
        ClientPlayerEntity player = client.player;
        if (player == null) {
            return;
        }
        int best = findBest(player, state);
        if (best >= 0 && best != player.getInventory().selectedSlot) {
            InventoryHelper.selectSlot(client, best);
        }
    }

    /** Returns the hotbar slot (0-8) of the best tool for the given state. */
    public static int findBest(ClientPlayerEntity player, BlockState state) {
        PlayerInventory inventory = player.getInventory();
        int current = inventory.selectedSlot;
        boolean requiresTool = state.isToolRequired();
        ItemStack currentStack = inventory.getStack(current);
        float bestSpeed = currentStack.isEmpty() ? 1.0f : currentStack.getMiningSpeedMultiplier(state);
        boolean bestSuitable = !currentStack.isEmpty() && currentStack.isSuitableFor(state);
        int best = current;
        for (int i = 0; i < 9; i++) {
            if (i == current) {
                continue;
            }
            ItemStack stack = inventory.getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            boolean suitable = stack.isSuitableFor(state);
            float speed = stack.getMiningSpeedMultiplier(state);
            if (requiresTool) {
                if (suitable && !bestSuitable) {
                    best = i;
                    bestSuitable = true;
                    bestSpeed = speed;
                } else if (suitable == bestSuitable && speed > bestSpeed + 1.0E-4f) {
                    best = i;
                    bestSpeed = speed;
                }
            } else if (speed > bestSpeed + 1.0E-4f) {
                best = i;
                bestSpeed = speed;
                bestSuitable = suitable;
            }
        }
        return best;
    }
}
