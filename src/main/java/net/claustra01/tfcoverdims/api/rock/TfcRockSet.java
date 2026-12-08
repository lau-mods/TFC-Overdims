package net.claustra01.tfcoverdims.api.rock;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blocks.rock.Rock;
import net.dries007.tfc.common.blocks.rock.RockCategory;
import net.dries007.tfc.common.blocks.rock.RockDisplayCategory;
import net.dries007.tfc.util.registry.RegistryRock;

/**
 * Registered TFC rock family implementing {@link RegistryRock} by combining newly registered blocks,
 * reused existing blocks, and an existing {@link RegistryRock} baseline.
 */
public final class TfcRockSet<L extends LooseRockBlock> implements RegistryRock {
    private final ResourceLocation id;
    private final String name;
    private final RegistryRock baseRock;
    private final MapColor mapColor;
    private final Map<Rock.BlockType, Supplier<? extends Block>> existingBlocks;
    @Nullable
    private final Supplier<? extends Item> existingBrickItem;
    @Nullable
    private final DeferredBlock<L> looseBlock;
    @Nullable
    private final DeferredItem<BlockItem> looseItem;
    @Nullable
    private final DeferredItem<Item> brickItem;
    private final Map<Rock.BlockType, DeferredBlock<Block>> blocks;
    private final Map<Rock.BlockType, DeferredItem<BlockItem>> blockItems;

    TfcRockSet(
        ResourceLocation id,
        String name,
        RegistryRock baseRock,
        MapColor mapColor,
        Map<Rock.BlockType, Supplier<? extends Block>> existingBlocks,
        @Nullable Supplier<? extends Item> existingBrickItem,
        @Nullable DeferredBlock<L> looseBlock,
        @Nullable DeferredItem<BlockItem> looseItem,
        @Nullable DeferredItem<Item> brickItem,
        Map<Rock.BlockType, DeferredBlock<Block>> blocks,
        Map<Rock.BlockType, DeferredItem<BlockItem>> blockItems
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.baseRock = Objects.requireNonNull(baseRock, "baseRock");
        this.mapColor = Objects.requireNonNull(mapColor, "mapColor");
        Map<Rock.BlockType, Supplier<? extends Block>> existingBlockCopy = new EnumMap<>(Rock.BlockType.class);
        existingBlockCopy.putAll(Objects.requireNonNull(existingBlocks, "existingBlocks"));
        this.existingBlocks = Collections.unmodifiableMap(existingBlockCopy);
        this.existingBrickItem = existingBrickItem;
        this.looseBlock = looseBlock;
        this.looseItem = looseItem;
        this.brickItem = brickItem;
        this.blocks = Collections.unmodifiableMap(blocks);
        this.blockItems = Collections.unmodifiableMap(blockItems);
    }

    public ResourceLocation id() {
        return id;
    }

    public RegistryRock baseRock() {
        return baseRock;
    }

    public DeferredBlock<L> looseBlock() {
        if (looseBlock == null) {
            throw new IllegalStateException("No loose block registered for rock " + id);
        }
        return looseBlock;
    }

    public DeferredItem<BlockItem> looseItem() {
        if (looseItem == null) {
            throw new IllegalStateException("No loose item registered for rock " + id);
        }
        return looseItem;
    }

    public Optional<DeferredBlock<L>> optionalLooseBlock() {
        return Optional.ofNullable(looseBlock);
    }

    public Optional<DeferredItem<BlockItem>> optionalLooseItem() {
        return Optional.ofNullable(looseItem);
    }

    public DeferredItem<Item> brickItem() {
        if (brickItem == null) {
            throw new IllegalStateException("No dedicated brick item registered for rock " + id);
        }
        return brickItem;
    }

    public Optional<DeferredItem<Item>> optionalBrickItem() {
        return Optional.ofNullable(brickItem);
    }

    public Optional<Supplier<? extends Item>> brickItemSupplier() {
        if (brickItem != null) {
            return Optional.of(brickItem);
        }
        return Optional.ofNullable(existingBrickItem);
    }

    public DeferredBlock<Block> block(Rock.BlockType type) {
        DeferredBlock<Block> block = blocks.get(Objects.requireNonNull(type, "type"));
        if (block == null) {
            throw new IllegalStateException("No block of type " + type + " registered for rock " + id);
        }
        return block;
    }

    public Optional<DeferredBlock<Block>> optionalBlock(Rock.BlockType type) {
        return Optional.ofNullable(blocks.get(Objects.requireNonNull(type, "type")));
    }

    public DeferredItem<BlockItem> blockItem(Rock.BlockType type) {
        DeferredItem<BlockItem> item = blockItems.get(Objects.requireNonNull(type, "type"));
        if (item == null) {
            throw new IllegalStateException("No block item of type " + type + " registered for rock " + id);
        }
        return item;
    }

    public Optional<DeferredItem<BlockItem>> optionalBlockItem(Rock.BlockType type) {
        return Optional.ofNullable(blockItems.get(Objects.requireNonNull(type, "type")));
    }

    public Map<Rock.BlockType, DeferredBlock<Block>> blocks() {
        return blocks;
    }

    public Map<Rock.BlockType, DeferredItem<BlockItem>> blockItems() {
        return blockItems;
    }

    public Map<Rock.BlockType, Supplier<? extends Block>> existingBlocks() {
        return existingBlocks;
    }

    public Optional<Supplier<? extends Block>> existingBlock(Rock.BlockType type) {
        return Optional.ofNullable(existingBlocks.get(Objects.requireNonNull(type, "type")));
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public RockDisplayCategory displayCategory() {
        return baseRock.displayCategory();
    }

    @Override
    public RockCategory category() {
        return baseRock.category();
    }

    @Override
    public MapColor color() {
        return mapColor;
    }

    @Override
    public Supplier<? extends Block> getBlock(Rock.BlockType type) {
        if (type == Rock.BlockType.LOOSE && looseBlock != null) {
            return looseBlock;
        }
        DeferredBlock<Block> registered = blocks.get(type);
        if (registered != null) {
            return registered;
        }
        Supplier<? extends Block> existing = existingBlocks.get(type);
        if (existing != null) {
            return existing;
        }
        return baseRock.getBlock(type);
    }

    @Override
    public Supplier<? extends Block> getAnvil() {
        return baseRock.getAnvil();
    }

    @Override
    public Supplier<? extends SlabBlock> getSlab(Rock.BlockType type) {
        return baseRock.getSlab(type);
    }

    @Override
    public Supplier<? extends StairBlock> getStair(Rock.BlockType type) {
        return baseRock.getStair(type);
    }

    @Override
    public Supplier<? extends WallBlock> getWall(Rock.BlockType type) {
        return baseRock.getWall(type);
    }
}
