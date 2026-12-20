package com.practicalmod.mixin;

import com.practicalmod.feature.AutoReplantHandler;
import com.practicalmod.feature.BlockBreaker;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Unique
    private BlockState practicalmod$breakingState;

    @Inject(method = "breakBlock", at = @At("HEAD"))
    private void practicalmod$captureBreakingState(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        this.practicalmod$breakingState = client.world != null ? client.world.getBlockState(pos) : null;
    }

    @Inject(method = "breakBlock", at = @At("RETURN"))
    private void practicalmod$afterBlockBroken(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState state = this.practicalmod$breakingState;
        this.practicalmod$breakingState = null;
        if (state == null || state.isAir() || !cir.getReturnValueZ()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) {
            return;
        }
        AutoReplantHandler.onBlockBroken(client, client.player, pos, state);
        BlockBreaker.onBlockBroken(client, pos, state);
    }

    @Inject(method = "cancelBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void practicalmod$keepAutoBreaking(CallbackInfo ci) {
        if (BlockBreaker.shouldSuppressCancel()) {
            ci.cancel();
        }
    }

    @Inject(method = "interactBlock", at = @At("HEAD"), cancellable = true)
    private void practicalmod$rightClickHarvest(ClientPlayerEntity player, Hand hand, BlockHitResult hitResult,
                                                CallbackInfoReturnable<ActionResult> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (AutoReplantHandler.tryHarvest(client, player, hand, hitResult)) {
            cir.setReturnValue(ActionResult.CONSUME);
        }
    }
}
