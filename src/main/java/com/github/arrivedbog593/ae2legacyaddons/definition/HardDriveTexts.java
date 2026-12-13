package com.github.arrivedbog593.ae2legacyaddons.definition;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The Hard Drives' texts; their English is in en_us.json, under the Hard Drives section. */
public enum HardDriveTexts {
    NoTypeLimit("gui.tooltips.ae2legacyaddons.HardDriveNoTypeLimit"),
    Stored("gui.tooltips.ae2legacyaddons.HardDriveStored"),
    DriveId("gui.tooltips.ae2legacyaddons.HardDriveId"),
    UpgradeGroup("gui.ae2legacyaddons.HardDrives"),

    RecoverSuccess("commands.ae2legacyaddons.harddrive.recover.success"),
    RecoverUnknown("commands.ae2legacyaddons.harddrive.recover.unknown"),
    IdSuccess("commands.ae2legacyaddons.harddrive.id.success"),
    IdEmpty("commands.ae2legacyaddons.harddrive.id.empty"),
    IdNotDrive("commands.ae2legacyaddons.harddrive.id.not_drive");

    private final String key;

    HardDriveTexts(String key) {
        this.key = key;
    }

    public String getTranslationKey() {
        return key;
    }

    public MutableComponent text(Object... args) {
        return Component.translatable(key, args);
    }
}
