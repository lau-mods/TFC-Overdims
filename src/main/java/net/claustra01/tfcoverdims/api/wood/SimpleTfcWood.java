package net.claustra01.tfcoverdims.api.wood;

import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.registry.RegistryWood;

/**
 * Concrete {@link RegistryWood} implementation for addons that prefer builders over custom enums.
 */
public final class SimpleTfcWood implements RegistryWood {
    private final TfcWoodMetadata metadata;
    private final MapColor woodColor;
    private final MapColor barkColor;
    private final Supplier<Integer> ticksToGrow;
    private final int autumnIndex;
    private final boolean conifer;
    private final float flowerOffset;
    @Nullable
    private Map<Wood.BlockType, DeferredBlock<Block>> blocks;

    private SimpleTfcWood(Builder builder) {
        this.metadata = builder.treeFeature != null
            ? TfcWoodMetadata.of(builder.modId, builder.name, builder.treeFeature)
            : TfcWoodMetadata.of(builder.modId, builder.name);
        this.woodColor = builder.woodColor;
        this.barkColor = builder.barkColor;
        this.ticksToGrow = builder.ticksToGrow;
        this.autumnIndex = builder.autumnIndex;
        this.conifer = builder.conifer;
        this.flowerOffset = builder.flowerOffset;
    }

    public static Builder builder(String modId, String name, MapColor woodColor, MapColor barkColor) {
        return new Builder(modId, name, woodColor, barkColor);
    }

    void bindBlocks(Map<Wood.BlockType, DeferredBlock<Block>> blocks) {
        this.blocks = Objects.requireNonNull(blocks, "blocks");
    }

    public TfcWoodMetadata metadata() {
        return metadata;
    }

    @Override
    public String getSerializedName() {
        return metadata.serializedName();
    }

    @Override
    public MapColor woodColor() {
        return woodColor;
    }

    @Override
    public MapColor barkColor() {
        return barkColor;
    }

    @Override
    public TreeGrower tree() {
        return metadata.tree();
    }

    @Override
    public Supplier<Integer> ticksToGrow() {
        return ticksToGrow;
    }

    @Override
    public int autumnIndex() {
        return autumnIndex;
    }

    @Override
    public boolean isConifer() {
        return conifer;
    }

    @Override
    public float getFlowerOffset() {
        return flowerOffset;
    }

    @Override
    public Supplier<Block> getBlock(Wood.BlockType type) {
        if (blocks == null) {
            throw new IllegalStateException("Wood blocks have not been registered for " + metadata.modId() + ":" + metadata.serializedName());
        }
        return Objects.requireNonNull(blocks.get(type), () -> "Missing block type " + type);
    }

    @Override
    public BlockSetType getBlockSet() {
        return metadata.blockSet();
    }

    @Override
    public WoodType getVanillaWoodType() {
        return metadata.woodType();
    }

    public static final class Builder {
        private final String modId;
        private final String name;
        private final MapColor woodColor;
        private final MapColor barkColor;
        @Nullable
        private ResourceKey<ConfiguredFeature<?, ?>> treeFeature;
        private Supplier<Integer> ticksToGrow = () -> 8 * ICalendar.CALENDAR_TICKS_IN_DAY;
        private int autumnIndex = 0;
        private boolean conifer = true;
        private float flowerOffset = 0f;

        private Builder(String modId, String name, MapColor woodColor, MapColor barkColor) {
            this.modId = Objects.requireNonNull(modId, "modId");
            this.name = Objects.requireNonNull(name, "name");
            this.woodColor = Objects.requireNonNull(woodColor, "woodColor");
            this.barkColor = Objects.requireNonNull(barkColor, "barkColor");
        }

        public Builder daysToGrow(int days) {
            if (days <= 0) {
                throw new IllegalArgumentException("days must be positive");
            }
            this.ticksToGrow = () -> days * ICalendar.CALENDAR_TICKS_IN_DAY;
            return this;
        }

        public Builder ticksToGrow(Supplier<Integer> ticksToGrow) {
            this.ticksToGrow = Objects.requireNonNull(ticksToGrow, "ticksToGrow");
            return this;
        }

        public Builder treeFeature(ResourceKey<ConfiguredFeature<?, ?>> treeFeature) {
            this.treeFeature = Objects.requireNonNull(treeFeature, "treeFeature");
            return this;
        }

        public Builder autumnIndex(int autumnIndex) {
            this.autumnIndex = autumnIndex;
            return this;
        }

        public Builder conifer(boolean conifer) {
            this.conifer = conifer;
            return this;
        }

        public Builder flowerOffset(float flowerOffset) {
            this.flowerOffset = flowerOffset;
            return this;
        }

        public SimpleTfcWood build() {
            return new SimpleTfcWood(this);
        }
    }
}
