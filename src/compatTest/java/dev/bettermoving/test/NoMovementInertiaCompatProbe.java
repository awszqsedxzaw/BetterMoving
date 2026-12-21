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
        boolean originalFlying = player.getAbilities().flying;
        boolean originalOnGround = player.isOnGround();
        boolean originalSprinting = player.isSprinting();
        boolean originalSwimming = player.isSwimming();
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
            player.setVelocity(0.4, 0.42, 0.0);
            player.travel(Vec3d.ZERO);
            close("No-input blue-ice horizontal velocity", 0.0, player.getVelocity().x);
            close("No-input blue-ice Z velocity", 0.0, player.getVelocity().z);

            Vec3d vanillaBlueIceInputVelocity = travelOnBlueIce(
                    player, floor, false, true, new Vec3d(0.4, 0.0, 0.0));
            Vec3d noInertiaBlueIceInputVelocity = travelOnBlueIce(
                    player, floor, true, true, new Vec3d(0.4, 0.0, 0.0));
            assertVelocityEquals(
                    "Held input on blue ice must preserve vanilla acceleration",
                    vanillaBlueIceInputVelocity,
                    noInertiaBlueIceInputVelocity);

            verifyJumpInput(player, floor);
            verifyCreativeFlight(player, floor);
            BetterMovingClient.LOGGER.info("No-movement-inertia compatibility checks passed");
        } finally {
            BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(false);
            BetterMovingConfigs.IGNORE_SLIPPERY_BLOCKS.setBooleanValue(false);
            player.setPosition(originalPosition);
            player.setVelocity(Vec3d.ZERO);
            player.setOnGround(originalOnGround);
            player.setNoGravity(originalNoGravity);
            player.setYaw(originalYaw);
            player.setSprinting(originalSprinting);
            player.setSwimming(originalSwimming);
            player.getAbilities().flying = originalFlying;
            player.baseTick();
        }
    }

    private static Vec3d travelOnBlueIce(
            ClientPlayerEntity player,
            BlockPos floor,
            boolean noMovementInertia,
            boolean onGround,
            Vec3d initialVelocity) {
        BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(noMovementInertia);
        player.setPosition(floor.getX() + 0.5, floor.getY(), floor.getZ() + 0.5);
        player.setOnGround(onGround);
        player.setNoGravity(true);
        player.setYaw(0.0F);
        player.setVelocity(initialVelocity);
        player.travel(new Vec3d(0.0, 0.0, 1.0));
        return player.getVelocity();
    }

    private static void verifyJumpInput(ClientPlayerEntity player, BlockPos floor) {
        BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(true);
        player.setPosition(floor.getX() + 0.5, floor.getY() + 1.0, floor.getZ() + 0.5);
        player.setOnGround(false);
        player.setNoGravity(true);
        player.getAbilities().flying = false;
        player.setVelocity(0.4, 0.42, 0.0);
        player.travel(new Vec3d(0.0, 0.0, 1.0));
        check(player.getVelocity().z > 0.0,
                "W input did not move the player while airborne: " + player.getVelocity());

        player.setVelocity(0.4, 0.42, 0.0);
        player.travel(Vec3d.ZERO);
        close("Released airborne input X velocity", 0.0, player.getVelocity().x);
        close("Released airborne input Z velocity", 0.0, player.getVelocity().z);
    }

    private static void verifyCreativeFlight(ClientPlayerEntity player, BlockPos floor) {
        Vec3d vanillaVelocity = travelCreativeFlight(player, floor, false);
        Vec3d noInertiaVelocity = travelCreativeFlight(player, floor, true);
        assertVelocityEquals(
                "Creative flight must be unaffected by no movement inertia",
                vanillaVelocity,
                noInertiaVelocity);
        player.getAbilities().flying = false;
    }

    private static Vec3d travelCreativeFlight(
            ClientPlayerEntity player, BlockPos floor, boolean noMovementInertia) {
        BetterMovingConfigs.NO_MOVEMENT_INERTIA.setBooleanValue(noMovementInertia);
        player.setPosition(floor.getX() + 0.5, floor.getY() + 2.0, floor.getZ() + 0.5);
        player.setOnGround(false);
        player.setNoGravity(true);
        player.getAbilities().flying = true;
        player.setVelocity(0.4, 0.2, 0.0);
        player.travel(new Vec3d(0.0, 0.0, 1.0));
        return player.getVelocity();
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

    private static void assertVelocityEquals(String label, Vec3d expected, Vec3d actual) {
        close(label + " X velocity", expected.x, actual.x);
        close(label + " Y velocity", expected.y, actual.y);
        close(label + " Z velocity", expected.z, actual.z);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
