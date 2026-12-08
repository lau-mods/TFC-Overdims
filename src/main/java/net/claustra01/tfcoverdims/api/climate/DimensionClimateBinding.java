package net.claustra01.tfcoverdims.api.climate;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.climate.ClimateModel;

/**
 * Associates a dimension key with its TFC {@link ClimateModel} supplier and climate screen title resolver.
 */
public record DimensionClimateBinding(
    ResourceKey<Level> dimension,
    Supplier<? extends ClimateModel> modelSupplier,
    Function<Enum<?>, MutableComponent> displayNameResolver
) {
    public DimensionClimateBinding {
        Objects.requireNonNull(dimension, "dimension");
        Objects.requireNonNull(modelSupplier, "modelSupplier");
        Objects.requireNonNull(displayNameResolver, "displayNameResolver");
    }

    public ClimateModel model() {
        return Objects.requireNonNull(modelSupplier.get(), "modelSupplier returned null");
    }

    public MutableComponent resolveDisplayName(Enum<?> classification) {
        return Objects.requireNonNull(displayNameResolver.apply(classification), "displayNameResolver returned null");
    }

    public static Function<Enum<?>, MutableComponent> defaultDisplayName() {
        return Helpers::translateEnum;
    }

    public static Function<Enum<?>, MutableComponent> translatableDisplayName(String translationKey) {
        Objects.requireNonNull(translationKey, "translationKey");
        return ignored -> Component.translatable(translationKey);
    }
}
