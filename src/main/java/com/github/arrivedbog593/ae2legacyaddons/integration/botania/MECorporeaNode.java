package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.AECapabilities;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.corporea.CorporeaNode;
import velrondevs.botania.api.corporea.CorporeaRequest;
import velrondevs.botania.api.corporea.CorporeaSpark;
import velrondevs.botania.common.impl.corporea.AbstractCorporeaNode;

import java.util.ArrayList;
import java.util.List;

/**
 * The ME network as a Corporea node: a Corporea Spark on a block that exposes the network's storage from its top (an ME
 * Interface, for one) lets the Corporea network count and request the ME network's items. Registered ahead of
 * Botania's own detectors, so such a block is not taken for a plain inventory. Adapted from Applied Botanics'
 * {@code MECorporeaNode} (LGPL-3.0, ramidzkh).
 */
public final class MECorporeaNode extends AbstractCorporeaNode {
    private final MEStorage storage;

    private MECorporeaNode(Level level, BlockPos pos, CorporeaSpark spark, MEStorage storage) {
        super(level, pos, spark);
        this.storage = storage;
    }

    /** The node for a spark sitting on a block with ME storage, or null to leave it to the other detectors. */
    public static @Nullable CorporeaNode find(Level level, CorporeaSpark spark) {
        var storage = level.getCapability(AECapabilities.ME_STORAGE, spark.getAttachPos(), Direction.UP);
        // Not the plate or the altar, whose ME storage only takes a pattern provider's inputs.
        return storage != null && !(storage instanceof ManaCraftingTarget)
                ? new MECorporeaNode(level, spark.getAttachPos(), spark, storage)
                : null;
    }

    @Override
    public List<ItemStack> countItems(CorporeaRequest request) {
        return work(request, false);
    }

    @Override
    public List<ItemStack> extractItems(CorporeaRequest request) {
        return work(request, true);
    }

    private List<ItemStack> work(CorporeaRequest request, boolean execute) {
        var stacks = new ArrayList<ItemStack>();
        var source =
                request.getEntity() instanceof Player player ? IActionSource.ofPlayer(player) : IActionSource.empty();

        for (var entry : storage.getAvailableStacks()) {
            if (!(entry.getKey() instanceof AEItemKey key)) {
                continue;
            }
            var stack = key.toStack();
            if (!request.getMatcher().test(stack)) {
                continue;
            }

            var amount = Ints.saturatedCast(entry.getLongValue());
            request.trackFound(amount);
            var stillNeeded = request.getStillNeeded();
            var taken = stillNeeded == -1 ? amount : Math.min(amount, stillNeeded);
            if (taken <= 0) {
                continue;
            }
            request.trackSatisfied(taken);

            if (execute) {
                // A creative spark hands out items without taking them.
                if (!getSpark().isCreative()) {
                    taken = (int) storage.extract(key, taken, Actionable.MODULATE, source);
                }
                getSpark().onItemExtracted(stack);
                request.trackExtracted(taken);
            }

            while (taken > 0) {
                var count = Math.min(taken, stack.getMaxStackSize());
                stacks.add(key.toStack(count));
                taken -= count;
            }
        }
        return stacks;
    }
}
