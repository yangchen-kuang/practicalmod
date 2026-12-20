package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import com.practicalmod.util.InventoryHelper;
import com.practicalmod.util.Scheduler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.PitcherCropBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.Blocks;

/**
 * Right-click harvesting and automatic replanting of mature crops.
 */
public final class AutoReplantHandler {
    private AutoReplantHandler() {
    }

    /**
     * Returns the seed item that should be planted again for a mature crop, or null
     * when the given state is not a supported mature crop.
     */
    public static Item getSeed(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) {
            if (!crop.isMature(state)) {
                return null;
            }
            if (block == Blocks.WHEAT) {
                return Items.WHEAT_SEEDS;
            }
            if (block == Blocks.BEETROOTS) {
                return Items.BEETROOT_SEEDS;
            }
            if (block == Blocks.CARROTS) {
                return Items.CARROT;
            }
            if (block == Blocks.POTATOES) {
                return Items.POTATO;
            }
            if (block == Blocks.TORCHFLOWER_CROP) {
                return Items.TORCHFLOWER_SEEDS;
            }
            return null;
        }
        if (block == Blocks.NETHER_WART) {
            return state.get(NetherWartBlock.AGE) >= 3 ? Items.NETHER_WART : null;
        }
        if (block instanceof StemBlock) {
            if (state.get(StemBlock.AGE) < StemBlock.MAX_AGE) {
                return null;
            }
            return block == Blocks.MELON_STEM ? Items.MELON_SEEDS : Items.PUMPKIN_SEEDS;
        }
        if (block == Blocks.SWEET_BERRY_BUSH) {
            return state.get(SweetBerryBushBlock.AGE) >= 2 ? Items.SWEET_BERRIES : null;
        }
        if (block instanceof PitcherCropBlock) {
            boolean mature = state.get(PitcherCropBlock.AGE) >= 4;
            boolean lower = state.get(TallPlantBlock.HALF) == DoubleBlockHalf.LOWER;
            return mature && lower ? Items.PITCHER_POD : null;
        }
        return null;
    }

    /** Called after a block was broken by the player. */
    public static void onBlockBroken(MinecraftClient client, ClientPlayerEntity player, BlockPos pos, BlockState state) {
        if (!ModConfig.get().autoReplant) {
            return;
        }
        Item seed = getSeed(state);
        if (seed == null) {
            return;
        }
        Scheduler.schedule(2, () -> attemptReplant(client, player, pos, seed, 0));
    }

    private static void attemptReplant(MinecraftClient client, ClientPlayerEntity player, BlockPos pos, Item seed, int attempt) {
        if (client.player != player || client.world == null || client.interactionManager == null) {
            return;
        }
        if (!ModConfig.get().autoReplant) {
            return;
        }
        // The crop block itself must be gone and the soil must still be there.
        if (!client.world.getBlockState(pos).isAir()) {
            return;
        }
        BlockPos soilPos = pos.down();
        if (client.world.getBlockState(soilPos).isAir()) {
            return;
        }
        PlayerInventory inventory = player.getInventory();
        int seedSlot = InventoryHelper.findInInventory(player, seed);
        if (seedSlot < 0) {
            return;
        }
        if (seedSlot < 9) {
            int previous = inventory.selectedSlot;
            InventoryHelper.selectSlot(client, seedSlot);
            useSeed(client, soilPos);
            Scheduler.schedule(1, () -> {
                if (client.player == player && player.getInventory().selectedSlot == seedSlot) {
                    InventoryHelper.selectSlot(client, previous);
                }
            });
            return;
        }
        // The seed is in the main inventory: temporarily swap it into the selected hotbar slot.
        if (!(player.currentScreenHandler instanceof PlayerScreenHandler)) {
            return;
        }
        int hotbar = inventory.selectedSlot;
        int slotId = InventoryHelper.invIndexToPlayerHandlerSlot(seedSlot);
        if (slotId < 0) {
            return;
        }
        client.interactionManager.clickSlot(player.currentScreenHandler.syncId, slotId, hotbar, SlotActionType.SWAP, player);
        waitForSeed(client, player, pos, seed, slotId, hotbar, 0);
    }

    private static void waitForSeed(MinecraftClient client, ClientPlayerEntity player, BlockPos pos, Item seed,
                                    int slotId, int hotbar, int tries) {
        Scheduler.schedule(1, () -> {
            if (client.player != player || client.world == null || client.interactionManager == null) {
                return;
            }
            if (!ModConfig.get().autoReplant) {
                swapBack(client, player, slotId, hotbar);
                return;
            }
            ItemStack stack = player.getInventory().getStack(hotbar);
            if (!stack.isEmpty() && stack.isOf(seed)) {
                if (client.world.getBlockState(pos).isAir()) {
                    useSeed(client, pos.down());
                }
                swapBack(client, player, slotId, hotbar);
                return;
            }
            if (tries < 20) {
                waitForSeed(client, player, pos, seed, slotId, hotbar, tries + 1);
            } else {
                swapBack(client, player, slotId, hotbar);
            }
        });
    }

    private static void swapBack(MinecraftClient client, ClientPlayerEntity player, int slotId, int hotbar) {
        Scheduler.schedule(2, () -> {
            if (client.player == player && player.currentScreenHandler instanceof PlayerScreenHandler) {
                client.interactionManager.clickSlot(player.currentScreenHandler.syncId, slotId, hotbar, SlotActionType.SWAP, player);
            }
        });
    }

    private static void useSeed(MinecraftClient client, BlockPos soilPos) {
        if (client.player == null || client.interactionManager == null) {
            return;
        }
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(soilPos, 1.0), Direction.UP, soilPos, false);
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
    }

    /**
     * Called from the interaction manager mixin before vanilla handles a right click.
     * Returns true when the click was consumed as a harvest.
     */
    public static boolean tryHarvest(MinecraftClient client, ClientPlayerEntity player, Hand hand, BlockHitResult hitResult) {
        ModConfig config = ModConfig.get();
        if (!config.rightClickHarvest || hand != Hand.MAIN_HAND) {
            return false;
        }
        if (player.isSneaking() || client.world == null || client.interactionManager == null) {
            return false;
        }
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = client.world.getBlockState(pos);
        Item seed = getSeed(state);
        if (seed == null) {
            return false;
        }
        // Sweet berry bushes already support right-click harvesting in vanilla.
        if (state.isOf(Blocks.SWEET_BERRY_BUSH)) {
            return false;
        }
        // Let bone meal do its job.
        if (player.getStackInHand(hand).isOf(Items.BONE_MEAL)) {
            return false;
        }
        boolean broken = client.interactionManager.attackBlock(pos, hitResult.getSide());
        if (broken) {
            player.swingHand(hand);
        }
        return broken;
    }
}
