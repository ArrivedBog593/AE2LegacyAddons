package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.client;

import appeng.client.gui.implementations.PatternProviderScreen;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.implementations.PatternProviderMenu;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.PatternPages;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The MEGA Extended Pattern Provider's screen: AE2's, with ExtendedAE's four rows of patterns, on pages (see
 * {@link PatternPages}).
 */
public class MEGAExtendedPatternProviderScreen extends PatternProviderScreen<PatternProviderMenu> {
    /** Where the "Patterns" label sits (see {@code screens/ae2legacyaddons/mega_extended_pattern_provider.json}). */
    private static final int LABEL_X = 8;
    private static final int LABEL_Y = 34;

    private final PatternPages pages;

    public MEGAExtendedPatternProviderScreen(
            PatternProviderMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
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

    @Override
    public void drawFG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);
        guiGraphics.text(
                font,
                pages.label(),
                LABEL_X,
                LABEL_Y,
                style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB(),
                false);
    }
}
