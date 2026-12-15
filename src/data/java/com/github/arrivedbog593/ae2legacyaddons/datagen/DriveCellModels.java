package com.github.arrivedbog593.ae2legacyaddons.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.resources.Identifier;

/**
 * How a cell or Hard Drive looks inside an ME Drive: a 6x2 slab showing one row of a drive texture, as AE2 draws its
 * cells. The textures stack one row per tier, two pixels high.
 */
final class DriveCellModels {
    private DriveCellModels() {}

    static void accept(BlockModelGenerators blockModels, Identifier model, Identifier texture, int row) {
        var textures = new JsonObject();
        textures.addProperty("cell", texture.toString());
        textures.addProperty("particle", texture.toString());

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
        blockModels.modelOutput.accept(model, () -> json);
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
}
