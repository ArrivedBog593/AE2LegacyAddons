package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.storage.StorageHelper;
import com.mojang.logging.LogUtils;
import mekanism.api.Action;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/** Lets an export bus, and a pattern provider pushing a pattern's inputs, put chemicals into the block it faces. */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ChemicalExportStrategy implements StackExportStrategy {
    private static final Logger LOG = LogUtils.getLogger();

    private final BlockCapabilityCache<IChemicalHandler, @Nullable Direction> cache;

    public ChemicalExportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.cache = BlockCapabilityCache.create(ChemicalCapabilities.BLOCK, level, fromPos, fromSide);
    }

    @Override
    public long transfer(StackTransferContext context, AEKey what, long amount) {
        if (!(what instanceof ChemicalKey key)) {
            return 0;
        }

        var handler = cache.getCapability();
        if (handler == null) {
            return 0;
        }

        var inv = context.getInternalStorage().getInventory();
        var energy = context.getEnergySource();
        var source = context.getActionSource();

        var available = StorageHelper.poweredExtraction(energy, inv, what, amount, source, Actionable.SIMULATE);
        var fits = available - handler.insertChemical(key.toStack(available), Action.SIMULATE).getAmount();
        if (fits <= 0) {
            return 0;
        }

        var extracted = StorageHelper.poweredExtraction(energy, inv, what, fits, source, Actionable.MODULATE);
        var inserted = extracted - handler.insertChemical(key.toStack(extracted), Action.EXECUTE).getAmount();
        if (inserted < extracted) {
            // Give back what the target refused after all.
            var leftover = extracted - inserted;
            leftover -= inv.insert(what, leftover, Actionable.MODULATE, source);
            if (leftover > 0) {
                LOG.error("Export bus: the target refused {} mB of {} and the network took it back only in part; "
                        + "voided {} mB", extracted - inserted, key, leftover);
            }
        }
        return inserted;
    }

    @Override
    public long push(AEKey what, long amount, Actionable mode) {
        if (!(what instanceof ChemicalKey key)) {
            return 0;
        }

        var handler = cache.getCapability();
        if (handler == null) {
            return 0;
        }

        return amount - handler.insertChemical(key.toStack(amount), ChemicalHandlerFacade.action(mode)).getAmount();
    }
}
