package net.claustra01.tfcoverdims.api.climate;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

import net.dries007.tfc.util.climate.ClimateModel;
import net.dries007.tfc.util.climate.ClimateModelType;

/**
 * Configurable, seasonally invariant {@link ClimateModel} for custom dimensions.
 */
public final class DimensionClimateModel implements ClimateModel {
    private final Supplier<? extends ClimateModelType<?>> type;
    private final Map<ResourceKey<Biome>, Float> biomeTemperatures;
    private final float defaultTemperature;
    private final AltitudeAdjustment altitudeAdjustment;
    private final Map<ResourceKey<Biome>, Float> biomeRainfalls;
    private final float defaultRainfall;

    private DimensionClimateModel(Builder builder) {
        this.type = Objects.requireNonNull(builder.type, "type");
        this.biomeTemperatures = Map.copyOf(builder.biomeTemperatures);
        this.defaultTemperature = builder.defaultTemperature;
        this.altitudeAdjustment = Objects.requireNonNull(builder.altitudeAdjustment, "altitudeAdjustment");
        this.biomeRainfalls = Map.copyOf(builder.biomeRainfalls);
        this.defaultRainfall = builder.defaultRainfall;
    }

    public static Builder builder(Supplier<? extends ClimateModelType<?>> type) {
        return new Builder(type);
    }

    public static DimensionClimateModel constant(Supplier<? extends ClimateModelType<?>> type, float temperature, float rainfall) {
        return builder(type)
            .defaultTemperature(temperature)
            .defaultRainfall(rainfall)
            .build();
    }

    @Override
    public ClimateModelType<?> type() {
        return Objects.requireNonNull(type.get(), "ClimateModelType not initialized");
    }

    @Override
    public float getAverageTemperature(LevelReader level, BlockPos pos) {
        float base = biomeTemperatures.isEmpty()
            ? defaultTemperature
            : biomeTemperatures.getOrDefault(level.getBiome(pos).unwrapKey().orElseThrow(), defaultTemperature);
        return altitudeAdjustment.apply(base, pos.getY());
    }

    @Override
    public float getAverageRainfall(LevelReader level, BlockPos pos) {
        return biomeRainfalls.isEmpty()
            ? defaultRainfall
            : biomeRainfalls.getOrDefault(level.getBiome(pos).unwrapKey().orElseThrow(), defaultRainfall);
    }

    @Override
    public boolean supportsRain() {
        return defaultRainfall > 0f || !biomeRainfalls.isEmpty();
    }

    public float defaultTemperature() {
        return defaultTemperature;
    }

    public float defaultRainfall() {
        return defaultRainfall;
    }

    public Map<ResourceKey<Biome>, Float> biomeTemperatures() {
        return biomeTemperatures;
    }

    public Map<ResourceKey<Biome>, Float> biomeRainfalls() {
        return biomeRainfalls;
    }

    public AltitudeAdjustment altitudeAdjustment() {
        return altitudeAdjustment;
    }

    public static final class Builder {
        private final Supplier<? extends ClimateModelType<?>> type;
        private final Map<ResourceKey<Biome>, Float> biomeTemperatures = new HashMap<>();
        private final Map<ResourceKey<Biome>, Float> biomeRainfalls = new HashMap<>();
        private float defaultTemperature = 20f;
        private AltitudeAdjustment altitudeAdjustment = AltitudeAdjustment.NONE;
        private float defaultRainfall = 0f;

        private Builder(Supplier<? extends ClimateModelType<?>> type) {
            this.type = Objects.requireNonNull(type, "type");
        }

        public Builder defaultTemperature(float temperature) {
            this.defaultTemperature = temperature;
            return this;
        }

        public Builder biomeTemperature(ResourceKey<Biome> biome, float temperature) {
            this.biomeTemperatures.put(Objects.requireNonNull(biome, "biome"), temperature);
            return this;
        }

        public Builder biomeTemperatures(Map<ResourceKey<Biome>, Float> temperatures) {
            Objects.requireNonNull(temperatures, "temperatures").forEach(this::biomeTemperature);
            return this;
        }

        public Builder altitudeAdjustment(AltitudeAdjustment adjustment) {
            this.altitudeAdjustment = Objects.requireNonNull(adjustment, "adjustment");
            return this;
        }

        public Builder defaultRainfall(float rainfall) {
            this.defaultRainfall = rainfall;
            return this;
        }

        public Builder biomeRainfall(ResourceKey<Biome> biome, float rainfall) {
            this.biomeRainfalls.put(Objects.requireNonNull(biome, "biome"), rainfall);
            return this;
        }

        public Builder biomeRainfalls(Map<ResourceKey<Biome>, Float> rainfalls) {
            Objects.requireNonNull(rainfalls, "rainfalls").forEach(this::biomeRainfall);
            return this;
        }

        public DimensionClimateModel build() {
            return new DimensionClimateModel(this);
        }
    }
}
