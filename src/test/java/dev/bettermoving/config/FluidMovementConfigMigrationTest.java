package dev.bettermoving.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

final class FluidMovementConfigMigrationTest {
    @Test
    void legacyModelsPreserveWaterAndLavaBehaviorAndKeepAirDry() {
        for (String model : new String[] {"air", "water", "WATER"}) {
            JsonObject options = new JsonObject();
            options.addProperty("model", model);
            assertTrue(FluidMovementConfigMigration.migrate(options));
            assertEquals("air", options.get("airFluidMode").getAsString());
            assertEquals(model.toLowerCase(), options.get("waterFluidMode").getAsString());
            assertEquals(model.toLowerCase(), options.get("lavaFluidMode").getAsString());
            assertFalse(options.has("model"));
            assertFalse(FluidMovementConfigMigration.migrate(options));
        }
    }

    @Test
    void existingIndependentSettingsAndUnrelatedOptionsArePreserved() {
        JsonObject options = JsonParser.parseString("""
                {"model":"air","airFluidMode":"lava","waterFluidMode":"water",
                 "lavaFluidMode":"lava","noFall":true}
                """).getAsJsonObject();
        assertTrue(FluidMovementConfigMigration.migrate(options));
        assertEquals("lava", options.get("airFluidMode").getAsString());
        assertEquals("water", options.get("waterFluidMode").getAsString());
        assertEquals("lava", options.get("lavaFluidMode").getAsString());
        assertTrue(options.get("noFall").getAsBoolean());
    }

    @Test
    void missingLegacyModelLeavesNewDefaultsUntouched() {
        JsonObject options = new JsonObject();
        assertFalse(FluidMovementConfigMigration.migrate(options));
        assertTrue(options.entrySet().isEmpty());
    }

    @Test
    void malformedLegacyModelsFallBackToAir() {
        for (String value : new String[] {"null", "{}", "[]", "true", "123", "\"unknown\""}) {
            JsonObject options = JsonParser.parseString("{\"model\":" + value + "}").getAsJsonObject();
            assertTrue(FluidMovementConfigMigration.migrate(options));
            assertEquals("air", options.get("waterFluidMode").getAsString());
            assertEquals("air", options.get("lavaFluidMode").getAsString());
        }
    }
}
