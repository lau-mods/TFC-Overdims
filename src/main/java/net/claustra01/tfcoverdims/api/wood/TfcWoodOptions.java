package net.claustra01.tfcoverdims.api.wood;

import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Behavioral options applied when registering a {@link net.dries007.tfc.util.registry.RegistryWood} via {@link TfcWoodApi}.
 */
public final class TfcWoodOptions {
    private static final TfcWoodOptions DEFAULTS = builder().build();

    @Nullable
    private final Flammability flammability;
    private final Predicate<BlockState> extraSaplingSoil;
    private final Predicate<ServerLevel> bypassSaplingLight;
    private final boolean saplingAllowsSand;
    private final boolean usesDimensionSapling;

    private TfcWoodOptions(Builder builder) {
        this.flammability = builder.flammability;
        this.extraSaplingSoil = builder.extraSaplingSoil;
        this.bypassSaplingLight = builder.bypassSaplingLight;
        this.saplingAllowsSand = builder.saplingAllowsSand;
        this.usesDimensionSapling = builder.hasExtraSoil || builder.hasBypassLight || builder.saplingAllowsSand;
    }

    public static TfcWoodOptions defaults() {
        return DEFAULTS;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Nullable
    public Flammability flammability() {
        return flammability;
    }

    public Predicate<BlockState> extraSaplingSoil() {
        return extraSaplingSoil;
    }

    public Predicate<ServerLevel> bypassSaplingLight() {
        return bypassSaplingLight;
    }

    public boolean saplingAllowsSand() {
        return saplingAllowsSand;
    }

    public boolean usesDimensionSapling() {
        return usesDimensionSapling;
    }

    public record Flammability(int encouragement, int flammability) {}

    public static final class Builder {
        @Nullable
        private Flammability flammability;
        private Predicate<BlockState> extraSaplingSoil = state -> false;
        private Predicate<ServerLevel> bypassSaplingLight = level -> false;
        private boolean saplingAllowsSand;
        private boolean hasExtraSoil;
        private boolean hasBypassLight;

        private Builder() {}

        public Builder flammability(int encouragement, int flammability) {
            this.flammability = new Flammability(encouragement, flammability);
            return this;
        }

        public Builder nonFlammable() {
            return flammability(0, 0);
        }

        public Builder extraSaplingSoil(TagKey<Block> tag) {
            Objects.requireNonNull(tag, "tag");
            return extraSaplingSoil(state -> state.is(tag));
        }

        public Builder extraSaplingSoil(Predicate<BlockState> predicate) {
            Objects.requireNonNull(predicate, "predicate");
            this.extraSaplingSoil = this.hasExtraSoil ? this.extraSaplingSoil.or(predicate) : predicate;
            this.hasExtraSoil = true;
            return this;
        }

        @SafeVarargs
        public final Builder bypassSaplingLightIn(ResourceKey<Level>... dimensions) {
            Set<ResourceKey<Level>> set = Set.of(dimensions);
            return bypassSaplingLightWhen(level -> set.contains(level.dimension()));
        }

        public Builder bypassSaplingLightWhen(Predicate<ServerLevel> predicate) {
            Objects.requireNonNull(predicate, "predicate");
            this.bypassSaplingLight = this.hasBypassLight ? this.bypassSaplingLight.or(predicate) : predicate;
            this.hasBypassLight = true;
            return this;
        }

        public Builder saplingAllowsSand(boolean allowsSand) {
            this.saplingAllowsSand = allowsSand;
            return this;
        }

        public TfcWoodOptions build() {
            return new TfcWoodOptions(this);
        }
    }
}
