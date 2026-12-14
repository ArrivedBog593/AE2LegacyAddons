package com.github.arrivedbog593.ae2legacyaddons.client;

import appeng.api.client.StorageCellModels;
import appeng.client.InitScreens;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.menu.me.common.MEStorageMenu;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekMenus;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.client.MekanismClientIntegration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client side of the chemical integration (our Applied Mekanistics). The screen and the drive models refer to no
 * Mekanism class and are set up either way; the rest only with a supported Mekanism ({@link MekanismClientIntegration}).
 */
public final class AppMekClient {
    private AppMekClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AppMekClient::initScreens);
        modEventBus.addListener(AppMekClient::initStorageCellModels);
        if (Addons.MEKANISM.isLoaded()) {
            MekanismClientIntegration.init(modEventBus);
        }
    }

    // The portable chemical cells' terminal looks like the portable fluid cells' (see its style file).
    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                AppMekMenus.PORTABLE_CHEMICAL_CELL,
                MEStorageScreen<MEStorageMenu>::new,
                "/screens/ae2legacyaddons/portable_chemical_cell.json");
    }

    // How the 1k-256k chemical cells look inside an ME Drive.
    private static void initStorageCellModels(InitializeClientRegistriesEvent event) {
        for (var cell : AppMekItems.getCells()) {
            if (!cell.portable()) {
                StorageCellModels.registerModel(
                        cell.item(), AE2LegacyAddons.id("block/drive/cells/" + cell.item().id().getPath()));
            }
        }
    }
}
