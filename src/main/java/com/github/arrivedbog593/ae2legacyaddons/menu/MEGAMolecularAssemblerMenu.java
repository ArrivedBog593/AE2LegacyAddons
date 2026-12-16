package com.github.arrivedbog593.ae2legacyaddons.menu;

import appeng.api.inventories.InternalInventory;
import appeng.api.stacks.AEItemKey;
import appeng.client.Point;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.IOptionalSlot;
import appeng.menu.slot.OutputSlot;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAMolecularAssemblerBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAMenus;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/**
 * The menu of a {@link MEGAMolecularAssemblerBlockEntity}: one page per crafting job, each with the job's 3x3 grid,
 * output slot and progress, like ExtendedAE's Extended Molecular Assembler.
 */
public class MEGAMolecularAssemblerMenu extends UpgradeableMenu<MEGAMolecularAssemblerBlockEntity>
        implements IProgressProvider {
    private static final ClientActionKey<Integer> SET_PAGE = new ClientActionKey<>("setPage");
    private static final int MAX_CRAFT_PROGRESS = 100;
    private static final int GRID_SIZE = 9;

    @GuiSync(10)
    public int craftProgress;
    @GuiSync(11)
    public int enabledSlots;
    @GuiSync(12)
    public int invalidSlots;
    @GuiSync(13)
    public int page;

    public MEGAMolecularAssemblerMenu(int id, Inventory playerInventory, MEGAMolecularAssemblerBlockEntity host) {
        this(MEGAMenus.MEGA_MOLECULAR_ASSEMBLER.get(), id, playerInventory, host);
    }

    /** For another assembler's menu type (the MEGA Extended one). */
    public MEGAMolecularAssemblerMenu(
            MenuType<?> menuType, int id, Inventory playerInventory, MEGAMolecularAssemblerBlockEntity host) {
        super(menuType, id, playerInventory, host);
        registerClientAction(SET_PAGE, ByteBufCodecs.VAR_INT, this::setPage);
    }

    @Override
    protected void setupConfig() {
        var host = getHost();
        for (var thread = 0; thread < host.getThreadCount(); thread++) {
            var inv = host.getThreadInventory(thread);
            for (var i = 0; i < GRID_SIZE; i++) {
                addSlot(new GridSlot(this, inv, i, thread), SlotSemantics.MACHINE_CRAFTING_GRID);
            }
            addSlot(new ThreadOutputSlot(this, inv, thread), SlotSemantics.MACHINE_OUTPUT);
        }
    }

    public int getThreadCount() {
        return getHost().getThreadCount();
    }

    /** Shows the job of the given page; from the client, the server follows. */
    public void setPage(int page) {
        page = Math.clamp(page, 0, getThreadCount() - 1);
        if (isClientSide()) {
            sendClientAction(SET_PAGE, page);
        }
        this.page = page;
    }

    @Override
    public void broadcastChanges() {
        if (isServerSide()) {
            var host = getHost();
            craftProgress = host.getThreadProgress(page);

            // Which grid slots the current job uses, and which hold an item it doesn't want (as AE2's menu does)
            enabledSlots = 0;
            invalidSlots = 0;
            var plan = host.getThreadPlan(page);
            if (plan != null) {
                var inv = host.getThreadInventory(page);
                for (var i = 0; i < GRID_SIZE; i++) {
                    if (plan.isSlotEnabled(i)) {
                        enabledSlots |= 1 << i;
                        var stack = inv.getStackInSlot(i);
                        if (!stack.isEmpty() && !isValidItemForSlot(page, i, stack)) {
                            invalidSlots |= 1 << i;
                        }
                    }
                }
            }
        }
        standardDetectAndSendChanges();
    }

    private boolean isValidItemForSlot(int thread, int slot, ItemStack stack) {
        var plan = getHost().getThreadPlan(thread);
        return plan != null && plan.isItemValid(slot, AEItemKey.of(stack), getHost().getLevel());
    }

    @Override
    public int getCurrentProgress() {
        return craftProgress;
    }

    @Override
    public int getMaxProgress() {
        return MAX_CRAFT_PROGRESS;
    }

    /** A slot of a job's crafting grid, shown only on that job's page. Like AE2's MolecularAssemblerPatternSlot. */
    private static class GridSlot extends AppEngSlot implements IOptionalSlot {
        private final MEGAMolecularAssemblerMenu menu;
        private final int thread;

        GridSlot(MEGAMolecularAssemblerMenu menu, InternalInventory inv, int slot, int thread) {
            super(inv, slot);
            this.menu = menu;
            this.thread = thread;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return super.mayPlace(stack) && menu.isValidItemForSlot(thread, getSlotIndex(), stack);
        }

        @Override
        protected boolean getCurrentValidationState() {
            return getItem().isEmpty() || (menu.invalidSlots & (1 << getSlotIndex())) == 0;
        }

        @Override
        public boolean isRenderDisabled() {
            return true; // The background draws the grid
        }

        @Override
        public boolean isSlotEnabled() {
            if (thread != menu.page) {
                return false;
            }
            // An item can always be taken out
            return !getInventory().getStackInSlot(getSlotIndex()).isEmpty()
                    || (menu.enabledSlots & (1 << getSlotIndex())) != 0;
        }

        @Override
        public Point getBackgroundPos() {
            return new Point(x - 1, y - 1);
        }
    }

    private static class ThreadOutputSlot extends OutputSlot {
        private final MEGAMolecularAssemblerMenu menu;
        private final int thread;

        ThreadOutputSlot(MEGAMolecularAssemblerMenu menu, InternalInventory inv, int thread) {
            super(inv, GRID_SIZE, null);
            this.menu = menu;
            this.thread = thread;
        }

        @Override
        public boolean isSlotEnabled() {
            return thread == menu.page;
        }
    }
}
