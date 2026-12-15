package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.client.item.StorageCellStateTintSource;
import appeng.core.AppEng;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

/**
 * Models of Applied Soul's items and blocks: the housing, the Range Card, the Ender Star, the
 * Broadcast Connect Tool, the Soul Card, the blocks (one texture on
 * every face), the cells (Applied Soul's textures with AE2's status LED, tinted by
 * state as AE2's cells are) and the cells inside an ME Drive.
 */
public class AppSoulModelProvider extends ModelProvider {
    public AppSoulModelProvider(PackOutput output) {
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
        itemModels.generateFlatItem(AppSoulItems.SOUL_CELL_HOUSING.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(AppSoulItems.RANGE_CARD.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(AppSoulItems.ENDER_STAR.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(AppSoulItems.BROADCAST_CONNECT_TOOL.asItem(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(AppSoulItems.SOUL_CARD.asItem(), ModelTemplates.FLAT_ITEM);

        for (var definition : AppSoulBlocks.getBlocks()) {
            var block = definition.block();
            blockModels.createTrivialCube(block);
            blockModels.registerSimpleItemModel(block, ModelLocationUtils.getModelLocation(block));
        }

        var cells = AppSoulItems.getCells();
        for (var row = 0; row < cells.size(); row++) {
            var cell = cells.get(row);
            var item = cell.asItem();
            var model = ModelLocationUtils.getModelLocation(item);
            itemModels.generateLayeredItem(
                    model,
                    new Material(AE2LegacyAddons.id("item/" + cell.id().getPath())),
                    new Material(AppEng.makeId("item/storage_cell_led")));
            itemModels.itemModelOutput.accept(
                    item,
                    ItemModelUtils.tintedModel(
                            model, ItemModelUtils.constantTint(-1), new StorageCellStateTintSource()));
            DriveCellModels.accept(
                    blockModels,
                    AE2LegacyAddons.id("block/drive/cells/" + cell.id().getPath()),
                    AE2LegacyAddons.id("block/drive/cells/soul_cells"),
                    row);
        }
    }

    @NotNull
    @Override
    public String getName() {
        return "Applied Soul Models";
    }
}
