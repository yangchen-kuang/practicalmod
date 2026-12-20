package com.practicalmod.mixin;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Chat timestamps: prefix incoming messages with the real-world time. */
@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), argsOnly = true)
    private Text practicalmod$chatTimestamp(Text message) {
        if (!ModConfig.get().chatTimestamp || MinecraftClient.getInstance().world == null) {
            return message;
        }
        return Text.literal("[" + LocalTime.now().format(FORMAT) + "] ").append(message);
    }
}
