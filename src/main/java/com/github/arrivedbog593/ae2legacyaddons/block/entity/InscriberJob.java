package com.github.arrivedbog593.ae2legacyaddons.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.blockentity.misc.InscriberRecipes;
import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipe;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import com.github.arrivedbog593.ae2legacyaddons.recipe.UniversalPress;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * One inscribing job of a {@link MultiInscriberBlockEntity}: its own top and bottom presses, input and output, like a
 * whole AE2 inscriber. Adapted from AE2's {@code InscriberBlockEntity} (LGPL-3.0), ExtendedAE's
 * {@code InscriberThread} (GlodBlock, LGPL-3.0) and AE2 Things' {@code BEAdvancedInscriber} (ProjectET, MIT).
 */
public class InscriberJob {
    private final MultiInscriberBlockEntity host;
    private final AppEngInternalInventory topItemHandler;
    private final AppEngInternalInventory bottomItemHandler;
    // Slot 0 is the input, slot 1 the output.
    private final AppEngInternalInventory sideItemHandler;
    private final InternalInventory inv;
    // To tell a recipe change from a count change.
    private final Map<InternalInventory, ItemStack> lastStacks;

    final InternalInventory topItemHandlerExtern;
    final InternalInventory bottomItemHandlerExtern;
    final InternalInventory sideItemHandlerExtern;
    final InternalInventory combinedItemHandlerExtern;

    private int processingTime;
    // AE2's speed: the press comes down for 16 ticks after the processing, and the item is made half way.
    private boolean smash;
    private int finalStep;
    @Nullable
    private InscriberRecipe cachedTask;
    // Whether the input was put in by a player through the screen: other jobs never take any of it (see
    // MultiInscriberBlockEntity#shareInputs), until it runs out.
    private boolean manualInput;
    // The fast ones make an item at once, without AE2's press: the items made, counted round, so that the client
    // brings the press down once for each (see readFromStream).
    private int crafts;
    // Client side: whether the job has been synced once, so that loading it shows no press coming down.
    private boolean synced;
    // Client side: when the press came down, for the renderer's animation (as AE2's clientStart).
    private long smashStart;
    // Client side: the recipe shown as the result while the press comes back up, and the input it was found for.
    @Nullable
    private InscriberRecipe displayedTask;
    private ItemStack displayedFor = ItemStack.EMPTY;

    InscriberJob(MultiInscriberBlockEntity host, int capacity) {
        this.host = host;
        IAEItemFilter baseFilter = new BaseFilter();
        topItemHandler = new AppEngInternalInventory(host, 1, capacity, baseFilter);
        bottomItemHandler = new AppEngInternalInventory(host, 1, capacity, baseFilter);
        sideItemHandler = new AppEngInternalInventory(host, 2, capacity, baseFilter);
        // The output always holds a full stack, whatever the input capacity.
        sideItemHandler.setMaxStackSize(1, 64);
        inv = new CombinedInternalInventory(topItemHandler, bottomItemHandler, sideItemHandler);
        lastStacks = new IdentityHashMap<>(Map.of(
                topItemHandler, ItemStack.EMPTY, bottomItemHandler, ItemStack.EMPTY, sideItemHandler, ItemStack.EMPTY));

        var automationFilter = new AutomationFilter();
        topItemHandlerExtern = new FilteredInternalInventory(topItemHandler, automationFilter);
        bottomItemHandlerExtern = new FilteredInternalInventory(bottomItemHandler, automationFilter);
        sideItemHandlerExtern = new FilteredInternalInventory(sideItemHandler, automationFilter);
        combinedItemHandlerExtern =
                new CombinedInternalInventory(topItemHandlerExtern, bottomItemHandlerExtern, sideItemHandlerExtern);
    }

    /** Top press, bottom press, input, output. */
    public InternalInventory getInventory() {
        return inv;
    }

    boolean owns(InternalInventory inventory) {
        return inventory == topItemHandler || inventory == bottomItemHandler || inventory == sideItemHandler;
    }

    void setInputCapacity(int capacity) {
        topItemHandler.setMaxStackSize(0, capacity);
        bottomItemHandler.setMaxStackSize(0, capacity);
        sideItemHandler.setMaxStackSize(0, capacity);
    }

    public ItemStack getTop() {
        return topItemHandler.getStackInSlot(0);
    }

    public ItemStack getBottom() {
        return bottomItemHandler.getStackInSlot(0);
    }

    public ItemStack getInput() {
        return sideItemHandler.getStackInSlot(0);
    }

    /** The input slot, for sharing inputs between jobs (no filter: the caller checks the recipe). */
    AppEngInternalInventory getInputInventory() {
        return sideItemHandler;
    }

    public int getProcessingTime() {
        return processingTime;
    }

    void write(ValueOutput data) {
        data.putInt("processingTime", processingTime);
        data.putBoolean("manualInput", manualInput);
    }

    void read(ValueInput data) {
        processingTime = data.getIntOr("processingTime", 0);
        manualInput = data.getBooleanOr("manualInput", false);
        lastStacks.put(topItemHandler, topItemHandler.getStackInSlot(0));
        lastStacks.put(bottomItemHandler, bottomItemHandler.getStackInSlot(0));
        lastStacks.put(sideItemHandler, sideItemHandler.getStackInSlot(0));
    }

    void writeToStream(RegistryFriendlyByteBuf data) {
        for (var i = 0; i < inv.size(); i++) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(data, inv.getStackInSlot(i));
        }
        data.writeBoolean(smash);
        data.writeByte(crafts);
    }

    void readFromStream(RegistryFriendlyByteBuf data) {
        for (var i = 0; i < inv.size(); i++) {
            inv.setItemDirect(i, ItemStack.OPTIONAL_STREAM_CODEC.decode(data));
        }
        cachedTask = null;
        var wasSmashing = smash;
        smash = data.readBoolean();
        if (smash && !wasSmashing) {
            smashStart = System.currentTimeMillis();
        }
        var made = data.readUnsignedByte();
        if (synced && made != crafts) {
            smashStart = System.currentTimeMillis();
        }
        crafts = made;
        synced = true;
    }

    void onChangeInventory(InternalInventory inventory, int slot) {
        if (slot == 0) {
            var same = ItemStack.isSameItemSameComponents(inventory.getStackInSlot(0), lastStacks.get(inventory));
            lastStacks.put(inventory, inventory.getStackInSlot(0).copy());
            if (inventory == sideItemHandler && inventory.getStackInSlot(0).isEmpty()) {
                manualInput = false;
            }
            if (!same) {
                // Another recipe: start over
                processingTime = 0;
                cachedTask = null;
            }
        }
    }

    /** Called when a player changes the input through the screen. */
    public void markManualInput() {
        manualInput = !getInput().isEmpty();
    }

    /** Whether other jobs may take some of the input: only what automation put in. */
    boolean sharesInput() {
        return !manualInput;
    }

    /**
     * Client side: whether the press is coming down (AE2's speed; the fast ones bring it down after each item, from
     * {@link #getSmashStart}), and since when.
     */
    public boolean isSmashing() {
        return smash;
    }

    public long getSmashStart() {
        return smashStart;
    }

    /**
     * Client side: what the job makes from what it holds, for the renderer ({@link #getTask} looks recipes up on the
     * server only). Looked up again only when the input changes.
     */
    @Nullable
    public InscriberRecipe findDisplayedTask() {
        var input = getInput();
        var level = host.getLevel();
        if (input.isEmpty() || level == null) {
            return null;
        }
        if (!ItemStack.isSameItemSameComponents(input, displayedFor)) {
            displayedFor = input.copyWithCount(1);
            displayedTask = InscriberRecipes.findRecipe(level, input, getTop(), getBottom(), true);
        }
        return displayedTask;
    }

    boolean isSleeping() {
        return !hasAutoExportWork() && !hasCraftWork();
    }

    private boolean hasAutoExportWork() {
        return !sideItemHandler.getStackInSlot(1).isEmpty() && host.isAutoExport();
    }

    private boolean hasCraftWork() {
        var task = getTask();
        if (task != null) {
            // Only process if the result would fit
            return sideItemHandler.insertItem(1, task.result().create(), true).isEmpty();
        }

        processingTime = 0;
        return smash;
    }

    @Nullable
    InscriberRecipe getTask() {
        if (cachedTask == null && host.getLevel() instanceof ServerLevel level) {
            var input = sideItemHandler.getStackInSlot(0);
            if (input.isEmpty()) {
                return null;
            }
            cachedTask = InscriberRecipes.findRecipe(
                    level, input, topItemHandler.getStackInSlot(0), bottomItemHandler.getStackInSlot(0), true);
        }
        return cachedTask;
    }

    TickRateModulation tick(int ticksSinceLastCall) {
        if (smash) {
            finalStep++;
            if (finalStep == 8) {
                craft();
            } else if (finalStep == 16) {
                finalStep = 0;
                smash = false;
                host.markForUpdate();
            }
        } else if (hasCraftWork()) {
            var speed = host.getSpeed();
            var factor = speed.factor(host.getInstalledSpeedCards());
            // AE2's inscriber counts one step a tick; the advanced one makes up for the ticks it was not called.
            var steps = speed == MultiInscriberBlockEntity.Speed.FAST
                    ? factor * Math.max(1, ticksSinceLastCall)
                    : factor;
            if (usePower(speed.power(factor))) {
                processingTime += steps;
            }

            if (processingTime > speed.maxProcessingTime()) {
                processingTime = speed.maxProcessingTime();
                var task = getTask();
                if (task != null && sideItemHandler.insertItem(1, task.result().create(), true).isEmpty()) {
                    if (speed == MultiInscriberBlockEntity.Speed.FAST) {
                        // No press animation: done at once
                        craft();
                    } else {
                        smash = true;
                        finalStep = 0;
                        host.markForUpdate();
                    }
                }
            }
        }

        if (pushOutResult()) {
            return TickRateModulation.URGENT;
        }

        return hasCraftWork()
                ? TickRateModulation.URGENT
                : hasAutoExportWork() ? TickRateModulation.SLOWER : TickRateModulation.SLEEP;
    }

    private void craft() {
        var task = getTask();
        if (task != null && sideItemHandler.insertItem(1, task.result().create(), false).isEmpty()) {
            processingTime = 0;
            if (host.getSpeed() == MultiInscriberBlockEntity.Speed.FAST) {
                crafts = (crafts + 1) & 0xFF;
            }
            if (task.getProcessType() == InscriberProcessType.PRESS) {
                topItemHandler.extractItem(0, 1, false);
                bottomItemHandler.extractItem(0, 1, false);
            }
            sideItemHandler.extractItem(0, 1, false);
        }
        host.saveChanges();
    }

    // From the block's own buffer first, then from the network, as AE2's inscriber does.
    private boolean usePower(int amount) {
        var threshold = amount - 0.01;
        IEnergySource source = host;
        if (host.extractAEPower(amount, Actionable.SIMULATE, PowerMultiplier.CONFIG) <= threshold) {
            var grid = host.getMainNode().getGrid();
            if (grid == null) {
                return false;
            }
            source = grid.getEnergyService();
            if (source.extractAEPower(amount, Actionable.SIMULATE, PowerMultiplier.CONFIG) <= threshold) {
                return false;
            }
        }
        source.extractAEPower(amount, Actionable.MODULATE, PowerMultiplier.CONFIG);
        return true;
    }

    // Auto-export: the result into any neighbouring inventory (not above or below with separate sides, as AE2).
    private boolean pushOutResult() {
        if (!hasAutoExportWork() || host.getLevel() == null) {
            return false;
        }

        var pushSides = EnumSet.allOf(Direction.class);
        if (host.isSeparateSides()) {
            pushSides.remove(host.getTop());
            pushSides.remove(host.getTop().getOpposite());
        }

        for (var dir : pushSides) {
            var target = InternalInventory.wrapExternal(
                    host.getLevel(), host.getBlockPos().relative(dir), dir.getOpposite());
            if (target != null) {
                var before = sideItemHandler.getStackInSlot(1).getCount();
                sideItemHandler.insertItem(1, target.addItems(sideItemHandler.extractItem(1, 64, false)), false);
                if (sideItemHandler.getStackInSlot(1).getCount() != before) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether an input fits this job's presses: some recipe takes it with them, as {@link BaseFilter} checks. */
    boolean accepts(ItemStack input) {
        return host.getLevel() instanceof ServerLevel level
                && InscriberRecipes.findRecipe(level, input, getTop(), getBottom(), true) != null;
    }

    // What may go into each slot, from anywhere: only what makes a recipe with the rest. AE2's.
    private class BaseFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inventory, int slot, ItemStack stack) {
            if (!(host.getLevel() instanceof ServerLevel level)) {
                return false;
            }

            // The output: slots and automation never insert there, the job itself does
            if (slot == 1) {
                return true;
            }

            // The name press, always
            if ((inventory == topItemHandler || inventory == bottomItemHandler) && AEItems.NAME_PRESS.is(stack)) {
                return true;
            }
            // Anything can be renamed
            if (inventory == sideItemHandler
                    && (AEItems.NAME_PRESS.is(getTop()) || AEItems.NAME_PRESS.is(getBottom()))) {
                return true;
            }

            var bottom = inventory == bottomItemHandler ? stack : getBottom();
            var middle = inventory == sideItemHandler ? stack : getInput();
            var top = inventory == topItemHandler ? stack : getTop();

            for (var holder : InscriberRecipes.getRecipes(level)) {
                var recipe = holder.value();
                if (!middle.isEmpty() && !recipe.getMiddleInput().test(middle)) {
                    continue;
                }

                if (bottom.isEmpty() && top.isEmpty()) {
                    return true;
                } else if (bottom.isEmpty()) {
                    if (testTop(recipe, top) || testBottom(recipe, top)) {
                        return true;
                    }
                } else if (top.isEmpty()) {
                    if (testBottom(recipe, bottom) || testTop(recipe, bottom)) {
                        return true;
                    }
                } else if ((testTop(recipe, top) && testBottom(recipe, bottom))
                        || (testBottom(recipe, top) && testTop(recipe, bottom))) {
                    return true;
                }
            }
            return false;
        }
    }

    private static boolean testTop(InscriberRecipe recipe, ItemStack stack) {
        return test(recipe, recipe.getTopOptional().orElse(null), stack);
    }

    private static boolean testBottom(InscriberRecipe recipe, ItemStack stack) {
        return test(recipe, recipe.getBottomOptional().orElse(null), stack);
    }

    // With the Universal Inscriber Press standing in, as AE2's own filter tests it through our mixin
    private static boolean test(InscriberRecipe recipe, @Nullable Ingredient press, ItemStack stack) {
        if (press == null) {
            return stack.isEmpty();
        }
        return press.test(stack) || UniversalPress.is(stack) && UniversalPress.standsIn(recipe, press);
    }

    // What pipes and buses may do. The output can always be taken. The presses only when unlocked (AE2 Things'
    // locks), and not while the press comes down: with separate sides from above and below (AE2), otherwise only
    // while the job has no input left, so that automation can swap them between recipes (AE2 Things).
    private class AutomationFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(InternalInventory inventory, int slot, int amount) {
            if (inventory == sideItemHandler) {
                return slot == 1;
            }
            if (smash) {
                return false;
            }
            var locked = inventory == topItemHandler ? host.isTopLocked() : host.isBottomLocked();
            return !locked && (host.isSeparateSides() || getInput().isEmpty());
        }

        @Override
        public boolean allowInsert(InternalInventory inventory, int slot, ItemStack stack) {
            return !(inventory == sideItemHandler && slot == 1) && !smash;
        }
    }
}
