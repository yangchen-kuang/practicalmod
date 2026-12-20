package com.practicalmod.mixin;

import com.practicalmod.feature.XRay;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.AbstractBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** X-Ray: hide non-target blocks from the chunk renderer. */
@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockStateMixin {
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void practicalmod$xray(CallbackInfoReturnable<BlockRenderType> cir) {
        if (XRay.isActive()) {
            BlockState self = (BlockState) (Object) this;
            if (!XRay.isVisible(self)) {
                cir.setReturnValue(BlockRenderType.INVISIBLE);
            }
        }
    }
}
