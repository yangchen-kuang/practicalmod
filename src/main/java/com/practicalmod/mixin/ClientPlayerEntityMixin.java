package com.practicalmod.mixin;

import com.practicalmod.feature.MovementFeatures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Auto jump / sprint by toggling the player's movement input. */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void practicalmod$autoMove(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (self != client.player) {
            return;
        }
        if (MovementFeatures.shouldAutoJump(client)) {
            self.input.jumping = true;
        }
        if (MovementFeatures.shouldAutoSprint(client)) {
            self.setSprinting(true);
        }
    }
}
