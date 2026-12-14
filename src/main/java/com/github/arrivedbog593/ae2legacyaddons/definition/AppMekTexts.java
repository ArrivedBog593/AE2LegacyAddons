package com.github.arrivedbog593.ae2legacyaddons.definition;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The texts of the chemical integration (our Applied Mekanistics); their English is in en_us.json, under the Applied
 * Mekanistics section.
 */
public enum AppMekTexts {
    Chemicals("gui.ae2legacyaddons.Chemicals"),
    QioFrequency("gui.ae2legacyaddons.QioFrequency");

    private final String key;

    AppMekTexts(String key) {
        this.key = key;
    }

    public MutableComponent text(Object... args) {
        return Component.translatable(key, args);
    }
}
