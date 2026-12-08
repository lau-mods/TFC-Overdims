package net.claustra01.tfcoverdims.api.rock;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.blocks.rock.Rock;

/**
 * Public entry point for registering TFC-compatible rock blocks, loose pebbles, bricks, and underside hardening features.
 */
public final class TfcRockApi {
    private static final Map<ResourceLocation, TfcRockSet<?>> REGISTERED_ROCKS =
        Collections.synchronizedMap(new LinkedHashMap<>());

    private TfcRockApi() {}

    public static <L extends LooseRockBlock> TfcRockSet<L> register(
        DeferredRegister.Blocks blocks,
        DeferredRegister.Items items,
        TfcRockSpec<L> spec
    ) {
        TfcRockSet<L> rockSet = createDetached(blocks, items, spec);
        synchronized (REGISTERED_ROCKS) {
            if (REGISTERED_ROCKS.containsKey(rockSet.id())) {
                throw new IllegalArgumentException("Duplicate rock registration: " + rockSet.id());
            }
            REGISTERED_ROCKS.put(rockSet.id(), rockSet);
        }
        return rockSet;
    }

    public static <L extends LooseRockBlock> TfcRockSet<L> createDetached(
        DeferredRegister.Blocks blocks,
        DeferredRegister.Items items,
        TfcRockSpec<L> spec
    ) {
        Objects.requireNonNull(blocks, "blocks");
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(spec, "spec");

        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(blocks.getNamespace(), spec.name());
        DeferredBlock<L> looseBlock = null;
        DeferredItem<BlockItem> looseItem = null;
        if (spec.looseRockPath().isPresent()) {
            String path = spec.looseRockPath().get();
            looseBlock = blocks.register(path, () -> spec.looseFactory().apply(LooseRockBlock.defaultProperties(spec.mapColor())));
            looseItem = items.registerSimpleBlockItem(looseBlock);
        }
        DeferredItem<Item> brickItem = spec.brickItemPath()
            .map(items::registerSimpleItem)
            .orElse(null);

        Map<Rock.BlockType, DeferredBlock<Block>> blockMap = new EnumMap<>(Rock.BlockType.class);
        Map<Rock.BlockType, DeferredItem<BlockItem>> blockItemMap = new EnumMap<>(Rock.BlockType.class);
        TfcRockSet<L> rockSet = new TfcRockSet<>(
            id,
            spec.name(),
            spec.baseRock(),
            spec.mapColor(),
            spec.existingBlocks(),
            spec.existingBrickItem(),
            looseBlock,
            looseItem,
            brickItem,
            blockMap,
            blockItemMap
        );

        spec.blockTypes().forEach((type, path) -> {
            DeferredBlock<Block> block = blocks.register(path, () -> type.create(rockSet));
            blockMap.put(type, block);
            if (type.needsItem()) {
                blockItemMap.put(type, items.registerSimpleBlockItem(block));
            }
        });
        return rockSet;
    }

    public static DeferredHolder<Feature<?>, HardenUndersideFeature> registerUndersideHardeningFeature(
        DeferredRegister<Feature<?>> features,
        String name,
        Supplier<? extends Block> raw,
        Supplier<? extends Block> hardened
    ) {
        Objects.requireNonNull(features, "features");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(raw, "raw");
        Objects.requireNonNull(hardened, "hardened");
        return features.register(name, () -> new HardenUndersideFeature(NoneFeatureConfiguration.CODEC, raw, hardened));
    }

    public static Optional<TfcRockSet<?>> getRock(ResourceLocation id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(REGISTERED_ROCKS.get(id));
    }

    public static Map<ResourceLocation, TfcRockSet<?>> registeredRocks() {
        synchronized (REGISTERED_ROCKS) {
            return Map.copyOf(REGISTERED_ROCKS);
        }
    }
}
