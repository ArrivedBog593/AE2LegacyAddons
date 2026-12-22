package com.github.arrivedbog593.ae2legacyaddons.block.entity;

import appeng.api.config.InscriberInputCapacity;
import appeng.api.config.Setting;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.implementations.blockentities.ICrankable;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.settings.TickRates;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * An inscriber running several jobs at once, each a whole inscriber of its own ({@link InscriberJob}), at one of two
 * speeds. The family:
 * <ul>
 * <li>Advanced Inscriber (AE2 Things): 1 job, {@link Speed#FAST}.</li>
 * <li>MEGA Advanced Inscriber (ours): 4 jobs, fast.</li>
 * <li>Extended Inscriber (ExtendedAE 1.21.1's, which its 26.1 port dropped): 4 jobs, {@link Speed#STANDARD}.</li>
 * <li>MEGA Extended Inscriber (ours): 16 jobs, standard: MEGA's 4 times ExtendedAE's 4.</li>
 * </ul>
 * All of them have AE2's settings (separate sides, auto-export, input capacity) and AE2 Things' press locks. Ours over
 * the originals: an idle job takes inputs queued in another job with the same presses, so that a pattern provider
 * pushing a whole stack into one job still keeps them all busy.
 */
public class MultiInscriberBlockEntity extends AENetworkedPoweredBlockEntity
        implements IGridTickable, IUpgradeableObject, IConfigurableObject {
    /** How fast each job works. */
    public enum Speed {
        /**
         * AE2's inscriber: 200 steps, 2 to 50 a tick with 0 to 4 speed cards (116 to 20 ticks with the press
         * animation), 10 AE a step a tick.
         */
        STANDARD(200, 4),
        /**
         * AE2 Things' advanced one: 50 steps, 1 + 3 a speed card a tick (51 to 4 ticks), 20 AE a step a tick.
         * Ours: the fifth card, which AE2 Things allowed but which still took 4 ticks, makes it 26 a tick (2 ticks,
         * the same AE an item as with 4).
         */
        FAST(50, 5);

        private final int maxProcessingTime;
        private final int speedCards;

        Speed(int maxProcessingTime, int speedCards) {
            this.maxProcessingTime = maxProcessingTime;
            this.speedCards = speedCards;
        }

        public int maxProcessingTime() {
            return maxProcessingTime;
        }

        public int speedCards() {
            return speedCards;
        }

        int factor(int cards) {
            return switch (this) {
                case STANDARD -> switch (cards) {
                    case 0 -> 2;
                    case 1 -> 3;
                    case 2 -> 5;
                    case 3 -> 10;
                    default -> 50;
                };
                case FAST -> cards < speedCards ? 1 + 3 * cards : 26;
            };
        }

        int power(int factor) {
            return (this == STANDARD ? 10 : 20) * factor;
        }
    }

    private final InscriberJob[] jobs;
    private final Speed speed;
    private final Supplier<? extends MenuType<?>> menuType;
    private final IUpgradeInventory upgrades;
    private final IConfigManager configManager;
    private final InternalInventory internalInv;
    private final InternalInventory topExtern;
    private final InternalInventory bottomExtern;
    private final InternalInventory sideExtern;
    private final InternalInventory combinedExtern;
    // AE2 Things' locks: automation cannot take the presses out while locked.
    private boolean topLocked = true;
    private boolean bottomLocked = true;
    // Set when an inventory changes: inputs are shared out again on the next tick.
    private boolean inputsChanged = true;
    // The fast ones, synced for the renderer: the ticks an item takes (see getAnimationCycle).
    private int animationCycle;

    public MultiInscriberBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int jobCount,
            Speed speed,
            Supplier<? extends MenuType<?>> menuType) {
        super(type, pos, state);
        this.speed = speed;
        this.menuType = menuType;
        getMainNode().setIdlePowerUsage(0).addService(IGridTickable.class, this);
        setInternalMaxPower(1600);

        upgrades = UpgradeInventories.forMachine(getItemFromBlockEntity(), speed.speedCards(), this::saveChanges);
        configManager = IConfigManager.builder(this::onConfigChanged)
                .registerSetting(Settings.INSCRIBER_SEPARATE_SIDES, YesNo.NO)
                .registerSetting(Settings.AUTO_EXPORT, YesNo.NO)
                .registerSetting(Settings.INSCRIBER_INPUT_CAPACITY, InscriberInputCapacity.SIXTY_FOUR)
                .build();

        jobs = new InscriberJob[jobCount];
        var inventories = new InternalInventory[jobCount];
        var tops = new InternalInventory[jobCount];
        var bottoms = new InternalInventory[jobCount];
        var sides = new InternalInventory[jobCount];
        var combined = new InternalInventory[jobCount];
        for (var i = 0; i < jobCount; i++) {
            jobs[i] = new InscriberJob(this, InscriberInputCapacity.SIXTY_FOUR.capacity);
            inventories[i] = jobs[i].getInventory();
            tops[i] = jobs[i].topItemHandlerExtern;
            bottoms[i] = jobs[i].bottomItemHandlerExtern;
            sides[i] = jobs[i].sideItemHandlerExtern;
            combined[i] = jobs[i].combinedItemHandlerExtern;
        }
        internalInv = new CombinedInternalInventory(inventories);
        topExtern = new CombinedInternalInventory(tops);
        bottomExtern = new CombinedInternalInventory(bottoms);
        sideExtern = new CombinedInternalInventory(sides);
        combinedExtern = new CombinedInternalInventory(combined);
    }

    public void openMenu(Player player) {
        MenuOpener.open(menuType.get(), player, MenuLocators.forBlockEntity(this));
    }

    public int getJobCount() {
        return jobs.length;
    }

    public InscriberJob getJob(int index) {
        return jobs[index];
    }

    public Speed getSpeed() {
        return speed;
    }

    int getInstalledSpeedCards() {
        return upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
    }

    public boolean isTopLocked() {
        return topLocked;
    }

    public boolean isBottomLocked() {
        return bottomLocked;
    }

    public void setTopLocked(boolean locked) {
        topLocked = locked;
        saveChanges();
    }

    public void setBottomLocked(boolean locked) {
        bottomLocked = locked;
        saveChanges();
    }

    boolean isSeparateSides() {
        return configManager.getSetting(Settings.INSCRIBER_SEPARATE_SIDES) == YesNo.YES;
    }

    boolean isAutoExport() {
        return configManager.getSetting(Settings.AUTO_EXPORT) == YesNo.YES;
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(TickRates.Inscriber, allJobsSleeping());
    }

    private boolean allJobsSleeping() {
        for (var job : jobs) {
            if (!job.isSleeping()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        shareInputs();

        var rate = TickRateModulation.SLEEP;
        for (var job : jobs) {
            var jobRate = job.tick(ticksSinceLastCall);
            if (jobRate.ordinal() > rate.ordinal()) {
                rate = jobRate;
            }
        }

        var cycle = speed == Speed.FAST ? ticksPerItem() : 0;
        if (cycle != animationCycle) {
            animationCycle = cycle;
            markForUpdate();
        }
        return rate;
    }

    // An item is made once its steps pass the maximum.
    private int ticksPerItem() {
        return speed.maxProcessingTime() / speed.factor(getInstalledSpeedCards()) + 1;
    }

    /**
     * Client side, for the fast ones' renderer: the ticks an item takes, so that the press, which comes down after each
     * item (see {@link InscriberJob#getSmashStart}), is back up before the next one; 0 at AE2's speed.
     */
    public int getAnimationCycle() {
        return animationCycle;
    }

    // Ours: what automation queued is kept even between the jobs that hold the same item and those with no input and
    // presses that take it. Automation fills the first job that takes an item, and a job refuses items while its
    // press comes down, so a provider pushing item by item would load the first jobs most. What a player puts in
    // through the screen stays in its job.
    private void shareInputs() {
        if (jobs.length < 2 || !inputsChanged) {
            return;
        }
        inputsChanged = false;
        var grouped = new boolean[jobs.length];
        for (var i = 0; i < jobs.length; i++) {
            var item = jobs[i].getInput().copy();
            if (grouped[i] || item.isEmpty() || !jobs[i].sharesInput()) {
                continue;
            }
            var group = new ArrayList<InscriberJob>();
            var total = 0;
            for (var j = 0; j < jobs.length; j++) {
                var job = jobs[j];
                var input = job.getInput();
                var same = !input.isEmpty() && job.sharesInput() && ItemStack.isSameItemSameComponents(input, item);
                if (!grouped[j] && (same || (input.isEmpty() && job.accepts(item)))) {
                    grouped[j] = true;
                    group.add(job);
                    total += input.getCount();
                }
            }
            balance(group, total);
        }
    }

    // Fills the jobs below the even share, rounded up, from those above it: with fewer items than jobs too, one each.
    // A job keeps its share, so it never gives away its last item (which would reset its progress); the last jobs may
    // get less once the rest is used up, and a balanced group moves nothing.
    private static void balance(List<InscriberJob> group, int total) {
        if (group.size() < 2) {
            return;
        }
        var share = (total + group.size() - 1) / group.size();
        for (var to : group) {
            for (var from : group) {
                var need = share - to.getInput().getCount();
                if (need <= 0) {
                    break;
                }
                var spare = from.getInput().getCount() - share;
                if (spare <= 0) {
                    continue;
                }
                var moved = from.getInputInventory().extractItem(0, Math.min(need, spare), false);
                var rest = to.getInputInventory().insertItem(0, moved, false);
                if (!rest.isEmpty()) {
                    from.getInputInventory().insertItem(0, rest, false);
                }
            }
        }
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        inputsChanged = true;
        for (var job : jobs) {
            if (job.owns(inv)) {
                job.onChangeInventory(inv, slot);
                break;
            }
        }
        markForUpdate();
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    private void onConfigChanged(IConfigManager manager, Setting<?> setting) {
        if (setting == Settings.AUTO_EXPORT) {
            getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
        }
        if (setting == Settings.INSCRIBER_SEPARATE_SIDES) {
            // The exposed inventories changed
            invalidateCapabilities();
        }
        if (setting == Settings.INSCRIBER_INPUT_CAPACITY) {
            var capacity = configManager.getSetting(Settings.INSCRIBER_INPUT_CAPACITY).capacity;
            for (var job : jobs) {
                job.setInputCapacity(capacity);
            }
        }
        saveChanges();
    }

    @Override
    public IConfigManager getConfigManager() {
        return configManager;
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    @Override
    public InternalInventory getInternalInventory() {
        return internalInv;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction facing) {
        if (isSeparateSides()) {
            if (facing == getTop()) {
                return topExtern;
            } else if (facing == getTop().getOpposite()) {
                return bottomExtern;
            }
            return sideExtern;
        }
        return combinedExtern;
    }

    @Override
    public @Nullable InternalInventory getSubInventory(Identifier id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return getInternalInventory();
        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    /** A crank turns it from any side, as AE2's inscriber. */
    public ICrankable getCrankable() {
        return new Crankable();
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        upgrades.writeToNBT(data, "upgrades");
        configManager.writeToNBT(data);
        data.putBoolean("topLocked", topLocked);
        data.putBoolean("bottomLocked", bottomLocked);
        for (var i = 0; i < jobs.length; i++) {
            jobs[i].write(data.child("job" + i));
        }
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        upgrades.readFromNBT(data, "upgrades");
        configManager.readFromNBT(data);
        topLocked = data.getBooleanOr("topLocked", true);
        bottomLocked = data.getBooleanOr("bottomLocked", true);
        for (var i = 0; i < jobs.length; i++) {
            var job = jobs[i];
            data.child("job" + i).ifPresent(job::read);
        }
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        var changed = super.readFromStream(data);
        animationCycle = data.readVarInt();
        for (var job : jobs) {
            job.readFromStream(data);
        }
        return changed;
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeVarInt(animationCycle);
        for (var job : jobs) {
            job.writeToStream(data);
        }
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
