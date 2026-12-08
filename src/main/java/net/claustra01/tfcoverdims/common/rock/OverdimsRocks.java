package net.claustra01.tfcoverdims.common.rock;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.dries007.tfc.common.blocks.rock.Rock;

import net.claustra01.tfcoverdims.api.rock.LooseRockBlock;
import net.claustra01.tfcoverdims.api.rock.TfcRockApi;
import net.claustra01.tfcoverdims.api.rock.TfcRockSet;
import net.claustra01.tfcoverdims.api.rock.TfcRockSpec;
import net.claustra01.tfcoverdims.common.OverdimsRegistries;

public final class OverdimsRocks {
    public static final TfcRockSet<LooseRockBlock> NETHERRACK = TfcRockApi.register(
        OverdimsRegistries.BLOCKS,
        OverdimsRegistries.ITEMS,
        TfcRockSpec.builder("netherrack", Rock.BASALT)
            .existingBlock(Rock.BlockType.RAW, Blocks.NETHERRACK)
            .existingBlock(Rock.BlockType.BRICKS, Blocks.NETHER_BRICKS)
            .existingBlock(Rock.BlockType.CRACKED_BRICKS, Blocks.CRACKED_NETHER_BRICKS)
            .existingBlock(Rock.BlockType.CHISELED, Blocks.CHISELED_NETHER_BRICKS)
            .existingBrickItem(() -> Items.NETHER_BRICK)
            .withLooseRock()
            .withCobble()
            .withHardened()
            .build()
    );

    public static final TfcRockSet<LooseRockBlock> BLACKSTONE = TfcRockApi.register(
        OverdimsRegistries.BLOCKS,
        OverdimsRegistries.ITEMS,
        TfcRockSpec.builder("blackstone", Rock.SLATE)
            .existingBlock(Rock.BlockType.RAW, Blocks.BLACKSTONE)
            .existingBlock(Rock.BlockType.SMOOTH, Blocks.POLISHED_BLACKSTONE)
            .existingBlock(Rock.BlockType.BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS)
            .existingBlock(Rock.BlockType.CRACKED_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS)
            .existingBlock(Rock.BlockType.CHISELED, Blocks.CHISELED_POLISHED_BLACKSTONE)
            .existingBlock(Rock.BlockType.PRESSURE_PLATE, Blocks.POLISHED_BLACKSTONE_PRESSURE_PLATE)
            .existingBlock(Rock.BlockType.BUTTON, Blocks.POLISHED_BLACKSTONE_BUTTON)
            .withLooseRock()
            .withBrickItem()
            .build()
    );

    public static final TfcRockSet<LooseRockBlock> END_STONE = TfcRockApi.register(
        OverdimsRegistries.BLOCKS,
        OverdimsRegistries.ITEMS,
        TfcRockSpec.builder("end_stone", Rock.LIMESTONE)
            .existingBlock(Rock.BlockType.RAW, Blocks.END_STONE)
            .existingBlock(Rock.BlockType.BRICKS, Blocks.END_STONE_BRICKS)
            .withLooseRock()
            .withBrickItem()
            .withCobble()
            .withHardened()
            .build()
    );

    private OverdimsRocks() {}

    public static void init() {}
}
