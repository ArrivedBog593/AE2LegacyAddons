package com.github.arrivedbog593.ae2legacyaddons.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.RedstoneMode;
import appeng.api.implementations.blockentities.ICrankable;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.StorageHelper;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.util.AECableType;
import appeng.blockentity.grid.AENetworkedPoweredBlockEntity;
import appeng.blockentity.misc.ChargerBlockEntity;
import appeng.blockentity.misc.ChargerRecipes;
import appeng.core.definitions.AEItems;
import appeng.crafting.RecipeAccess;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsRecipes;
import com.github.arrivedbog593.ae2legacyaddons.recipe.CrystalGrowthRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * AE2 Things' Crystal Growth Chamber (ProjectET, MIT), rebuilt: rows of budding blocks, each growing crystals of its
 * {@link CrystalGrowthRecipe} every {@link #MAX_PROGRESS} steps (1 + 1 a speed card a tick: 5 s, down to 1.25 s): one
 * in AE2 Things, ours 1 + log2 of the row's budding blocks (see crystalsPerCycle), for 10 AE a step a tick per crystal.
 * Each crystal wears the most worn block of the row down a stage with a 1 in {@link #WEAR_CHANCE} chance; a flawless
 * one never wears. The Crystal Growth Chamber has 3 rows, the MEGA one (ours) 6.
 * <p>
 * Fixed from the original: a worn block no longer overwrites the blocks in the next slot, and a broken damaged block no
 * longer adds a crystal. A row whose wear would have no room stops instead of growing on.
 * <p>
 * Ours:
 * <ul>
 * <li>A row with nothing to grow takes half of another row's stack, so that a pipe filling the first row keeps every
 * row busy; not what a player put in through the screen.</li>
 * <li>Each row has a slot for its recipe's base (a certus quartz block). What becomes of the last stage when it would
 * wear is the {@link DamagedMode}: it breaks into the base (default), is kept and not grown from, or is used up as in
 * AE2 Things.</li>
 * <li>Renewal: with the recipe's catalyst (charged certus) in the chamber's catalyst slot, each row renews its most
 * worn block a stage every {@link #RENEW_CYCLES} cycles, a catalyst each, the base included, never up to flawless: AE2
 * renews budding certus the same way in water. It runs beside growth, also in a row that cannot grow; slower than wear,
 * it keeps a row of up to 7 blocks going (3 crystals a cycle), and only slows a bigger one down.</li>
 * <li>Charged output: the crystals come out charged by AE2's charger recipes, for a charger's
 * {@link ChargerBlockEntity#POWER_MAXIMUM_AMOUNT} AE each; when they are the catalyst, they fill its slot first, so the
 * chamber feeds its own renewal.</li>
 * <li>Export to the network: the crystals go into the ME network's storage. Catalyst refill: the catalyst slot is
 * kept full from it, so chambers growing plain crystals renew with what a charging one exports.</li>
 * <li>With a redstone card, AE2's redstone mode: a chamber that is off does nothing, its network work included.</li>
 * </ul>
 */
public class CrystalGrowthChamberBlockEntity extends AENetworkedPoweredBlockEntity
        implements IGridTickable, IUpgradeableObject {
    public static final int MAX_PROGRESS = 100;
    /** Renewal takes this many growth cycles: slower than wear, so renewal keeps only a few blocks going. */
    public static final int RENEW_CYCLES = 4;
    public static final int SPEED_CARDS = 3;
    /** The speed cards and a redstone card. */
    private static final int UPGRADE_SLOTS = SPEED_CARDS + 1;
    /** Slots of a row: three for the budding blocks (flawless or flawed, chipped, damaged), the base, the output. */
    public static final int ROW_SLOTS = 5;
    public static final int BUDDING_SLOTS = 3;
    public static final int BASE_SLOT = 3;
    public static final int OUTPUT_SLOT = 4;
    private static final int WEAR_CHANCE = 12;
    private static final int POWER_PER_STEP = 10;
    private static final int CHARGE_POWER = ChargerBlockEntity.POWER_MAXIMUM_AMOUNT;

    /** What becomes of a budding block at its last stage (damaged). */
    public enum DamagedMode {
        /** It breaks into the recipe's base, which the catalyst renews. */
        RECYCLE,
        /** It is not grown from, so it never breaks: it waits to be renewed. */
        KEEP,
        /** It breaks and is gone, as in AE2 Things. */
        CONSUME
    }

    private final AppEngInternalInventory[] rows;
    private final AppEngInternalInventory catalystInv;
    private final int[] progress;
    private final int[] renewProgress;
    // Rows whose budding blocks a player put in through the screen: other rows never take any (see shareInputs),
    // until the row has none left.
    private final boolean[] manualRows;
    private final InternalInventory internalInv;
    private final InternalInventory exposedInv;
    private final IUpgradeInventory upgrades;
    private final Supplier<? extends MenuType<?>> menuType;
    private DamagedMode damagedMode = DamagedMode.RECYCLE;
    private boolean chargeOutput;
    private boolean exportToNetwork;
    private boolean refillCatalyst;
    private RedstoneMode redstoneMode = RedstoneMode.IGNORE;
    private boolean working;
    private boolean inputsChanged = true;

    public CrystalGrowthChamberBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int rowCount,
            Supplier<? extends MenuType<?>> menu) {
        super(type, pos, state);
        this.menuType = menu;
        getMainNode().setIdlePowerUsage(0).addService(IGridTickable.class, this);
        setInternalMaxPower(CHARGE_POWER);
        upgrades = UpgradeInventories.forMachine(getItemFromBlockEntity(), UPGRADE_SLOTS, this::settingsChanged);

        var filter = new RowFilter();
        rows = new AppEngInternalInventory[rowCount];
        var inventories = new InternalInventory[rowCount + 1];
        for (var i = 0; i < rowCount; i++) {
            rows[i] = new AppEngInternalInventory(this, ROW_SLOTS, 64, filter);
            inventories[i] = rows[i];
        }
        catalystInv = new AppEngInternalInventory(this, 1, 64, new CatalystFilter());
        inventories[rowCount] = catalystInv;
        progress = new int[rowCount];
        renewProgress = new int[rowCount];
        manualRows = new boolean[rowCount];
        internalInv = new CombinedInternalInventory(inventories);
        exposedInv = new FilteredInternalInventory(internalInv, new AutomationFilter());
    }

    public void openMenu(Player player) {
        MenuOpener.open(menuType.get(), player, MenuLocators.forBlockEntity(this));
    }

    public int getRowCount() {
        return rows.length;
    }

    public InternalInventory getRow(int row) {
        return rows[row];
    }

    public InternalInventory getCatalystInventory() {
        return catalystInv;
    }

    public DamagedMode getDamagedMode() {
        return damagedMode;
    }

    public void setDamagedMode(DamagedMode mode) {
        damagedMode = mode;
        settingsChanged();
    }

    public boolean isChargeOutput() {
        return chargeOutput;
    }

    public void setChargeOutput(boolean charge) {
        chargeOutput = charge;
        settingsChanged();
    }

    public boolean isExportToNetwork() {
        return exportToNetwork;
    }

    public void setExportToNetwork(boolean export) {
        exportToNetwork = export;
        settingsChanged();
    }

    public boolean isRefillCatalyst() {
        return refillCatalyst;
    }

    public void setRefillCatalyst(boolean refill) {
        refillCatalyst = refill;
        settingsChanged();
    }

    public RedstoneMode getRedstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneMode mode) {
        redstoneMode = mode;
        settingsChanged();
    }

    // Whether redstone lets the chamber work: always without a redstone card, as AE2's machines.
    private boolean isEnabled() {
        if (level == null || !upgrades.isInstalled(AEItems.REDSTONE_CARD)) {
            return true;
        }
        return switch (redstoneMode) {
            case LOW_SIGNAL -> !level.hasNeighborSignal(worldPosition);
            case HIGH_SIGNAL -> level.hasNeighborSignal(worldPosition);
            default -> true;
        };
    }

    /** Called when a neighbour changes: its redstone may turn the chamber on or off. */
    public void onNeighborChanged() {
        if (redstoneMode != RedstoneMode.IGNORE && upgrades.isInstalled(AEItems.REDSTONE_CARD)) {
            wake();
        }
    }

    private void settingsChanged() {
        saveChanges();
        wake();
    }

    private void wake() {
        getMainNode().ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    /** Called when a player changes a row's budding blocks or base through the screen. */
    public void markManualRow(InternalInventory row) {
        for (var i = 0; i < rows.length; i++) {
            if (rows[i] == row) {
                manualRows[i] = hasInput(row);
            }
        }
    }

    private static boolean hasInput(InternalInventory row) {
        for (var slot = 0; slot <= BASE_SLOT; slot++) {
            if (!row.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** The progress shown for a row: its growth, or its renewal while it only renews. */
    public int getProgress(int row) {
        return progress[row] > 0 || renewProgress[row] == 0 ? progress[row] : renewProgress[row] / RENEW_CYCLES;
    }

    /** Client side: whether a row is at work, for the block's lights. */
    public boolean isWorking() {
        return working;
    }

    @Nullable
    private CrystalGrowthRecipe recipeOf(InternalInventory row) {
        if (level == null) {
            return null;
        }
        for (var slot = 0; slot <= BASE_SLOT; slot++) {
            var recipe = CrystalGrowthRecipe.find(level, row.getStackInSlot(slot));
            if (recipe != null) {
                return recipe;
            }
        }
        return null;
    }

    /**
     * How many crystals a row grows a cycle: 1 + log2 of the budding blocks it grows from (1 block: 1, 4: 3, 64: 7,
     * 128 or more: 8), each with its own chance to wear a block. More blocks grow more, by less and less.
     */
    private int crystalsPerCycle(InternalInventory row, CrystalGrowthRecipe recipe) {
        var blocks = 0;
        for (var slot = 0; slot < BUDDING_SLOTS; slot++) {
            var stack = row.getStackInSlot(slot);
            var stage = recipe.stageOf(stack);
            if (stage >= 0 && !(damagedMode == DamagedMode.KEEP && recipe.isLastStage(stage))) {
                blocks += stack.getCount();
            }
        }
        return blocks <= 0 ? 0 : 1 + (31 - Integer.numberOfLeadingZeros(blocks));
    }

    // The budding slot a crystal wears: the most worn block the row grows from (not a damaged one it keeps), or -1.
    private int wearSlot(InternalInventory row, CrystalGrowthRecipe recipe) {
        for (var slot = BUDDING_SLOTS - 1; slot >= 0; slot--) {
            var stage = recipe.stageOf(row.getStackInSlot(slot));
            if (stage < 0 || damagedMode == DamagedMode.KEEP && recipe.isLastStage(stage)) {
                continue;
            }
            return slot;
        }
        return -1;
    }

    // What the row's next crystal comes out as: charged when asked and AE2's charger has a recipe for it.
    private ItemStack output(CrystalGrowthRecipe recipe) {
        var crystal = recipe.result().create();
        if (chargeOutput && level instanceof ServerLevel serverLevel) {
            var charged = ChargerRecipes.findRecipe(serverLevel, crystal);
            if (charged != null) {
                return charged.result().create();
            }
        }
        return crystal;
    }

    private boolean isCharged(CrystalGrowthRecipe recipe, ItemStack output) {
        return !ItemStack.isSameItemSameComponents(output, recipe.result().create());
    }

    // Whether the row can grow a crystal: a block to grow from, room for the crystal, and room for what its block may
    // wear into (a row would otherwise grow on from a block that cannot wear).
    private boolean canGrow(InternalInventory row, @Nullable CrystalGrowthRecipe recipe) {
        if (recipe == null) {
            return false;
        }
        var slot = wearSlot(row, recipe);
        if (slot < 0 || !hasRoomFor(row, recipe, output(recipe))) {
            return false;
        }
        var stage = recipe.stageOf(row.getStackInSlot(slot));
        if (stage == CrystalGrowthRecipe.FLAWLESS) {
            return true;
        }
        var worn = wornInto(recipe, stage);
        return worn.isEmpty() || row.insertItem(worn.get().slot(), worn.get().stack(), true).isEmpty();
    }

    // Where a crystal goes: the catalyst slot first when it is the recipe's catalyst (charged certus feeding the
    // chamber's own renewal), else the row's output.
    private boolean hasRoomFor(InternalInventory row, CrystalGrowthRecipe recipe, ItemStack crystal) {
        return recipe.isCatalyst(crystal) && catalystInv.insertItem(0, crystal, true).isEmpty()
                || row.insertItem(OUTPUT_SLOT, crystal, true).isEmpty();
    }

    private void place(AppEngInternalInventory row, CrystalGrowthRecipe recipe, ItemStack crystal) {
        if (recipe.isCatalyst(crystal) && catalystInv.insertItem(0, crystal, true).isEmpty()) {
            catalystInv.insertItem(0, crystal, false);
        } else {
            row.insertItem(OUTPUT_SLOT, crystal, false);
        }
    }

    private record Placed(int slot, ItemStack stack) {}

    // Where a block of this stage goes when it wears: its next stage's slot, the base slot when it breaks into the
    // base, or nowhere when it is used up.
    private Optional<Placed> wornInto(CrystalGrowthRecipe recipe, int stage) {
        var worn = recipe.wornStage(stage);
        if (worn.isPresent()) {
            var stack = new ItemStack(worn.get());
            return Optional.of(new Placed(CrystalGrowthRecipe.slotOf(recipe.stageOf(stack)), stack));
        }
        if (damagedMode == DamagedMode.RECYCLE && recipe.base().isPresent()) {
            return Optional.of(new Placed(BASE_SLOT, new ItemStack(recipe.base().get())));
        }
        return Optional.empty();
    }

    // The block the catalyst would renew in this row, most worn first (the base, then damaged, then chipped), with
    // where its renewed stage goes; empty without a catalyst or anything to renew with room for it.
    private Optional<Renewal> renewal(InternalInventory row, @Nullable CrystalGrowthRecipe recipe) {
        if (recipe == null || !recipe.isCatalyst(catalystInv.getStackInSlot(0))) {
            return Optional.empty();
        }
        if (recipe.isBase(row.getStackInSlot(BASE_SLOT))) {
            var renewed = recipe.renewedBase();
            if (renewed.isPresent()) {
                var into = into(recipe, renewed.get());
                if (row.insertItem(into.slot(), into.stack(), true).isEmpty()) {
                    return Optional.of(new Renewal(BASE_SLOT, into));
                }
            }
        }
        for (var slot = BUDDING_SLOTS - 1; slot >= 0; slot--) {
            var stage = recipe.stageOf(row.getStackInSlot(slot));
            if (stage < 0) {
                continue;
            }
            var renewed = recipe.renewedStage(stage);
            if (renewed.isPresent()) {
                var into = into(recipe, renewed.get());
                if (row.insertItem(into.slot(), into.stack(), true).isEmpty()) {
                    return Optional.of(new Renewal(slot, into));
                }
            }
        }
        return Optional.empty();
    }

    private static Placed into(CrystalGrowthRecipe recipe, Item stage) {
        var stack = new ItemStack(stage);
        return new Placed(CrystalGrowthRecipe.slotOf(recipe.stageOf(stack)), stack);
    }

    private record Renewal(int from, Placed into) {}

    private boolean anyRowWorks() {
        for (var row : rows) {
            var recipe = recipeOf(row);
            if (canGrow(row, recipe) || renewal(row, recipe).isPresent()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 20, !anyRowWorks() && !hasNetworkWork());
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!isEnabled()) {
            setWorking(false);
            return TickRateModulation.SLEEP;
        }
        shareInputs();

        var factor = 1 + upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
        var steps = factor * Math.max(1, ticksSinceLastCall);
        var recipes = new CrystalGrowthRecipe[rows.length];
        var growing = new boolean[rows.length];
        var renewing = new boolean[rows.length];
        var tasks = 0;
        var load = 0;
        for (var i = 0; i < rows.length; i++) {
            var recipe = recipeOf(rows[i]);
            recipes[i] = recipe;
            growing[i] = canGrow(rows[i], recipe);
            renewing[i] = renewal(rows[i], recipe).isPresent();
            tasks += (growing[i] ? 1 : 0) + (renewing[i] ? 1 : 0);
            // Power: a share a crystal the row grows a cycle, and one for renewal.
            load += (growing[i] ? crystalsPerCycle(rows[i], recipe) : 0) + (renewing[i] ? 1 : 0);
        }

        var changed = false;
        if (tasks > 0 && usePower(POWER_PER_STEP * factor * load)) {
            for (var i = 0; i < rows.length; i++) {
                var row = rows[i];
                var recipe = recipes[i];
                if (recipe == null) {
                    continue;
                }
                if (growing[i]) {
                    progress[i] = Math.min(MAX_PROGRESS, progress[i] + steps);
                    if (progress[i] >= MAX_PROGRESS && grow(row, recipe)) {
                        progress[i] = 0;
                        changed = true;
                    }
                }
                if (renewing[i]) {
                    var renewTime = MAX_PROGRESS * RENEW_CYCLES;
                    renewProgress[i] = Math.min(renewTime, renewProgress[i] + steps);
                    if (renewProgress[i] >= renewTime && renew(row, recipe)) {
                        renewProgress[i] = 0;
                        changed = true;
                    }
                }
            }
        }
        changed |= exportOutputs();
        changed |= refillCatalyst();
        if (changed) {
            saveChanges();
        }

        var nowWorking = tasks > 0;
        setWorking(nowWorking);
        if (nowWorking) {
            return TickRateModulation.URGENT;
        }
        return hasNetworkWork() ? TickRateModulation.SLOWER : TickRateModulation.SLEEP;
    }

    private void setWorking(boolean nowWorking) {
        if (nowWorking != working) {
            working = nowWorking;
            markForUpdate();
        }
    }

    // Grows the row's crystals for this cycle (charging each first if asked, which waits for the power), each one
    // wearing a block by chance; stops early once a crystal or its wear has no room. True when it grew any.
    private boolean grow(AppEngInternalInventory row, CrystalGrowthRecipe recipe) {
        var count = crystalsPerCycle(row, recipe);
        var grown = 0;
        while (grown < count && canGrow(row, recipe)) {
            var crystal = output(recipe);
            if (isCharged(recipe, crystal) && !usePower(CHARGE_POWER)) {
                break;
            }
            place(row, recipe, crystal);
            wear(row, recipe);
            grown++;
        }
        return grown > 0;
    }

    // Wears the row's most worn block down a stage, by chance: canGrow made sure there is room for it.
    private void wear(AppEngInternalInventory row, CrystalGrowthRecipe recipe) {
        if (level == null || level.getRandom().nextInt(WEAR_CHANCE) != 0) {
            return;
        }
        var slot = wearSlot(row, recipe);
        if (slot < 0) {
            return;
        }
        var stage = recipe.stageOf(row.getStackInSlot(slot));
        if (stage == CrystalGrowthRecipe.FLAWLESS) {
            return;
        }
        var worn = wornInto(recipe, stage);
        if (worn.isPresent() && !row.insertItem(worn.get().slot(), worn.get().stack(), true).isEmpty()) {
            return;
        }
        row.extractItem(slot, 1, false);
        worn.ifPresent(placed -> row.insertItem(placed.slot(), placed.stack(), false));
    }

    // Renews the row's most worn block a stage for a catalyst.
    private boolean renew(AppEngInternalInventory row, CrystalGrowthRecipe recipe) {
        var renewal = renewal(row, recipe);
        if (renewal.isEmpty()) {
            return false;
        }
        catalystInv.extractItem(0, 1, false);
        row.extractItem(renewal.get().from(), 1, false);
        row.insertItem(renewal.get().into().slot(), renewal.get().into().stack(), false);
        return true;
    }

    // Ours: exporting the crystals into the ME network, and keeping the catalyst slot full from it.
    private boolean hasNetworkWork() {
        if (exportToNetwork) {
            for (var row : rows) {
                if (!row.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
                    return true;
                }
            }
        }
        if (refillCatalyst) {
            var catalyst = catalystItem();
            var current = catalystInv.getStackInSlot(0);
            return catalyst != null && current.getCount() < catalystInv.getSlotLimit(0);
        }
        return false;
    }

    // Puts every row's crystals into the network's storage, as far as it takes them.
    private boolean exportOutputs() {
        var grid = getMainNode().getGrid();
        if (!exportToNetwork || grid == null) {
            return false;
        }
        var source = IActionSource.ofMachine(this);
        var moved = false;
        for (var row : rows) {
            var stack = row.getStackInSlot(OUTPUT_SLOT);
            var key = AEItemKey.of(stack);
            if (key == null) {
                continue; // Empty
            }
            var inserted = StorageHelper.poweredInsert(
                    grid.getEnergyService(),
                    grid.getStorageService().getInventory(),
                    key,
                    stack.getCount(),
                    source);
            if (inserted > 0) {
                row.extractItem(OUTPUT_SLOT, (int) inserted, false);
                moved = true;
            }
        }
        return moved;
    }

    // Tops the catalyst slot up from the network's storage.
    private boolean refillCatalyst() {
        var grid = getMainNode().getGrid();
        var catalyst = catalystItem();
        if (!refillCatalyst || grid == null || catalyst == null) {
            return false;
        }
        var room = catalystInv.getSlotLimit(0) - catalystInv.getStackInSlot(0).getCount();
        if (room <= 0) {
            return false;
        }
        var extracted = StorageHelper.poweredExtraction(
                grid.getEnergyService(),
                grid.getStorageService().getInventory(),
                AEItemKey.of(catalyst),
                room,
                IActionSource.ofMachine(this));
        if (extracted <= 0) {
            return false;
        }
        catalystInv.insertItem(0, new ItemStack(catalyst, (int) extracted), false);
        return true;
    }

    // The catalyst to keep in stock: the one in the slot, else the one of a row's recipe, else of any recipe.
    @Nullable
    private Item catalystItem() {
        var current = catalystInv.getStackInSlot(0);
        if (!current.isEmpty()) {
            return current.getItem();
        }
        for (var row : rows) {
            var recipe = recipeOf(row);
            if (recipe != null && recipe.catalyst().isPresent()) {
                return recipe.catalyst().get();
            }
        }
        if (level != null) {
            for (var holder : RecipeAccess.byType(level, AE2ThingsRecipes.CRYSTAL_GROWTH)) {
                if (holder.value().catalyst().isPresent()) {
                    return holder.value().catalyst().get();
                }
            }
        }
        return null;
    }

    // Ours: the budding blocks automation put in are kept even, slot by slot, between the rows that hold the same
    // block there and those with nothing to grow. Automation fills the first row that takes a block, so a pipe
    // pushing them one by one would load the first row most. What a player puts in through the screen stays in its
    // row.
    private void shareInputs() {
        if (rows.length < 2 || !inputsChanged) {
            return;
        }
        inputsChanged = false;
        for (var slot = 0; slot < BUDDING_SLOTS; slot++) {
            var grouped = new boolean[rows.length];
            for (var i = 0; i < rows.length; i++) {
                var item = rows[i].getStackInSlot(slot).copy();
                if (grouped[i] || item.isEmpty() || manualRows[i]) {
                    continue;
                }
                var group = new ArrayList<InternalInventory>();
                var total = 0;
                for (var j = 0; j < rows.length; j++) {
                    var row = rows[j];
                    var stack = row.getStackInSlot(slot);
                    var same = !manualRows[j] && ItemStack.isSameItemSameComponents(stack, item);
                    var idle = recipeOf(row) == null && row.insertItem(slot, item.copyWithCount(1), true).isEmpty();
                    if (!grouped[j] && (same || idle)) {
                        grouped[j] = true;
                        group.add(row);
                        total += stack.getCount();
                    }
                }
                balance(group, slot, total);
            }
        }
    }

    // Fills the rows below the even share, rounded up, from those above it: with fewer blocks than rows too, one each.
    // The last rows may get less once the rest is used up, and a balanced group moves nothing.
    private static void balance(List<InternalInventory> group, int slot, int total) {
        if (group.size() < 2) {
            return;
        }
        var share = (total + group.size() - 1) / group.size();
        for (var to : group) {
            for (var from : group) {
                var need = share - to.getStackInSlot(slot).getCount();
                if (need <= 0) {
                    break;
                }
                var spare = from.getStackInSlot(slot).getCount() - share;
                if (spare <= 0) {
                    continue;
                }
                var moved = from.extractItem(slot, Math.min(need, spare), false);
                var rest = to.insertItem(slot, moved, false);
                if (!rest.isEmpty()) {
                    from.insertItem(slot, rest, false);
                }
            }
        }
    }

    // From the block's own buffer first, then from the network, as AE2's machines do.
    private boolean usePower(int amount) {
        var threshold = amount - 0.01;
        IEnergySource source = this;
        if (extractAEPower(amount, Actionable.SIMULATE, PowerMultiplier.CONFIG) <= threshold) {
            var grid = getMainNode().getGrid();
            if (grid == null) {
                return false;
            }
            source = grid.getEnergyService();
            if (source.extractAEPower(amount, Actionable.SIMULATE, PowerMultiplier.CONFIG) <= threshold) {
                return false;
            }
        }
        source.extractAEPower(amount, Actionable.MODULATE, PowerMultiplier.CONFIG);
        return true;
    }

    /**
     * Whether this item goes into this slot of a row: a budding block in its stage's slot, or a base in the base slot,
     * in a row growing its recipe (or none).
     */
    public boolean canHold(InternalInventory row, int slot, ItemStack stack) {
        if (level == null || slot >= OUTPUT_SLOT) {
            return false;
        }
        var recipe = CrystalGrowthRecipe.find(level, stack);
        if (recipe == null) {
            return false;
        }
        var fits = slot == BASE_SLOT
                ? recipe.isBase(stack)
                : recipe.stageOf(stack) >= 0 && CrystalGrowthRecipe.slotOf(recipe.stageOf(stack)) == slot;
        if (!fits) {
            return false;
        }
        var current = recipeOf(row);
        return current == null || current == recipe;
    }

    /** Whether this item goes into the catalyst slot: what some recipe renews its blocks with. */
    public boolean isCatalyst(ItemStack stack) {
        return level != null && CrystalGrowthRecipe.isAnyCatalyst(level, stack);
    }

    // Inside the chamber: budding blocks and bases in their own slots (the output is the chamber's to fill).
    private class RowFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return slot == OUTPUT_SLOT || canHold(inv, slot, stack);
        }
    }

    private class CatalystFilter implements IAEItemFilter {
        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return isCatalyst(stack);
        }
    }

    // From outside: budding blocks, bases and catalysts in, crystals out (the bases stay, for renewal). Inserting
    // into the output is refused here, not by RowFilter.
    private class AutomationFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(InternalInventory inv, int slot, int amount) {
            return slot < rows.length * ROW_SLOTS && slot % ROW_SLOTS == OUTPUT_SLOT;
        }

        @Override
        public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
            return slot >= rows.length * ROW_SLOTS || slot % ROW_SLOTS != OUTPUT_SLOT;
        }
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        inputsChanged = true;
        for (var i = 0; i < rows.length; i++) {
            if (rows[i] != inv) {
                continue;
            }
            if (slot != OUTPUT_SLOT && recipeOf(inv) == null) {
                progress[i] = 0;
                renewProgress[i] = 0;
            }
            if (!hasInput(inv)) {
                manualRows[i] = false;
            }
        }
        markForUpdate();
        wake();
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
    public @Nullable InternalInventory getSubInventory(Identifier id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return getInternalInventory();
        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return upgrades;
        }
        return super.getSubInventory(id);
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    /** A crank turns it from any side, as AE2's Growth Accelerator. */
    public ICrankable getCrankable() {
        return new Crankable();
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        data.putInt("rows", rows.length);
        upgrades.writeToNBT(data, "upgrades");
        data.putIntArray("progress", progress.clone());
        data.putIntArray("renewProgress", renewProgress.clone());
        var manual = 0;
        for (var i = 0; i < manualRows.length; i++) {
            if (manualRows[i]) {
                manual |= 1 << i;
            }
        }
        data.putInt("manualRows", manual);
        data.putString("damagedMode", damagedMode.name());
        data.putBoolean("chargeOutput", chargeOutput);
        data.putBoolean("exportToNetwork", exportToNetwork);
        data.putBoolean("refillCatalyst", refillCatalyst);
        data.putString("redstoneMode", redstoneMode.name());
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        moveUpgradedCatalyst(data.getIntOr("rows", rows.length));
        upgrades.readFromNBT(data, "upgrades");
        data.getIntArray("progress").ifPresent(saved -> System.arraycopy(
                saved, 0, progress, 0, Math.min(saved.length, progress.length)));
        data.getIntArray("renewProgress").ifPresent(saved -> System.arraycopy(
                saved, 0, renewProgress, 0, Math.min(saved.length, renewProgress.length)));
        var manual = data.getIntOr("manualRows", 0);
        for (var i = 0; i < manualRows.length; i++) {
            manualRows[i] = (manual & 1 << i) != 0;
        }
        try {
            damagedMode = DamagedMode.valueOf(data.getStringOr("damagedMode", DamagedMode.RECYCLE.name()));
        } catch (IllegalArgumentException e) {
            damagedMode = DamagedMode.RECYCLE;
        }
        chargeOutput = data.getBooleanOr("chargeOutput", false);
        exportToNetwork = data.getBooleanOr("exportToNetwork", false);
        refillCatalyst = data.getBooleanOr("refillCatalyst", false);
        try {
            redstoneMode = RedstoneMode.valueOf(data.getStringOr("redstoneMode", RedstoneMode.IGNORE.name()));
        } catch (IllegalArgumentException e) {
            redstoneMode = RedstoneMode.IGNORE;
        }
    }

    // The catalyst is saved after the rows. Upgraded from a chamber with fewer rows (MEGA Upgrade), it loads into the
    // first slot of the first new row: move it to its own.
    private void moveUpgradedCatalyst(int savedRows) {
        if (savedRows <= 0 || savedRows >= rows.length) {
            return;
        }
        var firstNewRow = rows[savedRows];
        catalystInv.setItemDirect(0, firstNewRow.getStackInSlot(0));
        firstNewRow.setItemDirect(0, ItemStack.EMPTY);
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        var changed = super.readFromStream(data);
        var wasWorking = working;
        working = data.readBoolean();
        return changed || wasWorking != working;
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(working);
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
