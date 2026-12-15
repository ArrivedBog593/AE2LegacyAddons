package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.config.Actionable;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Soul Broadcast: a Soul Surge fed from the ME network, for machines linked to it with the Broadcast Connect Tool
 * instead of one surge per machine. Each linked machine gets as many extra ticks as six Soul Surges around it would.
 * Souls are taken ten at a time, and each pays for the Soul Surge's own number of machine ticks: a machine costs
 * what one Soul Surge would. Links are horizontal
 * (8 blocks, plus 16 per Range Card) and within the dimension; one owner per machine (see {@link SoulClaims}).
 * Adapted from Applied Soul's {@code SoulBroadcastBlockEntity} and {@code SoulBroadcastLogic} (MIT, Y_Xiao233).
 */
public class SoulBroadcastBlockEntity extends AENetworkedBlockEntity implements IUpgradeableObject, IGridTickable {
    static final int RANGE_CARD_SLOTS = 2;
    private static final int BASE_RANGE = 8;
    private static final int RANGE_PER_CARD = 16;
    private static final int SURGES = 6;
    private static final int SOULS_PER_REFILL = 10;

    // Client side: the loaded broadcasts, for the connect tool's highlight.
    private static final Set<SoulBroadcastBlockEntity> CLIENT_BROADCASTS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private final IUpgradeInventory upgrades;
    private final List<BlockPos> machines = new ArrayList<>();
    // How many machine ticks the souls already taken still pay for.
    private int paidTicks;
    // The machines it accelerated (and paid for) on its last tick, for its screen; not saved.
    private int acceleratedMachines;

    public SoulBroadcastBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        getMainNode().setFlags(GridFlags.REQUIRE_CHANNEL).addService(IGridTickable.class, this);
        upgrades = UpgradeInventories.forMachine(getItemFromBlockEntity(), RANGE_CARD_SLOTS, this::onUpgradesChanged);
    }

    public static List<SoulBroadcastBlockEntity> clientBroadcasts() {
        synchronized (CLIENT_BROADCASTS) {
            return List.copyOf(CLIENT_BROADCASTS);
        }
    }

    public List<BlockPos> getMachines() {
        return Collections.unmodifiableList(machines);
    }

    public int getRange() {
        return BASE_RANGE + RANGE_PER_CARD * upgrades.getInstalledUpgrades(AppSoulItems.RANGE_CARD);
    }

    /** The machines it accelerated, and so paid for, on its last tick: the linked ones that work. */
    public int getAcceleratedMachines() {
        return acceleratedMachines;
    }

    /**
     * How many souls a minute these many machines cost: each costs what one Soul Surge would, though it gets as many
     * extra ticks as six. An idle machine costs nothing (see {@link SoulAcceleration#isWorking}), so with all linked
     * machines this is the most it can spend.
     */
    public static int soulsPerMinute(int machines) {
        return (int) Math.ceil(machines * 1200.0 / SoulAcceleration.ticksPerSoul());
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted") // Its callers act on a machine out of range
    public boolean inRange(BlockPos pos) {
        var range = getRange();
        return Math.abs(worldPosition.getX() - pos.getX()) <= range
                && Math.abs(worldPosition.getZ() - pos.getZ()) <= range;
    }

    /** What linking a machine does: the tool reports it to the player. */
    public enum LinkResult {
        CONNECTED,
        DISCONNECTED,
        TAKEN,
        OUT_OF_RANGE,
        CANNOT_ACCELERATE
    }

    /** Links the machine, or unlinks it if it was linked. Server side. */
    public LinkResult toggle(BlockPos machine) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return LinkResult.TAKEN;
        }
        if (machines.contains(machine)) {
            unlink(serverLevel, machine);
            return LinkResult.DISCONNECTED;
        }
        if (!inRange(machine)) {
            return LinkResult.OUT_OF_RANGE;
        }
        if (!SoulAcceleration.canAccelerate(serverLevel, machine)) {
            return LinkResult.CANNOT_ACCELERATE;
        }
        if (!SoulClaims.get(serverLevel).claim(globalPos(machine), globalPos(worldPosition))) {
            return LinkResult.TAKEN;
        }
        machines.add(machine.immutable());
        onLinksChanged();
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        return LinkResult.CONNECTED;
    }

    /** Unlinks the machine, if linked (from the Broadcast's screen, wherever the machine is). Server side. */
    public void unlinkMachine(BlockPos machine) {
        if (level instanceof ServerLevel serverLevel) {
            unlink(serverLevel, machine);
        }
    }

    private void unlink(ServerLevel level, BlockPos machine) {
        if (machines.remove(machine)) {
            SoulClaims.get(level).release(globalPos(machine), globalPos(worldPosition));
            onLinksChanged();
        }
    }

    private void onLinksChanged() {
        saveChanges();
        markForUpdate();
    }

    // Range Cards taken out can leave machines out of range.
    private void onUpgradesChanged() {
        saveChanges();
        if (level instanceof ServerLevel serverLevel) {
            for (var machine : List.copyOf(machines)) {
                if (!inRange(machine)) {
                    unlink(serverLevel, machine);
                }
            }
        }
    }

    // Only called while placed in a level (linking, ticking, loading).
    private GlobalPos globalPos(BlockPos pos) {
        return GlobalPos.of(Objects.requireNonNull(level).dimension(), pos);
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 20, machines.isEmpty());
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        acceleratedMachines = 0;
        if (!getMainNode().isActive() || !(level instanceof ServerLevel serverLevel)) {
            return TickRateModulation.SLEEP;
        }
        if (machines.isEmpty()) {
            return TickRateModulation.SLEEP;
        }
        return accelerate(serverLevel) ? TickRateModulation.URGENT : TickRateModulation.SLOWER;
    }

    private boolean accelerate(ServerLevel level) {
        var accelerated = false;
        for (var machine : List.copyOf(machines)) {
            // A machine that is gone frees its link (unloaded ones are kept).
            if (level.isLoaded(machine) && level.getBlockEntity(machine) == null
                    && !level.getBlockState(machine).isRandomlyTicking()) {
                unlink(level, machine);
                continue;
            }
            if (!SoulAcceleration.isWorking(level, machine)) {
                continue;
            }
            if (paidTicks <= 0 && !buySouls()) {
                return accelerated;
            }
            if (SoulAcceleration.accelerate(level, machine, SURGES)) {
                paidTicks--;
                acceleratedMachines++;
                accelerated = true;
            }
        }
        return accelerated;
    }

    // Takes the next ten souls from the network; false if there are not that many.
    private boolean buySouls() {
        var grid = getMainNode().getGrid();
        if (grid == null) {
            return false;
        }
        var storage = grid.getStorageService().getInventory();
        var source = IActionSource.ofMachine(this);
        if (storage.extract(SoulKey.INSTANCE, SOULS_PER_REFILL, Actionable.SIMULATE, source) < SOULS_PER_REFILL) {
            return false;
        }
        storage.extract(SoulKey.INSTANCE, SOULS_PER_REFILL, Actionable.MODULATE, source);
        paidTicks += SOULS_PER_REFILL * SoulAcceleration.ticksPerSoul();
        return true;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide()) {
            CLIENT_BROADCASTS.add(this);
        }
    }

    @Override
    public void onReady() {
        super.onReady();
        if (level instanceof ServerLevel serverLevel) {
            // Links another owner took meanwhile (or a broken save) are dropped.
            var claims = SoulClaims.get(serverLevel);
            if (machines.removeIf(machine -> !claims.claim(globalPos(machine), globalPos(worldPosition)))) {
                onLinksChanged();
            }
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && level.isClientSide()) {
            CLIENT_BROADCASTS.remove(this);
        }
        super.setRemoved();
    }

    // Broken: its machines are free again.
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel serverLevel) {
            var claims = SoulClaims.get(serverLevel);
            for (var machine : machines) {
                claims.release(globalPos(machine), globalPos(pos));
            }
            machines.clear();
        }
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    @Override
    public @Nullable InternalInventory getSubInventory(Identifier id) {
        if (id.equals(ISegmentedInventory.UPGRADES)) {
            return upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        upgrades.writeToNBT(data, "upgrades");
        data.store("machines", BlockPos.CODEC.listOf(), List.copyOf(machines));
        data.putInt("paidTicks", paidTicks);
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        upgrades.readFromNBT(data, "upgrades");
        machines.clear();
        data.read("machines", BlockPos.CODEC.listOf()).ifPresent(machines::addAll);
        paidTicks = data.getIntOr("paidTicks", 0);
    }

    // The links go to the client for the connect tool's highlight.
    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeCollection(machines, (buf, pos) -> buf.writeBlockPos(pos));
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        var changed = super.readFromStream(data);
        machines.clear();
        machines.addAll(data.readList(buf -> buf.readBlockPos()));
        return changed;
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (var upgrade : upgrades) {
            drops.add(upgrade);
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        upgrades.clear();
    }
}
