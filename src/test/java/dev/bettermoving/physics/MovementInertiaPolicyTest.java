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
    void compensatesForHorizontalDrag() {
        assertEquals(0.5F, MovementInertiaPolicy.resolveInputSpeed(0.3F, 0.6F), 1.0E-6F);
        assertEquals(0.6F, MovementInertiaPolicy.resolveInputSpeed(0.3F, 0.5F), 1.0E-6F);
    }

    @Test
    void leavesSpeedUnchangedForNonPositiveDrag() {
        assertEquals(0.3F, MovementInertiaPolicy.resolveInputSpeed(0.3F, 0.0F));
    }
}
