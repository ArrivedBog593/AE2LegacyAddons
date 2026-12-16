package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.storage.StorageHelper;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaReceiver;

/**
 * An export bus (or a pattern provider) pushes mana into what it faces: a pool, a spreader, the Runic Altar...
 * Adapted from Applied Botanics' {@code ManaStorageExportStrategy}.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ManaExportStrategy implements StackExportStrategy {
    private final BlockCapabilityCache<ManaReceiver, @Nullable Direction> cache;

    public ManaExportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        cache = BlockCapabilityCache.create(BotaniaCapabilities.MANA_RECEIVER, level, fromPos, fromSide);
    }

    @Override
    public long transfer(StackTransferContext context, AEKey what, long amount) {
        var receiver = cache.getCapability();
        if (!(what instanceof ManaKey) || receiver == null) {
            return 0;
        }
        var fits = ManaAccess.insert(receiver, Ints.saturatedCast(amount), Actionable.SIMULATE);
        var inv = context.getInternalStorage().getInventory();
        var extracted = StorageHelper.poweredExtraction(
                context.getEnergySource(), inv, ManaKey.INSTANCE, fits, context.getActionSource(), Actionable.MODULATE);
        if (extracted <= 0) {
            return 0;
        }
        var inserted = ManaAccess.insert(receiver, (int) extracted, Actionable.MODULATE);
        if (inserted < extracted) {
            // The target took less than it said: back into the network.
            inv.insert(ManaKey.INSTANCE, extracted - inserted, Actionable.MODULATE, context.getActionSource());
        }
        return inserted;
    }

    @Override
    public long push(AEKey what, long amount, Actionable mode) {
        var receiver = cache.getCapability();
        if (!(what instanceof ManaKey) || receiver == null) {
            return 0;
        }
        return ManaAccess.insert(receiver, Ints.saturatedCast(amount), mode);
    }
}
