package dev.bettermoving.physics;

public final class MovementInertiaPolicy {
    private MovementInertiaPolicy() {
    }

    public static boolean shouldApply(boolean enabled, boolean localPlayer) {
        return enabled && localPlayer;
    }

}
