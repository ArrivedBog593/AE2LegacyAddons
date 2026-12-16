package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.AECapabilities;
import appeng.api.networking.GridServices;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEParts;
import appeng.core.localization.GuiText;
import appeng.items.materials.MaterialItem;
import appeng.items.storage.StorageTier;
import appeng.parts.automation.StackWorldBehaviors;
import com.buuz135.soulplied_energistics.applied.SoulAEKeyType;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.Function;

/**
 * Souls in the ME network: our counterpart of Applied Soul (Y_Xiao233, MIT), on Soulplied Energistics' soul key type.
 * Only touched with the soul mods loaded ({@code Addons.APPLIEDSOUL.isLoaded()}).
 *
 * <ul>
 * <li>Soulplied Energistics registers the key type, the storage bus and the interfaces' soul handler; import and
 * export buses (and pattern providers) are ours, as they were Applied Soul's.</li>
 * <li>Items: Applied Soul's 1k-256k cells and their housing ({@link AppSoulItems}), MEGA's 1M-256M soul cells.</li>
 * <li>The Soul Collector ({@link SoulCollectorBlockEntity}), widened by Range Cards.</li>
 * <li>The Soul Broadcast ({@link SoulBroadcastBlockEntity}): a Soul Surge fed from the network for machines linked
 * with the Broadcast Connect Tool; a mixin keeps Soul Surges off the machines it accelerates.</li>
 * <li>The Soul Card ({@link SoulCardService}): a part with it accelerates the block it faces, as 1-6 Soul Surges.</li>
 * </ul>
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class SoulIntegration implements IntegrationHelper {
    public static void init(IEventBus modEventBus) {
        SoulBlockEntities.DR.register(modEventBus);
        SoulMenus.DR.register(modEventBus);
        GridServices.register(SoulCardService.class, SoulCardService.class);
        modEventBus.addListener(SoulIntegration::commonSetup);
        modEventBus.addListener(SoulIntegration::registerCapabilities);

        StackWorldBehaviors.registerImportStrategy(SoulAEKeyType.TYPE, SoulImportStrategy::new);
        StackWorldBehaviors.registerExportStrategy(SoulAEKeyType.TYPE, SoulExportStrategy::new);
    }

    // Item factories, for the item definitions (which must not refer to the soul mods' classes themselves).

    public static Function<Item.Properties, Item> material() {
        return MaterialItem::new;
    }

    public static Function<Item.Properties, Item> cell(StorageTier tier) {
        return p -> new SoulCellItem(p, tier);
    }

    public static Function<BlockBehaviour.Properties, Block> collectorBlock() {
        return SoulCollectorBlock::new;
    }

    public static Function<BlockBehaviour.Properties, Block> broadcastBlock() {
        return SoulBroadcastBlock::new;
    }

    public static Function<Item.Properties, Item> connectTool() {
        return BroadcastConnectToolItem::new;
    }

    public static Function<Item.Properties, Item> soulCard() {
        return SoulCardItem::new;
    }

    // MEGA's 1M-256M soul cells.
    @Override
    public Function<Item.Properties, Item> createCell(StorageTier tier) {
        return cell(tier);
    }

    // Called by MEGACells' upgrade setup, on the main thread.
    @Override
    public void initUpgrades() {
        var storageCellGroup = GuiText.StorageCells.getTranslationKey();
        for (var cell : MEGAItems.getTieredCells()) {
            if (cell.keyType().equals("soul")) {
                addCellUpgrades(cell.item(), storageCellGroup);
            }
        }
        for (var cell : AppSoulItems.getCells()) {
            addCellUpgrades(cell, storageCellGroup);
        }

        Upgrades.add(AppSoulItems.RANGE_CARD, AppSoulBlocks.SOUL_COLLECTOR, SoulCollectorBlockEntity.RANGE_CARD_SLOTS);
        Upgrades.add(AppSoulItems.RANGE_CARD, AppSoulBlocks.SOUL_BROADCAST, SoulBroadcastBlockEntity.RANGE_CARD_SLOTS);

        // The Soul Card: in the parts that face a block, and in pattern providers (parts and blocks), which get
        // upgrade slots for it from our mixins (see PatternProviderUpgrades), one per card registered here. Grouped as
        // AE2 groups its own cards' machines, so that its tooltip lists kinds of machines, not each one twice (part and
        // block share a name).
        var ioBuses = GuiText.IOBuses.getTranslationKey();
        var interfaces = GuiText.Interface.getTranslationKey();
        var providers = MEGATranslations.PatternProviderGroup.getTranslationKey();
        addSoulCard(ioBuses, AEParts.IMPORT_BUS, AEParts.EXPORT_BUS);
        addSoulCard(interfaces, AEParts.INTERFACE, MEGAItems.MEGA_INTERFACE);
        addSoulCard(providers, AEParts.PATTERN_PROVIDER, MEGAItems.MEGA_PATTERN_PROVIDER, AEBlocks.PATTERN_PROVIDER,
                MEGABlocks.MEGA_PATTERN_PROVIDER);
        if (Addons.EXTENDEDAE.isLoaded()) {
            addSoulCard(interfaces, MEGAItems.MEGA_EXTENDED_INTERFACE, MEGAItems.MEGA_OVERSIZE_INTERFACE);
            addSoulCard(providers, MEGAItems.MEGA_EXTENDED_PATTERN_PROVIDER, MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER);
            // ExtendedAE's own: its buses are AE2's, its interfaces use AE2's logic, and its provider gets the slot
            // from our mixins (the part from ExPatternProviderPartMixin, the block from AE2's).
            addSoulCard(ioBuses, "extendedae", "ex_import_bus_part", "ex_export_bus_part", "precise_export_bus",
                    "threshold_export_bus", "tag_export_bus", "mod_export_bus");
            addSoulCard(interfaces, "extendedae", "ex_interface_part", "oversize_interface_part");
            addSoulCard(providers, "extendedae", "ex_pattern_provider_part", "ex_pattern_provider");
        }
        if (Addons.ADVANCEDAE.isLoaded()) {
            addSoulCard(providers, MEGAItems.MEGA_ADVANCED_PATTERN_PROVIDER,
                    MEGAItems.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER, MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER,
                    MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER);
            // AdvancedAE's own: its buses are AE2's export bus, its providers get the slot from our mixins.
            addSoulCard(ioBuses, "advanced_ae", "stock_export_bus_part", "import_export_bus_part",
                    "advanced_io_bus_part");
            addSoulCard(providers, "advanced_ae", "small_adv_pattern_provider_part", "adv_pattern_provider_part",
                    "small_adv_pattern_provider", "adv_pattern_provider");
        }
    }

    private static void addSoulCard(String group, ItemLike... machines) {
        for (var machine : machines) {
            Upgrades.add(AppSoulItems.SOUL_CARD, machine, 1, group);
        }
    }

    // Another mod's machines, by id, so as not to load its classes here.
    private static void addSoulCard(String group, String namespace, String... paths) {
        for (var path : paths) {
            BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(namespace, path))
                    .ifPresent(machine -> Upgrades.add(AppSoulItems.SOUL_CARD, machine, 1, group));
        }
    }

    private static void addCellUpgrades(ItemLike cell, String group) {
        Upgrades.add(AEItems.VOID_CARD, cell, 1, group);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> StorageCells.addCellHandler(SoulCellItem.HANDLER));
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST, SoulBlockEntities.SOUL_COLLECTOR.get(), (be, _) -> be);
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST, SoulBlockEntities.SOUL_BROADCAST.get(), (be, _) -> be);
    }
}
