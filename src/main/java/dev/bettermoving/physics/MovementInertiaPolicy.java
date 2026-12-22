package dev.bettermoving.physics;

public final class MovementInertiaPolicy {
    private MovementInertiaPolicy() {
    }

    public static boolean shouldApply(boolean enabled, boolean localPlayer) {
        return enabled && localPlayer;
    }

    public static float resolveInstantAcceleration(
            boolean enabled,
            boolean localPlayer,
            boolean flying,
            boolean fallFlying,
            float acceleration,
            float horizontalDrag) {
        if (!shouldApply(enabled, localPlayer) || flying || fallFlying
                || !Float.isFinite(acceleration) || !Float.isFinite(horizontalDrag)
                || horizontalDrag < 0.0F || horizontalDrag >= 1.0F) {
            return acceleration;
        }
        return acceleration / (1.0F - horizontalDrag);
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
