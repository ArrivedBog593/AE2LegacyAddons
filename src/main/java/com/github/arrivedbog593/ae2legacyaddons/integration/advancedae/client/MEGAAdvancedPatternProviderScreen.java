package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.client;

import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.PatternPages;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.pedroksl.advanced_ae.client.gui.AdvPatternProviderScreen;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

/**
 * The MEGA Advanced pattern providers' screen: AdvancedAE's, with the patterns on pages when there are more than four
 * rows of them (see {@link PatternPages}). The upgrade panel for the Soul Card slot comes from AdvancedAE's screen
 * (see {@link com.github.arrivedbog593.ae2legacyaddons.mixin.client.AdvPatternProviderScreenMixin}).
 */
public class MEGAAdvancedPatternProviderScreen extends AdvPatternProviderScreen {
    /** Where the "Patterns" label sits (see {@code screens/ae2legacyaddons/mega_extended_pattern_provider.json}). */
    private static final int LABEL_X = 8;
    private static final int LABEL_Y = 34;

    private final PatternPages pages;

    public MEGAAdvancedPatternProviderScreen(
            AdvPatternProviderMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        pages = new PatternPages(menu, this::addToLeftToolbar);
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
