package net.claustra01.tfcoverdims.api.datagen;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.TFCBlockStateProperties;
import net.dries007.tfc.common.blocks.devices.SluiceBlock;
import net.dries007.tfc.common.blocks.wood.BranchDirection;
import net.dries007.tfc.common.blocks.wood.FallenLeavesBlock;
import net.dries007.tfc.common.blocks.wood.LogBlock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.size.ItemSizeDefinition;
import net.dries007.tfc.common.component.size.Size;
import net.dries007.tfc.common.component.size.Weight;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.recipes.AdvancedShapedRecipe;
import net.dries007.tfc.common.recipes.AdvancedShapelessRecipe;
import net.dries007.tfc.common.recipes.ingredients.BlockIngredient;
import net.dries007.tfc.common.recipes.outputs.DamageCraftingRemainderModifier;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.dries007.tfc.util.data.Support;
import net.dries007.tfc.util.loot.ApplyStackSizeFunction;
import net.dries007.tfc.world.feature.TFCFeatures;
import net.dries007.tfc.world.feature.tree.RandomTreeConfig;
import net.dries007.tfc.world.feature.tree.TreePlacementConfig;
import net.dries007.tfc.world.feature.tree.TrunkConfig;

import net.claustra01.tfcoverdims.api.wood.TfcWoodSet;

/**
 * Composable data generation helpers for {@link TfcWoodSet} definitions matching TFC's standard wood integration.
 */
public final class TfcWoodData {
    private static final TagKey<Item> STEEL_INGOTS =
        ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"));

    private static final List<Wood.BlockType> ITEM_SIZE_SMALL_LIGHT_TYPES = List.of(
        Wood.BlockType.AXLE,
        Wood.BlockType.BARREL,
        Wood.BlockType.BLADED_AXLE,
        Wood.BlockType.BOOKSHELF,
        Wood.BlockType.BUTTON,
        Wood.BlockType.CLUTCH,
        Wood.BlockType.CRATE,
        Wood.BlockType.ENCASED_AXLE,
        Wood.BlockType.FALLEN_LEAVES,
        Wood.BlockType.FENCE,
        Wood.BlockType.FENCE_GATE,
        Wood.BlockType.GEAR_BOX,
        Wood.BlockType.LEAVES,
        Wood.BlockType.LECTERN,
        Wood.BlockType.LOG_FENCE,
        Wood.BlockType.PLANKS,
        Wood.BlockType.PRESSURE_PLATE,
        Wood.BlockType.SAPLING,
        Wood.BlockType.SHELF,
        Wood.BlockType.WORKBENCH
    );

    private static final List<Wood.BlockType> NON_FLAMMABLE_LOG_SIZE_TYPES = List.of(
        Wood.BlockType.LOG,
        Wood.BlockType.STRIPPED_LOG,
        Wood.BlockType.WOOD,
        Wood.BlockType.STRIPPED_WOOD
    );

    private TfcWoodData() {}

    public static TagKey<Item> logsItemTag(TfcWoodSet<?> wood) {
        Objects.requireNonNull(wood, "wood");
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath(
            wood.id().getNamespace(),
            wood.wood().getSerializedName() + "_logs"
        ));
    }

    public static void buildRecipes(TfcWoodSet<?> wood, TfcWoodDataOptions options, RecipeOutput output) {
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");

        String ns = wood.id().getNamespace();
        String name = wood.wood().getSerializedName();
        Ingredient lumber = Ingredient.of(wood.lumber().get());
        Ingredient planks = Ingredient.of(wood.block(Wood.BlockType.PLANKS).get());
        Ingredient slab = Ingredient.of(wood.block(Wood.BlockType.SLAB).get());
        Ingredient stairs = Ingredient.of(wood.block(Wood.BlockType.STAIRS).get());
        Ingredient log = Ingredient.of(wood.block(Wood.BlockType.LOG).get());
        Ingredient strippedLog = Ingredient.of(wood.block(Wood.BlockType.STRIPPED_LOG).get());
        Ingredient logsTag = Ingredient.of(logsItemTag(wood));
        Ingredient axle = Ingredient.of(wood.block(Wood.BlockType.AXLE).get());
        Ingredient chest = Ingredient.of(wood.block(Wood.BlockType.CHEST).get());
        Ingredient bookshelf = Ingredient.of(wood.block(Wood.BlockType.BOOKSHELF).get());
        Ingredient saw = Ingredient.of(TFCTags.Items.TOOLS_SAW);
        Ingredient woodenRods = Ingredient.of(Tags.Items.RODS_WOODEN);
        Ingredient glue = Ingredient.of(TFCItems.GLUE.get());
        Ingredient brassMechanisms = Ingredient.of(TFCItems.BRASS_MECHANISMS.get());

        // Lumber sawing
        sawShapeless(output, woodRecipeId(ns, "lumber", name + "_from_logs"), wood.lumber().get(), 8, saw, logsTag);
        sawShapeless(output, woodRecipeId(ns, "lumber", name + "_from_planks"), wood.lumber().get(), 4, saw, planks);
        sawShapeless(output, woodRecipeId(ns, "lumber", name + "_from_slabs"), wood.lumber().get(), 2, saw, slab);
        sawShapeless(output, woodRecipeId(ns, "lumber", name + "_from_stairs"), wood.lumber().get(), 3, saw, stairs);

        // Support sawing (advanced shaped)
        acceptRecipe(output, woodRecipeId(ns, "support", name), new AdvancedShapedRecipe(
            ShapedRecipePattern.of(Map.of('L', logsTag, 'S', saw), "LS", "L "),
            true,
            ItemStackProvider.of(wood.support().get(), 8),
            Optional.of(ItemStackProvider.of(DamageCraftingRemainderModifier.INSTANCE)),
            0,
            1
        ));

        // Basic wood blocks
        shaped(output, woodRecipeId(ns, "planks", name), wood.block(Wood.BlockType.PLANKS).get(), 1,
            Map.of('X', lumber), "XX", "XX");
        shaped(output, woodRecipeId(ns, "planks", name + "_slab"), wood.block(Wood.BlockType.SLAB).get(), 6,
            Map.of('#', planks), "###");
        shaped(output, woodRecipeId(ns, "planks", name + "_stairs"), wood.block(Wood.BlockType.STAIRS).get(), 8,
            Map.of('#', planks), "#  ", "## ", "###");
        shaped(output, woodRecipeId(ns, "wood", name), wood.block(Wood.BlockType.WOOD).get(), 3,
            Map.of('X', log), "XX", "XX");

        shapeless(output, woodRecipeId(ns, "button", name), wood.block(Wood.BlockType.BUTTON).get(), 1, planks);
        shaped(output, woodRecipeId(ns, "pressure_plate", name), wood.block(Wood.BlockType.PRESSURE_PLATE).get(), 1,
            Map.of('L', lumber), "LL");
        shaped(output, woodRecipeId(ns, "door", name), wood.block(Wood.BlockType.DOOR).get(), 1,
            Map.of('L', lumber), "LL", "LL", "LL");
        shaped(output, woodRecipeId(ns, "trapdoor", name), wood.block(Wood.BlockType.TRAPDOOR).get(), 2,
            Map.of('L', lumber), "LLL", "LLL");
        shaped(output, woodRecipeId(ns, "fence", name), wood.block(Wood.BlockType.FENCE).get(), 8,
            Map.of('L', lumber, 'P', planks), "PLP", "PLP");
        shaped(output, woodRecipeId(ns, "log_fence", name), wood.block(Wood.BlockType.LOG_FENCE).get(), 8,
            Map.of('L', lumber, 'P', log), "PLP", "PLP");
        shaped(output, woodRecipeId(ns, "fence_gate", name), wood.block(Wood.BlockType.FENCE_GATE).get(), 2,
            Map.of('L', lumber, 'P', planks), "LPL", "LPL");
        shaped(output, woodRecipeId(ns, "sign", name), wood.sign().get(), 3,
            Map.of('L', lumber, 'S', woodenRods), "LLL", "LLL", " S ");

        // Storage, stations, and furniture
        shaped(output, woodRecipeId(ns, "chest", name), wood.block(Wood.BlockType.CHEST).get(), 1,
            Map.of('L', lumber), "LLL", "L L", "LLL");
        shapeless(output, woodRecipeId(ns, "trapped_chest", name), wood.block(Wood.BlockType.TRAPPED_CHEST).get(), 1,
            chest, Ingredient.of(Items.TRIPWIRE_HOOK));
        shaped(output, woodRecipeId(ns, "barrel", name), wood.block(Wood.BlockType.BARREL).get(), 1,
            Map.of('L', lumber), "L L", "L L", "LLL");
        shaped(output, woodRecipeId(ns, "bookshelf", name), wood.block(Wood.BlockType.BOOKSHELF).get(), 1,
            Map.of('L', lumber, 'S', woodenRods), "LLL", "SSS", "LLL");
        shaped(output, woodRecipeId(ns, "lectern", name), wood.block(Wood.BlockType.LECTERN).get(), 1,
            Map.of('B', bookshelf, 'L', lumber), "LLL", " B ", " L ");
        shaped(output, woodRecipeId(ns, "workbench", name), wood.block(Wood.BlockType.WORKBENCH).get(), 1,
            Map.of('X', planks), "XX", "XX");
        shaped(output, woodRecipeId(ns, "tool_rack", name), wood.block(Wood.BlockType.TOOL_RACK).get(), 1,
            Map.of('L', lumber), "LLL", "   ", "LLL");
        shaped(output, woodRecipeId(ns, "loom", name), wood.block(Wood.BlockType.LOOM).get(), 1,
            Map.of('L', lumber, 'S', woodenRods), "LLL", "LSL", "L L");
        shaped(output, woodRecipeId(ns, "sluice", name), wood.block(Wood.BlockType.SLUICE).get(), 1,
            Map.of('L', lumber, 'S', woodenRods), "  S", " SL", "SLL");
        shaped(output, woodRecipeId(ns, "scribing_table", name), wood.block(Wood.BlockType.SCRIBING_TABLE).get(), 1,
            Map.of(
                'D', Ingredient.of(Tags.Items.DYES_BLACK),
                'F', Ingredient.of(Tags.Items.FEATHERS),
                'S', slab,
                'W', planks
            ),
            "F D", "SSS", "W W");
        shaped(output, woodRecipeId(ns, "sewing_table", name), wood.block(Wood.BlockType.SEWING_TABLE).get(), 1,
            Map.of(
                'G', log,
                'L', Ingredient.of(Tags.Items.LEATHERS),
                'P', planks,
                'S', Ingredient.of(Tags.Items.TOOLS_SHEAR)
            ),
            " LS", "PPP", "G G");
        shaped(output, woodRecipeId(ns, "shelf", name), wood.block(Wood.BlockType.SHELF).get(), 2,
            Map.of('L', lumber, 'P', planks, 'S', woodenRods), "PPP", "L L", "S S");
        shaped(output, woodRecipeId(ns, "crate", name), wood.block(Wood.BlockType.CRATE).get(), 1,
            Map.of('L', lumber, 'S', strippedLog), "SLS", "L L", "SLS");

        // Mechanical power blocks
        shaped(output, woodRecipeId(ns, "axle", name), wood.block(Wood.BlockType.AXLE).get(), 4,
            Map.of('G', glue, 'W', strippedLog), "WGW");
        shapeless(output, woodRecipeId(ns, "bladed_axle", name), wood.block(Wood.BlockType.BLADED_AXLE).get(), 1,
            axle, Ingredient.of(STEEL_INGOTS));
        shaped(output, woodRecipeId(ns, "encased_axle", name), wood.block(Wood.BlockType.ENCASED_AXLE).get(), 4,
            Map.of('A', axle, 'L', lumber, 'S', strippedLog), " S ", "LAL", " S ");
        shaped(output, woodRecipeId(ns, "clutch", name), wood.block(Wood.BlockType.CLUTCH).get(), 2,
            Map.of(
                'A', axle,
                'L', lumber,
                'M', brassMechanisms,
                'R', Ingredient.of(Tags.Items.DUSTS_REDSTONE),
                'S', strippedLog
            ),
            "LSL", "MAR", "LSL");
        shaped(output, woodRecipeId(ns, "gear_box", name), wood.block(Wood.BlockType.GEAR_BOX).get(), 2,
            Map.of('L', lumber, 'M', brassMechanisms), " L ", "LML", " L ");
        shaped(output, woodRecipeId(ns, "water_wheel", name), wood.block(Wood.BlockType.WATER_WHEEL).get(), 1,
            Map.of('A', axle, 'L', lumber, 'P', planks), "LPL", "PAP", "LPL");
    }

    public static void addBlockLoot(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        HolderLookup.Provider registries,
        BiConsumer<Block, LootTable.Builder> output
    ) {
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(registries, "registries");
        Objects.requireNonNull(output, "output");

        var silkTouch = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        LootItemCondition.Builder shearsOrSilkTouch = AnyOfCondition.anyOf(
            MatchTool.toolMatches(ItemPredicate.Builder.item().of(Tags.Items.TOOLS_SHEAR)),
            MatchTool.toolMatches(ItemPredicate.Builder.item().withSubPredicate(
                ItemSubPredicates.ENCHANTMENTS,
                ItemEnchantmentsPredicate.enchantments(List.of(
                    new EnchantmentPredicate(silkTouch, MinMaxBounds.Ints.atLeast(1))
                ))
            ))
        );

        Block log = wood.block(Wood.BlockType.LOG).get();
        Block strippedLog = wood.block(Wood.BlockType.STRIPPED_LOG).get();
        Block sapling = wood.block(Wood.BlockType.SAPLING).get();
        Block axle = wood.block(Wood.BlockType.AXLE).get();
        Item supportItem = wood.support().get();
        Item signItem = wood.sign().get();

        for (Wood.BlockType type : Wood.BlockType.values()) {
            Block block = wood.block(type).get();
            LootTable.Builder table = switch (type) {
                case BARREL -> LootTable.lootTable().withPool(LootPool.lootPool().name("loot_pool")
                    .setRolls(ConstantValue.exactly(1))
                    .add(AlternativesEntry.alternatives(
                        LootItem.lootTableItem(block)
                            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                                StatePropertiesPredicate.Builder.properties().hasProperty(TFCBlockStateProperties.SEALED, true)))
                            .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                .include(DataComponents.CUSTOM_NAME)
                                .include(TFCComponents.BARREL.get()))
                            .apply(() -> new ApplyStackSizeFunction(List.of())),
                        LootItem.lootTableItem(block)
                    ))
                    .when(ExplosionCondition.survivesExplosion()));
                case DOOR -> LootTable.lootTable().withPool(LootPool.lootPool().name("loot_pool")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(block)
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                            StatePropertiesPredicate.Builder.properties().hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER))))
                    .when(ExplosionCondition.survivesExplosion()));
                case SLUICE -> LootTable.lootTable().withPool(LootPool.lootPool().name("loot_pool")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(block)
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                            StatePropertiesPredicate.Builder.properties().hasProperty(SluiceBlock.UPPER, true))))
                    .when(ExplosionCondition.survivesExplosion()));
                case SLAB -> LootTable.lootTable().withPool(LootPool.lootPool().name("loot_pool")
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(block)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2), false).when(
                            LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                                StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)))))
                    .when(ExplosionCondition.survivesExplosion()));
                case FALLEN_LEAVES -> fallenLeavesLoot(block);
                case LEAVES -> leavesLoot(block, sapling, shearsOrSilkTouch, options.saplingDropChance());
                case LOG, STRIPPED_LOG -> logOrStrippedLogLoot(block);
                case WOOD -> naturalOrBranchLogLoot(block, log);
                case STRIPPED_WOOD -> naturalOrBranchLogLoot(block, strippedLog);
                case POTTED_SAPLING -> LootTable.lootTable()
                    .withPool(simplePool(sapling))
                    .withPool(simplePool(Blocks.FLOWER_POT));
                case VERTICAL_SUPPORT, HORIZONTAL_SUPPORT -> singleDropTable(supportItem);
                case SIGN, WALL_SIGN -> singleDropTable(signItem);
                case WINDMILL -> singleDropTable(axle);
                default -> singleDropTable(block);
            };
            output.accept(block, table);
        }
    }

    public static void addBlockTags(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        Function<TagKey<Block>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block>> tag
    ) {
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(tag, "tag");

        Block log = wood.block(Wood.BlockType.LOG).get();
        Block strippedLog = wood.block(Wood.BlockType.STRIPPED_LOG).get();
        Block woodBlock = wood.block(Wood.BlockType.WOOD).get();
        Block strippedWood = wood.block(Wood.BlockType.STRIPPED_WOOD).get();
        Block planks = wood.block(Wood.BlockType.PLANKS).get();
        Block leaves = wood.block(Wood.BlockType.LEAVES).get();
        Block sapling = wood.block(Wood.BlockType.SAPLING).get();
        Block fallenLeaves = wood.block(Wood.BlockType.FALLEN_LEAVES).get();
        Block door = wood.block(Wood.BlockType.DOOR).get();
        Block trapdoor = wood.block(Wood.BlockType.TRAPDOOR).get();
        Block fence = wood.block(Wood.BlockType.FENCE).get();
        Block logFence = wood.block(Wood.BlockType.LOG_FENCE).get();
        Block fenceGate = wood.block(Wood.BlockType.FENCE_GATE).get();
        Block button = wood.block(Wood.BlockType.BUTTON).get();
        Block pressurePlate = wood.block(Wood.BlockType.PRESSURE_PLATE).get();
        Block slab = wood.block(Wood.BlockType.SLAB).get();
        Block stairs = wood.block(Wood.BlockType.STAIRS).get();
        Block sign = wood.block(Wood.BlockType.SIGN).get();
        Block wallSign = wood.block(Wood.BlockType.WALL_SIGN).get();
        Block twig = wood.block(Wood.BlockType.TWIG).get();
        Block verticalSupport = wood.block(Wood.BlockType.VERTICAL_SUPPORT).get();
        Block horizontalSupport = wood.block(Wood.BlockType.HORIZONTAL_SUPPORT).get();
        Block workbench = wood.block(Wood.BlockType.WORKBENCH).get();
        Block chest = wood.block(Wood.BlockType.CHEST).get();
        Block trappedChest = wood.block(Wood.BlockType.TRAPPED_CHEST).get();
        Block barrel = wood.block(Wood.BlockType.BARREL).get();

        tag.apply(BlockTags.LOGS).add(log, woodBlock, strippedLog, strippedWood);
        if (!options.isNonFlammable()) {
            tag.apply(BlockTags.LOGS_THAT_BURN).add(log, woodBlock, strippedLog, strippedWood);
        }
        tag.apply(BlockTags.LEAVES).add(leaves);
        tag.apply(BlockTags.PLANKS).add(planks);
        tag.apply(BlockTags.SAPLINGS).add(sapling);
        tag.apply(BlockTags.SLABS).add(slab);
        tag.apply(BlockTags.WOODEN_SLABS).add(slab);
        tag.apply(BlockTags.STAIRS).add(stairs);
        tag.apply(BlockTags.WOODEN_STAIRS).add(stairs);
        tag.apply(BlockTags.WOODEN_BUTTONS).add(button);
        tag.apply(BlockTags.WOODEN_DOORS).add(door);
        tag.apply(BlockTags.WOODEN_FENCES).add(fence, logFence);
        tag.apply(BlockTags.WOODEN_PRESSURE_PLATES).add(pressurePlate);
        tag.apply(BlockTags.WOODEN_TRAPDOORS).add(trapdoor);
        tag.apply(BlockTags.FENCE_GATES).add(fenceGate);
        tag.apply(BlockTags.STANDING_SIGNS).add(sign);
        tag.apply(BlockTags.WALL_SIGNS).add(wallSign);

        tag.apply(Tags.Blocks.FENCE_GATES_WOODEN).add(fenceGate);
        tag.apply(Tags.Blocks.CHESTS_WOODEN).add(chest, trappedChest);
        tag.apply(Tags.Blocks.CHESTS_TRAPPED).add(trappedChest);

        tag.apply(TFCTags.Blocks.SUPPORT_BEAMS).add(verticalSupport, horizontalSupport);
        tag.apply(TFCTags.Blocks.FALLEN_LEAVES).add(fallenLeaves);
        tag.apply(TFCTags.Blocks.WORKBENCHES).add(workbench);
        tag.apply(TFCTags.Blocks.CLOCK_READABLE).add(barrel);
        tag.apply(TFCTags.Blocks.CAN_BE_SNOW_PILED).add(twig);

        var hoe = tag.apply(BlockTags.MINEABLE_WITH_HOE);
        hoe.add(leaves, fallenLeaves, sapling);
        var axe = tag.apply(BlockTags.MINEABLE_WITH_AXE);
        for (Wood.BlockType type : Wood.BlockType.values()) {
            if (type != Wood.BlockType.LEAVES
                && type != Wood.BlockType.FALLEN_LEAVES
                && type != Wood.BlockType.SAPLING
                && type != Wood.BlockType.POTTED_SAPLING) {
                axe.add(wood.block(type).get());
            }
        }
    }

    public static void addItemTags(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        Function<TagKey<Item>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item>> tag
    ) {
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(tag, "tag");

        Item log = item(wood, Wood.BlockType.LOG);
        Item strippedLog = item(wood, Wood.BlockType.STRIPPED_LOG);
        Item woodBlock = item(wood, Wood.BlockType.WOOD);
        Item strippedWood = item(wood, Wood.BlockType.STRIPPED_WOOD);
        Item planks = item(wood, Wood.BlockType.PLANKS);
        Item leaves = item(wood, Wood.BlockType.LEAVES);
        Item sapling = item(wood, Wood.BlockType.SAPLING);
        Item fallenLeaves = item(wood, Wood.BlockType.FALLEN_LEAVES);
        Item door = item(wood, Wood.BlockType.DOOR);
        Item trapdoor = item(wood, Wood.BlockType.TRAPDOOR);
        Item fence = item(wood, Wood.BlockType.FENCE);
        Item logFence = item(wood, Wood.BlockType.LOG_FENCE);
        Item fenceGate = item(wood, Wood.BlockType.FENCE_GATE);
        Item button = item(wood, Wood.BlockType.BUTTON);
        Item pressurePlate = item(wood, Wood.BlockType.PRESSURE_PLATE);
        Item slab = item(wood, Wood.BlockType.SLAB);
        Item stairs = item(wood, Wood.BlockType.STAIRS);
        Item twig = item(wood, Wood.BlockType.TWIG);
        Item workbench = item(wood, Wood.BlockType.WORKBENCH);
        Item chest = item(wood, Wood.BlockType.CHEST);
        Item trappedChest = item(wood, Wood.BlockType.TRAPPED_CHEST);
        Item loom = item(wood, Wood.BlockType.LOOM);
        Item sluice = item(wood, Wood.BlockType.SLUICE);
        Item barrel = item(wood, Wood.BlockType.BARREL);
        Item toolRack = item(wood, Wood.BlockType.TOOL_RACK);
        Item scribingTable = item(wood, Wood.BlockType.SCRIBING_TABLE);
        Item sewingTable = item(wood, Wood.BlockType.SEWING_TABLE);
        Item axle = item(wood, Wood.BlockType.AXLE);
        Item clutch = item(wood, Wood.BlockType.CLUTCH);
        Item gearBox = item(wood, Wood.BlockType.GEAR_BOX);
        Item waterWheel = item(wood, Wood.BlockType.WATER_WHEEL);
        Item lumber = wood.lumber().get();
        Item support = wood.support().get();
        Item sign = wood.sign().get();

        tag.apply(logsItemTag(wood)).add(log, strippedLog, woodBlock, strippedWood);
        if (options.isNonFlammable()) {
            var nonFlammable = tag.apply(ItemTags.NON_FLAMMABLE_WOOD);
            wood.blockItems().values().forEach(holder -> nonFlammable.add(holder.get()));
            nonFlammable.add(lumber, support, sign);
        } else {
            tag.apply(ItemTags.LOGS).add(log, woodBlock, strippedLog, strippedWood);
            tag.apply(ItemTags.LOGS_THAT_BURN).add(log, woodBlock, strippedLog, strippedWood);
            tag.apply(ItemTags.LEAVES).add(leaves);
            tag.apply(TFCTags.Items.FALLEN_LEAVES).add(fallenLeaves);
            tag.apply(TFCTags.Items.LOG_PILE_LOGS).add(log, woodBlock, strippedLog, strippedWood);
        }

        tag.apply(ItemTags.PLANKS).add(planks);
        tag.apply(ItemTags.SAPLINGS).add(sapling);
        tag.apply(ItemTags.SLABS).add(slab);
        tag.apply(ItemTags.WOODEN_SLABS).add(slab);
        tag.apply(ItemTags.STAIRS).add(stairs);
        tag.apply(ItemTags.WOODEN_STAIRS).add(stairs);
        tag.apply(ItemTags.WOODEN_BUTTONS).add(button);
        tag.apply(ItemTags.WOODEN_DOORS).add(door);
        tag.apply(ItemTags.WOODEN_FENCES).add(fence, logFence);
        tag.apply(ItemTags.WOODEN_PRESSURE_PLATES).add(pressurePlate);
        tag.apply(ItemTags.WOODEN_TRAPDOORS).add(trapdoor);
        tag.apply(ItemTags.FENCE_GATES).add(fenceGate);
        tag.apply(ItemTags.SIGNS).add(sign);

        tag.apply(Tags.Items.FENCE_GATES_WOODEN).add(fenceGate);
        tag.apply(Tags.Items.CHESTS_WOODEN).add(chest, trappedChest);
        tag.apply(Tags.Items.CHESTS_TRAPPED).add(trappedChest);
        tag.apply(Tags.Items.PLAYER_WORKSTATIONS_CRAFTING_TABLES).add(workbench);
        tag.apply(Tags.Items.RODS_WOODEN).add(twig);

        tag.apply(TFCTags.Items.LUMBER).add(lumber);
        tag.apply(TFCTags.Items.SUPPORT_BEAMS).add(support);
        tag.apply(TFCTags.Items.WORKBENCHES).add(workbench);
        tag.apply(TFCTags.Items.BARRELS).add(barrel);
        tag.apply(TFCTags.Items.MINECART_HOLDABLE).add(barrel);
        tag.apply(TFCTags.Items.LOOMS).add(loom);
        tag.apply(TFCTags.Items.SLUICES).add(sluice);
        tag.apply(TFCTags.Items.TOOL_RACKS).add(toolRack);
        tag.apply(TFCTags.Items.SCRIBING_TABLES).add(scribingTable);
        tag.apply(TFCTags.Items.SEWING_TABLES).add(sewingTable);
        tag.apply(TFCTags.Items.AXLES).add(axle);
        tag.apply(TFCTags.Items.CLUTCHES).add(clutch);
        tag.apply(TFCTags.Items.GEAR_BOXES).add(gearBox);
        tag.apply(TFCTags.Items.WATER_WHEELS).add(waterWheel);
    }

    public static void addItemSizes(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        BiConsumer<ResourceLocation, ItemSizeDefinition> output
    ) {
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");

        String ns = wood.id().getNamespace();
        String name = wood.wood().getSerializedName();

        output.accept(
            ResourceLocation.fromNamespaceAndPath(ns, "wood/lumber_" + name),
            new ItemSizeDefinition(Ingredient.of(wood.lumber().get()), Size.VERY_SMALL, Weight.VERY_LIGHT)
        );
        output.accept(
            ResourceLocation.fromNamespaceAndPath(ns, "wood/support_" + name),
            new ItemSizeDefinition(Ingredient.of(wood.support().get()), Size.SMALL, Weight.LIGHT)
        );
        for (Wood.BlockType type : ITEM_SIZE_SMALL_LIGHT_TYPES) {
            Item blockItem = wood.blockItems().get(type).get();
            String prefix = type.name().toLowerCase();
            output.accept(
                ResourceLocation.fromNamespaceAndPath(ns, "wood/" + prefix + "_" + name),
                new ItemSizeDefinition(Ingredient.of(blockItem), Size.SMALL, Weight.LIGHT)
            );
        }
        if (options.isNonFlammable()) {
            for (Wood.BlockType type : NON_FLAMMABLE_LOG_SIZE_TYPES) {
                Item blockItem = wood.blockItems().get(type).get();
                String prefix = type.name().toLowerCase();
                output.accept(
                    ResourceLocation.fromNamespaceAndPath(ns, "wood/" + prefix + "_" + name),
                    new ItemSizeDefinition(Ingredient.of(blockItem), Size.VERY_LARGE, Weight.MEDIUM)
                );
            }
        }
    }

    public static Support createSupport(List<? extends TfcWoodSet<?>> woods, int up, int down, int horizontal) {
        Objects.requireNonNull(woods, "woods");
        return new Support(
            BlockIngredient.of(woods.stream().map(set -> set.block(Wood.BlockType.HORIZONTAL_SUPPORT).get())),
            up,
            down,
            horizontal
        );
    }

    public static void bootstrapConfiguredFeatures(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        BootstrapContext<ConfiguredFeature<?, ?>> context
    ) {
        TfcWoodDataOptions.TreeWorldgen tree = options.treeWorldgen();
        if (tree == null) {
            return;
        }
        String ns = wood.id().getNamespace();
        String name = wood.wood().getSerializedName();
        ResourceKey<ConfiguredFeature<?, ?>> key = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(ns, "tree/" + name)
        );
        Block log = wood.block(Wood.BlockType.LOG).get();
        context.register(key, new ConfiguredFeature<>(
            TFCFeatures.RANDOM_TREE.get(),
            new RandomTreeConfig(
                tree.structures(),
                Optional.of(new TrunkConfig(log.defaultBlockState(), tree.minTrunkHeight(), tree.maxTrunkHeight(), tree.wideTrunk())),
                new TreePlacementConfig(tree.placementWidth(), tree.placementHeight(), tree.groundType()),
                Optional.empty()
            )
        ));
    }

    public static void bootstrapPlacedFeatures(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        BootstrapContext<PlacedFeature> context
    ) {
        TfcWoodDataOptions.TreeWorldgen tree = options.treeWorldgen();
        if (tree == null) {
            return;
        }
        String ns = wood.id().getNamespace();
        String name = wood.wood().getSerializedName();
        ResourceKey<ConfiguredFeature<?, ?>> configuredKey = ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(ns, "tree/" + name)
        );
        ResourceKey<PlacedFeature> placedKey = ResourceKey.create(
            Registries.PLACED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(ns, "tree/" + name)
        );
        var configured = context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(configuredKey);
        context.register(placedKey, new PlacedFeature(
            configured,
            List.of(CountOnEveryLayerPlacement.of(tree.countPerLayer()), BiomeFilter.biome())
        ));
    }

    public static void bootstrapBiomeModifiers(
        TfcWoodSet<?> wood,
        TfcWoodDataOptions options,
        BootstrapContext<BiomeModifier> context
    ) {
        TfcWoodDataOptions.TreeWorldgen tree = options.treeWorldgen();
        if (tree == null) {
            return;
        }
        String ns = wood.id().getNamespace();
        String name = wood.wood().getSerializedName();
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);

        HolderSet<Biome> targetBiomes = tree.biomes().map(
            biomes::getOrThrow,
            key -> HolderSet.direct(biomes.getOrThrow(key))
        );
        ResourceKey<PlacedFeature> placedKey = ResourceKey.create(
            Registries.PLACED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(ns, "tree/" + name)
        );
        context.register(
            ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                ResourceLocation.fromNamespaceAndPath(ns, "add_" + name + "_trees")),
            new BiomeModifiers.AddFeaturesBiomeModifier(
                targetBiomes,
                HolderSet.direct(placed.getOrThrow(placedKey)),
                GenerationStep.Decoration.VEGETAL_DECORATION
            )
        );
        if (!tree.removeFeatures().isEmpty()) {
            List<net.minecraft.core.Holder<PlacedFeature>> removals = tree.removeFeatures().stream()
                .<net.minecraft.core.Holder<PlacedFeature>>map(placed::getOrThrow)
                .toList();
            String modifierName = tree.removeModifierName() != null
                ? tree.removeModifierName()
                : "remove_" + name + "_features";
            context.register(
                ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                    ResourceLocation.fromNamespaceAndPath(ns, modifierName)),
                new BiomeModifiers.RemoveFeaturesBiomeModifier(
                    targetBiomes,
                    HolderSet.direct(removals),
                    java.util.Set.of(GenerationStep.Decoration.VEGETAL_DECORATION)
                )
            );
        }
    }

    private static Item item(TfcWoodSet<?> wood, Wood.BlockType type) {
        return wood.blockItems().get(type).get();
    }

    private static ResourceLocation woodRecipeId(String ns, String category, String file) {
        return ResourceLocation.fromNamespaceAndPath(ns, "wood/" + category + "/" + file);
    }

    private static void shaped(
        RecipeOutput output,
        ResourceLocation id,
        ItemLike result,
        int count,
        Map<Character, Ingredient> keys,
        String... pattern
    ) {
        acceptRecipe(output, id, new ShapedRecipe("", CraftingBookCategory.MISC, ShapedRecipePattern.of(keys, pattern), new ItemStack(result, count)));
    }

    private static void shapeless(
        RecipeOutput output,
        ResourceLocation id,
        ItemLike result,
        int count,
        Ingredient... ingredients
    ) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient ingredient : ingredients) {
            list.add(ingredient);
        }
        acceptRecipe(output, id, new ShapelessRecipe("", CraftingBookCategory.MISC, new ItemStack(result, count), list));
    }

    private static void sawShapeless(
        RecipeOutput output,
        ResourceLocation id,
        ItemLike result,
        int count,
        Ingredient saw,
        Ingredient material
    ) {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(saw);
        list.add(material);
        acceptRecipe(output, id, new AdvancedShapelessRecipe(
            list,
            ItemStackProvider.of(result, count),
            Optional.of(ItemStackProvider.of(DamageCraftingRemainderModifier.INSTANCE)),
            Optional.of(saw)
        ));
    }

    private static void acceptRecipe(RecipeOutput output, ResourceLocation id, Recipe<?> recipe) {
        output.accept(id, recipe, null);
    }

    private static LootPool.Builder simplePool(ItemLike item) {
        return LootPool.lootPool()
            .name("loot_pool")
            .setRolls(ConstantValue.exactly(1))
            .add(LootItem.lootTableItem(item))
            .when(ExplosionCondition.survivesExplosion());
    }

    private static LootTable.Builder singleDropTable(ItemLike item) {
        return LootTable.lootTable().withPool(simplePool(item));
    }

    private static LootTable.Builder fallenLeavesLoot(Block block) {
        LootTable.Builder builder = LootTable.lootTable();
        for (int layers = 1; layers <= 8; layers++) {
            builder.withPool(LootPool.lootPool()
                .name("loot_pool")
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block)
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(
                        StatePropertiesPredicate.Builder.properties().hasProperty(FallenLeavesBlock.LAYERS, layers)))
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(layers))))
                .when(ExplosionCondition.survivesExplosion()));
        }
        return builder;
    }

    private static LootTable.Builder leavesLoot(
        Block leaves,
        Block sapling,
        LootItemCondition.Builder shearsOrSilkTouch,
        float saplingChance
    ) {
        return LootTable.lootTable()
            .withPool(LootPool.lootPool()
                .name("loot_pool")
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(leaves).when(shearsOrSilkTouch))
                .when(ExplosionCondition.survivesExplosion()))
            .withPool(LootPool.lootPool()
                .name("loot_pool")
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(sapling)
                    .when(ExplosionCondition.survivesExplosion())
                    .when(LootItemRandomChanceCondition.randomChance(saplingChance)))
                .when(ExplosionCondition.survivesExplosion()))
            .withPool(LootPool.lootPool()
                .name("loot_pool")
                .setRolls(ConstantValue.exactly(1))
                .add(AlternativesEntry.alternatives(
                    LootItem.lootTableItem(Items.STICK)
                        .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(TFCTags.Items.TOOLS_SHARP)))
                        .when(LootItemRandomChanceCondition.randomChance(0.2f))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))),
                    LootItem.lootTableItem(Items.STICK)
                        .when(LootItemRandomChanceCondition.randomChance(0.05f))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))
                ).when(InvertedLootItemCondition.invert(shearsOrSilkTouch)))
                .when(ExplosionCondition.survivesExplosion()));
    }

    private static LootTable.Builder logOrStrippedLogLoot(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
            .name("loot_pool")
            .setRolls(ConstantValue.exactly(1))
            .add(AlternativesEntry.alternatives(
                LootItem.lootTableItem(Items.STICK)
                    .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(TFCTags.Items.TOOLS_HAMMER)))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4))),
                LootItem.lootTableItem(block)
            ))
            .when(ExplosionCondition.survivesExplosion()));
    }

    private static LootTable.Builder naturalOrBranchLogLoot(Block fullBlock, Block branchFallback) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
            .name("loot_pool")
            .setRolls(ConstantValue.exactly(1))
            .add(AlternativesEntry.alternatives(
                LootItem.lootTableItem(Items.STICK)
                    .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(TFCTags.Items.TOOLS_HAMMER)))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4))),
                LootItem.lootTableItem(fullBlock)
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(fullBlock).setProperties(
                        StatePropertiesPredicate.Builder.properties()
                            .hasProperty(LogBlock.BRANCH_DIRECTION, BranchDirection.NONE))),
                LootItem.lootTableItem(branchFallback)
            ))
            .when(ExplosionCondition.survivesExplosion()));
    }
}
