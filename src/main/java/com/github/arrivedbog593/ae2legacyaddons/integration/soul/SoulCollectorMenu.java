package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

/**
 * The Soul Collector's screen: its Range Card slots, and how many Soul Laser Bases it reaches, over how many chunks,
 * and how many souls it collected in the last minute (shown by {@code SoulCollectorScreen}).
 */
public class SoulCollectorMenu extends UpgradeableMenu<SoulCollectorBlockEntity> {
    @GuiSync(10)
    public int lasers;
    @GuiSync(11)
    public int chunkRadius;
    @GuiSync(12)
    public int lastMinuteSouls;

    public SoulCollectorMenu(MenuType<?> type, int id, Inventory playerInventory, SoulCollectorBlockEntity host) {
        super(type, id, playerInventory, host);
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            var host = getHost();
            lasers = host.getLasersInRange();
            chunkRadius = host.getChunkRadius();
            lastMinuteSouls = (int) Math.min(Integer.MAX_VALUE, host.getLastMinuteSouls());
        }
        super.broadcastChanges();
    }
}
