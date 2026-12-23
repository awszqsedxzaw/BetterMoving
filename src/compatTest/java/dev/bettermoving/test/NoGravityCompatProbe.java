package dev.bettermoving.test;

import com.google.gson.JsonObject;
import dev.bettermoving.BetterMovingClient;
import dev.bettermoving.config.BetterMovingConfigs;
import fi.dy.masa.malilib.config.ConfigUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class NoGravityCompatProbe {
    private static final double TOLERANCE = 1.0E-5;

    private NoGravityCompatProbe() {
    }

    public static void verify(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        JsonObject savedOptions = new JsonObject();
        ConfigUtils.writeConfigBase(savedOptions, "options", BetterMovingConfigs.OPTIONS);
        GameMode originalGameMode = client.interactionManager.getCurrentGameMode();
        Input originalInput = player.input;
        Vec3d originalPosition = player.getPos();
        Vec3d originalVelocity = player.getVelocity();
        boolean originalNoGravity = player.hasNoGravity();
        boolean originalOnGround = player.isOnGround();
        boolean originalFlying = player.getAbilities().flying;
        try {
            verifyConfiguration();
            client.interactionManager.setGameMode(GameMode.SURVIVAL);
            player.getAbilities().flying = false;
            player.input = new Input();
            player.setPosition(originalPosition.x, 256.0, originalPosition.z);
            player.setOnGround(false);
            player.setNoGravity(false);
            BetterMovingConfigs.NO_GRAVITY.setBooleanValue(false);
            player.setVelocity(Vec3d.ZERO);
            tick(player);
            check(player.getVelocity().y < 0.0, "Disabled option did not preserve gravity");

            BetterMovingConfigs.NO_GRAVITY.setBooleanValue(true);
            player.setVelocity(Vec3d.ZERO);
            tick(player);
            check(player.hasNoGravity(), "Enabled option did not disable gravity");
            close("Hover velocity", 0.0, player.getVelocity().y);

            player.input.jumping = true;
            player.setVelocity(player.getVelocity().x, 0.42, player.getVelocity().z);
            tick(player);
            check(player.getVelocity().y > 0.4,
                    "No-gravity input reduced normal jump velocity: " + player.getVelocity().y);
            player.input.jumping = false;

            player.input.sneaking = true;
            tick(player);
            check(player.getVelocity().y < 0.0, "Sneak input did not descend");
            player.input.sneaking = false;

            tick(player);
            close("Released vertical input hover velocity", 0.0, player.getVelocity().y);
            client.interactionManager.setGameMode(GameMode.CREATIVE);
            player.setNoGravity(false);
            player.setVelocity(Vec3d.ZERO);
            tick(player);
            check(!player.hasNoGravity(), "Survival no-gravity was applied in creative mode");
            client.interactionManager.setGameMode(GameMode.SURVIVAL);
            player.setNoGravity(false);
            player.setVelocity(Vec3d.ZERO);
            tick(player);
            check(player.hasNoGravity(), "Survival no-gravity did not resume after mode change");
            BetterMovingConfigs.NO_GRAVITY.setBooleanValue(false);
            tick(player);
            check(!player.hasNoGravity(), "Disabling option did not restore gravity");
            check(player.getVelocity().y < 0.0, "Gravity did not resume after disabling option");
            BetterMovingClient.LOGGER.info(
                    "No-gravity compatibility checks passed: survival-only toggle, hover, "
                            + "creative-style ascent and descent, and gravity restoration");
        } finally {
            BetterMovingConfigs.NO_GRAVITY.setBooleanValue(false);
            client.interactionManager.setGameMode(originalGameMode);
            player.input = originalInput;
            player.getAbilities().flying = originalFlying;
            player.setPosition(originalPosition);
            player.setVelocity(originalVelocity);
            player.setOnGround(originalOnGround);
            player.setNoGravity(originalNoGravity);
            player.baseTick();
            ConfigUtils.readConfigBase(savedOptions, "options", BetterMovingConfigs.OPTIONS);
        }
    }

    private static void verifyConfiguration() {
        var option = BetterMovingConfigs.NO_GRAVITY;
        check(!option.getDefaultBooleanValue(), "No-gravity option must default to off");
        check(BetterMovingConfigs.GUI_OPTIONS.contains(option), "No-gravity option missing from GUI");
        check(BetterMovingConfigs.ALL_HOTKEYS.contains(option), "No-gravity hotkey not registered");
    }

    private static void tick(ClientPlayerEntity player) {
        player.baseTick();
        player.tickMovement();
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
