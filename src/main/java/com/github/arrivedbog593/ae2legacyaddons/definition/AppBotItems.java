package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.core.definitions.ItemDefinition;
import appeng.items.storage.StorageTier;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.BotaniaIntegration;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Applied Botanics' items, brought back as part of this mod: 1k-256k mana cells and portable cells, their housing
 * the mana P2P tunnel, and our creative mana cell.
 * Without Botania they are inert placeholders ({@link DummyIntegrationItem}), so that they survive in worlds and
 * inventories until Botania is back.
 *
 * <p>The lambdas calling BotaniaIntegration must stay lambdas: a method reference would resolve BotaniaIntegration (and
 * so Botania's classes) as soon as this class initializes, even without Botania.
 */
@SuppressWarnings("Convert2MethodRef")
public final class AppBotItems {
    public static final DeferredRegister.Items DR = DeferredRegister.createItems(AE2LegacyAddons.MOD_ID);

    private static final List<ItemDefinition<?>> ITEMS = new ArrayList<>();
    private static final List<Cell> CELLS = new ArrayList<>();
    private static final List<StorageTier> TIERS = List.of(
            StorageTier.SIZE_1K, StorageTier.SIZE_4K, StorageTier.SIZE_16K, StorageTier.SIZE_64K, StorageTier.SIZE_256K);

    public static final ItemDefinition<?> MANA_CELL_HOUSING =
            item("ME Mana Cell Housing", "mana_cell_housing", () -> BotaniaIntegration.material());

    public static final ItemDefinition<?> MANA_P2P_TUNNEL =
            item("Mana P2P Tunnel", "mana_p2p_tunnel", () -> BotaniaIntegration.p2pTunnel());

    // Ours: endless mana, only in creative.
    public static final ItemDefinition<?> CREATIVE_MANA_CELL = item(
            "Creative ME Mana Storage Cell", "creative_mana_storage_cell", () -> BotaniaIntegration.creativeCell());

    static {
        for (var tier : TIERS) {
            cell(tier, false);
        }
        for (var tier : TIERS) {
            cell(tier, true);
        }
    }

    /** One mana cell: its item, its tier (and so its capacity and storage component), and whether it is portable. */
    public record Cell(ItemDefinition<?> item, StorageTier tier, boolean portable) {}

    private AppBotItems() {}

    public static List<ItemDefinition<?>> getItems() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static List<Cell> getCells() {
        return Collections.unmodifiableList(CELLS);
    }

    private static void cell(StorageTier tier, boolean portable) {
        var size = tier.namePrefix();
        var definition = portable
                ? item(size + " Portable Mana Cell", "portable_mana_cell_" + size,
                        () -> BotaniaIntegration.portableCell(tier))
                : item(size + " ME Mana Storage Cell", "mana_storage_cell_" + size,
                        () -> BotaniaIntegration.cell(tier));
        CELLS.add(new Cell(definition, tier, portable));
    }

    // The factory is only asked for with Botania loaded: until then no class that refers to Botania is touched.
    private static ItemDefinition<?> item(
            String englishName, String id, Supplier<Function<Item.Properties, Item>> factory) {
        var definition = new ItemDefinition<>(
                englishName,
                DR.registerItem(
                        id.toLowerCase(Locale.ROOT),
                        p -> Addons.BOTANIA.isLoaded()
                                ? factory.get().apply(p)
                                : new DummyIntegrationItem(p, Addons.BOTANIA)));
        ITEMS.add(definition);
        return definition;
    }
}
