//#if MC < 1.20.5
package com.practicalmod.mixin;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reach: extend the interaction distance. */
@Mixin(ClientPlayerInteractionManager.class)
public abstract class ReachMixin {
    @Inject(method = "getReachDistance", at = @At("HEAD"), cancellable = true)
    private void practicalmod$reach(CallbackInfoReturnable<Float> cir) {
        ModConfig config = ModConfig.get();
        if (config.reachEnabled) {
            cir.setReturnValue(Math.max(1.0f, config.reachDistance));
        }
    }
}
//#endif
