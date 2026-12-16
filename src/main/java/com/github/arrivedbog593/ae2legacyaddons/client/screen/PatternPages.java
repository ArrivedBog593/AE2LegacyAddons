package com.github.arrivedbog593.ae2legacyaddons.client.screen;

import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.slot.AppEngSlot;
import appeng.util.Icon;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * A pattern provider screen's pages of {@link #PAGE_SIZE} patterns (ExtendedAE's four rows), for providers with more:
 * every pattern slot stays in the menu, those of other pages are moved onto the first page's spots and hidden. The page
 * is the screen's own, not synced. A screen calls {@link #stackPages} after laying its slots out, {@link #update} before
 * rendering, and draws {@link #label} while {@link #hasPages}.
 */
public final class PatternPages {
    public static final int PAGE_SIZE = 36;

    private final AEBaseMenu menu;
    private final PageButton previous;
    private final PageButton next;
    private int page;

    public PatternPages(AEBaseMenu menu, Consumer<Button> leftToolbar) {
        this.menu = menu;
        previous = new PageButton(Icon.ARROW_LEFT, MEGATranslations.PreviousPage.text(), () -> page--);
        next = new PageButton(Icon.ARROW_RIGHT, MEGATranslations.NextPage.text(), () -> page++);
        // Next above previous, as in ExtendedAE's screens.
        leftToolbar.accept(next);
        leftToolbar.accept(previous);
    }

    /** Puts every page's slots where the first page's are (the style lays them out as one grid, page after page). */
    public void stackPages() {
        var slots = menu.getSlots(SlotSemantics.ENCODED_PATTERN);
        for (var i = PAGE_SIZE; i < slots.size(); i++) {
            slots.get(i).y = slots.get(i % PAGE_SIZE).y;
        }
    }

    /** Shows the current page's slots only, and the buttons that lead somewhere. */
    public void update() {
        var slots = menu.getSlots(SlotSemantics.ENCODED_PATTERN);
        var pages = getPageCount();
        page = Math.clamp(page, 0, pages - 1);
        for (var i = 0; i < slots.size(); i++) {
            if (slots.get(i) instanceof AppEngSlot slot) {
                slot.setActive(i / PAGE_SIZE == page);
            }
        }
        previous.setVisibility(page > 0);
        next.setVisibility(page < pages - 1);
    }

    public boolean hasPages() {
        return getPageCount() > 1;
    }

    /** "Patterns (page/pages)", in place of the style's "Patterns". */
    public Component label() {
        return MEGATranslations.PatternsPage.text(page + 1, getPageCount());
    }

    private int getPageCount() {
        return Math.max(1, Math.ceilDiv(menu.getSlots(SlotSemantics.ENCODED_PATTERN).size(), PAGE_SIZE));
    }
}
