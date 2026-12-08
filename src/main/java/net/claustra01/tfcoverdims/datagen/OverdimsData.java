package net.claustra01.tfcoverdims.datagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import net.dries007.tfc.world.feature.tree.TreePlacementConfig;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.datagen.TfcDataGenerator;
import net.claustra01.tfcoverdims.api.datagen.TfcRockDataOptions;
import net.claustra01.tfcoverdims.api.datagen.TfcRockDataOptions.CraftingRule;
import net.claustra01.tfcoverdims.api.datagen.TfcWoodDataOptions;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;
import net.claustra01.tfcoverdims.common.wood.OverdimsWood;
import net.claustra01.tfcoverdims.common.wood.OverdimsWoodBlocks;
import net.claustra01.tfcoverdims.worldgen.OverdimsFeatures;

public final class OverdimsData {
    private static final TagKey<Biome> IS_NETHER = TagKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("is_nether"));
    private static final TagKey<Biome> IS_END = TagKey.create(Registries.BIOME, ResourceLocation.withDefaultNamespace("is_end"));

    private OverdimsData() {}

    public static void gather(GatherDataEvent event) {
        TfcDataGenerator generator = TfcDataGenerator.forMod(TFCOverdims.MOD_ID)
            .rock(OverdimsRocks.NETHERRACK, TfcRockDataOptions.builder()
                .onlyRules(CraftingRule.LOOSE_COMPRESSION, CraftingRule.BRICK_CHISELING,
                    CraftingRule.BRICKS_MORTAR, CraftingRule.HARDENED_MORTAR)
                .looseRockWorldgen("loose_netherrack", IS_NETHER, 3, 5)
                .undersideWorldgen("harden_nether_ceiling", OverdimsFeatures.HARDEN_NETHER_CEILING, IS_NETHER)
                .build())
            .rock(OverdimsRocks.BLACKSTONE, TfcRockDataOptions.builder()
                .onlyRules(CraftingRule.LOOSE_COMPRESSION, CraftingRule.BRICK_CHISELING,
                    CraftingRule.BRICKS_MORTAR, CraftingRule.CRACKED_BRICKS_HAMMERING,
                    CraftingRule.BUTTON_AND_PRESSURE_PLATE)
                .looseRockWorldgen("loose_blackstone", IS_NETHER, 3, 2)
                .build())
            .rock(OverdimsRocks.END_STONE, TfcRockDataOptions.builder()
                .onlyRules(CraftingRule.LOOSE_COMPRESSION, CraftingRule.BRICK_CHISELING,
                    CraftingRule.BRICKS_MORTAR, CraftingRule.HARDENED_MORTAR)
                .looseRockWorldgen("loose_end_stone", IS_END, 3, 5)
                .undersideWorldgen("harden_end_underside", OverdimsFeatures.HARDEN_END_UNDERSIDE, IS_END)
                .build())
            .disableRecipes(
                ResourceLocation.withDefaultNamespace("nether_brick"),
                ResourceLocation.withDefaultNamespace("nether_bricks"),
                ResourceLocation.withDefaultNamespace("polished_blackstone_bricks"),
                ResourceLocation.withDefaultNamespace("polished_blackstone_bricks_from_blackstone_stonecutting"),
                ResourceLocation.withDefaultNamespace("polished_blackstone_bricks_from_polished_blackstone_stonecutting"),
                ResourceLocation.withDefaultNamespace("cracked_polished_blackstone_bricks"),
                ResourceLocation.withDefaultNamespace("polished_blackstone_button"),
                ResourceLocation.withDefaultNamespace("polished_blackstone_pressure_plate"),
                ResourceLocation.withDefaultNamespace("end_stone_bricks"),
                ResourceLocation.withDefaultNamespace("end_stone_bricks_from_end_stone_stonecutting")
            );

        for (OverdimsWood wood : OverdimsWood.values()) {
            generator.wood(OverdimsWoodBlocks.SETS.get(wood), woodOptions(wood));
        }

        generator.register(event);
    }

    private static TfcWoodDataOptions woodOptions(OverdimsWood wood) {
        boolean crimson = wood == OverdimsWood.CRIMSON;
        ResourceLocation fungi = ResourceLocation.withDefaultNamespace(crimson ? "crimson_fungi" : "warped_fungi");
        TfcWoodDataOptions.TreeWorldgen tree = TfcWoodDataOptions.TreeWorldgen.builder(
                crimson ? Biomes.CRIMSON_FOREST : Biomes.WARPED_FOREST
            )
            .structures(TFCOverdims.MOD_ID, crimson ? "crimson" : "warped", crimson ? 16 : 17)
            .trunkHeight(3, 5)
            .placement(1, crimson ? 7 : 5, TreePlacementConfig.GroundType.NORMAL)
            .countPerLayer(8)
            .removeFeatures(fungi)
            .removeModifierName("remove_" + (crimson ? "crimson" : "warped") + "_fungi")
            .build();
        return TfcWoodDataOptions.builder()
            .nonFlammable()
            .supportPath("nether_support_beams")
            .treeWorldgen(tree)
            .disableVanillaWoodRecipes(wood.getSerializedName(), true)
            .build();
    }
}
