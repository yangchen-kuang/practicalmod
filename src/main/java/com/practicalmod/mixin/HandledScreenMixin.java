package com.practicalmod.mixin;

import com.practicalmod.feature.InventorySorter;
import com.practicalmod.keybind.ModKeybinds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void practicalmod$sortWithKey(int keyCode, int scanCode, int modifiers,
                                          CallbackInfoReturnable<Boolean> cir) {
        if (ModKeybinds.sortKey != null && ModKeybinds.sortKey.matchesKey(keyCode, scanCode)) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (InventorySorter.sortOpenScreen(client, (HandledScreen<?>) (Object) this)) {
                cir.setReturnValue(true);
            }
        }
    }
}
