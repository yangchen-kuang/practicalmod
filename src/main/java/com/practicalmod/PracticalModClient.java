package com.practicalmod;

import com.practicalmod.config.ModConfig;
import com.practicalmod.feature.AutoEat;
import com.practicalmod.feature.AutoFish;
import com.practicalmod.feature.AutoToolSwitch;
import com.practicalmod.feature.BlockBreaker;
import com.practicalmod.feature.DeathTracker;
import com.practicalmod.feature.DurabilityWarning;
import com.practicalmod.feature.Fullbright;
import com.practicalmod.feature.HudRenderer;
import com.practicalmod.feature.InventorySorter;
import com.practicalmod.feature.ItemMagnet;
import com.practicalmod.feature.KillAura;
import com.practicalmod.feature.MovementFeatures;
import com.practicalmod.feature.Waypoints;
import com.practicalmod.feature.Zoom;
import com.practicalmod.feature.MapFeatures;
import com.practicalmod.keybind.ModKeybinds;
import com.practicalmod.ui.ConfigScreen;
import com.practicalmod.util.Scheduler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;

public class PracticalModClient implements ClientModInitializer {
    private static boolean lastXrayState = false;

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        DeathTracker.load();
        ModKeybinds.register();

        ClientTickEvents.END_CLIENT_TICK.register(PracticalModClient::onEndTick);
        HudRenderCallback.EVENT.register(new HudRenderer());
        HudRenderCallback.EVENT.register((context, tickDelta) ->
                MapFeatures.render(context, MinecraftClient.getInstance()));
        HudRenderCallback.EVENT.register((context, tickDelta) ->
                Waypoints.render(context, MinecraftClient.getInstance()));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> onJoin(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> onDisconnect(client));
        ClientLifecycleEvents.CLIENT_STOPPING.register(Fullbright::reset);
    }

    private static void onJoin(MinecraftClient client) {
        Scheduler.clear();
        BlockBreaker.forceReset();
        AutoEat.reset();
        AutoFish.reset();
        KillAura.reset();
        MovementFeatures.reset();
        MapFeatures.reset();
        Zoom.reset();
        DeathTracker.resetSession();
        DurabilityWarning.reset();
    }

    private static void onDisconnect(MinecraftClient client) {
        BlockBreaker.forceReset();
        AutoEat.onWorldChange(client);
        AutoFish.reset();
        KillAura.reset();
        MovementFeatures.reset();
        MapFeatures.reset();
        Zoom.reset();
        Fullbright.reset(client);
        Scheduler.clear();
        DeathTracker.resetSession();
        DurabilityWarning.reset();
    }

    private static void onEndTick(MinecraftClient client) {
        Scheduler.tick();
        if (client.player == null || client.world == null) {
            return;
        }

        // Key bindings (only fire while no screen is open).
        while (ModKeybinds.sortKey.wasPressed()) {
            InventorySorter.sortPlayerInventory(client);
        }
        while (ModKeybinds.fullbrightKey.wasPressed()) {
            Fullbright.toggle(client);
        }
        while (ModKeybinds.configKey.wasPressed()) {
            client.setScreen(new ConfigScreen(null));
        }
        while (ModKeybinds.xrayKey.wasPressed()) {
            ModConfig c = ModConfig.get();
            c.xrayEnabled = !c.xrayEnabled;
            ModConfig.save();
            client.inGameHud.setOverlayMessage(
                    net.minecraft.text.Text.translatable(c.xrayEnabled
                            ? "practicalmod.message.xrayOn" : "practicalmod.message.xrayOff"), false);
        }
        while (ModKeybinds.auraKey.wasPressed()) {
            ModConfig c = ModConfig.get();
            c.killAura = !c.killAura;
            ModConfig.save();
            client.inGameHud.setOverlayMessage(
                    net.minecraft.text.Text.translatable(c.killAura
                            ? "practicalmod.message.auraOn" : "practicalmod.message.auraOff"), false);
        }
        while (ModKeybinds.magnetKey.wasPressed()) {
            ModConfig c = ModConfig.get();
            c.itemMagnet = !c.itemMagnet;
            ModConfig.save();
            client.inGameHud.setOverlayMessage(
                    net.minecraft.text.Text.translatable(c.itemMagnet
                            ? "practicalmod.message.magnetOn" : "practicalmod.message.magnetOff"), false);
        }
        while (ModKeybinds.autoFishKey.wasPressed()) {
            ModConfig c = ModConfig.get();
            c.autoFish = !c.autoFish;
            ModConfig.save();
            client.inGameHud.setOverlayMessage(
                    net.minecraft.text.Text.translatable(c.autoFish
                            ? "practicalmod.message.fishOn" : "practicalmod.message.fishOff"), false);
        }
        while (ModKeybinds.waypointKey.wasPressed()) {
            Waypoints.add(client);
        }

        // Rebuild terrain when X-Ray (or its target filters) change, no matter
        // whether the change came from a keybind or the config screen.
        ModConfig config = ModConfig.get();
        boolean xrayState = config.xrayEnabled && (config.xrayOres || config.xrayContainers || config.xrayFluids);
        if (xrayState != lastXrayState) {
            lastXrayState = xrayState;
            if (client.worldRenderer != null) {
                client.worldRenderer.reload();
            }
        }

        Zoom.tick(client);
        Fullbright.tick(client);
        BlockBreaker.tick(client);
        AutoEat.tick(client);
        AutoToolSwitch.tick(client);
        ItemMagnet.tick(client);
        KillAura.tick(client);
        AutoFish.tick(client);
        MovementFeatures.tick(client);
        DurabilityWarning.tick(client);
        DeathTracker.tick(client);

        // Client-side time override (single player).
        if (config.timeOverride) {
            client.world.setTimeOfDay(config.clientTime);
        }
    }
}
