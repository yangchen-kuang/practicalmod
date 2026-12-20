package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Client-side tree chopper and vein miner. Extra blocks are broken one by one by
 * feeding the vanilla interaction manager, exactly like a player holding left click.
 */
public final class BlockBreaker {
    private static final List<BlockPos> QUEUE = new ArrayList<>();
    private static int index = 0;
    private static boolean active = false;
    private static boolean allowCancel = false;
    private static BlockPos current = null;
    private static String mode = null;

    private BlockBreaker() {
    }

    public static boolean isActive() {
        return active;
    }

    /** Used by the mixin to ignore vanilla's cancelBlockBreaking while the queue is running. */
    public static boolean shouldSuppressCancel() {
        return active && !allowCancel;
    }

    private interface StateTest {
        boolean test(BlockState state);
    }

    /** Called after the player broke a block (not for blocks broken by this queue). */
    public static void onBlockBroken(MinecraftClient client, BlockPos pos, BlockState state) {
        if (active || client.player == null || client.world == null) {
            return;
        }
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;

        if (config.treeChopper && state.isIn(BlockTags.LOGS)) {
            boolean sneakOk = !config.treeChopperSneakOnly || player.isSneaking();
            boolean leavesOk = !config.treeChopperRequireLeaves || hasLeavesNearby(client, pos, 4);
            if (sneakOk && leavesOk) {
                List<BlockPos> logs = collect(client, pos, config.maxTreeBlocks, s -> s.isIn(BlockTags.LOGS));
                if (!logs.isEmpty()) {
                    start(client, logs, "tree", Text.translatable("practicalmod.message.treeChopped", logs.size()));
                    return;
                }
            }
        }

        if (config.veinMiner && isOre(state)) {
            boolean sneakOk = !config.veinMinerSneakOnly || player.isSneaking();
            ItemStack tool = player.getMainHandStack();
            if (sneakOk && tool.isSuitableFor(state)) {
                String family = oreFamily(state);
                if (!family.isEmpty()) {
                    List<BlockPos> ores = collect(client, pos, config.maxVeinBlocks, s -> family.equals(oreFamily(s)));
                    if (!ores.isEmpty()) {
                        start(client, ores, "vein:" + family, Text.translatable("practicalmod.message.veinMined", ores.size()));
                    }
                }
            }
        }
    }

    private static void start(MinecraftClient client, List<BlockPos> blocks, String newMode, Text message) {
        QUEUE.clear();
        QUEUE.addAll(blocks);
        index = 0;
        current = null;
        mode = newMode;
        active = true;
        allowCancel = false;
        if (client.player != null) {
            client.inGameHud.setOverlayMessage(message, false);
        }
    }

    /** Called every client tick. */
    public static void tick(MinecraftClient client) {
        if (!active) {
            return;
        }
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null) {
            forceReset();
            return;
        }
        if (client.currentScreen != null || player.isUsingItem() || client.options.useKey.isPressed()) {
            cancelNow(client);
            return;
        }
        // Skip blocks that are already gone or no longer match the selection.
        while (index < QUEUE.size()) {
            BlockPos pos = QUEUE.get(index);
            BlockState state = client.world.getBlockState(pos);
            if (state.isAir() || !matches(state)) {
                index++;
                current = null;
                continue;
            }
            break;
        }
        if (index >= QUEUE.size()) {
            forceReset();
            return;
        }
        BlockPos pos = QUEUE.get(index);
        BlockState state = client.world.getBlockState(pos);
//#if MC >= 1.20.5
        double reach = player.getBlockInteractionRange() + 0.75;
//#else
        double reach = client.interactionManager.getReachDistance() + 0.75;
//#endif
        if (player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(pos)) > reach * reach) {
            index++;
            current = null;
            return;
        }
        current = pos;
        AutoToolSwitch.switchToBest(client, state);
        client.interactionManager.updateBlockBreakingProgress(pos, Direction.UP);
        if (client.world.getBlockState(pos).isAir()) {
            index++;
            current = null;
        }
    }

    private static boolean matches(BlockState state) {
        if (mode == null) {
            return false;
        }
        if (mode.equals("tree")) {
            return state.isIn(BlockTags.LOGS);
        }
        if (mode.startsWith("vein:")) {
            return mode.substring(5).equals(oreFamily(state));
        }
        return false;
    }

    public static void cancelNow(MinecraftClient client) {
        allowCancel = true;
        try {
            if (client.interactionManager != null) {
                client.interactionManager.cancelBlockBreaking();
            }
        } finally {
            allowCancel = false;
        }
        forceReset();
    }

    public static void forceReset() {
        active = false;
        QUEUE.clear();
        index = 0;
        current = null;
        mode = null;
    }

    private static List<BlockPos> collect(MinecraftClient client, BlockPos origin, int max, StateTest test) {
        List<BlockPos> result = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> open = new ArrayDeque<>();
        visited.add(origin);
        for (Direction direction : Direction.values()) {
            BlockPos next = origin.offset(direction);
            if (visited.add(next) && test.test(client.world.getBlockState(next))) {
                open.add(next);
            }
        }
        while (!open.isEmpty() && result.size() < max) {
            BlockPos pos = open.poll();
            result.add(pos);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.offset(direction);
                if (visited.add(next) && test.test(client.world.getBlockState(next))) {
                    open.add(next);
                }
            }
        }
        return result;
    }

    private static boolean hasLeavesNearby(MinecraftClient client, BlockPos pos, int radius) {
        for (BlockPos p : BlockPos.iterate(pos.add(-radius, -radius, -radius), pos.add(radius, radius, radius))) {
            if (client.world.getBlockState(p).isIn(BlockTags.LEAVES)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isOre(BlockState state) {
        if (state.isOf(Blocks.ANCIENT_DEBRIS)) {
            return true;
        }
        Identifier id = Registries.BLOCK.getId(state.getBlock());
        return id.getPath().endsWith("_ore");
    }

    /** "iron_ore" for both iron_ore and deepslate_iron_ore, "ancient_debris", or "" for non-ores. */
    public static String oreFamily(BlockState state) {
        if (state.isOf(Blocks.ANCIENT_DEBRIS)) {
            return "ancient_debris";
        }
        String path = Registries.BLOCK.getId(state.getBlock()).getPath();
        if (!path.endsWith("_ore")) {
            return "";
        }
        return path.startsWith("deepslate_") ? path.substring("deepslate_".length()) : path;
    }
}
