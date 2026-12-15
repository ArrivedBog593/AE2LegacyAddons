package com.github.arrivedbog593.ae2legacyaddons.integration.soul.client;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulTexts;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulCollectorMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The Soul Collector's screen: its Range Card slots, with the Laser Bases it reaches, its range and its yield. */
public class SoulCollectorScreen extends UpgradeableScreen<SoulCollectorMenu> {
    public SoulCollectorScreen(
            SoulCollectorMenu menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        var side = 2 * menu.chunkRadius + 1;
        setTextContent("lasers", AppSoulTexts.CollectorLasers.text(menu.lasers));
        setTextContent("range", AppSoulTexts.CollectorRange.text(side, side));
        setTextContent("collected", AppSoulTexts.CollectorCollected.text(menu.lastMinuteSouls));
    }
}
