package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.AppEng;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

public class OverrideModelProvider extends ModelProvider {
    private ItemModelGenerators itemModels;

    public OverrideModelProvider(PackOutput output) {
        super(output, MEGACells.MODID);
    }

    // This pack only overrides AE2's and other add-ons' own cell item models, not anything under MEGA's namespace,
    // so opt out of the strict coverage validation the base class would otherwise enforce.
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
        this.itemModels = itemModels;
        cells("item", AppEng.MOD_ID);
        cells("fluid", AppEng.MOD_ID);

        // Applied Mekanistics' chemical cells, Applied Soul's soul cells and Applied Botanics' mana cells are ours now.
        cells("chemical", MEGACells.MODID);
        cells("soul", MEGACells.MODID);
        cells("mana", MEGACells.MODID);
        cells("source", Addons.ARSENG);
        cells("experience", Addons.APPEX);
    }

    private void cells(String keyType, Addons addon) {
        cells(keyType, addon.getModId());
    }

    private void cells(String keyType, String namespace) {

        for (var tier : List.of("1k", "4k", "16k", "64k", "256k")) {
            var cell = Identifier.fromNamespaceAndPath(namespace, keyType + "_storage_cell_" + tier);
            var target = cell.withPrefix("item/");
            itemModels.generateLayeredItem(
                    target,
                    new Material(Identifier.fromNamespaceAndPath(namespace, "item/" + keyType + "_cell_housing")),
                    new Material(AppEng.makeId("item/storage_cell_led")),
                    new Material(AppEng.makeId("item/storage_cell_side_" + tier)));
        }
    }

    @NotNull
    @Override
    public String getName() {
        return "Item Models (Classic Cell Colours)";
    }
}
