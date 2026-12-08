package net.claustra01.tfcoverdims.client;

import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import net.dries007.tfc.client.extensions.ItemRendererExtension;
import net.dries007.tfc.client.render.blockentity.ChestItemRenderer;
import net.dries007.tfc.client.render.blockentity.TFCSignBlockEntityRenderer;
import net.dries007.tfc.common.blocks.wood.Wood;
import net.dries007.tfc.common.items.ChestBlockItem;

import net.claustra01.tfcoverdims.TFCOverdims;
import net.claustra01.tfcoverdims.api.wood.TfcWoodApi;
import net.claustra01.tfcoverdims.api.wood.TfcWoodSet;

@EventBusSubscriber(modid = TFCOverdims.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class WoodClientEvents {
    @SubscribeEvent
    public static void registerChestItemRenderers(RegisterClientExtensionsEvent event) {
        for (TfcWoodSet<?> set : TfcWoodApi.registeredWoods().values()) {
            registerChestItemRenderer(event, set, Wood.BlockType.CHEST);
            registerChestItemRenderer(event, set, Wood.BlockType.TRAPPED_CHEST);
        }
    }

    private static void registerChestItemRenderer(RegisterClientExtensionsEvent event, TfcWoodSet<?> set, Wood.BlockType type) {
        Item item = set.block(type).get().asItem();
        if (item instanceof ChestBlockItem chestItem && !event.isItemRegistered(item)) {
            event.registerItem(ItemRendererExtension.cached(() -> new ChestItemRenderer(chestItem)), item);
        }
    }

    @SubscribeEvent
    public static void registerSignModels(EntityRenderersEvent.RegisterLayerDefinitions event) {
        for (TfcWoodSet<?> set : TfcWoodApi.registeredWoods().values()) {
            var type = set.wood().getVanillaWoodType();
            TFCSignBlockEntityRenderer.MODELS.putIfAbsent(
                type,
                context -> SignRenderer.createSignModel(context.getModelSet(), type)
            );
        }
    }
}
