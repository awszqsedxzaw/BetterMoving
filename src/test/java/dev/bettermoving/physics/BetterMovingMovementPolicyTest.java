package dev.bettermoving.physics;

import static dev.bettermoving.config.FluidMovementModel.AIR;
import static dev.bettermoving.config.FluidMovementModel.LAVA;
import static dev.bettermoving.config.FluidMovementModel.WATER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.bettermoving.config.FluidMovementModel;
import org.junit.jupiter.api.Test;

final class BetterMovingMovementPolicyTest {
    @Test
    void allTwentySevenConfigurationsSelectEachEnvironmentIndependently() {
        for (FluidMovementModel air : FluidMovementModel.values()) {
            for (FluidMovementModel water : FluidMovementModel.values()) {
                for (FluidMovementModel lava : FluidMovementModel.values()) {
                    assertEquals(air, BetterMovingMovementPolicy.resolveModel(
                            true, true, air, water, lava, false, false));
                    assertEquals(water, BetterMovingMovementPolicy.resolveModel(
                            true, true, air, water, lava, true, false));
                    assertEquals(lava, BetterMovingMovementPolicy.resolveModel(
                            true, true, air, water, lava, false, true));
                    assertEquals(water, BetterMovingMovementPolicy.resolveModel(
                            true, true, air, water, lava, true, true));
                }
            }
        }
    }

    @Test
    void disabledFeatureAndOtherEntitiesKeepVanilla() {
        for (FluidMovementModel model : FluidMovementModel.values()) {
            for (boolean water : new boolean[] {false, true}) {
                for (boolean lava : new boolean[] {false, true}) {
                    assertNull(BetterMovingMovementPolicy.resolveModel(
                            false, true, model, model, model, water, lava));
                    assertNull(BetterMovingMovementPolicy.resolveModel(
                            true, false, model, model, model, water, lava));
                }
            }
        }
    }

    @Test
    void movementStatesFollowOnlyTheSelectedMode() {
        for (FluidMovementModel model : FluidMovementModel.values()) {
            for (FluidMovementModel fluid : new FluidMovementModel[] {WATER, LAVA}) {
                assertEquals(model == fluid,
                        BetterMovingMovementPolicy.resolveMovementState(model, fluid, false));
                assertEquals(model == fluid,
                        BetterMovingMovementPolicy.resolveMovementState(model, fluid, true));
                assertFalse(BetterMovingMovementPolicy.resolveMovementState(null, fluid, false));
                assertTrue(BetterMovingMovementPolicy.resolveMovementState(null, fluid, true));
            }
        }
    }

    @Test
    void fluidHeightsMapRealFluidsAndSimulateFullImmersionInAir() {
        for (FluidMovementModel model : FluidMovementModel.values()) {
            for (FluidMovementModel fluid : new FluidMovementModel[] {WATER, LAVA}) {
                assertEquals(model == fluid ? 0.8 : 0.0,
                        BetterMovingMovementPolicy.resolveFluidHeight(model, fluid, 0.2, 0.2, 0.8, 1.8));
                assertEquals(model == fluid ? 1.8 : 0.0,
                        BetterMovingMovementPolicy.resolveFluidHeight(model, fluid, 0.0, 0.0, 0.0, 1.8));
                assertEquals(0.2,
                        BetterMovingMovementPolicy.resolveFluidHeight(null, fluid, 0.2, 0.2, 0.8, 1.8));
            }
        }
    }

    @Test
    void activeModesSuppressBubbleColumnLiftAndDrag() {
        for (FluidMovementModel model : FluidMovementModel.values()) {
            assertFalse(BetterMovingMovementPolicy.shouldApplyBubbleColumnMovement(model));
        }
        assertTrue(BetterMovingMovementPolicy.shouldApplyBubbleColumnMovement(null));
    }

    @Test
    void currentSpeedFollowsTargetModeAndDimension() {
        assertEquals(0.0, BetterMovingMovementPolicy.resolveCurrentSpeed(AIR, 0.014, false));
        assertEquals(0.014, BetterMovingMovementPolicy.resolveCurrentSpeed(WATER, 0.007, true));
        assertEquals(0.014, BetterMovingMovementPolicy.resolveCurrentSpeed(WATER, 0.002, false));
        assertEquals(0.007, BetterMovingMovementPolicy.resolveCurrentSpeed(LAVA, 0.014, true));
        assertEquals(0.0023333333333333335,
                BetterMovingMovementPolicy.resolveCurrentSpeed(LAVA, 0.014, false));
        assertEquals(0.123, BetterMovingMovementPolicy.resolveCurrentSpeed(null, 0.123, false));
    }

    @Test
    void lavaModePreservesItsFallMultiplier() {
        assertEquals(1.0f, BetterMovingMovementPolicy.resolveFallDistanceMultiplier(AIR, 0.5f));
        assertEquals(1.0f, BetterMovingMovementPolicy.resolveFallDistanceMultiplier(WATER, 0.5f));
        assertEquals(0.5f, BetterMovingMovementPolicy.resolveFallDistanceMultiplier(LAVA, 1.0f));
        assertEquals(0.25f, BetterMovingMovementPolicy.resolveFallDistanceMultiplier(null, 0.25f));
        assertFalse(BetterMovingMovementPolicy.shouldResetFallDistance(AIR));
        assertTrue(BetterMovingMovementPolicy.shouldResetFallDistance(WATER));
        assertFalse(BetterMovingMovementPolicy.shouldResetFallDistance(LAVA));
        assertFalse(BetterMovingMovementPolicy.shouldResetFallDistance(null));
    }

    @Test
    void waterSubmersionPreservesShallowFluidAndSimulatesFullImmersionInAir() {
        for (FluidMovementModel model : FluidMovementModel.values()) {
            assertEquals(model == WATER,
                    BetterMovingMovementPolicy.resolveSubmergedWaterState(model, false, true, false));
            assertEquals(model == WATER,
                    BetterMovingMovementPolicy.resolveSubmergedWaterState(model, false, false, true));
            assertFalse(BetterMovingMovementPolicy.resolveSubmergedWaterState(model, true, false, false));
        }
        assertTrue(BetterMovingMovementPolicy.resolveSubmergedWaterState(null, true, false, false));
        assertFalse(BetterMovingMovementPolicy.resolveSubmergedWaterState(null, false, true, true));
    }

    @Test
    void riptideEligibilityFollowsTheSelectedModel() {
        assertFalse(BetterMovingMovementPolicy.resolveRiptideEnvironment(AIR, true, false));
        assertFalse(BetterMovingMovementPolicy.resolveRiptideEnvironment(LAVA, true, false));
        assertTrue(BetterMovingMovementPolicy.resolveRiptideEnvironment(AIR, false, true));
        assertTrue(BetterMovingMovementPolicy.resolveRiptideEnvironment(LAVA, false, true));
        assertTrue(BetterMovingMovementPolicy.resolveRiptideEnvironment(WATER, false, false));
        assertFalse(BetterMovingMovementPolicy.resolveRiptideEnvironment(null, false, false));
        assertTrue(BetterMovingMovementPolicy.resolveRiptideEnvironment(null, true, false));
    }
}
