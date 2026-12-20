package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.List;

/** Waypoints recorded with the J key, shown in the HUD with distance and direction. */
public final class Waypoints {
    public static final class Point {
        public String name;
        public int x;
        public int y;
        public int z;
        public String dimension;

        Point(String name, int x, int y, int z, String dimension) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.dimension = dimension;
        }
    }

    private static final List<Point> POINTS = new ArrayList<>();

    private Waypoints() {
    }

    public static void add(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) {
            return;
        }
        BlockPos pos = player.getBlockPos();
        Point p = new Point("P" + (POINTS.size() + 1), pos.getX(), pos.getY(), pos.getZ(),
                client.world.getRegistryKey().getValue().toString());
        POINTS.add(p);
        client.inGameHud.setOverlayMessage(Text.translatable("practicalmod.message.waypointAdded", p.name), false);
    }

    public static void clear() {
        POINTS.clear();
    }

    public static List<Point> get() {
        return POINTS;
    }

    public static void render(DrawContext context, MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || POINTS.isEmpty()) {
            return;
        }
        int y = 4;
        int x = 6;
        // Offset below the info HUD when it is enabled.
        ModConfig config = ModConfig.get();
        if (config.hudEnabled) {
            int lines = 1;
            if (config.hudShowCoords) lines++;
            if (config.hudShowFacing) lines++;
            if (config.hudShowLight) lines++;
            if (config.hudShowTime) lines++;
            if (config.hudShowRealTime) lines++;
            if (config.hudShowFps) lines++;
            if (config.hudShowDeathPoint && DeathTracker.get() != null) lines++;
            y = 4 + lines * 10 + 6;
        }
        String currentDim = client.world.getRegistryKey().getValue().toString();
        for (Point p : POINTS) {
            String label;
            if (!currentDim.equals(p.dimension)) {
                label = "§b" + p.name + " §7(其他维度)";
            } else {
                int distance = (int) Math.sqrt(player.squaredDistanceTo(p.x, p.y, p.z));
                Direction d = Direction.fromRotation(
                        Math.toDegrees(Math.atan2(p.x - player.getX(), -(p.z - player.getZ()))));
                label = "§b" + p.name + " §7" + d.getName() + " §f" + distance + "m";
            }
            context.drawTextWithShadow(client.textRenderer, label, x, y, 0xFFFFFF);
            y += 10;
        }
    }
}
