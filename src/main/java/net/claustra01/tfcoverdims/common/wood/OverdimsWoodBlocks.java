package net.claustra01.tfcoverdims.common.wood;

import java.util.Arrays;
import java.util.Map;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;

import net.dries007.tfc.common.TFCTags;

import net.claustra01.tfcoverdims.api.wood.TfcWoodApi;
import net.claustra01.tfcoverdims.api.wood.TfcWoodOptions;
import net.claustra01.tfcoverdims.api.wood.TfcWoodSet;
import net.claustra01.tfcoverdims.common.OverdimsRegistries;

public final class OverdimsWoodBlocks {
    public static final Map<OverdimsWood, TfcWoodSet<OverdimsWood>> SETS = TfcWoodApi.registerSets(
        OverdimsRegistries.BLOCKS,
        OverdimsRegistries.ITEMS,
        Arrays.asList(OverdimsWood.values()),
        TfcWoodOptions.builder()
            .nonFlammable()
            .extraSaplingSoil(TFCTags.Blocks.TREE_GROWS_ON)
            .bypassSaplingLightIn(Level.NETHER)
            .build()
    );

    private OverdimsWoodBlocks() {}

    public static void register(IEventBus bus) {
        TfcWoodApi.attachModEvents(bus, SETS.values());
        TfcWoodApi.disableBonemeal(Blocks.CRIMSON_FUNGUS, Blocks.WARPED_FUNGUS);
    }
}
