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
}
