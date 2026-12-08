package net.claustra01.tfcoverdims.api.wood;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.blockentities.TFCBlockEntities;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.IForgeBlockExtension;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.registry.RegistryWood;

/**
 * Public entry point for registering TFC {@link RegistryWood} families, block entities, flower pots, and bonemeal rules.
 */
public final class TfcWoodApi {
    private static final Map<ResourceLocation, TfcWoodSet<?>> REGISTERED_WOODS =
        Collections.synchronizedMap(new LinkedHashMap<>());
    private static final Set<Block> BONEMEAL_DISABLED_BLOCKS = ConcurrentHashMap.newKeySet();
    private static final Map<Wood.BlockType, Supplier<? extends BlockEntityType<?>>> BLOCK_ENTITY_BINDINGS = Map.ofEntries(
        Map.entry(Wood.BlockType.CHEST, TFCBlockEntities.CHEST),
        Map.entry(Wood.BlockType.TRAPPED_CHEST, TFCBlockEntities.TRAPPED_CHEST),
        Map.entry(Wood.BlockType.CRATE, TFCBlockEntities.CRATE),
        Map.entry(Wood.BlockType.BARREL, TFCBlockEntities.BARREL),
        Map.entry(Wood.BlockType.LOOM, TFCBlockEntities.LOOM),
        Map.entry(Wood.BlockType.SLUICE, TFCBlockEntities.SLUICE),
        Map.entry(Wood.BlockType.TOOL_RACK, TFCBlockEntities.TOOL_RACK),
        Map.entry(Wood.BlockType.BOOKSHELF, TFCBlockEntities.BOOKSHELF),
        Map.entry(Wood.BlockType.SIGN, TFCBlockEntities.SIGN),
        Map.entry(Wood.BlockType.WALL_SIGN, TFCBlockEntities.SIGN),
        Map.entry(Wood.BlockType.SAPLING, TFCBlockEntities.TICK_COUNTER),
        Map.entry(Wood.BlockType.AXLE, TFCBlockEntities.AXLE),
        Map.entry(Wood.BlockType.BLADED_AXLE, TFCBlockEntities.BLADED_AXLE),
        Map.entry(Wood.BlockType.ENCASED_AXLE, TFCBlockEntities.ENCASED_AXLE),
        Map.entry(Wood.BlockType.CLUTCH, TFCBlockEntities.CLUTCH),
        Map.entry(Wood.BlockType.GEAR_BOX, TFCBlockEntities.GEAR_BOX),
        Map.entry(Wood.BlockType.WINDMILL, TFCBlockEntities.WINDMILL),
        Map.entry(Wood.BlockType.WATER_WHEEL, TFCBlockEntities.WATER_WHEEL),
        Map.entry(Wood.BlockType.LECTERN, TFCBlockEntities.LECTERN),
        Map.entry(Wood.BlockType.SHELF, TFCBlockEntities.SHELF)
    );

    private TfcWoodApi() {}

    public static void registerWoodTypes(RegistryWood... woods) {
        registerWoodTypes(List.of(woods));
    }

    public static void registerWoodTypes(Collection<? extends RegistryWood> woods) {
        for (RegistryWood wood : woods) {
            BlockSetType.register(wood.getBlockSet());
            WoodType.register(wood.getVanillaWoodType());
        }
    }

    public static <W extends RegistryWood> TfcWoodSet<W> createDetachedSet(
        DeferredRegister.Blocks blocks,
        DeferredRegister.Items items,
        W wood,
        TfcWoodOptions options
    ) {
        Objects.requireNonNull(blocks, "blocks");
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");

        String serializedName = wood.getSerializedName();
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(blocks.getNamespace(), serializedName);
        Map<Wood.BlockType, DeferredBlock<Block>> blockMap = new EnumMap<>(Wood.BlockType.class);
        Map<Wood.BlockType, DeferredItem<BlockItem>> blockItemMap = new EnumMap<>(Wood.BlockType.class);

        DeferredItem<Item> lumber = items.register("wood/lumber/" + serializedName, () -> new Item(new Item.Properties()));
        for (Wood.BlockType type : Wood.BlockType.values()) {
            String blockPath = type.nameFor(wood);
            DeferredBlock<Block> block = blocks.register(blockPath, () -> createBlock(wood, type, options));
            blockMap.put(type, block);
            if (type.needsItem()) {
                DeferredItem<BlockItem> item = items.register(blockPath,
                    () -> type.createBlockItem(wood, new Item.Properties()).apply(block.get()));
                blockItemMap.put(type, item);
            }
        }
        DeferredItem<StandingAndWallBlockItem> support = items.register("wood/support/" + serializedName, () ->
            new StandingAndWallBlockItem(
                blockMap.get(Wood.BlockType.VERTICAL_SUPPORT).get(),
                blockMap.get(Wood.BlockType.HORIZONTAL_SUPPORT).get(),
                new Item.Properties(),
                Direction.DOWN
            ));
        DeferredItem<SignItem> sign = items.register("wood/sign/" + serializedName, () ->
            new SignItem(
                new Item.Properties(),
                blockMap.get(Wood.BlockType.SIGN).get(),
                blockMap.get(Wood.BlockType.WALL_SIGN).get()
            ));

        if (wood instanceof SimpleTfcWood simple) {
            simple.bindBlocks(blockMap);
        }
        return new TfcWoodSet<>(id, wood, blockMap, blockItemMap, lumber, support, sign);
    }

    public static <W extends RegistryWood> Map<W, TfcWoodSet<W>> registerSets(
        DeferredRegister.Blocks blocks,
        DeferredRegister.Items items,
        Collection<W> woods,
        TfcWoodOptions options
    ) {
        registerWoodTypes(woods);
        Map<W, TfcWoodSet<W>> result = new LinkedHashMap<>();
        for (W wood : woods) {
            TfcWoodSet<W> set = createDetachedSet(blocks, items, wood, options);
            synchronized (REGISTERED_WOODS) {
                if (REGISTERED_WOODS.containsKey(set.id())) {
                    throw new IllegalArgumentException("Duplicate wood registration: " + set.id());
                }
                REGISTERED_WOODS.put(set.id(), set);
            }
            result.put(wood, set);
        }
        return Collections.unmodifiableMap(result);
    }

    public static void attachModEvents(IEventBus modBus, Collection<? extends TfcWoodSet<?>> sets) {
        Objects.requireNonNull(modBus, "modBus");
        List<TfcWoodSet<?>> snapshot = List.copyOf(sets);
        modBus.addListener((BlockEntityTypeAddBlocksEvent event) -> addBlockEntities(event, snapshot));
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> registerFlowerPots(snapshot)));
    }

    public static <W extends RegistryWood> Map<W, TfcWoodSet<W>> register(
        IEventBus modBus,
        DeferredRegister.Blocks blocks,
        DeferredRegister.Items items,
        Collection<W> woods,
        TfcWoodOptions options
    ) {
        Map<W, TfcWoodSet<W>> sets = registerSets(blocks, items, woods, options);
        attachModEvents(modBus, sets.values());
        return sets;
    }

    public static <W extends RegistryWood> TfcWoodSet<W> register(
        IEventBus modBus,
        DeferredRegister.Blocks blocks,
        DeferredRegister.Items items,
        W wood,
        TfcWoodOptions options
    ) {
        return register(modBus, blocks, items, List.of(wood), options).get(wood);
    }

    public static void addBlockEntities(BlockEntityTypeAddBlocksEvent event, Collection<? extends TfcWoodSet<?>> sets) {
        for (TfcWoodSet<?> set : sets) {
            BLOCK_ENTITY_BINDINGS.forEach((type, entityType) -> event.modify(entityType.get(), set.block(type).get()));
        }
    }

    public static void registerFlowerPots(Collection<? extends TfcWoodSet<?>> sets) {
        FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
        for (TfcWoodSet<?> set : sets) {
            DeferredBlock<Block> sapling = set.block(Wood.BlockType.SAPLING);
            pot.addPlant(sapling.getId(), set.block(Wood.BlockType.POTTED_SAPLING));
        }
    }

    public static Optional<TfcWoodSet<?>> getWood(ResourceLocation id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(REGISTERED_WOODS.get(id));
    }

    public static Map<ResourceLocation, TfcWoodSet<?>> registeredWoods() {
        synchronized (REGISTERED_WOODS) {
            return Map.copyOf(REGISTERED_WOODS);
        }
    }

    public static void disableBonemeal(Block... blocks) {
        for (Block block : blocks) {
            BONEMEAL_DISABLED_BLOCKS.add(Objects.requireNonNull(block, "block"));
        }
    }

    public static void enableBonemeal(Block... blocks) {
        for (Block block : blocks) {
            BONEMEAL_DISABLED_BLOCKS.remove(Objects.requireNonNull(block, "block"));
        }
    }

    public static boolean isBonemealDisabled(BlockState state) {
        return BONEMEAL_DISABLED_BLOCKS.contains(state.getBlock());
    }

    public static void onBonemeal(BonemealEvent event) {
        if (isBonemealDisabled(event.getState())) {
            event.setCanceled(true);
        }
    }

    private static Block createBlock(RegistryWood wood, Wood.BlockType type, TfcWoodOptions options) {
        Block created;
        if (type == Wood.BlockType.SAPLING && options.usesDimensionSapling()) {
            created = new DimensionSaplingBlock(
                wood,
                ExtendedProperties.of(wood.woodColor())
                    .noCollission()
                    .randomTicks()
                    .strength(0)
                    .blockEntity(TFCBlockEntities.TICK_COUNTER),
                options.extraSaplingSoil(),
                options.bypassSaplingLight(),
                options.saplingAllowsSand()
            );
        } else {
            created = type.create(wood).get();
        }
        TfcWoodOptions.Flammability flammability = options.flammability();
        if (flammability != null && created instanceof IForgeBlockExtension extended) {
            extended.getExtendedProperties().flammable(flammability.encouragement(), flammability.flammability());
        }
        return created;
    }
}
