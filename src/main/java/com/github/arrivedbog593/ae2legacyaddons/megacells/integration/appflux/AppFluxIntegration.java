package com.github.arrivedbog593.ae2legacyaddons.megacells.integration.appflux;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import appeng.api.upgrades.Upgrades;
import appeng.core.localization.GuiText;

import com.github.arrivedbog593.ae2legacyaddons.megacells.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.megacells.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.IntegrationHelper;

public class AppFluxIntegration implements IntegrationHelper {
    @Override
    public void initUpgrades() {
        var induction = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("appflux", "induction_card"));
        Upgrades.add(induction, MEGABlocks.MEGA_INTERFACE, 1, GuiText.Interface.getTranslationKey());
        Upgrades.add(induction, MEGAItems.MEGA_INTERFACE, 1, GuiText.Interface.getTranslationKey());
        Upgrades.add(induction, MEGABlocks.MEGA_PATTERN_PROVIDER, 1, "group.pattern_provider.name");
        Upgrades.add(induction, MEGAItems.MEGA_PATTERN_PROVIDER, 1, "group.pattern_provider.name");
    }
}
