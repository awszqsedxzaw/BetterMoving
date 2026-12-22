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
    void scalesAccelerationToReachItsTerminalSpeedImmediately() {
        assertEquals(0.4F, MovementInertiaPolicy.resolveInstantAcceleration(
                true, true, false, false, 0.04F, 0.9F), 1.0E-6F);
        assertEquals(0.04F, MovementInertiaPolicy.resolveInstantAcceleration(
                false, true, false, false, 0.04F, 0.9F));
        assertEquals(0.04F, MovementInertiaPolicy.resolveInstantAcceleration(
                true, false, false, false, 0.04F, 0.9F));
        assertEquals(0.04F, MovementInertiaPolicy.resolveInstantAcceleration(
                true, true, true, false, 0.04F, 0.9F));
        assertEquals(0.04F, MovementInertiaPolicy.resolveInstantAcceleration(
                true, true, false, true, 0.04F, 0.9F));
    }

    @Test
    void leavesInvalidDragAndAccelerationUnchanged() {
        assertEquals(0.04F, MovementInertiaPolicy.resolveInstantAcceleration(
                true, true, false, false, 0.04F, 1.0F));
        assertEquals(Float.NaN, MovementInertiaPolicy.resolveInstantAcceleration(
                true, true, false, false, Float.NaN, 0.9F));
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
