package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.core.definitions.ItemDefinition;
import appeng.items.storage.StorageTier;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismIntegration;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Applied Mekanistics' items, brought back as part of this mod: 1k-256k chemical cells and portable cells, their
 * housing and the chemical P2P tunnel. Without a supported Mekanism they are inert placeholders
 * ({@link DummyIntegrationItem}), so that they survive in worlds and inventories until Mekanism is back.
 *
 * <p>The lambdas calling MekanismIntegration must stay lambdas: a method reference would resolve MekanismIntegration
 * (and so Mekanism's classes) as soon as this class initializes, even without Mekanism.
 */
@SuppressWarnings("Convert2MethodRef")
public final class AppMekItems {
    public static final DeferredRegister.Items DR = DeferredRegister.createItems(AE2LegacyAddons.MOD_ID);

    private static final List<ItemDefinition<?>> ITEMS = new ArrayList<>();
    private static final List<Cell> CELLS = new ArrayList<>();

    private static final List<StorageTier> TIERS = List.of(
            StorageTier.SIZE_1K, StorageTier.SIZE_4K, StorageTier.SIZE_16K, StorageTier.SIZE_64K, StorageTier.SIZE_256K);

    public static final ItemDefinition<?> CHEMICAL_CELL_HOUSING =
            item("ME Chemical Cell Housing", "chemical_cell_housing", () -> MekanismIntegration.material());

    static {
        for (var tier : TIERS) {
            cell(tier, false);
        }
        for (var tier : TIERS) {
            cell(tier, true);
        }
    }

    public static final ItemDefinition<?> CHEMICAL_P2P_TUNNEL =
            item("Chemical P2P Tunnel", "chemical_p2p_tunnel", () -> MekanismIntegration.p2pTunnel());

    /**
     * One chemical cell: its item, its tier (and so its capacity and storage component), and whether it is the
     * portable one.
     */
    public record Cell(ItemDefinition<?> item, StorageTier tier, boolean portable) {}

    private AppMekItems() {}

    public static List<ItemDefinition<?>> getItems() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static List<Cell> getCells() {
        return Collections.unmodifiableList(CELLS);
    }

    private static void cell(StorageTier tier, boolean portable) {
        var size = tier.namePrefix();
        var definition = portable
                ? item(size + " Portable Chemical Cell", "portable_chemical_cell_" + size,
                        () -> MekanismIntegration.portableCell(tier))
                : item(size + " ME Chemical Storage Cell", "chemical_storage_cell_" + size,
                        () -> MekanismIntegration.cell(tier));
        CELLS.add(new Cell(definition, tier, portable));
    }

    // The factory is only asked for with Mekanism loaded: until then no class that refers to Mekanism is touched.
    private static ItemDefinition<?> item(
            String englishName, String id, Supplier<Function<Item.Properties, Item>> factory) {
        var definition = new ItemDefinition<>(
                englishName,
                DR.registerItem(
                        id.toLowerCase(Locale.ROOT),
                        p -> Addons.MEKANISM.isLoaded()
                                ? factory.get().apply(p)
                                : new DummyIntegrationItem(p, Addons.MEKANISM)));
        ITEMS.add(definition);
        return definition;
    }
}
