package net.claustra01.tfcoverdims.api.climate;

import net.minecraft.util.Mth;

/**
 * Adjusts a biome's base temperature based on the Y coordinate.
 */
@FunctionalInterface
public interface AltitudeAdjustment {
    AltitudeAdjustment NONE = (baseTemperature, y) -> baseTemperature;

    float apply(float baseTemperature, int y);

    /**
     * Subtracts a linearly clamped offset mapped from {@code [minY, maxY]} to {@code [subtractAtMinY, subtractAtMaxY]}.
     */
    static AltitudeAdjustment clampedOffset(float minY, float maxY, float subtractAtMinY, float subtractAtMaxY) {
        return (baseTemperature, y) -> baseTemperature - Mth.clampedMap(y, minY, maxY, subtractAtMinY, subtractAtMaxY);
    }
}
