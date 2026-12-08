package net.claustra01.tfcoverdims.api.wood;

import java.util.Objects;
import java.util.Optional;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/**
 * Reusable vanilla and TFC metadata bundle for a {@link net.dries007.tfc.util.registry.RegistryWood}.
 */
public record TfcWoodMetadata(
    String modId,
    String serializedName,
    TreeGrower tree,
    BlockSetType blockSet,
    WoodType woodType
) {
    public TfcWoodMetadata {
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(serializedName, "serializedName");
        Objects.requireNonNull(tree, "tree");
        Objects.requireNonNull(blockSet, "blockSet");
        Objects.requireNonNull(woodType, "woodType");
    }

    public static TfcWoodMetadata of(String modId, String serializedName) {
        return of(
            modId,
            serializedName,
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(modId, "tree/" + serializedName))
        );
    }

    public static TfcWoodMetadata of(
        String modId,
        String serializedName,
        ResourceKey<ConfiguredFeature<?, ?>> treeFeature
    ) {
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(serializedName, "serializedName");
        Objects.requireNonNull(treeFeature, "treeFeature");
        String key = modId + ":" + serializedName;
        TreeGrower tree = new TreeGrower(key, Optional.empty(), Optional.of(treeFeature), Optional.empty());
        BlockSetType blockSet = new BlockSetType(key);
        WoodType woodType = new WoodType(key, blockSet);
        return new TfcWoodMetadata(modId, serializedName, tree, blockSet, woodType);
    }

    public void registerTypes() {
        BlockSetType.register(blockSet);
        WoodType.register(woodType);
    }
}
