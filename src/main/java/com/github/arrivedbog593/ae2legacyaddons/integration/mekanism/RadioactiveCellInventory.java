package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAComponents;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAConfig;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class RadioactiveCellInventory implements StorageCell {
    static final int MAX_BYTES = 256;
    private static final int MAX_MB = MAX_BYTES * ChemicalKeyType.TYPE.getAmountPerByte();
    // Not radioactive, but only this cell may take it, and only if the config allows it.
    private static final Identifier SPENT_NUCLEAR_WASTE =
            Identifier.fromNamespaceAndPath("mekanism", "spent_nuclear_waste");

    @Nullable
    private final ISaveProvider container;
    private final ItemStack stack;

    @Nullable
    private AEKey storedChemical;
    @Nullable
    private final ChemicalKey filterChemical;
    private long chemAmount;
    private boolean isPersisted = true;

    RadioactiveCellInventory(ItemStack stack, @Nullable ISaveProvider container) {
        this.stack = stack;
        this.container = container;

        var cell = (RadioactiveCellItem) stack.getItem();
        var filter = cell.getConfigInventory(this.stack).getKey(0);
        filterChemical = filter instanceof ChemicalKey chemical ? chemical : null;

        storedChemical = stack.get(MEGAComponents.RADIOACTIVE_CELL_CHEMICAL);
        chemAmount = stack.getOrDefault(MEGAComponents.RADIOACTIVE_CELL_AMOUNT, 0L);
    }

    @Override
    public CellState getStatus() {
        if (chemAmount == 0) {
            return CellState.EMPTY;
        }

        if (chemAmount == MAX_MB) {
            return CellState.FULL;
        }

        if (chemAmount > MAX_MB / 2) {
            return CellState.TYPES_FULL;
        }

        if (!Objects.equals(storedChemical, getFilterChemical())) {
            return CellState.FULL;
        }

        return CellState.NOT_EMPTY;
    }

    @Nullable
    public AEKey getStoredChemical() {
        return storedChemical;
    }

    public long getChemAmount() {
        return chemAmount;
    }

    @Nullable
    public AEKey getFilterChemical() {
        return filterChemical;
    }

    public long getUsedBytes() {
        return chemAmount / ChemicalKeyType.TYPE.getAmountPerByte();
    }

    @Override
    public double getIdleDrain() {
        return 250.0f;
    }

    public boolean isBlackListed(AEKey what) {
        return !(what instanceof ChemicalKey key)
                || (key.getId().equals(SPENT_NUCLEAR_WASTE)
                        ? !MEGAConfig.CONFIG.isSpentWasteAllowed()
                        : ChemicalAttributeValidator.DEFAULT.process(key.getChemicalHolder()));
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount == 0 || !ChemicalKeyType.TYPE.contains(what)) {
            return 0;
        }

        if (!what.equals(filterChemical) || isBlackListed(what)) {
            return 0;
        }

        if (storedChemical != null && !storedChemical.equals(what)) {
            return 0;
        }

        if (chemAmount == MAX_MB) {
            return 0;
        }

        long remainingAmount = Math.max(0, MAX_MB - chemAmount);
        if (amount > remainingAmount) {
            amount = remainingAmount;
        }

        if (mode == Actionable.MODULATE) {
            if (storedChemical == null) {
                storedChemical = what;
            }

            chemAmount += amount;
            saveChanges();
        }

        return amount;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        var extractAmount = Math.min(Integer.MAX_VALUE, amount);
        var currentCount = chemAmount;

        if (chemAmount > 0 && Objects.equals(storedChemical, what)) {
            if (extractAmount >= currentCount) {
                if (mode == Actionable.MODULATE) {
                    storedChemical = null;
                    chemAmount = 0;
                    saveChanges();
                }

                return currentCount;
            } else {
                if (mode == Actionable.MODULATE) {
                    chemAmount -= extractAmount;
                    saveChanges();
                }

                return extractAmount;
            }
        }
        return 0;
    }

    protected void saveChanges() {
        isPersisted = false;

        if (container != null) {
            container.saveChanges();
        } else {
            persist();
        }
    }

    @Override
    public void persist() {
        if (isPersisted) {
            return;
        }

        if (storedChemical == null || chemAmount < 0) {
            stack.remove(MEGAComponents.RADIOACTIVE_CELL_CHEMICAL);
            stack.remove(MEGAComponents.RADIOACTIVE_CELL_AMOUNT);
        } else {
            stack.set(MEGAComponents.RADIOACTIVE_CELL_CHEMICAL, storedChemical);
            stack.set(MEGAComponents.RADIOACTIVE_CELL_AMOUNT, chemAmount);
        }

        isPersisted = true;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        if (storedChemical != null && chemAmount > 0) {
            out.add(storedChemical, chemAmount);
        }
    }

    @Override
    public boolean canFitInsideCell() {
        return filterChemical == null && storedChemical == null && chemAmount == 0;
    }

    @Override
    public Component getDescription() {
        return stack.getHoverName();
    }
}
