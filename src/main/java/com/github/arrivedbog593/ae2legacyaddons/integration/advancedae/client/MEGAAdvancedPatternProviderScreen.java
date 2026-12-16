package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.client;

import appeng.api.upgrades.Upgrades;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.core.localization.GuiText;
import appeng.menu.SlotSemantics;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.PatternPages;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.fml.ModList;
import net.pedroksl.advanced_ae.client.gui.AdvPatternProviderScreen;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.ArrayList;
import java.util.List;

/**
 * The MEGA Advanced pattern providers' screen: AdvancedAE's, with the patterns on pages when there are more than four
 * rows of them (see {@link PatternPages}), and the upgrade panel for our Soul Card slot when Applied Flux, which adds
 * one holding every upgrade slot, is not installed.
 */
public class MEGAAdvancedPatternProviderScreen extends AdvPatternProviderScreen {
    private static final String APPLIED_FLUX = "appflux";
    /** Where the "Patterns" label sits (see {@code screens/ae2legacyaddons/mega_extended_pattern_provider.json}). */
    private static final int LABEL_X = 8;
    private static final int LABEL_Y = 34;

    private final PatternPages pages;

    public MEGAAdvancedPatternProviderScreen(
            AdvPatternProviderMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        pages = new PatternPages(menu, this::addToLeftToolbar);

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

    @Override
    protected void init() {
        super.init();
        pages.stackPages();
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        pages.update();
    }

    // With one page the style's own "Patterns" label stays; with more, the style hides it.
    @Override
    public void drawFG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);
        if (pages.hasPages()) {
            guiGraphics.text(
                    font,
                    pages.label(),
                    LABEL_X,
                    LABEL_Y,
                    style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB(),
                    false);
        }
    }
}
