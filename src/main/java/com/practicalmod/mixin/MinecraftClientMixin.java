package com.practicalmod.mixin;

import com.practicalmod.feature.BlockBreaker;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    /**
     * While the tree chopper / vein miner queue is running, take over block breaking
     * so vanilla does not cancel the progress when the player is not holding attack.
     */
    @Inject(method = "handleBlockBreaking", at = @At("HEAD"), cancellable = true)
    private void practicalmod$overrideBlockBreaking(boolean breaking, CallbackInfo ci) {
        if (BlockBreaker.isActive()) {
            ci.cancel();
        }
    }
}
