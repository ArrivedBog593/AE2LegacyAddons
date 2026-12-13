package com.github.arrivedbog593.ae2legacyaddons.megacells.integration;

import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.Lazy;

import com.github.arrivedbog593.ae2legacyaddons.megacells.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.ae2wt.AE2WTIntegration;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.appbot.AppBotIntegration;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.appex.AppExIntegration;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.appflux.AppFluxIntegration;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.appmek.AppMekIntegration;

@SuppressWarnings("Convert2MethodRef")
public enum Addons {
    AE2WTLIB("AE2WTLib", () -> new AE2WTIntegration(), true),
    APPMEK("Applied Mekanistics", () -> new AppMekIntegration(), true),
    APPBOT("Applied Botanics", () -> new AppBotIntegration(), true),
    APPEX("Applied Experienced", () -> new AppExIntegration(), true),
    APPFLUX("Applied Flux", () -> new AppFluxIntegration(), true),
    // No 26.1 release of these mods: their items stay registered as unavailable placeholders
    // (DummyIntegrationItem/Block), and their integration code was removed until they are ported.
    ARSENG("Ars Énergistique"),
    APPLIEDE("AppliedE"),
    APPLIEDSOUL("Applied Soul"),
// APPELEM("Applied Elemental"),
;

    private final String modName;
    private final Supplier<IntegrationHelper> helper;
    private final boolean enabled; // TODO: Needs a more dynamic approach than this...

    Addons(String modName) {
        this(modName, () -> new IntegrationHelper() {}, false);
    }

    Addons(String modName, Supplier<IntegrationHelper> helper, boolean enabled) {
        this.modName = modName;
        this.helper = Lazy.of(helper);
        this.enabled = enabled;
    }

    public String getModId() {
        return name().toLowerCase();
    }

    public IntegrationHelper getHelper() {
        return helper.get();
    }

    public boolean isLoaded() {
        return enabled && ModList.get().isLoaded(getModId());
    }

    public Component getUnavailableTooltip() {
        return (enabled ? MEGATranslations.NotInstalled.text(modName) : MEGATranslations.NotYetAvailable.text())
                .withStyle(ChatFormatting.GRAY);
    }
}
