package net.claustra01.tfcoverdims.api.datagen;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.jetbrains.annotations.Nullable;

/**
 * Configuration controlling which TFC recipes, loot tables, tags, item sizes, and worldgen data
 * {@link TfcRockData} and {@link TfcDataGenerator} emit for a {@link net.claustra01.tfcoverdims.api.rock.TfcRockSet}.
 */
public final class TfcRockDataOptions {
    private static final TfcRockDataOptions DEFAULTS = builder().build();

    private final EnumSet<CraftingRule> craftingRules;
    private final boolean rawDropsLoose;
    private final boolean reconstructRawWithoutCobble;
    private final boolean collapse;
    private final boolean landslideExistingCobble;
    private final boolean assets;
    @Nullable
    private final LooseRockWorldgen looseRockWorldgen;
    @Nullable
    private final UndersideWorldgen undersideWorldgen;
    private final Set<ResourceLocation> disabledRecipes;

    private TfcRockDataOptions(Builder builder) {
        this.craftingRules = EnumSet.copyOf(builder.craftingRules);
        this.rawDropsLoose = builder.rawDropsLoose;
        this.reconstructRawWithoutCobble = builder.reconstructRawWithoutCobble;
        this.collapse = builder.collapse;
        this.landslideExistingCobble = builder.landslideExistingCobble;
        this.assets = builder.assets;
        this.looseRockWorldgen = builder.looseRockWorldgen;
        this.undersideWorldgen = builder.undersideWorldgen;
        this.disabledRecipes = Collections.unmodifiableSet(new LinkedHashSet<>(builder.disabledRecipes));
    }

    public static TfcRockDataOptions defaults() {
        return DEFAULTS;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean hasRule(CraftingRule rule) {
        return craftingRules.contains(Objects.requireNonNull(rule, "rule"));
    }

    public Set<CraftingRule> craftingRules() {
        return Collections.unmodifiableSet(craftingRules);
    }

    public boolean rawDropsLoose() {
        return rawDropsLoose;
    }

    public boolean reconstructRawWithoutCobble() {
        return reconstructRawWithoutCobble;
    }

    public boolean collapse() {
        return collapse;
    }

    public boolean landslideExistingCobble() {
        return landslideExistingCobble;
    }

    public boolean assets() {
        return assets;
    }

    @Nullable
    public LooseRockWorldgen looseRockWorldgen() {
        return looseRockWorldgen;
    }

    @Nullable
    public UndersideWorldgen undersideWorldgen() {
        return undersideWorldgen;
    }

    public Set<ResourceLocation> disabledRecipes() {
        return disabledRecipes;
    }

    public enum CraftingRule {
        LOOSE_COMPRESSION,
        BRICK_CHISELING,
        BRICKS_MORTAR,
        HARDENED_MORTAR,
        CRACKED_BRICKS_HAMMERING,
        CHISELED_BRICKS_CHISELING,
        SMOOTH_CHISELING,
        BUTTON_AND_PRESSURE_PLATE,
        AQUEDUCT_MORTAR,
        IN_WORLD_CHISEL
    }

    public record LooseRockWorldgen(
        String featureName,
        TagKey<Biome> biomes,
        int rarity,
        int countPerLayer,
        int tries,
        int xzSpread,
        int ySpread
    ) {
        public LooseRockWorldgen {
            Objects.requireNonNull(featureName, "featureName");
            Objects.requireNonNull(biomes, "biomes");
            if (rarity < 1) throw new IllegalArgumentException("rarity must be >= 1");
            if (countPerLayer < 1) throw new IllegalArgumentException("countPerLayer must be >= 1");
            if (tries < 1) throw new IllegalArgumentException("tries must be >= 1");
        }
    }

    public record UndersideWorldgen(
        String featureName,
        Supplier<? extends Feature<NoneFeatureConfiguration>> feature,
        TagKey<Biome> biomes
    ) {
        public UndersideWorldgen {
            Objects.requireNonNull(featureName, "featureName");
            Objects.requireNonNull(feature, "feature");
            Objects.requireNonNull(biomes, "biomes");
        }
    }

    public static final class Builder {
        private final EnumSet<CraftingRule> craftingRules = EnumSet.complementOf(EnumSet.of(CraftingRule.IN_WORLD_CHISEL));
        private boolean rawDropsLoose = true;
        private boolean reconstructRawWithoutCobble = true;
        private boolean collapse = true;
        private boolean landslideExistingCobble = false;
        private boolean assets = true;
        @Nullable
        private LooseRockWorldgen looseRockWorldgen;
        @Nullable
        private UndersideWorldgen undersideWorldgen;
        private final Set<ResourceLocation> disabledRecipes = new LinkedHashSet<>();

        private Builder() {}

        public Builder enableRules(CraftingRule... rules) {
            for (CraftingRule rule : rules) {
                this.craftingRules.add(Objects.requireNonNull(rule, "rule"));
            }
            return this;
        }

        public Builder withoutRules(CraftingRule... rules) {
            for (CraftingRule rule : rules) {
                this.craftingRules.remove(Objects.requireNonNull(rule, "rule"));
            }
            return this;
        }

        public Builder onlyRules(CraftingRule... rules) {
            this.craftingRules.clear();
            return enableRules(rules);
        }

        public Builder inWorldChisel(boolean enabled) {
            if (enabled) {
                this.craftingRules.add(CraftingRule.IN_WORLD_CHISEL);
            } else {
                this.craftingRules.remove(CraftingRule.IN_WORLD_CHISEL);
            }
            return this;
        }

        public Builder rawDropsLoose(boolean rawDropsLoose) {
            this.rawDropsLoose = rawDropsLoose;
            return this;
        }

        public Builder reconstructRawWithoutCobble(boolean reconstructRawWithoutCobble) {
            this.reconstructRawWithoutCobble = reconstructRawWithoutCobble;
            return this;
        }

        public Builder collapse(boolean collapse) {
            this.collapse = collapse;
            return this;
        }

        public Builder landslideExistingCobble(boolean landslideExistingCobble) {
            this.landslideExistingCobble = landslideExistingCobble;
            return this;
        }

        public Builder assets(boolean assets) {
            this.assets = assets;
            return this;
        }

        public Builder looseRockWorldgen(
            String featureName,
            TagKey<Biome> biomes,
            int rarity,
            int countPerLayer
        ) {
            return looseRockWorldgen(featureName, biomes, rarity, countPerLayer, 16, 10, 1);
        }

        public Builder looseRockWorldgen(
            String featureName,
            TagKey<Biome> biomes,
            int rarity,
            int countPerLayer,
            int tries,
            int xzSpread,
            int ySpread
        ) {
            this.looseRockWorldgen = new LooseRockWorldgen(
                featureName, biomes, rarity, countPerLayer, tries, xzSpread, ySpread
            );
            return this;
        }

        public Builder undersideWorldgen(
            String featureName,
            Supplier<? extends Feature<NoneFeatureConfiguration>> feature,
            TagKey<Biome> biomes
        ) {
            this.undersideWorldgen = new UndersideWorldgen(featureName, feature, biomes);
            return this;
        }

        public Builder disableRecipes(ResourceLocation... recipeIds) {
            for (ResourceLocation id : recipeIds) {
                this.disabledRecipes.add(Objects.requireNonNull(id, "recipeId"));
            }
            return this;
        }

        public TfcRockDataOptions build() {
            return new TfcRockDataOptions(this);
        }
    }
}
