package dev.bettermoving.physics;

public final class MovementInertiaPolicy {
    private MovementInertiaPolicy() {
    }

    public static boolean shouldApply(boolean enabled, boolean localPlayer) {
        return enabled && localPlayer;
    }

    public static boolean shouldClearHorizontalMomentum(
            boolean enabled,
            boolean localPlayer,
            boolean flying,
            boolean fallFlying,
            double sidewaysInput,
            double forwardInput) {
        return shouldApply(enabled, localPlayer)
                && !flying
                && !fallFlying
                && sidewaysInput == 0.0
                && forwardInput == 0.0;
    }

}
