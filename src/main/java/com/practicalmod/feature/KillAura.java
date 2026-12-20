package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Automatically attacks nearby entities. */
public final class KillAura {
    private static int cooldown = 0;

    private KillAura() {
    }

    public static void tick(MinecraftClient client) {
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;
        if (!config.killAura || player == null || client.world == null || client.interactionManager == null) {
            cooldown = 0;
            return;
        }
        if (client.currentScreen != null || player.isSpectator() || player.isDead()) {
            return;
        }
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        double range = Math.max(0.5, config.auraRange);
        Vec3d pos = player.getPos();
        Box box = new Box(pos.x - range, pos.y - range, pos.z - range,
                pos.x + range, pos.y + range, pos.z + range);
        Entity target = null;
        double best = Double.MAX_VALUE;
        for (Entity entity : client.world.getEntitiesByClass(Entity.class, box, e -> {
            if (e == player || !e.isAlive() || e.isSpectator()) {
                return false;
            }
            if (e instanceof PlayerEntity) {
                return config.auraPlayers;
            }
            return config.auraMobs && e instanceof MobEntity;
        })) {
            double d = entity.squaredDistanceTo(player);
            if (d < best) {
                best = d;
                target = entity;
            }
        }
        if (target != null) {
            client.interactionManager.attackEntity(player, target);
            player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
            cooldown = Math.max(0, config.auraDelay);
        }
    }

    public static void reset() {
        cooldown = 0;
    }
}
