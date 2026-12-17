package com.github.arrivedbog593.ae2legacyaddons.client;

import appeng.api.client.StorageCellModels;
import appeng.core.AppEng;
import appeng.client.InitScreens;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.menu.me.common.MEStorageMenu;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotMenus;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.client.BotaniaClientIntegration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client side of the mana integration (our Applied Botanics). The screen and the drive models refer to no Botania
 * class and are set up either way; the rest only with Botania ({@link BotaniaClientIntegration}).
 */
public final class AppBotClient {
    private AppBotClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AppBotClient::initScreens);
        modEventBus.addListener(AppBotClient::initStorageCellModels);
        if (Addons.BOTANIA.isLoaded()) {
            BotaniaClientIntegration.init(modEventBus);
        }
    }

    // The portable mana cells' terminal looks like the portable fluid cells' (see its style file).
    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                AppBotMenus.PORTABLE_MANA_CELL,
                MEStorageScreen<MEStorageMenu>::new,
                "/screens/ae2legacyaddons/portable_mana_cell.json");
    }

    // How the 1k-256k mana cells and the creative mana cell look inside an ME Drive.
    private static void initStorageCellModels(InitializeClientRegistriesEvent event) {
        for (var cell : AppBotItems.getCells()) {
            if (!cell.portable()) {
                StorageCellModels.registerModel(
                        cell.item(), AE2LegacyAddons.id("block/drive/cells/" + cell.item().id().getPath()));
            }
        }
        // The creative mana cell looks like AE2's creative cell in a drive.
        StorageCellModels.registerModel(AppBotItems.CREATIVE_MANA_CELL, AppEng.makeId("block/drive_creative_cell"));
    }
}
