package net.claustra01.tfcoverdims.api.datagen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountOnEveryLayerPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.blocks.TFCBlockStateProperties;
import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.component.size.ItemSizeDefinition;
import net.dries007.tfc.common.component.size.Size;
import net.dries007.tfc.common.component.size.Weight;
import net.dries007.tfc.common.items.TFCItems;
import net.dries007.tfc.common.player.ChiselMode;
import net.dries007.tfc.common.recipes.AdvancedShapelessRecipe;
import net.dries007.tfc.common.recipes.ChiselRecipe;
import net.dries007.tfc.common.recipes.CollapseRecipe;
import net.dries007.tfc.common.recipes.ingredients.BlockIngredient;
import net.dries007.tfc.common.recipes.outputs.DamageCraftingRemainderModifier;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.dries007.tfc.util.loot.IsIsolatedCondition;
import net.dries007.tfc.world.stateprovider.RandomPropertyProvider;

import net.claustra01.tfcoverdims.api.datagen.TfcRockDataOptions.CraftingRule;
import net.claustra01.tfcoverdims.api.rock.LooseRockBlock;
import net.claustra01.tfcoverdims.api.rock.TfcRockSet;

/**
 * Composable data generation helpers for {@link TfcRockSet} definitions.
 */
public final class TfcRockData {
    private TfcRockData() {}

    public static TagKey<Item> looseCategoryTag(TfcRockSet<?> rock) {
        Objects.requireNonNull(rock, "rock");
        return TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("tfc", "stones/loose/" + rock.category().getSerializedName())
        );
    }

    public static void buildRecipes(TfcRockSet<?> rock, TfcRockDataOptions options, net.minecraft.data.recipes.RecipeOutput output) {
        Objects.requireNonNull(rock, "rock");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");

        String ns = rock.id().getNamespace();
        String name = rock.getSerializedName();
        Optional<Block> loose = ownBlock(rock, Rock.BlockType.LOOSE);
        Optional<Block> mossyLoose = ownBlock(rock, Rock.BlockType.MOSSY_LOOSE);
        Optional<Block> cobble = ownBlock(rock, Rock.BlockType.COBBLE);
        Optional<Block> mossyCobble = ownBlock(rock, Rock.BlockType.MOSSY_COBBLE);
        Optional<Block> raw = ownBlock(rock, Rock.BlockType.RAW);
        Optional<Block> hardened = ownBlock(rock, Rock.BlockType.HARDENED);
        Optional<Block> smooth = ownBlock(rock, Rock.BlockType.SMOOTH);
        Optional<Block> bricks = ownBlock(rock, Rock.BlockType.BRICKS);
        Optional<Block> crackedBricks = ownBlock(rock, Rock.BlockType.CRACKED_BRICKS);
        Optional<Block> chiseled = ownBlock(rock, Rock.BlockType.CHISELED);
        Optional<Block> button = ownBlock(rock, Rock.BlockType.BUTTON);
        Optional<Block> pressurePlate = ownBlock(rock, Rock.BlockType.PRESSURE_PLATE);
        Optional<Block> aqueduct = ownBlock(rock, Rock.BlockType.AQUEDUCT);
        Optional<Item> brick = rock.brickItemSupplier().map(Supplier::get);

        if (options.hasRule(CraftingRule.LOOSE_COMPRESSION) && loose.isPresent()) {
            if (cobble.isPresent()) {
                shaped(output, id(ns, blockPath(cobble.get())), CraftingBookCategory.BUILDING, cobble.get(), 1,
                    Map.of('X', Ingredient.of(loose.get())), "XX", "XX");
                shapeless(output, id(ns, "loose_" + name + "_from_cobble"), CraftingBookCategory.BUILDING, loose.get(), 4,
                    Ingredient.of(cobble.get()));
            } else if (options.reconstructRawWithoutCobble() && raw.isPresent()) {
                shaped(output, id(ns, blockPath(raw.get())), CraftingBookCategory.BUILDING, raw.get(), 1,
                    Map.of('X', Ingredient.of(loose.get())), "XX", "XX");
                shapeless(output, id(ns, "loose_" + name), CraftingBookCategory.BUILDING, loose.get(), 4,
                    Ingredient.of(raw.get()));
            }
            if (mossyLoose.isPresent() && mossyCobble.isPresent()) {
                shaped(output, id(ns, blockPath(mossyCobble.get())), CraftingBookCategory.BUILDING, mossyCobble.get(), 1,
                    Map.of('X', Ingredient.of(mossyLoose.get())), "XX", "XX");
                shapeless(output, id(ns, "mossy_loose_" + name + "_from_cobble"), CraftingBookCategory.BUILDING, mossyLoose.get(), 4,
                    Ingredient.of(mossyCobble.get()));
            }
        }

        Ingredient chisel = Ingredient.of(TFCTags.Items.TOOLS_CHISEL);
        Ingredient hammer = Ingredient.of(TFCTags.Items.TOOLS_HAMMER);
        Ingredient mortar = Ingredient.of(TFCItems.MORTAR.get());

        if (options.hasRule(CraftingRule.BRICK_CHISELING) && loose.isPresent() && brick.isPresent()) {
            Ingredient looseInput = mossyLoose.isPresent()
                ? Ingredient.of(loose.get(), mossyLoose.get())
                : Ingredient.of(loose.get());
            damageToolShapeless(output, id(ns, name + "_brick"), brick.get(), chisel, looseInput);
        }

        if (options.hasRule(CraftingRule.BRICKS_MORTAR) && brick.isPresent() && bricks.isPresent()) {
            shaped(output, id(ns, blockPath(bricks.get())), CraftingBookCategory.BUILDING, bricks.get(), 4,
                Map.of('B', Ingredient.of(brick.get()), 'M', mortar),
                "BMB", "MBM", "BMB");
        }

        if (options.hasRule(CraftingRule.HARDENED_MORTAR) && raw.isPresent() && hardened.isPresent()) {
            shaped(output, id(ns, "hardened_" + name), CraftingBookCategory.BUILDING, hardened.get(), 2,
                Map.of('X', Ingredient.of(raw.get()), 'Y', mortar),
                "XYX", "YXY", "XYX");
        }

        if (options.hasRule(CraftingRule.CRACKED_BRICKS_HAMMERING) && bricks.isPresent() && crackedBricks.isPresent()) {
            damageToolShapeless(output, id(ns, blockPath(crackedBricks.get())), crackedBricks.get(), hammer,
                Ingredient.of(bricks.get()));
        }

        if (options.hasRule(CraftingRule.CHISELED_BRICKS_CHISELING) && bricks.isPresent() && chiseled.isPresent()) {
            damageToolShapeless(output, id(ns, blockPath(chiseled.get())), chiseled.get(), chisel,
                Ingredient.of(bricks.get()));
        }

        if (options.hasRule(CraftingRule.SMOOTH_CHISELING) && raw.isPresent() && smooth.isPresent()) {
            damageToolShapeless(output, id(ns, "smooth_" + name), smooth.get(), chisel,
                Ingredient.of(raw.get()));
        }

        if (options.hasRule(CraftingRule.BUTTON_AND_PRESSURE_PLATE) && brick.isPresent()) {
            if (button.isPresent()) {
                damageToolShapeless(output, id(ns, blockPath(button.get())), button.get(), chisel,
                    Ingredient.of(brick.get()));
            }
            if (pressurePlate.isPresent()) {
                damageToolShapeless(output, id(ns, blockPath(pressurePlate.get())), pressurePlate.get(), chisel,
                    Ingredient.of(brick.get()), Ingredient.of(brick.get()));
            }
        }

        if (options.hasRule(CraftingRule.AQUEDUCT_MORTAR) && brick.isPresent() && aqueduct.isPresent()) {
            shaped(output, id(ns, name + "_aqueduct"), CraftingBookCategory.BUILDING, aqueduct.get(), 2,
                Map.of('X', Ingredient.of(brick.get()), 'M', mortar),
                "X X", "MXM");
        }

        if (options.collapse() && raw.isPresent()) {
            List<Block> collapsible = new ArrayList<>();
            collapsible.add(raw.get());
            hardened.ifPresent(collapsible::add);
            Block collapseResult = cobble.orElse(raw.get());
            acceptRecipe(output, id(ns, "collapse/" + name),
                new CollapseRecipe(BlockIngredient.of(collapsible.stream()), collapseResult.defaultBlockState()));
        }

        if (options.hasRule(CraftingRule.IN_WORLD_CHISEL)) {
            if (raw.isPresent() && smooth.isPresent()) {
                List<Block> sources = new ArrayList<>();
                sources.add(raw.get());
                hardened.ifPresent(sources::add);
                acceptRecipe(output, id(ns, "chisel/smooth_" + name),
                    new ChiselRecipe(BlockIngredient.of(sources.stream()), smooth.get().defaultBlockState(),
                        ChiselMode.SMOOTH.get(), ItemStackProvider.empty()));
            }
            if (bricks.isPresent() && chiseled.isPresent()) {
                acceptRecipe(output, id(ns, "chisel/chiseled_" + name),
                    new ChiselRecipe(BlockIngredient.of(bricks.get()), chiseled.get().defaultBlockState(),
                        ChiselMode.SMOOTH.get(), ItemStackProvider.empty()));
            }
        }
    }

    public static void addBlockLoot(TfcRockSet<?> rock, TfcRockDataOptions options, BiConsumer<Block, LootTable.Builder> output) {
        Objects.requireNonNull(rock, "rock");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");

        Optional<Block> raw = ownBlock(rock, Rock.BlockType.RAW);
        Optional<Block> loose = ownBlock(rock, Rock.BlockType.LOOSE);

        rock.optionalLooseBlock().ifPresent(looseHolder ->
            output.accept(looseHolder.get(), looseRockLoot(looseHolder.get(), LooseRockBlock.COUNT, 4)));

        if (options.rawDropsLoose() && raw.isPresent() && loose.isPresent()) {
            output.accept(raw.get(), isolatedRockDropLoot(raw.get(), loose.get(), 2, 4, true));
        }

        rock.blocks().forEach((type, blockHolder) -> {
            Block block = blockHolder.get();
            if (type == Rock.BlockType.HARDENED && options.rawDropsLoose() && raw.isPresent() && loose.isPresent()) {
                output.accept(block, isolatedRockDropLoot(raw.get(), loose.get(), 1, 4, false));
            } else if (type == Rock.BlockType.LOOSE || type == Rock.BlockType.MOSSY_LOOSE) {
                output.accept(block, looseRockLoot(block, TFCBlockStateProperties.COUNT_1_3, 3));
            } else if (type.needsItem()) {
                output.accept(block, singleSelfDrop(block));
            }
        });
    }

    public static void addBlockTags(
        TfcRockSet<?> rock,
        TfcRockDataOptions options,
        Function<TagKey<Block>, net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block>> tag
    ) {
        Objects.requireNonNull(rock, "rock");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(tag, "tag");

        var pickaxe = tag.apply(BlockTags.MINEABLE_WITH_PICKAXE);
        rock.optionalLooseBlock().ifPresent(holder -> pickaxe.add(holder.get()));
        rock.blocks().values().forEach(holder -> pickaxe.add(holder.get()));

        Optional<Block> raw = ownBlock(rock, Rock.BlockType.RAW);
        Optional<Block> hardened = ownBlock(rock, Rock.BlockType.HARDENED);

        if (options.rawDropsLoose() && raw.isPresent() && ownBlock(rock, Rock.BlockType.LOOSE).isPresent()) {
            tag.apply(TFCTags.Blocks.BREAKS_WHEN_ISOLATED).add(raw.get());
        }

        if (options.collapse() && raw.isPresent()) {
            tag.apply(TFCTags.Blocks.CAN_START_COLLAPSE).add(raw.get());
            var canCollapse = tag.apply(TFCTags.Blocks.CAN_COLLAPSE).add(raw.get());
            var canTrigger = tag.apply(TFCTags.Blocks.CAN_TRIGGER_COLLAPSE).add(raw.get());
            hardened.ifPresent(h -> {
                canCollapse.add(h);
                canTrigger.add(h);
            });
            var landslide = tag.apply(TFCTags.Blocks.CAN_LANDSLIDE);
            rock.optionalBlock(Rock.BlockType.COBBLE).ifPresent(h -> landslide.add(h.get()));
            rock.optionalBlock(Rock.BlockType.MOSSY_COBBLE).ifPresent(h -> landslide.add(h.get()));
            rock.optionalBlock(Rock.BlockType.GRAVEL).ifPresent(h -> landslide.add(h.get()));
            if (options.landslideExistingCobble()) {
                Optional.ofNullable(rock.existingBlocks().get(Rock.BlockType.COBBLE))
                    .map(Supplier::get)
                    .ifPresent(landslide::add);
            }
        }
    }

    public static void addItemTags(
        TfcRockSet<?> rock,
        TfcRockDataOptions options,
        Function<TagKey<Item>, net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item>> tag
    ) {
        Objects.requireNonNull(rock, "rock");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(tag, "tag");

        Item looseItem = rock.optionalLooseItem().map(DeferredItem::get)
            .or(() -> rock.optionalBlockItem(Rock.BlockType.LOOSE).map(DeferredItem::get))
            .orElse(null);
        if (looseItem != null) {
            tag.apply(TFCTags.Items.ROCK_KNAPPING).add(looseItem);
            tag.apply(looseCategoryTag(rock)).add(looseItem);
        }
    }

    public static void addItemSizes(
        TfcRockSet<?> rock,
        TfcRockDataOptions options,
        BiConsumer<ResourceLocation, ItemSizeDefinition> output
    ) {
        Objects.requireNonNull(rock, "rock");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");

        rock.optionalLooseItem().ifPresent(item ->
            output.accept(item.getId(), new ItemSizeDefinition(Ingredient.of(item.get()), Size.SMALL, Weight.LIGHT)));
        rock.optionalBrickItem().ifPresent(item ->
            output.accept(item.getId(), new ItemSizeDefinition(Ingredient.of(item.get()), Size.VERY_SMALL, Weight.VERY_LIGHT)));
        rock.blockItems().forEach((type, item) ->
            output.accept(item.getId(), new ItemSizeDefinition(Ingredient.of(item.get()), Size.SMALL, Weight.LIGHT)));
    }

    public static void bootstrapConfiguredFeatures(
        TfcRockSet<?> rock,
        TfcRockDataOptions options,
        BootstrapContext<ConfiguredFeature<?, ?>> context
    ) {
        String ns = rock.id().getNamespace();
        TfcRockDataOptions.LooseRockWorldgen looseWorldgen = options.looseRockWorldgen();
        if (looseWorldgen != null) {
            Block loose = ownBlock(rock, Rock.BlockType.LOOSE).orElseThrow(() ->
                new IllegalStateException("Loose block required for looseRockWorldgen on rock " + rock.id()));
            ResourceKey<ConfiguredFeature<?, ?>> singleKey = ResourceKey.create(
                Registries.CONFIGURED_FEATURE, id(ns, looseWorldgen.featureName()));
            context.register(singleKey, new ConfiguredFeature<>(
                Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new RandomPropertyProvider(loose.defaultBlockState(), "count"))
            ));
            ResourceKey<PlacedFeature> singlePlacedKey = ResourceKey.create(
                Registries.PLACED_FEATURE, id(ns, looseWorldgen.featureName()));
            ResourceKey<ConfiguredFeature<?, ?>> patchKey = ResourceKey.create(
                Registries.CONFIGURED_FEATURE, id(ns, looseWorldgen.featureName() + "_patch"));
            Holder<PlacedFeature> singlePlaced = context.lookup(Registries.PLACED_FEATURE).getOrThrow(singlePlacedKey);
            context.register(patchKey, new ConfiguredFeature<>(
                Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                    looseWorldgen.tries(),
                    looseWorldgen.xzSpread(),
                    looseWorldgen.ySpread(),
                    singlePlaced
                )
            ));
        }

        TfcRockDataOptions.UndersideWorldgen underside = options.undersideWorldgen();
        if (underside != null) {
            ResourceKey<ConfiguredFeature<?, ?>> key = ResourceKey.create(
                Registries.CONFIGURED_FEATURE, id(ns, underside.featureName()));
            context.register(key, new ConfiguredFeature<>(underside.feature().get(), NoneFeatureConfiguration.INSTANCE));
        }
    }

    public static void bootstrapPlacedFeatures(
        TfcRockSet<?> rock,
        TfcRockDataOptions options,
        BootstrapContext<PlacedFeature> context
    ) {
        String ns = rock.id().getNamespace();
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        TfcRockDataOptions.LooseRockWorldgen looseWorldgen = options.looseRockWorldgen();
        if (looseWorldgen != null) {
            Block loose = ownBlock(rock, Rock.BlockType.LOOSE).orElseThrow(() ->
                new IllegalStateException("Loose block required for looseRockWorldgen on rock " + rock.id()));
            Block raw = ownBlock(rock, Rock.BlockType.RAW).orElseThrow(() ->
                new IllegalStateException("RAW block required for looseRockWorldgen on rock " + rock.id()));

            ResourceKey<PlacedFeature> singleKey = ResourceKey.create(
                Registries.PLACED_FEATURE, id(ns, looseWorldgen.featureName()));
            Holder<ConfiguredFeature<?, ?>> singleFeature = configured.getOrThrow(
                ResourceKey.create(Registries.CONFIGURED_FEATURE, id(ns, looseWorldgen.featureName())));
            context.register(singleKey, new PlacedFeature(
                singleFeature,
                List.of(BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                    BlockPredicate.matchesBlocks(Blocks.AIR),
                    BlockPredicate.matchesBlocks(new BlockPos(0, -1, 0), raw),
                    BlockPredicate.wouldSurvive(loose.defaultBlockState(), BlockPos.ZERO)
                )))
            ));

            ResourceKey<PlacedFeature> patchKey = ResourceKey.create(
                Registries.PLACED_FEATURE, id(ns, looseWorldgen.featureName() + "_patch"));
            Holder<ConfiguredFeature<?, ?>> patchFeature = configured.getOrThrow(
                ResourceKey.create(Registries.CONFIGURED_FEATURE, id(ns, looseWorldgen.featureName() + "_patch")));
            context.register(patchKey, new PlacedFeature(
                patchFeature,
                List.of(
                    RarityFilter.onAverageOnceEvery(looseWorldgen.rarity()),
                    CountOnEveryLayerPlacement.of(looseWorldgen.countPerLayer()),
                    BiomeFilter.biome()
                )
            ));
        }

        TfcRockDataOptions.UndersideWorldgen underside = options.undersideWorldgen();
        if (underside != null) {
            ResourceKey<PlacedFeature> key = ResourceKey.create(
                Registries.PLACED_FEATURE, id(ns, underside.featureName()));
            Holder<ConfiguredFeature<?, ?>> feature = configured.getOrThrow(
                ResourceKey.create(Registries.CONFIGURED_FEATURE, id(ns, underside.featureName())));
            context.register(key, new PlacedFeature(feature, List.of(BiomeFilter.biome())));
        }
    }

    public static void bootstrapBiomeModifiers(
        TfcRockSet<?> rock,
        TfcRockDataOptions options,
        BootstrapContext<BiomeModifier> context
    ) {
        String ns = rock.id().getNamespace();
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        var modifierRegistry = net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIERS;

        TfcRockDataOptions.LooseRockWorldgen looseWorldgen = options.looseRockWorldgen();
        if (looseWorldgen != null) {
            ResourceKey<PlacedFeature> patchKey = ResourceKey.create(
                Registries.PLACED_FEATURE, id(ns, looseWorldgen.featureName() + "_patch"));
            context.register(
                ResourceKey.create(modifierRegistry, id(ns, looseWorldgen.featureName())),
                new BiomeModifiers.AddFeaturesBiomeModifier(
                    biomes.getOrThrow(looseWorldgen.biomes()),
                    net.minecraft.core.HolderSet.direct(placed.getOrThrow(patchKey)),
                    GenerationStep.Decoration.VEGETAL_DECORATION
                )
            );
        }

        TfcRockDataOptions.UndersideWorldgen underside = options.undersideWorldgen();
        if (underside != null) {
            ResourceKey<PlacedFeature> featureKey = ResourceKey.create(
                Registries.PLACED_FEATURE, id(ns, underside.featureName()));
            context.register(
                ResourceKey.create(modifierRegistry, id(ns, underside.featureName())),
                new BiomeModifiers.AddFeaturesBiomeModifier(
                    biomes.getOrThrow(underside.biomes()),
                    net.minecraft.core.HolderSet.direct(placed.getOrThrow(featureKey)),
                    GenerationStep.Decoration.TOP_LAYER_MODIFICATION
                )
            );
        }
    }

    static Optional<Block> ownBlock(TfcRockSet<?> rock, Rock.BlockType type) {
        if (type == Rock.BlockType.LOOSE) {
            return rock.optionalLooseBlock().map(DeferredBlock::get);
        }
        DeferredBlock<Block> registered = rock.blocks().get(type);
        if (registered != null) {
            return Optional.of(registered.get());
        }
        return rock.existingBlock(type).map(Supplier::get);
    }

    private static String blockPath(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static void shaped(
        net.minecraft.data.recipes.RecipeOutput output,
        ResourceLocation recipeId,
        CraftingBookCategory category,
        ItemLike result,
        int count,
        Map<Character, Ingredient> keys,
        String... pattern
    ) {
        acceptRecipe(output, recipeId, new ShapedRecipe("", category, ShapedRecipePattern.of(keys, pattern), new ItemStack(result, count)));
    }

    private static void shapeless(
        net.minecraft.data.recipes.RecipeOutput output,
        ResourceLocation recipeId,
        CraftingBookCategory category,
        ItemLike result,
        int count,
        Ingredient... ingredients
    ) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient ingredient : ingredients) {
            list.add(ingredient);
        }
        acceptRecipe(output, recipeId, new ShapelessRecipe("", category, new ItemStack(result, count), list));
    }

    private static void damageToolShapeless(
        net.minecraft.data.recipes.RecipeOutput output,
        ResourceLocation recipeId,
        ItemLike result,
        Ingredient tool,
        Ingredient... inputs
    ) {
        NonNullList<Ingredient> list = NonNullList.create();
        for (Ingredient input : inputs) {
            list.add(input);
        }
        list.add(tool);
        acceptRecipe(output, recipeId, new AdvancedShapelessRecipe(
            list,
            ItemStackProvider.of(result),
            Optional.of(ItemStackProvider.of(DamageCraftingRemainderModifier.INSTANCE)),
            Optional.of(tool)
        ));
    }

    private static void acceptRecipe(net.minecraft.data.recipes.RecipeOutput output, ResourceLocation recipeId, Recipe<?> recipe) {
        output.accept(recipeId, recipe, null);
    }

    private static LootTable.Builder singleSelfDrop(Block block) {
        return LootTable.lootTable().withPool(
            LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block))
                .when(ExplosionCondition.survivesExplosion())
        );
    }

    private static LootTable.Builder looseRockLoot(
        Block looseBlock,
        net.minecraft.world.level.block.state.properties.IntegerProperty countProp,
        int maxCount
    ) {
        LootPoolSingletonContainer.Builder<?> entry = LootItem.lootTableItem(looseBlock);
        for (int count = 2; count <= maxCount; count++) {
            entry.apply(SetItemCountFunction.setCount(ConstantValue.exactly(count)).when(
                LootItemBlockStatePropertyCondition.hasBlockStateProperties(looseBlock).setProperties(
                    net.minecraft.advancements.critereon.StatePropertiesPredicate.Builder.properties().hasProperty(countProp, count)
                )
            ));
        }
        entry.apply(ApplyExplosionDecay.explosionDecay());
        return LootTable.lootTable().withPool(
            LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .add(entry)
                .when(ExplosionCondition.survivesExplosion())
        );
    }

    private static LootTable.Builder isolatedRockDropLoot(
        Block isolatedDrop,
        Block looseDrop,
        int minLoose,
        int maxLoose,
        boolean explosionDecay
    ) {
        LootPoolSingletonContainer.Builder<?> looseEntry = LootItem.lootTableItem(looseDrop)
            .apply(SetItemCountFunction.setCount(UniformGenerator.between(minLoose, maxLoose)));
        if (explosionDecay) {
            looseEntry.apply(ApplyExplosionDecay.explosionDecay());
        }
        LootPool.Builder pool = LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1))
            .add(AlternativesEntry.alternatives(
                LootItem.lootTableItem(isolatedDrop).when(IsIsolatedCondition.isIsolated()),
                looseEntry
            ));
        if (!explosionDecay) {
            pool.when(ExplosionCondition.survivesExplosion());
        }
        return LootTable.lootTable().withPool(pool);
    }
}
