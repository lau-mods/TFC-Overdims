package net.claustra01.tfcoverdims.common;

import net.neoforged.neoforge.registries.DeferredRegister;

import net.claustra01.tfcoverdims.TFCOverdims;

public final class OverdimsRegistries {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TFCOverdims.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TFCOverdims.MOD_ID);

    private OverdimsRegistries() {}
}
