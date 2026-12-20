package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

/** Automatic fishing: detects a bite, reels in and casts again. */
public final class AutoFish {
    private static final int CHECK_INTERVAL = 2;
    private static final int REEL_DELAY = 4;
    private static final int CAST_DELAY = 6;

    private static int tickCounter = 0;
    private static int reelCountdown = 0;
    private static int castCountdown = 0;
    private static double lastBobberY = Double.NaN;
    private static int stableTicks = 0;

    private AutoFish() {
    }

    public static void tick(MinecraftClient client) {
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;
        if (!config.autoFish || player == null || client.world == null || client.interactionManager == null) {
            reset();
            return;
        }
        if (client.currentScreen != null) {
            return;
        }
        // Are we holding a fishing rod?
        ItemStack main = player.getMainHandStack();
        ItemStack off = player.getOffHandStack();
        boolean holdingRod = (main.isOf(Items.FISHING_ROD) || off.isOf(Items.FISHING_ROD));
        if (!holdingRod) {
            reset();
            return;
        }

        if (reelCountdown > 0) {
            reelCountdown--;
            if (reelCountdown == 0) {
                useRod(client, player); // reel in
                castCountdown = CAST_DELAY;
            }
            return;
        }
        if (castCountdown > 0) {
            castCountdown--;
            if (castCountdown == 0) {
                useRod(client, player); // cast out
            }
            return;
        }

        if (++tickCounter < CHECK_INTERVAL) {
            return;
        }
        tickCounter = 0;

        FishingBobberEntity bobber = null;
        for (FishingBobberEntity e : client.world.getEntitiesByClass(FishingBobberEntity.class,
                player.getBoundingBox().expand(40.0), b -> {
//#if MC >= 1.21
                    return b.getPlayerOwner() == player;
//#else
                    return b.getOwner() == player;
//#endif
                })) {
            bobber = e;
            break;
        }
        if (bobber == null) {
            lastBobberY = Double.NaN;
            stableTicks = 0;
            return;
        }

        double y = bobber.getY();
        if (Double.isNaN(lastBobberY)) {
            lastBobberY = y;
            stableTicks = 0;
            return;
        }
        // A bite makes the bobber sink sharply. Detect a drop of > 0.08 blocks.
        if (y < lastBobberY - 0.08 && stableTicks >= 5) {
            reelCountdown = REEL_DELAY;
            stableTicks = 0;
            return;
        }
        if (Math.abs(y - lastBobberY) < 0.02) {
            stableTicks++;
        } else {
            stableTicks = 0;
        }
        lastBobberY = y;
    }

    private static void useRod(MinecraftClient client, ClientPlayerEntity player) {
        ItemStack main = player.getMainHandStack();
        Hand hand = main.isOf(Items.FISHING_ROD) ? Hand.MAIN_HAND : Hand.OFF_HAND;
        client.interactionManager.interactItem(player, hand);
        player.swingHand(hand);
    }

    public static void reset() {
        tickCounter = 0;
        reelCountdown = 0;
        castCountdown = 0;
        lastBobberY = Double.NaN;
        stableTicks = 0;
    }
}
