package dev.veil.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.network.chat.Component;

public final class VeilFeatures {
    private static int tick;
    private static int trapCooldown;
    private static int spawnerCooldown;
    private VeilFeatures() {}

    public static void register(ModuleRegistry modules) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;
            tick++;
            if (trapCooldown > 0) trapCooldown--;
            if (spawnerCooldown > 0) spawnerCooldown--;

            if (modules.isEnabled("anti-trap") && trapCooldown == 0
                    && client.player.onGround() && client.player.horizontalCollision) {
                client.player.displayClientMessage(Component.literal("VEIL  •  Movement blocked — possible trap"), true);
                trapCooldown = 20 * (1 + modules.settingValue("anti-trap"));
            }

            if (modules.isEnabled("spawner-protect") && spawnerCooldown == 0 && tick % 10 == 0) {
                int radius = 4 + modules.settingValue("spawner-protect") * 2;
                BlockPos origin = client.player.blockPosition();
                boolean found = false;
                for (BlockPos pos : BlockPos.betweenClosed(
                        origin.offset(-radius, -radius, -radius),
                        origin.offset(radius, radius, radius))) {
                    if (client.level.getBlockState(pos).is(Blocks.SPAWNER)) {
                        found = true;
                        break;
                    }
                }
                if (found) {
                    client.player.displayClientMessage(Component.literal("VEIL  •  Spawner nearby (loaded blocks only)"), true);
                    spawnerCooldown = 100;
                }
            }

            if (modules.isEnabled("light-finder") && tick % 10 == 0
                    && client.player.pick(4.0 + modules.settingValue("light-finder") * 2.0, 0.0F, false) instanceof BlockHitResult hit
                    && hit.getType() == HitResult.Type.BLOCK) {
                int light = client.level.getBrightness(LightLayer.BLOCK, hit.getBlockPos());
                client.player.displayClientMessage(Component.literal("VEIL  •  Block light: " + light + "/15"), true);
            }
        });
    }
}
