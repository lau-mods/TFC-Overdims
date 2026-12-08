package net.claustra01.tfcoverdims.common.blocks;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.blocks.rock.Rock;

import net.claustra01.tfcoverdims.api.rock.LooseRockBlock;
import net.claustra01.tfcoverdims.common.OverdimsRegistries;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;

public final class OverdimsBlocks {
    public static final DeferredRegister.Blocks BLOCKS = OverdimsRegistries.BLOCKS;
    public static final DeferredBlock<LooseRockBlock> LOOSE_NETHERRACK = OverdimsRocks.NETHERRACK.looseBlock();
    public static final DeferredBlock<LooseRockBlock> LOOSE_BLACKSTONE = OverdimsRocks.BLACKSTONE.looseBlock();
    public static final DeferredBlock<LooseRockBlock> LOOSE_END_STONE = OverdimsRocks.END_STONE.looseBlock();
    public static final DeferredBlock<Block> COBBLE_NETHERRACK = OverdimsRocks.NETHERRACK.block(Rock.BlockType.COBBLE);
    public static final DeferredBlock<Block> HARDENED_NETHERRACK = OverdimsRocks.NETHERRACK.block(Rock.BlockType.HARDENED);
    public static final DeferredBlock<Block> COBBLE_END_STONE = OverdimsRocks.END_STONE.block(Rock.BlockType.COBBLE);
    public static final DeferredBlock<Block> HARDENED_END_STONE = OverdimsRocks.END_STONE.block(Rock.BlockType.HARDENED);

    private OverdimsBlocks() {}
}
