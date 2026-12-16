package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.client;

import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.IconButton;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.core.definitions.AEItems;
import appeng.core.localization.ButtonToolTips;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.InterfaceMenu;
import appeng.menu.slot.AppEngSlot;
import appeng.util.Icon;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.PageButton;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

/**
 * The MEGA Extended Interface's screen: the MEGA Interface's page (two pairs of a config row right above its storage
 * row) repeated over pages of {@link #PAGE_SIZE} slots, like ExtendedAE's Extended Interface. The page is the screen's
 * own: every slot stays in the menu, only the current page's are shown.
 * <p>
 * Like AE2's {@code InterfaceScreen} (whose amount buttons are private to it), plus the pages.
 */
public class MEGAExtendedInterfaceScreen extends UpgradeableScreen<InterfaceMenu> {
    private static final int PAGE_SIZE = 18;
    private static final int SLOTS_PER_ROW = 9;
    /** From one config row down to the next pair's (a row of storage and the 38 px gap between the pairs). */
    private static final int PAIR_SPACING = 56;
    /** Where the "Config" label sits (see {@code screens/ae2legacyaddons/mega_extended_interface.json}). */
    private static final int LABEL_X = 8;
    private static final int LABEL_Y = 24;

    private final SettingToggleButton<FuzzyMode> fuzzyMode;
    private final List<IconButton> amountButtons = new ArrayList<>();
    private final PageButton previous;
    private final PageButton next;
    private int page;

    public MEGAExtendedInterfaceScreen(
            InterfaceMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);

        fuzzyMode = new ServerSettingToggleButton<>(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        addToLeftToolbar(fuzzyMode);
        previous = new PageButton(Icon.ARROW_LEFT, MEGATranslations.PreviousPage.text(), () -> page--);
        next = new PageButton(Icon.ARROW_RIGHT, MEGATranslations.NextPage.text(), () -> page++);
        // Next above previous, as in ExtendedAE's screens.
        addToLeftToolbar(next);
        addToLeftToolbar(previous);

        widgets.addOpenPriorityButton();

        // One per config slot, placed by the style as amtButton<n>, on its page's spot.
        var configSlots = menu.getSlots(SlotSemantics.CONFIG);
        for (var i = 0; i < configSlots.size(); i++) {
            var configSlot = configSlots.get(i);
            var button = new SetAmountButton(() -> menu.openSetAmountMenu(configSlot.getSlotIndex()));
            button.setDisableBackground(true);
            button.setMessage(ButtonToolTips.InterfaceSetStockAmount.text());
            widgets.add("amtButton" + (i + 1), button);
            amountButtons.add(button);
        }
    }

    @Override
    protected void init() {
        super.init();
        stackPages(SlotSemantics.CONFIG);
        stackPages(SlotSemantics.STORAGE);
    }

    // The style lays each semantic out as one grid, a row under another: every page goes where the first page is,
    // and each page's second row to its own pair, as on the MEGA Interface's screen.
    private void stackPages(SlotSemantic semantic) {
        var slots = menu.getSlots(semantic);
        if (slots.isEmpty()) {
            return;
        }
        var top = slots.getFirst().y;
        for (var i = 0; i < slots.size(); i++) {
            var row = i % PAGE_SIZE / SLOTS_PER_ROW;
            slots.get(i).x = slots.get(i % SLOTS_PER_ROW).x;
            slots.get(i).y = top + row * PAIR_SPACING;
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        fuzzyMode.set(menu.getFuzzyMode());
        fuzzyMode.setVisibility(menu.hasUpgrade(AEItems.FUZZY_CARD));

        var pages = getPageCount();
        page = Math.clamp(page, 0, pages - 1);
        previous.setVisibility(page > 0);
        next.setVisibility(page < pages - 1);

        var configSlots = menu.getSlots(SlotSemantics.CONFIG);
        var storageSlots = menu.getSlots(SlotSemantics.STORAGE);
        for (var i = 0; i < configSlots.size(); i++) {
            var shown = i / PAGE_SIZE == page;
            if (configSlots.get(i) instanceof AppEngSlot slot) {
                slot.setActive(shown);
            }
            if (i < storageSlots.size() && storageSlots.get(i) instanceof AppEngSlot slot) {
                slot.setActive(shown);
            }
            amountButtons.get(i).visible = shown && !configSlots.get(i).getItem().isEmpty();
        }
    }

    @Override
    public void drawFG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);
        guiGraphics.text(
                font,
                MEGATranslations.ConfigPage.text(page + 1, getPageCount()),
                LABEL_X,
                LABEL_Y,
                style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB(),
                false);
    }

    private int getPageCount() {
        return Math.max(1, Math.ceilDiv(menu.getSlots(SlotSemantics.CONFIG).size(), PAGE_SIZE));
    }

    /** AE2's cog button next to a config slot, which opens the stock amount dialog. */
    private static class SetAmountButton extends IconButton {
        SetAmountButton(Runnable onPress) {
            super(_ -> onPress.run());
        }

        @Override
        protected Icon getIcon() {
            return isHoveredOrFocused() ? Icon.COG : Icon.COG_DISABLED;
        }
    }
}
