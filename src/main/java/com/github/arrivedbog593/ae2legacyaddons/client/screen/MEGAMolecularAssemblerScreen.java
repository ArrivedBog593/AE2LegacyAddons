package com.github.arrivedbog593.ae2legacyaddons.client.screen;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.IconButton;
import appeng.client.gui.widgets.ProgressBar;
import appeng.menu.SlotSemantics;
import appeng.util.Icon;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.menu.MEGAMolecularAssemblerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The MEGA Molecular Assembler's screen: AE2's assembler screen without the pattern slot, showing one crafting job at
 * a time, with buttons to page through them (like ExtendedAE's Extended Molecular Assembler).
 */
public class MEGAMolecularAssemblerScreen extends UpgradeableScreen<MEGAMolecularAssemblerMenu> {
    private static final int GRID_SIZE = 9;

    private final ProgressBar progressBar;
    private final PageButton previous;
    private final PageButton next;

    public MEGAMolecularAssemblerScreen(
            MEGAMolecularAssemblerMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        progressBar = new ProgressBar(menu, style.getImage("progressBar"), ProgressBar.Direction.VERTICAL);
        widgets.add("progressBar", progressBar);

        previous = new PageButton(-1, Icon.ARROW_LEFT, MEGATranslations.PreviousCraftingJob.text());
        next = new PageButton(1, Icon.ARROW_RIGHT, MEGATranslations.NextCraftingJob.text());
        // Next above previous, as in ExtendedAE's screen.
        addToLeftToolbar(next);
        addToLeftToolbar(previous);
    }

    @Override
    protected void init() {
        super.init();

        // Every job's grid and output sit where the first job's do; only the current page's slots are enabled.
        // The style can only place the grid semantic as one 3-column grid, which would stack the jobs below each other.
        var grid = menu.getSlots(SlotSemantics.MACHINE_CRAFTING_GRID);
        for (var i = GRID_SIZE; i < grid.size(); i++) {
            var first = grid.get(i % GRID_SIZE);
            grid.get(i).x = first.x;
            grid.get(i).y = first.y;
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        previous.setVisibility(menu.page > 0);
        next.setVisibility(menu.page < menu.getThreadCount() - 1);
        progressBar.setFullMsg(Component.literal(menu.getCurrentProgress() + "%"));
    }

    @Override
    public void drawFG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(guiGraphics, offsetX, offsetY, mouseX, mouseY);
        guiGraphics.text(
                font,
                MEGATranslations.CraftingJob.text(menu.page + 1, menu.getThreadCount()),
                8,
                18,
                style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB(),
                false);
    }

    private class PageButton extends IconButton {
        private final Icon icon;

        PageButton(int step, Icon icon, Component message) {
            super(_ -> menu.setPage(menu.page + step));
            this.icon = icon;
            setMessage(message);
        }

        @Override
        protected Icon getIcon() {
            return icon;
        }
    }
}
