package net.claustra01.tfcoverdims;

import net.dries007.tfc.config.TFCConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import net.claustra01.tfcoverdims.api.climate.TfcClimateApi;
import net.claustra01.tfcoverdims.api.wood.TfcWoodApi;
import net.claustra01.tfcoverdims.climate.OverdimsClimateModels;
import net.claustra01.tfcoverdims.common.OverdimsRegistries;
import net.claustra01.tfcoverdims.common.growth.CalendarGrowth;
import net.claustra01.tfcoverdims.common.items.OverdimsCreativeTabs;
import net.claustra01.tfcoverdims.common.rock.OverdimsRocks;
import net.claustra01.tfcoverdims.common.wood.OverdimsWoodBlocks;
import net.claustra01.tfcoverdims.datagen.OverdimsData;
import net.claustra01.tfcoverdims.loot.TfcLootReplacementModifier;
import net.claustra01.tfcoverdims.worldgen.OverdimsFeatures;

@Mod(TFCOverdims.MOD_ID)
public final class TFCOverdims {
    public static final String MOD_ID = "tfcoverdims";

    public TFCOverdims(IEventBus modBus) {
        CalendarGrowth.ATTACHMENTS.register(modBus);
        OverdimsWoodBlocks.register(modBus);
        OverdimsRocks.init();
        OverdimsRegistries.BLOCKS.register(modBus);
        OverdimsRegistries.ITEMS.register(modBus);
        OverdimsCreativeTabs.TABS.register(modBus);
        OverdimsClimateModels.register(modBus);
        OverdimsFeatures.FEATURES.register(modBus);
        TfcLootReplacementModifier.SERIALIZERS.register(modBus);
        modBus.addListener(OverdimsData::gather);
        NeoForge.EVENT_BUS.addListener(TFCOverdims::enableNetherPortals);
        NeoForge.EVENT_BUS.addListener(TfcClimateApi::applyClimateModel);
        NeoForge.EVENT_BUS.addListener(TfcWoodApi::onBonemeal);
    }

    private static void enableNetherPortals(ServerAboutToStartEvent event) {
        ModConfigSpec.BooleanValue portals = TFCConfig.SERVER.spec().getValues().get("general.enableNetherPortals");
        if (!portals.get()) {
            portals.set(true);
            portals.save();
        }
    }
}
