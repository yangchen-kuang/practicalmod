package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;

/** Ore radar + compact minimap, drawn on the HUD. */
public final class MapFeatures {
    private static final Map<String, Integer> ORE_COUNTS = new HashMap<>();
    private static int cachedY = Integer.MIN_VALUE;
    private static int cachedX = Integer.MIN_VALUE;
    private static int cachedZ = Integer.MIN_VALUE;
    private static int scanTimer = 0;

    private MapFeatures() {
    }

    public static void render(DrawContext context, MinecraftClient client) {
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;
        World world = client.world;
        if (player == null || world == null) {
            return;
        }
        if (config.oreRadar) {
            scanOres(client, player, world, config.oreRadarRange);
            drawOreRadar(context, client);
        }
        if (config.minimap) {
            drawMinimap(context, client, player, world, config.minimapSize);
        }
    }

    private static void scanOres(MinecraftClient client, ClientPlayerEntity player, World world, int range) {
        BlockPos center = player.getBlockPos();
        if (scanTimer-- > 0 && cachedX == center.getX() && cachedY == center.getY() && cachedZ == center.getZ()) {
            return;
        }
        scanTimer = 20;
        cachedX = center.getX();
        cachedY = center.getY();
        cachedZ = center.getZ();
        ORE_COUNTS.clear();
        for (int dx = -range; dx <= range; dx++) {
            for (int dz = -range; dz <= range; dz++) {
                for (int dy = -4; dy <= 4; dy++) {
                    BlockPos pos = center.add(dx, dy, dz);
                    BlockState state = world.getBlockState(pos);
                    if (state.isAir()) {
                        continue;
                    }
                    String name = Registries.BLOCK.getId(state.getBlock()).getPath();
                    if (name.endsWith("_ore") || name.equals("ancient_debris")) {
                        ORE_COUNTS.merge(name, 1, Integer::sum);
                    }
                }
            }
        }
    }

    private static void drawOreRadar(DrawContext context, MinecraftClient client) {
        int y = client.getWindow().getScaledHeight() - 130;
        int x = 6;
        context.fill(x - 2, y - 12, x + 152, y + 12, 0x66000000);
        context.drawTextWithShadow(client.textRenderer, "§6[矿物雷达]", x, y - 10, 0xFFFFFF);
        int row = 0;
        for (Map.Entry<String, Integer> entry : ORE_COUNTS.entrySet()) {
            context.drawTextWithShadow(client.textRenderer,
                    "§e" + entry.getKey().replace('_', ' ') + " §7x" + entry.getValue(),
                    x, y + 1 + row * 9, 0xFFFFFF);
            row++;
            if (row >= 8) {
                break;
            }
        }
        if (ORE_COUNTS.isEmpty()) {
            context.drawTextWithShadow(client.textRenderer, "§7附近无矿石", x, y + 1, 0xFFFFFF);
        }
    }

    private static void drawMinimap(DrawContext context, MinecraftClient client, ClientPlayerEntity player,
                                    World world, int size) {
        int px = client.getWindow().getScaledWidth() - size - 8;
        int py = 8;
        int half = size / 2;
        context.fill(px - 2, py - 2, px + size + 2, py + size + 2, 0x99000000);
        BlockPos center = player.getBlockPos();
        for (int sy = 0; sy < size; sy += 2) {
            for (int sx = 0; sx < size; sx += 2) {
                int wx = center.getX() + (sx - half) / 2;
                int wz = center.getZ() + (sy - half) / 2;
                int topY = world.getTopY(Heightmap.Type.WORLD_SURFACE, wx, wz);
                BlockState state = world.getBlockState(new BlockPos(wx, topY, wz));
                int color = blockColor(state);
                context.fill(px + sx, py + sy, px + sx + 2, py + sy + 2, color);
            }
        }
        // Player marker (center, always north-up).
        context.fill(px + half - 1, py + half - 1, px + half + 2, py + half + 2, 0xFFFF0000);
    }

    private static int blockColor(BlockState state) {
        String name = Registries.BLOCK.getId(state.getBlock()).getPath();
        if (name.contains("water")) {
            return 0xFF3355CC;
        }
        if (name.contains("sand") || name.contains("desert")) {
            return 0xFFDCD39B;
        }
        if (name.contains("grass") || name.contains("grass_block")) {
            return 0xFF5A9E43;
        }
        if (name.contains("dirt") || name.contains("podzol")) {
            return 0xFF8B5A2B;
        }
        if (name.contains("stone") || name.contains("gravel")) {
            return 0xFF8A8A8A;
        }
        if (name.contains("snow") || name.contains("ice")) {
            return 0xFFE8F4FF;
        }
        if (name.contains("leaves") || name.contains("log")) {
            return 0xFF2F6B2F;
        }
        return 0xFF707070;
    }

    public static void reset() {
        ORE_COUNTS.clear();
        scanTimer = 0;
        cachedY = Integer.MIN_VALUE;
        cachedX = Integer.MIN_VALUE;
        cachedZ = Integer.MIN_VALUE;
    }
}
