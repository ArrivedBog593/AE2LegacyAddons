package com.github.arrivedbog593.ae2legacyaddons.storage;

import appeng.api.config.Actionable;
import appeng.api.config.IncludeExclude;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.core.definitions.AEItems;
import appeng.util.prioritylist.FuzzyPriorityList;
import appeng.util.prioritylist.IPartitionList;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDriveComponents;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.HardDriveItem;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;

/**
 * A Hard Drive as AE2 sees it. Unlike a regular cell there is no limit of types and no per-type overhead: the drive
 * only counts the total amount it holds, up to {@link HardDriveItem#getCapacity()}.
 * <p>
 * Without a {@link HardDriveStorage} (on a client) the inventory is read-only: it knows only what the item carries,
 * which is enough for its status and tooltip.
 */
public final class HardDriveInventory implements StorageCell {
    private final HardDriveItem drive;
    private final ItemStack stack;
    @Nullable
    private final ISaveProvider container;
    @Nullable
    private final HardDriveStorage storage;

    private final IPartitionList partitionList;
    private final IncludeExclude partitionListMode;
    private final boolean hasVoidUpgrade;

    /** The live contents in {@link HardDriveStorage}; null while the drive is empty or without a storage. */
    @Nullable
    private Object2LongMap<AEKey> contents;

    private long storedAmount;
    private boolean persisted = true;

    HardDriveInventory(
            HardDriveItem drive, ItemStack stack, @Nullable ISaveProvider container, @Nullable HardDriveStorage storage) {
        this.drive = drive;
        this.stack = stack;
        this.container = container;
        this.storage = storage;

        var upgrades = drive.getUpgrades(stack);
        var builder = IPartitionList.builder();
        if (upgrades.isInstalled(AEItems.FUZZY_CARD)) {
            builder.fuzzyMode(drive.getFuzzyMode(stack));
        }
        builder.addAll(drive.getConfigInventory(stack).keySet());
        this.partitionList = builder.build();
        this.partitionListMode =
                upgrades.isInstalled(AEItems.INVERTER_CARD) ? IncludeExclude.BLACKLIST : IncludeExclude.WHITELIST;
        this.hasVoidUpgrade = upgrades.isInstalled(AEItems.VOID_CARD);

        var id = getDriveId();
        if (storage != null && id != null) {
            this.contents = storage.get(id);
            if (this.contents == null) {
                // The id points at nothing (a drive copied from another world, or recovered and then wiped).
                stack.remove(HardDriveComponents.DRIVE_ID);
                stack.remove(HardDriveComponents.STORED_AMOUNT);
            }
        }

        this.storedAmount = contents != null
                ? contents.values().longStream().sum()
                : stack.getOrDefault(HardDriveComponents.STORED_AMOUNT, 0L);
    }

    @Nullable
    public UUID getDriveId() {
        return stack.get(HardDriveComponents.DRIVE_ID);
    }

    public long getStoredAmount() {
        return storedAmount;
    }

    public long getCapacity() {
        return drive.getCapacity();
    }

    public boolean isPartitioned() {
        return !partitionList.isEmpty();
    }

    public boolean isFuzzy() {
        return partitionList instanceof FuzzyPriorityList;
    }

    public IncludeExclude getPartitionListMode() {
        return partitionListMode;
    }

    @Override
    public CellState getStatus() {
        if (storedAmount <= 0) {
            return CellState.EMPTY;
        }
        return storedAmount >= getCapacity() ? CellState.FULL : CellState.NOT_EMPTY;
    }

    @Override
    public double getIdleDrain() {
        return drive.getIdleDrain();
    }

    @Override
    public Component getDescription() {
        return stack.getHoverName();
    }

    @Override
    public boolean canFitInsideCell() {
        // Only an empty drive may be stored in another cell: its contents would otherwise be nested.
        return storedAmount <= 0;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        if (contents != null) {
            for (var entry : contents.object2LongEntrySet()) {
                out.add(entry.getKey(), entry.getLongValue());
            }
        }
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (storage == null || amount <= 0 || !drive.getKeyType().contains(what) || drive.isBlackListed(what)) {
            return 0;
        }

        if (!partitionList.matchesFilter(what, partitionListMode)) {
            return 0;
        }

        // A non-empty storage cell must never end up inside this one.
        if (what instanceof AEItemKey itemKey) {
            var cell = StorageCells.getCellInventory(itemKey.toStack(), null);
            if (cell != null && !cell.canFitInsideCell()) {
                return 0;
            }
        }

        var inserted = Math.clamp(getCapacity() - storedAmount, 0, amount);

        if (inserted > 0 && mode == Actionable.MODULATE) {
            getOrCreateContents().mergeLong(what, inserted, Long::sum);
            storedAmount += inserted;
            saveChanges();
        }

        if (!hasVoidUpgrade) {
            return inserted;
        }
        // As with AE2's cells: a full, unpartitioned drive only voids what it already holds, never anything else.
        if (!isPartitioned() && inserted < amount) {
            return contents != null && contents.containsKey(what) ? amount : inserted;
        }
        return amount;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (contents == null || amount <= 0) {
            return 0;
        }

        var current = contents.getLong(what);
        var extracted = Math.min(current, amount);

        if (extracted > 0 && mode == Actionable.MODULATE) {
            if (extracted == current) {
                contents.removeLong(what);
            } else {
                contents.put(what, current - extracted);
            }
            storedAmount -= extracted;
            saveChanges();
        }

        return extracted;
    }

    @Override
    public void persist() {
        if (persisted || storage == null) {
            return;
        }

        var id = getDriveId();
        if (storedAmount <= 0) {
            // An empty drive keeps nothing in the world: it frees its id and is plain again.
            if (id != null) {
                storage.remove(id);
            }
            contents = null;
            stack.remove(HardDriveComponents.DRIVE_ID);
            stack.remove(HardDriveComponents.STORED_AMOUNT);
        } else {
            storage.setDirty();
            stack.set(HardDriveComponents.STORED_AMOUNT, storedAmount);
        }

        persisted = true;
    }

    private Object2LongMap<AEKey> getOrCreateContents() {
        if (contents == null) {
            // Only called with a storage: insert returns early without one.
            var worldStorage = Objects.requireNonNull(storage);
            var id = worldStorage.create();
            stack.set(HardDriveComponents.DRIVE_ID, id);
            contents = Objects.requireNonNull(worldStorage.get(id));
        }
        return contents;
    }

    private void saveChanges() {
        persisted = false;
        if (container != null) {
            container.saveChanges();
        } else {
            // Nothing will call persist() later: write it through now.
            persist();
        }
    }
}
