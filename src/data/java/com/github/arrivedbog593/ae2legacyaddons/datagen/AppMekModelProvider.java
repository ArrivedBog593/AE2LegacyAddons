package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.client.item.PortableCellColorTintSource;
import appeng.client.item.StorageCellStateTintSource;
import appeng.core.AppEng;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Models of Applied Mekanistics' items: the cells (their own texture with AE2's status LED, tinted by state as AE2's
 * cells are), the portable cells (layered like AE2's), the cells inside an ME Drive, and the chemical P2P tunnel.
 */
public class AppMekModelProvider extends ModelProvider {
    private static final List<String> TIERS = List.of("1k", "4k", "16k", "64k", "256k");

    private BlockModelGenerators blockModels;

    public AppMekModelProvider(PackOutput output) {
        super(output, AE2LegacyAddons.MOD_ID);
    }

    // Other providers share the namespace: each one generates only its own models, so none checks the others'.
    @NotNull
    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @NotNull
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(@NotNull BlockModelGenerators blockModels, @NotNull ItemModelGenerators itemModels) {
        this.blockModels = blockModels;

        itemModels.generateFlatItem(AppMekItems.CHEMICAL_CELL_HOUSING.asItem(), ModelTemplates.FLAT_ITEM);

        for (var cell : AppMekItems.getCells()) {
            var item = cell.item().asItem();
            var model = ModelLocationUtils.getModelLocation(item);
            var size = cell.tier().namePrefix();

            if (cell.portable()) {
                // MEGA's chemical housing, on AE2's portable cell parts.
                var layers = new LinkedHashMap<String, Identifier>();
                layers.put("layer0", AE2LegacyAddons.id("item/portable_cell_chemical_housing"));
                layers.put("layer1", AppEng.makeId("item/portable_cell_led"));
                layers.put("layer2", AppEng.makeId("item/portable_cell_screen"));
                layers.put("layer3", AppEng.makeId("item/portable_cell_side_" + size));
                rawModel(model, "minecraft:item/generated", layers);
                itemModels.itemModelOutput.accept(
                        item,
                        ItemModelUtils.tintedModel(
                                model,
                                ItemModelUtils.constantTint(-1),
                                new StorageCellStateTintSource(),
                                new PortableCellColorTintSource()));
            } else {
                itemModels.generateLayeredItem(
                        model,
                        new Material(AE2LegacyAddons.id("item/" + cell.item().id().getPath())),
                        new Material(AppEng.makeId("item/storage_cell_led")));
                itemModels.itemModelOutput.accept(
                        item,
                        ItemModelUtils.tintedModel(
                                model, ItemModelUtils.constantTint(-1), new StorageCellStateTintSource()));
                driveCell(cell.item().id().getPath(), TIERS.indexOf(size));
            }
        }

        p2pTunnel();
    }

    // A cell inside an ME Drive: one row of the drive texture per tier, as Applied Mekanistics drew them.
    private void driveCell(String id, int row) {
        var texture = AE2LegacyAddons.id("block/drive/cells/chemical_cells").toString();

        var textures = new JsonObject();
        textures.addProperty("cell", texture);
        textures.addProperty("particle", texture);

        var faces = new JsonObject();
        faces.add("north", face(0, row * 2, 6, row * 2 + 2));
        faces.add("up", face(6, row * 2, 0, row * 2 + 2));
        faces.add("down", face(6, row * 2, 0, row * 2 + 2));

        var element = new JsonObject();
        element.add("from", array(0, 0, 0));
        element.add("to", array(6, 2, 2));
        element.add("faces", faces);

        var elements = new JsonArray();
        elements.add(element);

        var json = new JsonObject();
        json.addProperty("ambientocclusion", false);
        json.add("textures", textures);
        json.add("elements", elements);
        blockModels.modelOutput.accept(AE2LegacyAddons.id("block/drive/cells/" + id), () -> json);
    }

    private static JsonObject face(int u1, int v1, int u2, int v2) {
        var face = new JsonObject();
        face.add("uv", array(u1, v1, u2, v2));
        face.addProperty("texture", "#cell");
        face.addProperty("cullface", "north");
        return face;
    }

    private static JsonArray array(int... values) {
        var array = new JsonArray();
        for (var value : values) {
            array.add(value);
        }
        return array;
    }

    // Like AE2's own tunnels: their base model with our type texture. The part's full model, with the frequency and
    // status overlays, is in assets/ae2legacyaddons/ae2/parts/chemical_p2p_tunnel.json: written by hand, since AE2's
    // part model output needs the real part item, which is a placeholder here (data runs go without Mekanism).
    private void p2pTunnel() {
        var tunnel = AppMekItems.CHEMICAL_P2P_TUNNEL;
        var type = AE2LegacyAddons.id("part/p2p_tunnel_chemical");
        var partModel = AE2LegacyAddons.id("part/p2p_tunnel_chemical");
        var itemModel = ModelLocationUtils.getModelLocation(tunnel.asItem());

        rawModel(partModel, "ae2:part/p2p_tunnel_base", Map.of("type", type));
        rawModel(itemModel, "ae2:item/p2p_tunnel_base", Map.of("type", type));
        blockModels.registerSimpleItemModel(tunnel.asItem(), itemModel);
    }

    private void rawModel(Identifier id, String parent, Map<String, Identifier> textures) {
        var texturesJson = new JsonObject();
        textures.forEach((slot, texture) -> texturesJson.addProperty(slot, texture.toString()));

        var json = new JsonObject();
        json.addProperty("parent", parent);
        json.add("textures", texturesJson);
        blockModels.modelOutput.accept(id, () -> json);
    }

    @NotNull
    @Override
    public String getName() {
        return "Applied Mekanistics Models";
    }
}
