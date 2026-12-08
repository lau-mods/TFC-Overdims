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
            .rawBlock(() -> Blocks.NETHERRACK)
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
            .rawBlock(() -> Blocks.BLACKSTONE)
            .withLooseRock()
            .withBrickItem()
            .build()
    );

    public static final TfcRockSet<LooseRockBlock> END_STONE = TfcRockApi.register(
        OverdimsRegistries.BLOCKS,
        OverdimsRegistries.ITEMS,
        TfcRockSpec.builder("end_stone", Rock.LIMESTONE)
            .rawBlock(() -> Blocks.END_STONE)
            .withLooseRock()
            .withBrickItem()
            .withCobble()
            .withHardened()
            .build()
    );

    private OverdimsRocks() {}

    public static void init() {}
}
