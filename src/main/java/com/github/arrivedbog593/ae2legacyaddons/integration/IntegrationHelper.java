package com.github.arrivedbog593.ae2legacyaddons.integration;

import appeng.items.storage.StorageTier;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public interface IntegrationHelper {
    default Function<Item.Properties, Item> createCell(StorageTier tier) {
        throw new UnsupportedOperationException();
    }

    default Function<Item.Properties, Item> createPortable(StorageTier tier) {
        throw new UnsupportedOperationException();
    }

    default void initUpgrades() {}
}
