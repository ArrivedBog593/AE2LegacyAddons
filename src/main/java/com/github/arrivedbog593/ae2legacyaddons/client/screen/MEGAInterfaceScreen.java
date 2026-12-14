package com.github.arrivedbog593.ae2legacyaddons.client.screen;

import appeng.client.gui.implementations.InterfaceScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.InterfaceMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * The MEGA Interface's screen: AE2's, but each row of config slots sits right above its row of storage slots, as in
 * ExtendedAE's Extended Interface. Screen styles can only lay a slot semantic out as one grid, so the second row of
 * each grid is moved down here, to its own pair (see {@code screens/megacells/mega_interface.json}).
 */
public class MEGAInterfaceScreen extends InterfaceScreen<InterfaceMenu> {
    private static final int SLOTS_PER_ROW = 9;
    /** From the second row of a grid (18 px below the first) down to the second pair. */
    private static final int SECOND_PAIR_OFFSET = 38;

    public MEGAInterfaceScreen(InterfaceMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Override
    protected void init() {
        super.init();
        moveSecondRow(SlotSemantics.CONFIG);
        moveSecondRow(SlotSemantics.STORAGE);
    }

    private void moveSecondRow(SlotSemantic semantic) {
        var slots = menu.getSlots(semantic);
        for (int i = SLOTS_PER_ROW; i < slots.size(); i++) {
            slots.get(i).y += SECOND_PAIR_OFFSET;
        }
    }
}
