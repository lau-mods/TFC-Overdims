package net.claustra01.tfcoverdims.api.datagen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.world.feature.tree.TreePlacementConfig;

/**
 * Configuration controlling recipes, loot tables, tags, item sizes, support range, and tree worldgen
 * generated for a {@link net.claustra01.tfcoverdims.api.wood.TfcWoodSet}.
 */
public final class TfcWoodDataOptions {
    private static final TfcWoodDataOptions DEFAULTS = builder().build();
    private static final TfcWoodDataOptions NON_FLAMMABLE = builder().nonFlammable().build();

    private final boolean nonFlammable;
    private final float saplingDropChance;
    private final int supportUp;
    private final int supportDown;
    private final int supportHorizontal;
    @Nullable
    private final String supportPath;
    private final boolean assets;
    @Nullable
    private final TreeWorldgen treeWorldgen;
    private final Set<ResourceLocation> disabledRecipes;

    private TfcWoodDataOptions(Builder builder) {
        this.nonFlammable = builder.nonFlammable;
        this.saplingDropChance = builder.saplingDropChance;
        this.supportUp = builder.supportUp;
        this.supportDown = builder.supportDown;
        this.supportHorizontal = builder.supportHorizontal;
        this.supportPath = builder.supportPath;
        this.assets = builder.assets;
        this.treeWorldgen = builder.treeWorldgen;
        this.disabledRecipes = Collections.unmodifiableSet(new LinkedHashSet<>(builder.disabledRecipes));
    }

    public static TfcWoodDataOptions defaults() {
        return DEFAULTS;
    }

    public static TfcWoodDataOptions nonFlammable() {
        return NON_FLAMMABLE;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean isNonFlammable() {
        return nonFlammable;
    }

    public float saplingDropChance() {
        return saplingDropChance;
    }

    public int supportUp() {
        return supportUp;
    }

    public int supportDown() {
        return supportDown;
    }

    public int supportHorizontal() {
        return supportHorizontal;
    }

    @Nullable
    public String supportPath() {
        return supportPath;
    }

    public boolean assets() {
        return assets;
    }

    @Nullable
    public TreeWorldgen treeWorldgen() {
        return treeWorldgen;
    }

    public Set<ResourceLocation> disabledRecipes() {
        return disabledRecipes;
    }

    public record SupportKey(int up, int down, int horizontal) {}

    public SupportKey supportKey() {
        return new SupportKey(supportUp, supportDown, supportHorizontal);
    }

    public record TreeWorldgen(
        List<ResourceLocation> structures,
        int minTrunkHeight,
        int maxTrunkHeight,
        boolean wideTrunk,
        int placementWidth,
        int placementHeight,
        TreePlacementConfig.GroundType groundType,
        int countPerLayer,
        Either<TagKey<Biome>, ResourceKey<Biome>> biomes,
        List<ResourceKey<PlacedFeature>> removeFeatures,
        @Nullable String removeModifierName
    ) {
        public TreeWorldgen {
            structures = List.copyOf(Objects.requireNonNull(structures, "structures"));
            if (structures.isEmpty()) {
                throw new IllegalArgumentException("structures must not be empty");
            }
            Objects.requireNonNull(groundType, "groundType");
            Objects.requireNonNull(biomes, "biomes");
            removeFeatures = List.copyOf(Objects.requireNonNull(removeFeatures, "removeFeatures"));
        }

        public static Builder builder(TagKey<Biome> biomes) {
            return new Builder(Either.left(Objects.requireNonNull(biomes, "biomes")));
        }

        public static Builder builder(ResourceKey<Biome> biome) {
            return new Builder(Either.right(Objects.requireNonNull(biome, "biome")));
        }

        public static final class Builder {
            private final Either<TagKey<Biome>, ResourceKey<Biome>> biomes;
            private final List<ResourceLocation> structures = new ArrayList<>();
            private final List<ResourceKey<PlacedFeature>> removeFeatures = new ArrayList<>();
            private int minTrunkHeight = 3;
            private int maxTrunkHeight = 5;
            private boolean wideTrunk = false;
            private int placementWidth = 1;
            private int placementHeight = 7;
            private TreePlacementConfig.GroundType groundType = TreePlacementConfig.GroundType.NORMAL;
            private int countPerLayer = 8;
            @Nullable
            private String removeModifierName;

            private Builder(Either<TagKey<Biome>, ResourceKey<Biome>> biomes) {
                this.biomes = biomes;
            }

            public Builder structures(List<ResourceLocation> structures) {
                this.structures.addAll(Objects.requireNonNull(structures, "structures"));
                return this;
            }

            public Builder structures(String namespace, String folder, int count) {
                Objects.requireNonNull(namespace, "namespace");
                Objects.requireNonNull(folder, "folder");
                if (count < 1) throw new IllegalArgumentException("count must be >= 1");
                for (int i = 1; i <= count; i++) {
                    this.structures.add(ResourceLocation.fromNamespaceAndPath(namespace, folder + "/" + i));
                }
                return this;
            }

            public Builder trunkHeight(int min, int max) {
                this.minTrunkHeight = min;
                this.maxTrunkHeight = max;
                return this;
            }

            public Builder wideTrunk(boolean wideTrunk) {
                this.wideTrunk = wideTrunk;
                return this;
            }

            public Builder placement(int width, int height, TreePlacementConfig.GroundType groundType) {
                this.placementWidth = width;
                this.placementHeight = height;
                this.groundType = Objects.requireNonNull(groundType, "groundType");
                return this;
            }

            public Builder countPerLayer(int countPerLayer) {
                this.countPerLayer = countPerLayer;
                return this;
            }

            @SafeVarargs
            public final Builder removeFeatures(ResourceKey<PlacedFeature>... features) {
                Collections.addAll(this.removeFeatures, features);
                return this;
            }

            public Builder removeFeatures(ResourceLocation... featureIds) {
                for (ResourceLocation id : featureIds) {
                    this.removeFeatures.add(ResourceKey.create(Registries.PLACED_FEATURE, Objects.requireNonNull(id, "id")));
                }
                return this;
            }

            public Builder removeModifierName(String removeModifierName) {
                this.removeModifierName = Objects.requireNonNull(removeModifierName, "removeModifierName");
                return this;
            }

            public TreeWorldgen build() {
                return new TreeWorldgen(
                    structures,
                    minTrunkHeight,
                    maxTrunkHeight,
                    wideTrunk,
                    placementWidth,
                    placementHeight,
                    groundType,
                    countPerLayer,
                    biomes,
                    removeFeatures,
                    removeModifierName
                );
            }
        }
    }

    public static final class Builder {
        private boolean nonFlammable = false;
        private float saplingDropChance = 0.013f;
        private int supportUp = 2;
        private int supportDown = 2;
        private int supportHorizontal = 4;
        @Nullable
        private String supportPath;
        private boolean assets = true;
        @Nullable
        private TreeWorldgen treeWorldgen;
        private final Set<ResourceLocation> disabledRecipes = new LinkedHashSet<>();

        private Builder() {}

        public Builder nonFlammable() {
            this.nonFlammable = true;
            return this;
        }

        public Builder nonFlammable(boolean nonFlammable) {
            this.nonFlammable = nonFlammable;
            return this;
        }

        public Builder saplingDropChance(float saplingDropChance) {
            this.saplingDropChance = saplingDropChance;
            return this;
        }

        public Builder supportRange(int up, int down, int horizontal) {
            this.supportUp = up;
            this.supportDown = down;
            this.supportHorizontal = horizontal;
            return this;
        }

        public Builder supportPath(String supportPath) {
            this.supportPath = Objects.requireNonNull(supportPath, "supportPath");
            return this;
        }

        public Builder assets(boolean assets) {
            this.assets = assets;
            return this;
        }

        public Builder treeWorldgen(TreeWorldgen treeWorldgen) {
            this.treeWorldgen = Objects.requireNonNull(treeWorldgen, "treeWorldgen");
            return this;
        }

        public Builder disableRecipes(ResourceLocation... recipeIds) {
            for (ResourceLocation id : recipeIds) {
                this.disabledRecipes.add(Objects.requireNonNull(id, "recipeId"));
            }
            return this;
        }

        public Builder disableVanillaWoodRecipes(String vanillaWoodName, boolean fungusHyphae) {
            Objects.requireNonNull(vanillaWoodName, "vanillaWoodName");
            for (String suffix : List.of(
                "button", "door", "fence", "fence_gate", "hanging_sign",
                "planks", "pressure_plate", "sign", "slab", "stairs", "trapdoor"
            )) {
                this.disabledRecipes.add(ResourceLocation.withDefaultNamespace(vanillaWoodName + "_" + suffix));
            }
            String whole = fungusHyphae ? "hyphae" : "wood";
            this.disabledRecipes.add(ResourceLocation.withDefaultNamespace(vanillaWoodName + "_" + whole));
            this.disabledRecipes.add(ResourceLocation.withDefaultNamespace("stripped_" + vanillaWoodName + "_" + whole));
            return this;
        }

        public TfcWoodDataOptions build() {
            return new TfcWoodDataOptions(this);
        }
    }
}
