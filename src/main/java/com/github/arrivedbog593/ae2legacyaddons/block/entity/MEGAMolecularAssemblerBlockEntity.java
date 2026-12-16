package com.github.arrivedbog593.ae2legacyaddons.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.crafting.IPatternDetails;
import appeng.api.implementations.IPowerChannelState;
import appeng.api.implementations.blockentities.ICraftingMachine;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.blockentity.crafting.IMolecularAssemblerSupportedPattern;
import appeng.blockentity.crafting.MolecularAssemblerAnimationStatus;
import appeng.blockentity.grid.AENetworkedInvBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.core.localization.Tooltips;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAMenus;
import com.github.arrivedbog593.ae2legacyaddons.misc.AssemblerAnimationPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * A molecular assembler that runs several crafting jobs at once, each in its own {@link AssemblerThread}. It only
 * takes jobs from pattern providers. The MEGA one runs {@link #MEGA_THREADS}.
 */
public class MEGAMolecularAssemblerBlockEntity extends AENetworkedInvBlockEntity
        implements IUpgradeableObject, IGridTickable, ICraftingMachine, IPowerChannelState {
    public static final int MEGA_THREADS = 4;
    private static final int SPEED_CARD_SLOTS = 5;

    private final AssemblerThread[] threads;
    private final InternalInventory internalInv;
    private final InternalInventory exposedInv;
    private final IUpgradeInventory upgrades;
    private boolean powered;
    private boolean awake;
    @Nullable
    private MolecularAssemblerAnimationStatus animationStatus;

    public MEGAMolecularAssemblerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, MEGA_THREADS);
    }

    protected MEGAMolecularAssemblerBlockEntity(
            BlockEntityType<?> type, BlockPos pos, BlockState state, int threadCount) {
        super(type, pos, state);
        getMainNode().setIdlePowerUsage(0).addService(IGridTickable.class, this);
        upgrades = UpgradeInventories.forMachine(getItemFromBlockEntity(), SPEED_CARD_SLOTS, this::saveChanges);

        threads = new AssemblerThread[threadCount];
        var grids = new InternalInventory[threadCount];
        var exposed = new InternalInventory[threadCount];
        for (var i = 0; i < threadCount; i++) {
            threads[i] = new AssemblerThread(this);
            grids[i] = threads[i].getGridInventory();
            exposed[i] = threads[i].getExposedInventory();
        }
        internalInv = new CombinedInternalInventory(grids);
        exposedInv = new CombinedInternalInventory(exposed);
    }

    public int getThreadCount() {
        return threads.length;
    }

    /** Opens this assembler's menu (each assembler has its own, for its title). */
    public void openMenu(Player player) {
        MenuOpener.open(getMenuType(), player, MenuLocators.forBlockEntity(this));
    }

    protected MenuType<?> getMenuType() {
        return MEGAMenus.MEGA_MOLECULAR_ASSEMBLER.get();
    }

    public InternalInventory getThreadInventory(int thread) {
        return threads[thread].getGridInventory();
    }

    public int getThreadProgress(int thread) {
        return threads[thread].getProgress();
    }

    /** Server side only. */
    @Nullable
    public IMolecularAssemblerSupportedPattern getThreadPlan(int thread) {
        return threads[thread].getPlan();
    }

    @Override
    public PatternContainerGroup getCraftingMachineInfo() {
        var item = getItemFromBlockEntity();
        var name = hasCustomName() ? getCustomName() : new ItemStack(item).getItemName();

        // Like AE2's: list the acceleration cards, to tell assemblers apart
        List<Component> tooltip = List.of();
        var cards = getInstalledUpgrades(AEItems.SPEED_CARD);
        if (cards > 0) {
            tooltip = List.of(GuiText.CompatibleUpgrade.text(
                    Tooltips.of(AEItems.SPEED_CARD.stack().getItemName()), Tooltips.ofUnformattedNumber(cards)));
        }
        return new PatternContainerGroup(AEItemKey.of(item), name, tooltip);
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputs, Direction ejectionDirection) {
        for (var thread : threads) {
            if (thread.acceptJob(patternDetails, inputs, ejectionDirection)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean acceptsPlans() {
        return Arrays.stream(threads).anyMatch(thread -> thread.getGridInventory().isEmpty());
    }

    void onThreadAwakeChanged() {
        var anyAwake = Arrays.stream(threads).anyMatch(AssemblerThread::isAwake);
        if (anyAwake != awake) {
            awake = anyAwake;
            getMainNode().ifPresent((grid, node) -> {
                if (anyAwake) {
                    grid.getTickManager().wakeDevice(node);
                } else {
                    grid.getTickManager().sleepDevice(node);
                }
            });
        }
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        for (var thread : threads) {
            thread.restorePlan();
            thread.updateAwake();
        }
        awake = Arrays.stream(threads).anyMatch(AssemblerThread::isAwake);
        return new TickingRequest(1, 1, !awake);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        var cards = upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
        var crafted = new ItemStack[] {ItemStack.EMPTY};
        var rate = TickRateModulation.SLEEP;
        for (var thread : threads) {
            thread.restorePlan();
            if (thread.isAwake()) {
                var threadRate = thread.tick(cards, ticksSinceLastCall, crafted);
                if (threadRate.ordinal() > rate.ordinal()) {
                    rate = threadRate;
                }
            }
        }

        var item = AEItemKey.of(crafted[0]);
        if (item != null && getLevel() instanceof ServerLevel serverLevel) {
            var speed = (byte) AssemblerThread.getSpeed(cards);
            PacketDistributor.sendToPlayersNear(serverLevel, null, worldPosition.getX(), worldPosition.getY(),
                    worldPosition.getZ(), 32, new AssemblerAnimationPacket(worldPosition, speed, item));
        }
        return rate;
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        for (var thread : threads) {
            if (inv == thread.getGridInventory()) {
                thread.updateAwake();
                return;
            }
        }
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        for (var i = 0; i < threads.length; i++) {
            threads[i].write(data.child("thread" + i));
        }
        upgrades.writeToNBT(data, "upgrades");
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        for (var i = 0; i < threads.length; i++) {
            var thread = threads[i];
            data.child("thread" + i).ifPresent(thread::read);
        }
        upgrades.readFromNBT(data, "upgrades");
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        var changed = super.readFromStream(data);
        var oldPowered = powered;
        powered = data.readBoolean();
        return powered != oldPowered || changed;
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(powered);
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        if (reason == IGridNodeListener.State.GRID_BOOT) {
            return;
        }

        var grid = getMainNode().getGrid();
        var newPowered = grid != null && getMainNode().isPowered()
                && grid.getEnergyService().extractAEPower(1, Actionable.SIMULATE, PowerMultiplier.CONFIG) > 0.0001;
        if (newPowered != powered) {
            powered = newPowered;
            markForUpdate();
        }
    }

    @Override
    public boolean isPowered() {
        return powered;
    }

    @Override
    public boolean isActive() {
        return powered;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    @Override
    public InternalInventory getSubInventory(Identifier id) {
        if (id.equals(ISegmentedInventory.UPGRADES)) {
            return upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public InternalInventory getInternalInventory() {
        return internalInv;
    }

    @Override
    protected InternalInventory getExposedInventoryForSide(Direction side) {
        return exposedInv;
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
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

    // Client side only: the floating item of the last craft.

    public void setAnimationStatus(@Nullable MolecularAssemblerAnimationStatus status) {
        animationStatus = status;
    }

    @Nullable
    public MolecularAssemblerAnimationStatus getAnimationStatus() {
        return animationStatus;
    }
}
