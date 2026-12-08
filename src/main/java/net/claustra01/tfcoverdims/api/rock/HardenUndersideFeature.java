package net.claustra01.tfcoverdims.api.rock;

import java.util.Objects;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Replaces a single exposed layer of {@code raw} blocks directly above air or cave air with {@code hardened},
 * excluding structure bounding boxes.
 */
public class HardenUndersideFeature extends Feature<NoneFeatureConfiguration> {
    private final Supplier<? extends Block> raw;
    private final Supplier<? extends Block> hardened;

    public HardenUndersideFeature(
        Codec<NoneFeatureConfiguration> codec,
        Supplier<? extends Block> raw,
        Supplier<? extends Block> hardened
    ) {
        super(codec);
        this.raw = Objects.requireNonNull(raw, "raw");
        this.hardened = Objects.requireNonNull(hardened, "hardened");
    }

    public HardenUndersideFeature(
        Codec<NoneFeatureConfiguration> codec,
        Block raw,
        Supplier<? extends Block> hardened
    ) {
        this(codec, () -> Objects.requireNonNull(raw, "raw"), hardened);
    }

    public HardenUndersideFeature(Supplier<? extends Block> raw, Supplier<? extends Block> hardened) {
        this(NoneFeatureConfiguration.CODEC, raw, hardened);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        var structureManager = level.getLevel().structureManager();
        if (level instanceof WorldGenRegion region) {
            structureManager = structureManager.forWorldGenRegion(region);
        }
        var structures = structureManager.startsForStructure(chunk, structure -> true);
        Block rawBlock = raw.get();
        BlockState hardenedState = hardened.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                for (int y = level.getMinBuildHeight() + 1; y < level.getMaxBuildHeight(); y++) {
                    pos.set(x, y, z);
                    if (!level.getBlockState(pos).is(rawBlock)) {
                        continue;
                    }
                    var below = level.getBlockState(pos.below());
                    if ((below.is(Blocks.AIR) || below.is(Blocks.CAVE_AIR))
                        && structures.stream().noneMatch(start -> start.getBoundingBox().isInside(pos))) {
                        level.setBlock(pos, hardenedState, 2);
                    }
                }
            }
        }
        return true;
    }
}
