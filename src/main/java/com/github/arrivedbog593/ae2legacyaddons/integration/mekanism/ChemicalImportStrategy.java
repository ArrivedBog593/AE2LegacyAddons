package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import com.mojang.logging.LogUtils;
import mekanism.api.Action;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/** Lets an import bus pull chemicals out of the block it faces. */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ChemicalImportStrategy implements StackImportStrategy {
    private static final Logger LOG = LogUtils.getLogger();

    private final BlockCapabilityCache<IChemicalHandler, @Nullable Direction> cache;

    public ChemicalImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.cache = BlockCapabilityCache.create(ChemicalCapabilities.BLOCK, level, fromPos, fromSide);
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        if (!context.isKeyTypeEnabled(ChemicalKeyType.TYPE)) {
            return false;
        }

        var handler = cache.getCapability();
        if (handler == null) {
            return false;
        }

        var remaining = context.getOperationsRemaining() * (long) ChemicalKeyType.TYPE.getAmountPerOperation();
        var inv = context.getInternalStorage().getInventory();

        for (var tank = 0; tank < handler.getChemicalTanks() && remaining > 0; tank++) {
            var key = ChemicalKey.of(handler.getChemicalInTank(tank));
            if (key == null || context.isInFilter(key) == context.isInverted()) {
                continue;
            }

            // Only take what the network can hold: partitioned or full cells may take less, or nothing.
            var accepted = inv.insert(key, remaining, Actionable.SIMULATE, context.getActionSource());
            if (accepted <= 0) {
                continue;
            }

            var extracted = handler.extractChemical(key.toStack(accepted), Action.EXECUTE).getAmount();
            if (extracted <= 0) {
                continue;
            }

            var inserted = inv.insert(key, extracted, Actionable.MODULATE, context.getActionSource());
            if (inserted < extracted) {
                // Give back what the network refused after all.
                var leftover = handler.insertChemical(key.toStack(extracted - inserted), Action.EXECUTE)
                        .getAmount();
                if (leftover > 0) {
                    LOG.warn("Import bus: the network refused {} mB of {} and the source took it back only in part; "
                            + "voided {} mB", extracted - inserted, key, leftover);
                }
            }

            context.reduceOperationsRemaining(Math.max(1, inserted / ChemicalKeyType.TYPE.getAmountPerOperation()));
            remaining -= inserted;
        }

        return false;
    }
}
