package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import com.practicalmod.mixin.SimpleOptionAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;

/**
 * Fullbright by writing a high value straight into the gamma option's backing
 * field (bypassing the 0-1 slider validator) and restoring it when disabled.
 */
public final class Fullbright {
    private static boolean applied = false;
    private static double savedGamma = 0.5;

    private Fullbright() {
    }

    public static void tick(MinecraftClient client) {
        if (client.options == null) {
            return;
        }
        ModConfig config = ModConfig.get();
        SimpleOption<Double> gamma = client.options.getGamma();
        if (config.fullbright) {
            if (!applied) {
                savedGamma = gamma.getValue();
                applied = true;
            }
            double target = Math.max(1.0, config.fullbrightGamma);
            if (gamma.getValue() != target) {
                setRaw(gamma, target);
            }
        } else if (applied) {
            setRaw(gamma, savedGamma);
            applied = false;
        }
    }

    public static void toggle(MinecraftClient client) {
        ModConfig config = ModConfig.get();
        config.fullbright = !config.fullbright;
        ModConfig.save();
        tick(client);
        client.inGameHud.setOverlayMessage(Text.translatable(
                config.fullbright ? "practicalmod.message.fullbrightOn" : "practicalmod.message.fullbrightOff"), false);
    }

    public static void reset(MinecraftClient client) {
        if (applied && client.options != null) {
            setRaw(client.options.getGamma(), savedGamma);
        }
        applied = false;
    }

    private static void setRaw(SimpleOption<Double> option, double value) {
        ((SimpleOptionAccessor) (Object) option).practicalmod$setRawValue(value);
    }
}
