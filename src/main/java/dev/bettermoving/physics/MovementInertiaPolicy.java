package dev.bettermoving.physics;

public final class MovementInertiaPolicy {
    private MovementInertiaPolicy() {
    }

    public static boolean shouldApply(boolean enabled, boolean localPlayer) {
        return enabled && localPlayer;
    }

    public static float resolveInputSpeed(float speed, float horizontalDrag) {
        if (horizontalDrag <= 0.0F) {
            return speed;
        }
        return speed / horizontalDrag;
    }
}
