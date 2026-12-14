package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.storage.MEStorage;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

/** Lets a storage bus use the chemicals of the block it faces. */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ChemicalExternalStorageStrategy implements ExternalStorageStrategy {
    private final BlockCapabilityCache<IChemicalHandler, @Nullable Direction> cache;

    public ChemicalExternalStorageStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.cache = BlockCapabilityCache.create(ChemicalCapabilities.BLOCK, level, fromPos, fromSide);
    }

    @Nullable
    @Override
    public MEStorage createWrapper(boolean extractableOnly, Runnable injectOrExtractCallback) {
        var handler = cache.getCapability();
        return handler == null ? null : new ChemicalHandlerFacade(handler, extractableOnly, injectOrExtractCallback);
    }
}
