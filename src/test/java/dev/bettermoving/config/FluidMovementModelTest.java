package dev.bettermoving.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

final class FluidMovementModelTest {
    @Test
    void valuesHaveStableSerializedNames() {
        assertEquals("air", FluidMovementModel.AIR.getStringValue());
        assertEquals("water", FluidMovementModel.WATER.getStringValue());
        assertEquals("lava", FluidMovementModel.LAVA.getStringValue());
    }

    @Test
    void valuesCycleInBothDirections() {
        assertEquals(FluidMovementModel.WATER, FluidMovementModel.AIR.cycle(true));
        assertEquals(FluidMovementModel.LAVA, FluidMovementModel.WATER.cycle(true));
        assertEquals(FluidMovementModel.AIR, FluidMovementModel.LAVA.cycle(true));
        assertEquals(FluidMovementModel.LAVA, FluidMovementModel.AIR.cycle(false));
        assertEquals(FluidMovementModel.WATER, FluidMovementModel.LAVA.cycle(false));
        assertEquals(FluidMovementModel.AIR, FluidMovementModel.WATER.cycle(false));
    }

    @Test
    void deserializationIsCaseInsensitiveAndFallsBackToAir() {
        assertEquals(FluidMovementModel.WATER, FluidMovementModel.AIR.fromString("WATER"));
        assertEquals(FluidMovementModel.LAVA, FluidMovementModel.AIR.fromString("LAVA"));
        assertEquals(FluidMovementModel.AIR, FluidMovementModel.WATER.fromString("unknown"));
    }
}
