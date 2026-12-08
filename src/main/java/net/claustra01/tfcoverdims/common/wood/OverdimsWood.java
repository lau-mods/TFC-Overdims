package net.claustra01.tfcoverdims.common.wood;

import java.util.Locale;
import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.registry.RegistryWood;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.wood.TfcWoodMetadata;

public enum OverdimsWood implements RegistryWood {
    CRIMSON(MapColor.TERRACOTTA_RED, MapColor.COLOR_RED),
    WARPED(MapColor.TERRACOTTA_BLUE, MapColor.COLOR_BLUE);

    private final TfcWoodMetadata metadata;
    private final MapColor woodColor;
    private final MapColor barkColor;

    OverdimsWood(MapColor woodColor, MapColor barkColor) {
        this.metadata = TfcWoodMetadata.of(TFCOverdims.MOD_ID, name().toLowerCase(Locale.ROOT));
        this.woodColor = woodColor;
        this.barkColor = barkColor;
    }

    @Override public String getSerializedName() { return metadata.serializedName(); }
    @Override public MapColor woodColor() { return woodColor; }
    @Override public MapColor barkColor() { return barkColor; }
    @Override public TreeGrower tree() { return metadata.tree(); }
    @Override public Supplier<Integer> ticksToGrow() { return () -> 8 * ICalendar.CALENDAR_TICKS_IN_DAY; }
    @Override public int autumnIndex() { return 0; }
    @Override public boolean isConifer() { return true; }
    @Override public float getFlowerOffset() { return 0; }
    @Override public Supplier<Block> getBlock(Wood.BlockType type) { return OverdimsWoodBlocks.SETS.get(this).block(type); }
    @Override public BlockSetType getBlockSet() { return metadata.blockSet(); }
    @Override public WoodType getVanillaWoodType() { return metadata.woodType(); }
}
