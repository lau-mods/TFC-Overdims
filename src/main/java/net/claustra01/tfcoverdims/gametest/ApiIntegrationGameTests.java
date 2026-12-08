package net.claustra01.tfcoverdims.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.climate.KoppenClimateClassification;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.climate.AltitudeAdjustment;
import net.claustra01.tfcoverdims.api.climate.DimensionClimateModel;
import net.claustra01.tfcoverdims.api.climate.TfcClimateApi;
import net.claustra01.tfcoverdims.api.datagen.TfcAssetData;
import net.claustra01.tfcoverdims.api.datagen.TfcRockDataOptions;
import net.claustra01.tfcoverdims.api.datagen.TfcWoodDataOptions;
import net.claustra01.tfcoverdims.api.rock.HardenUndersideFeature;
import net.claustra01.tfcoverdims.api.rock.LooseRockBlock;
import net.claustra01.tfcoverdims.api.rock.TfcRockApi;
import net.claustra01.tfcoverdims.api.rock.TfcRockNaming;
import net.claustra01.tfcoverdims.api.rock.TfcRockSet;
import net.claustra01.tfcoverdims.api.rock.TfcRockSpec;
import net.claustra01.tfcoverdims.api.wood.SimpleTfcWood;
import net.claustra01.tfcoverdims.api.wood.TfcWoodApi;
import net.claustra01.tfcoverdims.api.wood.TfcWoodOptions;
import net.claustra01.tfcoverdims.api.wood.TfcWoodSet;
import net.claustra01.tfcoverdims.climate.OverdimsClimateModels;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;

@GameTestHolder(TFCOverdims.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ApiIntegrationGameTests {
    @GameTest(template = "empty", batch = "climate")
    public static void climateApiCustomDimension(GameTestHelper helper) {
        ResourceKey<Level> customDim = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("examplemod", "sky_dimension"));
        DimensionClimateModel customModel = DimensionClimateModel.builder(OverdimsClimateModels.NETHER)
            .defaultTemperature(12f)
            .biomeTemperature(Biomes.PLAINS, 18f)
            .altitudeAdjustment(AltitudeAdjustment.clampedOffset(64f, 192f, -4f, 8f))
            .defaultRainfall(120f)
            .biomeRainfall(Biomes.DESERT, 0f)
            .build();
        helper.assertTrue(customModel.supportsRain(), "Positive rainfall model must report supportsRain");
        helper.assertTrue(customModel.defaultTemperature() == 12f && customModel.defaultRainfall() == 120f,
            "Climate model must expose configured defaults");

        var level = helper.getLevel();
        BlockPos plainsPos = new BlockPos(808, 64, 808);
        setBiome(level, plainsPos, Biomes.PLAINS);
        helper.assertTrue(customModel.getAverageTemperature(level, plainsPos) == 22f,
            "Clamped altitude offset at minY must adjust temperature");
        helper.assertTrue(customModel.getAverageTemperature(level, new BlockPos(808, 192, 808)) == 10f,
            "Clamped altitude offset at maxY must adjust temperature");
        helper.assertTrue(customModel.getAverageRainfall(level, plainsPos) == 120f,
            "Unlisted biome must fall back to default rainfall");

        BlockPos desertPos = new BlockPos(840, 64, 808);
        setBiome(level, desertPos, Biomes.DESERT);
        helper.assertTrue(customModel.getAverageTemperature(level, desertPos) == 16f,
            "Unlisted biome must fall back to default temperature plus altitude adjustment");
        helper.assertTrue(customModel.getAverageRainfall(level, desertPos) == 0f,
            "Biome-specific rainfall must override default");

        DimensionClimateModel dryModel = DimensionClimateModel.constant(OverdimsClimateModels.END, 5f, 0f);
        helper.assertTrue(!dryModel.supportsRain() && dryModel.getAverageTemperature(level, plainsPos) == 5f,
            "Constant dry climate model must disable rain and return fixed temperature");

        TfcClimateApi.registerDimension(customDim, () -> customModel, "examplemod.climate.sky");
        try {
            helper.assertTrue(TfcClimateApi.getBinding(customDim).isPresent(),
                "Registered dimension binding must be queryable");
            var title = TfcClimateApi.resolveDisplayName(customDim, KoppenClimateClassification.BWH);
            helper.assertTrue(title.getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("examplemod.climate.sky"),
                "Custom dimension must resolve its custom climate title");
            var overworld = TfcClimateApi.resolveDisplayName(Level.OVERWORLD, KoppenClimateClassification.BWH);
            helper.assertTrue(overworld.getContents() instanceof TranslatableContents contents
                && contents.getKey().equals("tfc.enum.koppenclimateclassification.bwh"),
                "Overworld must remain unaffected by custom dimension bindings");

            boolean duplicateRejected = false;
            try {
                TfcClimateApi.registerDimension(customDim, () -> customModel);
            } catch (IllegalArgumentException expected) {
                duplicateRejected = true;
            }
            helper.assertTrue(duplicateRejected, "Duplicate dimension binding must be rejected");
        } finally {
            TfcClimateApi.unregisterDimension(customDim);
        }
        helper.assertTrue(TfcClimateApi.getBinding(customDim).isEmpty(),
            "Unregistered custom dimension binding must be removed");
        var reverted = TfcClimateApi.resolveDisplayName(customDim, KoppenClimateClassification.BWH);
        helper.assertTrue(reverted.getContents() instanceof TranslatableContents contents
            && contents.getKey().equals("tfc.enum.koppenclimateclassification.bwh"),
            "Unregistered dimension must revert to TFC classification display name");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "climate")
    public static void rockApiCustomNamespace(GameTestHelper helper) {
        helper.assertTrue(TfcRockApi.registeredRocks().containsKey(OverdimsRocks.NETHERRACK.id())
            && TfcRockApi.registeredRocks().containsKey(OverdimsRocks.BLACKSTONE.id())
            && TfcRockApi.registeredRocks().containsKey(OverdimsRocks.END_STONE.id()),
            "Overdims rock sets must register in TfcRockApi");

        DeferredRegister.Blocks extBlocks = DeferredRegister.createBlocks("examplemod");
        DeferredRegister.Items extItems = DeferredRegister.createItems("examplemod");

        TfcRockSet<LooseRockBlock> moonstone = TfcRockApi.createDetached(
            extBlocks,
            extItems,
            TfcRockSpec.builder("moonstone", Rock.GRANITE)
                .mapColor(MapColor.COLOR_PURPLE)
                .existingBlock(Rock.BlockType.RAW, Blocks.DEEPSLATE)
                .withLooseRock()
                .withBrickItem()
                .withCobble()
                .withHardened()
                .withBlockType(Rock.BlockType.SMOOTH)
                .build()
        );
        helper.assertTrue(moonstone.id().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "moonstone")),
            "Rock set id must use caller namespace");
        helper.assertTrue(moonstone.looseBlock().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "loose_moonstone"))
            && moonstone.brickItem().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "moonstone_brick"))
            && moonstone.block(Rock.BlockType.COBBLE).getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "cobble_moonstone"))
            && moonstone.block(Rock.BlockType.HARDENED).getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "hardened_moonstone"))
            && moonstone.block(Rock.BlockType.SMOOTH).getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "smooth_moonstone")),
            "FLAT naming must generate expected block and item IDs");
        helper.assertTrue(moonstone.color() == MapColor.COLOR_PURPLE
            && moonstone.displayCategory() == Rock.GRANITE.displayCategory()
            && moonstone.category() == Rock.GRANITE.category()
            && moonstone.getAnvil() == Rock.GRANITE.getAnvil()
            && moonstone.getBlock(Rock.BlockType.RAW).get() == Blocks.DEEPSLATE
            && moonstone.existingBlock(Rock.BlockType.RAW).orElseThrow().get() == Blocks.DEEPSLATE
            && moonstone.optionalBlock(Rock.BlockType.RAW).isEmpty(),
            "RockSet must implement RegistryRock delegation and expose reused blocks");

        TfcRockSet<LooseRockBlock> starrock = TfcRockApi.createDetached(
            extBlocks,
            extItems,
            TfcRockSpec.builder("starrock", Rock.BASALT)
                .naming(TfcRockNaming.TFC)
                .existingBrickItem(() -> Items.BRICK)
                .withLooseRock()
                .withCobble()
                .build()
        );
        helper.assertTrue(starrock.looseBlock().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "rock/loose/starrock"))
            && starrock.block(Rock.BlockType.COBBLE).getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "rock/cobble/starrock"))
            && starrock.brickItemSupplier().orElseThrow().get() == Items.BRICK
            && starrock.optionalBrickItem().isEmpty(),
            "TFC naming and existingBrickItem must work together");
        helper.assertTrue(!TfcRockApi.registeredRocks().containsKey(moonstone.id()),
            "Detached rock sets must not pollute global registeredRocks");

        boolean invalidBrickSpec = false;
        try {
            TfcRockSpec.builder("bad", Rock.BASALT).existingBrickItem(() -> Items.BRICK).withBrickItem().build();
        } catch (IllegalArgumentException expected) {
            invalidBrickSpec = true;
        }
        helper.assertTrue(invalidBrickSpec, "Spec must reject both existingBrickItem and withBrickItem");

        boolean invalidExistingBlockSpec = false;
        try {
            TfcRockSpec.builder("bad_cobble", Rock.BASALT)
                .existingBlock(Rock.BlockType.COBBLE, Blocks.COBBLED_DEEPSLATE)
                .withCobble()
                .build();
        } catch (IllegalArgumentException expected) {
            invalidExistingBlockSpec = true;
        }
        helper.assertTrue(invalidExistingBlockSpec, "Spec must reject both existingBlock and a registered block for the same type");

        DeferredRegister.Blocks deepslateBlocks = DeferredRegister.createBlocks("examplemod");
        DeferredRegister.Items deepslateItems = DeferredRegister.createItems("examplemod");
        TfcRockSet<LooseRockBlock> deepslate = TfcRockApi.createDetached(
            deepslateBlocks,
            deepslateItems,
            TfcRockSpec.builder("deepslate", Rock.SLATE)
                .existingBlock(Rock.BlockType.RAW, Blocks.DEEPSLATE)
                .existingBlock(Rock.BlockType.COBBLE, Blocks.COBBLED_DEEPSLATE)
                .existingBlock(Rock.BlockType.SMOOTH, Blocks.POLISHED_DEEPSLATE)
                .existingBlock(Rock.BlockType.BRICKS, Blocks.DEEPSLATE_BRICKS)
                .existingBlock(Rock.BlockType.CRACKED_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS)
                .existingBlock(Rock.BlockType.CHISELED, Blocks.CHISELED_DEEPSLATE)
                .withLooseRock()
                .withBrickItem()
                .withHardened()
                .build()
        );
        helper.assertTrue(deepslateBlocks.getEntries().size() == 2
            && deepslate.looseBlock().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "loose_deepslate"))
            && deepslate.block(Rock.BlockType.HARDENED).getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "hardened_deepslate"))
            && deepslate.optionalBlock(Rock.BlockType.COBBLE).isEmpty(),
            "Rock set must register only missing blocks and reuse existing cobble/brick blocks");
        helper.assertTrue(deepslate.getBlock(Rock.BlockType.RAW).get() == Blocks.DEEPSLATE
            && deepslate.getBlock(Rock.BlockType.COBBLE).get() == Blocks.COBBLED_DEEPSLATE
            && deepslate.getBlock(Rock.BlockType.SMOOTH).get() == Blocks.POLISHED_DEEPSLATE
            && deepslate.getBlock(Rock.BlockType.BRICKS).get() == Blocks.DEEPSLATE_BRICKS
            && deepslate.getBlock(Rock.BlockType.CRACKED_BRICKS).get() == Blocks.CRACKED_DEEPSLATE_BRICKS
            && deepslate.getBlock(Rock.BlockType.CHISELED).get() == Blocks.CHISELED_DEEPSLATE
            && deepslate.existingBlock(Rock.BlockType.COBBLE).orElseThrow().get() == Blocks.COBBLED_DEEPSLATE,
            "RegistryRock lookup must return reused Deepslate blocks");
        helper.assertTrue(OverdimsRocks.NETHERRACK.getBlock(Rock.BlockType.BRICKS).get() == Blocks.NETHER_BRICKS
            && OverdimsRocks.NETHERRACK.getBlock(Rock.BlockType.CRACKED_BRICKS).get() == Blocks.CRACKED_NETHER_BRICKS
            && OverdimsRocks.BLACKSTONE.getBlock(Rock.BlockType.SMOOTH).get() == Blocks.POLISHED_BLACKSTONE
            && OverdimsRocks.BLACKSTONE.getBlock(Rock.BlockType.BRICKS).get() == Blocks.POLISHED_BLACKSTONE_BRICKS
            && OverdimsRocks.BLACKSTONE.getBlock(Rock.BlockType.BUTTON).get() == Blocks.POLISHED_BLACKSTONE_BUTTON
            && OverdimsRocks.END_STONE.getBlock(Rock.BlockType.BRICKS).get() == Blocks.END_STONE_BRICKS,
            "Overdims rock sets must map existing Vanilla blocks through the API");

        var level = helper.getLevel();
        BlockPos ceiling = helper.absolutePos(new BlockPos(3, 5, 3));
        ChunkPos chunk = new ChunkPos(ceiling);
        level.setBlock(ceiling, Blocks.DEEPSLATE.defaultBlockState(), 2);
        level.setBlock(ceiling.below(), Blocks.CAVE_AIR.defaultBlockState(), 2);
        level.setBlock(ceiling.above(), Blocks.DEEPSLATE.defaultBlockState(), 2);
        BlockPos nonTarget = new BlockPos(chunk.getMinBlockX() + 1, ceiling.getY(), chunk.getMinBlockZ() + 1);
        level.setBlock(nonTarget, Blocks.BEDROCK.defaultBlockState(), 2);
        level.setBlock(nonTarget.below(), Blocks.AIR.defaultBlockState(), 2);

        HardenUndersideFeature feature = new HardenUndersideFeature(() -> Blocks.DEEPSLATE, () -> Blocks.COBBLED_DEEPSLATE);
        feature.place(NoneFeatureConfiguration.INSTANCE, level, level.getChunkSource().getGenerator(), RandomSource.create(7), ceiling);
        helper.assertTrue(level.getBlockState(ceiling).is(Blocks.COBBLED_DEEPSLATE)
            && level.getBlockState(ceiling.above()).is(Blocks.DEEPSLATE)
            && level.getBlockState(nonTarget).is(Blocks.BEDROCK),
            "HardenUndersideFeature must harden only exposed target underside blocks");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "climate")
    public static void datagenApiPatterns(GameTestHelper helper) {
        DeferredRegister.Blocks blocks = DeferredRegister.createBlocks("examplemod");
        DeferredRegister.Items items = DeferredRegister.createItems("examplemod");
        TfcRockSet<LooseRockBlock> rock = TfcRockApi.createDetached(
            blocks,
            items,
            TfcRockSpec.builder("moonstone", Rock.BASALT)
                .existingBlock(Rock.BlockType.RAW, Blocks.DEEPSLATE)
                .withLooseRock()
                .withBrickItem()
                .withCobble()
                .withHardened()
                .build()
        );
        SimpleTfcWood wood = SimpleTfcWood.builder("examplemod", "skyroot", MapColor.COLOR_CYAN, MapColor.COLOR_BLUE).build();
        TfcWoodSet<SimpleTfcWood> set = TfcWoodApi.createDetachedSet(
            blocks,
            items,
            wood,
            TfcWoodOptions.builder().build()
        );

        Map<ResourceLocation, JsonElement> assets = new LinkedHashMap<>();
        TfcAssetData.addRock(rock, TfcRockDataOptions.defaults(), assets::put);
        TfcAssetData.addWood(set, TfcWoodDataOptions.defaults(), assets::put);

        var looseState = assets.get(ResourceLocation.fromNamespaceAndPath("examplemod", "blockstates/loose_moonstone"));
        var cobbleModel = assets.get(ResourceLocation.fromNamespaceAndPath("examplemod", "models/block/cobble_moonstone"));
        helper.assertTrue(looseState != null
            && looseState.getAsJsonObject().getAsJsonObject("variants").get("count=4").isJsonArray()
            && looseState.toString().contains("examplemod:block/loose_moonstone_4"),
            "Rock asset generation must create loose blockstates for the caller namespace");
        helper.assertTrue(cobbleModel != null
            && cobbleModel.getAsJsonObject().getAsJsonObject("textures").get("all").getAsString()
                .equals("examplemod:block/cobble_moonstone"),
            "Rock asset generation must create cobble models with caller textures");
        helper.assertTrue(assets.containsKey(ResourceLocation.fromNamespaceAndPath("examplemod", "models/item/moonstone_brick")),
            "Rock asset generation must create the brick item model");
        helper.assertTrue(assets.containsKey(ResourceLocation.fromNamespaceAndPath("examplemod", "blockstates/wood/planks/skyroot"))
            && assets.containsKey(ResourceLocation.fromNamespaceAndPath("examplemod", "models/block/wood/barrel/skyroot"))
            && assets.containsKey(ResourceLocation.fromNamespaceAndPath("examplemod", "models/item/wood/lumber/skyroot"))
            && assets.size() > 150,
            "Wood asset generation must create every blockstate and model for the caller namespace");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "climate")
    public static void woodApiCustomNamespaceAndBonemeal(GameTestHelper helper) {
        helper.assertTrue(TfcWoodApi.registeredWoods().containsKey(ResourceLocation.fromNamespaceAndPath(TFCOverdims.MOD_ID, "crimson"))
            && TfcWoodApi.registeredWoods().containsKey(ResourceLocation.fromNamespaceAndPath(TFCOverdims.MOD_ID, "warped")),
            "Overdims wood sets must register in TfcWoodApi");

        DeferredRegister.Blocks extBlocks = DeferredRegister.createBlocks("examplemod");
        DeferredRegister.Items extItems = DeferredRegister.createItems("examplemod");
        SimpleTfcWood skyroot = SimpleTfcWood.builder("examplemod", "skyroot", MapColor.COLOR_CYAN, MapColor.COLOR_BLUE)
            .daysToGrow(10)
            .conifer(false)
            .autumnIndex(2)
            .flowerOffset(0.5f)
            .build();
        TfcWoodSet<SimpleTfcWood> set = TfcWoodApi.createDetachedSet(
            extBlocks,
            extItems,
            skyroot,
            TfcWoodOptions.builder()
                .nonFlammable()
                .extraSaplingSoil(BlockTags.DIRT)
                .bypassSaplingLightIn(Level.END)
                .build()
        );
        helper.assertTrue(set.id().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "skyroot")),
            "WoodSet id must use caller namespace");
        helper.assertTrue(set.blocks().size() == Wood.BlockType.values().length,
            "WoodSet must register all 43 Wood.BlockType entries");
        helper.assertTrue(set.blocks().values().stream().allMatch(b -> b.getId().getNamespace().equals("examplemod")),
            "All wood blocks must use caller namespace");
        long expectedBlockItems = Arrays.stream(Wood.BlockType.values()).filter(Wood.BlockType::needsItem).count();
        helper.assertTrue(set.blockItems().size() == expectedBlockItems,
            "WoodSet must register BlockItems for every needsItem() BlockType");
        helper.assertTrue(set.lumber().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "wood/lumber/skyroot"))
            && set.support().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "wood/support/skyroot"))
            && set.sign().getId().equals(ResourceLocation.fromNamespaceAndPath("examplemod", "wood/sign/skyroot")),
            "WoodSet must register lumber, support, and sign items");
        helper.assertTrue(skyroot.ticksToGrow().get() == 10 * ICalendar.CALENDAR_TICKS_IN_DAY
            && skyroot.getBlock(Wood.BlockType.LOG) == set.block(Wood.BlockType.LOG)
            && !skyroot.isConifer() && skyroot.autumnIndex() == 2 && skyroot.getFlowerOffset() == 0.5f,
            "SimpleTfcWood must bind blocks and preserve metadata");
        helper.assertTrue(!TfcWoodApi.registeredWoods().containsKey(set.id()),
            "Detached wood sets must not pollute global registeredWoods");

        BlockPos mushroomPos = helper.absolutePos(new BlockPos(2, 2, 2));
        var level = helper.getLevel();
        level.setBlock(mushroomPos.below(), Blocks.MYCELIUM.defaultBlockState(), 3);
        level.setBlock(mushroomPos, Blocks.RED_MUSHROOM.defaultBlockState(), 3);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack meal = new ItemStack(Items.BONE_MEAL, 4);
        TfcWoodApi.disableBonemeal(Blocks.RED_MUSHROOM);
        try {
            helper.assertTrue(TfcWoodApi.isBonemealDisabled(Blocks.RED_MUSHROOM.defaultBlockState()),
                "Bonemeal disable state must reflect registered block");
            for (int i = 0; i < 4; i++) {
                BoneMealItem.applyBonemeal(meal, level, mushroomPos, player);
            }
            helper.assertTrue(meal.getCount() == 4 && level.getBlockState(mushroomPos).is(Blocks.RED_MUSHROOM),
                "Bonemeal must be canceled for API-disabled blocks");
        } finally {
            TfcWoodApi.enableBonemeal(Blocks.RED_MUSHROOM);
        }
        helper.assertTrue(!TfcWoodApi.isBonemealDisabled(Blocks.RED_MUSHROOM.defaultBlockState()),
            "Bonemeal disable state must clear after enableBonemeal");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "climate")
    public static void apiPackageIsolation(GameTestHelper helper) throws IOException {
        Path apiRoot = ModList.get().getModFileById(TFCOverdims.MOD_ID).getFile()
            .findResource("net/claustra01/tfcoverdims/api");
        helper.assertTrue(Files.exists(apiRoot), "API class root must exist");
        List<String> violations = new ArrayList<>();
        int classCount = 0;
        try (var paths = Files.walk(apiRoot)) {
            for (Path classFile : paths.filter(path -> path.toString().endsWith(".class")).toList()) {
                classCount++;
                byte[] bytes = Files.readAllBytes(classFile);
                String relative = apiRoot.relativize(classFile).toString();
                ClassReader reader = new ClassReader(bytes);
                Remapper scanner = new Remapper() {
                    @Override
                    public String map(String internalName) {
                        if (internalName.startsWith("net/minecraft/client/")
                            || internalName.startsWith("net/dries007/tfc/client/")
                            || (internalName.startsWith("net/claustra01/tfcoverdims/")
                                && !internalName.startsWith("net/claustra01/tfcoverdims/api/"))) {
                            violations.add(relative + " -> " + internalName);
                        }
                        return internalName;
                    }
                };
                reader.accept(new ClassRemapper(new ClassVisitor(Opcodes.ASM9) {}, scanner), 0);
            }
        }
        helper.assertTrue(classCount >= 15, "Expected at least 15 compiled API classes, found " + classCount);
        helper.assertTrue(violations.isEmpty(), "API classes must not reference internal or client classes: " + violations);
        helper.succeed();
    }

    private static void setBiome(net.minecraft.server.level.ServerLevel level, BlockPos pos, ResourceKey<Biome> biome) {
        var holder = level.registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(biome);
        var chunk = level.getChunkAt(pos);
        chunk.fillBiomesFromNoise((x, y, z, sampler) -> holder, level.getChunkSource().randomState().sampler());
    }
}
