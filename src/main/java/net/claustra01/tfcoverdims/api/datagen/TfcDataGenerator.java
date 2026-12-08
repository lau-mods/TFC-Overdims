package net.claustra01.tfcoverdims.api.datagen;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.JsonCodecProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.component.size.ItemSizeDefinition;
import net.dries007.tfc.util.data.Support;

import net.claustra01.tfcoverdims.api.rock.TfcRockSet;
import net.claustra01.tfcoverdims.api.wood.TfcWoodSet;

/**
 * Fluent NeoForge DataGen assembler for generating TFC recipes, loot tables, tags, item sizes,
 * support definitions, block/item JSON, and optional worldgen entries from {@link TfcRockSet}
 * and {@link TfcWoodSet} definitions.
 */
public final class TfcDataGenerator {
    private final String modId;
    private final List<RockEntry> rocks = new ArrayList<>();
    private final List<WoodEntry> woods = new ArrayList<>();
    private final Set<ResourceLocation> disabledRecipes = new LinkedHashSet<>();

    private TfcDataGenerator(String modId) {
        this.modId = Objects.requireNonNull(modId, "modId");
    }

    public static TfcDataGenerator forMod(String modId) {
        return new TfcDataGenerator(modId);
    }

    public TfcDataGenerator rock(TfcRockSet<?> rock) {
        return rock(rock, TfcRockDataOptions.defaults());
    }

    public TfcDataGenerator rock(TfcRockSet<?> rock, TfcRockDataOptions options) {
        this.rocks.add(new RockEntry(
            Objects.requireNonNull(rock, "rock"),
            Objects.requireNonNull(options, "options")
        ));
        return this;
    }

    public TfcDataGenerator wood(TfcWoodSet<?> wood) {
        return wood(wood, TfcWoodDataOptions.defaults());
    }

    public TfcDataGenerator wood(TfcWoodSet<?> wood, TfcWoodDataOptions options) {
        this.woods.add(new WoodEntry(
            Objects.requireNonNull(wood, "wood"),
            Objects.requireNonNull(options, "options")
        ));
        return this;
    }

    public TfcDataGenerator disableRecipes(ResourceLocation... recipeIds) {
        for (ResourceLocation id : recipeIds) {
            this.disabledRecipes.add(Objects.requireNonNull(id, "recipeId"));
        }
        return this;
    }

    public void register(GatherDataEvent event) {
        Objects.requireNonNull(event, "event");
        PackOutput output = event.getGenerator().getPackOutput();
        if (event.includeServer()) {
            for (DataProvider provider : createProviders(output, event.getLookupProvider(), event.getExistingFileHelper())) {
                event.addProvider(provider);
            }
        }
        if (event.includeClient()) {
            event.addProvider(createAssetProvider(output));
        }
    }

    /** Creates the client-side provider that expands the bundled block/item templates. */
    public DataProvider createAssetProvider(PackOutput output) {
        Map<ResourceLocation, JsonElement> assets = new LinkedHashMap<>();
        TfcAssetData.Output collector = (path, json) -> {
            if (assets.putIfAbsent(path, json) != null) {
                throw new IllegalStateException("Duplicate generated asset: " + path);
            }
        };
        for (RockEntry entry : this.rocks) {
            TfcAssetData.addRock(entry.rock(), entry.options(), collector);
        }
        for (WoodEntry entry : this.woods) {
            TfcAssetData.addWood(entry.wood(), entry.options(), collector);
        }
        return new DataProvider() {
            @Override
            public CompletableFuture<?> run(CachedOutput cache) {
                java.nio.file.Path root = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK);
                List<CompletableFuture<?>> tasks = new ArrayList<>();
                assets.forEach((id, json) -> tasks.add(DataProvider.saveStable(
                    cache,
                    json,
                    root.resolve(id.getNamespace()).resolve(id.getPath() + ".json")
                )));
                return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
            }

            @Override
            public String getName() {
                return "TFC Overdims assets";
            }
        };
    }

    public List<DataProvider> createProviders(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> lookupProvider,
        @Nullable ExistingFileHelper existingFileHelper
    ) {
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(lookupProvider, "lookupProvider");
        ExistingFileHelper helper = existingFileHelper != null
            ? existingFileHelper
            : new ExistingFileHelper(List.of(), Set.of(), false, null, null);

        List<RockEntry> rockSnapshot = List.copyOf(this.rocks);
        List<WoodEntry> woodSnapshot = List.copyOf(this.woods);
        Set<ResourceLocation> disabledSnapshot = collectDisabledRecipes(rockSnapshot, woodSnapshot);

        List<DataProvider> providers = new ArrayList<>();

        providers.add(createRecipeProvider(output, lookupProvider, rockSnapshot, woodSnapshot, disabledSnapshot));
        providers.add(createLootProvider(output, lookupProvider, rockSnapshot, woodSnapshot));

        BlockTagsProvider blockTags = new BlockTagsProvider(output, lookupProvider, modId, helper) {
            @Override
            protected void addTags(HolderLookup.Provider registries) {
                for (RockEntry entry : rockSnapshot) {
                    TfcRockData.addBlockTags(entry.rock(), entry.options(), this::tag);
                }
                for (WoodEntry entry : woodSnapshot) {
                    TfcWoodData.addBlockTags(entry.wood(), entry.options(), this::tag);
                }
            }
        };
        providers.add(blockTags);

        providers.add(new ItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), modId, helper) {
            @Override
            protected void addTags(HolderLookup.Provider registries) {
                for (RockEntry entry : rockSnapshot) {
                    TfcRockData.addItemTags(entry.rock(), entry.options(), this::tag);
                }
                for (WoodEntry entry : woodSnapshot) {
                    TfcWoodData.addItemTags(entry.wood(), entry.options(), this::tag);
                }
            }
        });

        providers.add(new JsonCodecProvider<>(
            output,
            PackOutput.Target.DATA_PACK,
            "tfc/item_size",
            PackType.SERVER_DATA,
            ItemSizeDefinition.CODEC,
            lookupProvider,
            modId,
            helper
        ) {
            @Override
            protected void gather() {
                for (RockEntry entry : rockSnapshot) {
                    TfcRockData.addItemSizes(entry.rock(), entry.options(), this::unconditional);
                }
                for (WoodEntry entry : woodSnapshot) {
                    TfcWoodData.addItemSizes(entry.wood(), entry.options(), this::unconditional);
                }
            }
        });

        if (!woodSnapshot.isEmpty()) {
            providers.add(new JsonCodecProvider<>(
                output,
                PackOutput.Target.DATA_PACK,
                "tfc/support",
                PackType.SERVER_DATA,
                Support.CODEC,
                lookupProvider,
                modId,
                helper
            ) {
                @Override
                protected void gather() {
                    Map<TfcWoodDataOptions.SupportKey, List<TfcWoodSet<?>>> byRange = new LinkedHashMap<>();
                    Map<TfcWoodDataOptions.SupportKey, String> configuredPaths = new LinkedHashMap<>();
                    for (WoodEntry entry : woodSnapshot) {
                        TfcWoodDataOptions.SupportKey key = entry.options().supportKey();
                        byRange.computeIfAbsent(key, ignored -> new ArrayList<>()).add(entry.wood());
                        if (entry.options().supportPath() != null) {
                            configuredPaths.putIfAbsent(key, entry.options().supportPath());
                        }
                    }
                    boolean singleGroup = byRange.size() == 1;
                    byRange.forEach((range, sets) -> {
                        String configured = configuredPaths.get(range);
                        String path = configured != null
                            ? configured
                            : singleGroup
                                ? "support_beams"
                                : "support_beams_" + range.up() + "_" + range.down() + "_" + range.horizontal();
                        unconditional(
                            ResourceLocation.fromNamespaceAndPath(modId, path),
                            TfcWoodData.createSupport(sets, range.up(), range.down(), range.horizontal())
                        );
                    });
                }
            });
        }

        if (hasWorldgen(rockSnapshot, woodSnapshot)) {
            RegistrySetBuilder registryBuilder = new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, context -> {
                    for (RockEntry entry : rockSnapshot) {
                        TfcRockData.bootstrapConfiguredFeatures(entry.rock(), entry.options(), context);
                    }
                    for (WoodEntry entry : woodSnapshot) {
                        TfcWoodData.bootstrapConfiguredFeatures(entry.wood(), entry.options(), context);
                    }
                })
                .add(Registries.PLACED_FEATURE, context -> {
                    for (RockEntry entry : rockSnapshot) {
                        TfcRockData.bootstrapPlacedFeatures(entry.rock(), entry.options(), context);
                    }
                    for (WoodEntry entry : woodSnapshot) {
                        TfcWoodData.bootstrapPlacedFeatures(entry.wood(), entry.options(), context);
                    }
                })
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
                    for (RockEntry entry : rockSnapshot) {
                        TfcRockData.bootstrapBiomeModifiers(entry.rock(), entry.options(), context);
                    }
                    for (WoodEntry entry : woodSnapshot) {
                        TfcWoodData.bootstrapBiomeModifiers(entry.wood(), entry.options(), context);
                    }
                });
            DataProvider builtin = new DatapackBuiltinEntriesProvider(output, lookupProvider, registryBuilder, Set.of(modId));
            providers.add(new DataProvider() {
                @Override
                public CompletableFuture<?> run(CachedOutput cache) {
                    return builtin.run(cache).thenCompose(ignored -> expandBiomeModifierFeatures(output, cache));
                }

                @Override
                public String getName() {
                    return builtin.getName();
                }
            });
        }

        return Collections.unmodifiableList(providers);
    }

    /**
     * NeoForge's holder-set codec writes a single feature id as a string. Keep every biome modifier
     * list-shaped so the file has the same structure whether one or many features are added.
     */
    private CompletableFuture<?> expandBiomeModifierFeatures(PackOutput output, CachedOutput cache) {
        java.nio.file.Path directory = output.getOutputFolder(PackOutput.Target.DATA_PACK)
            .resolve(modId).resolve("neoforge/biome_modifier");
        if (!java.nio.file.Files.isDirectory(directory)) {
            return CompletableFuture.completedFuture(null);
        }
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        try (var files = java.nio.file.Files.list(directory)) {
            for (java.nio.file.Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
                JsonElement parsed = JsonParser.parseString(java.nio.file.Files.readString(file));
                if (!parsed.isJsonObject()) {
                    continue;
                }
                JsonObject json = parsed.getAsJsonObject();
                JsonElement features = json.get("features");
                if (features != null && features.isJsonPrimitive()) {
                    JsonArray array = new JsonArray();
                    array.add(features);
                    json.add("features", array);
                    tasks.add(DataProvider.saveStable(cache, json, file));
                }
            }
        } catch (IOException exception) {
            return CompletableFuture.failedFuture(exception);
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    private Set<ResourceLocation> collectDisabledRecipes(List<RockEntry> rockEntries, List<WoodEntry> woodEntries) {
        Set<ResourceLocation> disabled = new LinkedHashSet<>(this.disabledRecipes);
        for (RockEntry entry : rockEntries) {
            disabled.addAll(entry.options().disabledRecipes());
        }
        for (WoodEntry entry : woodEntries) {
            disabled.addAll(entry.options().disabledRecipes());
        }
        return Set.copyOf(disabled);
    }

    private static boolean hasWorldgen(List<RockEntry> rockEntries, List<WoodEntry> woodEntries) {
        for (RockEntry entry : rockEntries) {
            if (entry.options().looseRockWorldgen() != null || entry.options().undersideWorldgen() != null) {
                return true;
            }
        }
        for (WoodEntry entry : woodEntries) {
            if (entry.options().treeWorldgen() != null) {
                return true;
            }
        }
        return false;
    }

    private DataProvider createRecipeProvider(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> lookupProvider,
        List<RockEntry> rockEntries,
        List<WoodEntry> woodEntries,
        Set<ResourceLocation> disabledRecipes
    ) {
        return new RecipeProvider(output, lookupProvider) {
            @Override
            protected CompletableFuture<?> run(CachedOutput cachedOutput, HolderLookup.Provider registries) {
                CompletableFuture<?> base = super.run(cachedOutput, registries);
                if (disabledRecipes.isEmpty()) {
                    return base;
                }
                List<CompletableFuture<?>> tasks = new ArrayList<>();
                tasks.add(base);
                JsonObject disabledJson = disabledRecipeJson();
                for (ResourceLocation recipeId : disabledRecipes) {
                    tasks.add(DataProvider.saveStable(cachedOutput, disabledJson, this.recipePathProvider.json(recipeId)));
                }
                return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
            }

            @Override
            protected void buildRecipes(RecipeOutput recipeOutput) {
                for (RockEntry entry : rockEntries) {
                    TfcRockData.buildRecipes(entry.rock(), entry.options(), recipeOutput);
                }
                for (WoodEntry entry : woodEntries) {
                    TfcWoodData.buildRecipes(entry.wood(), entry.options(), recipeOutput);
                }
            }
        };
    }

    private static DataProvider createLootProvider(
        PackOutput output,
        CompletableFuture<HolderLookup.Provider> lookupProvider,
        List<RockEntry> rockEntries,
        List<WoodEntry> woodEntries
    ) {
        return new LootTableProvider(
            output,
            Set.of(),
            List.of(new LootTableProvider.SubProviderEntry(registries -> lootOutput -> {
                Map<ResourceKey<LootTable>, LootTable.Builder> tables = new LinkedHashMap<>();
                for (RockEntry entry : rockEntries) {
                    TfcRockData.addBlockLoot(entry.rock(), entry.options(),
                        (block, builder) -> tables.put(block.getLootTable(), builder));
                }
                for (WoodEntry entry : woodEntries) {
                    TfcWoodData.addBlockLoot(entry.wood(), entry.options(), registries,
                        (block, builder) -> tables.put(block.getLootTable(), builder));
                }
                tables.forEach(lootOutput);
            }, LootContextParamSets.BLOCK)),
            lookupProvider
        );
    }

    private static JsonObject disabledRecipeJson() {
        JsonObject root = new JsonObject();
        JsonArray conditions = new JsonArray();
        JsonObject falseCondition = new JsonObject();
        falseCondition.addProperty("type", "neoforge:false");
        conditions.add(falseCondition);
        root.add("neoforge:conditions", conditions);
        return root;
    }

    private record RockEntry(TfcRockSet<?> rock, TfcRockDataOptions options) {}

    private record WoodEntry(TfcWoodSet<?> wood, TfcWoodDataOptions options) {}
}
