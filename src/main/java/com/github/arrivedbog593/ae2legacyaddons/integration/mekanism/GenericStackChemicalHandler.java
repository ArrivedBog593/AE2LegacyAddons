package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.behaviors.GenericInternalInventory;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;

/**
 * An AE2 generic inventory (an interface's storage, a pattern provider's return slots...) seen as a chemical handler,
 * so Mekanism's pipes can fill and drain it. One tank per slot.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class GenericStackChemicalHandler implements IChemicalHandler {
    private final GenericInternalInventory inv;

    public GenericStackChemicalHandler(GenericInternalInventory inv) {
        this.inv = inv;
    }

    @Override
    public int getChemicalTanks() {
        return inv.size();
    }

    @Override
    public ChemicalStack getChemicalInTank(int tank) {
        return inv.getKey(tank) instanceof ChemicalKey key ? key.toStack(inv.getAmount(tank)) : ChemicalStack.EMPTY;
    }

    @Override
    public void setChemicalInTank(int tank, ChemicalStack stack) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long getChemicalTankCapacity(int tank) {
        return inv.getCapacity(ChemicalKeyType.TYPE);
    }

    @Override
    public boolean isValid(int tank, ChemicalStack stack) {
        var key = ChemicalKey.of(stack);
        return key == null || inv.isAllowedIn(tank, key);
    }

    @Override
    public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
        var key = ChemicalKey.of(stack);
        if (key == null) {
            return stack;
        }

        var inserted = inv.insert(tank, key, stack.getAmount(), ChemicalHandlerFacade.actionable(action));
        return inserted == stack.getAmount() ? ChemicalStack.EMPTY : stack.copyWithAmount(stack.getAmount() - inserted);
    }

    @Override
    public ChemicalStack extractChemical(int tank, long amount, Action action) {
        if (!(inv.getKey(tank) instanceof ChemicalKey key)) {
            return ChemicalStack.EMPTY;
        }

        var extracted = inv.extract(tank, key, amount, ChemicalHandlerFacade.actionable(action));
        return extracted == 0 ? ChemicalStack.EMPTY : key.toStack(extracted);
    }
}
