package com.github.arrivedbog593.ae2legacyaddons.integration;

import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.AdvancedAEIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.ae2wt.AE2WTIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.BotaniaIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.appex.AppExIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.appflux.AppFluxIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.ExtendedAEIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismApiCheck;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulIntegration;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.Lazy;
import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

@SuppressWarnings("Convert2MethodRef")
public enum Addons {
    AE2WTLIB("AE2WTLib", () -> new AE2WTIntegration(), true),
    // Our own Applied Mekanistics: chemicals in the ME network. Needs a Mekanism with the 1.21.1 chemical API
    // (Modern Mekanism on 26.1.2), see MekanismApiCheck.
    MEKANISM(
            "Mekanism",
            "Applied Mekanistics",
            () -> new MekanismIntegration(),
            true,
            () -> MekanismApiCheck.isSupported()),
    // Our own Applied Botanics: mana in the ME network, on Botania Revived (mod id botania).
    BOTANIA("Botania", "Applied Botanics", () -> new BotaniaIntegration(), true, () -> true),
    APPEX("Applied Experienced", () -> new AppExIntegration(), true),
    APPFLUX("Applied Flux", () -> new AppFluxIntegration(), true),
    // Our own Applied Soul: souls in the ME network. Soulplied Energistics gives the soul key type, and requires
    // Industrial Foregoing Souls.
    APPLIEDSOUL(
            "soulplied_energistics",
            "Soulplied Energistics",
            "Applied Soul",
            () -> new SoulIntegration(),
            true,
            () -> true),
    // Our own MEGA Extended blocks: ExtendedAE's extended pattern provider, interface and molecular assembler, with
    // MEGA's multiplier on top.
    EXTENDEDAE("ExtendedAE", "MEGA Extended", () -> new ExtendedAEIntegration(), true, () -> true),
    // Our own MEGA Advanced pattern providers: AdvancedAE's, with MEGA's multiplier on top.
    ADVANCEDAE("advanced_ae", "AdvancedAE", "MEGA Advanced", () -> new AdvancedAEIntegration(), true, () -> true),
    // No 26.1 release of these mods: their items stay registered as unavailable placeholders
    // (DummyIntegrationItem/Block), and their integration code was removed until they are ported.
    ARSENG("Ars Énergistique"),
    APPLIEDE("AppliedE"),
// APPELEM("Applied Elemental"),
;

    private final @Nullable String modId;
    private final String modName;
    private final String featureName;
    private final Supplier<IntegrationHelper> helper;
    private final boolean enabled; // TODO: Needs a more dynamic approach than this...
    private final BooleanSupplier compatible;

    Addons(String modName) {
        this(modName, () -> new IntegrationHelper() {}, false);
    }

    Addons(String modName, Supplier<IntegrationHelper> helper, boolean enabled) {
        this(null, modName, modName, helper, enabled, () -> true);
    }

    Addons(
            String modName,
            String featureName,
            Supplier<IntegrationHelper> helper,
            boolean enabled,
            BooleanSupplier compatible) {
        this(null, modName, featureName, helper, enabled, compatible);
    }

    // modId: the mod that switches the integration on, when it is not the constant's name in lower case.
    Addons(
            @Nullable String modId,
            String modName,
            String featureName,
            Supplier<IntegrationHelper> helper,
            boolean enabled,
            BooleanSupplier compatible) {
        this.modId = modId;
        this.modName = modName;
        this.featureName = featureName;
        this.helper = Lazy.of(helper);
        this.enabled = enabled;
        this.compatible = compatible;
    }

    /** What this integration brings, as its creative tab is titled: the add-on it stands for, or the mod itself. */
    public String getFeatureName() {
        return featureName;
    }

    public String getModId() {
        return modId != null ? modId : name().toLowerCase();
    }

    public IntegrationHelper getHelper() {
        return helper.get();
    }

    public boolean isLoaded() {
        return enabled && ModList.get().isLoaded(getModId()) && compatible.getAsBoolean();
    }

    public Component getUnavailableTooltip() {
        return (enabled ? MEGATranslations.NotInstalled.text(modName) : MEGATranslations.NotYetAvailable.text())
                .withStyle(ChatFormatting.GRAY);
    }
}
