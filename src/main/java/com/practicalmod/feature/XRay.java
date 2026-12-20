package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;

/** Decides which blocks stay visible while X-Ray is enabled. */
public final class XRay {
    private XRay() {
    }

    public static boolean isActive() {
        return ModConfig.get().xrayEnabled && MinecraftClient.getInstance().player != null
                && MinecraftClient.getInstance().world != null;
    }

    public static boolean isVisible(BlockState state) {
        if (state == null) {
            return true;
        }
        ModConfig config = ModConfig.get();
        if (state.isAir()) {
            return true;
        }
        if (config.xrayOres && isOre(state)) {
            return true;
        }
        if (config.xrayContainers && isContainer(state)) {
            return true;
        }
        if (config.xrayFluids && !state.getFluidState().isEmpty()) {
            return true;
        }
        // Always keep a few important blocks so the world is not completely black.
        if (state.isOf(Blocks.BEDROCK) || state.isOf(Blocks.OBSIDIAN)
                || state.isOf(Blocks.LAVA) || state.isOf(Blocks.WATER)) {
            return true;
        }
        return false;
    }

    private static boolean isOre(BlockState state) {
        return state.isIn(BlockTags.COAL_ORES) || state.isIn(BlockTags.IRON_ORES)
                || state.isIn(BlockTags.GOLD_ORES) || state.isIn(BlockTags.DIAMOND_ORES)
                || state.isIn(BlockTags.EMERALD_ORES) || state.isIn(BlockTags.LAPIS_ORES)
                || state.isIn(BlockTags.REDSTONE_ORES) || state.isIn(BlockTags.COPPER_ORES)
                || state.isOf(Blocks.ANCIENT_DEBRIS);
    }

    private static boolean isContainer(BlockState state) {
        net.minecraft.block.Block block = state.getBlock();
        return block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST
                || block == Blocks.ENDER_CHEST || block == Blocks.BARREL
                || block == Blocks.HOPPER || block == Blocks.DROPPER
                || block == Blocks.DISPENSER || block == Blocks.FURNACE
                || block == Blocks.SHULKER_BOX || block == Blocks.BEACON
                || block == Blocks.ENCHANTING_TABLE || block == Blocks.ANVIL;
    }
}
