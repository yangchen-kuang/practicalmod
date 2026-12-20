package com.practicalmod.ui;

import com.practicalmod.config.ModConfig;
import com.practicalmod.feature.DeathTracker;
import com.practicalmod.feature.Waypoints;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Configuration screen shown by Mod Menu (and by the K key). */
public class ConfigScreen extends Screen {
    private static final String[] TAB_KEYS = {
            "practicalmod.tab.automation", "practicalmod.tab.combat",
            "practicalmod.tab.visual", "practicalmod.tab.about"
    };
    private static final int ABOUT_LINES = 16;

    private final Screen parent;
    private int page = 0;

    public ConfigScreen(Screen parent) {
        super(Text.translatable("practicalmod.config.title"));
        this.parent = parent;
    }

    @FunctionalInterface
    private interface Row {
        void build(int x, int y, int width);
    }

    @Override
    protected void init() {
        int tabWidth = 108;
        int tabGap = 4;
        int tabsTotal = TAB_KEYS.length * tabWidth + (TAB_KEYS.length - 1) * tabGap;
        int tabX = (width - tabsTotal) / 2;
        for (int i = 0; i < TAB_KEYS.length; i++) {
            final int target = i;
            Text label = i == page
                    ? Text.literal("▶ ").append(Text.translatable(TAB_KEYS[i])).formatted(Formatting.YELLOW)
                    : Text.translatable(TAB_KEYS[i]);
            ButtonWidget tab = ButtonWidget.builder(label, button -> {
                if (page != target) {
                    page = target;
                    clearAndInit();
                }
            }).dimensions(tabX + i * (tabWidth + tabGap), 24, tabWidth, 20).build();
            addDrawableChild(tab);
        }

        if (page == 0) {
            buildAutomation();
        } else if (page == 1) {
            buildCombat();
        } else if (page == 2) {
            buildVisual();
        }

        ButtonWidget done = ButtonWidget.builder(Text.translatable("practicalmod.button.done"), button -> close())
                .dimensions(width / 2 - 50, height - 28, 100, 20).build();
        addDrawableChild(done);
        if (page == 3) {
            ButtonWidget clearWp = ButtonWidget.builder(Text.translatable("practicalmod.button.clearWaypoints"),
                    button -> Waypoints.clear())
                    .dimensions(width / 2 - 170, height - 28, 140, 20).build();
            addDrawableChild(clearWp);
            ButtonWidget clearDeath = ButtonWidget.builder(Text.translatable("practicalmod.button.clearDeath"),
                    button -> DeathTracker.clear())
                    .dimensions(width / 2 + 30, height - 28, 140, 20).build();
            addDrawableChild(clearDeath);
        }
    }

    private void buildAutomation() {
        ModConfig c = ModConfig.get();
        List<Row> rows = new ArrayList<>();
        rows.add((x, y, w) -> toggle(x, y, w, "autoReplant", () -> c.autoReplant, v -> c.autoReplant = v));
        rows.add((x, y, w) -> toggle(x, y, w, "rightClickHarvest", () -> c.rightClickHarvest, v -> c.rightClickHarvest = v));
        rows.add((x, y, w) -> toggle(x, y, w, "treeChopper", () -> c.treeChopper, v -> c.treeChopper = v));
        rows.add((x, y, w) -> toggle(x, y, w, "treeChopperSneakOnly", () -> c.treeChopperSneakOnly, v -> c.treeChopperSneakOnly = v));
        rows.add((x, y, w) -> toggle(x, y, w, "treeChopperRequireLeaves", () -> c.treeChopperRequireLeaves, v -> c.treeChopperRequireLeaves = v));
        rows.add((x, y, w) -> toggle(x, y, w, "veinMiner", () -> c.veinMiner, v -> c.veinMiner = v));
        rows.add((x, y, w) -> toggle(x, y, w, "veinMinerSneakOnly", () -> c.veinMinerSneakOnly, v -> c.veinMinerSneakOnly = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "maxTreeBlocks", 8, 256, () -> c.maxTreeBlocks, v -> c.maxTreeBlocks = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "maxVeinBlocks", 8, 128, () -> c.maxVeinBlocks, v -> c.maxVeinBlocks = v));
        rows.add((x, y, w) -> toggle(x, y, w, "autoToolSwitch", () -> c.autoToolSwitch, v -> c.autoToolSwitch = v));
        rows.add((x, y, w) -> toggle(x, y, w, "autoEat", () -> c.autoEat, v -> c.autoEat = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "autoEatThreshold", 4, 19, () -> c.autoEatThreshold, v -> c.autoEatThreshold = v));
        rows.add((x, y, w) -> toggle(x, y, w, "itemMagnet", () -> c.itemMagnet, v -> c.itemMagnet = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "magnetRange", 2, 12, () -> (int) c.magnetRange, v -> c.magnetRange = v));
        rows.add((x, y, w) -> toggle(x, y, w, "autoFish", () -> c.autoFish, v -> c.autoFish = v));
        rows.add((x, y, w) -> toggle(x, y, w, "autoRespawn", () -> c.autoRespawn, v -> c.autoRespawn = v));
        layout(rows);
    }

    private void buildCombat() {
        ModConfig c = ModConfig.get();
        List<Row> rows = new ArrayList<>();
        rows.add((x, y, w) -> toggle(x, y, w, "killAura", () -> c.killAura, v -> c.killAura = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "auraRange", 1, 8, () -> (int) c.auraRange, v -> c.auraRange = v));
        rows.add((x, y, w) -> toggle(x, y, w, "auraPlayers", () -> c.auraPlayers, v -> c.auraPlayers = v));
        rows.add((x, y, w) -> toggle(x, y, w, "auraMobs", () -> c.auraMobs, v -> c.auraMobs = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "auraDelay", 0, 20, () -> c.auraDelay, v -> c.auraDelay = v));
        rows.add((x, y, w) -> toggle(x, y, w, "noFall", () -> c.noFall, v -> c.noFall = v));
        rows.add((x, y, w) -> toggle(x, y, w, "autoJump", () -> c.autoJump, v -> c.autoJump = v));
        rows.add((x, y, w) -> toggle(x, y, w, "autoSprint", () -> c.autoSprint, v -> c.autoSprint = v));
        rows.add((x, y, w) -> toggle(x, y, w, "speedEnabled", () -> c.speedEnabled, v -> c.speedEnabled = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "speedMultiplier", 11, 30, () -> Math.round(c.speedMultiplier * 10), v -> c.speedMultiplier = v / 10.0f));
        rows.add((x, y, w) -> toggle(x, y, w, "reachEnabled", () -> c.reachEnabled, v -> c.reachEnabled = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "reachDistance", 5, 12, () -> (int) c.reachDistance, v -> c.reachDistance = v));
        rows.add((x, y, w) -> toggle(x, y, w, "xrayEnabled", () -> c.xrayEnabled, v -> c.xrayEnabled = v));
        rows.add((x, y, w) -> toggle(x, y, w, "xrayOres", () -> c.xrayOres, v -> c.xrayOres = v));
        rows.add((x, y, w) -> toggle(x, y, w, "xrayContainers", () -> c.xrayContainers, v -> c.xrayContainers = v));
        rows.add((x, y, w) -> toggle(x, y, w, "xrayFluids", () -> c.xrayFluids, v -> c.xrayFluids = v));
        layout(rows);
    }

    private void buildVisual() {
        ModConfig c = ModConfig.get();
        List<Row> rows = new ArrayList<>();
        rows.add((x, y, w) -> toggle(x, y, w, "fullbright", () -> c.fullbright, v -> c.fullbright = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "fullbrightGamma", 2, 15, () -> c.fullbrightGamma, v -> c.fullbrightGamma = v));
        rows.add((x, y, w) -> toggle(x, y, w, "zoomEnabled", () -> c.zoomEnabled, v -> c.zoomEnabled = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "zoomPercent", 10, 60, () -> c.zoomPercent, v -> c.zoomPercent = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudEnabled", () -> c.hudEnabled, v -> c.hudEnabled = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowCoords", () -> c.hudShowCoords, v -> c.hudShowCoords = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowFacing", () -> c.hudShowFacing, v -> c.hudShowFacing = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowTime", () -> c.hudShowTime, v -> c.hudShowTime = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowRealTime", () -> c.hudShowRealTime, v -> c.hudShowRealTime = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowFps", () -> c.hudShowFps, v -> c.hudShowFps = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowLight", () -> c.hudShowLight, v -> c.hudShowLight = v));
        rows.add((x, y, w) -> toggle(x, y, w, "hudShowDeathPoint", () -> c.hudShowDeathPoint, v -> c.hudShowDeathPoint = v));
        rows.add((x, y, w) -> toggle(x, y, w, "durabilityWarning", () -> c.durabilityWarning, v -> c.durabilityWarning = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "durabilityThreshold", 5, 50, () -> c.durabilityThreshold, v -> c.durabilityThreshold = v));
        rows.add((x, y, w) -> toggle(x, y, w, "oreRadar", () -> c.oreRadar, v -> c.oreRadar = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "oreRadarRange", 6, 32, () -> c.oreRadarRange, v -> c.oreRadarRange = v));
        rows.add((x, y, w) -> toggle(x, y, w, "minimap", () -> c.minimap, v -> c.minimap = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "minimapSize", 48, 160, () -> c.minimapSize, v -> c.minimapSize = v));
        rows.add((x, y, w) -> toggle(x, y, w, "chatTimestamp", () -> c.chatTimestamp, v -> c.chatTimestamp = v));
        rows.add((x, y, w) -> toggle(x, y, w, "timeOverride", () -> c.timeOverride, v -> c.timeOverride = v));
        rows.add((x, y, w) -> intSlider(x, y, w, "clientTime", 0, 23000, () -> (int) c.clientTime, v -> c.clientTime = v));
        layout(rows);
    }

    private void layout(List<Row> rows) {
        int columnWidth = 168;
        int gap = 12;
        int rowHeight = 21;
        int startX = (width - (columnWidth * 2 + gap)) / 2;
        int startY = 52;
        int rowsPerColumn = (rows.size() + 1) / 2;
        for (int i = 0; i < rows.size(); i++) {
            int column = i / rowsPerColumn;
            int row = i % rowsPerColumn;
            rows.get(i).build(startX + column * (columnWidth + gap), startY + row * rowHeight, columnWidth);
        }
    }

    private void toggle(int x, int y, int width, String key, BooleanSupplier getter, Consumer<Boolean> setter) {
        ButtonWidget button = ButtonWidget.builder(toggleLabel(key, getter.getAsBoolean()), b -> {
            boolean value = !getter.getAsBoolean();
            setter.accept(value);
            b.setMessage(toggleLabel(key, value));
            ModConfig.save();
        }).dimensions(x, y, width, 20)
                .tooltip(Tooltip.of(Text.translatable("practicalmod.tooltip." + key)))
                .build();
        addDrawableChild(button);
    }

    private static Text toggleLabel(String key, boolean value) {
        MutableText state = Text.translatable(value ? "practicalmod.on" : "practicalmod.off")
                .formatted(value ? Formatting.GREEN : Formatting.RED);
        return Text.translatable("practicalmod.option." + key).append(Text.literal(": ")).append(state);
    }

    private void intSlider(int x, int y, int width, String key, int min, int max,
                           IntSupplier getter, IntConsumer setter) {
        IntSlider slider = new IntSlider(x, y, width, 20, key, min, max, getter.getAsInt(), value -> {
            setter.accept(value);
            ModConfig.save();
        });
        slider.setTooltip(Tooltip.of(Text.translatable("practicalmod.tooltip." + key)));
        addDrawableChild(slider);
    }

    private static final class IntSlider extends SliderWidget {
        private final String key;
        private final int min;
        private final int max;
        private final IntConsumer onChange;

        IntSlider(int x, int y, int width, int height, String key, int min, int max, int initial, IntConsumer onChange) {
            super(x, y, width, height, Text.empty(), (double) (initial - min) / (double) (max - min));
            this.key = key;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            updateMessage();
        }

        private int currentValue() {
            return (int) Math.round(min + value * (max - min));
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.translatable("practicalmod.option." + key, currentValue()));
        }

        @Override
        protected void applyValue() {
            onChange.accept(currentValue());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
//#if MC >= 1.20.2
        this.renderBackground(context, mouseX, mouseY, delta);
//#else
        this.renderBackground(context);
//#endif
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 8, 0xFFFFFF);
        if (page == 3) {
            int y = 54;
            for (int i = 1; i <= ABOUT_LINES; i++) {
                context.drawCenteredTextWithShadow(textRenderer, Text.translatable("practicalmod.about." + i), width / 2, y, 0xE0E0E0);
                y += 11;
            }
        }
    }

    @Override
    public void removed() {
        ModConfig.save();
        super.removed();
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }
}
