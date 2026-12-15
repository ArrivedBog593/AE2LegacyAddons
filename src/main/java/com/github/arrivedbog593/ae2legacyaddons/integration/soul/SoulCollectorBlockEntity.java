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
import appeng.api.storage.MEStorage;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The Soul Collector: takes the souls out of every Soul Laser Base in its chunk into the ME network, without soul
 * pipes. Each Range Card widens the area by one chunk each way. Only loaded chunks are searched: the collector never
 * loads one. Adapted from Applied Soul's {@code SoulCollectorLogic} (MIT, Y_Xiao233).
 */
public class SoulCollectorBlockEntity extends AENetworkedBlockEntity implements IUpgradeableObject, IGridTickable {
    static final int RANGE_CARD_SLOTS = 2;

    private static final int MINUTE = 1200;

    private final IUpgradeInventory upgrades;
    // For its screen: the Soul Laser Bases its last scan found, and the souls it moved in the last full minute (counted
    // in minute-long windows of game time; not saved).
    private int lasersInRange;
    private long windowStart = -1;
    private long windowSouls;
    private long lastMinuteSouls;

    public SoulCollectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        getMainNode().setFlags(GridFlags.REQUIRE_CHANNEL).addService(IGridTickable.class, this);
        upgrades = UpgradeInventories.forMachine(getItemFromBlockEntity(), RANGE_CARD_SLOTS, this::saveChanges);
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(5, 120, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!getMainNode().isActive() || !(getLevel() instanceof ServerLevel serverLevel)) {
            return TickRateModulation.SLEEP;
        }
        var moved = collect(serverLevel);
        count(serverLevel.getGameTime(), moved);
        return moved > 0 ? TickRateModulation.FASTER : TickRateModulation.SLOWER;
    }

    private void count(long now, long moved) {
        if (windowStart < 0) {
            windowStart = now;
        } else if (now - windowStart >= MINUTE) {
            // A window left open longer than two minutes (the collector slept) says nothing of the last one.
            lastMinuteSouls = now - windowStart < 2 * MINUTE ? windowSouls : 0;
            windowStart = now;
            windowSouls = 0;
        }
        windowSouls += moved;
    }

    /** The Soul Laser Bases its last scan found. */
    public int getLasersInRange() {
        return lasersInRange;
    }

    /** How many chunks it reaches on each side of its own (its Range Cards). */
    public int getChunkRadius() {
        return upgrades.getInstalledUpgrades(AppSoulItems.RANGE_CARD);
    }

    /** The souls it moved into the network in the last full minute. */
    public long getLastMinuteSouls() {
        return lastMinuteSouls;
    }

    // Moves the souls of every Soul Laser Base in range into the network; returns how many it moved.
    private long collect(ServerLevel level) {
        var grid = getMainNode().getGrid();
        if (grid == null) {
            return 0;
        }

        var storage = grid.getStorageService().getInventory();
        var source = IActionSource.ofMachine(this);
        var radius = getChunkRadius();
        var center = level.getChunkAt(getBlockPos()).getPos();
        var moved = 0L;
        var lasers = 0;

        for (var x = center.x() - radius; x <= center.x() + radius; x++) {
            for (var z = center.z() - radius; z <= center.z() + radius; z++) {
                var chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (var blockEntity : List.copyOf(chunk.getBlockEntities().values())) {
                    if (blockEntity instanceof SoulLaserBaseBlockEntity laser) {
                        lasers++;
                        moved += drain(level, laser.getBlockPos(), storage, source);
                    }
                }
            }
        }
        lasersInRange = lasers;
        return moved;
    }

    private static long drain(Level level, BlockPos laser, MEStorage storage, IActionSource source) {
        var handler = level.getCapability(SoulCapabilities.BLOCK, laser, Direction.UP);
        if (handler == null) {
            return 0;
        }

        var moved = 0L;
        for (var tank = 0; tank < handler.getSoulTanks(); tank++) {
            var available = handler.getSoulInTank(tank);
            var fits = (int) storage.insert(SoulKey.INSTANCE, available, Actionable.SIMULATE, source);
            var drained = handler.drain(fits, ISoulHandler.Action.EXECUTE);
            if (drained > 0) {
                moved += storage.insert(SoulKey.INSTANCE, drained, Actionable.MODULATE, source);
            }
        }
        return moved;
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
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        upgrades.readFromNBT(data, "upgrades");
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
