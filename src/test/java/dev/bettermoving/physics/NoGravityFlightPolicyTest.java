package dev.bettermoving.physics;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class NoGravityFlightPolicyTest {
    @Test
    void suppressesGravityOnlyForAirborneLocalSurvivalPlayers() {
        assertTrue(NoGravityFlightPolicy.shouldSuppress(
                true, true, true, true, true, false, false, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                false, true, true, true, true, false, false, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, false, true, true, true, false, false, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, true, false, true, true, false, false, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, true, true, true, false, false, false, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, true, true, true, true, true, false, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, true, true, true, true, false, true, false, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, true, true, true, true, false, false, true, false));
        assertFalse(NoGravityFlightPolicy.shouldSuppress(
                true, true, true, true, true, false, false, false, true));
    }

    @Test
    void usesCreativeFlightSpeedForVerticalInput() {
        assertEquals(0.15, NoGravityFlightPolicy.verticalInput(true, false, 0.05F), 1.0E-6);
        assertEquals(-0.15, NoGravityFlightPolicy.verticalInput(false, true, 0.05F), 1.0E-6);
        assertEquals(0.0, NoGravityFlightPolicy.verticalInput(true, true, 0.05F));
        assertEquals(0.0, NoGravityFlightPolicy.verticalInput(false, false, 0.05F));
    }

    @Test
    void preservesNormalJumpMomentumAndStopsDownwardDrift() {
        assertEquals(0.42, NoGravityFlightPolicy.verticalVelocity(
                0.42, true, false, 0.05F), 1.0E-6);
        assertEquals(0.15, NoGravityFlightPolicy.verticalVelocity(
                -0.2, true, false, 0.05F), 1.0E-6);
        assertEquals(-0.15, NoGravityFlightPolicy.verticalVelocity(
                0.42, false, true, 0.05F), 1.0E-6);
        assertEquals(0.2, NoGravityFlightPolicy.verticalVelocity(
                0.2, false, false, 0.05F), 1.0E-6);
        assertEquals(0.0, NoGravityFlightPolicy.verticalVelocity(
                -0.2, false, false, 0.05F), 1.0E-6);
    }
}
