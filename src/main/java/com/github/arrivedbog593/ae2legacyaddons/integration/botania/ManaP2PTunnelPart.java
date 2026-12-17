package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartItem;
import appeng.parts.p2p.CapabilityP2PTunnelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaPool;
import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.api.mana.spark.ManaSpark;
import velrondevs.botania.api.mana.spark.SparkAttachable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

/**
 * Carries mana from its input to the blocks at its outputs. The input is a mana receiver, as a pool is to Botania:
 * spreaders shoot at it, ME export buses and interfaces push into it, and a spark on top (a tunnel on the top face of
 * its cable) takes mana from sparked pools. What comes in is shared among the outputs that still take mana. Outputs
 * expose nothing: mana only moves one way.
 *
 * <p>Ours: the input also draws mana itself from a block it can be taken from without loss (a Mana Pool, an ME
 * interface), as much as the outputs take each tick, as AE2's tunnels carry with no limit. Applied Botanics' tunnel
 * only passed on what was pushed into it, and nothing pushes mana out of a pool.
 *
 * <p>Adapted from Applied Botanics' {@code ManaP2PTunnelPart} (LGPL-3.0, ramidzkh). Its look comes from its part model
 * (assets/ae2legacyaddons/ae2/parts/mana_p2p_tunnel.json).
 */
public final class ManaP2PTunnelPart extends CapabilityP2PTunnelPart<ManaP2PTunnelPart, ManaReceiver>
        implements IGridTickable {
    private final InputHandler input = new InputHandler();

    // NeoForge declares the capability's context as @Nullable Direction, AE2's tunnel base takes a plain Direction.
    @SuppressWarnings("NullableProblems")
    public ManaP2PTunnelPart(IPartItem<?> partItem) {
        super(partItem, BotaniaCapabilities.MANA_RECEIVER);
        inputHandler = input;
        emptyHandler = new EmptyHandler();
        getMainNode().addService(IGridTickable.class, this);
    }

    /** The input's spark side; outputs take no spark. */
    public @Nullable SparkAttachable getSparkAttachable() {
        return isOutput() ? null : input;
    }

    // Every tick while it moves mana, slowing to once a second while it has none to move.
    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 20, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        return !isOutput() && getMainNode().isActive() && drawFromSource() > 0
                ? TickRateModulation.URGENT
                : TickRateModulation.SLOWER;
    }

    // Moves what the outputs take from the block the input faces, if mana can be taken out of it; returns how much.
    private int drawFromSource() {
        try (var guard = getAdjacentCapability()) {
            var source = guard.get();
            if (!ManaAccess.canExtract(source)) {
                return 0;
            }
            var available = ManaAccess.extract(source, Integer.MAX_VALUE, Actionable.SIMULATE);
            var amount = input.insert(available, Actionable.SIMULATE);
            var drawn = ManaAccess.extract(source, amount, Actionable.MODULATE);
            var sent = input.insert(drawn, Actionable.MODULATE);
            if (sent < drawn) {
                ManaAccess.insert(source, drawn - sent, Actionable.MODULATE);
            }
            return sent;
        }
    }

    // What the input still sends on to its outputs, as best known.
    private int room() {
        var room = 0L;
        for (var output : getOutputs()) {
            try (var guard = output.getAdjacentCapability()) {
                room += ManaAccess.insert(guard.get(), Integer.MAX_VALUE, Actionable.SIMULATE);
            }
        }
        return (int) Math.min(room, Integer.MAX_VALUE);
    }

    private boolean anyOutputTakesMana() {
        for (var output : getOutputs()) {
            try (var guard = output.getAdjacentCapability()) {
                var receiver = guard.get();
                if (receiver.canReceiveManaFromBursts() && !receiver.isFull()) {
                    return true;
                }
            }
        }
        return false;
    }

    private final class InputHandler implements ManaPool, SparkAttachable, ExactManaReceiver {
        // Shared among the outputs that take mana, in a random order so none is always served last.
        @Override
        public int insert(int amount, Actionable mode) {
            if (amount <= 0) {
                return 0;
            }
            var outputs = new ArrayList<>(getOutputs());
            Collections.shuffle(outputs);

            var inserted = 0;
            var left = outputs.size();
            for (var output : outputs) {
                var share = (amount - inserted) / left--;
                if (left == 0) {
                    share = amount - inserted;
                }
                try (var guard = output.getAdjacentCapability()) {
                    inserted += ManaAccess.insert(guard.get(), share, mode);
                }
            }
            // A share an output could not take goes to the others.
            for (var output : outputs) {
                if (inserted >= amount) {
                    break;
                }
                try (var guard = output.getAdjacentCapability()) {
                    inserted += ManaAccess.insert(guard.get(), amount - inserted, mode);
                }
            }

            if (inserted > 0 && mode == Actionable.MODULATE) {
                deductTransportCost(inserted, ManaKeyType.TYPE);
            }
            return inserted;
        }

        @Override
        public int extract(int amount, Actionable mode) {
            return 0;
        }

        @Override
        public Level getManaReceiverLevel() {
            return getLevel();
        }

        @Override
        public BlockPos getManaReceiverPos() {
            return getBlockEntity().getBlockPos();
        }

        @Override
        public int getCurrentMana() {
            return 0;
        }

        @Override
        public boolean isFull() {
            return !anyOutputTakesMana();
        }

        @Override
        public void receiveMana(int mana) {
            insert(mana, Actionable.MODULATE);
        }

        @Override
        public boolean canReceiveManaFromBursts() {
            return anyOutputTakesMana();
        }

        @Override
        public boolean isOutputtingPower() {
            return false;
        }

        @Override
        public int getMaxMana() {
            var capacity = 0L;
            for (var output : getOutputs()) {
                try (var guard = output.getAdjacentCapability()) {
                    capacity += ManaAccess.capacity(guard.get());
                }
            }
            return (int) Math.min(capacity, Integer.MAX_VALUE);
        }

        // Not a dyeable pool.
        @Override
        public Optional<DyeColor> getColor() {
            return Optional.empty();
        }

        @Override
        public void setColor(Optional<DyeColor> color) {}

        @Override
        public boolean canAttachSpark(ItemStack stack) {
            return true;
        }

        // The spark sitting on top, as Botania's pools find theirs.
        @Override
        public @Nullable ManaSpark getAttachedSpark() {
            var pos = getBlockEntity().getBlockPos();
            var sparks = getLevel().getEntitiesOfClass(
                    Entity.class, new AABB(pos.above()), entity -> entity instanceof ManaSpark);
            return sparks.size() == 1 ? (ManaSpark) sparks.getFirst() : null;
        }

        @Override
        public int getAvailableSpaceForMana() {
            return room();
        }

        @Override
        public boolean areIncomingTranfersDone() {
            return !anyOutputTakesMana();
        }
    }

    // A tunnel with nothing to reach: takes no mana.
    private final class EmptyHandler implements ManaReceiver {
        @Override
        public Level getManaReceiverLevel() {
            return getLevel();
        }

        @Override
        public BlockPos getManaReceiverPos() {
            return getBlockEntity().getBlockPos();
        }

        @Override
        public int getCurrentMana() {
            return 0;
        }

        @Override
        public boolean isFull() {
            return true;
        }

        @Override
        public void receiveMana(int mana) {}

        @Override
        public boolean canReceiveManaFromBursts() {
            return false;
        }
    }
}
