package com.github.arrivedbog593.ae2legacyaddons;

import appeng.api.AECapabilities;
import appeng.api.features.HotkeyAction;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.hotkeys.HotkeyActions;
import appeng.items.tools.powered.AbstractPortableCell;
import appeng.items.tools.powered.powersink.PoweredItemCapabilities;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlockEntities;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAComponents;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAConfig;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGADataMaps;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAMenus;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.RadioactiveCellItem;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.BulkCellItem;
import com.github.arrivedbog593.ae2legacyaddons.item.part.CellDockPart;
import com.github.arrivedbog593.ae2legacyaddons.item.part.MEGAInterfacePart;
import com.github.arrivedbog593.ae2legacyaddons.item.part.MEGAPatternProviderPart;
import com.github.arrivedbog593.ae2legacyaddons.misc.AssemblerAnimationPacket;
import com.github.arrivedbog593.ae2legacyaddons.misc.CompressionService;
import com.github.arrivedbog593.ae2legacyaddons.misc.SyncCompressionChainsPacket;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;

/**
 * MEGA Cells, merged into AE2 Legacy Addons from a fork of
 * <a href="https://github.com/62832/MEGACells">62832/MEGACells</a> (branch 26.1), by 90 and contributors.
 * No longer a mod of its own: {@link AE2LegacyAddons} calls {@link #init}, and everything is registered under the
 * {@value AE2LegacyAddons#MOD_ID} namespace.
 */
public final class MEGACells {
    public static final String MODID = AE2LegacyAddons.MOD_ID;

    private MEGACells() {}

    public static void init(IEventBus eventBus, ModContainer container) {
        MEGABlocks.DR.register(eventBus);
        MEGAItems.DR.register(eventBus);
        MEGABlockEntities.DR.register(eventBus);
        MEGAMenus.DR.register(eventBus);
        MEGAComponents.DR.register(eventBus);
        eventBus.addListener(MEGACells::initUpgrades);
        eventBus.addListener(MEGACells::initStorageCells);
        eventBus.addListener(MEGACells::initCapabilities);
        eventBus.addListener(MEGACells::initPartCapabilities);
        eventBus.addListener(MEGACells::initPacketHandlers);
        eventBus.addListener(MEGADataMaps::register);

        CompressionService.init();

        container.registerConfig(ModConfig.Type.COMMON, MEGAConfig.SPEC);
    }

    public static Identifier makeId(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    private static void initUpgrades(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var storageCellGroup = GuiText.StorageCells.getTranslationKey();
            var portableCellGroup = GuiText.PortableCells.getTranslationKey();
            var interfaceGroup = GuiText.Interface.getTranslationKey();
            var wirelessTerminalGroup = GuiText.WirelessTerminals.getTranslationKey();

            for (var cell : MEGAItems.getTieredCells()) {
                if (!(cell.keyType().equals("item") || cell.keyType().equals("fluid"))) {
                    continue;
                }

                Upgrades.add(AEItems.INVERTER_CARD, cell.item(), 1, storageCellGroup);
                Upgrades.add(AEItems.EQUAL_DISTRIBUTION_CARD, cell.item(), 1, storageCellGroup);
                Upgrades.add(AEItems.VOID_CARD, cell.item(), 1, storageCellGroup);

                if (cell.keyType().equals("item")) {
                    Upgrades.add(AEItems.FUZZY_CARD, cell.item(), 1, storageCellGroup);
                }

                if (cell.portable()) {
                    Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, cell.item(), 2, portableCellGroup);
                }
            }

            Upgrades.add(AEItems.CRAFTING_CARD, MEGABlocks.MEGA_INTERFACE, 1, interfaceGroup);
            Upgrades.add(AEItems.CRAFTING_CARD, MEGAItems.MEGA_INTERFACE, 1, interfaceGroup);
            Upgrades.add(AEItems.FUZZY_CARD, MEGABlocks.MEGA_INTERFACE, 1, interfaceGroup);
            Upgrades.add(AEItems.FUZZY_CARD, MEGAItems.MEGA_INTERFACE, 1, interfaceGroup);

            Upgrades.add(AEItems.SPEED_CARD, MEGABlocks.MEGA_MOLECULAR_ASSEMBLER, 5);

            Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, AEItems.WIRELESS_TERMINAL, 2, wirelessTerminalGroup);
            Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, AEItems.WIRELESS_CRAFTING_TERMINAL, 2, wirelessTerminalGroup);

            Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, AEItems.COLOR_APPLICATOR, 2);
            Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, AEItems.MATTER_CANNON, 2);

            Upgrades.add(MEGAItems.COMPRESSION_CARD, MEGAItems.BULK_ITEM_CELL, 1);

            for (var portableCell : List.of(
                    AEItems.PORTABLE_ITEM_CELL1K,
                    AEItems.PORTABLE_ITEM_CELL4K,
                    AEItems.PORTABLE_ITEM_CELL16K,
                    AEItems.PORTABLE_ITEM_CELL64K,
                    AEItems.PORTABLE_ITEM_CELL256K,
                    AEItems.PORTABLE_FLUID_CELL1K,
                    AEItems.PORTABLE_FLUID_CELL4K,
                    AEItems.PORTABLE_FLUID_CELL16K,
                    AEItems.PORTABLE_FLUID_CELL64K,
                    AEItems.PORTABLE_FLUID_CELL256K)) {
                Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, portableCell, 2, portableCellGroup);
            }

            for (var addon : Addons.values()) {
                if (addon.isLoaded()) {
                    addon.getHelper().initUpgrades();
                }
            }
        });
    }

    private static void initStorageCells(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            BulkCellItem.registerHandler();

            for (var cell : MEGAItems.getTieredCells()) {
                if (cell.item().asItem() instanceof AbstractPortableCell portable) {
                    HotkeyActions.register(
                            portable,
                            portable::openFromInventory,
                            cell.keyType().equals("item")
                                    ? HotkeyAction.PORTABLE_ITEM_CELL
                                    : HotkeyAction.PORTABLE_FLUID_CELL);
                }
            }

            if (Addons.MEKANISM.isLoaded()) {
                StorageCells.addCellHandler(RadioactiveCellItem.HANDLER);
            }
        });
    }

    @SuppressWarnings("UnstableApiUsage")
    private static void initCapabilities(RegisterCapabilitiesEvent event) {
        for (var type : MEGABlockEntities.DR.getEntries()) {
            event.registerBlockEntity(
                    AECapabilities.IN_WORLD_GRID_NODE_HOST, type.get(), (be, _) -> (IInWorldGridNodeHost) be);
        }

        event.registerBlockEntity(
                AECapabilities.GENERIC_INTERNAL_INV,
                MEGABlockEntities.MEGA_INTERFACE.get(),
                (be, _) -> be.getInterfaceLogic().getStorage());
        event.registerBlockEntity(
                AECapabilities.ME_STORAGE,
                MEGABlockEntities.MEGA_INTERFACE.get(),
                (be, _) -> be.getInterfaceLogic().getInventory());

        event.registerBlockEntity(
                AECapabilities.GENERIC_INTERNAL_INV,
                MEGABlockEntities.MEGA_PATTERN_PROVIDER.get(),
                (be, _) -> be.getLogic().getReturnInv());

        // Pattern providers find crafting machines through this capability, and pipes take the outputs through the
        // item one (AE2 registers both only for its own assembler).
        event.registerBlockEntity(
                AECapabilities.CRAFTING_MACHINE, MEGABlockEntities.MEGA_MOLECULAR_ASSEMBLER.get(), (be, _) -> be);
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                MEGABlockEntities.MEGA_MOLECULAR_ASSEMBLER.get(),
                AEBaseInvBlockEntity::getExposedItemHandler);

        for (var cell : MEGAItems.getTieredCells()) {
            if (cell.portable() && cell.item().asItem() instanceof IAEItemPowerStorage powered) {
                event.registerItem(
                        Capabilities.Energy.ITEM,
                        (_, context) ->
                                new PoweredItemCapabilities(context, cell.item().asItem(), powered),
                        cell.item());
            }
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    private static void initPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, _) -> part.getInterfaceLogic().getStorage(),
                MEGAInterfacePart.class);
        event.register(
                AECapabilities.ME_STORAGE,
                (part, _) -> part.getInterfaceLogic().getInventory(),
                MEGAInterfacePart.class);

        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, _) -> part.getLogic().getReturnInv(),
                MEGAPatternProviderPart.class);

        event.register(
                Capabilities.Item.BLOCK, (part, _) -> part.getCellInventory().toResourceHandler(), CellDockPart.class);
    }

    private static void initPacketHandlers(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToClient(
                SyncCompressionChainsPacket.TYPE,
                SyncCompressionChainsPacket.STREAM_CODEC,
                CompressionService::syncToClient);
        registrar.playToClient(
                AssemblerAnimationPacket.TYPE, AssemblerAnimationPacket.STREAM_CODEC, AssemblerAnimationPacket::handle);
    }
}
