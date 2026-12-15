package com.github.arrivedbog593.ae2legacyaddons.client;

import appeng.api.client.StorageCellModels;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.client.SoulClientIntegration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;

/**
 * Client side of the soul integration (our Applied Soul). The drive models refer to no class of the soul mods and are
 * set up either way; the rest only with those mods ({@link SoulClientIntegration}).
 */
public final class AppSoulClient {
    private AppSoulClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AppSoulClient::initStorageCellModels);
        if (Addons.APPLIEDSOUL.isLoaded()) {
            SoulClientIntegration.init(modEventBus);
        }
    }

    // How the 1k-256k soul cells look inside an ME Drive.
    private static void initStorageCellModels(InitializeClientRegistriesEvent event) {
        for (var cell : AppSoulItems.getCells()) {
            StorageCellModels.registerModel(cell, AE2LegacyAddons.id("block/drive/cells/" + cell.id().getPath()));
        }
    }
}
