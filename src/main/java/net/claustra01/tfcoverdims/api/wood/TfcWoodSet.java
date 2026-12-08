package net.claustra01.tfcoverdims.api.wood;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.registry.RegistryWood;

/**
 * Registered TFC wood family containing all 43 {@link Wood.BlockType} blocks and their items.
 */
public final class TfcWoodSet<W extends RegistryWood> {
    private final ResourceLocation id;
    private final W wood;
    private final Map<Wood.BlockType, DeferredBlock<Block>> blocks;
    private final Map<Wood.BlockType, DeferredItem<BlockItem>> blockItems;
    private final DeferredItem<Item> lumber;
    private final DeferredItem<StandingAndWallBlockItem> support;
    private final DeferredItem<SignItem> sign;

    TfcWoodSet(
        ResourceLocation id,
        W wood,
        Map<Wood.BlockType, DeferredBlock<Block>> blocks,
        Map<Wood.BlockType, DeferredItem<BlockItem>> blockItems,
        DeferredItem<Item> lumber,
        DeferredItem<StandingAndWallBlockItem> support,
        DeferredItem<SignItem> sign
    ) {
        this.id = Objects.requireNonNull(id, "id");
        this.wood = Objects.requireNonNull(wood, "wood");
        this.blocks = Collections.unmodifiableMap(blocks);
        this.blockItems = Collections.unmodifiableMap(blockItems);
        this.lumber = Objects.requireNonNull(lumber, "lumber");
        this.support = Objects.requireNonNull(support, "support");
        this.sign = Objects.requireNonNull(sign, "sign");
    }

    public ResourceLocation id() {
        return id;
    }

    public W wood() {
        return wood;
    }

    public Map<Wood.BlockType, DeferredBlock<Block>> blocks() {
        return blocks;
    }

    public DeferredBlock<Block> block(Wood.BlockType type) {
        return Objects.requireNonNull(blocks.get(type), () -> "Missing block type " + type + " for " + id);
    }

    public Map<Wood.BlockType, DeferredItem<BlockItem>> blockItems() {
        return blockItems;
    }

    public DeferredItem<Item> lumber() {
        return lumber;
    }

    public DeferredItem<StandingAndWallBlockItem> support() {
        return support;
    }

    public DeferredItem<SignItem> sign() {
        return sign;
    }
}
