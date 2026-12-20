package com.practicalmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * All settings of the mod. The instance is serialized to config/practicalmod.json.
 * Fields are public and non-final on purpose so Gson can (de)serialize them.
 */
public class ModConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("practicalmod");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("practicalmod.json");

    private static ModConfig instance = new ModConfig();

    // ---------------------------------------------------------------- automation
    public boolean autoReplant = true;
    public boolean rightClickHarvest = true;
    public boolean treeChopper = true;
    public boolean treeChopperSneakOnly = true;
    public boolean treeChopperRequireLeaves = true;
    public boolean veinMiner = true;
    public boolean veinMinerSneakOnly = true;
    public int maxTreeBlocks = 128;
    public int maxVeinBlocks = 64;
    public boolean autoToolSwitch = true;
    public boolean autoEat = true;
    public int autoEatThreshold = 14;
    /** Pull nearby item entities towards the player. */
    public boolean itemMagnet = true;
    public double magnetRange = 6.0;
    /** Automatic fishing: reel in when the bobber is bitten and cast again. */
    public boolean autoFish = false;
    /** Respawn instantly when dying. */
    public boolean autoRespawn = false;

    // -------------------------------------------------------------------- combat
    /** Attack nearby entities automatically. */
    public boolean killAura = false;
    public double auraRange = 3.0;
    public boolean auraPlayers = false;
    public boolean auraMobs = true;
    public int auraDelay = 2;

    // ------------------------------------------------------------------ movement
    /** Cancel fall damage. */
    public boolean noFall = false;
    /** Hold jump while moving (auto parkour). */
    public boolean autoJump = false;
    /** Sprint automatically while moving. */
    public boolean autoSprint = false;
    /** Increased movement speed multiplier. */
    public boolean speedEnabled = false;
    public float speedMultiplier = 1.3f;
    /** Extended block/entity interaction distance. */
    public boolean reachEnabled = false;
    public float reachDistance = 5.5f;

    // ------------------------------------------------------------------- x-ray
    /** Make non-target blocks invisible so ores / chests show through walls. */
    public boolean xrayEnabled = false;
    public boolean xrayOres = true;
    public boolean xrayContainers = true;
    public boolean xrayFluids = false;

    // ------------------------------------------------------------ visual / HUD
    public boolean fullbright = false;
    public int fullbrightGamma = 10;
    public boolean zoomEnabled = true;
    public int zoomPercent = 25;
    public boolean hudEnabled = true;
    public boolean hudShowCoords = true;
    public boolean hudShowFacing = true;
    public boolean hudShowTime = true;
    public boolean hudShowRealTime = true;
    public boolean hudShowFps = true;
    public boolean hudShowLight = true;
    public boolean hudShowDeathPoint = true;
    public boolean durabilityWarning = true;
    public int durabilityThreshold = 15;
    /** Draw an ore radar listing nearby valuable blocks. */
    public boolean oreRadar = false;
    public int oreRadarRange = 16;
    /** Compact minimap in the top-right corner. */
    public boolean minimap = false;
    public int minimapSize = 96;
    /** Prefix chat messages with the real-world time. */
    public boolean chatTimestamp = false;
    /** Override the client-side time of day (single player). */
    public boolean timeOverride = false;
    public long clientTime = 1000L;

    public static ModConfig get() {
        return instance;
    }

    public static Path path() {
        return PATH;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try {
                String json = Files.readString(PATH, StandardCharsets.UTF_8);
                ModConfig loaded = GSON.fromJson(json, ModConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("[PracticalMod] Could not read {}, using defaults", PATH, e);
                instance = new ModConfig();
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOGGER.warn("[PracticalMod] Could not save {}", PATH, e);
        }
    }
}
