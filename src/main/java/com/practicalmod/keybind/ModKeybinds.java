package com.practicalmod.keybind;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ModKeybinds {
    public static final String CATEGORY = "category.practicalmod";

    public static KeyBinding sortKey;
    public static KeyBinding fullbrightKey;
    public static KeyBinding zoomKey;
    public static KeyBinding configKey;
    public static KeyBinding xrayKey;
    public static KeyBinding auraKey;
    public static KeyBinding magnetKey;
    public static KeyBinding autoFishKey;
    public static KeyBinding waypointKey;

    private ModKeybinds() {
    }

    public static void register() {
        sortKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.sort", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
        fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.fullbright", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));
        configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, CATEGORY));
        xrayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.xray", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, CATEGORY));
        auraKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.aura", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
        magnetKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.magnet", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, CATEGORY));
        autoFishKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.autofish", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, CATEGORY));
        waypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.practicalmod.waypoint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, CATEGORY));
    }
}
