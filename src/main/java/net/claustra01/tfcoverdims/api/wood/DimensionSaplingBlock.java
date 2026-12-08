package net.claustra01.tfcoverdims.api.wood;

import java.util.Objects;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.dries007.tfc.common.blockentities.TickCounterBlockEntity;
import net.dries007.tfc.common.blocks.ExtendedProperties;
import net.dries007.tfc.common.blocks.wood.TFCSaplingBlock;
import net.dries007.tfc.util.registry.RegistryWood;

/**
 * TFC sapling supporting additional soil predicates and dimension-specific sky-light bypasses.
 */
public class DimensionSaplingBlock extends TFCSaplingBlock {
    private final Predicate<BlockState> extraSoil;
    private final Predicate<ServerLevel> bypassLight;

    public DimensionSaplingBlock(
        RegistryWood wood,
        ExtendedProperties properties,
        Predicate<BlockState> extraSoil,
        Predicate<ServerLevel> bypassLight
    ) {
        this(wood, properties, extraSoil, bypassLight, false);
    }

    public DimensionSaplingBlock(
        RegistryWood wood,
        ExtendedProperties properties,
        Predicate<BlockState> extraSoil,
        Predicate<ServerLevel> bypassLight,
        boolean allowsSand
    ) {
        super(wood.tree(), properties, wood.ticksToGrow(), allowsSand);
        this.extraSoil = Objects.requireNonNull(extraSoil, "extraSoil");
        this.bypassLight = Objects.requireNonNull(bypassLight, "bypassLight");
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return extraSoil.test(state) || super.mayPlaceOn(state, level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!bypassLight.test(level)) {
            super.randomTick(state, level, pos, random);
            return;
        }
        // Retain TFC's chance, area-loaded, and Calendar elapsed-ticks checks without requiring sky light.
        if (random.nextInt(7) == 0 && level.isAreaLoaded(pos, 1)
            && level.getBlockEntity(pos) instanceof TickCounterBlockEntity counter
            && counter.getTicksSinceUpdate() > getTicksToGrow()) {
            advanceTree(level, pos, state.setValue(STAGE, 1), random);
        }
    }
}
