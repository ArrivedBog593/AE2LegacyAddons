package com.github.arrivedbog593.ae2legacyaddons.definition;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The texts of the mana integration (our Applied Botanics); their English is in en_us.json, under the Applied Botanics
 * section.
 */
public enum AppBotTexts {
    Mana("gui.ae2legacyaddons.Mana");

    private final String key;

    AppBotTexts(String key) {
        this.key = key;
    }

    public MutableComponent text(Object... args) {
        return Component.translatable(key, args);
    }
}
