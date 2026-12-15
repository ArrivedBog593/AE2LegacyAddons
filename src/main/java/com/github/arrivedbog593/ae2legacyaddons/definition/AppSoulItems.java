package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.ItemDefinition;
import appeng.items.storage.StorageTier;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulIntegration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Applied Soul's items, brought back as part of this mod: 1k-256k soul cells and their housing, the Range Card,
 * the Ender Star and the Broadcast Connect Tool (its blocks are in {@link AppSoulBlocks}). Without the soul mods
 * (see {@link Addons#APPLIEDSOUL}) they are inert placeholders ({@link DummyIntegrationItem}), so that they survive in
 * worlds and inventories until those mods are back.
 *
 * <p>The lambdas calling SoulIntegration must stay lambdas: a method reference would resolve SoulIntegration (and so
 * the soul mods' classes) as soon as this class initializes, even without them.
 */
@SuppressWarnings("Convert2MethodRef")
public final class AppSoulItems {
    public static final DeferredRegister.Items DR = DeferredRegister.createItems(AE2LegacyAddons.MOD_ID);

    private static final List<ItemDefinition<?>> ITEMS = new ArrayList<>();
    private static final List<ItemDefinition<?>> CELLS = new ArrayList<>();

    private static final List<StorageTier> TIERS = List.of(
            StorageTier.SIZE_1K, StorageTier.SIZE_4K, StorageTier.SIZE_16K, StorageTier.SIZE_64K, StorageTier.SIZE_256K);

    public static final ItemDefinition<?> SOUL_CELL_HOUSING =
            item("ME Soul Cell Housing", "soul_cell_housing", () -> SoulIntegration.material());

    static {
        for (var tier : TIERS) {
            CELLS.add(item(
                    tier.namePrefix() + " ME Soul Storage Cell",
                    "soul_storage_cell_" + tier.namePrefix(),
                    () -> SoulIntegration.cell(tier)));
        }
    }

    public static final ItemDefinition<?> RANGE_CARD =
            item("Range Card", "range_card", () -> p -> Upgrades.createUpgradeCardItem(p));
    // A crafting material (Soul Collector, Soul Broadcast, Broadcast Connect Tool), with an enchantment glint.
    public static final ItemDefinition<?> ENDER_STAR = item(
            "Ender Star",
            "ender_star",
            () -> p -> new Item(p.component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));
    public static final ItemDefinition<?> BROADCAST_CONNECT_TOOL = item(
            "Broadcast Connect Tool", "broadcast_connect_tool", () -> SoulIntegration.connectTool());
    // Our own take on ME Soul Card (yrley): see SoulCardItem.
    public static final ItemDefinition<?> SOUL_CARD = item("Soul Card", "soul_card", () -> SoulIntegration.soulCard());

    private AppSoulItems() {}

    public static List<ItemDefinition<?>> getItems() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static List<ItemDefinition<?>> getCells() {
        return Collections.unmodifiableList(CELLS);
    }

    // The factory is only asked for with the soul mods loaded: until then no class that refers to them is touched.
    private static ItemDefinition<?> item(
            String englishName, String id, Supplier<Function<Item.Properties, Item>> factory) {
        var definition = new ItemDefinition<>(
                englishName,
                DR.registerItem(
                        id.toLowerCase(Locale.ROOT),
                        p -> Addons.APPLIEDSOUL.isLoaded()
                                ? factory.get().apply(p)
                                : new DummyIntegrationItem(p, Addons.APPLIEDSOUL)));
        ITEMS.add(definition);
        return definition;
    }
}
