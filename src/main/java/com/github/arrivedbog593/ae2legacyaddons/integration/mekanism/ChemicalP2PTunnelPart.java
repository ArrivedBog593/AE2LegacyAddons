package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.parts.IPartItem;
import appeng.parts.p2p.CapabilityP2PTunnelPart;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;

/**
 * Carries chemicals between the blocks at its input and its outputs. What goes into the input is split evenly among
 * the outputs; what is drawn from an output comes from the block at the input. Its look comes from its part model
 * (assets/ae2legacyaddons/ae2/parts/chemical_p2p_tunnel.json).
 */
public final class ChemicalP2PTunnelPart extends CapabilityP2PTunnelPart<ChemicalP2PTunnelPart, IChemicalHandler> {
    private static final IChemicalHandler EMPTY_HANDLER = new EmptyChemicalHandler();

    // NeoForge declares the capability's context as @Nullable Direction, AE2's tunnel base takes a plain Direction.
    @SuppressWarnings("NullableProblems")
    public ChemicalP2PTunnelPart(IPartItem<?> partItem) {
        super(partItem, ChemicalCapabilities.BLOCK);
        inputHandler = new InputChemicalHandler();
        outputHandler = new OutputChemicalHandler();
        emptyHandler = EMPTY_HANDLER;
    }

    private final class InputChemicalHandler implements IChemicalHandler {
        @Override
        public int getChemicalTanks() {
            return 1;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return ChemicalStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return true;
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            var outputs = getOutputs().size();
            var amount = stack.getAmount();
            if (outputs == 0 || stack.isEmpty()) {
                return stack;
            }

            var perOutput = amount / outputs;
            var overflow = perOutput == 0 ? amount : amount % perOutput;
            var total = 0L;

            for (var target : getOutputs()) {
                try (var guard = target.getAdjacentCapability()) {
                    var toSend = perOutput + overflow;
                    overflow = guard.get().insertChemical(stack.copyWithAmount(toSend), action).getAmount();
                    total += toSend - overflow;
                }
            }

            if (action.execute()) {
                deductTransportCost(total, ChemicalKeyType.TYPE);
            }
            return stack.copyWithAmount(amount - total);
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            return ChemicalStack.EMPTY;
        }
    }

    private final class OutputChemicalHandler implements IChemicalHandler {
        @Override
        public int getChemicalTanks() {
            try (var input = getInputCapability()) {
                return input.get().getChemicalTanks();
            }
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            try (var input = getInputCapability()) {
                return input.get().getChemicalInTank(tank);
            }
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            try (var input = getInputCapability()) {
                input.get().setChemicalInTank(tank, stack);
            }
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            try (var input = getInputCapability()) {
                return input.get().getChemicalTankCapacity(tank);
            }
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            try (var input = getInputCapability()) {
                return input.get().isValid(tank, stack);
            }
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            return stack;
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            try (var input = getInputCapability()) {
                var extracted = input.get().extractChemical(tank, amount, action);
                if (action.execute()) {
                    deductTransportCost(extracted.getAmount(), ChemicalKeyType.TYPE);
                }
                return extracted;
            }
        }
    }

    private static final class EmptyChemicalHandler implements IChemicalHandler {
        @Override
        public int getChemicalTanks() {
            return 0;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return ChemicalStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            return 0;
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return false;
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            return stack;
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            return ChemicalStack.EMPTY;
        }
    }
}
