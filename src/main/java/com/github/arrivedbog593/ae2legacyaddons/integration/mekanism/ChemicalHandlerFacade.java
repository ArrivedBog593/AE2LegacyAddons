package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.core.localization.GuiText;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekTexts;
import mekanism.api.Action;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.network.chat.Component;

/** A block's chemical handler seen as ME storage, for the storage bus. */
public record ChemicalHandlerFacade(IChemicalHandler handler, boolean extractableOnly, Runnable changeListener)
        implements MEStorage {
    // Clamp reported amounts, so that adding them up never overflows.
    private static final long MAX_REPORTED_AMOUNT = 1L << 42;

    static Action action(Actionable mode) {
        return Action.get(mode == Actionable.MODULATE);
    }

    static Actionable actionable(Action action) {
        return action.execute() ? Actionable.MODULATE : Actionable.SIMULATE;
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof ChemicalKey key)) {
            return 0;
        }

        var inserted = amount - handler.insertChemical(key.toStack(amount), action(mode)).getAmount();
        if (inserted > 0 && mode == Actionable.MODULATE) {
            changeListener.run();
        }
        return inserted;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof ChemicalKey key)) {
            return 0;
        }

        var extracted = handler.extractChemical(key.toStack(amount), action(mode)).getAmount();
        if (extracted > 0 && mode == Actionable.MODULATE) {
            changeListener.run();
        }
        return extracted;
    }

    @Override
    public Component getDescription() {
        return GuiText.ExternalStorage.text(AppMekTexts.Chemicals.text());
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        for (var tank = 0; tank < handler.getChemicalTanks(); tank++) {
            var stack = handler.getChemicalInTank(tank);
            var key = ChemicalKey.of(stack);
            if (key == null) {
                continue;
            }
            // Leave out what cannot be taken out, when the storage bus asks for that.
            if (extractableOnly && handler.extractChemical(stack, Action.SIMULATE).isEmpty()) {
                continue;
            }
            out.add(key, Math.min(stack.getAmount(), MAX_REPORTED_AMOUNT));
        }
    }
}
