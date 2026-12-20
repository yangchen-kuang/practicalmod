package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.screen.DeathScreen;

/** Handles auto respawn, auto jump/sprint and client-side time override. */
public final class MovementFeatures {
    private static int respawnCooldown = 0;

    private MovementFeatures() {
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            return;
        }
        ModConfig config = ModConfig.get();

        // Auto jump / sprint are applied by a mixin into tickMovement; here we only
        // decide whether conditions are met and expose helpers.
        if (respawnCooldown > 0) {
            respawnCooldown--;
        }

        if (config.autoRespawn && player.isDead() && client.currentScreen instanceof DeathScreen) {
            if (respawnCooldown <= 0) {
                player.requestRespawn();
                respawnCooldown = 40;
            }
        }
    }

    public static boolean shouldAutoJump(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        return player != null && ModConfig.get().autoJump && player.horizontalCollision
                && (player.forwardSpeed != 0.0F || player.sidewaysSpeed != 0.0F);
    }

    public static boolean shouldAutoSprint(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        return player != null && ModConfig.get().autoSprint
                && (player.forwardSpeed != 0.0F || player.sidewaysSpeed != 0.0F)
                && !player.isSneaking();
    }

    public static void reset() {
        respawnCooldown = 0;
    }
}
