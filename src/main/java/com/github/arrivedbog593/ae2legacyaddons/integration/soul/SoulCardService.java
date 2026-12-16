package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.config.Actionable;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridServiceProvider;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import appeng.parts.AEBasePart;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Runs the Soul Cards of one grid: every tick, each active machine holding one accelerates its targets, as
 * {@link SoulCardItem#getMultiplier} Soul Surges would. A part's target is the block it faces; a pattern provider
 * block's are the blocks it pushes to, the one side it is wrenched to or all six. It buys souls from the grid,
 * {@code multiplier} at a time, each lot paying for a Soul Surge's time ({@link SoulAcceleration#ticksPerSoul()}
 * machine ticks) of one target: idle targets cost nothing ({@link SoulAcceleration#isWorking}), and each working one
 * costs its share.
 * <p>
 * A card claims its targets while it accelerates them (see {@link SoulClaims}): a block another card, a Soul Broadcast
 * or a Soul Surge already has is left alone, and a card that runs out of souls or is taken out lets them go.
 */
public final class SoulCardService implements IGridServiceProvider {
    private final IGrid grid;
    // The machines with a card this grid knows of, and what each pays for and claims.
    private final Map<IActionHost, CardState> cards = new WeakHashMap<>();

    private static final class CardState {
        final Set<GlobalPos> claimed = new HashSet<>();
        @Nullable
        GlobalPos owner;
        @Nullable
        ServerLevel level;
        int paidTicks;
        boolean seen;
    }

    /** A machine holding a card: where it is, and what it accelerates. */
    private record Holder(IActionHost machine, ServerLevel level, BlockPos pos, List<BlockPos> targets, ItemStack card) {}

    public SoulCardService(IGrid grid) {
        this.grid = grid;
    }

    @Override
    public void onServerEndTick() {
        for (var state : cards.values()) {
            state.seen = false;
        }

        for (var machineClass : grid.getMachineClasses()) {
            if (!AEBasePart.class.isAssignableFrom(machineClass)
                    && !PatternProviderUpgradesHost.class.isAssignableFrom(machineClass)) {
                continue;
            }
            for (var machine : grid.getMachines(machineClass)) {
                var holder = holder(machine);
                if (holder != null) {
                    tick(holder);
                }
            }
        }

        // Machines gone from the grid (broken, unloaded, card taken out) let their blocks go.
        var iterator = cards.entrySet().iterator();
        while (iterator.hasNext()) {
            var state = iterator.next().getValue();
            if (!state.seen) {
                release(state, Set.of());
                iterator.remove();
            }
        }
    }

    // The machine as a card holder: active, loaded, and with a Soul Card in it; else null.
    private static @Nullable Holder holder(Object machine) {
        if (machine instanceof AEBasePart part) {
            var card = findCard(part);
            // A part with no side sits in the cable's centre, facing nothing.
            var side = part.getSide();
            if (card.isEmpty() || side == null || !part.getMainNode().isActive()
                    || !(part.getLevel() instanceof ServerLevel level)) {
                return null;
            }
            var pos = part.getBlockEntity().getBlockPos();
            return new Holder(part, level, pos, List.of(pos.relative(side)), card);
        }
        if (machine instanceof PatternProviderUpgradesHost provider && machine instanceof AENetworkedBlockEntity blockEntity) {
            var card = findCard(provider);
            if (card.isEmpty() || !blockEntity.getMainNode().isActive()
                    || !(blockEntity.getLevel() instanceof ServerLevel level)) {
                return null;
            }
            var pos = blockEntity.getBlockPos();
            var targets = new ArrayList<BlockPos>();
            for (var side : provider.getTargets()) {
                targets.add(pos.relative(side));
            }
            return new Holder(blockEntity, level, pos, targets, card);
        }
        return null;
    }

    private void tick(Holder holder) {
        var state = cards.computeIfAbsent(holder.machine(), _ -> new CardState());
        state.seen = true;

        var level = holder.level();
        var owner = GlobalPos.of(level.dimension(), holder.pos());
        if (!owner.equals(state.owner)) {
            release(state, Set.of());
        }
        state.owner = owner;
        state.level = level;

        var targets = new ArrayList<GlobalPos>();
        for (var target : holder.targets()) {
            targets.add(GlobalPos.of(level.dimension(), target));
        }
        // Blocks it no longer pushes to (the provider was wrenched) go free.
        release(state, Set.copyOf(targets));

        var claims = SoulClaims.get(level);
        var multiplier = SoulCardItem.getMultiplier(holder.card());
        for (var target : targets) {
            if (!SoulAcceleration.canAccelerate(level, target.pos())) {
                if (state.claimed.remove(target)) {
                    claims.releaseTransient(target, owner);
                }
                continue;
            }
            if (!claims.claimTransient(target, owner)) {
                continue;
            }
            state.claimed.add(target);
            if (!SoulAcceleration.isWorking(level, target.pos())) {
                // Idle: it keeps its claim, and the souls already paid for, for when it starts again.
                continue;
            }

            if (state.paidTicks <= 0 && !buySouls(holder.machine(), state, multiplier)) {
                // Out of souls: Soul Surges may have its blocks meanwhile.
                release(state, Set.of());
                return;
            }
            if (SoulAcceleration.accelerate(level, target.pos(), multiplier)) {
                state.paidTicks--;
            }
        }
    }

    private boolean buySouls(IActionHost machine, CardState state, int souls) {
        var storage = grid.getStorageService().getInventory();
        var source = IActionSource.ofMachine(machine);
        if (storage.extract(SoulKey.INSTANCE, souls, Actionable.SIMULATE, source) < souls) {
            return false;
        }
        storage.extract(SoulKey.INSTANCE, souls, Actionable.MODULATE, source);
        // Each soul pays for one Soul Surge's time, and the card is that many surges at once.
        state.paidTicks += SoulAcceleration.ticksPerSoul();
        return true;
    }

    // Lets go of the blocks it claims, but those it keeps.
    private static void release(CardState state, Set<GlobalPos> keep) {
        var iterator = state.claimed.iterator();
        while (iterator.hasNext()) {
            var claimed = iterator.next();
            if (keep.contains(claimed)) {
                continue;
            }
            if (state.level != null && state.owner != null) {
                SoulClaims.get(state.level).releaseTransient(claimed, state.owner);
            }
            iterator.remove();
        }
    }

    /**
     * The Soul Card in the machine, or an empty stack: in the slots a pattern provider gets from us, or in its upgrades
     * (a bus's or an interface's own, or Applied Flux's on a pattern provider, which may hold one put in before that
     * slot was kept for the induction card).
     */
    static ItemStack findCard(Object machine) {
        if (machine instanceof PatternProviderUpgradesHost provider) {
            var card = findCard(provider.ae2legacyaddons$getProviderUpgrades());
            if (!card.isEmpty()) {
                return card;
            }
        }
        return machine instanceof IUpgradeableObject upgradeable
                ? findCard(upgradeable.getUpgrades())
                : ItemStack.EMPTY;
    }

    private static ItemStack findCard(InternalInventory inventory) {
        for (var stack : inventory) {
            if (stack.getItem() instanceof SoulCardItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
