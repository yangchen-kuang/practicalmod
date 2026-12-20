package com.practicalmod.mixin;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Speed: multiply the client player's walking speed. */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "getMovementSpeed", at = @At("RETURN"), cancellable = true)
    private void practicalmod$speed(CallbackInfoReturnable<Float> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        ModConfig config = ModConfig.get();
        if (self == MinecraftClient.getInstance().player && config.speedEnabled) {
            cir.setReturnValue(cir.getReturnValueF() * config.speedMultiplier);
        }
    }

//#if MC >= 1.20.5
    // 1.20.5+ moved reach distance from the interaction manager to the player.
    @Inject(method = "getBlockInteractionRange", at = @At("RETURN"), cancellable = true)
    private void practicalmod$blockReach(CallbackInfoReturnable<Double> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        ModConfig config = ModConfig.get();
        if (self == MinecraftClient.getInstance().player && config.reachEnabled) {
            cir.setReturnValue((double) Math.max(1.0f, config.reachDistance));
        }
    }

    @Inject(method = "getEntityInteractionRange", at = @At("RETURN"), cancellable = true)
    private void practicalmod$entityReach(CallbackInfoReturnable<Double> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        ModConfig config = ModConfig.get();
        if (self == MinecraftClient.getInstance().player && config.reachEnabled) {
            cir.setReturnValue((double) Math.max(1.0f, config.reachDistance));
        }
    }
//#endif
}
