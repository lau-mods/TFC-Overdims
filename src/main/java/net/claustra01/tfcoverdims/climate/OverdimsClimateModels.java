package net.claustra01.tfcoverdims.climate;

import java.util.Map;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.util.climate.ClimateModelType;
import net.dries007.tfc.util.climate.ClimateModels;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.climate.AltitudeAdjustment;
import net.claustra01.tfcoverdims.api.climate.DimensionClimateModel;
import net.claustra01.tfcoverdims.api.climate.TfcClimateApi;

public final class OverdimsClimateModels {
    public static final DeferredRegister<ClimateModelType<?>> TYPES =
        DeferredRegister.create(ClimateModels.KEY, TFCOverdims.MOD_ID);

    public static final DeferredHolder<ClimateModelType<?>, ClimateModelType<DimensionClimateModel>> NETHER =
        TfcClimateApi.registerUnitType(TYPES, "nether", () -> OverdimsClimateModels.NETHER_MODEL);
    public static final DeferredHolder<ClimateModelType<?>, ClimateModelType<DimensionClimateModel>> END =
        TfcClimateApi.registerUnitType(TYPES, "end", () -> OverdimsClimateModels.END_MODEL);

    public static final DimensionClimateModel NETHER_MODEL = DimensionClimateModel.builder(NETHER)
        .defaultTemperature(70f)
        .biomeTemperatures(Map.of(
            Biomes.NETHER_WASTES, 70f,
            Biomes.BASALT_DELTAS, 80f,
            Biomes.CRIMSON_FOREST, 60f,
            Biomes.WARPED_FOREST, 60f,
            Biomes.SOUL_SAND_VALLEY, 55f
        ))
        .altitudeAdjustment(AltitudeAdjustment.clampedOffset(32f, 128f, -5f, 5f))
        .defaultRainfall(0f)
        .build();

    public static final DimensionClimateModel END_MODEL = DimensionClimateModel.constant(END, 20f, 0f);

    static {
        TfcClimateApi.registerDimension(Level.NETHER, () -> NETHER_MODEL, "tfcoverdims.climate.nether");
        TfcClimateApi.registerDimension(Level.END, () -> END_MODEL, "tfcoverdims.climate.end");
    }

    private OverdimsClimateModels() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }
}
