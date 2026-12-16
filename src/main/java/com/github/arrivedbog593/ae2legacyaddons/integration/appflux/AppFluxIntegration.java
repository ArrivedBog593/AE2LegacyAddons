package com.github.arrivedbog593.ae2legacyaddons.integration.appflux;

import appeng.api.upgrades.Upgrades;
import appeng.core.localization.GuiText;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.List;

public class AppFluxIntegration implements IntegrationHelper {
    @Override
    public void initUpgrades() {
        var induction = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("appflux", "induction_card"));
        Upgrades.add(induction, MEGABlocks.MEGA_INTERFACE, 1, GuiText.Interface.getTranslationKey());
        Upgrades.add(induction, MEGAItems.MEGA_INTERFACE, 1, GuiText.Interface.getTranslationKey());
        Upgrades.add(induction, MEGABlocks.MEGA_PATTERN_PROVIDER, 1, "group.pattern_provider.name");
        Upgrades.add(induction, MEGAItems.MEGA_PATTERN_PROVIDER, 1, "group.pattern_provider.name");
        if (Addons.EXTENDEDAE.isLoaded()) {
            Upgrades.add(induction, MEGABlocks.MEGA_EXTENDED_INTERFACE, 1, GuiText.Interface.getTranslationKey());
            Upgrades.add(induction, MEGAItems.MEGA_EXTENDED_INTERFACE, 1, GuiText.Interface.getTranslationKey());
            Upgrades.add(induction, MEGABlocks.MEGA_OVERSIZE_INTERFACE, 1, GuiText.Interface.getTranslationKey());
            Upgrades.add(induction, MEGAItems.MEGA_OVERSIZE_INTERFACE, 1, GuiText.Interface.getTranslationKey());
            Upgrades.add(induction, MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER, 1, "group.pattern_provider.name");
            Upgrades.add(induction, MEGAItems.MEGA_EXTENDED_PATTERN_PROVIDER, 1, "group.pattern_provider.name");
        }
        if (Addons.ADVANCEDAE.isLoaded()) {
            for (var provider : List.of(MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER, MEGAItems.MEGA_ADVANCED_PATTERN_PROVIDER,
                    MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER, MEGAItems.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER)) {
                Upgrades.add(induction, provider, 1, "group.pattern_provider.name");
            }
        }
    }
}
