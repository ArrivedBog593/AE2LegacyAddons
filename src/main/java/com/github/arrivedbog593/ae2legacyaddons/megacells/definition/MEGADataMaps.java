package com.github.arrivedbog593.ae2legacyaddons.megacells.definition;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import com.github.arrivedbog593.ae2legacyaddons.megacells.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.megacells.misc.CompressionOverride;

public final class MEGADataMaps {
    public static final DataMapType<Item, Item> COMPRESSION_OVERRIDE = DataMapType.builder(
                    MEGACells.makeId("compression_overrides"), Registries.ITEM, CompressionOverride.CODEC)
            .build();

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(COMPRESSION_OVERRIDE);
    }
}
