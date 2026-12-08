package net.claustra01.tfcoverdims.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.dries007.tfc.common.blocks.rock.Rock;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.rock.HardenUndersideFeature;
import net.claustra01.tfcoverdims.api.rock.TfcRockApi;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;

public final class OverdimsFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TFCOverdims.MOD_ID);
    public static final DeferredHolder<Feature<?>, HardenUndersideFeature> HARDEN_NETHER_CEILING =
        TfcRockApi.registerUndersideHardeningFeature(
            FEATURES,
            "harden_nether_ceiling",
            OverdimsRocks.NETHERRACK.getBlock(Rock.BlockType.RAW),
            OverdimsRocks.NETHERRACK.block(Rock.BlockType.HARDENED)
        );
    public static final DeferredHolder<Feature<?>, HardenUndersideFeature> HARDEN_END_UNDERSIDE =
        TfcRockApi.registerUndersideHardeningFeature(
            FEATURES,
            "harden_end_underside",
            OverdimsRocks.END_STONE.getBlock(Rock.BlockType.RAW),
            OverdimsRocks.END_STONE.block(Rock.BlockType.HARDENED)
        );

    private OverdimsFeatures() {}
}
