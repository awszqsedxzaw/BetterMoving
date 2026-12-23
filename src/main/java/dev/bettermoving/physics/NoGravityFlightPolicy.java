package dev.bettermoving.physics;

public final class NoGravityFlightPolicy {
    private NoGravityFlightPolicy() {
    }

    public static boolean shouldSuppress(
            boolean enabled,
            boolean localPlayer,
            boolean survivalMode,
            boolean alive,
            boolean airborne,
            boolean inFluid,
            boolean hasVehicle,
            boolean flying,
            boolean fallFlying) {
        return enabled
                && localPlayer
                && survivalMode
                && alive
                && airborne
                && !inFluid
                && !hasVehicle
                && !flying
                && !fallFlying;
    }

    public static double verticalInput(boolean jumping, boolean sneaking, float flySpeed) {
        int direction = (jumping ? 1 : 0) - (sneaking ? 1 : 0);
        return direction * flySpeed * 3.0F;
    }

    public static double verticalVelocity(
            double currentVelocity,
            boolean jumping,
            boolean sneaking,
            float flySpeed) {
        if (jumping && !sneaking) {
            return Math.max(currentVelocity, verticalInput(true, false, flySpeed));
        }
        if (sneaking && !jumping) {
            return verticalInput(false, true, flySpeed);
        }
        return Math.max(0.0, currentVelocity);
    }
}
