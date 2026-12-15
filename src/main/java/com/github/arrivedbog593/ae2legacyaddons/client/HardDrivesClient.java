package com.github.arrivedbog593.ae2legacyaddons.client;

import appeng.api.client.StorageCellModels;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;

/** Client side of {@link HardDrives}. The items' status LED is set up by their item models (ae2:storage_cell_state). */
public final class HardDrivesClient {
    private HardDrivesClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(HardDrivesClient::registerDriveModels);
    }

    // How a Hard Drive looks inside an ME Drive: its own model (see HardDriveModelProvider).
    private static void registerDriveModels(InitializeClientRegistriesEvent event) {
        for (var drive : HardDrives.getDrives()) {
            StorageCellModels.registerModel(
                    drive, AE2LegacyAddons.id("block/drive/cells/" + drive.item().id().getPath()));
        }
    }
}
