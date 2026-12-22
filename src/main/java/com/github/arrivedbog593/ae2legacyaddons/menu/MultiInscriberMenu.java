package com.github.arrivedbog593.ae2legacyaddons.menu;

import appeng.api.config.InscriberInputCapacity;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.inventories.InternalInventory;
import appeng.api.util.IConfigManager;
import appeng.blockentity.misc.InscriberRecipes;
import appeng.core.definitions.AEItems;
import appeng.core.localization.Side;
import appeng.core.localization.Tooltips;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.implementations.UpgradeableMenu;
import appeng.menu.interfaces.IProgressProvider;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.OutputSlot;
import appeng.util.Icon;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The menu of an inscriber of the {@link MultiInscriberBlockEntity} family: AE2's inscriber menu, one page per job
 * (as ExtendedAE's Extended Inscriber), with AE2 Things' press locks.
 */
public class MultiInscriberMenu extends UpgradeableMenu<MultiInscriberBlockEntity> implements IProgressProvider {
    private static final ClientActionKey<Integer> SET_PAGE = new ClientActionKey<>("setPage");
    private static final ClientActionKey<Boolean> SET_TOP_LOCK = new ClientActionKey<>("setTopLock");
    private static final ClientActionKey<Boolean> SET_BOTTOM_LOCK = new ClientActionKey<>("setBottomLock");

    @GuiSync(2)
    public int maxProcessingTime = -1;
    @GuiSync(3)
    public int processingTime = -1;
    @GuiSync(7)
    public YesNo separateSides = YesNo.NO;
    @GuiSync(8)
    public YesNo autoExport = YesNo.NO;
    @GuiSync(9)
    public InscriberInputCapacity bufferSize = InscriberInputCapacity.SIXTY_FOUR;
    @GuiSync(10)
    public boolean topLocked = true;
    @GuiSync(11)
    public boolean bottomLocked = true;
    @GuiSync(12)
    public int page;

    public MultiInscriberMenu(MenuType<?> menuType, int id, Inventory playerInventory, MultiInscriberBlockEntity host) {
        super(menuType, id, playerInventory, host);
        registerClientAction(SET_PAGE, ByteBufCodecs.VAR_INT, this::setPage);
        registerClientAction(SET_TOP_LOCK, ByteBufCodecs.BOOL, this::setTopLocked);
        registerClientAction(SET_BOTTOM_LOCK, ByteBufCodecs.BOOL, this::setBottomLocked);

        for (var job = 0; job < host.getJobCount(); job++) {
            var inv = host.getJob(job).getInventory();

            var top = new JobSlot(inv, 0, job);
            top.setIcon(Icon.BACKGROUND_PLATE);
            top.setEmptyTooltip(
                    () -> separateSides == YesNo.YES ? Tooltips.inputSlot(Side.TOP) : Tooltips.inputSlot(Side.ANY));
            addSlot(top, SlotSemantics.INSCRIBER_PLATE_TOP);

            var bottom = new JobSlot(inv, 1, job);
            bottom.setIcon(Icon.BACKGROUND_PLATE);
            bottom.setEmptyTooltip(
                    () -> separateSides == YesNo.YES ? Tooltips.inputSlot(Side.BOTTOM) : Tooltips.inputSlot(Side.ANY));
            addSlot(bottom, SlotSemantics.INSCRIBER_PLATE_BOTTOM);

            var middle = new JobInputSlot(inv, job);
            middle.setIcon(Icon.BACKGROUND_INGOT);
            middle.setEmptyTooltip(() -> separateSides == YesNo.YES
                    ? Tooltips.inputSlot(Side.LEFT, Side.RIGHT, Side.BACK, Side.FRONT)
                    : Tooltips.inputSlot(Side.ANY));
            addSlot(middle, SlotSemantics.MACHINE_INPUT);

            var output = new JobOutputSlot(inv, job);
            output.setEmptyTooltip(() -> separateSides == YesNo.YES
                    ? Tooltips.outputSlot(Side.LEFT, Side.RIGHT, Side.BACK, Side.FRONT)
                    : Tooltips.outputSlot(Side.ANY));
            addSlot(output, SlotSemantics.MACHINE_OUTPUT);
        }
    }

    /** The slot semantics of one job, in the order the screen lays them out. */
    public static final SlotSemantic[] JOB_SEMANTICS = {
        SlotSemantics.INSCRIBER_PLATE_TOP,
        SlotSemantics.INSCRIBER_PLATE_BOTTOM,
        SlotSemantics.MACHINE_INPUT,
        SlotSemantics.MACHINE_OUTPUT
    };

    public int getJobCount() {
        return getHost().getJobCount();
    }

    /** Shows the job of the given page; from the client, the server follows. */
    public void setPage(int page) {
        page = Math.clamp(page, 0, getJobCount() - 1);
        if (isClientSide()) {
            sendClientAction(SET_PAGE, page);
        }
        this.page = page;
    }

    public void setTopLocked(boolean locked) {
        if (isClientSide()) {
            sendClientAction(SET_TOP_LOCK, locked);
        } else {
            getHost().setTopLocked(locked);
        }
        topLocked = locked;
    }

    public void setBottomLocked(boolean locked) {
        if (isClientSide()) {
            sendClientAction(SET_BOTTOM_LOCK, locked);
        } else {
            getHost().setBottomLocked(locked);
        }
        bottomLocked = locked;
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {
        separateSides = cm.getSetting(Settings.INSCRIBER_SEPARATE_SIDES);
        autoExport = cm.getSetting(Settings.AUTO_EXPORT);
        bufferSize = cm.getSetting(Settings.INSCRIBER_INPUT_CAPACITY);
    }

    @Override
    protected void standardDetectAndSendChanges() {
        if (isServerSide()) {
            var host = getHost();
            maxProcessingTime = host.getSpeed().maxProcessingTime();
            processingTime = host.getJob(Math.min(page, host.getJobCount() - 1)).getProcessingTime();
            topLocked = host.isTopLocked();
            bottomLocked = host.isBottomLocked();
        }
        super.standardDetectAndSendChanges();
    }

    // AE2's InscriberMenu#isValidForSlot, for the job the slot belongs to.
    @Override
    public boolean isValidForSlot(Slot slot, ItemStack stack) {
        if (!(getHost().getLevel() instanceof ServerLevel level) || !(slot instanceof JobSlot jobSlot)) {
            return true;
        }

        var inv = getHost().getJob(jobSlot.job).getInventory();
        var top = inv.getStackInSlot(0);
        var bottom = inv.getStackInSlot(1);

        var index = jobSlot.getSlotIndex();
        if (index == 2) {
            var press = AEItems.NAME_PRESS;
            if (press.is(top) || press.is(bottom)) {
                return !press.is(stack);
            }
            return InscriberRecipes.findRecipe(level, stack, top, bottom, false) != null;
        } else if (index == 0 && !bottom.isEmpty() || index == 1 && !top.isEmpty()) {
            var other = index == 0 ? bottom : top;
            var namePress = AEItems.NAME_PRESS;
            if (namePress.is(other)) {
                return namePress.is(stack);
            }
            // A partial recipe match, ignoring the input
            return InscriberRecipes.isValidOptionalIngredientCombination(level, stack, other);
        }
        return true;
    }

    @Override
    public int getCurrentProgress() {
        return processingTime;
    }

    @Override
    public int getMaxProgress() {
        return maxProcessingTime;
    }

    public YesNo getSeparateSides() {
        return separateSides;
    }

    public YesNo getAutoExport() {
        return autoExport;
    }

    public InscriberInputCapacity getBufferSize() {
        return bufferSize;
    }

    /** A press or input slot of one job, shown only on that job's page. */
    private class JobSlot extends AppEngSlot {
        private final int job;

        JobSlot(InternalInventory inv, int slot, int job) {
            super(inv, slot);
            this.job = job;
        }

        @Override
        public boolean isSlotEnabled() {
            return job == page;
        }
    }

    // The input slot: what a player puts in here stays in its job (see MultiInscriberBlockEntity#shareInputs).
    private class JobInputSlot extends JobSlot {
        JobInputSlot(InternalInventory inv, int job) {
            super(inv, 2, job);
        }

        @Override
        public void setChanged() {
            super.setChanged();
            getHost().getJob(super.job).markManualInput();
        }
    }

    private class JobOutputSlot extends OutputSlot {
        private final int job;

        JobOutputSlot(InternalInventory inv, int job) {
            super(inv, 3, null);
            this.job = job;
        }

        @Override
        public boolean isSlotEnabled() {
            return job == page;
        }
    }
}
