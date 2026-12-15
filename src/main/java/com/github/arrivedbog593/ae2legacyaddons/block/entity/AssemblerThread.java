package com.github.arrivedbog593.ae2legacyaddons.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import appeng.core.AELog;
import appeng.crafting.CraftingEvent;
import appeng.menu.AutoCraftingMenu;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

/**
 * One crafting job of a {@link MEGAMolecularAssemblerBlockEntity}: its own 3x3 grid, output slot, progress and push
 * direction. Jobs only come from pattern providers, like ExtendedAE's assembler: there is no pattern slot.
 * <p>
 * Adapted from ExtendedAE's {@code CraftingThread} (GlodBlock, LGPL-3.0), itself built on AE2's
 * {@code MolecularAssemblerBlockEntity} (LGPL-3.0), keeping AE2's crafting speeds.
 */
public class AssemblerThread {
    static final int OUTPUT_SLOT = 9;
    private static final int MAX_PROGRESS = 100;

    private final MEGAMolecularAssemblerBlockEntity host;
    private final AppEngInternalInventory gridInv;
    private final InternalInventory gridInvExt;
    private final CraftingContainer craftingInv;
    @Nullable
    private IMolecularAssemblerSupportedPattern plan;
    /** A plan read from saved data, decoded on the first tick once the level is there. */
    private ItemStack savedPlan = ItemStack.EMPTY;
    @Nullable
    private Direction pushDirection;
    private double progress;
    private boolean awake;
    private boolean reboot = true;

    AssemblerThread(MEGAMolecularAssemblerBlockEntity host) {
        this.host = host;
        this.gridInv = new AppEngInternalInventory(host, OUTPUT_SLOT + 1, 1);
        this.gridInvExt = new FilteredInternalInventory(gridInv, new OutputOnlyFilter());
        this.craftingInv = new TransientCraftingContainer(new SilentCraftingMenu(), 3, 3);
    }

    boolean isAwake() {
        return awake;
    }

    InternalInventory getGridInventory() {
        return gridInv;
    }

    InternalInventory getExposedInventory() {
        return gridInvExt;
    }

    int getProgress() {
        return (int) progress;
    }

    /** Server side only: the client never knows the plan. */
    @Nullable
    IMolecularAssemblerSupportedPattern getPlan() {
        return plan;
    }

    /** A thread takes a job while its whole grid, output included, is empty. */
    boolean acceptJob(IPatternDetails details, KeyCounter[] inputs, Direction ejectionDirection) {
        if (!gridInv.isEmpty() || !savedPlan.isEmpty()
                || !(details instanceof IMolecularAssemblerSupportedPattern pattern)) {
            return false;
        }

        plan = pattern;
        pushDirection = ejectionDirection;
        progress = 0;
        pattern.fillCraftingGrid(inputs, gridInv::setItemDirect);
        for (var list : inputs) {
            list.removeZeros();
            if (!list.isEmpty()) {
                throw new IllegalStateException(
                        "Could not fill the crafting grid with some items, including " + list.iterator().next());
            }
        }

        updateAwake();
        host.saveChanges();
        return true;
    }

    /** Decodes a plan read from saved data. */
    void restorePlan() {
        if (savedPlan.isEmpty() || host.getLevel() == null) {
            return;
        }

        if (PatternDetailsHelper.decodePattern(savedPlan, host.getLevel())
                instanceof IMolecularAssemblerSupportedPattern pattern) {
            plan = pattern;
        } else {
            AELog.warn("Unable to restore auto-crafting pattern after load: %s", savedPlan);
            pushDirection = null;
        }
        savedPlan = ItemStack.EMPTY;
        reboot = true;
        updateAwake();
    }

    void write(ValueOutput output) {
        if (plan != null) {
            output.store("plan", ItemStack.OPTIONAL_CODEC, plan.getDefinition().toStack());
        } else if (!savedPlan.isEmpty()) {
            output.store("plan", ItemStack.OPTIONAL_CODEC, savedPlan);
        }
        if (pushDirection != null) {
            output.putInt("pushDirection", pushDirection.ordinal());
        }
    }

    void read(ValueInput input) {
        plan = null;
        savedPlan = input.read("plan", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
        var direction = input.getIntOr("pushDirection", -1);
        pushDirection = direction >= 0 ? Direction.values()[direction] : null;
        progress = 0;
    }

    /**
     * Advances this job by a tick of the grid.
     *
     * @param crafted receives the item crafted this tick, if any, for the assembler's animation
     */
    TickRateModulation tick(int speedCards, int ticksSinceLastCall, ItemStack[] crafted) {
        if (!gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            pushOut(gridInv.getStackInSlot(OUTPUT_SLOT));
            ejectHeldItems();
            updateAwake();
            progress = 0;
            return awake ? TickRateModulation.IDLE : TickRateModulation.SLEEP;
        }

        if (plan == null) {
            // Clear anything left behind, such as the items of a pattern that could not be restored
            ejectHeldItems();
            updateAwake();
            return TickRateModulation.SLEEP;
        }

        if (reboot) {
            ticksSinceLastCall = 1;
        }
        reboot = false;
        if (!awake) {
            return TickRateModulation.SLEEP;
        }

        var speed = getSpeed(speedCards);
        progress += usePower(ticksSinceLastCall, speed, speed / 10.0);
        if (progress < MAX_PROGRESS) {
            return TickRateModulation.FASTER;
        }

        var output = craft();
        if (!output.isEmpty() && crafted[0].isEmpty()) {
            crafted[0] = output;
        }
        return awake ? TickRateModulation.IDLE : TickRateModulation.SLEEP;
    }

    /** AE2's assembler speeds, by number of acceleration cards. */
    static int getSpeed(int speedCards) {
        return switch (speedCards) {
            case 1 -> 13;
            case 2 -> 17;
            case 3 -> 20;
            case 4 -> 25;
            case 5 -> 50;
            default -> 10;
        };
    }

    private ItemStack craft() {
        progress = 0;
        for (var x = 0; x < craftingInv.getContainerSize(); x++) {
            craftingInv.setItem(x, gridInv.getStackInSlot(x));
        }

        var positionedInput = craftingInv.asPositionedCraftInput();
        var input = positionedInput.input();
        var level = host.getLevel();
        var output = plan == null || level == null ? ItemStack.EMPTY : plan.assemble(input, level);

        if (plan == null || level == null || output.isEmpty()) {
            AELog.warn("MEGA Molecular Assembler failed to craft; the ingredients are returned.");
            finishJob();
            return ItemStack.EMPTY;
        }

        output.onCraftedBySystem(level);
        CraftingEvent.fireAutoCraftingEvent(level, plan, output, craftingInv);
        var remainders = plan.getRemainingItems(input);
        pushOut(output.copy());

        // The grid keeps only the crafting remainders, in place
        var left = positionedInput.left();
        var top = positionedInput.top();
        for (var y = 0; y < craftingInv.getHeight(); y++) {
            for (var x = 0; x < craftingInv.getWidth(); x++) {
                if (y < top || x < left) {
                    gridInv.setItemDirect(x + y * craftingInv.getWidth(), ItemStack.EMPTY);
                }
            }
        }
        for (var y = 0; y < input.height(); y++) {
            for (var x = 0; x < input.width(); x++) {
                var index = x + left + (y + top) * craftingInv.getWidth();
                gridInv.setItemDirect(index, remainders.get(x + y * input.width()));
            }
        }

        finishJob();
        return output;
    }

    private void finishJob() {
        plan = null;
        ejectHeldItems();
        host.saveChanges();
        updateAwake();
    }

    void updateAwake() {
        var wasAwake = awake;
        awake = plan != null && hasMaterials() || !gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty();
        if (wasAwake != awake) {
            host.onThreadAwakeChanged();
        }
    }

    private boolean hasMaterials() {
        if (plan == null || host.getLevel() == null) {
            return false;
        }
        for (var x = 0; x < craftingInv.getContainerSize(); x++) {
            craftingInv.setItem(x, gridInv.getStackInSlot(x));
        }
        return !plan.assemble(craftingInv.asCraftInput(), host.getLevel()).isEmpty();
    }

    private int usePower(int ticksPassed, int speed, double acceleratorTax) {
        var grid = host.getMainNode().getGrid();
        if (grid == null) {
            return 0;
        }
        var extracted = grid.getEnergyService()
                .extractAEPower(ticksPassed * speed * acceleratorTax, Actionable.MODULATE, PowerMultiplier.CONFIG);
        return (int) (extracted / acceleratorTax);
    }

    /** Moves one leftover the plan doesn't need (or anything, without a plan) to the output slot. */
    private void ejectHeldItems() {
        if (!gridInv.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            return;
        }
        for (var x = 0; x < OUTPUT_SLOT; x++) {
            var stack = gridInv.getStackInSlot(x);
            if (!stack.isEmpty() && (plan == null || !plan.isItemValid(x, AEItemKey.of(stack), host.getLevel()))) {
                gridInv.setItemDirect(OUTPUT_SLOT, stack);
                gridInv.setItemDirect(x, ItemStack.EMPTY);
                host.saveChanges();
                return;
            }
        }
    }

    private void pushOut(ItemStack output) {
        if (pushDirection == null) {
            for (var direction : Direction.values()) {
                output = pushTo(output, direction);
            }
        } else {
            output = pushTo(output, pushDirection);
        }
        if (output.isEmpty() && plan == null) {
            pushDirection = null;
        }
        gridInv.setItemDirect(OUTPUT_SLOT, output);
        host.saveChanges();
    }

    private ItemStack pushTo(ItemStack output, Direction direction) {
        if (output.isEmpty() || host.getLevel() == null) {
            return output;
        }
        var adaptor = InternalInventory.wrapExternal(
                host.getLevel(), host.getBlockPos().relative(direction), direction.getOpposite());
        return adaptor == null ? output : adaptor.addItems(output);
    }

    /** From outside, only the output slot can be taken from; nothing can be put in. */
    private static class OutputOnlyFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return slot == OUTPUT_SLOT;
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return false;
        }
    }

    private static class SilentCraftingMenu extends AutoCraftingMenu {
        @Override
        public void slotsChanged(@NonNull Container container) {}
    }
}
