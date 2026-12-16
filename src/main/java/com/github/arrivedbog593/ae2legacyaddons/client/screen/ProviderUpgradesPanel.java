package com.github.arrivedbog593.ae2legacyaddons.client.screen;

import appeng.api.upgrades.Upgrades;
import appeng.client.gui.WidgetContainer;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.core.localization.GuiText;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

/**
 * The upgrade panel for the slots our mixins give pattern providers (AE2's, ExtendedAE's, AdvancedAE's and ours, see
 * {@link PatternProviderUpgradesHost}), where AE2's upgradeable screens draw theirs (the "upgrades" widget of its
 * common screen style). Applied Flux already adds that panel to every pattern provider screen, holding all its upgrade
 * slots (ours too), and a second one under the same id would fail: only without Applied Flux.
 */
public final class ProviderUpgradesPanel {
    private static final String APPLIED_FLUX = "appflux";

    private ProviderUpgradesPanel() {}

    public static void addTo(WidgetContainer widgets, AEBaseMenu menu) {
        var slots = menu.getSlots(SlotSemantics.UPGRADE);
        if (!slots.isEmpty()
                && !ModList.get().isLoaded(APPLIED_FLUX)
                && menu.getTarget() instanceof PatternProviderUpgradesHost host) {
            widgets.add("upgrades", new UpgradesPanel(slots, () -> {
                List<Component> lines = new ArrayList<>();
                lines.add(GuiText.CompatibleUpgrades.text());
                lines.addAll(Upgrades.getTooltipLinesForMachine(
                        host.ae2legacyaddons$getProviderUpgrades().getUpgradableItem()));
                return lines;
            }));
        }
    }
}
