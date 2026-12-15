package com.github.arrivedbog593.ae2legacyaddons.integration.soul.client;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.Scrollbar;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulTexts;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulBroadcastBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulBroadcastMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The Soul Broadcast's screen: its Range Card slots, with its linked machines, range and soul cost above them, and
 * the list of its machines on its left ({@link LinkedMachineList}).
 */
public class SoulBroadcastScreen extends UpgradeableScreen<SoulBroadcastMenu> {
    private final LinkedMachineList machineList;

    public SoulBroadcastScreen(
            SoulBroadcastMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
        var scrollbar = widgets.addScrollBar("machineScrollbar", Scrollbar.BIG);
        machineList = new LinkedMachineList(menu, scrollbar, style);
        widgets.add("machineList", machineList);
    }

    // The list's panel goes with the screen's own background, under AE2's toolbar (see LinkedMachineList#drawPanel).
    @Override
    public void drawBG(GuiGraphicsExtractor graphics, int offsetX, int offsetY, int mouseX, int mouseY,
            float partialTicks) {
        super.drawBG(graphics, offsetX, offsetY, mouseX, mouseY, partialTicks);
        machineList.drawPanel(graphics, offsetX, offsetY);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        setTextContent("linked_machines",
                AppSoulTexts.BroadcastLinkedMachines.text(menu.acceleratedMachines, menu.linkedMachines));
        setTextContent("range", AppSoulTexts.BroadcastRange.text(menu.range));
        // What it spends now (on the machines that work), and at most (with all of them working).
        setTextContent("soul_cost", AppSoulTexts.BroadcastSoulCost.text(
                SoulBroadcastBlockEntity.soulsPerMinute(menu.acceleratedMachines),
                SoulBroadcastBlockEntity.soulsPerMinute(menu.linkedMachines)));
    }
}
