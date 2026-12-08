package net.claustra01.tfcoverdims.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.rock.TfcRockApi;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;

public final class OverdimsFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, TFCOverdims.MOD_ID);

    static {
        TfcRockApi.registerUndersideHardeningFeature(
            FEATURES,
            "harden_nether_ceiling",
            () -> Blocks.NETHERRACK,
            OverdimsRocks.NETHERRACK.hardenedBlock()
        );
        TfcRockApi.registerUndersideHardeningFeature(
            FEATURES,
            "harden_end_underside",
            () -> Blocks.END_STONE,
            OverdimsRocks.END_STONE.hardenedBlock()
        );
    }

    private OverdimsFeatures() {}
}
