package net.claustra01.tfcoverdims.api.datagen;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;

import net.dries007.tfc.common.blocks.rock.Rock;

import net.claustra01.tfcoverdims.api.rock.TfcRockSet;
import net.claustra01.tfcoverdims.api.wood.TfcWoodSet;

/**
 * Pattern-based asset generation for {@link TfcRockSet} and {@link TfcWoodSet} definitions.
 *
 * <p>Wood blockstates and models are derived from TFC's {@code oak} assets on the datagen
 * classpath. Only the wood-specific namespace and name are rewritten, so generic TFC parents
 * such as {@code tfc:block/barrel} stay shared. Rock models are small enough to build directly.</p>
 */
public final class TfcAssetData {
    private static final Pattern WOOD_ASSET_REFERENCE = Pattern.compile("tfc:(?:block|item)/wood/[^\"\\\\]*");

    private static final List<String> WOOD_ASSET_PATHS = List.of(
        "blockstates/wood/axle/oak.json",
        "blockstates/wood/barrel/oak.json",
        "blockstates/wood/bladed_axle/oak.json",
        "blockstates/wood/bookshelf/oak.json",
        "blockstates/wood/button/oak.json",
        "blockstates/wood/chest/oak.json",
        "blockstates/wood/clutch/oak.json",
        "blockstates/wood/crate/oak.json",
        "blockstates/wood/door/oak.json",
        "blockstates/wood/encased_axle/oak.json",
        "blockstates/wood/fallen_leaves/oak.json",
        "blockstates/wood/fence/oak.json",
        "blockstates/wood/fence_gate/oak.json",
        "blockstates/wood/gear_box/oak.json",
        "blockstates/wood/horizontal_support/oak.json",
        "blockstates/wood/leaves/oak.json",
        "blockstates/wood/lectern/oak.json",
        "blockstates/wood/log/oak.json",
        "blockstates/wood/log_fence/oak.json",
        "blockstates/wood/loom/oak.json",
        "blockstates/wood/planks/oak.json",
        "blockstates/wood/planks/oak_slab.json",
        "blockstates/wood/planks/oak_stairs.json",
        "blockstates/wood/potted_sapling/oak.json",
        "blockstates/wood/pressure_plate/oak.json",
        "blockstates/wood/sapling/oak.json",
        "blockstates/wood/scribing_table/oak.json",
        "blockstates/wood/sewing_table/oak.json",
        "blockstates/wood/shelf/oak.json",
        "blockstates/wood/sign/oak.json",
        "blockstates/wood/sluice/oak.json",
        "blockstates/wood/stripped_log/oak.json",
        "blockstates/wood/stripped_wood/oak.json",
        "blockstates/wood/tool_rack/oak.json",
        "blockstates/wood/trapdoor/oak.json",
        "blockstates/wood/trapped_chest/oak.json",
        "blockstates/wood/twig/oak.json",
        "blockstates/wood/vertical_support/oak.json",
        "blockstates/wood/wall_sign/oak.json",
        "blockstates/wood/water_wheel/oak.json",
        "blockstates/wood/windmill/oak.json",
        "blockstates/wood/wood/oak.json",
        "blockstates/wood/workbench/oak.json",
        "models/block/wood/axle/oak.json",
        "models/block/wood/barrel/oak.json",
        "models/block/wood/barrel/oak_side.json",
        "models/block/wood/barrel/oak_side_rack.json",
        "models/block/wood/barrel_sealed/oak.json",
        "models/block/wood/barrel_sealed/oak_side.json",
        "models/block/wood/barrel_sealed/oak_side_rack.json",
        "models/block/wood/bladed_axle/oak.json",
        "models/block/wood/bookshelf/oak.json",
        "models/block/wood/bookshelf/oak_empty_bottom_left.json",
        "models/block/wood/bookshelf/oak_empty_bottom_mid.json",
        "models/block/wood/bookshelf/oak_empty_bottom_right.json",
        "models/block/wood/bookshelf/oak_empty_top_left.json",
        "models/block/wood/bookshelf/oak_empty_top_mid.json",
        "models/block/wood/bookshelf/oak_empty_top_right.json",
        "models/block/wood/bookshelf/oak_inventory.json",
        "models/block/wood/bookshelf/oak_occupied_bottom_left.json",
        "models/block/wood/bookshelf/oak_occupied_bottom_mid.json",
        "models/block/wood/bookshelf/oak_occupied_bottom_right.json",
        "models/block/wood/bookshelf/oak_occupied_top_left.json",
        "models/block/wood/bookshelf/oak_occupied_top_mid.json",
        "models/block/wood/bookshelf/oak_occupied_top_right.json",
        "models/block/wood/button/oak.json",
        "models/block/wood/button/oak_inventory.json",
        "models/block/wood/button/oak_pressed.json",
        "models/block/wood/chest/oak.json",
        "models/block/wood/clutch/oak.json",
        "models/block/wood/clutch/oak_powered.json",
        "models/block/wood/crate/oak.json",
        "models/block/wood/door/oak_bottom_left.json",
        "models/block/wood/door/oak_bottom_left_open.json",
        "models/block/wood/door/oak_bottom_right.json",
        "models/block/wood/door/oak_bottom_right_open.json",
        "models/block/wood/door/oak_top_left.json",
        "models/block/wood/door/oak_top_left_open.json",
        "models/block/wood/door/oak_top_right.json",
        "models/block/wood/door/oak_top_right_open.json",
        "models/block/wood/encased_axle/oak.json",
        "models/block/wood/fallen_leaves/oak_height10.json",
        "models/block/wood/fallen_leaves/oak_height12.json",
        "models/block/wood/fallen_leaves/oak_height14.json",
        "models/block/wood/fallen_leaves/oak_height2.json",
        "models/block/wood/fallen_leaves/oak_height4.json",
        "models/block/wood/fallen_leaves/oak_height6.json",
        "models/block/wood/fallen_leaves/oak_height8.json",
        "models/block/wood/fence/oak_inventory.json",
        "models/block/wood/fence/oak_post.json",
        "models/block/wood/fence/oak_side.json",
        "models/block/wood/fence_gate/oak.json",
        "models/block/wood/fence_gate/oak_open.json",
        "models/block/wood/fence_gate/oak_wall.json",
        "models/block/wood/fence_gate/oak_wall_open.json",
        "models/block/wood/gear_box_face/oak.json",
        "models/block/wood/gear_box_port/oak.json",
        "models/block/wood/leaves/bare/oak.json",
        "models/block/wood/leaves/blooming/oak.json",
        "models/block/wood/leaves/oak.json",
        "models/block/wood/leaves/oak_dynamic.json",
        "models/block/wood/leaves/dense_leaves/oak.json",
        "models/block/wood/leaves/sparse_leaves/oak.json",
        "models/block/wood/lectern/oak.json",
        "models/block/wood/log/oak.json",
        "models/block/wood/log_fence/oak_inventory.json",
        "models/block/wood/log_fence/oak_post.json",
        "models/block/wood/log_fence/oak_side.json",
        "models/block/wood/loom/oak.json",
        "models/block/wood/planks/oak.json",
        "models/block/wood/planks/oak_slab.json",
        "models/block/wood/planks/oak_slab_top.json",
        "models/block/wood/planks/oak_stairs.json",
        "models/block/wood/planks/oak_stairs_inner.json",
        "models/block/wood/planks/oak_stairs_outer.json",
        "models/block/wood/potted_sapling/oak.json",
        "models/block/wood/pressure_plate/oak.json",
        "models/block/wood/pressure_plate/oak_down.json",
        "models/block/wood/sapling/oak.json",
        "models/block/wood/scribing_table/oak.json",
        "models/block/wood/sewing_table/oak.json",
        "models/block/wood/shelf/oak.json",
        "models/block/wood/sign/oak_particle.json",
        "models/block/wood/sluice/oak_lower.json",
        "models/block/wood/sluice/oak_upper.json",
        "models/block/wood/stripped_log/oak.json",
        "models/block/wood/stripped_wood/oak.json",
        "models/block/wood/support/oak_connection.json",
        "models/block/wood/support/oak_horizontal.json",
        "models/block/wood/support/oak_inventory.json",
        "models/block/wood/support/oak_vertical.json",
        "models/block/wood/tool_rack/oak.json",
        "models/block/wood/trapdoor/oak_bottom.json",
        "models/block/wood/trapdoor/oak_open.json",
        "models/block/wood/trapdoor/oak_top.json",
        "models/block/wood/trapped_chest/oak.json",
        "models/block/wood/twig/oak.json",
        "models/block/wood/water_wheel/oak.json",
        "models/block/wood/wood/oak.json",
        "models/block/wood/workbench/oak.json",
        "models/item/wood/axle/oak.json",
        "models/item/wood/barrel/oak.json",
        "models/item/wood/bladed_axle/oak.json",
        "models/item/wood/bookshelf/oak.json",
        "models/item/wood/button/oak.json",
        "models/item/wood/chest/oak.json",
        "models/item/wood/clutch/oak.json",
        "models/item/wood/crate/oak.json",
        "models/item/wood/door/oak.json",
        "models/item/wood/encased_axle/oak.json",
        "models/item/wood/fallen_leaves/oak.json",
        "models/item/wood/fence/oak.json",
        "models/item/wood/fence_gate/oak.json",
        "models/item/wood/gear_box/oak.json",
        "models/item/wood/leaves/oak.json",
        "models/item/wood/lectern/oak.json",
        "models/item/wood/log/oak.json",
        "models/item/wood/log_fence/oak.json",
        "models/item/wood/loom/oak.json",
        "models/item/wood/lumber/oak.json",
        "models/item/wood/planks/oak.json",
        "models/item/wood/planks/oak_slab.json",
        "models/item/wood/planks/oak_stairs.json",
        "models/item/wood/pressure_plate/oak.json",
        "models/item/wood/sapling/oak.json",
        "models/item/wood/scribing_table/oak.json",
        "models/item/wood/sewing_table/oak.json",
        "models/item/wood/shelf/oak.json",
        "models/item/wood/sign/oak.json",
        "models/item/wood/sluice/oak.json",
        "models/item/wood/stripped_log/oak.json",
        "models/item/wood/stripped_wood/oak.json",
        "models/item/wood/support/oak.json",
        "models/item/wood/tool_rack/oak.json",
        "models/item/wood/trapdoor/oak.json",
        "models/item/wood/trapped_chest/oak.json",
        "models/item/wood/twig/oak.json",
        "models/item/wood/water_wheel/oak.json",
        "models/item/wood/wood/oak.json",
        "models/item/wood/workbench/oak.json"
    );

    private TfcAssetData() {}

    @FunctionalInterface
    public interface Output {
        void accept(ResourceLocation path, JsonElement json);
    }

    public static void addRock(TfcRockSet<?> rock, TfcRockDataOptions options, Output output) {
        Objects.requireNonNull(rock, "rock");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");
        if (!options.assets()) {
            return;
        }

        String namespace = rock.id().getNamespace();
        rock.optionalLooseBlock().ifPresent(loose -> {
            String path = loose.getId().getPath();
            output.accept(assetId(namespace, "blockstates/" + path), looseBlockstate(namespace, path));
            output.accept(assetId(namespace, "models/item/" + path), generatedItem(namespace + ":item/" + path));
        });

        String rawTexture = TfcRockData.ownBlock(rock, Rock.BlockType.RAW)
            .map(TfcAssetData::blockTexture)
            .orElse(null);
        rock.optionalBlock(Rock.BlockType.COBBLE).ifPresent(holder ->
            addCube(output, namespace, holder.getId().getPath(), namespace + ":block/" + holder.getId().getPath()));
        rock.optionalBlock(Rock.BlockType.HARDENED).ifPresent(holder -> {
            String path = holder.getId().getPath();
            addCube(output, namespace, path, rawTexture != null ? rawTexture : namespace + ":block/" + path);
        });
        rock.optionalBrickItem().ifPresent(item -> {
            String path = item.getId().getPath();
            output.accept(assetId(namespace, "models/item/" + path), generatedItem(namespace + ":item/" + path));
        });
    }

    public static void addWood(TfcWoodSet<?> wood, TfcWoodDataOptions options, Output output) {
        Objects.requireNonNull(wood, "wood");
        Objects.requireNonNull(options, "options");
        Objects.requireNonNull(output, "output");
        if (!options.assets()) {
            return;
        }

        String namespace = wood.id().getNamespace();
        String name = wood.wood().getSerializedName();
        for (String sourcePath : WOOD_ASSET_PATHS) {
            String targetPath = sourcePath.replace("oak", name);
            String text = remapWoodAsset(readTfcAsset(sourcePath), namespace, name, targetPath);
            JsonElement json = JsonParser.parseString(text);
            if (json.isJsonObject()) {
                addRenderType(json.getAsJsonObject(), targetPath);
            }
            output.accept(assetId(namespace, withoutJson(targetPath)), json);
        }
    }

    private static JsonObject looseBlockstate(String namespace, String path) {
        JsonObject variants = new JsonObject();
        for (int count = 1; count <= 4; count++) {
            JsonArray rotations = new JsonArray();
            for (int y : new int[] {0, 90, 180, 270}) {
                JsonObject variant = new JsonObject();
                variant.addProperty("model", namespace + ":block/" + path + "_" + count);
                variant.addProperty("y", y);
                rotations.add(variant);
            }
            variants.add("count=" + count, rotations);
        }
        JsonObject root = new JsonObject();
        root.add("variants", variants);
        return root;
    }

    private static JsonObject generatedItem(String texture) {
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", texture);
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");
        root.add("textures", textures);
        return root;
    }

    private static void addCube(Output output, String namespace, String path, String texture) {
        JsonObject stateVariants = new JsonObject();
        JsonObject stateVariant = new JsonObject();
        stateVariant.addProperty("model", namespace + ":block/" + path);
        stateVariants.add("", stateVariant);
        JsonObject state = new JsonObject();
        state.add("variants", stateVariants);
        output.accept(assetId(namespace, "blockstates/" + path), state);

        JsonObject textures = new JsonObject();
        textures.addProperty("all", texture);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_all");
        model.add("textures", textures);
        output.accept(assetId(namespace, "models/block/" + path), model);

        JsonObject item = new JsonObject();
        item.addProperty("parent", namespace + ":block/" + path);
        output.accept(assetId(namespace, "models/item/" + path), item);
    }

    private static String remapWoodAsset(String text, String namespace, String wood, String targetPath) {
        Matcher matcher = WOOD_ASSET_REFERENCE.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String reference = matcher.group();
            if (reference.contains("oak")) {
                reference = reference
                    .replace("tfc:block/wood/", namespace + ":block/wood/")
                    .replace("tfc:item/wood/", namespace + ":item/wood/")
                    .replace("oak", wood);
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(reference));
        }
        matcher.appendTail(result);
        String remapped = result.toString();
        if (targetPath.equals("models/item/wood/sign/" + wood + ".json")) {
            remapped = remapped.replace("tfc:item/wood/sign_head_overlay",
                namespace + ":item/wood/sign_head_overlay");
        }
        return remapped;
    }

    private static void addRenderType(JsonObject model, String path) {
        String relative = path.substring("models/block/wood/".length());
        String renderType = null;
        if (relative.startsWith("barrel/") || relative.startsWith("barrel_sealed/")
            || relative.startsWith("clutch/") || relative.startsWith("door/")
            || relative.startsWith("encased_axle/") || relative.startsWith("gear_box_face/")
            || relative.startsWith("gear_box_port/") || relative.startsWith("sapling/")
            || relative.startsWith("potted_sapling/") || relative.startsWith("leaves/bare/")
            || relative.startsWith("trapdoor/")) {
            renderType = "minecraft:cutout";
        } else if (relative.startsWith("leaves/")) {
            renderType = "minecraft:cutout_mipped";
        }
        if (renderType != null) {
            model.addProperty("render_type", renderType);
        }
    }

    private static String readTfcAsset(String path) {
        var tfc = ModList.get().getModFileById("tfc");
        if (tfc == null) {
            throw new IllegalStateException("TFC must be loaded for wood asset datagen");
        }
        Path resource = tfc.getFile().findResource("assets/tfc/" + path);
        if (resource == null) {
            throw new IllegalStateException("Missing TFC asset: " + path);
        }
        try {
            return Files.readString(resource, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read TFC asset: " + path, exception);
        }
    }

    private static String blockTexture(Block block) {
        ResourceLocation key = BuiltInRegistries.BLOCK.getKey(block);
        return key.getNamespace() + ":block/" + key.getPath();
    }

    private static ResourceLocation assetId(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    private static String withoutJson(String path) {
        return path.endsWith(".json") ? path.substring(0, path.length() - 5) : path;
    }
}
