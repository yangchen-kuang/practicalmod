package com.practicalmod.feature;

import com.practicalmod.config.ModConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/** Pulls nearby dropped items towards the player. */
public final class ItemMagnet {
    private ItemMagnet() {
    }

    public static void tick(MinecraftClient client) {
        ModConfig config = ModConfig.get();
        ClientPlayerEntity player = client.player;
        if (!config.itemMagnet || player == null || client.world == null || player.isSpectator()) {
            return;
        }
        double range = Math.max(1.0, config.magnetRange);
        Vec3d pos = player.getPos();
        Box box = new Box(pos.x - range, pos.y - range, pos.z - range,
                pos.x + range, pos.y + range, pos.z + range);
        List<ItemEntity> items = client.world.getEntitiesByClass(ItemEntity.class, box, e -> e.isAlive());
        for (ItemEntity item : items) {
            Vec3d itemPos = item.getPos();
            double dx = pos.x - itemPos.x;
            double dy = pos.y + 0.5 - itemPos.y;
            double dz = pos.z - itemPos.z;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance < 0.6 || distance > range) {
                continue;
            }
            // Move the item towards the player; being close enough triggers vanilla pickup.
            double speed = Math.min(1.2, 0.15 + (range - distance) * 0.18);
            item.setVelocity(dx / distance * speed, dy / distance * speed, dz / distance * speed);
            item.setPickupDelay(0);
        }
    }
}
