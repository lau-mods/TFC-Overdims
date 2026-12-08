package net.claustra01.tfcoverdims.api.climate;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.climate.ClimateModel;
import net.dries007.tfc.util.climate.ClimateModelType;
import net.dries007.tfc.util.events.SelectClimateModelEvent;

/**
 * Public entry point for registering dimension climate models and TFC ClimateScreen labels.
 */
public final class TfcClimateApi {
    private static final Map<ResourceKey<Level>, DimensionClimateBinding> BINDINGS = new ConcurrentHashMap<>();

    private TfcClimateApi() {}

    public static <T extends ClimateModel> DeferredHolder<ClimateModelType<?>, ClimateModelType<T>> registerUnitType(
        DeferredRegister<ClimateModelType<?>> register,
        String name,
        Supplier<T> instanceSupplier
    ) {
        Objects.requireNonNull(register, "register");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(instanceSupplier, "instanceSupplier");
        return register.register(name, () -> new ClimateModelType<>(StreamCodec.unit(instanceSupplier.get())));
    }

    public static DimensionClimateBinding registerDimension(DimensionClimateBinding binding) {
        Objects.requireNonNull(binding, "binding");
        DimensionClimateBinding previous = BINDINGS.putIfAbsent(binding.dimension(), binding);
        if (previous != null) {
            throw new IllegalArgumentException("Climate binding already registered for dimension " + binding.dimension().location());
        }
        return binding;
    }

    public static DimensionClimateBinding registerDimension(
        ResourceKey<Level> dimension,
        Supplier<? extends ClimateModel> modelSupplier
    ) {
        return registerDimension(new DimensionClimateBinding(dimension, modelSupplier, DimensionClimateBinding.defaultDisplayName()));
    }

    public static DimensionClimateBinding registerDimension(
        ResourceKey<Level> dimension,
        Supplier<? extends ClimateModel> modelSupplier,
        String translationKey
    ) {
        return registerDimension(new DimensionClimateBinding(
            dimension,
            modelSupplier,
            DimensionClimateBinding.translatableDisplayName(translationKey)
        ));
    }

    public static DimensionClimateBinding registerDimension(
        ResourceKey<Level> dimension,
        Supplier<? extends ClimateModel> modelSupplier,
        Function<Enum<?>, MutableComponent> displayNameResolver
    ) {
        return registerDimension(new DimensionClimateBinding(dimension, modelSupplier, displayNameResolver));
    }

    public static Optional<DimensionClimateBinding> unregisterDimension(ResourceKey<Level> dimension) {
        Objects.requireNonNull(dimension, "dimension");
        return Optional.ofNullable(BINDINGS.remove(dimension));
    }

    public static Optional<DimensionClimateBinding> getBinding(ResourceKey<Level> dimension) {
        Objects.requireNonNull(dimension, "dimension");
        return Optional.ofNullable(BINDINGS.get(dimension));
    }

    public static Map<ResourceKey<Level>, DimensionClimateBinding> bindings() {
        return Map.copyOf(BINDINGS);
    }

    public static void applyClimateModel(SelectClimateModelEvent event) {
        DimensionClimateBinding binding = BINDINGS.get(event.level().dimension());
        if (binding != null) {
            event.setModel(binding.model());
        }
    }

    public static MutableComponent resolveDisplayName(ResourceKey<Level> dimension, Enum<?> classification) {
        DimensionClimateBinding binding = BINDINGS.get(dimension);
        return binding != null ? binding.resolveDisplayName(classification) : Helpers.translateEnum(classification);
    }
}
