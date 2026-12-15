package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

/**
 * The Soul Broadcast's screen: its Range Card slots, how many machines it links and how many of them work (and so are
 * accelerated), how far it reaches (shown by {@code SoulBroadcastScreen}), and the list of its machines, read from the
 * broadcast itself, which syncs them to the client. A machine can be unlinked from there.
 */
public class SoulBroadcastMenu extends UpgradeableMenu<SoulBroadcastBlockEntity> {
    private static final ClientActionKey<BlockPos> UNLINK = new ClientActionKey<>("unlinkMachine");

    @GuiSync(10)
    public int linkedMachines;
    @GuiSync(11)
    public int range;
    @GuiSync(12)
    public int acceleratedMachines;

    public SoulBroadcastMenu(MenuType<?> type, int id, Inventory playerInventory, SoulBroadcastBlockEntity host) {
        super(type, id, playerInventory, host);
        registerClientAction(UNLINK, BlockPos.STREAM_CODEC, this::unlink);
    }

    /** Unlinks one of the broadcast's machines; from the client, asks the server to. */
    public void unlink(BlockPos machine) {
        if (isClientSide()) {
            sendClientAction(UNLINK, machine);
        } else {
            getHost().unlinkMachine(machine);
        }
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            var host = getHost();
            linkedMachines = host.getMachines().size();
            range = host.getRange();
            acceleratedMachines = host.getAcceleratedMachines();
        }
        super.broadcastChanges();
    }
}
