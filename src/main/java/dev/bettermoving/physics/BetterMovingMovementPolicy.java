package dev.bettermoving.physics;

import dev.bettermoving.config.FluidMovementModel;

public final class BetterMovingMovementPolicy {
    public static final double WATER_CURRENT_SPEED = 0.014;

    private BetterMovingMovementPolicy() {
    }

    public static FluidMovementModel resolveModel(
            boolean enabled,
            boolean localPlayer,
            FluidMovementModel airMode,
            FluidMovementModel waterMode,
            FluidMovementModel lavaMode,
            boolean touchingWater,
            boolean touchingLava) {
        if (!enabled || !localPlayer) {
            return null;
        }
        return touchingWater ? waterMode : touchingLava ? lavaMode : airMode;
    }

    public static boolean resolveMovementState(
            FluidMovementModel model, FluidMovementModel fluid, boolean detectedState) {
        return model == null ? detectedState : model == fluid;
    }

    public static double resolveFluidHeight(
            FluidMovementModel model,
            FluidMovementModel fluid,
            double detectedHeight,
            double waterHeight,
            double lavaHeight,
            double entityHeight) {
        if (model == null) {
            return detectedHeight;
        }
        if (model != fluid) {
            return 0.0;
        }
        double height = Math.max(waterHeight, lavaHeight);
        return height > 0.0 ? height : entityHeight;
    }

    public static boolean resolveSubmergedWaterState(
            FluidMovementModel model,
            boolean detectedState,
            boolean submergedInEitherFluid,
            boolean inAir) {
        return model == null ? detectedState
                : model == FluidMovementModel.WATER && (submergedInEitherFluid || inAir);
    }

    public static boolean shouldResetFallDistance(FluidMovementModel model) {
        return model == FluidMovementModel.WATER;
    }

    public static boolean shouldApplyBubbleColumnMovement(FluidMovementModel model) {
        return model == null;
    }

    public static double resolveCurrentSpeed(
            FluidMovementModel model, double vanillaSpeed, boolean ultrawarm) {
        if (model == null) {
            return vanillaSpeed;
        }
        return switch (model) {
            case AIR -> 0.0;
            case WATER -> WATER_CURRENT_SPEED;
            case LAVA -> ultrawarm ? 0.007 : 0.0023333333333333335;
        };
    }

    public static float resolveFallDistanceMultiplier(
            FluidMovementModel model, float vanillaMultiplier) {
        if (model == null) {
            return vanillaMultiplier;
        }
        return model == FluidMovementModel.LAVA ? 0.5f : 1.0f;
    }

    public static boolean resolveRiptideEnvironment(
            FluidMovementModel model, boolean touchingWaterOrRain, boolean rainingAtPlayer) {
        return model == null ? touchingWaterOrRain : model == FluidMovementModel.WATER || rainingAtPlayer;
    }
}
