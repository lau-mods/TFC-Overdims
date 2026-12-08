package net.claustra01.tfcoverdims.common.items;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.blocks.rock.Rock;

import net.claustra01.tfcoverdims.common.OverdimsRegistries;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;

public final class OverdimsItems {
    public static final DeferredRegister.Items ITEMS = OverdimsRegistries.ITEMS;
    public static final DeferredItem<BlockItem> LOOSE_NETHERRACK = OverdimsRocks.NETHERRACK.looseItem();
    public static final DeferredItem<BlockItem> LOOSE_BLACKSTONE = OverdimsRocks.BLACKSTONE.looseItem();
    public static final DeferredItem<BlockItem> LOOSE_END_STONE = OverdimsRocks.END_STONE.looseItem();
    public static final DeferredItem<BlockItem> COBBLE_NETHERRACK = OverdimsRocks.NETHERRACK.blockItem(Rock.BlockType.COBBLE);
    public static final DeferredItem<BlockItem> HARDENED_NETHERRACK = OverdimsRocks.NETHERRACK.blockItem(Rock.BlockType.HARDENED);
    public static final DeferredItem<BlockItem> COBBLE_END_STONE = OverdimsRocks.END_STONE.blockItem(Rock.BlockType.COBBLE);
    public static final DeferredItem<BlockItem> HARDENED_END_STONE = OverdimsRocks.END_STONE.blockItem(Rock.BlockType.HARDENED);
    public static final DeferredItem<Item> BLACKSTONE_BRICK = OverdimsRocks.BLACKSTONE.brickItem();
    public static final DeferredItem<Item> END_STONE_BRICK = OverdimsRocks.END_STONE.brickItem();

    private OverdimsItems() {}
}
