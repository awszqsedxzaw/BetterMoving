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

}
