package dev.bettermoving.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class FluidMovementConfigMigration {
    private FluidMovementConfigMigration() {
    }

    public static boolean migrate(JsonObject options) {
        JsonElement legacy = options.remove("model");
        if (legacy == null) {
            return false;
        }
        FluidMovementModel model = legacy.isJsonPrimitive() && legacy.getAsJsonPrimitive().isString()
                ? FluidMovementModel.AIR.fromString(legacy.getAsString())
                : FluidMovementModel.AIR;
        if (!options.has("airFluidMode")) {
            options.addProperty("airFluidMode", FluidMovementModel.AIR.getStringValue());
        }
        if (!options.has("waterFluidMode")) {
            options.addProperty("waterFluidMode", model.getStringValue());
        }
        if (!options.has("lavaFluidMode")) {
            options.addProperty("lavaFluidMode", model.getStringValue());
        }
        return true;
    }
}
