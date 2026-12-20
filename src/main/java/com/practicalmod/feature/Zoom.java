package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import com.practicalmod.keybind.ModKeybinds;
import net.minecraft.client.MinecraftClient;

/**
 * Hold-to-zoom. The actual FOV change happens in GameRendererMixin.
 */
public final class Zoom {
    private static boolean zooming = false;

    private Zoom() {
    }

    public static void tick(MinecraftClient client) {
        zooming = ModConfig.get().zoomEnabled
                && client.currentScreen == null
                && client.player != null
                && ModKeybinds.zoomKey != null
                && ModKeybinds.zoomKey.isPressed();
    }

    public static boolean isZooming() {
        return zooming;
    }

    public static double getFactor() {
        int percent = ModConfig.get().zoomPercent;
        if (percent < 5) {
            percent = 5;
        }
        if (percent > 100) {
            percent = 100;
        }
        return percent / 100.0;
    }

    public static void reset() {
        zooming = false;
    }
}
