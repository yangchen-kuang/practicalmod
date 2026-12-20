package com.practicalmod.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.practicalmod.config.ModConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Remembers where the player last died so the HUD can show it.
 */
public final class DeathTracker {
    private static final Logger LOGGER = LoggerFactory.getLogger("practicalmod");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("practicalmod_death.json");

    private static DeathPoint point;
    private static ClientPlayerEntity lastPlayer;
    private static float lastHealth = -1.0f;
    private static boolean recorded = false;

    private DeathTracker() {
    }

    public static class DeathPoint {
        public String dimension;
        public double x;
        public double y;
        public double z;
        public long time;
    }

    public static void load() {
        if (!Files.exists(PATH)) {
            return;
        }
        try {
            point = GSON.fromJson(Files.readString(PATH, StandardCharsets.UTF_8), DeathPoint.class);
        } catch (Exception e) {
            LOGGER.warn("[PracticalMod] Could not read {}", PATH, e);
            point = null;
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            if (point == null) {
                Files.deleteIfExists(PATH);
            } else {
                Files.writeString(PATH, GSON.toJson(point), StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            LOGGER.warn("[PracticalMod] Could not save {}", PATH, e);
        }
    }

    public static DeathPoint get() {
        return point;
    }

    public static void clear() {
        point = null;
        save();
    }

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            lastPlayer = null;
            lastHealth = -1.0f;
            recorded = false;
            return;
        }
        if (player != lastPlayer) {
            lastPlayer = player;
            lastHealth = player.getHealth();
            recorded = false;
            return;
        }
        float health = player.getHealth();
        if (health <= 0.0f && lastHealth > 0.0f && !recorded) {
            recorded = true;
            DeathPoint dp = new DeathPoint();
            dp.dimension = client.world.getRegistryKey().getValue().toString();
            dp.x = player.getX();
            dp.y = player.getY();
            dp.z = player.getZ();
            dp.time = System.currentTimeMillis();
            point = dp;
            save();
        }
        if (health > 0.0f) {
            recorded = false;
        }
        lastHealth = health;
    }

    public static void resetSession() {
        lastPlayer = null;
        lastHealth = -1.0f;
        recorded = false;
    }
}
