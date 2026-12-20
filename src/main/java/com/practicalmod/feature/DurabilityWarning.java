package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

/**
 * Shows an action bar warning and plays a sound when the held tool is nearly broken.
 */
public final class DurabilityWarning {
    private static Item lastItem = null;
    private static boolean warned = false;

    private DurabilityWarning() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            reset();
            return;
        }
        if (!ModConfig.get().durabilityWarning) {
            reset();
            return;
        }
        ItemStack stack = player.getMainHandStack();
        if (stack.isEmpty() || !stack.isDamageable()) {
            reset();
            return;
        }
        int max = stack.getMaxDamage();
        if (max <= 0) {
            reset();
            return;
        }
        int remaining = max - stack.getDamage();
        int percent = remaining * 100 / max;
        if (lastItem != stack.getItem() || percent > ModConfig.get().durabilityThreshold) {
            lastItem = stack.getItem();
            warned = false;
        }
        if (remaining > 0 && percent <= ModConfig.get().durabilityThreshold && !warned) {
            warned = true;
            client.inGameHud.setOverlayMessage(
                    Text.translatable("practicalmod.message.durabilityLow", stack.getName(), percent), false);
            player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1.0f, 0.7f);
        }
    }

    public static void reset() {
        lastItem = null;
        warned = false;
    }
}
