package net.claustra01.tfcoverdims.common.blocks;

import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.claustra01.tfcoverdims.api.rock.LooseRockBlock;
import net.claustra01.tfcoverdims.common.OverdimsRegistries;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;

public final class OverdimsBlocks {
    public static final DeferredRegister.Blocks BLOCKS = OverdimsRegistries.BLOCKS;
    public static final DeferredBlock<LooseRockBlock> LOOSE_NETHERRACK = OverdimsRocks.NETHERRACK.looseBlock();
    public static final DeferredBlock<LooseRockBlock> LOOSE_BLACKSTONE = OverdimsRocks.BLACKSTONE.looseBlock();
    public static final DeferredBlock<LooseRockBlock> LOOSE_END_STONE = OverdimsRocks.END_STONE.looseBlock();
    public static final DeferredBlock<Block> COBBLE_NETHERRACK = OverdimsRocks.NETHERRACK.cobbleBlock();
    public static final DeferredBlock<Block> HARDENED_NETHERRACK = OverdimsRocks.NETHERRACK.hardenedBlock();
    public static final DeferredBlock<Block> COBBLE_END_STONE = OverdimsRocks.END_STONE.cobbleBlock();
    public static final DeferredBlock<Block> HARDENED_END_STONE = OverdimsRocks.END_STONE.hardenedBlock();

    private OverdimsBlocks() {}
}
