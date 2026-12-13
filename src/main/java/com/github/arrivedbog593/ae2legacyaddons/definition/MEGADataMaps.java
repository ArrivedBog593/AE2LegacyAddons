package com.github.arrivedbog593.ae2legacyaddons.definition;

import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.misc.CompressionOverride;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class MEGADataMaps {
    public static final DataMapType<Item, Item> COMPRESSION_OVERRIDE = DataMapType.builder(
                    MEGACells.makeId("compression_overrides"), Registries.ITEM, CompressionOverride.CODEC)
            .build();

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(COMPRESSION_OVERRIDE);
    }
}
