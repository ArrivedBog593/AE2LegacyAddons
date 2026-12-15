package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.client.item.StorageCellStateTintSource;
import appeng.core.AppEng;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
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

import java.util.List;
import java.util.stream.Stream;

/**
 * Item models of the Hard Drives: the drive's own texture (textures/item/[id].png) with AE2's status LED on top,
 * tinted by the drive's state as AE2's cells are. Also how each drive looks inside an ME Drive: a row
 * of AE2 Things' drive texture (ME item drives) or of AE2 MEGA Things' one for its type (the rest), as those mods drew
 * them.
 */
public class HardDriveModelProvider extends ModelProvider {
    private static final List<String> ME_TIERS = List.of("1k", "4k", "16k", "64k", "256k");
    private static final List<String> MEGA_TIERS = List.of("1m", "4m", "16m", "64m", "256m");

    public HardDriveModelProvider(PackOutput output) {
        super(output, AE2LegacyAddons.MOD_ID);
    }

    // MEGA's provider shares the namespace: each one generates only its own models, so neither checks the other's.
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
        for (var housing : HardDrives.getHousings()) {
            itemModels.generateFlatItem(housing.asItem(), ModelTemplates.FLAT_ITEM);
        }

        for (var drive : HardDrives.getDrives()) {
            var item = drive.asItem();
            var model = ModelLocationUtils.getModelLocation(item);
            itemModels.generateLayeredItem(
                    model,
                    new Material(AE2LegacyAddons.id("item/" + drive.item().id().getPath())),
                    new Material(AppEng.makeId("item/storage_cell_led")));
            itemModels.itemModelOutput.accept(
                    item,
                    ItemModelUtils.tintedModel(
                            model, ItemModelUtils.constantTint(-1), new StorageCellStateTintSource()));
            driveCell(blockModels, drive);
        }
    }

    private static void driveCell(BlockModelGenerators blockModels, HardDrives.Definition drive) {
        var mega = drive.housing().id().getPath().startsWith("mega_");
        var tier = (mega ? MEGA_TIERS : ME_TIERS).indexOf(drive.tier().namePrefix());
        String texture;
        int row;
        if (!mega && drive.keyTypeName().equals("item")) {
            // AE2 Things' texture: one row for every tier.
            texture = "hard_drive_item";
            row = 0;
        } else {
            // AE2 MEGA Things': 1M-256M from the top row, 1k-256k from the second.
            texture = "hard_drive_" + (mega ? "mega_" : "") + drive.keyTypeName();
            row = mega ? tier : tier + 1;
        }
        DriveCellModels.accept(
                blockModels,
                AE2LegacyAddons.id("block/drive/cells/" + drive.item().id().getPath()),
                AE2LegacyAddons.id("block/drive/cells/" + texture),
                row);
    }

    @NotNull
    @Override
    public String getName() {
        return "Hard Drive Models";
    }
}
