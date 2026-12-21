package dev.bettermoving.test;

import dev.bettermoving.BetterMovingClient;
import dev.bettermoving.config.BetterMovingConfigs;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class NoMovementInertiaCompatProbe {
    private static final double TOLERANCE = 1.0E-6;

    private NoMovementInertiaCompatProbe() {
    }

    public static void verify(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        Vec3d originalPosition = player.getPos();
        float originalYaw = player.getYaw();
        boolean originalNoGravity = player.hasNoGravity();
        BlockPos floor = player.getBlockPos().withY(256);
        try {
            clearArea(client, floor);
            client.world.setBlockState(floor.down(), Blocks.BLUE_ICE.getDefaultState(), Block.NOTIFY_LISTENERS);
            player.setPosition(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
            player.setOnGround(true);
            player.setNoGravity(true);
            player.setYaw(0.0F);
            player.setSwimming(false);
            player.setSprinting(false);
            BetterMovingConfigs.IGNORE_SLIPPERY_BLOCKS.setBooleanValue(false);

            BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(false);
            player.setVelocity(0.4, 0.0, 0.0);
            player.travel(Vec3d.ZERO);
            check(player.getVelocity().x > 0.3,
                    "Disabled no-inertia option did not preserve vanilla blue-ice sliding");

            BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(true);
            player.setVelocity(0.4, 0.0, 0.0);
            player.travel(Vec3d.ZERO);
            close("No-input blue-ice horizontal velocity", 0.0, player.getVelocity().x);
            close("No-input blue-ice Z velocity", 0.0, player.getVelocity().z);

            player.setVelocity(0.4, 0.0, 0.0);
            player.travel(new Vec3d(0.0, 0.0, 1.0));
            check(player.getVelocity().z > 0.0,
                    "Movement input did not immediately change direction on blue ice: "
                            + player.getVelocity());
            check(Math.abs(player.getVelocity().x) < TOLERANCE,
                    "Previous horizontal momentum remained after changing direction");
            BetterMovingClient.LOGGER.info("No-movement-inertia compatibility checks passed");
        } finally {
            BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(false);
            BetterMovingConfigs.IGNORE_SLIPPERY_BLOCKS.setBooleanValue(false);
            player.setPosition(originalPosition);
            player.setVelocity(Vec3d.ZERO);
            player.setOnGround(false);
            player.setNoGravity(originalNoGravity);
            player.setYaw(originalYaw);
            player.baseTick();
        }
    }

    private static void clearArea(MinecraftClient client, BlockPos floor) {
        for (BlockPos pos : BlockPos.iterate(
                floor.add(-2, -2, -2), floor.add(2, 2, 2))) {
            client.world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
        }
    }

    private static void close(String label, double expected, double actual) {
        check(Math.abs(expected - actual) <= TOLERANCE,
                label + ": expected " + expected + " but got " + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
