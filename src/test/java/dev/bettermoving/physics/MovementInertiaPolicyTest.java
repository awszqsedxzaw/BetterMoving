package dev.bettermoving.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class MovementInertiaPolicyTest {
    @Test
    void appliesOnlyWhenEnabledForLocalPlayer() {
        assertTrue(MovementInertiaPolicy.shouldApply(true, true));
        assertFalse(MovementInertiaPolicy.shouldApply(false, true));
        assertFalse(MovementInertiaPolicy.shouldApply(true, false));
    }

    @Test
    void clearsOnlyWhenThereIsNoHorizontalInputDuringOrdinaryMovement() {
        assertTrue(MovementInertiaPolicy.shouldClearHorizontalMomentum(
                true, true, false, false, 0.0, 0.0));
        assertFalse(MovementInertiaPolicy.shouldClearHorizontalMomentum(
                true, true, false, false, 1.0, 0.0));
        assertFalse(MovementInertiaPolicy.shouldClearHorizontalMomentum(
                true, true, false, false, 0.0, 1.0));
        assertFalse(MovementInertiaPolicy.shouldClearHorizontalMomentum(
                true, true, true, false, 0.0, 0.0));
        assertFalse(MovementInertiaPolicy.shouldClearHorizontalMomentum(
                true, true, false, true, 0.0, 0.0));
    }

}
