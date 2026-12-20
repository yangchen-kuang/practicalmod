package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
//#if MC >= 1.21
import net.minecraft.client.render.RenderTickCounter;
//#endif
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Small information HUD in the top-left corner: coordinates, facing, light level,
 * in-game clock, real time, FPS and the last death point.
 */
public final class HudRenderer implements HudRenderCallback {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final int BACKGROUND = 0x66000000;
    private static final int LINE_HEIGHT = 10;

    @Override
//#if MC >= 1.21
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
//#else
    public void onHudRender(DrawContext context, float tickDelta) {
//#endif
        MinecraftClient client = MinecraftClient.getInstance();
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;
        if (!config.hudEnabled || player == null || client.world == null || client.options.hudHidden) {
            return;
        }

        List<Text> lines = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        BlockPos pos = player.getBlockPos();
        if (config.hudShowCoords) {
            lines.add(Text.translatable("practicalmod.hud.coords", pos.getX(), pos.getY(), pos.getZ()));
            colors.add(0xFFFFFF);
        }
        if (config.hudShowFacing) {
            Direction direction = player.getHorizontalFacing();
            lines.add(Text.translatable("practicalmod.hud.facing", Text.translatable("practicalmod.facing." + direction.getName())));
            colors.add(0xFFFF88);
        }
        if (config.hudShowLight) {
            lines.add(Text.translatable("practicalmod.hud.light", client.world.getLightLevel(pos)));
            colors.add(0xFFDD66);
        }
        if (config.hudShowTime) {
            long timeOfDay = client.world.getTimeOfDay();
            long day = timeOfDay / 24000L + 1L;
            long ticks = Math.floorMod(timeOfDay, 24000L);
            int hour = (int) ((ticks / 1000L + 6L) % 24L);
            int minute = (int) ((ticks % 1000L) * 60L / 1000L);
            lines.add(Text.translatable("practicalmod.hud.time", day, String.format("%02d:%02d", hour, minute)));
            colors.add(0x88DDFF);
        }
        if (config.hudShowRealTime) {
            lines.add(Text.translatable("practicalmod.hud.realtime", LocalTime.now().format(TIME_FORMAT)));
            colors.add(0x88DDFF);
        }
        if (config.hudShowFps) {
            lines.add(Text.translatable("practicalmod.hud.fps", client.getCurrentFps()));
            colors.add(0xAAAAAA);
        }
        DeathTracker.DeathPoint death = DeathTracker.get();
        if (config.hudShowDeathPoint && death != null) {
            String dimension = client.world.getRegistryKey().getValue().toString();
            if (dimension.equals(death.dimension)) {
                int distance = (int) Math.round(Math.sqrt(player.squaredDistanceTo(death.x, death.y, death.z)));
                lines.add(Text.translatable("practicalmod.hud.death",
                        (int) Math.floor(death.x), (int) Math.floor(death.y), (int) Math.floor(death.z), distance));
            } else {
                lines.add(Text.translatable("practicalmod.hud.deathOtherDim",
                        (int) Math.floor(death.x), (int) Math.floor(death.y), (int) Math.floor(death.z)));
            }
            colors.add(0xFF8888);
        }
        if (lines.isEmpty()) {
            return;
        }

        int x = 4;
        int y = 4;
        int maxWidth = 0;
        for (Text line : lines) {
            maxWidth = Math.max(maxWidth, client.textRenderer.getWidth(line));
        }
        context.fill(x - 2, y - 2, x + maxWidth + 2, y + lines.size() * LINE_HEIGHT, BACKGROUND);
        for (int i = 0; i < lines.size(); i++) {
            context.drawTextWithShadow(client.textRenderer, lines.get(i), x, y + i * LINE_HEIGHT, colors.get(i));
        }
    }
}
